# ADR-001: Monorepo with a Gradle multi-project build

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2, §2.1

## Context

REMP consists of three independently deployable Spring Boot applications and a set of message contracts that they share (§2.1, §2.3). The repository also has to hold system-level infrastructure, Docker Compose configuration, deployment scripts, CI workflows, documentation, and the orchestration of system-level tests (§2.1).

## Decision drivers

- Keep applications independently deployable (§1.2, principle 5).
- Share only external message contracts between applications (§2.3).
- Keep the initial system understandable and deployable without unnecessary infrastructure (§1.1).

## Options considered

### Option 1: One Gradle project per deployable application plus `contracts`, with system-level concerns in the root project

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source.

### Option 2: An additional Gradle `system` project that orchestrates the applications

- Benefits: Not documented in the source.
- Costs and risks: The source states that such a project "is not required merely to orchestrate the applications" (§2.1).

Alternatives to a monorepo are not discussed in the source.

## Decision

REMP uses a monorepo with a Gradle multi-project build (§2):

- The Gradle projects are `edge`, `central`, and `demo-ui`, one per independently deployable Spring Boot application, and `contracts`, which holds shared external message contracts only (§2.1).
- The root project owns system-level infrastructure, Docker Compose configuration, deployment scripts, CI workflows, documentation, and orchestration of system-level tests (§2.1).
- No separate Gradle `system` project is created to orchestrate the applications (§2.1).
- Internal modules do not get their own Gradle projects; see [ADR-003](ADR-003-spring-modulith-module-boundaries.md).

The repository layout is described in [System architecture](../architecture/system-architecture.md#repository-and-build-structure).

**Future:** if cross-application tests become substantial, a `system-tests/` directory may be introduced; whether it needs to be a Gradle project is decided at that point (§2, §2.1).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [x] Settle the build-script DSL: Kotlin ([ADR-037](ADR-037-gradle-kotlin-dsl-and-shared-build-configuration.md)).
- [ ] Revisit `system-tests/` when cross-application tests become substantial (§2.1).
