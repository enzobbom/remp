# Technology stack

This is the target technology stack (§2.4). It aims to give practical experience with modern Java backend development, event-driven architecture, distributed systems, persistence, observability, and deployment, without adding unnecessary complexity. `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

> The stack is a target rather than an immutable requirement. Individual versions and dependencies will be selected during implementation, taking compatibility and maintenance into account. (§2.4)

"Accepted (target)" in the Status column means the technology is the agreed target for V1, subject to the quote above.

| Area | Technology | Purpose | Status | Decision |
|---|---|---|---|---|
| Language | Java 25 (LTS) | Primary application language | Accepted (target) | [ADR-006](../decisions/ADR-006-java-spring-boot-platform.md) |
| Framework | Spring Boot (Java 25-compatible release) | Application foundation and dependency management | Accepted (target) | [ADR-006](../decisions/ADR-006-java-spring-boot-platform.md) |
| Modular architecture | Spring Modulith | Enforce and verify internal module boundaries | Accepted (target) | [ADR-003](../decisions/ADR-003-spring-modulith-module-boundaries.md) |
| Build | Gradle | Multi-project build and dependency management | Accepted (target) | [ADR-001](../decisions/ADR-001-monorepo-gradle-multi-project.md) |
| API | Spring MVC / REST | Application-to-application and UI command APIs | Accepted (target) | [ADR-006](../decisions/ADR-006-java-spring-boot-platform.md) |
| Browser UI | Thymeleaf + Vanilla JavaScript | Interactive demonstration dashboard | Accepted (target) | [ADR-021](../decisions/ADR-021-demo-ui-technology.md) |
| Live updates | Server-Sent Events (SSE) | Server-to-browser state and activity updates | Accepted (target) | [ADR-021](../decisions/ADR-021-demo-ui-technology.md) |
| Messaging | Apache Kafka | Edge-to-Central event transport and DemoEvents | Accepted (target) | [ADR-007](../decisions/ADR-007-kafka-edge-to-central-transport.md) |
| Database | PostgreSQL | Central event persistence and registry data | Accepted (target) | [ADR-017](../decisions/ADR-017-postgresql-spring-jdbc-flyway.md) |
| Data access | Spring JDBC | Explicit SQL and persistence behaviour | Accepted (target) | [ADR-017](../decisions/ADR-017-postgresql-spring-jdbc-flyway.md) |
| Database migrations | Flyway | Versioned database schema management | Accepted (target) | [ADR-017](../decisions/ADR-017-postgresql-spring-jdbc-flyway.md) |
| Local durable storage (V2) | SQLite | Edge-side persistence and offline event buffering | **Future** ([OD-35](../decisions/README.md#open-decisions)) | [Roadmap, V2](../implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation) |
| Application metrics | Spring Boot Actuator + Micrometer | Health checks and operational metrics | Accepted (target) | [ADR-023](../decisions/ADR-023-observability-instrumentation.md) |
| Testing | JUnit (Jupiter; JUnit 6 with Spring Boot 4.2), Testcontainers, Spring Modulith testing | Unit, integration, architecture, and infrastructure-backed tests | Accepted (target) | [ADR-024](../decisions/ADR-024-testing-toolset.md) |
| Failure injection | Toxiproxy | Cut and restore the Edges' connection to Kafka in the demo and in tests | Accepted (target) | [ADR-031](../decisions/ADR-031-failure-injection.md) |
| Containerisation | Docker | Package independently deployable applications | Accepted (target) | [ADR-025](../decisions/ADR-025-docker-compose-deployment.md) |
| Local/system deployment | Docker Compose | Run and orchestrate the platform | Accepted (target) | [ADR-025](../decisions/ADR-025-docker-compose-deployment.md) |
| CI/CD | GitHub Actions | Automated build, test, image publishing, and deployment | Accepted (target) | [ADR-026](../decisions/ADR-026-delivery-and-hosting.md) |
| Container registry | GitHub Container Registry (GHCR) | Store application images | Accepted (target) | [ADR-026](../decisions/ADR-026-delivery-and-hosting.md) |
| Reverse proxy / HTTPS | Nginx + Certbot | Public access and TLS termination | Accepted (target) | [ADR-026](../decisions/ADR-026-delivery-and-hosting.md) |
| Initial hosting | Hostinger VPS | Host the initial demonstration environment | Accepted (target) | [ADR-026](../decisions/ADR-026-delivery-and-hosting.md) |
| Future cloud deployment | AWS (technology choices to be evaluated) | Exercise deployment across separate machines and cloud infrastructure | **Future** ([OD-35](../decisions/README.md#open-decisions)) | [Roadmap](../implementation/roadmap.md#deployment-evolution) |

## Technology selection principles

These principles are specific to REMP (§2.4):

- Prefer established technologies that provide meaningful engineering experience.
- Keep the initial stack small enough to understand and operate independently.
- Introduce new technologies when they solve a concrete architectural problem or support a specific learning objective. Using learning objectives as a reason is recorded as a deviation in [docs/README.md](../README.md#deviations-from-engineering-standards).
- Keep application code and configuration compatible with future deployment across separate hosts ([NFR-029](../requirements/non-functional-requirements.md)).

§2.4 also says to avoid adding infrastructure solely for the sake of using another technology. The engineering standards already cover that principle in [Architecture § Modularity and distributed systems](../../../engineering-standards/principles/architecture.md#modularity-and-distributed-systems) and [Dependencies](../../../engineering-standards/principles/dependencies.md). Adding, upgrading, and removing dependencies follows [Dependencies](../../../engineering-standards/principles/dependencies.md).
