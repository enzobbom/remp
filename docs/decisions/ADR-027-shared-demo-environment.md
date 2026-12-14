# ADR-027: One shared demo environment in V1

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §9.3, §12

## Context

Visitors use the Demo UI to change configuration and inject failures (§1.1, §7.5). To keep visitors from affecting each other, each visitor or session would need its own environment (§9.3).

## Decision drivers

- Keep the initial system understandable and deployable without unnecessary infrastructure (§1.1).

## Options considered

### Option 1: One shared environment

- Benefits: Not documented in the source.
- Costs and risks: Visitors may affect each other's state (§9.3).

### Option 2: An isolated environment per visitor or session

- Benefits: Not documented in the source.
- Costs and risks: Requires an orchestrator to manage the lifecycle of each environment (§9.3). **Future.**

### Option 3: A new environment for every ordinary page GET

- Benefits: Not documented in the source.
- Costs and risks: Undesirable (§9.3).

## Decision

- Per-visitor isolated deployments are not part of V1 (§9.3).
- V1 uses one shared demo environment and accepts that visitors may affect each other's state (§9.3).
- Configuration and deployment conventions stay compatible with future isolated instances (§9.3).
- Per-visitor environments remain a separate future deployment capability, not a prerequisite for V2 or V3 (§12).

The future per-visitor design is described in [Deployment](../architecture/deployment.md#per-visitor-environments).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- One visitor's commands can change the state that other visitors see (§9.3).

## Follow-up

- [ ] Reset and shared-demo idle policy ([OD-09](README.md#open-decisions)).
- [ ] What a demo session means in a shared environment ([OD-27](README.md#open-decisions)).
- [x] Access control for the public demo: visitors are anonymous ([ADR-032](ADR-032-security-model-for-the-public-demo.md)).
