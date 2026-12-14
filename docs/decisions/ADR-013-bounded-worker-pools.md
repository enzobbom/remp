# ADR-013: Bounded worker pools for Processing and Publishing

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §4.3, §4.4, §14

## Context

Processing is CPU-bound work on measurements that can be processed independently (§4.3). Publishing workers perform blocking waits or other blocking I/O against Kafka (§4.4).

## Decision drivers

- Prefer bounded resources (§1.2, principle 2).
- Reserve CPU capacity for acquisition, publishing, the JVM, and the operating system (§4.3).

## Options considered

### Option 1: A bounded number of platform threads for Processing

- Benefits: CPU-bound processing can benefit from multiple workers when measurements are independently processable (§4.3).
- Costs and risks: More workers do not guarantee linear throughput gains, because contention, shared state, memory bandwidth, and coordination can become bottlenecks (§4.3).

### Option 2: Virtual threads for Processing

- Benefits: Not documented in the source.
- Costs and risks: Virtual threads are primarily useful for high-concurrency blocking I/O and do not create additional CPU parallelism (§4.3).

### Option 3: Virtual threads for Publishing workers

- Benefits: Suited to workers that perform blocking waits or other blocking I/O (§4.4).
- Costs and risks: They do not make the Kafka producer faster, and Kafka, broker capacity, network bandwidth, and in-flight requests remain finite (§4.4).

## Decision

- The Processing worker count is configurable within a bounded maximum. A bounded number of platform threads is the starting point for this CPU-bound work, with an initial limit related to the available CPU cores (§4.3).
- The Publishing worker count is configurable and bounded. A small number of workers is enough initially (§4.4).
- **Proposed:** Publishing workers may use virtual threads when they perform blocking waits or other blocking I/O (§4.4). Even then, virtual threads must not be treated as unlimited publishing capacity (§4.4).
- **Proposed:** a Publishing worker may wait for the send result. This keeps the number of in-flight operations bounded and makes ownership and retry behaviour explicit (§4.4).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Adding Processing workers does not guarantee a proportional gain in throughput (§4.3).

## Follow-up

- [ ] Worker defaults and configured maxima ([OD-04](README.md#open-decisions)).
- [ ] In-flight request settings ([OD-05](README.md#open-decisions)).
- [ ] Whether worker counts appear in the initial UI ([OD-11](README.md#open-decisions)).
