# ADR-006: Java 25 and Spring Boot as the application platform

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.4

## Context

The three applications need a common language and framework. §2.4 sets the target stack. It is presented as a target, not an immutable requirement, and versions and dependencies are chosen during implementation.

## Decision drivers

- Prefer established technologies that provide meaningful engineering experience (§2.4).
- Keep the initial stack small enough to understand and operate independently (§2.4).

## Options considered

Not documented in the source.

## Decision

The target platform for the applications is (§2.4):

- Java 25 (LTS) as the primary application language.
- Spring Boot, in a release compatible with Java 25, as the application foundation and for dependency management.
- Spring MVC / REST for application-to-application APIs and UI command APIs.

The full stack is in [Technology stack](../architecture/technology-stack.md).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [x] Select the versions during implementation, taking compatibility and maintenance into account (§2.4). Selected in Phase 1: Java 25, Spring Boot 4.2.0, and Spring Modulith 2.2.0; the version catalog, `gradle/libs.versions.toml`, is the record.
