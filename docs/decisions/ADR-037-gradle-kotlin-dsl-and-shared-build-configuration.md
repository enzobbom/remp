# ADR-037: Gradle Kotlin DSL, a version catalog, and convention plugins

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-14
- **Decision owners:** Enzo
- **Source:** Resolves [OD-39](README.md#resolved-decisions); decided on 2026-12-14. Background: `architecture.md` §2, §2.1

## Context

REMP is a Gradle multi-project build with four projects: `edge`, `central`, `demo-ui`, and `contracts` ([ADR-001](ADR-001-monorepo-gradle-multi-project.md)). Gradle build scripts can be written in Groovy (`build.gradle`) or Kotlin (`build.gradle.kts`). The repository tree in `architecture.md` shows Groovy file names, but no DSL is stated as a decision (§2). The three applications share most of their build setup, and all four projects must use the same versions of the libraries they have in common: Edge and Central, for example, must serialize the contracts with the same Jackson version ([ADR-033](ADR-033-json-message-serialization.md)).

## Decision drivers

- Mistakes in build scripts should show up in the IDE, not only when the build runs.
- Each dependency version should be stated once.
- Shared build setup should be written once, not copied into each project.

## Options considered

### Option 1: Groovy DSL, with shared setup in `subprojects {}` blocks

- Benefits: the file names match `architecture.md`; the most examples online.
- Costs and risks: Groovy is dynamic, so the IDE offers little completion and typos fail only when the build runs. `subprojects {}` applies the same setup to every project, including `contracts`, which is not a Spring Boot application, and Gradle discourages it.

### Option 2: Kotlin DSL, with a version catalog and convention plugins

- Benefits: Gradle's default for new builds; type-safe, with IDE completion and errors as you type. Each project applies only the setup it needs.
- Costs and risks: a small `build-logic` build to maintain; the first build compiles the build scripts and is slower.

## Decision

Option 2.

- Build scripts use the Kotlin DSL: `settings.gradle.kts` and one `build.gradle.kts` per project.
- **Version catalog.** `gradle/libs.versions.toml` lists each dependency and plugin version once. Each project declares only the dependencies it needs, taking their versions from the catalog. Spring Boot's dependency management still supplies the versions of the libraries it manages.
- **Convention plugins.** Shared setup lives in `build-logic/`, an included build:
  - one convention for every Java project: the Java 25 toolchain ([ADR-006](ADR-006-java-spring-boot-platform.md)), JUnit, and formatting;
  - one convention for the Spring Boot applications, built on the first: Spring Boot, Spring Modulith, and its verification ([ADR-003](ADR-003-spring-modulith-module-boundaries.md)).
- `build-logic/` holds build configuration only. It is not one of the projects in [ADR-001](ADR-001-monorepo-gradle-multi-project.md), and no application code lives there.

## Consequences

### Positive

- A version upgrade is one edit, and every project that uses the library gets it.
- A setting shared by the applications, such as the Java version, is changed in one place.
- `contracts` stays free of Spring Boot setup ([ADR-005](ADR-005-contracts-project-scope.md)).

### Negative or trade-offs

- Convention plugins add a level of indirection: a project's full setup is spread across its own script and the conventions it applies.

## Follow-up

- None.
