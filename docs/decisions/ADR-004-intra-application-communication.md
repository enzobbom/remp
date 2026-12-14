# ADR-004: Module APIs and synchronous application events inside an application

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §3.1, §3.2

## Context

Modules inside one application need to issue commands to each other and to announce that something happened (§3.1). Spring application events are in-process notifications, not a message broker. By default Spring's application event multicaster invokes listeners synchronously in the publisher's thread, with no automatic queue, thread pool, or asynchronous execution (§3.2).

## Decision drivers

- Make data flow explicit, with a bounded hand-off between stages (§1.2, principle 1).
- Prefer bounded resources (§1.2, principle 2).

## Options considered

### Option 1: Application events

- Benefits: A module can announce that something happened without needing a listener's result (§3.2).
- Costs and risks: Listeners execute as part of the publisher's call path (§3.2).

### Option 2: Direct module API calls

- Benefits: The caller receives an acknowledgement or a return value (§3.2).
- Costs and risks: Not documented in the source.

### Option 3: Asynchronous application-event handling

- Benefits: Not documented in the source.
- Costs and risks: Requires explicit decisions about executors, ordering, exceptions, shutdown, and backpressure (§3.2).

### Option 4: One application event per measurement

- Benefits: Not documented in the source.
- Costs and risks: Not suitable for high-frequency data, which uses a dedicated producer-consumer mechanism instead (§3.2).

## Decision

- Internal modules communicate through public module APIs or in-process Spring application events (§3.1).
- Application events are for announcing that something happened when no listener result is needed. Direct module APIs are for commands and queries whose caller needs an acknowledgement or a return value (§3.2).
- Asynchronous application-event handling should not be assumed merely because application events are used (§3.2).
- High-frequency data transport uses a dedicated producer-consumer mechanism rather than one application event per measurement (§3.2). In Edge this mechanism is the measurement queue; see [ADR-011](ADR-011-bounded-queues-blocking-backpressure.md).

The general distinction between in-process and integration events is in [Spring § Events and messaging](../../../engineering-standards/stacks/spring.md#events-and-messaging).

## Consequences

### Positive

- Commands receive a success or failure acknowledgement (§4.5).

### Negative or trade-offs

- A listener's work runs in the publisher's call path, so the Publishing listener only performs a lightweight hand-off (§4.4); see [ADR-012](ADR-012-processing-to-publishing-hand-off.md).

## Follow-up

- None documented in the source.
