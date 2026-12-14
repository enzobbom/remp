# ADR-025: Deployment with Docker and Docker Compose

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.4, §9.1, §12

## Context

The three applications are independently deployable, and they run alongside Kafka and PostgreSQL (§9.1). Isolated deployments should remain possible later (§9.1, §9.3).

## Decision drivers

- Keep the initial system understandable and deployable without unnecessary infrastructure (§1.1).
- Make later isolated deployments possible without designing the full orchestration system now (§9.1).

## Options considered

### Option 1: Docker Compose

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source.

### Option 2: Design a full orchestration system now

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. The source prepares for later isolated deployments "without designing the full orchestration system now" (§9.1).

## Decision

- Docker packages each independently deployable application, and Docker Compose runs and orchestrates the platform (§2.4).
- The initial deployment uses Docker Compose on a single VPS (§9.1, §12).
- Deployments avoid hardcoded container names, fixed host ports where they are not required, and globally shared volume names that would prevent several Compose deployments from coexisting. Configuration comes from the environment, and Compose project names are used (§9.1).

What the deployment contains is described in [Deployment](../architecture/deployment.md#initial-deployment).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- A single PostgreSQL instance and a single Kafka broker provide no high availability (§11.2).

## Follow-up

- [ ] Reset and idle policy ([OD-09](README.md#open-decisions)).
- [ ] Data retention ([OD-33](README.md#open-decisions)).
