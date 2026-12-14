# Functional requirements

This document lists the behaviour REMP has to provide in V1. Each requirement comes from a statement in [`architecture.md`](../../architecture.md), and `§N.N` refers to the section that states it. A requirement added or changed by a later decision also cites that decision's ADR in the **§** column. Quality attributes and constraints are in the [non-functional requirements](non-functional-requirements.md).

## How to read this document

- **Wording** keeps the modal verb or phrasing the source uses:
  - *must* or *must not*
  - *should*
  - *will*
  - *imperative*: the source gives an instruction
  - *descriptive*: the source states the behaviour as fact
  - a quoted word, such as "desired"

  No requirement is stated more strongly than its source.
- **Notes** link to the open decisions that affect a requirement ([OD-NN](../decisions/README.md#open-decisions)) and to the ADRs behind it. A note also marks a requirement that is **not verifiable as stated**. No thresholds have been added to make such a requirement verifiable.
- **Proposed** marks parts of a requirement that the source gives only as examples or candidates.
- Every requirement applies to V1 unless its notes say otherwise.

## Edge: acquisition and detection

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| FR-001 | Edge generates one representative numeric value for each simulated DAQ chunk, at a configurable acquisition rate expressed in chunks per second (`chunkRate`). | §4.1, §4.5 | descriptive | Configuration name: [OD-01](../decisions/README.md#open-decisions). [ADR-010](../decisions/ADR-010-simulated-acquisition.md) |
| FR-002 | A configurable anomaly probability controls the expected fraction of abnormal chunks. For example, 100 chunks/s with a 5% anomaly probability produces approximately 5 problem events/s over time. | §4.1 | descriptive | **Not verifiable as stated:** no tolerance is given for "approximately". [OD-10](../decisions/README.md#open-decisions). Abnormal means above the lowest severity threshold ([ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)) |
| FR-003 | Processing evaluates each measurement against configurable thresholds, one for each severity level, to identify abnormal conditions. A measurement is abnormal when its value is above the lowest threshold. | §4.3; [ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md) | descriptive | Changed by ADR-029; the source describes a single threshold. |
| FR-004 | When a measurement crosses the threshold, Processing publishes one internal `ProblemDetected` event. V1 models one event per anomalous measurement, with no episode aggregation and no deduplication of consecutive anomalies. | §4.1, §4.3 | descriptive | "Crosses the threshold" means above the lowest threshold ([ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)). [ADR-012](../decisions/ADR-012-processing-to-publishing-hand-off.md) |
| FR-005 | Only abnormal measurements produce MonitoringEvents. Normal measurements stay in the Edge processing pipeline. | §1.1, §4.1 | descriptive | Wording of §1.1: [OD-37](../decisions/README.md#open-decisions) |
| FR-006 | Publishing converts each `ProblemDetected` event into the external `MonitoringEvent` contract and sends it to the `monitoring.events` topic. | §3, §5.3 | descriptive | [ADR-007](../decisions/ADR-007-kafka-edge-to-central-transport.md), [ADR-012](../decisions/ADR-012-processing-to-publishing-hand-off.md) |
| FR-040 | Processing gives each problem the severity of the highest level whose threshold its value is above. | [ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md) | descriptive | Event type and severity are enums ([ADR-028](../decisions/ADR-028-event-type-and-severity-enums.md)). The levels are `WARNING` and `CRITICAL`. |
| FR-041 | The simulator generates values relative to the current thresholds. The anomaly probability is the expected share of values above the lowest threshold, and a configurable share for each severity level sets the expected split of those values across the levels. | [ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md) | descriptive | **Not verifiable as stated:** no tolerance is given, as for FR-002. [OD-10](../decisions/README.md#open-decisions). Default shares: [OD-04](../decisions/README.md#open-decisions) |

## Edge: configuration and control

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| FR-007 | Edge exposes a public HTTP API for configuration and operational commands. | §4.5 | descriptive | The endpoints are **Proposed** ([Edge](../architecture/edge.md#runtime-configuration-and-control)). Schemas: [OD-01](../decisions/README.md#open-decisions) |
| FR-008 | Edge's runtime configuration includes `chunkRate`, `anomalyProbability`, a threshold and a share for each severity level, an optional artificial processing delay, the Processing worker count, and the Publishing worker count. Each worker count stays within a configured maximum. | §4.5; [ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md) | "includes" | The source has a single `threshold`; ADR-029 replaced it with one threshold per severity level and added the shares. Delay: [OD-34](../decisions/README.md#open-decisions). Defaults and allowed ranges: [OD-04](../decisions/README.md#open-decisions) |
| FR-009 | Each Edge command validates its input, delegates to the module that owns the setting or operation, and returns an acknowledgement of success or failure. | §4.5 | should | [ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md) |

## Central

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| FR-010 | Central consumes MonitoringEvents from `monitoring.events` in consumer group `central-ingestion`. | §6.5 | initial configuration | [ADR-007](../decisions/ADR-007-kafka-edge-to-central-transport.md) |
| FR-011 | Before asking Persistence to store a message, Ingestion validates:<br>- its structure and required fields<br>- its schema version<br>- its event type and severity<br>- that the Edge is registered<br>- that the Edge is authorised to emit the event type<br>- the other business acceptance rules | §6.4, §14 | descriptive | Other rules: [OD-38](../decisions/README.md#open-decisions). Event type and severity are enums ([ADR-028](../decisions/ADR-028-event-type-and-severity-enums.md)). [ADR-018](../decisions/ADR-018-validation-before-persistence.md) |
| FR-012 | Central persists accepted MonitoringEvents in PostgreSQL. | §3, §6 | descriptive | [ADR-017](../decisions/ADR-017-postgresql-spring-jdbc-flyway.md), [ADR-019](../decisions/ADR-019-at-least-once-idempotent-persistence.md) |
| FR-013 | Central stores an Edge registry, an EventType catalog, and the event types each Edge is authorised to emit. | §6.2 | descriptive | The EventType catalog holds the values of the event-type enum ([ADR-028](../decisions/ADR-028-event-type-and-severity-enums.md)). Seeding the registries is **Proposed** ("can be seeded"). [OD-03](../decisions/README.md#open-decisions) |
| FR-014 | Central exposes public control endpoints for the demonstration, and it implements and acknowledges its own control operations. The source gives two example operations: pausing/resuming consumption and applying a configurable throughput limit. | §6.9 | should; the operations are examples | [OD-30](../decisions/README.md#open-decisions), [OD-31](../decisions/README.md#open-decisions). [ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md) |

## Demo UI

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| FR-015 | The browser sends commands to the Demo UI over HTTP, and the Demo UI forwards them to the public APIs of Edge or Central. | §7.1 | descriptive | [ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md) |
| FR-016 | The Demo UI consumes DemoEvents and maintains an in-memory projection of relevant system state. | §7.1, §7.2 | descriptive | [ADR-022](../decisions/ADR-022-demo-ui-independent-observer.md) |
| FR-017 | Browsers receive state and activity updates through SSE. | §7.1 | descriptive | [ADR-021](../decisions/ADR-021-demo-ui-technology.md) |
| FR-018 | On startup, the Demo UI queries Edge and Central for their current configuration and health, then rebuilds its live view from the DemoEvents that follow. | §7.2 | should | [ADR-022](../decisions/ADR-022-demo-ui-independent-observer.md) |
| FR-019 | The Demo UI polls the Edge and Central health endpoints over HTTP, independently of DemoEvents. | §7.2, §8.4 | must | [ADR-022](../decisions/ADR-022-demo-ui-independent-observer.md) |
| FR-020 | The dashboard shows these metrics:<br>- acquisition chunks/s<br>- processing chunks/s<br>- problem events detected/s<br>- events published/s<br>- events persisted/s<br>- occupancy and capacity of the measurement queue<br>- occupancy and capacity of the publishing queue<br>- Kafka consumer lag<br>- total events during the current demo session<br>- Edge, Central, Kafka, and database health<br><br>Each queue's depth is shown next to its capacity. | §7.3, §8.2 | "include"; should | Data source: [ADR-030](../decisions/ADR-030-demo-ui-collects-dashboard-data.md). Demo session: [OD-27](../decisions/README.md#open-decisions) |
| FR-021 | The dashboard shows cumulative counters alongside rolling interval rates. | §7.3 | imperative | **Not verifiable as stated:** the interval is not defined ([OD-08](../decisions/README.md#open-decisions)). |
| FR-022 | The activity log shows meaningful user actions and system state transitions. It does not show an entry for every MonitoringEvent that is published or consumed. | §7.4 | must not | The example entries in §7.4 are **Proposed** |
| FR-023 | A user command appears in the activity log only after the target application confirms that it succeeded. | §7.4 | should | [OD-40](../decisions/README.md#open-decisions) |
| FR-024 | The UI displays the configuration that Edge returns, rather than assuming that a requested change succeeded. | §4.5 | should | [ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md) |
| FR-025 | Individual MonitoringEvents are shown in a separate event-history view with filtering and pagination. | §7.4 | "belong in" | Version and data source: [OD-25](../decisions/README.md#open-decisions) |
| FR-026 | The Demo UI provides controls for configuration and failure injection. Each control invokes the public API of the application that owns the setting or operation. V1 provides manual controls for acquisition rate and processing capacity. | §1.1, §4.7, §7.5, §12 | will; must | The full list of controls in §7.5 is **Proposed**. Worker counts in the UI: [OD-11](../decisions/README.md#open-decisions). Injection: [ADR-031](../decisions/ADR-031-failure-injection.md) |

## DemoEvents

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| FR-027 | Edge and Central publish DemoEvents to `demo.events` for meaningful system activity or state transitions. They do not emit a DemoEvent for every MonitoringEvent at high rates. | §5.2, §5.3, §7.1 | must not | The example events in §5.2 are **Proposed**. [OD-23](../decisions/README.md#open-decisions). [ADR-009](../decisions/ADR-009-separate-demo-events.md) |

## Demo environment

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| FR-028 | The demo environment can be reset to its initial state. | §9.4 | "desired" | Mechanism and target version: [OD-09](../decisions/README.md#open-decisions) |

## Failure demonstrations

The source says that V1 should make the system's behaviour under realistic failures observable, and that the UI should show the queue depths, rates, lag, health transitions, and activity events relevant to each scenario (§10). Each requirement below makes one scenario demonstrable in V1, with the expected behaviour stated in §10.

| ID | Scenario | Expected behaviour to demonstrate | Related | Notes |
|---|---|---|---|---|
| FR-029 | Central consumer stopped | Kafka backlog and lag increase while Edge continues publishing until buffers or broker capacity constrain it. | FR-014 | [OD-30](../decisions/README.md#open-decisions) |
| FR-030 | Kafka unavailable | Publishing retries or fails according to policy; the bounded queues fill, and backpressure propagates upstream. | NFR-003, NFR-005 | Injection: [ADR-031](../decisions/ADR-031-failure-injection.md). Terminal failure: [ADR-036](../decisions/ADR-036-edge-terminal-publication-failures.md) |
| FR-031 | Kafka restored | Publishing resumes; the backlog drains if publishing capacity exceeds the incoming event rate. | NFR-004 | Injection: [ADR-031](../decisions/ADR-031-failure-injection.md) |
| FR-032 | Processing slowed | The measurement queue grows, and Acquisition eventually blocks. | NFR-002 | Delay: [OD-34](../decisions/README.md#open-decisions) |
| FR-033 | Processing capacity increased | If the work is parallelisable and resources permit, processing throughput increases and the backlog can drain. | FR-008 | — |
| FR-034 | Acquisition rate reduced | The incoming workload falls, and a backlog may begin to drain. | FR-008 | — |
| FR-035 | Central throughput limited | Consumer lag increases, then decreases when capacity is restored. | FR-014 | — |
| FR-036 | Duplicate MonitoringEvent | Database uniqueness prevents duplicate persistence. | NFR-008 | Injection: [ADR-031](../decisions/ADR-031-failure-injection.md) |
| FR-037 | Invalid MonitoringEvent | The message is rejected and routed to the DLT according to policy. | NFR-010 | Injection: [ADR-031](../decisions/ADR-031-failure-injection.md) |
| FR-038 | Central crashes after the database commit but before the offset commit | Kafka redelivers the message, and idempotent persistence prevents a duplicate row. | NFR-007, NFR-008 | Injection: [ADR-031](../decisions/ADR-031-failure-injection.md) |
| FR-039 | Demo UI stopped | Monitoring and persistence continue independently. | NFR-013 | — |
