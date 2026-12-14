# ADR-010: Simulated acquisition with one representative value per DAQ chunk

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §1, §4.1, §4.2, §11.2

## Context

REMP focuses on reliable event handling. It does not try to reproduce real acoustic hardware or complex signal processing (§1); see the [Project overview](../overview/project-overview.md#what-remp-deliberately-is-not). A physical DAQ may sample at 48 kHz and deliver chunks of, for example, 4,800 samples, and Edge receives one preprocessed chunk at a time (§4.1).

## Decision drivers

- Focus on reliable event handling, backpressure, recovery, observability, and distributed-system behaviour (§1).
- Use the simplest mechanism that demonstrates the required engineering concept (§1.2, principle 6).

## Options considered

### Option 1: One generated numeric value per chunk

- Benefits: Not documented in the source.
- Costs and risks: Does not reproduce physical DAQ buffering or overrun behaviour (§4.2, §11.2).

### Option 2: Simulate raw acoustic samples or DAQ hardware buffers

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. REMP does not do this (§4.1).

### Option 3: Episode aggregation, deduplication of consecutive anomalies, FFT, machine learning, or complex signal processing

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. None of these are implemented in V1 (§4.1).

## Decision

- Edge represents each preprocessed DAQ chunk with one generated numeric value (§4.1).
- The acquisition rate is configured in chunks per second, under a name such as `chunkRate` or `acquisitionRate` rather than `samplingRate` (§4.1).
- A configurable anomaly probability controls the expected fraction of abnormal chunks (§4.1).
- Only abnormal measurements produce Kafka MonitoringEvents. Normal measurements stay in the Edge processing pipeline (§4.1).
- V1 models one event per anomalous measurement (§4.1).

The details of the simulation are in [Edge](../architecture/edge.md#acquisition-and-measurement-simulation).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- The simulator does not reproduce physical DAQ hardware buffering or overrun behaviour (§11.2).

## Follow-up

- [ ] Deterministic or seeded-random anomaly generation ([OD-10](README.md#open-decisions)).
- [x] How anomaly probability and the detection thresholds interact ([ADR-029](ADR-029-severity-thresholds-drive-simulation-and-detection.md)).
- [x] Event type, severity, metric, and unit of a simulated problem ([ADR-029](ADR-029-severity-thresholds-drive-simulation-and-detection.md)).
