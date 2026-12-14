# Phase 1: Build foundation

- **Plan:** [V1 — Reliable Edge-to-Central Event Pipeline](plan.md)
- **Status:** Not started

## Goal

Create the Gradle multi-project build. It holds three bootable Spring Boot applications and the `contracts` project, enforces module boundaries in the build, runs the build and tests in CI, and starts local Kafka and PostgreSQL for development. Every later phase builds on this skeleton.

## Affected components

| Component/file | Intended change |
|---|---|
| `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml` | Create the multi-project build with the Kotlin DSL and a version catalog ([ADR-001](../../decisions/ADR-001-monorepo-gradle-multi-project.md), [ADR-037](../../decisions/ADR-037-gradle-kotlin-dsl-and-shared-build-configuration.md)) |
| `build-logic/` | Convention plugins for every Java project and for the Spring Boot applications ([ADR-037](../../decisions/ADR-037-gradle-kotlin-dsl-and-shared-build-configuration.md)) |
| `edge/`, `central/`, `demo-ui/` | Bootable Spring Boot applications on the target platform ([ADR-006](../../decisions/ADR-006-java-spring-boot-platform.md)), with packages for their intended modules ([ADR-003](../../decisions/ADR-003-spring-modulith-module-boundaries.md)) |
| `contracts/` | Empty contracts project ([ADR-005](../../decisions/ADR-005-contracts-project-scope.md)) |
| `infrastructure/compose/` | Local Kafka broker and PostgreSQL database ([ADR-008](../../decisions/ADR-008-single-kafka-broker.md), [ADR-025](../../decisions/ADR-025-docker-compose-deployment.md)) |
| `.github/` | CI workflow for pushes to `develop` and pull requests to `main` that runs the Gradle build and tests, and Dependabot for the pinned actions ([ADR-038](../../decisions/ADR-038-ci-cd-pipeline.md)) |

## Steps

- [x] Resolve OD-39: the Kotlin DSL, with a version catalog and convention plugins ([ADR-037](../../decisions/ADR-037-gradle-kotlin-dsl-and-shared-build-configuration.md)).
- [ ] Create the Gradle multi-project build with `edge`, `central`, `demo-ui`, and `contracts`, the version catalog, and the convention plugins in `build-logic/` ([ADR-001](../../decisions/ADR-001-monorepo-gradle-multi-project.md), [ADR-037](../../decisions/ADR-037-gradle-kotlin-dsl-and-shared-build-configuration.md)).
- [ ] Select versions for Java, Spring Boot, and the initial dependencies, taking compatibility and maintenance into account ([ADR-006](../../decisions/ADR-006-java-spring-boot-platform.md)).
- [ ] Create the three Spring Boot applications, each with packages for its modules: Acquisition, Processing, and Publishing in Edge; Ingestion and Persistence in Central; Control, DemoEvents, and Health in the Demo UI ([Components](../../architecture/components.md#internal-modules)).
- [ ] Add Spring Modulith verification to the build ([NFR-016](../../requirements/non-functional-requirements.md), [ADR-024](../../decisions/ADR-024-testing-toolset.md)).
- [ ] Add a local Docker Compose setup with one Kafka broker and one PostgreSQL database. Follow the coexistence conventions ([NFR-028](../../requirements/non-functional-requirements.md)).
- [x] Resolve the CI part of OD-13 ([ADR-038](../../decisions/ADR-038-ci-cd-pipeline.md)).
- [ ] Add the GitHub Actions workflow for pushes to `develop` and pull requests to `main`, which runs `./gradlew build`, and Dependabot for the pinned actions ([ADR-038](../../decisions/ADR-038-ci-cd-pipeline.md)).
- [ ] After the workflow has run once, and with Enzo's confirmation, protect the branches: `main` accepts only pull requests whose build passed, with no required review; `develop` accepts direct pushes; neither accepts force pushes or deletion ([ADR-038](../../decisions/ADR-038-ci-cd-pipeline.md), [ADR-039](../../decisions/ADR-039-branching-strategy.md)).

## Testing and verification

- [ ] Focused tests: each application context starts.
- [ ] Relevant integration tests: none in this phase.
- [ ] Relevant end-to-end tests: none in this phase.
- [ ] Build, formatting, or static checks: the Gradle build passes locally and in CI, and Spring Modulith verification passes for each application.
- [ ] Documentation updated: record resolved open decisions, and update this phase's status.

## Completion report

Not started.
