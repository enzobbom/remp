# Reliable Edge Monitoring Platform (REMP)
## Architecture — Updated Draft v2

**Status:** Architecture review draft  
**Purpose:** Define the system boundaries, runtime behaviour, reliability model, and demonstrable scope before implementation begins.

---

## 1. Project Overview

The Reliable Edge Monitoring Platform (REMP) is a distributed industrial monitoring system. Multiple Edge applications simulate continuous acquisition, identify abnormal conditions locally, and publish domain events to a Central application through Kafka. Central validates and persists those events. A separate Demo UI visualises the architecture, operational metrics, system activity, and behaviour under failure.

The project is inspired by the continuous monitoring and acquisition aspects of an industrial quality-control system. It deliberately focuses on reliable event handling, backpressure, recovery, observability, and distributed-system behaviour rather than reproducing real acoustic hardware or complex signal processing.

### 1.1 Core objectives

- Simulate multiple independently deployable Edge applications.
- Model continuous acquisition and local anomaly detection.
- Publish only detected problem events to Kafka.
- Reliably ingest, validate, and persist events centrally.
- Demonstrate bounded buffering, backpressure, retries, idempotency, and recovery.
- Expose meaningful operational metrics and health information.
- Provide an interactive UI for configuration and failure injection.
- Keep the initial system understandable and deployable without unnecessary infrastructure.

### 1.2 Architectural principles

1. **Make data flow explicit.** Each stage has a clear responsibility and bounded hand-off to the next stage.
2. **Prefer bounded resources.** Queues, worker counts, and in-flight operations must have explicit limits.
3. **Do not silently discard important monitoring data.** Intentional reduction or loss must be an explicit, observable policy.
4. **Separate domain events from operational telemetry.** Monitoring events, demo activity, and metrics serve different purposes.
5. **Keep applications independently deployable.** Edge, Central, and Demo UI communicate through explicit external interfaces.
6. **Use the simplest mechanism that demonstrates the required engineering concept.** More sophisticated reliability mechanisms can be introduced in later phases.
7. **Distinguish backpressure from recovery.** Backpressure controls accumulation of work; recovery requires restoring a sustainable producer/consumer balance.
8. **Keep the monitoring pipeline independent of the Demo UI.** The UI is an observer and controller, not a critical dependency.

---

## 2. Repository and Application Structure

REMP will use a monorepo with a Gradle multi-project build.

```text
remp/
├── settings.gradle
├── build.gradle
├── gradle.properties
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

### 2.1 Gradle projects

| Project | Responsibility |
|---|---|
| `edge` | Independently deployable Edge Spring Boot application |
| `central` | Independently deployable Central Spring Boot application |
| `demo-ui` | Independently deployable Demo UI Spring Boot application |
| `contracts` | Shared external message contracts only |

The root project owns system-level infrastructure, Docker Compose configuration, deployment scripts, CI workflows, documentation, and orchestration of system-level tests.

A separate Gradle `system` project is not required merely to orchestrate the applications. If cross-application tests become substantial, a `system-tests/` directory may be introduced; whether it needs to be a Gradle project can be decided at that point.

### 2.2 Internal modularity

Each Spring Boot application will use Spring Modulith to enforce internal module boundaries. Internal modules do not need separate Gradle projects.

Modules should expose small public APIs and keep implementation details in internal packages. Architectural verification should be part of the build.

The intended internal structure is:

- **Edge:** Acquisition, Processing, Publishing.
- **Central:** Ingestion, Persistence.
- **Demo UI:** Control, DemoEvents, Health, with Dashboard as the presentation layer.

Not every package or UI concern needs to become a Modulith module. Boundaries should represent meaningful responsibilities and dependencies rather than create ceremony.

### 2.3 Shared contracts

The `contracts` project contains only types exchanged between independently deployable applications, including:

- `MonitoringEvent`
- `DemoEvent`
- Their enums and value objects
- Schema-version information required by those contracts

It must not become a general-purpose shared library. It must not contain Spring services, repositories, database entities, internal application events, or business logic.

Applications may depend on `contracts`, but should not depend on each other's implementation.

---

### 2.4 Target Technology Stack

The project will use the following technology stack. The choices aim to provide practical experience with modern Java backend development, event-driven architecture, distributed systems, persistence, observability, and deployment without introducing unnecessary complexity.

| Area | Technology | Purpose |
|---|---|---|
| Language | Java 25 (LTS) | Primary application language |
| Framework | Spring Boot (Java 25-compatible release) | Application foundation and dependency management |
| Modular architecture | Spring Modulith | Enforce and verify internal module boundaries |
| Build | Gradle | Multi-project build and dependency management |
| API | Spring MVC / REST | Application-to-application and UI command APIs |
| Browser UI | Thymeleaf + Vanilla JavaScript | Interactive demonstration dashboard |
| Live updates | Server-Sent Events (SSE) | Server-to-browser state and activity updates |
| Messaging | Apache Kafka | Edge-to-Central event transport and DemoEvents |
| Database | PostgreSQL | Central event persistence and registry data |
| Data access | Spring JDBC | Explicit SQL and persistence behaviour |
| Database migrations | Flyway | Versioned database schema management |
| Local durable storage (V2) | SQLite | Edge-side persistence and offline event buffering |
| Application metrics | Spring Boot Actuator + Micrometer | Health checks and operational metrics |
| Testing | JUnit 5, Testcontainers, Spring Modulith testing | Unit, integration, architecture, and infrastructure-backed tests |
| Containerisation | Docker | Package independently deployable applications |
| Local/system deployment | Docker Compose | Run and orchestrate the platform |
| CI/CD | GitHub Actions | Automated build, test, image publishing, and deployment |
| Container registry | GitHub Container Registry (GHCR) | Store application images |
| Reverse proxy / HTTPS | Nginx + Certbot | Public access and TLS termination |
| Initial hosting | Hostinger VPS | Host the initial demonstration environment |
| Future cloud deployment | AWS (technology choices to be evaluated) | Exercise deployment across separate machines and cloud infrastructure |

### Technology selection principles

- Prefer established technologies that provide meaningful engineering experience.
- Avoid adding infrastructure solely for the sake of using another technology.
- Keep the initial stack small enough to understand and operate independently.
- Introduce new technologies when they solve a concrete architectural problem or support a specific learning objective.
- Keep application code and configuration compatible with future deployment across separate hosts.

The stack is a target rather than an immutable requirement. Individual versions and dependencies will be selected during implementation, taking compatibility and maintenance into account.

## 3. High-Level System Architecture

```mermaid
flowchart LR
    subgraph E1["Edge instance 1"]
        A1[Acquisition] --> MQ1[(Bounded measurement queue)]
        MQ1 --> P1[Processing]
        P1 --> PE1[ProblemDetected]
        PE1 --> PQ1[(Bounded publishing queue)]
        PQ1 --> PUB1[Publishing workers]
    end

    subgraph E2["Edge instance 2"]
        A2[Acquisition] --> MQ2[(Bounded measurement queue)]
        MQ2 --> P2[Processing]
        P2 --> PE2[ProblemDetected]
        PE2 --> PQ2[(Bounded publishing queue)]
        PQ2 --> PUB2[Publishing workers]
    end

    PUB1 --> K[(Kafka)]
    PUB2 --> K

    K --> I[Central Ingestion]
    I --> DB[(PostgreSQL)]

    E1 -. DemoEvents .-> K
    E2 -. DemoEvents .-> K
    I -. DemoEvents .-> K
    K -. DemoEvents .-> UI[Demo UI]
    UI -->|HTTP commands| E1
    UI -->|HTTP commands| E2
    UI -->|HTTP commands| I
    UI -->|SSE updates| B[Browser]
```

The main monitoring flow is:

1. Acquisition generates representative measurement chunks.
2. Processing evaluates each measurement.
3. Abnormal measurements produce an internal `ProblemDetected` event.
4. Publishing converts the internal event into the external `MonitoringEvent` contract.
5. Publishing sends the event to Kafka.
6. Central Ingestion consumes, validates, and coordinates persistence.
7. Persistence stores accepted events in PostgreSQL.

DemoEvents travel separately from MonitoringEvents, even if they use the same Kafka cluster. The Demo UI also queries application health independently over HTTP.

### 3.1 Application communication

- Internal modules communicate through public module APIs or in-process Spring application events.
- Applications communicate through HTTP APIs and Kafka messages.
- The Demo UI must not reach into another application's internal state or database.
- The Edge and Central applications must continue their monitoring responsibilities if the Demo UI is unavailable.

### 3.2 In-process application events

Spring application events are in-process notifications, not a message broker.

By default, Spring's application event multicaster invokes listeners synchronously in the publisher's thread. Listeners execute as part of the same call path; there is no automatic queue, thread pool, or asynchronous execution.

Use application events when a module needs to announce that something happened and does not need a listener's result. Use a direct module API for commands or queries where the caller needs an acknowledgement or return value.

Asynchronous application-event handling is possible, but requires explicit decisions about executors, ordering, exceptions, shutdown, and backpressure. It should not be assumed merely because application events are used.

High-frequency data transport should use a dedicated producer-consumer mechanism rather than one application event per measurement.

---

## 4. Edge Application

The Edge application simulates a monitoring device and is responsible for acquiring representative measurements, detecting abnormal conditions, and publishing detected problems.

Its internal modules are:

- **Acquisition**
- **Processing**
- **Publishing**

### 4.1 Acquisition and measurement simulation

REMP does not simulate raw acoustic samples or actual DAQ hardware buffers.

A physical DAQ may sample at 48 kHz and deliver chunks containing, for example, 4,800 samples. Edge receives one preprocessed chunk at a time. REMP represents each such chunk with one generated numeric value.

For example, a configured rate of 100 chunks per second means Edge receives 100 representative numeric values per second. Each value conceptually represents one DAQ chunk; it is not an individual raw audio sample.

Configuration should therefore use a name such as `chunkRate` or `acquisitionRate`, measured in chunks per second, rather than `samplingRate`.

The simulation has three distinct rates:

1. **Acquisition rate:** representative chunks generated per second.
2. **Processing rate:** chunks evaluated per second.
3. **Event rate:** abnormal measurements detected and emitted as problem events per second.

Anomaly probability controls the expected fraction of abnormal chunks. For example, 100 chunks/s with a 5% anomaly probability produces approximately 5 problem events/s over time.

Only abnormal measurements produce Kafka MonitoringEvents. Normal measurements remain local to the Edge processing pipeline.

V1 models one event per anomalous measurement. It does not implement episode aggregation, deduplication of consecutive anomalies, FFT, machine learning, or complex signal processing.

The anomaly generator may use seeded random or deterministic behaviour; the exact approach can be chosen during implementation.

### 4.2 Acquisition-to-Processing communication

Acquisition and Processing run independently and communicate through a bounded Java `BlockingQueue<Measurement>`.

- Acquisition generates a measurement and enqueues it.
- Processing consumes measurements in FIFO order and evaluates them.
- Queue capacity is configurable.
- The queue decouples the producer and consumer and absorbs temporary rate differences.
- If the queue is full, Acquisition blocks rather than silently dropping a measurement.

This gives the simulator explicit backpressure. If Processing is slower than Acquisition, the queue fills and Acquisition's effective generation rate falls to the rate at which Processing can accept work.

This is a simulation of controlled producer slowdown, not a complete model of physical DAQ behaviour. Real hardware may continue sampling into a hardware or driver buffer even after the application stops reading. If that buffer fills, an overrun can occur. Real integrations need an explicit policy such as pausing acquisition, reducing the hardware rate, increasing available buffering, or reporting a controlled acquisition failure.

A future UI may expose a latest-value or `peek` view for visualisation. That is separate from the FIFO processing queue: the processing pipeline must retain every queued measurement, while a display generally needs only the most recent value.

### 4.3 Processing

Processing consumes measurements, evaluates them against a configurable threshold, and identifies abnormal conditions.

When a measurement crosses the configured threshold, Processing publishes an internal `ProblemDetected` Spring application event.

The internal event should contain enough information for Publishing to construct the external MonitoringEvent, such as:

- Measurement value and metric/unit
- Configured threshold
- Problem/event type
- Severity
- Detection timestamp
- Edge identity and correlation information where applicable

Processing should not depend on Kafka or on the external message contract. It knows that a problem was detected; Publishing owns the transport and external representation.

A configurable artificial processing delay may be provided as a demonstration control. It is not intended to model the actual cost of industrial signal processing. It simply allows the queue to fill and demonstrates a slow-consumer bottleneck.

The processing worker count should be configurable within a bounded maximum. CPU-bound processing can benefit from multiple workers when measurements are independently processable. A reasonable initial limit is related to available CPU cores, while reserving CPU capacity for acquisition, publishing, the JVM, and the operating system. More workers do not guarantee linear throughput gains; contention, shared state, memory bandwidth, and coordination can become bottlenecks.

For CPU-bound work, a bounded number of platform threads is the appropriate starting point. Virtual threads are primarily useful for high-concurrency blocking I/O and do not create additional CPU parallelism.

### 4.4 Processing-to-Publishing communication

Processing publishes `ProblemDetected` as an internal Spring application event.

Publishing listens for this event. Its listener performs only a lightweight hand-off: it enqueues the event into a bounded Publishing queue and returns.

Dedicated Publishing workers consume the queue and perform Kafka I/O. This prevents Kafka network operations from running directly in the Processing call path.

The Publishing queue is bounded. If Kafka is unavailable or slow, Publishing workers may stop making progress and the queue eventually fills. Once it is full, the listener blocks while trying to enqueue. That backpressure propagates to Processing and, eventually, to Acquisition through the measurement queue.

The Publishing worker count is configurable and bounded. A small number of workers is sufficient initially. Workers may use virtual threads if their implementation performs blocking waits or other blocking I/O. Virtual threads must not be treated as unlimited publishing capacity: Kafka, broker capacity, network bandwidth, and in-flight requests remain finite.

Kafka's Java producer is itself asynchronous: `KafkaTemplate.send()` returns a future. Virtual threads do not automatically make that producer faster. A worker may wait for the send result to keep the number of in-flight operations bounded and make ownership/retry behaviour explicit.

An event must remain owned by the Publishing mechanism until Kafka confirms successful publication. Starting an asynchronous send is not itself proof of successful delivery. Failed or timed-out attempts must be retained for retry or handled by an explicit failure policy. The event ID must be created once and reused across retries.

There are multiple buffering points in this pipeline:

1. The application-level Publishing queue.
2. The Kafka producer's internal buffer.
3. The Acquisition-to-Processing measurement queue.

They exist at different stages and have different purposes. Their capacities cannot simply be added to obtain a guaranteed outage duration. Actual buffering time depends on rates, queue capacities, worker concurrency, in-flight requests, and the failure mode.

### 4.5 Runtime configuration and control

Edge exposes a public HTTP API for configuration and operational commands. The Demo UI uses this API rather than accessing internal modules.

Candidate endpoints:

- `GET /api/edge/config`
- `PUT /api/edge/config`
- `POST /api/edge/start`
- `POST /api/edge/stop`
- `GET /api/edge/status`

Runtime configuration includes:

- `chunkRate`
- `anomalyProbability`
- `threshold`
- Optional artificial processing delay
- Processing worker count, within a configured maximum
- Publishing worker count, within a configured maximum

Acquisition owns acquisition-related settings; Processing owns detection and processing settings. The public Edge API can provide a unified configuration facade.

Commands should validate input and delegate to the appropriate module API. Direct calls are appropriate because the caller needs a success/failure acknowledgement. After a successful change, an application event may notify interested modules.

Runtime configuration updates must be thread-safe. Prefer replacing an immutable configuration object atomically over independently mutating several fields while workers are running.

The UI should display the actual configuration returned by Edge, not optimistically assume that a requested change succeeded.

### 4.6 Edge buffering, failure, and overload behaviour

V1 uses bounded in-memory queues and an explicit blocking policy.

- If the measurement queue is full, Acquisition blocks.
- If the Publishing queue is full, Processing blocks while handing off a detected problem.
- Publishing retries transient Kafka failures according to an explicit producer/application policy.
- A problem event remains owned by Publishing until successful publication or an explicitly reported terminal failure.
- Queue overflow does not intentionally drop measurements or problem events.

This is deliberately a simple V1 policy. It prevents unbounded memory growth and avoids silently discarding queued work while the Edge process remains alive.

However, these buffers are in memory. If the Edge process crashes or the machine loses power, queued measurements and unpublished events may be lost. V1 does not guarantee durable offline operation.

A future phase may introduce a local durable event store/spool, such as SQLite. In that design, detected events would be persisted locally and retried until Central confirms receipt. Disk capacity is still finite; approaching capacity must trigger an alert and a controlled degraded mode. At a hard limit, acquisition may need to pause or stop. If an event cannot be persisted, the system must explicitly report that monitoring integrity can no longer be guaranteed.

### 4.7 Throughput imbalance and recovery

Backpressure controls the accumulation of work; it does not by itself restore a sustainable producer/consumer balance.

Let:

- `λ` be the incoming work rate (producer throughput).
- `μ` be the processing capacity (consumer throughput).
- `Q` be the current backlog.

Then:

- If `λ > μ`, the backlog grows.
- If `λ = μ`, the backlog remains approximately constant; it does not drain.
- If `λ < μ`, the backlog shrinks.
- Recovery requires consumer throughput to exceed incoming workload temporarily, or incoming workload to be reduced.

For a stable backlog and constant rates, approximate drain time is:

`drain time = Q / (μ - λ)`, provided `μ > λ`.

For example, if 10,000 items are queued, consumers process 150 items/s, and new work arrives at 100 items/s, the backlog drains at 50 items/s and takes approximately 200 seconds to clear.

Possible real-world recovery mechanisms include:

1. **Increase consumer capacity.** Add workers, increase concurrency, batch work, or optimise processing. This is useful only if the workload can be parallelised and the system has spare CPU or other resources.
2. **Reduce producer throughput.** Throttle acquisition or ask upstream equipment to reduce its rate where supported.
3. **Reduce the amount of work per item.** Simplify processing or use hardware-side preprocessing where appropriate.
4. **Apply an explicit load-shedding policy.** Under carefully defined overload conditions, aggregate or discard lower-priority work while protecting critical events. This requires explicit priority, starvation, accounting, and observability rules; it is not an accidental queue-overflow behaviour.

V1 will expose manual runtime controls for acquisition rate and processing capacity. A configurable artificial processing delay can create a visible bottleneck, while changing the processing worker count or reducing `chunkRate` demonstrates how capacity can be restored and a backlog drained.

V1 will not implement an automatic adaptive controller or severity-based event shedding. Those remain possible future capabilities.

If automatic adaptation is introduced later, it should use hysteresis and gradual recovery. For example, the system might enter a degraded mode above a high queue-occupancy threshold and only return to normal after occupancy falls below a substantially lower threshold. Gradually restoring acquisition avoids repeatedly creating a new burst.

Any intentional reduction, aggregation, or loss of monitoring data must be observable and explicitly reported. Critical events must not be silently sacrificed.

### 4.8 Operational states

The Edge may expose operational states such as:

- `NORMAL`: pipeline is operating within configured capacity.
- `DEGRADED`: a dependency failure or rising queue pressure is affecting normal operation.
- `BACKPRESSURED`: one or more bounded queues are full or causing upstream work to wait.
- `RECOVERING`: dependencies have recovered and buffered work is draining.

These states describe pipeline operation, not simply whether the application process is alive. Kafka may be unavailable while Edge remains alive and temporarily functional using its in-memory buffers. A dependency failure should not automatically be treated as proof that the Edge process itself is dead.

---

## 5. Shared Contracts and Event Model

### 5.1 MonitoringEvent

`MonitoringEvent` represents a detected industrial problem and is published from Edge to Central through Kafka.

Proposed fields:

| Field | Purpose |
|---|---|
| `eventId` | Unique UUID and idempotency key |
| `edgeId` | Identity of the originating Edge |
| `eventType` | Nature of the detected problem, e.g. `HIGH_TEMPERATURE` |
| `severity` | Importance, e.g. `WARNING` or `CRITICAL` |
| `occurredAt` | Timestamp when Edge detected the problem |
| `receivedAt` | Timestamp when Central received the event; assigned by Central |
| `metric` | Measured quantity |
| `value` | Measurement value |
| `unit` | Measurement unit |
| `threshold` | Threshold used for detection |
| `schemaVersion` | Contract version |
| `correlationId` | Optional correlation across related operations |

Event type and severity are distinct concepts. Event type describes what happened; severity describes its importance.

`eventId` is generated once when the problem event is created and remains unchanged across publishing retries.

The Kafka message key should be `edgeId`, providing partition affinity and per-Edge ordering within a partition.

### 5.2 DemoEvent

`DemoEvent` communicates meaningful system activity or state transitions to the Demo UI.

Examples include:

- Edge started or stopped.
- Acquisition configuration changed.
- Kafka connectivity lost or recovered.
- Central consumer stopped or restarted.
- Consumer lag crossed a meaningful threshold.
- Edge entered or left backpressure.

DemoEvents must not be emitted for every MonitoringEvent at high rates. They are intended for significant system activity, not a duplicate stream of the monitoring workload.

### 5.3 Kafka topics

Initial topics:

- `monitoring.events`
- `monitoring.events.dlt`
- `demo.events`

The DLT holds messages that cannot be processed successfully under the defined permanent-error policy. A replay/inspection workflow can be added later.

### 5.4 Schema evolution

Contracts should carry an explicit schema version. Compatibility rules and schema evolution practices should be documented before the message format becomes difficult to change. V1 can use the shared Gradle contracts library, while still treating messages as external contracts rather than shared in-process domain objects.

---

## 6. Central Application

Central consumes MonitoringEvents from Kafka, validates them, and persists accepted events in PostgreSQL.

Its internal modules are:

- **Ingestion**
- **Persistence**

Ingestion owns Kafka consumption, deserialization, validation, acceptance rules, error handling, and acknowledgement coordination.

Persistence owns the database schema and persistence implementation.

Ingestion calls Persistence through its public module API. It must not access Persistence repositories or JDBC implementation details directly.

### 6.1 Persistence technology

V1 uses:

- PostgreSQL
- Spring JDBC (`JdbcClient` or `NamedParameterJdbcTemplate`)
- Spring `@Transactional`
- Flyway database migrations

Spring Data JPA/Hibernate is not required initially. JDBC makes the insert and conflict-handling semantics explicit for this relatively focused persistence model. It does not inherently provide stronger transaction or idempotency guarantees; those come from database constraints and transaction design.

### 6.2 Initial data model

Central initially stores:

- Edge registry
- EventType catalog
- Edge-supported event types (which event types each Edge is authorised to emit)
- MonitoringEvent records

The Edge and EventType registries can be seeded with known demo data for the initial environment.

### 6.3 Idempotent persistence

The database enforces uniqueness on `event_id`.

An idempotent insert can use PostgreSQL conflict handling:

```sql
INSERT INTO monitoring_event (...)
VALUES (...)
ON CONFLICT (event_id) DO NOTHING;
```

If Kafka redelivers a message, the duplicate does not create another row. This is sufficient for the current V1 side effect: persisting the MonitoringEvent.

A separate Inbox table is not required for V1. An Inbox Pattern becomes more useful if one consumed message triggers multiple independent side effects or needs separately tracked processing state.

### 6.4 Validation responsibilities

Ingestion validates the message before asking Persistence to store it. Validation includes:

- Message structure and required fields
- Supported schema version
- Valid event type and severity
- Registered Edge identity
- Whether that Edge is authorised to emit the event type
- Other business acceptance rules

Persistence enforces database integrity constraints, such as not-null, foreign-key, and unique-key rules. It should not become the owner of message acceptance policy.

### 6.5 Kafka consumer and acknowledgement order

Initial Kafka configuration:

- Topic: `monitoring.events`
- Three partitions
- Consumer group: `central-ingestion`
- One Central application instance
- Listener concurrency initially set to one

The safe processing sequence is:

1. Receive Kafka message.
2. Deserialize and validate it.
3. Begin the database transaction.
4. Insert the event.
5. Commit the database transaction.
6. Acknowledge/commit the Kafka offset only after persistence succeeds.

The database transaction must complete before the offset is acknowledged. Otherwise, a crash after acknowledgement but before the database commit could permanently lose the event.

A crash after the database commit but before the Kafka offset commit can cause redelivery. The unique event ID and idempotent insert make that safe.

This is **at-least-once Kafka consumption combined with idempotent database persistence**, not an exactly-once transaction spanning Kafka and PostgreSQL.

Persistence should own its `@Transactional` operation. Ingestion calls that operation and only allows successful processing/acknowledgement after it returns successfully. Spring Kafka acknowledgement mode and error-handler configuration must be chosen to preserve this ordering.

### 6.6 Retry and dead-letter handling

- **Duplicate event:** idempotent insert does nothing; message can be acknowledged.
- **Transient database/infrastructure failure:** do not acknowledge; retry according to the configured policy.
- **Permanent invalid message:** avoid retrying forever; route to `monitoring.events.dlt`.
- **DLT:** retain invalid/unprocessable messages for inspection and possible later replay.

The exact retry counts, backoff, classification of permanent versus transient failures, and DLT replay process will be defined during implementation.

### 6.7 Kafka partitions and scaling

Three partitions are used initially to make consumer concurrency and scaling demonstrable.

With three partitions, at most three consumers in a single consumer group can actively own partitions at once. Additional consumers in that group remain idle until more partitions are available.

Spring Kafka listener concurrency can create multiple consumer containers/consumer threads within one Central application instance. For example, concurrency three gives that instance three Kafka consumers in the group.

Horizontal scaling means running multiple Central application instances, each joining the same consumer group. Three consumers in one JVM and three consumers across three JVMs can provide similar partition-level parallelism, but separate instances also provide independent resource allocation, deployment, and failure isolation.

The initial demonstration can increase listener concurrency from one to three, then later run multiple Central instances. With three partitions, the maximum active consumer count in the group is three.

### 6.8 Kafka broker topology

V1 uses a single Kafka broker. The goal is to demonstrate a complete Kafka dependency outage and Edge buffering/backpressure, not broker-level high availability.

Multiple brokers with replication could tolerate an individual broker failure if replication, in-sync replica requirements, producer acknowledgement settings, and controller quorum are configured correctly. However, several broker containers on one VPS do not provide host-level failure isolation and add operational/resource complexity.

A replicated, multi-host Kafka deployment can be considered in a later infrastructure phase.

### 6.9 Central runtime controls

Central should expose public, demonstration-specific control endpoints for operations such as pausing/resuming consumption or applying a configurable throughput limit.

The Demo UI must not manipulate Kafka listener internals directly. Central owns the implementation and acknowledgement of its control operations.

---

## 7. Demo UI Application

The Demo UI is an independent Spring Boot application using:

- Spring MVC
- Thymeleaf
- Vanilla JavaScript
- Server-Sent Events (SSE)

It is not part of the critical monitoring pipeline. Edge and Central must continue operating if Demo UI is stopped.

### 7.1 Browser communication

- Browser commands are sent through HTTP.
- Demo UI forwards commands to Edge or Central public APIs.
- Edge and Central publish DemoEvents to Kafka.
- Demo UI consumes DemoEvents and updates an in-memory state projection.
- Browser clients receive updates through SSE.

SSE is preferred over WebSockets because the primary requirement is one-way server-to-browser updates. Commands travel separately over HTTP. SSE is simpler and supports automatic reconnection. WebSockets can be reconsidered if continuous bidirectional browser communication becomes necessary.

### 7.2 State projection and health

The Demo UI maintains an in-memory projection of relevant system state based on DemoEvents.

This projection is not durable in V1. If Demo UI restarts, its event history/projection may be lost. On startup it should query Edge and Central for current configuration and health, then rebuild its live view from subsequent DemoEvents.

The UI must independently poll Edge and Central health endpoints over HTTP. It must not rely exclusively on Kafka DemoEvents to infer health, because Kafka itself may be unavailable and therefore unable to deliver a “Kafka is down” event.

### 7.3 Dashboard content

The dashboard prioritises operationally useful metrics and architecture state, not a flood of individual event messages.

Key metrics include:

- Acquisition chunks/s
- Processing chunks/s
- Problem events detected/s
- Events published/s
- Events persisted/s
- Measurement queue occupancy and capacity
- Publishing queue occupancy and capacity
- Kafka consumer lag
- Total events during the current demo session
- Edge, Central, Kafka, and database health

Show cumulative counters alongside rolling interval rates so visitors can understand both total workload and current throughput.

### 7.4 Activity log and event history

The main activity log contains meaningful user actions and system state transitions, such as:

- Edge started.
- Central consumer stopped.
- Kafka connectivity lost.
- Consumer lag increasing.
- Central consumer restarted.
- Edge entered backpressure.
- Edge recovered.

It must not display a log entry for every MonitoringEvent published or consumed. A high anomaly rate could generate hundreds of events per second, making such a log unusable.

Individual MonitoringEvents belong in a separate event-history view with filtering and pagination.

User commands should appear in the activity log only after the target application confirms success. The UI should not optimistically report that an operation succeeded merely because a button was clicked.

### 7.5 Controls and failure injection

Potential controls include:

- Start/stop Edge.
- Change acquisition chunk rate.
- Change anomaly probability.
- Change detection threshold.
- Configure artificial processing delay.
- Change Processing worker count within its configured maximum.
- Change Publishing worker count within its configured maximum.
- Stop/restart Central consumption.
- Configure a Central throughput limit.
- Increase workload and restore normal workload.

Controls must invoke explicit public APIs. They must not directly mutate internal state or bypass the owning application.

---

## 8. Observability

Observability is a core project concern, not merely a UI feature.

### 8.1 Instrumentation

Use Spring Boot Actuator and Micrometer for application health and metrics. Use structured logs with enough identifiers to correlate activity across Edge, Kafka, and Central.

V1 does not require a dedicated Prometheus/Grafana deployment, although metrics should be exposed in a way that could support one later.

### 8.2 Edge metrics

Candidate metrics include:

- `measurements_generated_total`
- `chunks_processed_total`
- `problem_events_detected_total`
- `events_published_total`
- `measurement_queue_depth`
- `measurement_queue_capacity`
- `publishing_queue_depth`
- `publishing_queue_capacity`
- `publishing_duration`
- `publishing_errors_total`
- `publishing_enqueue_wait_duration`
- `measurement_enqueue_wait_duration`
- `kafka_publish_failures_total`
- `edge_backpressure_transitions_total`

Queue depth and capacity should be displayed together. Enqueue wait duration helps show that a producer is being slowed by backpressure, even before a queue remains completely full.

### 8.3 Central metrics

Candidate metrics include:

- `events_consumed_total`
- `events_persisted_total`
- `events_rejected_total`
- `events_duplicate_total`
- `event_persistence_duration`
- `event_processing_errors_total`
- Kafka consumer lag
- DLT message count/rate

Consumer lag should come from Kafka consumer-group state or suitable instrumentation, not from a simple application counter.

### 8.4 Health semantics

Distinguish application liveness from dependency and pipeline health.

For example, Kafka may be unavailable while Edge remains alive and temporarily buffers events. Health reporting should make the dependency failure and resulting degraded/backpressured state visible without necessarily declaring the Edge process dead.

The Demo UI obtains health information independently through HTTP checks.

---

## 9. Deployment and Infrastructure

### 9.1 Initial deployment

Initial deployment uses Docker Compose and includes:

- One or more Edge containers
- One Central container
- One Demo UI container
- One Kafka broker
- One PostgreSQL database

The applications should be independently configurable and deployable. Avoid hardcoded container names, fixed host ports where not required, and globally shared volume names that prevent multiple Compose deployments from coexisting.

Use environment-based configuration and Compose project names to make later isolated deployments possible without designing the full orchestration system now.

### 9.2 CI/CD and hosting

The intended deployment workflow is:

- Gradle build and tests
- Docker image build
- Publish versioned images to GitHub Container Registry
- Deploy to a Hostinger VPS using Docker Compose
- Nginx reverse proxy and HTTPS

The exact CI/CD workflow and server configuration will be designed during implementation.

### 9.3 Per-visitor environments

Per-visitor isolated deployments are not part of V1.

A future approach could create a unique Docker Compose project per visitor/session, with separate containers, networks, and volumes. An explicit “Start interactive demo” action would create the environment; the system would wait for health checks before routing the visitor to it.

An orchestrator would need to manage session creation, activity, idle timeout, maximum lifetime, concurrent-session limits, and termination. Triggering a new environment on every ordinary page GET is undesirable.

For V1, use one shared demo environment and accept that visitors may affect each other's state. Keep configuration and deployment conventions compatible with future isolated instances.

### 9.4 Reset and idle lifecycle

A reset-to-initial-state capability is desired. The exact reset mechanism remains an implementation decision.

An infrastructure-level reset can recreate the Compose deployment and remove its volumes, providing a clean initial state but requiring downtime and careful control of destructive operations. An application-level reset avoids recreating all containers but requires coordinated reset semantics across Edge, Central, Kafka, PostgreSQL, and Demo UI.

For a future isolated-session model, a lifecycle could be:

`CREATING → READY → ACTIVE → IDLE → TERMINATING → TERMINATED`

An idle timeout, warning period, maximum lifetime, and concurrent-session limit would prevent abandoned environments from consuming resources indefinitely.

---

## 10. Failure Demonstrations

V1 should make the system's behaviour under realistic failures observable.

| Scenario | Expected behaviour to demonstrate |
|---|---|
| Central consumer stopped | Kafka backlog/lag increases while Edge continues publishing until buffers or broker capacity constrain it |
| Kafka unavailable | Publishing retries/fails according to policy; bounded queues fill and backpressure propagates upstream |
| Kafka restored | Publishing resumes; backlog drains if publishing capacity exceeds the incoming event rate |
| Processing slowed | Measurement queue grows; Acquisition eventually blocks |
| Processing capacity increased | If work is parallelisable and resources permit, processing throughput increases and backlog can drain |
| Acquisition rate reduced | Incoming workload falls; a backlog may begin to drain |
| Central throughput limited | Consumer lag increases and then decreases when capacity is restored |
| Duplicate MonitoringEvent | Database uniqueness prevents duplicate persistence |
| Invalid MonitoringEvent | Message is rejected and routed to the DLT according to policy |
| Central crashes after DB commit but before offset commit | Kafka redelivers; idempotent persistence prevents a duplicate row |
| Demo UI stopped | Monitoring and persistence continue independently |

The UI should show the relevant queue depths, rates, lag, health transitions, and activity events for these scenarios.

---

## 11. Reliability Guarantees and Limitations

### 11.1 V1 guarantees and intended behaviour

- Bounded in-memory queues prevent unbounded queue growth.
- Queue overflow applies blocking backpressure rather than silently discarding queued measurements/events.
- Publishing retries transient Kafka failures according to configured policy.
- Publishing retains ownership of an event until successful publication or an explicitly reported terminal failure.
- Central acknowledges Kafka messages only after successful database persistence.
- Duplicate Kafka delivery is safe for the MonitoringEvent persistence side effect because `eventId` is unique and inserts are idempotent.
- Invalid messages are routed to a DLT rather than retried indefinitely.
- Demo UI failure does not stop Edge acquisition or Central persistence.

### 11.2 Explicit V1 limitations

- Edge queues and Kafka producer buffers are in memory; Edge process/machine failure can lose unpublished queued work.
- One Kafka broker does not provide broker high availability.
- One PostgreSQL instance does not provide database high availability.
- The simulator does not reproduce physical DAQ hardware buffering or overrun behaviour.
- The system does not promise exactly-once processing across Kafka and PostgreSQL.
- Demo UI state/history is in memory and may be lost on restart.
- Automatic adaptive load management and severity-based event shedding are not implemented.
- A sustained workload above processing capacity eventually causes backpressure; bounded queues delay saturation but do not create additional processing capacity.

### 11.3 Future durability direction

A future phase can introduce a local durable Edge spool, likely SQLite, to retain detected events across process restarts and temporary network/Kafka outages. A later transactional outbox or equivalent mechanism may strengthen reliable publication and synchronisation semantics.

Durability does not eliminate capacity limits. If local storage fills, the system needs an explicit degraded/capacity-exhausted policy and must report when monitoring integrity can no longer be guaranteed.

---

## 12. Architectural Evolution

REMP is intended to evolve through three major architectural stages. Each stage introduces a meaningful new set of engineering challenges while building on the previous version.

The evolution is not simply about adding features. It progressively strengthens the system's ability to operate independently, tolerate failures, and scale across distributed infrastructure.

### V1 — Reliable Edge-to-Central Event Pipeline

**Primary objective:** Build a working distributed monitoring platform with observable event processing and failure behaviour.

Architecture:

- Multiple independently deployable Edge applications.
- Simulated continuous acquisition and local anomaly detection.
- Bounded in-memory queues between Acquisition, Processing, and Publishing.
- Kafka as the transport between Edge and Central.
- Central validation and PostgreSQL persistence.
- Idempotent event handling and safe Kafka acknowledgement ordering.
- Retry and dead-letter handling.
- Independent Demo UI with runtime controls, metrics, and failure injection.

Reliability characteristics:

- Backpressure prevents unbounded in-memory queue growth.
- Transient Kafka failures can be retried while the Edge process remains alive.
- Edge-side queues are volatile and do not survive process or machine failure.
- Complete Kafka unavailability eventually propagates backpressure to Acquisition.
- Central persistence protects against duplicate Kafka delivery.
- No guarantee of durable offline operation at Edge.

V1 establishes the application's boundaries and the event-processing pipeline that subsequent versions will extend.

### V2 — Durable Edge Storage and Offline Operation

**Primary objective:** Make Edge capable of retaining detected events across application restarts and temporary Central/Kafka unavailability.

The key architectural change is introducing local durable persistence at Edge.

Expected capabilities:

- Introduce SQLite as a local Edge persistence mechanism.
- Persist detected problem events locally before attempting publication.
- Maintain a durable collection of pending events awaiting delivery.
- Publish pending events to Kafka and mark them as delivered only after successful broker acknowledgement.
- Recover pending events after an Edge application or machine restart.
- Resume publication automatically when Kafka connectivity is restored.
- Monitor local storage usage and expose pending-event counts and oldest-event age.
- Define explicit behaviour when local storage approaches or reaches capacity.

This changes the Edge reliability model significantly: detected events are no longer dependent solely on in-memory queues and Kafka producer buffers.

The local store becomes the durable source of pending publication work. In-memory queues can still be used to coordinate acquisition, processing, and publishing, but they are no longer the only place where detected events exist.

V2 must also address:

- Atomicity between recording an event and making it eligible for publication.
- Duplicate publication and idempotent Central ingestion.
- Ordering guarantees where relevant.
- Retry scheduling and recovery after prolonged outages.
- Storage growth, retention, and capacity exhaustion.
- Behaviour when an event cannot be persisted locally.

The central system should continue using idempotent event persistence, since an Edge may successfully publish an event but fail to record the acknowledgement locally. On restart, that event may be published again.

The goal is not to guarantee that every measurement can be retained indefinitely. Storage remains finite, and the system must explicitly report when it can no longer guarantee monitoring integrity.

### V3 — Distributed Persistence and Stronger System-Wide Reliability

**Primary objective:** Evolve persistence and recovery beyond a single Central application and database instance, introducing distributed storage and stronger system-wide reliability guarantees.

The exact architecture will be determined after V2, but expected areas of evolution include:

- Distributed or replicated persistence infrastructure.
- Separation of ingestion from persistence where independent scaling or failure isolation justifies it.
- Stronger availability and recovery characteristics for Central.
- More advanced event processing and delivery guarantees.
- Transactional outbox or equivalent mechanisms where reliable publication from persisted state is required.
- Read models and projections for query workloads that should not compete with ingestion.
- Reconciliation and replay workflows for recovering from inconsistencies or prolonged failures.
- More advanced monitoring of replication, lag, storage health, and recovery progress.

The persistence architecture should be evaluated according to the requirements of the system rather than adopting distributed databases or additional services merely to increase technology count.

Potential topics to explore include:

- Database replication and failover.
- Partitioning and data distribution.
- Independent scaling of ingestion and persistence.
- Event retention and archival.
- Consistency and availability trade-offs.
- Recovery-point and recovery-time objectives.
- Cross-component failure handling.

V3 is an architectural direction rather than a fixed implementation specification. The technologies and deployment topology should be selected once the concrete reliability and scaling requirements are understood.

### Deployment evolution

Deployment complexity will evolve alongside application architecture:

- **V1:** Docker Compose deployment on a single VPS, with independently deployable application containers.
- **V2:** Edge instances capable of operating independently of Central connectivity, including durable local storage and later synchronisation.
- **V3:** Applications and persistence components distributed across separate hosts or cloud infrastructure, with availability and scaling characteristics appropriate to the target architecture.

AWS or another cloud platform may be introduced as part of this evolution to exercise real multi-host deployment, networking, infrastructure automation, and operational concerns.

Per-visitor isolated demo environments remain a separate future deployment capability rather than a prerequisite for these architectural stages.

## 13. Open Architectural Decisions

The following details are intentionally left for implementation design or later review:

- Exact Edge and Central REST request/response schemas.
- Exact MonitoringEvent and DemoEvent field names and schema evolution policy.
- Seed data and registration workflow for Edges and EventTypes.
- Exact queue capacities and worker defaults.
- Exact retry/backoff, Kafka producer timeout, and in-flight request settings.
- Exact Kafka listener acknowledgement mode and error-handler configuration.
- DLT replay/inspection workflow.
- Exact metric names, labels, and sampling/aggregation intervals.
- Exact reset implementation and shared-demo idle policy.
- Whether deterministic or seeded-random anomaly generation is preferable.
- Whether the Processing worker count and Publishing worker count are exposed in the initial UI or only through configuration/API.

These decisions should be made when the relevant implementation details are designed, without changing the agreed architectural boundaries unless new evidence justifies it.

---

## 14. V1 Architectural Principles — Summary

1. Edge acquisition, processing, and publishing are separate internal responsibilities.
2. Acquisition and Processing communicate through a bounded FIFO queue.
3. Processing announces detected problems through an internal application event.
4. Publishing uses a bounded queue and dedicated workers for Kafka I/O.
5. Virtual threads may be used for blocking I/O workers; CPU-bound processing uses bounded parallel workers where appropriate.
6. Only abnormal measurements become MonitoringEvents.
7. Central validates messages before persistence.
8. PostgreSQL uniqueness and idempotent inserts protect against duplicate delivery.
9. Kafka offsets are acknowledged only after database persistence succeeds.
10. The Demo UI is an independent observer/controller, not part of the critical pipeline.
11. Backpressure prevents unbounded accumulation; recovery requires capacity to exceed incoming workload temporarily or producer throughput to be reduced.
12. Any intentional reduction or loss of monitoring data must be explicit, measurable, and visible.
13. V1 favours clear, bounded in-memory behaviour over premature durable buffering and automatic control systems.
14. Future phases can add durability, stronger publication guarantees, advanced load management, and distributed deployment without changing the core application boundaries.
15. The architecture must support progressive evolution: V1 establishes a reliable in-memory event pipeline, V2 introduces durable Edge-side storage and offline operation, and V3 explores distributed persistence and stronger system-wide reliability. Each stage should build on the existing application boundaries rather than require an unnecessary redesign.
