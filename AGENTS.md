# Project: BudgetHelperPro

A backend application to help keep track of grocery expenses, added manually through an interface or uploading an image of a receipt and having the receipt lines extracted and saved. A RESTful interface is exposed to manage and view the receipts. A monthly budget is set, and total expenses on groceries is comparable to that.

## Project structure
- LLMTestProject-db: dependency project that contains JOOQ classes
  - `src/main/java/<base package>/budgethelper/database`: JOOQ generated classes
  - ** IMPORTANT **: This project should not be touched, it is under user control.
- LLMTestProject-web: main web application
  - `src/main/java/<base package>`: application code
  - `test/java/<base package>`: test code
- `docs/userstories.md`: Feature requests from user, grouped by #<Epic name>
- `docs/spec.md`: product/feature specification
- `docs/arch.md`: project architecture
- `docs/tasks.md`: implementation tasks with checkboxes per feature
- `docs/review.md`: code review findings per feature
- `docs/schema.md`: sql code that describes the database

## Project namespace (base package)
- com.mosson

## Tech stack
- Java 25
- Gradle (use a local installation, via gradle command)
- Quarkus 3.25.0
- Postgres for data storage
- Elasticsearch for logging
- Quarkus test for testing

## Commands
- build: `./gradlew quarkusBuild`
- test: `./gradlew test`
- test a single class: `./gradlew test --tests com.mosson.<TEST CLASS>`
- create a local commit: `git add . && git commit -m "<description of changes>"`

## Definition of done
- Feature is described in docs/spec.md
- Feature tasks are described in docs/tasks.md
- Code is implemented
- Tests are implemented
- Tests are green
- A local git commit is created with a summary of changes

## Code layers (packages)
- `resource`: REST interface
- `service`: Business logic and main integration layer of data storage and client classes
- `repository`: Database interface
- `client`: Clients to external software (Elasticsearch)
- `model`: Model classes

## Code conventions
- Package by layer according to code responsibility
- Constructor injection only; no field injection.
- Prefer immutable types (records, final fields).
- No wildcard imports. No unused code.
- Public methods get Javadoc; private methods only when non-obvious.
- Do not add new dependencies without asking.

## Testing
- Every new public behavior needs a unit test.
- Test names describe behavior: `shouldRejectExpiredToken`.
- Do not modify existing tests to make them pass without explaining why.

## Workflow
This project uses three roles: architect, implementer, reviewer.
- The architect writes and updates `docs/spec.md`, `docs/arch.md`, and `docs/tasks.md`. It does not write application code.
- The dba works through `docs/spec.md`, `docs/arch.md`, and `docs/tasks.md` to define SQL definitions.
- The implementer works through `docs/tasks.md` one task at a time and checks each off when its tests pass.
- The reviewer reads changes and reports issues. It does not edit files.
- If the spec is unclear or a task conflicts with the architecture, stop and ask instead of guessing.

## Boundaries
- Never edit files under `target/` or any generated sources.
- Never commit secrets or edit `.env` files.
- Ask before running destructive git commands.
