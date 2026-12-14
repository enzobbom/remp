# Traceability report for architecture.md

This report shows how [`architecture.md`](../architecture.md), "Architecture — Updated Draft v2", was split into `docs/` on 2026-12-01. `architecture.md` was not modified. It is kept as the historical source, and `docs/` is now the source of truth. `§N.N` refers to a section of `architecture.md`.

## Method

- **Classification.** Each statement was classified as Accepted, Proposed, Open, or Future, using the rules in [docs/README.md](README.md#statement-status).
- **Modal verbs.** The source's must, should, will, and may were kept. No decision, requirement, number, or technology choice was added, changed, or made stronger.
- **Gaps and contradictions.** Where the source is incomplete, ambiguous, or contradicts itself, an open decision was recorded instead of resolving it.
- **One home per kind of content:**
  - Requirements state what must hold.
  - ADRs state what was decided and why.
  - Architecture documents explain how the parts work, and link to the ADRs and requirements.
  - [decisions/README.md](decisions/README.md#open-decisions) holds every open decision.
  - The [roadmap](implementation/roadmap.md) holds all future direction.
- **Standards.** Where `architecture.md` restates a general engineering standard, the REMP document keeps only the part specific to REMP and links to the standard.

The **Treatment** column in the table below uses these terms:

| Treatment | Meaning |
|---|---|
| Transferred | The content was carried over. |
| Consolidated | The content was merged with other sections into a single home. |
| Referenced | A general restatement was replaced by a link to the engineering standards. |
| Replaced | The content described the source document itself. |

## Section mapping

| Section of architecture.md | Destination | Treatment | Notes |
|---|---|---|---|
| Reliable Edge Monitoring Platform (REMP) | [docs/README.md](README.md) | Replaced | The title of the source document. The project name is used throughout `docs/`. |
| Architecture — Updated Draft v2 | [docs/README.md](README.md#where-this-documentation-came-from) | Replaced | The status line ("Architecture review draft") and the purpose line describe the source document. `docs/` is now the source of truth. |
| 1. Project Overview | [Project overview](overview/project-overview.md) | Transferred | Split into "What REMP is" and "What REMP deliberately is not". |
| 1.1 Core objectives | [Project overview](overview/project-overview.md#core-objectives) | Transferred | Coverage is in [Core objectives coverage](#core-objectives-coverage). The wording of objective 3 is OD-37. |
| 1.2 Architectural principles | [System architecture](architecture/system-architecture.md#architectural-principles) | Transferred | Cited as decision drivers in the ADRs. Principles 2, 3, 5, and 8 also became NFR-001, NFR-012, NFR-014, and NFR-013. |
| 2. Repository and Application Structure | [System architecture](architecture/system-architecture.md#repository-and-build-structure); ADR-001 | Transferred | The build-script DSL is OD-39. |
| 2.1 Gradle projects | [Components](architecture/components.md#applications); ADR-001, ADR-002 | Transferred | `system-tests/` is tagged Future. |
| 2.2 Internal modularity | [Components](architecture/components.md#internal-modules); ADR-003; NFR-016 | Transferred, partly referenced | "Not every package or UI concern needs to become a Modulith module" is linked to standards Architecture § Boundaries. |
| 2.3 Shared contracts | [Contracts and messaging](architecture/contracts-and-messaging.md#the-contracts-project); ADR-005; NFR-017 | Transferred | |
| 2.4 Target Technology Stack | [Technology stack](architecture/technology-stack.md); ADR-006 and the technology ADRs | Transferred | The SQLite (V2) and AWS rows are tagged Future (OD-35). |
| Technology selection principles | [Technology stack](architecture/technology-stack.md#technology-selection-principles) | Transferred, partly referenced | "Avoid adding infrastructure solely for the sake of using another technology" is linked to the standards. "Support a specific learning objective" is part of deviation D1. |
| 3. High-Level System Architecture | [System architecture](architecture/system-architecture.md#applications-and-main-flow) | Consolidated | The diagram was redrawn with the elements of §3 plus the topic names (§5.3) and Central's modules (§6). |
| 3.1 Application communication | [System architecture](architecture/system-architecture.md#communication); ADR-002, ADR-022; NFR-013 to NFR-015 | Transferred | |
| 3.2 In-process application events | ADR-004; [System architecture](architecture/system-architecture.md#communication) | Transferred, partly referenced | The general distinction between in-process events and integration events is linked to standards Spring § Events and messaging. |
| 4. Edge Application | [Edge](architecture/edge.md) | Transferred | |
| 4.1 Acquisition and measurement simulation | [Edge](architecture/edge.md#acquisition-and-measurement-simulation); ADR-010; FR-001 to FR-005 | Transferred | OD-10, OD-14. |
| 4.2 Acquisition-to-Processing communication | [Edge](architecture/edge.md#acquisition-to-processing-queue); ADR-011; NFR-002 | Transferred | The latest-value view is tagged Future. |
| 4.3 Processing | [Edge](architecture/edge.md#processing); ADR-012, ADR-013; FR-003, FR-004; NFR-018 | Transferred | The content of `ProblemDetected` is Proposed. OD-15, OD-34. |
| 4.4 Processing-to-Publishing communication | [Edge](architecture/edge.md#processing-to-publishing-hand-off); ADR-012 to ADR-014; NFR-001, NFR-003 to NFR-006; [Reliability model](architecture/reliability-model.md#buffering-points) | Transferred | Waiting for the send result and using virtual threads are Proposed ("may"). |
| 4.5 Runtime configuration and control | [Edge](architecture/edge.md#runtime-configuration-and-control); ADR-016; FR-007 to FR-009, FR-024; NFR-021 | Transferred | The endpoints are Proposed. OD-01, OD-22. |
| 4.6 Edge buffering, failure, and overload behaviour | [Edge](architecture/edge.md#buffering-failure-and-overload-behaviour); ADR-011; NFR-002, NFR-004, NFR-005; [roadmap V2](implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation) | Consolidated | Merged with §11.1 to §11.3. The durable spool is Future. |
| 4.7 Throughput imbalance and recovery | [Reliability model](architecture/reliability-model.md#backpressure-and-recovery); ADR-015; NFR-012 | Transferred | Adaptive control and load shedding are Future. |
| 4.8 Operational states | [Edge](architecture/edge.md#operational-states); NFR-025 | Transferred as Proposed | OD-29. |
| 5. Shared Contracts and Event Model | [Contracts and messaging](architecture/contracts-and-messaging.md) | Transferred | Heading only. |
| 5.1 MonitoringEvent | [Contracts and messaging](architecture/contracts-and-messaging.md#monitoringevent); ADR-007 (key), ADR-014 (`eventId`); NFR-006 | Transferred | The fields are Proposed. OD-02, OD-15 to OD-18. |
| 5.2 DemoEvent | [Contracts and messaging](architecture/contracts-and-messaging.md#demoevent); ADR-009; FR-027 | Transferred | The examples are Proposed. OD-23. |
| 5.3 Kafka topics | [Contracts and messaging](architecture/contracts-and-messaging.md#kafka-topics); ADR-007, ADR-020 | Transferred | The DLT replay workflow is OD-07. |
| 5.4 Schema evolution | ADR-005; NFR-020; [Contracts and messaging](architecture/contracts-and-messaging.md#schema-evolution) | Transferred | OD-02, OD-17. |
| 6. Central Application | [Central](architecture/central.md); [Components](architecture/components.md#internal-modules); ADR-018; NFR-019 | Transferred | |
| 6.1 Persistence technology | ADR-017; [Central](architecture/central.md#persistence-technology) | Transferred, partly referenced | The general choice between plain SQL and an ORM is linked to standards Persistence § SQL and ORM. |
| 6.2 Initial data model | [Central](architecture/central.md#data-model); FR-013 | Transferred | Seeding is Proposed. OD-03. |
| 6.3 Idempotent persistence | [Central](architecture/central.md#idempotent-persistence); ADR-019; NFR-008 | Transferred | An Inbox table is Future. |
| 6.4 Validation responsibilities | ADR-018; FR-011; [Central](architecture/central.md#validation) | Transferred, partly referenced | The rules for database constraints and layered validation are linked to standards Persistence and Domain Modeling. OD-16, OD-32, OD-38. |
| 6.5 Kafka consumer and acknowledgement order | [Central](architecture/central.md#consumption-and-acknowledgement-order); ADR-019; FR-010; NFR-007, NFR-011 | Transferred | Sequence diagram added. OD-06. |
| 6.6 Retry and dead-letter handling | ADR-020; NFR-009, NFR-010; [Central](architecture/central.md#retry-and-dead-letter-handling) | Transferred, partly referenced | The general retry rules are linked to standards Resilience § Retries. OD-05, OD-07, OD-12, OD-20. |
| 6.7 Kafka partitions and scaling | [Central](architecture/central.md#partitions-and-scaling); ADR-007 | Transferred | The demonstration steps are Proposed. OD-19, OD-31. |
| 6.8 Kafka broker topology | ADR-008; [Contracts and messaging](architecture/contracts-and-messaging.md#broker-topology) | Transferred | A replicated deployment across several hosts is Future. |
| 6.9 Central runtime controls | [Central](architecture/central.md#runtime-controls); ADR-016; FR-014 | Transferred | The example operations are Proposed. OD-30. |
| 7. Demo UI Application | [Demo UI](architecture/demo-ui.md); ADR-021, ADR-022 | Transferred | |
| 7.1 Browser communication | [Demo UI](architecture/demo-ui.md#browser-communication); ADR-021; FR-015 to FR-017 | Transferred | WebSockets are Future. OD-28. |
| 7.2 State projection and health | ADR-022; [Demo UI](architecture/demo-ui.md#state-projection-and-health); FR-016, FR-018, FR-019 | Transferred | |
| 7.3 Dashboard content | FR-020, FR-021; [Demo UI](architecture/demo-ui.md#dashboard) | Transferred | OD-08, OD-24, OD-27. |
| 7.4 Activity log and event history | FR-022, FR-023, FR-025; [Demo UI](architecture/demo-ui.md#activity-log-and-event-history) | Transferred | The example entries are Proposed. OD-25, OD-40. |
| 7.5 Controls and failure injection | [Demo UI](architecture/demo-ui.md#controls-and-failure-injection); ADR-016; FR-026; NFR-015 | Transferred | The list of controls is Proposed. OD-11, OD-26. |
| 8. Observability | [Observability](architecture/observability.md); ADR-023 | Transferred | |
| 8.1 Instrumentation | ADR-023; NFR-022 to NFR-024; [Observability](architecture/observability.md#instrumentation) | Transferred, partly referenced | The basics of structured logging are linked to standards Observability § Logs. Prometheus and Grafana are Future. |
| 8.2 Edge metrics | [Observability](architecture/observability.md#edge-metrics); FR-020 | Transferred as Proposed | OD-08. |
| 8.3 Central metrics | [Observability](architecture/observability.md#central-metrics); NFR-026 | Transferred as Proposed | OD-08, OD-24. |
| 8.4 Health semantics | [Observability](architecture/observability.md#health-semantics); ADR-023; NFR-025; FR-019 | Transferred, partly referenced | Liveness and readiness are linked to standards Observability § Health and readiness. |
| 9. Deployment and Infrastructure | [Deployment](architecture/deployment.md) | Transferred | Heading only. |
| 9.1 Initial deployment | [Deployment](architecture/deployment.md#initial-deployment); ADR-025; NFR-027, NFR-028 | Transferred, partly referenced | Environment-based configuration is linked to standards Spring § Configuration. |
| 9.2 CI/CD and hosting | ADR-026; NFR-030; [Deployment](architecture/deployment.md#delivery-and-hosting) | Transferred | OD-13, OD-32. |
| 9.3 Per-visitor environments | ADR-027; NFR-029; [Deployment](architecture/deployment.md#per-visitor-environments) | Transferred | The per-visitor design is Future. |
| 9.4 Reset and idle lifecycle | FR-028; [Deployment](architecture/deployment.md#reset-and-idle-lifecycle) | Transferred | The reset mechanism is OD-09. The session lifecycle is Future. |
| 10. Failure Demonstrations | FR-029 to FR-039; [V1 phase 6](implementation/v1-reliable-event-pipeline/phase-6-failure-demonstrations.md) | Transferred as requirements | OD-26. |
| 11. Reliability Guarantees and Limitations | [Reliability model](architecture/reliability-model.md) | Transferred | Heading only. |
| 11.1 V1 guarantees and intended behaviour | NFR-001 to NFR-013; [Reliability model](architecture/reliability-model.md#delivery-path) | Consolidated | Merged with the matching statements in §4.4 to §4.6, §6.3, §6.5, §6.6, and §7. |
| 11.2 Explicit V1 limitations | [Reliability model](architecture/reliability-model.md#v1-limitations); the consequences sections of the related ADRs | Transferred | |
| 11.3 Future durability direction | [Roadmap](implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation) | Consolidated | Merged with §4.6 and §12 (V2, V3). OD-35. |
| 12. Architectural Evolution | [Roadmap](implementation/roadmap.md) | Transferred | |
| V1 — Reliable Edge-to-Central Event Pipeline | [Roadmap V1](implementation/roadmap.md#v1--reliable-edge-to-central-event-pipeline); [V1 plan](implementation/v1-reliable-event-pipeline/plan.md) | Consolidated | The architecture list became the plan's scope. The reliability characteristics became NFR-001 to NFR-013 and the V1 limitations. |
| V2 — Durable Edge Storage and Offline Operation | [Roadmap V2](implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation) | Transferred as Future | OD-35, OD-36. |
| V3 — Distributed Persistence and Stronger System-Wide Reliability | [Roadmap V3](implementation/roadmap.md#v3--distributed-persistence-and-stronger-system-wide-reliability) | Transferred as Future | |
| Deployment evolution | [Roadmap](implementation/roadmap.md#deployment-evolution); ADR-025 (V1) | Transferred | AWS is OD-35. |
| 13. Open Architectural Decisions | [Decisions](decisions/README.md#open-decisions) (OD-01 to OD-11) | Transferred | The closing rule is quoted there. |
| 14. V1 Architectural Principles — Summary | [Section 14 summary](#section-14-summary) | Consolidated | Not repeated. Each item is mapped to its home. |

## Consolidations

These statements appear more than once in `architecture.md`. Each one was given a single home.

| Topic | Source sections | Home |
|---|---|---|
| Edge buffering policy and guarantees | §4.2, §4.4, §4.6, §11.1, §12 (V1) | NFR-001 to NFR-005; [Edge](architecture/edge.md#buffering-failure-and-overload-behaviour); ADR-011 |
| Durable Edge storage | §2.4 (SQLite row), §4.6, §11.3, §12 (V2) | [Roadmap V2](implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation) |
| Transactional outbox | §11.3, §12 (V3) | [Roadmap V3](implementation/roadmap.md#v3--distributed-persistence-and-stronger-system-wide-reliability) |
| Acknowledgement after commit and idempotent persistence | §6.3, §6.5, §11.1, §11.2, §14 | ADR-019; NFR-007, NFR-008, NFR-011 |
| Explicit, observable reduction or loss of data | §1.2, §4.7, §14 | NFR-012 |
| Independence of the Demo UI | §1.2, §3.1, §7, §11.1, §14 | ADR-022; NFR-013 |
| V1 limitations | §4.2, §4.6, §6.8, §11.2, §12 (V1) | [Reliability model](architecture/reliability-model.md#v1-limitations) |
| High-level diagram | §3, with §5.3 and §6 | [System architecture](architecture/system-architecture.md#applications-and-main-flow) |
| Manual controls versus adaptive control | §4.7, §11.2, §14 | ADR-015 |

## Standards referenced instead of copied

| Statement in architecture.md | Kept in REMP's docs | Linked standard |
|---|---|---|
| §2.2: not every package or UI concern needs to become a module | The module list and the use of Spring Modulith | [Architecture § Boundaries](../../engineering-standards/principles/architecture.md#boundaries) |
| §2.4: avoid adding infrastructure solely for the sake of using another technology | The other REMP-specific selection principles | [Architecture § Modularity and distributed systems](../../engineering-standards/principles/architecture.md#modularity-and-distributed-systems), [Dependencies](../../engineering-standards/principles/dependencies.md) |
| §3.2: in-process events versus a message broker | REMP's rules for using events and APIs (ADR-004) | [Spring § Events and messaging](../../engineering-standards/stacks/spring.md#events-and-messaging) |
| §6.1: choosing JDBC over an ORM | REMP's choice and its rationale (ADR-017) | [Persistence § SQL and ORM](../../engineering-standards/principles/persistence.md#sql-and-orm) |
| §6.4: Persistence enforces database integrity constraints | Ownership of acceptance policy by Ingestion (ADR-018) | [Persistence § Schema and integrity](../../engineering-standards/principles/persistence.md#schema-and-integrity), [Domain Modeling § Layered validation](../../engineering-standards/principles/domain-modeling.md#layered-validation) |
| §6.6: retrying transient failures, not permanent ones | REMP's table of failure cases (ADR-020) | [Resilience § Retries](../../engineering-standards/principles/resilience.md#retries) |
| §8.1: structured logs with correlation identifiers | Correlation across Edge, Kafka, and Central (NFR-023) | [Observability § Logs](../../engineering-standards/principles/observability.md#logs) |
| §8.4: liveness versus dependency health | REMP's example of Kafka and Edge (NFR-025) | [Observability § Health and readiness](../../engineering-standards/principles/observability.md#health-and-readiness) |
| §9.1: configuration based on the environment | The coexistence conventions (NFR-028) | [Spring § Configuration](../../engineering-standards/stacks/spring.md#configuration) |
| §1.2, principle 6: the simplest mechanism | The principle itself | [README § Core philosophy](../../engineering-standards/README.md#core-philosophy) |

## Left out

Nothing that describes REMP was left out.

- **Not carried over.** The title, draft label, status, and purpose lines describe `architecture.md` itself, and [docs/README.md](README.md) replaces them. The §14 list is not repeated; [Section 14 summary](#section-14-summary) maps it instead.
- **Redrawn.** The §3 diagram was redrawn. All of its elements are kept, and the topic names and Central's modules were added.

## Core objectives coverage

| Objective (§1.1) | Covered by |
|---|---|
| Simulate multiple independently deployable Edge applications | ADR-002; NFR-014, NFR-027 |
| Model continuous acquisition and local anomaly detection | ADR-010; FR-001 to FR-005 |
| Publish only detected problem events to Kafka | FR-005, FR-006; wording is OD-37 |
| Reliably ingest, validate, and persist events centrally | FR-010 to FR-013; NFR-007 to NFR-011; ADR-017 to ADR-020 |
| Demonstrate bounded buffering, backpressure, retries, idempotency, and recovery | NFR-001 to NFR-009; FR-029 to FR-039; ADR-011 to ADR-015 |
| Expose meaningful operational metrics and health information | NFR-022 to NFR-026; FR-019, FR-020; ADR-023 |
| Provide an interactive UI for configuration and failure injection | FR-015 to FR-026; ADR-016, ADR-021, ADR-022 |
| Keep the initial system understandable and deployable without unnecessary infrastructure | A decision driver in ADR-001, ADR-025, and ADR-027, and reflected in the [technology selection principles](architecture/technology-stack.md#technology-selection-principles). It has no requirement of its own because it cannot be verified as stated. |

## Section 14 summary

| # | Item in §14 (abridged) | Home |
|---|---|---|
| 1 | Acquisition, processing, and publishing are separate responsibilities in Edge | ADR-003; [Components](architecture/components.md#internal-modules) |
| 2 | A bounded FIFO queue connects Acquisition and Processing | ADR-011; NFR-001, NFR-002 |
| 3 | Processing announces detected problems through an internal application event | ADR-012; FR-004 |
| 4 | Publishing uses a bounded queue and dedicated workers for Kafka I/O | ADR-012, ADR-013 |
| 5 | Virtual threads may be used for blocking I/O workers; CPU-bound processing uses bounded parallel workers | ADR-013 |
| 6 | Only abnormal measurements become MonitoringEvents | FR-005; ADR-010 |
| 7 | Central validates messages before persisting them | FR-011; ADR-018 |
| 8 | PostgreSQL uniqueness and idempotent inserts protect against duplicate delivery | NFR-008; ADR-019 |
| 9 | Kafka offsets are acknowledged only after database persistence succeeds | NFR-007; ADR-019 |
| 10 | The Demo UI is an independent observer and controller, outside the critical pipeline | ADR-022; NFR-013 |
| 11 | Backpressure prevents unbounded accumulation, but recovery needs spare capacity or less producer throughput | [Reliability model](architecture/reliability-model.md#backpressure-and-recovery); ADR-015 |
| 12 | Any intentional reduction or loss of data is explicit, measurable, and visible | NFR-012 |
| 13 | V1 prefers bounded in-memory behaviour over premature durable buffering and automatic control | ADR-011, ADR-015 |
| 14 | Future phases add capabilities without changing the core application boundaries | NFR-031; [Roadmap](implementation/roadmap.md) |
| 15 | Progressive evolution from V1 to V2 to V3 on top of the existing boundaries | NFR-031; [Roadmap](implementation/roadmap.md) |

## Statements not classified as Accepted

**Proposed** (marked where they appear):

- §4.3: the content of `ProblemDetected`.
- §4.4: whether a worker waits for the send result, and whether Publishing workers use virtual threads.
- §4.5: the candidate endpoints, and notifying modules with an application event after a change.
- §4.8: the operational states.
- §5.1: the MonitoringEvent fields.
- §5.2: the example DemoEvents.
- §6.2: seeding the registries.
- §6.7: the steps of the scaling demonstration.
- §6.9: the example control operations.
- §7.4: the example activity-log entries.
- §7.5: the list of controls.
- §8.2 and §8.3: the candidate metrics.

**Future** (listed in the [roadmap](implementation/roadmap.md)):

- §2 and §2.1: `system-tests/`.
- §2.4: SQLite and AWS.
- §4.2: the latest-value view.
- §4.6 and §11.3: the durable spool.
- §4.7: adaptive control and load shedding.
- §5.3: the DLT replay workflow.
- §6.3: an Inbox table.
- §6.8: replicated Kafka.
- §7.1: WebSockets.
- §8.1: Prometheus and Grafana.
- §9.3 and §9.4: per-visitor environments and their lifecycle.
- §12: V2, V3, and deployment evolution.

**Open:** OD-01 to OD-40 in [decisions/README.md](decisions/README.md#open-decisions).

**Left to implementation, but not open decisions:**

- The choice between `JdbcClient` and `NamedParameterJdbcTemplate` (§6.1). This is a follow-up item in ADR-017.
- Versions and individual dependencies (§2.4). This is a follow-up item in ADR-006.

## Unresolved ambiguities

The gaps, ambiguities, and contradictions found in `architecture.md` are recorded as open decisions. Full text, sources, and priorities are in [decisions/README.md](decisions/README.md#open-decisions). This table shows them as they stood when `docs/` was derived. Decisions settled since then are listed under [Resolved decisions](decisions/README.md#resolved-decisions).

| ID | Kind | Summary |
|---|---|---|
| OD-12, OD-13 | Deferred | §6.6 and §9.2 leave failure classification and the CI/CD workflow to implementation. §13 does not list them. |
| OD-14 | Ambiguity | How anomaly probability and the threshold interact |
| OD-15 | Gap | Deriving event type, severity, metric, and unit |
| OD-16 | Ambiguity | Event types: enum in `contracts`, or the EventType catalog |
| OD-17 | Gap | Serialization format and schema registry |
| OD-18 | Ambiguity | Whether events must stay in order per Edge |
| OD-19 | Ambiguity | How events spread across partitions when there are few Edges |
| OD-20 | Gap | What Central does when retries for a transient failure are exhausted |
| OD-21 | Gap | Edge terminal publication failure |
| OD-22 | Gap | What Edge does with queued work when it stops |
| OD-23 | Gap | DemoEvent publishing while Kafka is down |
| OD-24 | Gap | Where the dashboard gets its data |
| OD-25 | Gap | Event-history API and scope |
| OD-26 | Gap | Injecting failures that the §7.5 controls do not cover |
| OD-27 | Ambiguity | What "current demo session" means |
| OD-28 | Gap | How the Demo UI finds and addresses Edge instances |
| OD-29 | Ambiguity | Operational states are Proposed but other parts rely on them |
| OD-30 | Ambiguity | Pause/resume versus stop/restart |
| OD-31 | Ambiguity | Several Central instances in V1 |
| OD-32 | Gap | Security model |
| OD-33 | Gap | Retention and topic sizing |
| OD-34 | Ambiguity | Status of the artificial processing delay |
| OD-35 | Contradiction | How certain SQLite and AWS are |
| OD-36 | Contradiction | V2 delivery confirmation: from Central, or from the broker |
| OD-37 | Contradiction | "Only problem events to Kafka" versus DemoEvents |
| OD-38 | Gap | Other business acceptance rules |
| OD-39 | Ambiguity | Gradle build-script DSL |
| OD-40 | Ambiguity | Where the activity-log entry for a command comes from |

## Candidate deviations not recorded

These candidates were reviewed against the engineering standards and not recorded as deviations. Each one stays open until the related decision is made. D1 is recorded in [docs/README.md](README.md#deviations-from-engineering-standards). Since then, D2 was settled by following the standard ([OD-01](decisions/README.md#open-decisions)), and D3 and D4 were recorded in [docs/README.md](README.md#deviations-from-engineering-standards) with [ADR-032](decisions/ADR-032-security-model-for-the-public-demo.md).

| # | Standard | Candidate conflict | Tracked as |
|---|---|---|---|
| D2 | [API Design § Versioning and compatibility](../../engineering-standards/principles/api-design.md#versioning-and-compatibility) (`/api/v1/...`, Established), and [§ Resources and paths](../../engineering-standards/principles/api-design.md#resources-and-paths) | The candidate Edge endpoints (§4.5) have no version segment and use a singular noun. They are only candidates, and the REST schemas are open. | OD-01 |
| D3 | [Security § Authentication and authorization](../../engineering-standards/principles/security.md#authentication-and-authorization) and [§ Communication and infrastructure](../../engineering-standards/principles/security.md#communication-and-infrastructure) | Anonymous visitors control a shared demo that is publicly exposed (§9.2, §9.3), and no model for authentication or authorisation is defined. | OD-32 |
| D4 | [Security § Data ownership and access control](../../engineering-standards/principles/security.md#data-ownership-and-access-control): client-supplied identity MUST NOT be trusted without verification | Central authorises an Edge by the `edgeId` inside the message (§6.4), and the source does not say how producers are authenticated. | OD-32 |
