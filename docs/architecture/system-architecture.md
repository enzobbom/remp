# System architecture

This document covers REMP's overall structure: its architectural principles, its applications and how they communicate, and its repository and build layout. `§N.N` refers to a section of [`architecture.md`](../../architecture.md). The internals of each application are described in [Components](components.md) and the documents it links to.

## Architectural principles

These principles guide every part of REMP (§1.2):

1. **Make data flow explicit.** Each stage has a clear responsibility and a bounded hand-off to the next stage.
2. **Prefer bounded resources.** Queues, worker counts, and in-flight operations must have explicit limits.
3. **Do not silently discard important monitoring data.** Intentional reduction or loss must be an explicit, observable policy.
4. **Separate domain events from operational telemetry.** Monitoring events, demo activity, and metrics serve different purposes.
5. **Keep applications independently deployable.** Edge, Central, and Demo UI communicate through explicit external interfaces.
6. **Use the simplest mechanism that demonstrates the required engineering concept.** More sophisticated reliability mechanisms can be introduced in later phases.
7. **Distinguish backpressure from recovery.** Backpressure controls the accumulation of work; recovery requires restoring a sustainable balance between producer and consumer.
8. **Keep the monitoring pipeline independent of the Demo UI.** The UI is an observer and controller, not a critical dependency.

Principle 6 is close to the engineering standards' [core philosophy](../../../engineering-standards/README.md#core-philosophy) of keeping complexity proportional to actual requirements. The summary of V1 principles in §14 is not repeated here. The [traceability report](../architecture-v2-traceability.md#section-14-summary) maps each of its items to the ADR or requirement that carries it.

## Applications and main flow

REMP consists of one or more Edge instances, a Central application, and a Demo UI. They are connected by Kafka and HTTP, and Central stores events in PostgreSQL ([ADR-002](../decisions/ADR-002-independently-deployable-applications.md)). The diagram below refines the one in §3 by adding the topic names (§5.3) and Central's modules (§6).

```mermaid
flowchart LR
    subgraph EDGE["Edge instances (one or more)"]
        A["Acquisition"] --> MQ[("Measurement queue")]
        MQ --> P["Processing"]
        P -->|"ProblemDetected"| PQ[("Publishing queue")]
        PQ --> PUB["Publishing workers"]
    end
    subgraph KAFKA["Kafka (single broker in V1)"]
        T1[("monitoring.events")]
        T2[("monitoring.events.dlt")]
        T3[("demo.events")]
    end
    subgraph CENTRAL["Central"]
        ING["Ingestion"] --> PER["Persistence"]
    end
    PUB -->|"MonitoringEvent"| T1
    T1 --> ING
    ING -->|"permanently invalid messages"| T2
    PER --> DB[("PostgreSQL")]
    EDGE -->|"DemoEvents"| T3
    CENTRAL -->|"DemoEvents"| T3
    T3 --> UI["Demo UI"]
    UI -->|"HTTP commands and health checks"| EDGE
    UI -->|"HTTP commands and health checks"| CENTRAL
    B["Browser"] -->|"HTTP commands"| UI
    UI -->|"SSE updates"| B
```

The main monitoring flow has seven steps (§3):

1. Acquisition generates representative measurement chunks.
2. Processing evaluates each measurement.
3. Each abnormal measurement produces an internal `ProblemDetected` event.
4. Publishing converts the internal event into the external `MonitoringEvent` contract.
5. Publishing sends the event to Kafka.
6. Central's Ingestion module consumes and validates the event and coordinates its persistence.
7. Persistence stores accepted events in PostgreSQL.

DemoEvents use their own stream, separate from MonitoringEvents ([ADR-009](../decisions/ADR-009-separate-demo-events.md)). The Demo UI also checks the health of Edge and Central over HTTP, independently of that stream ([ADR-022](../decisions/ADR-022-demo-ui-independent-observer.md)).

## Communication

| Between | Mechanism | Rules |
|---|---|---|
| Applications | HTTP APIs and Kafka messages (§3.1) | The Demo UI stays out of other applications' internals and databases. Edge and Central keep monitoring while the Demo UI is down. See [ADR-002](../decisions/ADR-002-independently-deployable-applications.md) and [ADR-022](../decisions/ADR-022-demo-ui-independent-observer.md). |
| Modules inside one application | Public module APIs, or in-process Spring application events (§3.1) | Announcements use synchronous application events; commands and queries use direct module APIs; asynchronous event handling should not be assumed. See [ADR-004](../decisions/ADR-004-intra-application-communication.md). |
| Stages of a high-frequency data flow | A dedicated producer-consumer mechanism (§3.2) | One application event per measurement is not used. In Edge, the mechanism is a bounded queue. See [ADR-011](../decisions/ADR-011-bounded-queues-blocking-backpressure.md). |

By default, a Spring application event runs its listeners in the publisher's thread (§3.2). As a result, when the Publishing listener blocks on a full queue, Processing blocks too (§4.4); see [Edge](edge.md#processing-to-publishing-hand-off). The engineering standards' [Spring § Events and messaging](../../../engineering-standards/stacks/spring.md#events-and-messaging) explains the general difference between in-process events and integration events.

## Repository and build structure

REMP uses a monorepo with a Gradle multi-project build ([ADR-001](../decisions/ADR-001-monorepo-gradle-multi-project.md)). The planned layout is (§2):

```text
remp/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/
│   └── libs.versions.toml   # Version catalog
├── build-logic/           # Convention plugins (included build)
├── edge/
├── central/
├── demo-ui/
├── contracts/
├── infrastructure/
│   ├── docker/
│   ├── compose/
│   └── scripts/
├── system-tests/          # Optional later, if cross-app tests justify it
├── docs/
└── .github/
```

- The Gradle projects and what each is responsible for are listed in [Components](components.md#applications).
- System-level concerns belong to the root project ([ADR-001](../decisions/ADR-001-monorepo-gradle-multi-project.md)).
- Build scripts use the Kotlin DSL. Dependency versions are stated once in a version catalog, and shared build setup lives in convention plugins in `build-logic/` ([ADR-037](../decisions/ADR-037-gradle-kotlin-dsl-and-shared-build-configuration.md)).

**Future:** `system-tests/` is added only if tests that span applications become substantial (§2.1).
