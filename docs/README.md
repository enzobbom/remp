# REMP documentation

These documents describe the Reliable Edge Monitoring Platform (REMP), a distributed industrial monitoring system. It is built to demonstrate reliable event handling, backpressure, recovery, and observability. `docs/` is REMP's source of truth for requirements, architecture, and decisions.

Engineering standards version: 1.0.0

## Where this documentation came from

This documentation was derived on 2026-12-01 from [`architecture.md`](../architecture.md), titled "Architecture — Updated Draft v2" with status "Architecture review draft".

- `architecture.md` is kept as the historical source of this first breakdown into documents. It is no longer maintained.
- Record new or changed decisions here, not in `architecture.md`.
- The [traceability report](architecture-v2-traceability.md) shows where each section of `architecture.md` went.
- Throughout `docs/`, `§N.N` refers to a section of `architecture.md`.

## Statement status

Every statement has one of four statuses.

| Status | Meaning | How it is marked |
|---|---|---|
| Accepted | Decided. | No tag in the architecture documents. ADRs with status Accepted. Requirements. |
| Proposed | The source calls it proposed, candidate, or potential, gives it only as an example ("such as"), or offers it only as an option ("may"). A "may" that grants permission inside an accepted rule stays Accepted, as in "Applications may depend on `contracts`". | **Proposed** |
| Open | Not decided yet. | **Open**, with a reference to [OD-NN](decisions/README.md#open-decisions) |
| Future | Belongs to V2, V3, or a phase the source calls "later" or "future". | **Future**, and listed in the [roadmap](implementation/roadmap.md) |

Two more conventions apply:

- In diagrams, a dotted line or a label containing "Proposed", "Open", or "Future" marks an element that is not Accepted.
- Modal verbs (must, should, will, may) keep the wording used in `architecture.md`. No statement has been made stronger than its source.

## Index

### Overview

- [Project overview](overview/project-overview.md): what REMP is and is not, its objectives, the scope of each version, and terminology. Read this when you start working on REMP or when a term is unclear.
- [System context](overview/system-context.md): REMP's boundary, the actors and systems around it, and the interfaces that cross the boundary. Read this when work crosses that boundary or changes what is publicly exposed.

### Requirements

- [Functional requirements](requirements/functional-requirements.md): FR-001 to FR-041, including the failure demonstrations. Read this when you implement or verify behaviour.
- [Non-functional requirements](requirements/non-functional-requirements.md): NFR-001 to NFR-035, covering bounded resources, delivery guarantees, boundaries, observability, deployment, and security. Read this when you work on reliability, module boundaries, observability, deployment, or security.

### Architecture

- [System architecture](architecture/system-architecture.md): principles, applications and the main flow, communication rules, and repository and build structure. Read this before you change the structure or how applications and modules communicate.
- [Components](architecture/components.md): the applications and their internal modules. Read this to find out which component owns a responsibility.
- [Edge](architecture/edge.md): acquisition simulation, queues, processing, publishing, runtime configuration, and operational states. Read this when you work on the Edge application.
- [Central](architecture/central.md): ingestion, validation, idempotent persistence, acknowledgement order, retry and DLT, scaling, and controls. Read this when you work on the Central application.
- [Demo UI](architecture/demo-ui.md): browser communication, state projection, health, dashboard, activity log, and controls. Read this when you work on the Demo UI.
- [Contracts and messaging](architecture/contracts-and-messaging.md): the `contracts` project, MonitoringEvent, DemoEvent, Kafka topics, schema evolution, and broker topology. Read this before you change a message contract or the Kafka setup.
- [Reliability model](architecture/reliability-model.md): delivery from end to end, buffering points, backpressure versus recovery, and V1 limitations. Read this when you reason about failures, backlogs, or guarantees.
- [Observability](architecture/observability.md): instrumentation, candidate metrics, and health semantics. Read this when you add metrics, logs, or health checks.
- [Deployment](architecture/deployment.md): Compose deployment, delivery and hosting, demo environments, and reset. Read this when you change deployment, delivery, or the demo environment.
- [Technology stack](architecture/technology-stack.md): the target stack and the principles for choosing technologies. Read this before you add or change a technology or dependency.

### Decisions

- [Decisions](decisions/README.md): the index of ADR-001 to ADR-032, the open decisions, and the ones resolved so far. Read this before you change an accepted decision, or when a task touches an open one.

### Implementation

- [Roadmap](implementation/roadmap.md): the plans and their status, the direction for V2 and V3, and future capabilities. Read this when you plan work or need to check whether something is in scope.
- [V1 implementation plan](implementation/v1-reliable-event-pipeline/plan.md): the V1 phases and their status. Read this when you implement V1.

### Traceability

- [Traceability report for architecture.md](architecture-v2-traceability.md): where each section of `architecture.md` went, and what was consolidated, referenced, or left out. Read this to check how the original architecture was carried over.

## Documentation structure

The structure follows [Project Documentation](../../engineering-standards/principles/project-documentation.md) in the engineering standards, with these departures:

- **Seven extra architecture documents.** `architecture/` has one document per application (`edge.md`, `central.md`, `demo-ui.md`), because §4, §6, and §7 are too large for a single `components.md`. It also has one document per concern that `architecture.md` treats as a top-level section: `contracts-and-messaging.md` (§5), `observability.md` (§8), `deployment.md` (§9), and `reliability-model.md` (§11). `components.md` remains the catalogue of applications and modules.
- **The traceability report is at the root of `docs/`.**
- **Terminology** is a section of the [project overview](overview/project-overview.md#terminology), not a separate glossary.
- **Open decisions** are listed in [decisions/README.md](decisions/README.md#open-decisions), next to the ADR index.
- **ADRs** use the standards' [ADR template](../../engineering-standards/templates/adr.md) with one added metadata line, **Source**, which cites the sections of `architecture.md` that each ADR comes from, or the open decision it resolves.

## Deviations from engineering standards

| Rule | Deviation | Reason | Decisions |
|---|---|---|---|
| [Architecture § Modularity and distributed systems](../../engineering-standards/principles/architecture.md#modularity-and-distributed-systems): prefer cohesive modules and in-process boundaries when they are sufficient; microservices are not the default; do not introduce microservices or messaging merely to demonstrate familiarity with them. | REMP is split into three independently deployable applications connected by Kafka. Demonstrating distributed-system behaviour and supporting learning objectives are part of the reason for that choice (§1, §1.1, §2.4). | REMP exists to demonstrate reliable event handling, backpressure, recovery, observability, and distributed-system behaviour (§1). The distribution is what the project is about, not a side effect of it. Recording this deviation keeps the distribution from being "simplified" away. | [ADR-002](decisions/ADR-002-independently-deployable-applications.md), [ADR-007](decisions/ADR-007-kafka-edge-to-central-transport.md) |
| [Security § Authentication and authorization](../../engineering-standards/principles/security.md#authentication-and-authorization) and [§ Communication and infrastructure](../../engineering-standards/principles/security.md#communication-and-infrastructure): consider authentication and authorisation from the beginning, and restrict administrative endpoints. | Visitors to the public demo are anonymous. Anyone can use the Demo UI's controls, which change Edge and Central settings and inject failures, without authentication or authorisation. | The demo is public and shared ([ADR-027](decisions/ADR-027-shared-demo-environment.md)), and letting any visitor drive it is the point. The exposure is limited: only the Demo UI is reachable from the internet, every setting is checked against its allowed range, Nginx rate-limits the commands, and the fault commands exist only when a demo setting enables them. | [ADR-032](decisions/ADR-032-security-model-for-the-public-demo.md), [ADR-031](decisions/ADR-031-failure-injection.md) |
| [Security § Data ownership and access control](../../engineering-standards/principles/security.md#data-ownership-and-access-control): client-supplied identity MUST NOT be trusted without verification. | Central trusts the `edgeId` inside a MonitoringEvent. Kafka authentication proves that the Edge application sent it, but not which Edge instance, so one Edge could claim another's `edgeId`. | Only the Edge application's Kafka user may write to `monitoring.events`, and every Edge runs inside the operator's own Compose deployment. Verifying each instance would need per-Edge credentials plus per-Edge topics or signed messages, because Kafka does not tell a consumer which user produced a record. V1 does not need that. | [ADR-032](decisions/ADR-032-security-model-for-the-public-demo.md), [ADR-018](decisions/ADR-018-validation-before-persistence.md) |
| [Resilience § Retries](../../engineering-standards/principles/resilience.md#retries): retries should be bounded; limit attempts. | Edge Publishing and Central Ingestion retry transient failures without an attempt limit. Each attempt is bounded by timeouts, and the backoff is capped. | Giving up would either discard a valid event at Edge or move it out of the path into PostgreSQL at Central, breaking the delivery guarantees ([ADR-014](decisions/ADR-014-publishing-owns-events-until-confirmed.md), [ADR-019](decisions/ADR-019-at-least-once-idempotent-persistence.md)). Instead, the pipeline stalls visibly: Edge applies backpressure, and Central's consumer lag grows until the dependency recovers. Only failures caused by the message itself are given up. | [ADR-035](decisions/ADR-035-central-failure-classification-and-retry.md), [ADR-036](decisions/ADR-036-edge-terminal-publication-failures.md) |

The two security rows were candidates D3 and D4 when `docs/` was derived. Candidate D2 needs no deviation: REMP's HTTP APIs follow the standards' [API Design](../../engineering-standards/principles/api-design.md#versioning-and-compatibility) conventions, so the candidate Edge paths in §4.5 will change when the schemas are designed ([OD-01](decisions/README.md#open-decisions)). The [traceability report](architecture-v2-traceability.md#candidate-deviations-not-recorded) describes the original candidates.
