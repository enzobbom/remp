# Non-functional requirements

This document lists the quality attributes and constraints REMP has to meet in V1. Each requirement comes from a statement in [`architecture.md`](../../architecture.md), and `§N.N` refers to the section that states it. A requirement added or changed by a later decision cites that decision's ADR in the **§** column. The [functional requirements](functional-requirements.md) explain how to read the **Wording** and **Notes** columns; the same conventions apply here. The known V1 limitations are listed in the [Reliability model](../architecture/reliability-model.md#v1-limitations).

## Boundedness and backpressure

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| NFR-001 | Queues, worker counts, and in-flight operations have explicit limits:<br>- the measurement queue and the Publishing queue have configurable, bounded capacities<br>- the Processing and Publishing worker counts are bounded<br>- in-flight Kafka operations are bounded | §1.2, §4.2–§4.4 | must | Values: [OD-04](../decisions/README.md#open-decisions), [OD-05](../decisions/README.md#open-decisions). [ADR-011](../decisions/ADR-011-bounded-queues-blocking-backpressure.md), [ADR-013](../decisions/ADR-013-bounded-worker-pools.md) |
| NFR-002 | A full queue blocks the stage that feeds it:<br>- a full measurement queue blocks Acquisition<br>- a full Publishing queue blocks the hand-off from Processing<br><br>Queue overflow does not intentionally drop measurements or problem events. | §4.2, §4.4, §4.6, §11.1 | descriptive | [ADR-011](../decisions/ADR-011-bounded-queues-blocking-backpressure.md) |
| NFR-003 | Backpressure travels upstream: from Publishing to Processing, and from there through the measurement queue to Acquisition. If Kafka is completely unavailable, the backpressure eventually reaches Acquisition. | §4.4, §12 | descriptive | [ADR-012](../decisions/ADR-012-processing-to-publishing-hand-off.md) |

## Delivery and data integrity

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| NFR-004 | An event stays owned by Publishing until Kafka confirms successful publication or a terminal failure is explicitly reported. Failed or timed-out attempts are kept for retry or handled by an explicit failure policy. | §4.4, §4.6, §11.1 | must | Terminal failure: [ADR-036](../decisions/ADR-036-edge-terminal-publication-failures.md). [ADR-014](../decisions/ADR-014-publishing-owns-events-until-confirmed.md) |
| NFR-005 | Publishing retries transient Kafka failures according to an explicit, configured policy. | §4.6, §11.1 | descriptive | **Not verifiable as stated** until the policy is defined ([OD-05](../decisions/README.md#open-decisions)). |
| NFR-006 | `eventId` is generated once, when the problem event is created, and is reused across publishing retries. | §4.4, §5.1 | must | [ADR-014](../decisions/ADR-014-publishing-owns-events-until-confirmed.md) |
| NFR-007 | Central commits a Kafka offset only after the database transaction for that message has committed. | §6.5, §11.1 | must | [OD-06](../decisions/README.md#open-decisions). [ADR-019](../decisions/ADR-019-at-least-once-idempotent-persistence.md) |
| NFR-008 | The database enforces uniqueness on `event_id`, and inserts are idempotent, so a duplicate delivery does not create another row. | §6.3, §11.1 | descriptive | [ADR-019](../decisions/ADR-019-at-least-once-idempotent-persistence.md) |
| NFR-009 | When Central meets a transient database or infrastructure failure, it does not acknowledge the message and retries according to the configured policy. | §6.6 | imperative | [OD-05](../decisions/README.md#open-decisions). [ADR-020](../decisions/ADR-020-retry-and-dead-letter-handling.md), [ADR-035](../decisions/ADR-035-central-failure-classification-and-retry.md) |
| NFR-010 | Permanently invalid messages go to `monitoring.events.dlt` instead of being retried indefinitely. The DLT keeps them for inspection and possible later replay. | §5.3, §6.6, §11.1 | descriptive | [OD-07](../decisions/README.md#open-decisions). [ADR-020](../decisions/ADR-020-retry-and-dead-letter-handling.md), [ADR-035](../decisions/ADR-035-central-failure-classification-and-retry.md) |
| NFR-011 | Events move from Kafka to PostgreSQL with at-least-once consumption combined with idempotent persistence. Exactly-once processing across Kafka and PostgreSQL is not promised. | §6.5, §11.2 | descriptive | [ADR-019](../decisions/ADR-019-at-least-once-idempotent-persistence.md) |
| NFR-012 | Any intentional reduction, aggregation, or loss of monitoring data is an explicit policy that is observable and explicitly reported, and critical events are never silently sacrificed. §14 puts it as "explicit, measurable, and visible". | §1.2, §4.7, §14 | must | [ADR-015](../decisions/ADR-015-manual-capacity-controls.md) |

## Independence and boundaries

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| NFR-013 | Edge acquisition and Central persistence continue while the Demo UI is unavailable or stopped. | §1.2, §3.1, §7, §11.1 | must | [ADR-022](../decisions/ADR-022-demo-ui-independent-observer.md) |
| NFR-014 | Edge, Central, and the Demo UI are independently deployable, and they communicate through explicit external interfaces: HTTP APIs and Kafka messages. | §1.2, §2.1, §3.1 | descriptive | [ADR-002](../decisions/ADR-002-independently-deployable-applications.md) |
| NFR-015 | The Demo UI does not reach into another application's internal state or database. Its controls invoke explicit public APIs and never bypass the application that owns the setting or operation. | §3.1, §7.5 | must not; must | [ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md) |
| NFR-016 | Each application enforces its internal module boundaries with Spring Modulith, and architectural verification is part of the build. | §2.2 | will; should | [ADR-003](../decisions/ADR-003-spring-modulith-module-boundaries.md), [ADR-024](../decisions/ADR-024-testing-toolset.md) |
| NFR-017 | `contracts` contains only the types exchanged between applications: no Spring services, repositories, database entities, internal application events, or business logic. Applications do not depend on each other's implementation. | §2.3 | must not; should not | [ADR-005](../decisions/ADR-005-contracts-project-scope.md) |
| NFR-018 | Processing does not depend on Kafka or on the external message contract. | §4.3 | should not | [ADR-012](../decisions/ADR-012-processing-to-publishing-hand-off.md) |
| NFR-019 | Ingestion calls Persistence through its public module API. It does not access Persistence repositories or JDBC implementation details directly. | §6 | must not | [ADR-018](../decisions/ADR-018-validation-before-persistence.md) |
| NFR-020 | Contracts carry an explicit schema version, and their compatibility rules are documented before the message format becomes difficult to change. | §2.3, §5.4 | should | **Not verifiable as stated:** no criterion defines "difficult to change". The compatibility rules are documented in [ADR-034](../decisions/ADR-034-message-schemas-and-evolution-policy.md). |
| NFR-021 | Runtime configuration updates are thread-safe. | §4.5 | must | [ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md) |

## Observability

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| NFR-022 | Applications expose health and metrics through Spring Boot Actuator and Micrometer. | §8.1 | imperative | [ADR-023](../decisions/ADR-023-observability-instrumentation.md) |
| NFR-023 | Logs are structured and carry enough identifiers to correlate activity across Edge, Kafka, and Central. | §8.1 | imperative | **Not verifiable as stated:** "enough identifiers" is not defined. General rules: [Observability § Logs](../../../engineering-standards/principles/observability.md#logs) |
| NFR-024 | Metrics are exposed in a way that would let a Prometheus and Grafana deployment be added later. V1 does not require that deployment. | §8.1 | should | [ADR-023](../decisions/ADR-023-observability-instrumentation.md) |
| NFR-025 | Health reporting distinguishes application liveness from dependency and pipeline health. A dependency failure, such as Kafka being unavailable, is visible without the Edge process being declared dead. | §4.8, §8.4 | imperative | General rules: [Observability § Health and readiness](../../../engineering-standards/principles/observability.md#health-and-readiness). [OD-29](../decisions/README.md#open-decisions) |
| NFR-026 | Kafka consumer lag comes from consumer-group state or suitable instrumentation, not from a simple application counter. | §8.3 | should | The Demo UI reads lag from Kafka ([ADR-030](../decisions/ADR-030-demo-ui-collects-dashboard-data.md)) |

## Deployment and evolution

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| NFR-027 | The initial deployment uses Docker Compose with one or more Edge containers, one Central container, one Demo UI container, one Kafka broker, one PostgreSQL database, and a Toxiproxy container between the Edges and Kafka. | §9.1; [ADR-031](../decisions/ADR-031-failure-injection.md) | descriptive | Toxiproxy was added by ADR-031. [ADR-025](../decisions/ADR-025-docker-compose-deployment.md) |
| NFR-028 | Applications are independently configurable and deployable:<br>- no hardcoded container names<br>- no fixed host ports where they are not required<br>- no globally shared volume names that would stop several Compose deployments from coexisting<br><br>Configuration comes from the environment, and Compose project names are used. | §9.1 | should; imperative | Verified by running two Compose deployments side by side. [ADR-025](../decisions/ADR-025-docker-compose-deployment.md) |
| NFR-029 | Application code, configuration, and deployment conventions stay compatible with future deployment across separate hosts and with future isolated instances. | §2.4, §9.3 | imperative | **Not verifiable as stated** |
| NFR-030 | Delivery follows the intended workflow:<br>1. Gradle build and tests<br>2. Docker image build<br>3. Versioned images published to GHCR<br>4. Deployment to the Hostinger VPS with Docker Compose<br>5. An Nginx reverse proxy with HTTPS | §9.2 | "intended" | Server configuration: [OD-13](../decisions/README.md#open-decisions). [ADR-026](../decisions/ADR-026-delivery-and-hosting.md), [ADR-038](../decisions/ADR-038-ci-cd-pipeline.md) |
| NFR-031 | The architecture supports progressive evolution: each version builds on the existing application boundaries instead of requiring an unnecessary redesign. | §12, §14 | must | **Not verifiable as stated.** [Roadmap](../implementation/roadmap.md) |

## Security

`architecture.md` states no security requirements. These come from later decisions.

| ID | Requirement | § | Wording | Notes |
|---|---|---|---|---|
| NFR-032 | Only the Demo UI is reachable from the internet, through Nginx over HTTPS. Edge, Central, Kafka, PostgreSQL, and all Actuator endpoints are not, and none of them publishes a port on the host. | [ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md) | descriptive | Verified from outside the VPS |
| NFR-033 | Each application connects to Kafka as its own authenticated user, and ACLs allow each user only the topics and consumer-group access it needs. | [ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md) | descriptive | — |
| NFR-034 | Central uses a database user with only the privileges it needs, migrations run as a separate schema owner, and neither is the PostgreSQL superuser. | [ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md) | descriptive | — |
| NFR-035 | The fault commands exist only when a demo setting enables them. | [ADR-031](../decisions/ADR-031-failure-injection.md) | descriptive | — |

## Not specified by the source

`architecture.md` sets no targets in the following areas. None have been added, apart from the security requirements that later decisions introduced:

- **Performance.** The rates in the source are examples, not targets: 100 chunks/s with a 5% anomaly probability (§4.1), and a backlog of 10,000 items (§4.7).
- **Availability.** V1 sets no availability targets. A single Kafka broker and a single PostgreSQL instance are accepted limitations (§11.2). Recovery-point and recovery-time objectives are listed as V3 topics (§12).
- **Security.** No security requirements are stated. [NFR-032 to NFR-035](#security) come from later decisions ([ADR-031](../decisions/ADR-031-failure-injection.md), [ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md)).
- **Data retention.** No retention requirements are stated; see [OD-33](../decisions/README.md#open-decisions).
