# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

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
└── domain/
    ├── model/                     # Aggregate roots and value objects (Java records)
    │   └── Product                # Aggregate root — use Product.create() factory, not constructor
    ├── event/                     # Domain events
    │   └── ProductEvent           # Sealed interface — only ProductCreatedEvent, PriceUpdatedEvent allowed
    ├── repository/                # Repository interfaces (abstractions, no implementations here)
    │   ├── ProductRepository
    │   └── CategoryRepository
    └── application/
        ├── ProductApplicationService  # Orchestrates domain operations, publishes events
        └── command/               # Immutable command objects (Java records with validation)
```

**Key architectural rules:**
- Domain layer (`domain/`) has no infrastructure dependencies — repositories and `ProductEventPublisher` are interfaces only
- `Product` is the aggregate root; always use `Product.create()` static factory (constructor is package-private)
- Domain events are collected on the aggregate (`product.getEvents()`) then published by the application service after persistence
- All value objects (`Price`, `ProductId`, `ProductName`, `Category`, `ProductAttribute`) are immutable Java records with validation in compact constructors

## Infrastructure

- **PostgreSQL**: Managed via `compose.yaml` for local dev (auto-started by Spring Boot Docker Compose integration); Testcontainers spins up a fresh container for tests
- **Elasticsearch**: Declared as a dependency — integration not yet implemented
- **Flyway**: Database migrations live in `src/main/resources/db/migration/`
- No infrastructure implementations of repository interfaces exist yet — this is scaffolding/domain-first development

## Testing

Tests use `@SpringBootTest` + Testcontainers with `@ServiceConnection` for zero-config container wiring. No manual datasource config needed in tests — the `TestcontainersConfiguration` bean handles it.