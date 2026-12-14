# Demo UI

The Demo UI is an independent Spring Boot application built with Spring MVC, Thymeleaf, Vanilla JavaScript, and Server-Sent Events ([ADR-021](../decisions/ADR-021-demo-ui-technology.md)). It is not part of the critical monitoring pipeline: when the Demo UI is stopped, Edge and Central keep operating ([ADR-022](../decisions/ADR-022-demo-ui-independent-observer.md)). Its modules are Control, DemoEvents, and Health, with Dashboard as the presentation layer ([Components](components.md#internal-modules)). `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## Browser communication

```mermaid
flowchart LR
    B["Browser"] -->|"HTTP commands"| UI["Demo UI"]
    UI -->|"SSE updates"| B
    UI -->|"forwarded commands over HTTP"| E["Edge instances"]
    UI -->|"forwarded commands over HTTP"| C["Central"]
    UI -->|"health and status polling over HTTP"| E
    UI -->|"health and status polling over HTTP"| C
    E -->|"DemoEvents"| K[("Kafka<br/>demo.events")]
    C -->|"DemoEvents"| K
    K -->|"DemoEvents"| UI
    UI -->|"consumer lag and broker health"| K
```

Each direction of communication uses its own channel (§7.1):

- The browser sends commands to the Demo UI over HTTP, and the Demo UI passes them on to the public APIs of Edge or Central.
- Edge and Central publish DemoEvents to Kafka, and the Demo UI consumes them to keep its in-memory state projection up to date.
- The browser receives updates through SSE.

SSE is used rather than WebSockets because updates only need to flow from server to browser, while commands travel separately over HTTP ([ADR-021](../decisions/ADR-021-demo-ui-technology.md)).

Visitors are anonymous, and the Demo UI is the only service reachable from the internet ([ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md)).

**Open:** how the Demo UI finds and addresses several Edge instances ([OD-28](../decisions/README.md#open-decisions)).

## State projection and health

The Demo UI keeps its view of the system as a projection of DemoEvents held in memory. In V1 that projection is not durable, so a restart of the Demo UI may lose its event history and projection (§7.2). Rebuilding after a restart is covered by [FR-018](../requirements/functional-requirements.md).

Health is polled over HTTP, independently of DemoEvents, because Kafka may itself be unavailable. An unavailable Kafka cannot deliver the event that reports its own outage (§7.2; [FR-019](../requirements/functional-requirements.md)).

## Dashboard

The dashboard prioritises useful operational metrics and the state of the architecture over a flood of individual event messages (§7.3). Its key metrics are listed in [FR-020](../requirements/functional-requirements.md). Cumulative counters are shown next to rolling interval rates, so that visitors can see both the total workload and the current throughput (§7.3; [FR-021](../requirements/functional-requirements.md)).

The Demo UI's server side collects the dashboard data itself and pushes it to browsers over SSE ([ADR-030](../decisions/ADR-030-demo-ui-collects-dashboard-data.md)):

- About once per second, it polls a status endpoint and the health endpoint of each Edge instance and of Central.
- It reads consumer lag and Kafka health directly from Kafka, so both stay accurate while Central is stopped or has crashed.
- It takes database health from Central's health endpoint.
- It computes rates from successive counter values.

**Open:**
- What "the current demo session" means ([OD-27](../decisions/README.md#open-decisions)).
- Metric names and intervals ([OD-08](../decisions/README.md#open-decisions)).

## Activity log and event history

The activity log records meaningful user actions and system state transitions. It never gets one entry per MonitoringEvent, because a high anomaly rate can generate hundreds of events per second and would make the log unusable (§7.4; [FR-022](../requirements/functional-requirements.md)).

**Proposed** example entries (§7.4):

- Edge started.
- Central consumer stopped.
- Kafka connectivity lost.
- Consumer lag increasing.
- Central consumer restarted.
- Edge entered backpressure.
- Edge recovered.

A user command enters the log only after the target application confirms that it succeeded. The UI does not report success just because a button was clicked (§7.4; [OD-40](../decisions/README.md#open-decisions)).

Individual MonitoringEvents are shown in a separate event-history view, with filtering and pagination ([FR-025](../requirements/functional-requirements.md)).

**Open ([OD-25](../decisions/README.md#open-decisions)):**
- The view needs a Central API over the persisted events, and the source does not describe one.
- The source does not say which version includes the view.

## Controls and failure injection

Controls call explicit public APIs of the application that owns the setting or operation. They never change another application's internal state directly ([ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md)). V1 will provide manual controls for acquisition rate and processing capacity ([ADR-015](../decisions/ADR-015-manual-capacity-controls.md)).

**Proposed** controls (§7.5):

- Start/stop Edge.
- Change acquisition chunk rate.
- Change anomaly probability.
- Change detection threshold.
- Configure artificial processing delay ([OD-34](../decisions/README.md#open-decisions)).
- Change Processing worker count within its configured maximum ([OD-11](../decisions/README.md#open-decisions)).
- Change Publishing worker count within its configured maximum ([OD-11](../decisions/README.md#open-decisions)).
- Stop/restart Central consumption ([OD-30](../decisions/README.md#open-decisions)).
- Configure a Central throughput limit.
- Increase workload and restore normal workload.

The failures these controls cannot cause are injected as decided in [ADR-031](../decisions/ADR-031-failure-injection.md):

- Edge fault commands publish a duplicate or an invalid MonitoringEvent.
- A Central fault command makes Central halt right after its next database commit, before the offset is acknowledged.
- The Demo UI cuts and restores the Edges' connection to Kafka through Toxiproxy.

The fault commands exist only when a demo setting enables them.
