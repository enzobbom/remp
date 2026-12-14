# ADR-020: Retry transient failures and dead-letter permanently invalid messages

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §5.3, §6.6, §11.1

## Context

While consuming, Central can meet duplicate events, transient database or infrastructure failures, and permanently invalid messages (§6.6). General rules for retries are in [Resilience § Retries](../../../engineering-standards/principles/resilience.md#retries).

## Decision drivers

- Avoid retrying permanently invalid messages forever (§6.6).
- Keep invalid or unprocessable messages for inspection and possible later replay (§6.6).

## Options considered

### Option 1: Retry every failure until processing succeeds

- Benefits: Not documented in the source.
- Costs and risks: Rejected for permanently invalid messages, because the source says to avoid retrying them forever (§6.6, §11.1).

### Option 2: Classify each failure and route permanent ones to a dead-letter topic

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source.

## Decision

Each case is handled as follows (§6.6):

| Case | Handling |
|---|---|
| Duplicate event | The idempotent insert does nothing, and the message can be acknowledged. |
| Transient database or infrastructure failure | Do not acknowledge; retry according to the configured policy. |
| Permanently invalid message | Avoid retrying forever; route the message to `monitoring.events.dlt`. |
| Dead-letter topic (DLT) | Retains invalid or unprocessable messages for inspection and possible later replay. |

The DLT holds messages that cannot be processed successfully under the defined permanent-error policy (§5.3). The exact retry counts, the backoff, the classification of permanent versus transient failures, and the DLT replay process are defined during implementation (§6.6).

## Consequences

### Positive

- Invalid messages go to the DLT instead of being retried indefinitely (§11.1).

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [ ] Retry and backoff settings ([OD-05](README.md#open-decisions)).
- [ ] Error-handler configuration ([OD-06](README.md#open-decisions)).
- [ ] DLT replay and inspection workflow ([OD-07](README.md#open-decisions)).
- [x] Classifying failures as permanent or transient ([ADR-035](ADR-035-central-failure-classification-and-retry.md)).
- [x] What happens when retries for a transient failure are exhausted ([ADR-035](ADR-035-central-failure-classification-and-retry.md)).
