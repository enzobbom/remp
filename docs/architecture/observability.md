# Observability

Observability is a core concern of the project, not merely a UI feature (§8). The decisions are recorded in [ADR-023](../decisions/ADR-023-observability-instrumentation.md), and general guidance is in the engineering standards' [Observability](../../../engineering-standards/principles/observability.md). `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## Instrumentation

- **Health and metrics:** Spring Boot Actuator and Micrometer ([NFR-022](../requirements/non-functional-requirements.md)).
- **Logs:** structured, with identifiers that let activity be correlated across Edge, Kafka, and Central ([NFR-023](../requirements/non-functional-requirements.md)). The **Proposed** `correlationId` field of MonitoringEvent provides optional correlation across related operations ([Contracts and messaging](contracts-and-messaging.md#monitoringevent)).
- **Prometheus and Grafana:** V1 does not need its own Prometheus and Grafana deployment, but metrics are exposed so that one could be added later ([NFR-024](../requirements/non-functional-requirements.md)).

## Edge metrics

**Proposed** candidate metrics (§8.2). Names, labels, and intervals are open ([OD-08](../decisions/README.md#open-decisions)).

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

Queue depth and capacity should be displayed together ([FR-020](../requirements/functional-requirements.md)). Enqueue wait duration shows that backpressure is slowing a producer, even before a queue is completely full (§8.2).

## Central metrics

**Proposed** candidate metrics (§8.3):

- `events_consumed_total`
- `events_persisted_total`
- `events_rejected_total`
- `events_duplicate_total`
- `event_persistence_duration`
- `event_processing_errors_total`
- Kafka consumer lag
- DLT message count/rate

Consumer lag is measured from Kafka's consumer-group state ([NFR-026](../requirements/non-functional-requirements.md)).

## Health semantics

Health reporting keeps application liveness separate from the health of dependencies and of the pipeline ([NFR-025](../requirements/non-functional-requirements.md)). For example, Kafka may be unavailable while Edge stays alive and buffers events for a while. In that case health reporting should show the dependency failure and the resulting degraded or backpressured state, without necessarily declaring the Edge process dead (§8.4). Edge's **Proposed** operational states are described in [Edge](edge.md#operational-states).

The Demo UI gets health information on its own, through HTTP checks ([FR-019](../requirements/functional-requirements.md)).

The Demo UI collects the dashboard's metrics, consumer lag, and the health of Kafka and the database itself; see [ADR-030](../decisions/ADR-030-demo-ui-collects-dashboard-data.md).

General rules on liveness and readiness are in [Observability § Health and readiness](../../../engineering-standards/principles/observability.md#health-and-readiness).
