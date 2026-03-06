# Developer logbook

Documents the development process, including AI prompts made.

- Decided upon using DDD, of which my knowledge is limited, so I also benefit from this excercise.
- Downloaded the project from spring boot initializer, and set up a basic product model.
- Added events, and the aggregate root, and the commands for doing stuff. At this point, the domain
  functionality should work.
- Used claude code to generate the SQL for the products, and reviewed it.
- Used claude code to generate unit tests for the models.
- Work on ProductApplicationService test, ask claude to generate the inmemory things.
- Added 2 tests for createProduct.
- Implemented event publisher, to prepare for the next phase. Decided to use Spring's
  ApplicationEventPublisher, which is a simple way of doing this. Alternatively, this could be
  implemented using messaging systems (Kafka?), using the outbox pattern to have reliable event
  publishing.
- Had claude add mapstruct which I am familiar with, and I implemented the "get all products"
  handler myself.
- Made claude implement the other handlers, and then generate tests for all these methods.
- Made claude generate a list of fake products, in products.csv
- Tried to load the CSV, but the IDE is not working. Running from the CLI does seem to work, but
  need to implement all the DB stuff now.
- A restart fixed it, so I made the Bootstrapper load the CSV on startup. Claude made some changes,
  so it is not my code anymore.
- Created the repositories, and had claude generate tests for it.
- Added elasticsearch to docker compose, so now I only have to implement the search functionality,
  and the indexing part.
- BTW, learned about the reconstitute thing that is a common term in DDD.
- Moved code around to use the Ports
- Add the PriceUpdater class, to mimic an external system that sends messages to update prices. This
  uses spring scheduling.
- Added elasticsearch document and search functionality, plus indexing. Not yet hooked up the
  events.
- Made everything work; had some issues with docker compose and elasticsearch, but it started
  working after explicitly mapping the ports. For some reason, the postgres container gets a random
  port assigned but not elasticsearch. Not sure why, but also out of time to dig in deeper.
- Going to check if the claude generated versions are correct, it doesnt seem to use the latest
  versions.
- First decided to add the swagger UI, because I keep forgetting the endpoints. Did not seem to
  work, spent an hour figuring out why not until I ran it from the command line, and then suddenly
  it worked. These IntelliJ synchronization issues are really annoying, quite often things do
  actually work, but IDEA disagrees.
- Going to have claude generate tests for things added after the previous time I did this.