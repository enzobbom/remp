# ADR-003: Spring Modulith for internal module boundaries

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.2, §2.4, §14

## Context

Each application has distinct internal responsibilities: Acquisition, Processing, and Publishing in Edge; Ingestion and Persistence in Central; Control, DemoEvents, and Health in the Demo UI, which uses Dashboard as its presentation layer (§2.2). These boundaries have to hold inside each deployable application.

## Decision drivers

- Enforce and verify internal module boundaries (§2.4).
- Boundaries should represent meaningful responsibilities and dependencies rather than create ceremony (§2.2).

## Options considered

### Option 1: Spring Modulith modules inside each application

- Benefits: Enforces and verifies internal module boundaries (§2.4).
- Costs and risks: Not documented in the source.

### Option 2: A separate Gradle project per internal module

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. The source states that internal modules "do not need separate Gradle projects" (§2.2).

## Decision

- Each Spring Boot application will use Spring Modulith to enforce its internal module boundaries; the modules stay inside the application's Gradle project (§2.2).
- Modules should expose small public APIs and keep implementation details in internal packages (§2.2).
- Architectural verification should be part of the build (§2.2).
- A package or UI concern becomes a module only when it carries a meaningful responsibility, following [Architecture § Boundaries](../../../engineering-standards/principles/architecture.md#boundaries) in the engineering standards (§2.2).

The module catalogue is in [Components](../architecture/components.md#internal-modules).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [ ] Add Spring Modulith verification to the build ([ADR-024](ADR-024-testing-toolset.md)).
