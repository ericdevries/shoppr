# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this
repository.

## Build & Run Commands

```bash
# Build the project
./gradlew build

# Run the application (requires Docker for PostgreSQL via Docker Compose)
./gradlew bootRun

# Run all tests (uses Testcontainers — Docker must be running)
./gradlew test

# Run a single test class
./gradlew test --tests "com.jdriven.shoprr.ShoprrApplicationTests"

# Run a single test method
./gradlew test --tests "com.jdriven.shoprr.ShoprrApplicationTests.contextLoads"

# Run bootRun with dev mode (auto-restarts on changes)
./gradlew bootRun --args='--spring.profiles.active=dev'
```

## Architecture

**Spring Boot 4 / WebFlux / Java 25** application following DDD with clean architecture layers:

```
com.jdriven.shoprr/
├── ProductEventPublisher          # Port (interface) for publishing domain events
├── ShoprrApplication              # Entry point
├── api/
│   ├── ProductController          # REST controller implementing generated ProductsApi interface
│   └── ProductMapper              # MapStruct mapper between domain and API models
├── domain/
│   ├── model/                     # Aggregate roots and value objects (Java records)
│   │   └── Product                # Aggregate root — use Product.create() factory, not constructor
│   ├── event/                     # Domain events
│   │   └── ProductEvent           # Sealed interface — only ProductCreatedEvent, PriceUpdatedEvent allowed
│   ├── repository/                # Repository interfaces (abstractions, no implementations here)
│   │   ├── ProductRepository
│   │   └── CategoryRepository
│   └── application/
│       ├── ProductApplicationService  # Orchestrates domain operations, publishes events
│       ├── ProductQueryService        # Read-side queries (findAll, findById, search)
│       └── command/               # Immutable command objects (Java records with validation)
└── infra/
    ├── Bootstrapper               # Loads products.csv on startup (skipped in test profile)
    ├── event/
    │   └── SpringEventPublisher   # Implements ProductEventPublisher via Spring ApplicationEventPublisher
    └── repository/
        ├── PostgresProductRepository   # JDBC implementation of ProductRepository
        └── PostgresCategoryRepository  # JDBC implementation of CategoryRepository
```

**Key architectural rules:**

- Domain layer (`domain/`) has no infrastructure dependencies — repositories and
  `ProductEventPublisher` are interfaces only
- `Product` is the aggregate root; always use `Product.create()` static factory (constructor is
  package-private); use `Product.reconstitute()` when rehydrating from persistence
- Domain events are collected on the aggregate (`product.getEvents()`) then published by the
  application service after persistence
- All value objects (`Price`, `ProductId`, `ProductName`, `Category`, `ProductAttribute`) are
  immutable Java records with validation in compact constructors
- API layer uses MapStruct (`ProductMapper`) to convert between domain model and generated API model
  classes

## Infrastructure

- **PostgreSQL**: Managed via `compose.yaml` for local dev (auto-started by Spring Boot Docker
  Compose integration); Testcontainers spins up a fresh container for tests
- **Flyway**: Database migrations live in `src/main/resources/db/migration/`
- **Bootstrapper**: Loads `src/main/resources/products.csv` on startup via OpenCSV; annotated
  `@Profile("!test")` so it does not run during tests
- **Elasticsearch**: Declared as a dependency — integration not yet implemented (`search` query
  falls back to in-memory filtering)

## Testing

Tests use `@SpringBootTest` + Testcontainers with `@ServiceConnection` for zero-config container
wiring. No manual datasource config needed in tests — the `TestcontainersConfiguration` bean handles
it.

Test layers:

- **Unit tests** (`domain/model/`, `domain/application/`): plain JUnit 5, no Spring context;
  repositories faked with in-memory implementations
- **Integration tests** (`infra/repository/`): `@SpringBootTest` + Testcontainers PostgreSQL; each
  test is `@Transactional` (auto-rollback)
- **API tests** (`api/`): `@SpringBootTest` with `WebTestClient` against the full stack