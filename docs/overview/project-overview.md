# Project overview

This page explains what REMP is, what it deliberately leaves out, what it aims to achieve, and the terms the rest of the documentation uses. `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## What REMP is

The Reliable Edge Monitoring Platform (REMP) is a distributed industrial monitoring system with three kinds of applications (§1):

- **Edge applications**, of which several run at once. Each one simulates continuous acquisition, identifies abnormal conditions locally, and publishes domain events through Kafka.
- **Central**, which receives those events, validates them, and persists them.
- **The Demo UI**, a separate application that visualises the architecture, operational metrics, system activity, and how the system behaves under failure.

## What REMP deliberately is not

REMP is inspired by the continuous monitoring and acquisition parts of an industrial quality-control system. It concentrates on reliable event handling, backpressure, recovery, observability, and how a distributed system behaves. It does not try to reproduce real acoustic hardware or complex signal processing (§1). Edge does not simulate raw acoustic samples or DAQ hardware buffers ([ADR-010](../decisions/ADR-010-simulated-acquisition.md)).

## Core objectives

REMP's objectives (§1.1) are to:

- Simulate multiple independently deployable Edge applications.
- Model continuous acquisition and local anomaly detection.
- Publish only detected problem events to Kafka ([OD-37](../decisions/README.md#open-decisions)).
- Reliably ingest, validate, and persist events centrally.
- Demonstrate bounded buffering, backpressure, retries, idempotency, and recovery.
- Expose meaningful operational metrics and health information.
- Provide an interactive UI for configuration and failure injection.
- Keep the initial system understandable and deployable without unnecessary infrastructure.

The [traceability report](../architecture-v2-traceability.md#core-objectives-coverage) maps each objective to the requirements and decisions that carry it. The architectural principles are in [System architecture](../architecture/system-architecture.md#architectural-principles).

## Versions at a glance

| Version | Focus | Status |
|---|---|---|
| V1 | Reliable Edge-to-Central event pipeline | Plan agreed: [V1 implementation plan](../implementation/v1-reliable-event-pipeline/plan.md) |
| V2 | Durable Edge storage and offline operation | **Future**; direction in the [roadmap](../implementation/roadmap.md#v2--durable-edge-storage-and-offline-operation) |
| V3 | Distributed persistence and stronger system-wide reliability | **Future**; direction in the [roadmap](../implementation/roadmap.md#v3--distributed-persistence-and-stronger-system-wide-reliability) |

## Terminology

| Term | Meaning | § |
|---|---|---|
| Edge | The application that simulates a monitoring device. It acquires representative measurements, detects abnormal conditions, and publishes detected problems. Several Edge instances run at once. | §1, §4 |
| Central | The application that consumes MonitoringEvents from Kafka, validates them, and persists the accepted ones in PostgreSQL. | §6 |
| Demo UI | The independent application that visualises the system and lets visitors issue commands and inject failures. It observes and controls the pipeline but is not part of it. | §1.2, §7 |
| Chunk | A block of samples delivered by a physical DAQ, for example 4,800 samples from a DAQ sampling at 48 kHz. | §4.1 |
| Measurement | One generated numeric value that stands for one preprocessed DAQ chunk. It is not a single raw audio sample. | §4.1 |
| Acquisition rate (`chunkRate`) | Representative chunks generated per second. It is deliberately not called a sampling rate. | §4.1 |
| Processing rate | Chunks evaluated per second. | §4.1 |
| Event rate | Abnormal measurements detected and emitted as problem events per second. | §4.1 |
| Anomaly probability | The expected fraction of abnormal chunks. | §4.1 |
| Threshold | The configurable value that Processing compares each measurement with. | §4.3 |
| `ProblemDetected` | The internal Spring application event that Processing publishes when a measurement crosses the threshold. | §4.3 |
| MonitoringEvent | The external contract for a detected problem. Edge publishes it to Central through Kafka. | §5.1 |
| DemoEvent | The external contract for meaningful system activity or a state transition, consumed by the Demo UI. Not to be confused with the Demo UI's DemoEvents module. | §2.2, §5.2 |
| Measurement queue | The bounded FIFO queue between Acquisition and Processing. | §4.2 |
| Publishing queue | The bounded queue between Publishing's listener and the Publishing workers. | §4.4 |
| Backpressure | Limiting the accumulation of work: when a bounded queue is full, the work upstream of it waits. | §1.2, §4.2, §4.8 |
| Recovery | Restoring a sustainable balance between producer and consumer. Backpressure alone does not achieve it. | §1.2, §4.7 |
| DLT | The dead-letter topic `monitoring.events.dlt`, which holds messages that cannot be processed successfully under the permanent-error policy. | §5.3 |
| Consumer lag | How far Central's consumer group is behind on `monitoring.events`. It is measured from the consumer-group state. | §8.3, §10 |
| Activity log | The Demo UI's record of meaningful user actions and system state transitions. | §7.4 |
| Event history | The Demo UI's separate view of individual MonitoringEvents, with filtering and pagination. | §7.4 |
| Shared demo environment | The single V1 environment that all visitors use. | §9.3 |
