# ADR-038: CI/CD pipeline

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-14
- **Decision owners:** Enzo
- **Source:** Resolves the CI/CD workflow part of [OD-13](README.md#open-decisions); decided on 2026-12-14. Background: `architecture.md` §9.2

## Context

Delivery uses GitHub Actions, GHCR, Docker Compose on a Hostinger VPS, and Nginx with HTTPS ([ADR-026](ADR-026-delivery-and-hosting.md); [NFR-030](../requirements/non-functional-requirements.md)). The exact workflow was left to implementation (§9.2). REMP is a monorepo, so one commit contains the code of all three applications, their contracts, and the Compose configuration ([ADR-001](ADR-001-monorepo-gradle-multi-project.md)).

The pipeline is adapted from one Enzo used for a microservices project with a repository per service: a pull request ran the build and tests; a push to the main branch built the image and notified a system repository; the system repository updated its Compose file, ran the end-to-end tests, committed the change if they passed, and the commit redeployed the VPS.

## Decision drivers

- Nothing reaches `main` without passing the build and tests, and `develop` is checked on every push.
- Nothing is deployed without passing the end-to-end tests.
- One version identifies the whole system, so what was tested is what is deployed.
- Keep the pipeline simple, with no version bookkeeping per application.

## Options considered

### Option 1: Build and deploy only the applications that changed

- Benefits: less build work when one application changes.
- Costs and risks: CI must know every input of each image (its own project, `contracts`, `build-logic`, the version catalog), and each application then runs at its own version, which something has to record. In the microservices project, the commits to the system repository did that.

### Option 2: Build every application at the commit's version, and rely on caching

- Benefits: one commit is one tested version of the whole system, and a change to `contracts` ships to Edge and Central together. Gradle skips work whose inputs did not change, and reproducible images make an unchanged application's image identical.
- Costs and risks: every merge runs the whole pipeline, including the end-to-end tests.

## Decision

Option 2.

**On every push to `develop` and every pull request to `main` or `develop` (Phase 1).** Branches follow [ADR-039](ADR-039-branching-strategy.md); the pull requests to `develop` are Dependabot's.

- A workflow runs `./gradlew build`: compilation, unit tests, integration tests with Testcontainers, and Spring Modulith verification ([ADR-024](ADR-024-testing-toolset.md)).
- The workflow uses Temurin JDK 25 and `gradle/actions/setup-gradle`, which caches Gradle state between runs and validates the Gradle wrapper.
- It has read-only repository permissions. Actions are pinned to commit SHAs, and Dependabot keeps them up to date. A newer run on the same branch cancels the one in progress.
- **Branch protection:** `main` accepts changes only through pull requests whose build passed; no review is required, because REMP has one developer. `develop` accepts direct pushes, because work branches are merged into it without a pull request. Force pushes and deletion are blocked on both.

**On every push to `main` (Phases 6 and 7),** that is, on every release or hotfix ([ADR-039](ADR-039-branching-strategy.md)), one workflow runs these stages in order, each only if the previous one passed:

1. **Build and tests:** the same build as for `develop` and pull requests.
2. **Images:** build the images of all three applications, tag each with the commit SHA, and push them to GHCR. Only this job may write packages. Images should be reproducible, so that an unchanged application produces an identical image and the push uploads nothing new; the image tool is chosen in Phase 7, and Spring Boot's `bootBuildImage` works this way by design.
3. **End-to-end tests:** start the Compose stack on the runner from exactly those images, and run the end-to-end tests against it.
4. **Deploy:** in a GitHub environment named `demo`, whose secrets hold the VPS access, connect to the VPS, set the version to the commit SHA, then run `docker compose pull` and `docker compose up -d`. Compose recreates only the containers whose image or configuration changed. Deployments do not cancel each other; they queue.

**Versions and rollback.**

- The Compose file refers to the images through a version variable, so a build changes no file and CI never commits to the repository. The commit SHA on `main` is the system's version, and the `demo` environment's deployment history records which version is live.
- Rolling back means running the deploy stage by hand for an earlier SHA.

## Consequences

### Positive

- Every commit on `main` built and passed its tests, and every deployed version passed the end-to-end tests.
- No version bookkeeping per application, and no commits by CI.
- Unchanged applications cost little to rebuild and are not restarted on the VPS.

### Negative or trade-offs

- The end-to-end tests run after a release is merged. A release that fails them stays on `main` but is never deployed; the VPS keeps the last good version until a fix is released. Running the end-to-end tests on release pull requests as well would prevent this, at the cost of slower releases.
- Every release, even one that changes only documentation, runs the whole pipeline.
- A newer base image changes the images of all three applications, and the next deployment restarts them.

## Follow-up

- [ ] Server configuration: the VPS, deploy access from CI, and Nginx ([OD-13](README.md#open-decisions)).
- [ ] Choose the image build tool, with reproducible images ([Phase 7](../implementation/v1-reliable-event-pipeline/phase-7-deployment-and-delivery.md)).
- [ ] Decide where the end-to-end tests live, together with `system-tests/` ([Phase 6](../implementation/v1-reliable-event-pipeline/phase-6-failure-demonstrations.md)).
