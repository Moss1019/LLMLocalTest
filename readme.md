# AI Agent Testing Project

A project to design, test, and evaluate AI agents with varying responsibilities using a sample problem.

## Project Overview

This project serves as a testbed for evaluating AI agents in a structured development environment. It features multiple agents with distinct roles working collaboratively to develop a budget tracking application.

### The Sample Problem: BudgetHelperPro

The project involves building a backend application to help users track grocery expenses through:

- Manual receipt entry via a REST interface
- Automated receipt line extraction from images using vision LLM
- Monthly budget tracking and expense comparison
- RESTful API for managing and viewing receipts

## Agent Roles

This project uses several specialized agents, each with distinct responsibilities:

| Role | Responsibilities |
|------|------------------|
| **Architect** | Writes and updates `docs/spec.md`, `docs/arch.md`, and `docs/tasks.md`. Designs system components and technical specifications. |
| **DBA** | Works through specifications to define SQL database schemas. Creates and maintains `docs/schema.md`. |
| **Implementer** | Works through `docs/tasks.md` tasks one at a time. Implements code and ensures tests pass. |
| **Reviewer** | Reads code changes and reports issues. Does not edit files directly. Ensures code quality and adherence to standards. |

## Project Structure

```
LLMTestProject/
├── LLMTestProject-db/          # Dependency project with JOOQ generated classes
│   └── src/main/java/.../database/  # JOOQ classes (do not edit)
├── LLMTestProject-web/         # Main web application
│   └── src/main/java/.../
│       ├── resource/           # REST interface layer
│       ├── service/            # Business logic and integration layer
│       ├── repository/         # Database interface
│       ├── client/             # External service clients (Elasticsearch)
│       ├── model/              # Model classes
│       └── Program.java        # Application entry point
├── docs/
│   ├── userstories.md          # Feature requests grouped by epic
│   ├── spec.md                 # Product/feature specification
│   ├── arch.md                 # Project architecture
│   ├── tasks.md                # Implementation tasks with checkboxes
│   ├── review.md               # Code review findings per feature
│   └── schema.md               # SQL database definitions
└── AGENTS.md                   # Project-specific agent instructions
```

## Tech Stack

- **Java 25**
- **Gradle** (local installation required)
- **Quarkus 3.25.0**
- **PostgreSQL** for data storage
- **Elasticsearch 9.0.4** for logging
- **Quarkus Test** for testing framework

## Workflow

1. **Starting Point**: Work begins with `docs/userstories.md` containing user-facing features
2. **Design Phase**: Architect creates specifications and architecture
3. **Database Phase**: DBA creates SQL schema
4. **Implementation Phase**: Implementer works through tasks, implementing features and tests
5. **Review Phase**: Reviewer examines changes and reports issues
6. **Iteration**: Implementer addresses review feedback

### Definition of Done

A feature is considered complete when:
- Feature is described in `docs/spec.md`
- Feature tasks are described in `docs/tasks.md`
- Code is implemented
- Tests are implemented
- Tests are green (passing)
- A local git commit is created with a summary of changes

## Code Conventions

- Package by layer according to code responsibility
- Constructor injection only; no field injection
- Prefer immutable types (records, final fields)
- No wildcard imports; no unused code
- Public methods get Javadoc; private methods only when non-obvious
- Do not add new dependencies without consultation

## Testing

- Every new public behavior needs a unit test
- Test names describe behavior: `shouldRejectExpiredToken`
- Do not modify existing tests to make them pass without explanation

## Commands

- **Build**: `./gradlew quarkusBuild`
- **Test all**: `./gradlew test`
- **Test single class**: `./gradlew test --tests com.mosson.<TEST_CLASS>`
- **Git commit**: `git add . && git commit -m "<description of changes>"`

## Usage

The application exposes a RESTful API for managing receipts. See the OpenAPI documentation (enabled via Quarkus SmallRye OpenAPI) at `/q/openapi` when the application is running.
