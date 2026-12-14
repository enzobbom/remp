# Roadmap

REMP is meant to evolve through three major architectural stages, V1, V2, and V3. Each stage brings a meaningful new set of engineering challenges and builds on the one before it (§12). The evolution is not just about adding features. Each stage makes the system better able to operate independently, tolerate failures, and scale across distributed infrastructure (§12).

Each stage should build on the existing application boundaries rather than force an unnecessary redesign ([NFR-031](../requirements/non-functional-requirements.md)). `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## Plans

| Order | Plan | Scope | Status |
|---|---|---|---|
| 1 | [V1 — Reliable Edge-to-Central Event Pipeline](v1-reliable-event-pipeline/plan.md) | V1 | Agreed |
| 2 | V2 — Durable Edge Storage and Offline Operation | V2 | Not planned yet; direction only |
| 3 | V3 — Distributed Persistence and Stronger System-Wide Reliability | V3 | Not planned yet; direction only |

## V1 — Reliable Edge-to-Central Event Pipeline

**Primary objective:** build a working distributed monitoring platform whose event processing and failure behaviour can be observed (§12).

V1 sets the application boundaries and builds the event-processing pipeline that later versions will extend (§12).

- Scope, phases, and status: [V1 implementation plan](v1-reliable-event-pipeline/plan.md).
- Reliability characteristics: stated as [non-functional requirements](../requirements/non-functional-requirements.md).
- Limitations: listed in the [Reliability model](../architecture/reliability-model.md#v1-limitations).

## V2 — Durable Edge Storage and Offline Operation

**Future.** The source gives the direction for V2, but no plan exists yet.

**Primary objective:** enable Edge to keep the events it detects across application restarts and while Central or Kafka is temporarily unavailable (§12).

The key architectural change is local durable persistence at Edge (§12).

**Expected capabilities** (§12):

- Introduce SQLite as a local Edge persistence mechanism ([OD-35](../decisions/README.md#open-decisions)).
- Persist detected problem events locally before attempting publication.
- Maintain a durable collection of pending events awaiting delivery.
- Publish pending events to Kafka, and mark them as delivered only after successful broker acknowledgement ([OD-36](../decisions/README.md#open-decisions)).
- Recover pending events after an Edge application or machine restart.
- Resume publication automatically when Kafka connectivity is restored.
- Monitor local storage usage, and expose the count of pending events and the age of the oldest one.
- Define explicit behaviour when local storage approaches or reaches capacity.

**What changes in the reliability model** (§12): detected events no longer depend only on in-memory queues and Kafka producer buffers. The local store becomes the durable source of pending publication work. In-memory queues can still coordinate acquisition, processing, and publishing, but they are no longer the only place where detected events exist.

**What V2 must also address** (§12):

- Atomicity between recording an event and making it eligible for publication.
- Duplicate publication and idempotent ingestion at Central.
- Ordering guarantees where relevant.
- Retry scheduling, and recovery after prolonged outages.
- Storage growth, retention, and capacity exhaustion.
- Behaviour when an event cannot be persisted locally.

**Idempotent persistence stays** (§12). Central should continue to persist events idempotently. An Edge may successfully publish an event but fail to record the acknowledgement locally, and after a restart that event may be published again.

**Storage stays finite.** The goal is not to keep every measurement indefinitely. Storage remains finite, and the system must explicitly report when it can no longer guarantee monitoring integrity (§12). Other sections of the source state related constraints for this direction:

- Approaching disk capacity must trigger an alert and a controlled degraded mode, and at a hard limit acquisition may need to pause or stop (§4.6).
- If an event cannot be persisted, the system must explicitly report that monitoring integrity can no longer be guaranteed (§4.6).
- Durability does not remove capacity limits. If local storage fills, the system needs an explicit degraded or capacity-exhausted policy (§11.3).
- A later transactional outbox, or an equivalent mechanism, may strengthen reliable publication and synchronisation (§11.3).

## V3 — Distributed Persistence and Stronger System-Wide Reliability

**Future.** The source gives the direction for V3, but no plan exists yet.

**Primary objective:** take persistence and recovery beyond a single Central application and a single database instance, adding distributed storage and stronger reliability guarantees across the whole system (§12).

The exact architecture will be decided after V2 (§12).

**Expected areas of evolution** (§12):

- Distributed or replicated persistence infrastructure.
- Separating ingestion from persistence, where independent scaling or failure isolation justifies it.
- Stronger availability and recovery characteristics for Central.
- More advanced event processing and delivery guarantees.
- A transactional outbox or equivalent mechanism, where events must be reliably published from persisted state.
- Read models and projections, so that query workloads do not compete with ingestion.
- Reconciliation and replay workflows to recover from inconsistencies or prolonged failures.
- More advanced monitoring of replication, lag, storage health, and recovery progress.

The persistence architecture should be evaluated against the system's requirements. Distributed databases or extra services should not be adopted just to increase the number of technologies (§12).

**Potential topics to explore** (§12):

- Database replication and failover.
- Partitioning and data distribution.
- Independent scaling of ingestion and persistence.
- Event retention and archival.
- Consistency and availability trade-offs.
- Recovery-point and recovery-time objectives.
- Handling failures that span components.

V3 is an architectural direction, not a fixed implementation specification. Its technologies and deployment topology should be chosen once the concrete reliability and scaling requirements are understood (§12).

## Deployment evolution

Deployment becomes more complex as the application architecture evolves (§12):

- **V1:** a Docker Compose deployment on a single VPS, with independently deployable application containers ([ADR-025](../decisions/ADR-025-docker-compose-deployment.md)).
- **V2:** Edge instances that can operate independently of Central connectivity, including durable local storage and later synchronisation.
- **V3:** applications and persistence components distributed across separate hosts or cloud infrastructure, with availability and scaling suited to the target architecture.

AWS or another cloud platform may be introduced along the way. The goal would be to exercise real multi-host deployment, networking, infrastructure automation, and operational concerns ([OD-35](../decisions/README.md#open-decisions)). Per-visitor isolated demo environments remain a separate future deployment capability; none of these stages depends on them ([ADR-027](../decisions/ADR-027-shared-demo-environment.md)).

## Future capabilities not tied to a version

| Capability | § | Described in |
|---|---|---|
| Per-visitor isolated demo environments | §9.3, §9.4, §12 | [Deployment](../architecture/deployment.md#per-visitor-environments) |
| A replicated Kafka deployment across several hosts | §6.8 | [Contracts and messaging](../architecture/contracts-and-messaging.md#broker-topology) |
| Automatic adaptive load management with hysteresis, and explicit load shedding | §4.7, §11.2 | [Reliability model](../architecture/reliability-model.md#backpressure-and-recovery) |
| A latest-value (`peek`) view of measurements | §4.2 | [Edge](../architecture/edge.md#acquisition-to-processing-queue) |
| A dedicated Prometheus and Grafana deployment | §8.1 | [Observability](../architecture/observability.md#instrumentation) |
| DLT replay and inspection workflow | §5.3, §6.6 | [OD-07](../decisions/README.md#open-decisions) |
| A `system-tests/` directory for tests that span applications | §2, §2.1 | [System architecture](../architecture/system-architecture.md#repository-and-build-structure) |
| WebSockets, if continuous bidirectional browser communication becomes necessary | §7.1 | [ADR-021](../decisions/ADR-021-demo-ui-technology.md) |
| An Inbox table, if one message triggers several independent side effects | §6.3 | [ADR-019](../decisions/ADR-019-at-least-once-idempotent-persistence.md) |
| A separate service that collects the dashboard data, if the UI is ever replaced | — | [ADR-030](../decisions/ADR-030-demo-ui-collects-dashboard-data.md) |
