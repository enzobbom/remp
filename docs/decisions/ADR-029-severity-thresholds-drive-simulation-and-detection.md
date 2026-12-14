# ADR-029: Severity thresholds drive both simulation and detection

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** Resolves [OD-14](README.md#resolved-decisions) and [OD-15](README.md#resolved-decisions); decided on 2026-12-01. Background: `architecture.md` §4.1, §4.3, §4.5, §5.1

## Context

Edge generates one value per DAQ chunk, and a configurable anomaly probability controls the expected fraction of abnormal chunks (§4.1; [ADR-010](ADR-010-simulated-acquisition.md)). Processing evaluates each measurement against a configurable threshold (§4.3). `architecture.md` did not say how these two settings interact, or how a problem's event type, severity, metric, and unit are derived from one value and one threshold. Central validates the event type and severity of every event ([FR-011](../requirements/functional-requirements.md)), so each problem needs both.

## Decision drivers

- The example in §4.1 should hold: at 100 chunks/s and a 5% anomaly probability, Edge produces about 5 problem events/s.
- Every problem needs a severity, and a single threshold only separates normal values from abnormal ones.

## Options considered

### Option 1: Generate values without regard to the thresholds

- Benefits: the simulator is independent of the detection settings, as a real signal source is.
- Costs and risks: the event rate depends on both the anomaly probability and the threshold, so the §4.1 example holds only for some thresholds.

### Option 2: Generate values relative to the thresholds

- Benefits: the event rate follows the anomaly probability whatever the thresholds are, and the share of each severity can be set directly.
- Costs and risks: the simulator depends on the detection settings.

## Decision

Option 2.

- **Severity levels.** Each severity level has its own configurable threshold. V1 has two levels, `WARNING` and `CRITICAL`, with default thresholds of 80 dB and 90 dB: a value above 80 dB is a warning, and a value above 90 dB is critical.
- **Detection.** Processing compares each value with the thresholds. A value above the lowest threshold is abnormal, and its severity is the highest level whose threshold it is above.
- **Generation.** The simulator knows the thresholds. The anomaly probability is the share of generated values that lie above the lowest threshold. A configurable share for each severity level sets how those values are split across the levels, such as "x% of problems are critical". When a threshold or a share changes, generation follows the new values.
- **Event type.** V1 has a single event type, `HIGH_LEVEL`.
- **Metric and unit.** The metric is `SPL`, sound pressure level, and its unit is `dB`. Both are fixed for V1 rather than derived from each value. The metric is an enum in `contracts`, like the event type and severity ([ADR-028](ADR-028-event-type-and-severity-enums.md)), and each metric has a fixed unit.
- **Reported threshold.** A problem event reports the threshold of the level it reached, for example 90 dB for a critical problem.

## Consequences

### Positive

- The problem-event rate is about `chunkRate` × `anomalyProbability`, whatever the thresholds are ([FR-002](../requirements/functional-requirements.md)).
- A demonstration can change the share of critical problems directly.

### Negative or trade-offs

- The simulation belongs to Acquisition and the thresholds to Processing (§4.5), so Acquisition has to read settings that Processing owns. A real signal source would not know the detection settings.
- The configuration grows to one threshold and one share per severity level. The thresholds have to increase from level to level, and the shares have to add up to 100%.
- Measurements already queued when a threshold changes were generated for the old thresholds, so the shares drift briefly after a change.

## Follow-up

- [ ] Default share of each severity level ([OD-04](README.md#open-decisions)).
- [ ] Design how Acquisition reads the thresholds that Processing owns without creating a module cycle ([Phase 3](../implementation/v1-reliable-event-pipeline/phase-3-edge-pipeline.md)).
- [ ] Choose deterministic or seeded-random generation ([OD-10](README.md#open-decisions)).
