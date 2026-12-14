# Decisions

This page lists REMP's architecture decisions, the decisions that are still open, and the open decisions resolved since. A reference like `§N.N` points to a section of [`architecture.md`](../../architecture.md), the historical source this first set of decisions was derived from.

## Architecture Decision Records

The ADRs follow the [ADR template](../../../engineering-standards/templates/adr.md) of the engineering standards, with one extra metadata line, **Source**, that cites the `architecture.md` sections each decision comes from, or the open decision it resolves. In the ADRs derived from `architecture.md`, any section the source does not support says "Not documented in the source."

| ADR | Decision | Status | Date |
|---|---|---|---|
| [ADR-001](ADR-001-monorepo-gradle-multi-project.md) | Monorepo with a Gradle multi-project build | Accepted | 2026-12-01 |
| [ADR-002](ADR-002-independently-deployable-applications.md) | Three independently deployable applications | Accepted | 2026-12-01 |
| [ADR-003](ADR-003-spring-modulith-module-boundaries.md) | Spring Modulith for internal module boundaries | Accepted | 2026-12-01 |
| [ADR-004](ADR-004-intra-application-communication.md) | Module APIs and synchronous application events inside an application | Accepted | 2026-12-01 |
| [ADR-005](ADR-005-contracts-project-scope.md) | `contracts` holds only external message contracts | Accepted | 2026-12-01 |
| [ADR-006](ADR-006-java-spring-boot-platform.md) | Java 25 and Spring Boot as the application platform | Accepted | 2026-12-01 |
| [ADR-007](ADR-007-kafka-edge-to-central-transport.md) | Kafka as the Edge-to-Central transport | Accepted | 2026-12-01 |
| [ADR-008](ADR-008-single-kafka-broker.md) | A single Kafka broker in V1 | Accepted | 2026-12-01 |
| [ADR-009](ADR-009-separate-demo-events.md) | DemoEvents separate from MonitoringEvents | Accepted | 2026-12-01 |
| [ADR-010](ADR-010-simulated-acquisition.md) | Simulated acquisition with one representative value per DAQ chunk | Accepted | 2026-12-01 |
| [ADR-011](ADR-011-bounded-queues-blocking-backpressure.md) | Bounded in-memory queues with blocking backpressure | Accepted | 2026-12-01 |
| [ADR-012](ADR-012-processing-to-publishing-hand-off.md) | Hand-off from Processing to Publishing | Accepted | 2026-12-01 |
| [ADR-013](ADR-013-bounded-worker-pools.md) | Bounded worker pools for Processing and Publishing | Accepted | 2026-12-01 |
| [ADR-014](ADR-014-publishing-owns-events-until-confirmed.md) | Publishing owns each event until Kafka confirms it | Accepted | 2026-12-01 |
| [ADR-015](ADR-015-manual-capacity-controls.md) | Manual capacity controls, without adaptive control or load shedding, in V1 | Accepted | 2026-12-01 |
| [ADR-016](ADR-016-runtime-control-through-public-apis.md) | Runtime configuration and control through the owning application's public API | Accepted | 2026-12-01 |
| [ADR-017](ADR-017-postgresql-spring-jdbc-flyway.md) | PostgreSQL with Spring JDBC and Flyway for Central persistence | Accepted | 2026-12-01 |
| [ADR-018](ADR-018-validation-before-persistence.md) | Central validates events against its registries before persisting them | Accepted | 2026-12-01 |
| [ADR-019](ADR-019-at-least-once-idempotent-persistence.md) | At-least-once consumption with idempotent persistence | Accepted | 2026-12-01 |
| [ADR-020](ADR-020-retry-and-dead-letter-handling.md) | Retry transient failures and dead-letter permanently invalid messages | Accepted | 2026-12-01 |
| [ADR-021](ADR-021-demo-ui-technology.md) | Demo UI built with Spring MVC, Thymeleaf, Vanilla JavaScript, and SSE | Accepted | 2026-12-01 |
| [ADR-022](ADR-022-demo-ui-independent-observer.md) | Demo UI as an independent observer and controller | Accepted | 2026-12-01 |
| [ADR-023](ADR-023-observability-instrumentation.md) | Observability with Actuator, Micrometer, and structured logs | Accepted | 2026-12-01 |
| [ADR-024](ADR-024-testing-toolset.md) | Testing with JUnit 5, Testcontainers, and Spring Modulith testing | Accepted | 2026-12-01 |
| [ADR-025](ADR-025-docker-compose-deployment.md) | Deployment with Docker and Docker Compose | Accepted | 2026-12-01 |
| [ADR-026](ADR-026-delivery-and-hosting.md) | Delivery and hosting with GitHub Actions, GHCR, a Hostinger VPS, and Nginx | Accepted | 2026-12-01 |
| [ADR-027](ADR-027-shared-demo-environment.md) | One shared demo environment in V1 | Accepted | 2026-12-01 |
| [ADR-028](ADR-028-event-type-and-severity-enums.md) | Event types and severities are enums in `contracts`, checked by Central | Accepted | 2026-12-01 |
| [ADR-029](ADR-029-severity-thresholds-drive-simulation-and-detection.md) | Severity thresholds drive both simulation and detection | Accepted | 2026-12-01 |
| [ADR-030](ADR-030-demo-ui-collects-dashboard-data.md) | The Demo UI collects the dashboard data itself | Accepted | 2026-12-01 |
| [ADR-031](ADR-031-failure-injection.md) | Failure injection through fault commands and Toxiproxy | Accepted | 2026-12-01 |
| [ADR-032](ADR-032-security-model-for-the-public-demo.md) | Security model for the public demo | Accepted | 2026-12-01 |
| [ADR-033](ADR-033-json-message-serialization.md) | JSON message serialization without a schema registry | Accepted | 2026-12-14 |
| [ADR-034](ADR-034-message-schemas-and-evolution-policy.md) | MonitoringEvent and DemoEvent schemas, and the schema-evolution policy | Accepted | 2026-12-14 |
| [ADR-035](ADR-035-central-failure-classification-and-retry.md) | Central classifies failures by cause and retries transient ones without an attempt limit | Accepted | 2026-12-14 |
| [ADR-036](ADR-036-edge-terminal-publication-failures.md) | Edge terminal publication failures | Accepted | 2026-12-14 |
| [ADR-037](ADR-037-gradle-kotlin-dsl-and-shared-build-configuration.md) | Gradle Kotlin DSL, a version catalog, and convention plugins | Accepted | 2026-12-14 |
| [ADR-038](ADR-038-ci-cd-pipeline.md) | CI/CD pipeline | Accepted | 2026-12-14 |
| [ADR-039](ADR-039-branching-strategy.md) | Branching strategy and commit messages | Accepted | 2026-12-14 |

## Open decisions

`architecture.md` leaves these decisions for implementation design or later review:

> These decisions should be made when the relevant implementation details are designed, without changing the agreed architectural boundaries unless new evidence justifies it. (§13)

To resolve one, record significant decisions as described in [Architecture § Decisions](../../../engineering-standards/principles/architecture.md#decisions) in the engineering standards, record other resolutions in the document that owns the topic, and then move the item to [Resolved decisions](#resolved-decisions). IDs are never reused.

**Origin** says where each item comes from:

- **§13:** listed among the open decisions in §13.
- **Deferred:** the text defers it to implementation, but §13 does not list it.
- **Gap:** something the source does not say.
- **Ambiguity:** something it says unclearly.
- **Contradiction:** statements that disagree.

**Priority:**

- **H:** affects V1 architecture or delivery semantics.
- **M:** a V1 implementation detail.
- **L:** wording, naming, or a later version.

**Affects** names the [V1 plan](../implementation/v1-reliable-event-pipeline/plan.md) phases that need the decision, or V2/V3.

| ID | Open decision | Origin | Sources | Priority | Affects |
|---|---|---|---|---|---|
| OD-01 | Exact Edge and Central REST request and response schemas, including the status endpoints ([ADR-030](ADR-030-demo-ui-collects-dashboard-data.md)) and the fault commands ([ADR-031](ADR-031-failure-injection.md)). The APIs follow the [API Design](../../../engineering-standards/principles/api-design.md#versioning-and-compatibility) conventions (`/api/v1/...`, plural nouns), as agreed on 2026-12-01, so the candidate Edge paths in §4.5 will change. This also covers the configuration name (`chunkRate` in §4.5 and §4.7, "such as `chunkRate` or `acquisitionRate`" in §4.1); and which module owns the Publishing worker count (§4.5 names owners only for acquisition and processing settings). | §13 | §4.1, §4.5, §6.9 | M | Phases 3, 4, 6 |
| OD-03 | Seed data and the registration workflow for Edges and EventTypes, including how an Edge instance gets its `edgeId`. | §13 | §6.2 | M | Phase 4 |
| OD-04 | Exact queue capacities, the defaults of the runtime settings, and the allowed range of each setting. This includes the configured maxima for the Processing and Publishing worker counts, and the default share of each severity level ([ADR-029](ADR-029-severity-thresholds-drive-simulation-and-detection.md)). | §13 | §4.2–§4.5 | M | Phase 3 |
| OD-05 | Exact retry and backoff, Kafka producer timeout, and in-flight request settings. | §13 | §4.4, §4.6, §6.6 | M | Phases 3, 4 |
| OD-06 | Exact Kafka listener acknowledgement mode and error-handler configuration. Both must preserve the rule that the offset is acknowledged only after the commit ([ADR-019](ADR-019-at-least-once-idempotent-persistence.md)). | §13 | §6.5 | M | Phase 4 |
| OD-07 | The DLT replay and inspection workflow. The source says it "can be added later". | §13 | §5.3, §6.6 | L | Later |
| OD-08 | Exact metric names, labels, and sampling and aggregation intervals. The candidate names in §8.2 and §8.3 follow the Prometheus exposition style (`_total`), which differs from how Micrometer names meters. | §13 | §7.3, §8.2, §8.3 | M | Phases 3, 4, 5 |
| OD-09 | Exact reset implementation and the shared-demo idle policy. The source calls reset "desired" but does not say which version it belongs to; it describes an infrastructure-level and an application-level option. | §13 | §9.4 | M | Phase 7 |
| OD-10 | Whether deterministic or seeded-random anomaly generation is preferable. | §13 | §4.1 | M | Phase 3 |
| OD-11 | Whether the Processing and Publishing worker counts are exposed in the initial UI or only through configuration and the API. | §13 | §7.5 | L | Phase 5 |
| OD-13 | Exact server configuration: the VPS, deploy access from CI, and Nginx. The CI/CD workflow was decided on 2026-12-14 in [ADR-038](ADR-038-ci-cd-pipeline.md). | Deferred | §9.2 | M | Phase 7 |
| OD-18 | Whether per-Edge event ordering is a requirement. Several Processing and Publishing workers, as well as retries, can reorder events before they reach Kafka, and the `edgeId` key only preserves the order in which events are sent. V2 lists "ordering guarantees where relevant". | Ambiguity | §4.3, §4.4, §5.1, §12 | M | Phase 3 |
| OD-19 | Events are keyed by `edgeId`, and Compose runs "one or more" Edge containers, so fewer than three partitions may receive events. In that case raising listener concurrency to three may not increase throughput. How many Edge instances does the demonstration need? | Ambiguity | §5.1, §6.7, §9.1 | M | Phases 4, 6 |
| OD-22 | What happens to queued measurements and unpublished events when Edge stops, whether through the `stop` command or a process shutdown. | Gap | §1.2, §4.5, §4.6 | M | Phase 3 |
| OD-23 | How DemoEvent publishing avoids blocking or failing the monitoring pipeline while Kafka is unavailable. | Gap | §1.2, §5.2, §7.2 | M | Phase 5 |
| OD-25 | The event-history view needs Central to expose persisted MonitoringEvents, because the Demo UI must not read Central's database. No such API is described, and the version the view belongs to is not stated. | Gap | §3.1, §7.4, §12 | M | Phase 5 |
| OD-27 | What "the current demo session" means for the dashboard's total-events counter in the single shared V1 environment. | Ambiguity | §7.3, §9.3 | L | Phase 5 |
| OD-28 | How the Demo UI finds and addresses several Edge instances. | Gap | §7.1, §9.1 | M | Phase 5 |
| OD-29 | Edge operational states are only Proposed ("may expose … such as"), yet DemoEvents, the activity log, and `edge_backpressure_transitions_total` depend on Edge entering and leaving backpressure. `DEGRADED` and `BACKPRESSURED` overlap, and neither the transitions nor the criteria for detecting them are defined. | Ambiguity | §4.8, §5.2, §7.4, §8.2 | M | Phases 3, 5 |
| OD-30 | Whether "pausing/resuming consumption" (§6.9) and "stop/restart Central consumption" (§5.2, §7.5, §10) are the same operation. | Ambiguity | §5.2, §6.9, §7.5, §10 | L | Phase 4 |
| OD-31 | Whether V1 runs several Central instances (§6.7 says "then later"; §6.5 and §9.1 say one instance), and whether listener concurrency changes at runtime or through configuration. | Ambiguity | §6.5, §6.7, §9.1 | M | Phase 4 |
| OD-33 | How long persisted MonitoringEvents and Kafka topic data are kept in a long-running shared demo (a high anomaly rate can produce hundreds of events per second, §7.4), and how many partitions `demo.events` and `monitoring.events.dlt` have. V3 lists event retention and archival as a topic. | Gap | §5.3, §7.4, §12 | M | Phase 7 |
| OD-34 | The status of the artificial processing delay. §4.3 says it "may be provided", yet §4.5 lists it in the runtime configuration, §4.7 uses it for the V1 bottleneck demonstration, and the "Processing slowed" scenario relies on it (§10). | Ambiguity | §4.3, §4.5, §4.7, §10 | M | Phase 3 |
| OD-35 | Future technologies are stated with varying certainty. SQLite for V2 appears as "such as" (§4.6), "likely" (§11.3), "Introduce SQLite" (§12), and as a stack row (§2.4). Cloud appears as "AWS (technology choices to be evaluated)" (§2.4) and as "AWS or another cloud platform may be introduced" (§12). Both are treated as Future. | Contradiction | §2.4, §4.6, §11.3, §12 | L | V2, V3 |
| OD-36 | When V2 considers an event delivered: "retried until Central confirms receipt" (§4.6), or "mark them as delivered only after successful broker acknowledgement" (§12). | Contradiction | §4.6, §12 | L | V2 |
| OD-37 | §1.1 says "Publish only detected problem events to Kafka", but Edge also publishes DemoEvents to Kafka (§5.2, §7.1). Does "only" refer to monitoring data alone? | Contradiction | §1.1, §5.2, §7.1 | L | — |
| OD-38 | The "other business acceptance rules" that Ingestion applies are not listed. | Gap | §6.4 | L | Phase 4 |
| OD-40 | Whether the activity-log entry for a user command comes from the target application's HTTP acknowledgement or from a DemoEvent such as "Acquisition configuration changed". | Ambiguity | §5.2, §7.4 | L | Phase 5 |

## Resolved decisions

These open decisions have been settled. Their IDs stay reserved, so older references still lead here.

| ID | Open decision | Origin | Resolved in | Date |
|---|---|---|---|---|
| OD-02 | Exact MonitoringEvent and DemoEvent field names, and the schema-evolution policy. This also covers `receivedAt`: it is listed among the fields of the event that Edge publishes, yet it is "assigned by Central". Is it part of the message or only of the stored record? | §13 | [ADR-034](ADR-034-message-schemas-and-evolution-policy.md) | 2026-12-14 |
| OD-12 | How Central classifies failures as permanent or transient, and its retry counts and backoff. §6.6 leaves these to implementation; §13 lists only the retry and backoff settings. | Deferred | [ADR-035](ADR-035-central-failure-classification-and-retry.md) | 2026-12-14 |
| OD-14 | How the anomaly probability and the threshold together decide whether a measurement is abnormal, and how changing either one affects the event rate. | Ambiguity | [ADR-029](ADR-029-severity-thresholds-drive-simulation-and-detection.md) | 2026-12-01 |
| OD-15 | How a problem's event type, severity, metric, and unit are derived from a simulated value, and which direction "crosses the threshold" means. | Gap | [ADR-029](ADR-029-severity-thresholds-drive-simulation-and-detection.md) | 2026-12-01 |
| OD-16 | Whether event types are a closed enum in `contracts` or values checked against Central's EventType catalog, and how the two are kept consistent. | Ambiguity | [ADR-028](ADR-028-event-type-and-severity-enums.md) | 2026-12-01 |
| OD-17 | The serialization format of Kafka messages, and whether a schema registry is used. The source only requires an explicit schema version. | Gap | [ADR-033](ADR-033-json-message-serialization.md) | 2026-12-14 |
| OD-20 | What Central does when the retries for a transient failure are exhausted, while still acknowledging the offset only after persistence succeeds. | Gap | [ADR-035](ADR-035-central-failure-classification-and-retry.md) | 2026-12-14 |
| OD-21 | What counts as an Edge "explicitly reported terminal failure", what happens to the event, and how the failure is reported. | Gap | [ADR-036](ADR-036-edge-terminal-publication-failures.md) | 2026-12-14 |
| OD-24 | How the Demo UI obtains rates, queue depths, consumer lag, and Kafka and database health for the dashboard, and which application computes consumer lag. | Gap | [ADR-030](ADR-030-demo-ui-collects-dashboard-data.md) | 2026-12-01 |
| OD-26 | How V1 injects the failures that the §7.5 controls do not cover. | Gap | [ADR-031](ADR-031-failure-injection.md) | 2026-12-01 |
| OD-32 | The security model: access control for the public demo, network exposure, Kafka and PostgreSQL credentials, and whether Central can trust the `edgeId` in a message. | Gap | [ADR-032](ADR-032-security-model-for-the-public-demo.md) | 2026-12-01 |
| OD-39 | The Gradle build-script DSL. The repository tree shows `settings.gradle` and `build.gradle`, but no DSL is stated as a decision. | Ambiguity | [ADR-037](ADR-037-gradle-kotlin-dsl-and-shared-build-configuration.md) | 2026-12-14 |
