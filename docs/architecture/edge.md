# Edge

The Edge application simulates a monitoring device. It acquires representative measurements, detects abnormal conditions, and publishes detected problems (§4). Several Edge instances run at the same time (§1, §3). Its modules are Acquisition, Processing, and Publishing ([Components](components.md#internal-modules)). `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## Pipeline

```mermaid
flowchart LR
    A["Acquisition"] -->|"enqueue, blocks when full"| MQ[("Measurement queue<br/>bounded, FIFO")]
    MQ -->|"FIFO"| P["Processing workers<br/>bounded"]
    P -->|"ProblemDetected<br/>synchronous application event"| L["Publishing listener"]
    L -->|"enqueue, blocks when full"| PQ[("Publishing queue<br/>bounded")]
    PQ --> W["Publishing workers<br/>bounded"]
    W -->|"MonitoringEvent, key edgeId"| K[("Kafka<br/>monitoring.events")]
    K -->|"publication confirmed"| W
```

When Kafka is slow or unavailable, backpressure travels back up the pipeline (§4.4):

1. The Publishing workers stop making progress.
2. The Publishing queue fills, and the listener blocks.
3. Because the listener is blocked, Processing stops consuming measurements.
4. The measurement queue fills, and Acquisition blocks.

The buffering points and the recovery model are covered in the [Reliability model](reliability-model.md).

## Acquisition and measurement simulation

REMP does not simulate raw acoustic samples or actual DAQ hardware buffers ([ADR-010](../decisions/ADR-010-simulated-acquisition.md)). A physical DAQ may sample at 48 kHz and deliver chunks that contain, for example, 4,800 samples. Edge receives one preprocessed chunk at a time and represents it with one generated numeric value (§4.1).

At a configured rate of 100 chunks per second, Edge receives 100 representative numeric values per second. Each value conceptually stands for one DAQ chunk, not for an individual raw audio sample (§4.1). That is why the rate's configuration name is chosen along the lines of `chunkRate` or `acquisitionRate`, in chunks per second, rather than `samplingRate`. §4.5 and §4.7 use `chunkRate` ([OD-01](../decisions/README.md#open-decisions)).

The simulation has three distinct rates (§4.1):

| Rate | Meaning |
|---|---|
| Acquisition rate | Representative chunks generated per second |
| Processing rate | Chunks evaluated per second |
| Event rate | Abnormal measurements detected and emitted as problem events per second |

The anomaly probability sets the expected fraction of abnormal chunks. At 100 chunks/s and a 5% anomaly probability, Edge produces about 5 problem events/s over time (§4.1). Only abnormal measurements become MonitoringEvents ([FR-005](../requirements/functional-requirements.md)).

V1 produces one event per anomalous measurement. It does not aggregate episodes or deduplicate consecutive anomalies, and it uses no FFT, machine learning, or complex signal processing (§4.1).

The simulator generates values relative to the severity thresholds that Processing uses ([ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)):

- The anomaly probability is the share of generated values above the lowest threshold.
- A configurable share for each severity level sets how those values are split across the levels.
- When a threshold or a share changes, generation follows the new values.

**Open:** whether anomaly generation is deterministic or seeded-random ([OD-10](../decisions/README.md#open-decisions)).

## Acquisition-to-Processing queue

Acquisition and Processing run independently and communicate through a bounded Java `BlockingQueue<Measurement>` (§4.2; [ADR-011](../decisions/ADR-011-bounded-queues-blocking-backpressure.md)):

- Acquisition generates a measurement and enqueues it.
- Processing consumes measurements in FIFO order and evaluates them.
- The queue capacity is configurable ([OD-04](../decisions/README.md#open-decisions)).
- The queue decouples producer and consumer and absorbs temporary differences in rate.
- When the queue is full, Acquisition waits instead of dropping the measurement.

This simulates a controlled slowdown of the producer, not the behaviour of a physical DAQ. Real hardware may keep sampling into a hardware or driver buffer after the application stops reading, and an overrun can occur when that buffer fills. A real integration needs an explicit policy for this, such as pausing acquisition, reducing the hardware rate, increasing the available buffering, or reporting a controlled acquisition failure (§4.2).

**Future:** a UI may expose a latest-value or `peek` view for visualisation. That view is separate from the FIFO processing queue: the processing pipeline must retain every queued measurement, while a display generally needs only the most recent value (§4.2).

## Processing

Processing consumes measurements, evaluates each one against the configurable severity thresholds, and identifies abnormal conditions (§4.3; [ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)). A value above the lowest threshold is abnormal, and its severity is the highest level whose threshold it is above. For each abnormal measurement, Processing publishes an internal `ProblemDetected` Spring application event ([ADR-012](../decisions/ADR-012-processing-to-publishing-hand-off.md)). The event should carry enough information for Publishing to build the external MonitoringEvent (§4.3).

**Proposed** content of the event (§4.3):

- Measurement value and metric/unit
- Configured threshold
- Problem/event type
- Severity
- Detection timestamp
- Edge identity and correlation information where applicable

V1 has a single event type, `HIGH_LEVEL`, and two severity levels, `WARNING` and `CRITICAL`, with default thresholds of 80 dB and 90 dB. The metric is `SPL` (sound pressure level), in `dB`, and a problem event reports the threshold of the level it reached ([ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)). Event type, severity, and metric are enums in `contracts` ([ADR-028](../decisions/ADR-028-event-type-and-severity-enums.md), [ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)).

Processing knows only that a problem was detected. Publishing owns the transport and the external representation, so Processing does not depend on Kafka or on the external contract (§4.3; [NFR-018](../requirements/non-functional-requirements.md)).

The Processing worker count is configurable within a bounded maximum, and each worker is a platform thread ([ADR-013](../decisions/ADR-013-bounded-worker-pools.md)). A reasonable initial limit relates to the number of available CPU cores. It should leave CPU capacity for acquisition, publishing, the JVM, and the operating system (§4.3).

**Open:**
- The default share of each severity level ([OD-04](../decisions/README.md#open-decisions)).
- The artificial processing delay ([OD-34](../decisions/README.md#open-decisions)). The source says the delay "may be provided" as a demonstration control. It does not model the real cost of industrial signal processing; it lets the queue fill so that a slow-consumer bottleneck becomes visible (§4.3).

## Processing-to-Publishing hand-off

Publishing listens for `ProblemDetected`. Its listener only hands the event off: it enqueues the event into the bounded Publishing queue and returns. Dedicated Publishing workers consume that queue and perform the Kafka I/O, so Kafka network operations do not run directly in the Processing call path (§4.4; [ADR-012](../decisions/ADR-012-processing-to-publishing-hand-off.md)).

If Kafka is unavailable or slow, the workers may stop making progress and the queue eventually fills. The listener then blocks while it tries to enqueue. Processing is held up as a result, and, through the measurement queue, so is Acquisition (§4.4).

The Publishing worker count is configurable and bounded ([ADR-013](../decisions/ADR-013-bounded-worker-pools.md)). Kafka's Java producer is already asynchronous: `KafkaTemplate.send()` returns a future, and virtual threads do not make the producer faster (§4.4). Whether a worker waits for the send result is **Proposed** ([ADR-013](../decisions/ADR-013-bounded-worker-pools.md)).

Each event stays owned by Publishing until Kafka confirms it, and its `eventId` is reused across retries ([ADR-014](../decisions/ADR-014-publishing-owns-events-until-confirmed.md)).

## Runtime configuration and control

Edge exposes a public HTTP API for configuration and operational commands, and the Demo UI calls this API instead of reaching into Edge's modules ([ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md)).

**Proposed** candidate endpoints (§4.5); their exact schemas are open ([OD-01](../decisions/README.md#open-decisions)):

- `GET /api/edge/config`
- `PUT /api/edge/config`
- `POST /api/edge/start`
- `POST /api/edge/stop`
- `GET /api/edge/status`

The API follows the engineering standards' [API Design](../../../engineering-standards/principles/api-design.md#resources-and-paths) conventions, such as `/api/v1/...` paths and plural nouns, so the candidate paths above will change when the schemas are designed. The Demo UI polls the status endpoint for the dashboard's counters, queue depths, and state ([ADR-030](../decisions/ADR-030-demo-ui-collects-dashboard-data.md)).

The runtime configuration includes the following settings (§4.5):

- `chunkRate`
- `anomalyProbability`
- A threshold for each severity level, which replaces the source's single `threshold` ([ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md))
- A share of abnormal values for each severity level ([ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md))
- An optional artificial processing delay ([OD-34](../decisions/README.md#open-decisions))
- The Processing worker count, within a configured maximum
- The Publishing worker count, within a configured maximum

Defaults and maxima are open ([OD-04](../decisions/README.md#open-decisions)).

Ownership of the settings is split by module (§4.5):

- Acquisition owns the acquisition-related settings.
- Processing owns the detection and processing settings. The simulator in Acquisition also reads the thresholds ([ADR-029](../decisions/ADR-029-severity-thresholds-drive-simulation-and-detection.md)).
- The source does not say which module owns the Publishing worker count ([OD-01](../decisions/README.md#open-decisions)).

The public Edge API can present all of these settings as one configuration.

Each command checks its input, then calls the owning module directly, because the caller needs to know whether the command succeeded or failed (§4.5). **Proposed:** after a successful change, an application event may notify interested modules (§4.5).

Configuration changes must be safe while workers are running. Swapping in a complete, immutable configuration object at once is preferred over changing several fields one by one ([ADR-016](../decisions/ADR-016-runtime-control-through-public-apis.md)). The UI shows the configuration that Edge returns ([FR-024](../requirements/functional-requirements.md)).

For the failure demonstrations, Edge has two fault commands, available only when a demo setting enables them: one re-sends the last event that Kafka confirmed, and one sends an event that Central rejects. The Edges also reach Kafka through Toxiproxy, which the Demo UI can use to cut and restore the connection ([ADR-031](../decisions/ADR-031-failure-injection.md)).

**Open:** what `stop` does with queued measurements and unpublished events ([OD-22](../decisions/README.md#open-decisions)).

## Buffering, failure, and overload behaviour

V1 uses bounded in-memory queues and an explicit blocking policy ([ADR-011](../decisions/ADR-011-bounded-queues-blocking-backpressure.md)):

- When the measurement queue is full, Acquisition blocks.
- When the Publishing queue is full, Processing blocks while it hands off a detected problem.
- Publishing retries transient Kafka failures according to an explicit policy for the producer and the application ([OD-05](../decisions/README.md#open-decisions)).
- A problem event stays owned by Publishing until it is published successfully or a terminal failure is explicitly reported ([ADR-036](../decisions/ADR-036-edge-terminal-publication-failures.md)):
  - A terminal failure is caused by the event itself, so that sending it again cannot succeed: it cannot be serialized, or Kafka rejects it as too large. Publishing gives the event up and reports it with an ERROR log entry containing the whole event, a counter metric, and a DemoEvent.
  - Every other failure, including an unreachable broker, timeouts, and authorization errors, is retried with the same `eventId` and without an attempt limit. This is what makes the queues fill and backpressure reach Acquisition.
- No measurement or problem event is intentionally dropped when a queue overflows.

This deliberately simple policy keeps memory bounded and avoids silently discarding queued work while the Edge process stays alive. The buffers are in memory, though. If the Edge process crashes or the machine loses power, queued measurements and unpublished events may be lost. V1 does not guarantee durable offline operation (§4.6).

**Future:** a local durable event store is the direction for V2; see the [roadmap](../implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation).

## Operational states

**Proposed** (§4.8): Edge may expose operational states such as these:

| State | Meaning |
|---|---|
| `NORMAL` | The pipeline is operating within configured capacity. |
| `DEGRADED` | A dependency failure or rising queue pressure is affecting normal operation. |
| `BACKPRESSURED` | One or more bounded queues are full or are causing upstream work to wait. |
| `RECOVERING` | Dependencies have recovered and buffered work is draining. |

These states describe how the pipeline is operating, not whether the process is alive. Kafka may be unavailable while Edge stays alive and keeps working for a while on its in-memory buffers, so a dependency failure does not prove that the Edge process is dead (§4.8). Health semantics are described in [Observability](observability.md#health-semantics).

**Open ([OD-29](../decisions/README.md#open-decisions)):**
- DemoEvents, the activity log, and a candidate metric all rely on Edge entering and leaving backpressure.
- The states overlap.
- Their transitions and detection criteria are undefined.

## Throughput imbalance and recovery

The backpressure and recovery model in §4.7 applies to Edge's queues. It is described in the [Reliability model](reliability-model.md#backpressure-and-recovery). V1's manual capacity controls are decided in [ADR-015](../decisions/ADR-015-manual-capacity-controls.md).
