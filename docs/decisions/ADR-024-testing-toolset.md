# ADR-024: Testing with JUnit 5, Testcontainers, and Spring Modulith testing

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.2, §2.4

## Context

REMP needs unit, integration, architecture, and infrastructure-backed tests (§2.4). Architectural verification should be part of the build (§2.2).

## Decision drivers

- Not documented in the source.

## Options considered

Not documented in the source.

## Decision

The target test tools are JUnit 5, Testcontainers, and Spring Modulith testing. Together they cover unit, integration, architecture, and infrastructure-backed tests (§2.4).

REMP uses the JUnit version that Spring Boot manages. With Spring Boot 4.2 that is JUnit 6, the successor to JUnit 5, with the same Jupiter programming model (Phase 1, 2026-12-14).

How to test follows the engineering standards' [Testing](../../../engineering-standards/principles/testing.md) principles.

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- None documented in the source.
