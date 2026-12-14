# Components

This document lists REMP's deployable applications, their internal modules, and the shared `contracts` project. `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## Applications

| Gradle project | Responsibility (§2.1) | Details |
|---|---|---|
| `edge` | Independently deployable Edge Spring Boot application | [Edge](edge.md) |
| `central` | Independently deployable Central Spring Boot application | [Central](central.md) |
| `demo-ui` | Independently deployable Demo UI Spring Boot application | [Demo UI](demo-ui.md) |
| `contracts` | Shared external message contracts only | [Contracts and messaging](contracts-and-messaging.md) |

An application may depend on `contracts`, but not on another application's implementation ([ADR-005](../decisions/ADR-005-contracts-project-scope.md)).

## Internal modules

Each application uses Spring Modulith to enforce the boundaries between its modules. The rules for modules are in [ADR-003](../decisions/ADR-003-spring-modulith-module-boundaries.md).

| Application | Module | Responsibility | § |
|---|---|---|---|
| Edge | Acquisition | Generates representative measurements and enqueues them. Owns acquisition-related settings. | §4.2, §4.5 |
| Edge | Processing | Consumes measurements, evaluates them against the threshold, and publishes `ProblemDetected`. Owns detection and processing settings. | §4.3, §4.5 |
| Edge | Publishing | Hands each `ProblemDetected` event off into the bounded Publishing queue. Its workers convert events into MonitoringEvents and send them to Kafka, keeping ownership until Kafka confirms. | §3, §4.4 |
| Central | Ingestion | Owns Kafka consumption, deserialization, validation, acceptance rules, error handling, and acknowledgement coordination. | §6 |
| Central | Persistence | Owns the database schema and the persistence implementation, including its `@Transactional` operation. | §6, §6.5 |
| Demo UI | Control | The source names this module but does not describe it. | §2.2 |
| Demo UI | DemoEvents | The source names this module but does not describe it. | §2.2 |
| Demo UI | Health | The source names this module but does not describe it. | §2.2 |

Dashboard is the Demo UI's presentation layer (§2.2). What the Demo UI does is described in [Demo UI](demo-ui.md); the source does not say how its functions are split across modules.
