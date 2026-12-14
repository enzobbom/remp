# Central

Central consumes MonitoringEvents from Kafka, validates them, and persists accepted events in PostgreSQL (§6). Its modules are Ingestion and Persistence ([Components](components.md#internal-modules)). Ingestion calls Persistence through its public module API, not through its repositories or JDBC details ([ADR-018](../decisions/ADR-018-validation-before-persistence.md)). `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## Persistence technology

Central persists to PostgreSQL through Spring JDBC, with Spring transactions and Flyway migrations ([ADR-017](../decisions/ADR-017-postgresql-spring-jdbc-flyway.md)). Flyway runs the migrations as the schema owner, and Central runs as a separate database user with only the privileges it needs ([ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md)).

## Data model

Central initially stores (§6.2):

- Edge registry
- EventType catalog, which holds the values of the event-type enum in `contracts` ([ADR-028](../decisions/ADR-028-event-type-and-severity-enums.md))
- Edge-supported event types (which event types each Edge is authorised to emit)
- MonitoringEvent records

**Proposed:** the Edge and EventType registries can be seeded with known demo data for the initial environment (§6.2). The seed data and the registration workflow are open ([OD-03](../decisions/README.md#open-decisions)).

Integrity constraints in the database follow [Persistence § Schema and integrity](../../../engineering-standards/principles/persistence.md#schema-and-integrity) in the engineering standards.

## Idempotent persistence

The database enforces uniqueness on `event_id`. The insert uses PostgreSQL conflict handling (§6.3):

```sql
INSERT INTO monitoring_event (...)
VALUES (...)
ON CONFLICT (event_id) DO NOTHING;
```

When Kafka redelivers a message, the duplicate does not create another row. The stored record also has `received_at`, which Central sets when it first stores the event; it is not part of the message, and a duplicate keeps the first value ([ADR-034](../decisions/ADR-034-message-schemas-and-evolution-policy.md)). That is enough for the only V1 side effect, which is persisting the MonitoringEvent, so V1 needs no separate Inbox table ([ADR-019](../decisions/ADR-019-at-least-once-idempotent-persistence.md)).

## Validation

Ingestion validates each message before asking Persistence to store it. The checks are listed in [FR-011](../requirements/functional-requirements.md) and decided in [ADR-018](../decisions/ADR-018-validation-before-persistence.md). Event type and severity are enums in `contracts`, and an event whose value is outside them fails validation ([ADR-028](../decisions/ADR-028-event-type-and-severity-enums.md)). Central trusts the `edgeId` in an event from an authenticated Edge client, which is recorded as a deviation ([ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md)).

Persistence enforces database integrity constraints, such as not-null, foreign-key, and unique-key rules, but does not decide which messages are accepted (§6.4). The general split of validation across layers is in [Domain Modeling § Layered validation](../../../engineering-standards/principles/domain-modeling.md#layered-validation).

**Open:**
- The other business acceptance rules ([OD-38](../decisions/README.md#open-decisions)).

## Consumption and acknowledgement order

Initial Kafka configuration (§6.5; [ADR-007](../decisions/ADR-007-kafka-edge-to-central-transport.md)):

- Topic: `monitoring.events`
- Three partitions
- Consumer group: `central-ingestion`
- One Central application instance
- Listener concurrency initially set to one

Processing order and failure handling (§6.5, §6.6):

```mermaid
sequenceDiagram
    participant K as Kafka
    participant I as Ingestion
    participant P as Persistence
    participant DB as PostgreSQL
    K->>I: Message from monitoring.events
    I->>I: Deserialize and validate
    alt Permanently invalid message
        I->>K: Route to monitoring.events.dlt
    else Valid message
        I->>P: Store event through the public module API
        P->>DB: Begin transaction
        P->>DB: Insert with ON CONFLICT (event_id) DO NOTHING
        P->>DB: Commit
        alt Commit succeeded, new row or duplicate
            P-->>I: Success
            I->>K: Acknowledge offset
        else Transient database or infrastructure failure
            P-->>I: Failure
            Note over I,K: No acknowledgement, retry per configured policy
        end
    end
```

The order protects against crashes at either point (§6.5):

- **Crash after the acknowledgement but before the commit.** This could lose the event permanently, which is why the offset is acknowledged only after the commit.
- **Crash after the commit but before the offset commit.** Kafka redelivers the message, and the unique event ID with the idempotent insert makes that harmless.

The resulting delivery semantics are at-least-once consumption with idempotent persistence. The rules, including transaction ownership, are decided in [ADR-019](../decisions/ADR-019-at-least-once-idempotent-persistence.md). The acknowledgement mode and error-handler configuration are open ([OD-06](../decisions/README.md#open-decisions)).

## Retry and dead-letter handling

[ADR-020](../decisions/ADR-020-retry-and-dead-letter-handling.md) decides how duplicates, transient failures, and permanently invalid messages are handled, and what the DLT retains.

Failures are classified by cause ([ADR-035](../decisions/ADR-035-central-failure-classification-and-retry.md)):

- **Permanent:** the message itself is the cause, so retrying cannot succeed. This covers a message that cannot be deserialized, an unsupported `schemaVersion`, a validation failure, and a database integrity violation other than the `event_id` conflict. The message goes to the DLT without retrying, keeping its original key and value, with the reason in its headers.
- **Transient:** everything else, including an unavailable database or Kafka, timeouts, and unexpected exceptions. Central retries with exponential backoff and jitter, capped at about 30 seconds, and without an attempt limit. It neither acknowledges the offset nor dead-letters the message while the failure lasts, so the partition stops advancing and consumer lag grows. Database health reports DOWN, liveness stays UP, and consumption continues from the same message when the dependency recovers.

Retrying without an attempt limit is recorded as a deviation in [docs/README.md](../README.md#deviations-from-engineering-standards).

**Open:**
- The exact retry and backoff settings ([OD-05](../decisions/README.md#open-decisions)).
- The DLT replay and inspection workflow ([OD-07](../decisions/README.md#open-decisions)).

## Partitions and scaling

Central starts with three partitions so that consumer concurrency and scaling can be demonstrated (§6.7). Within a single consumer group, no more than three consumers can own partitions at the same time; any extra consumers in that group wait until more partitions are available.

Spring Kafka listener concurrency can create several consumer containers or consumer threads inside one Central instance. With a concurrency of three, that instance has three Kafka consumers in the group (§6.7).

Horizontal scaling means running several Central instances that join the same consumer group. Three consumers in one JVM and three consumers spread across three JVMs can give similar parallelism at the partition level. Separate instances also give independent resource allocation, deployment, and failure isolation (§6.7).

**Proposed** (§6.7): the initial demonstration can raise listener concurrency from one to three, and later run several Central instances.

**Open:**
- Whether several instances are part of V1, and how concurrency is changed ([OD-31](../decisions/README.md#open-decisions)).
- How events spread over the partitions when there are few Edge instances ([OD-19](../decisions/README.md#open-decisions)).

## Runtime controls

Central should expose public control endpoints for the demonstration. The source gives two examples: pausing or resuming consumption, and applying a configurable throughput limit (§6.9; [FR-014](../requirements/functional-requirements.md)). Central owns these operations: it implements and acknowledges each one. The Demo UI never touches Kafka listener internals ([ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md)). Central also has a status endpoint that the Demo UI polls for the dashboard ([ADR-030](../decisions/ADR-030-demo-ui-collects-dashboard-data.md)), and a demo fault command that makes it halt right after its next database commit, before it acknowledges the offset ([ADR-031](../decisions/ADR-031-failure-injection.md)).

**Open:**
- The endpoint schemas ([OD-01](../decisions/README.md#open-decisions)).
- Whether "pause/resume" and "stop/restart" consumption are the same operation ([OD-30](../decisions/README.md#open-decisions)).

The Kafka broker topology is described in [Contracts and messaging](contracts-and-messaging.md#broker-topology).
