# ADR-039: Branching strategy

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-14
- **Decision owners:** Enzo
- **Source:** Decided on 2026-12-14. Not covered by `architecture.md`.

## Context

REMP deploys every push to `main` to the public demo ([ADR-038](ADR-038-ci-cd-pipeline.md)). Work is done on short-lived branches. Enzo wants conventional branch names, such as `feat/` and `docs/`, and an integration branch, `develop`, so that work does not branch directly from `main`. REMP has one developer.

## Decision drivers

- `main` should hold only what is, or is about to be, deployed.
- Finished work should have one place to come together and be tested before it is released.
- Branch names should say what kind of change a branch holds.
- Keep the process light enough for one developer.

## Options considered

### Option 1: Trunk-based development, branching from `main`

- Benefits: the simplest model; every merge is a release.
- Costs and risks: every merge deploys, so work that is complete but not ready to show publicly cannot wait anywhere.

### Option 2: Git Flow in full, with `release/` branches

- Benefits: a widely known model with a step for preparing each release.
- Costs and risks: release branches add ceremony that one developer with continuous deployment does not need.

### Option 3: Git Flow without release branches

- Benefits: `develop` collects finished work, and a pull request from `develop` to `main` is the release.
- Costs and risks: two long-lived branches to keep in step.

## Decision

Option 3.

- **Long-lived branches.**
  - `main`: what is deployed. Every push to it runs the delivery pipeline ([ADR-038](ADR-038-ci-cd-pipeline.md)).
  - `develop`: the integration branch. Finished work is merged here first.
- **Work branches** start from `develop` and return to it through a pull request. They are named `<type>/<short-description>`, in lowercase with hyphens, for example `chore/build-foundation`. The types are:

| Type | For |
|---|---|
| `feat/` | New behaviour |
| `fix/` | A defect fix |
| `docs/` | Documentation only |
| `refactor/` | Restructuring without a change in behaviour |
| `test/` | Tests only |
| `chore/` | Build, tooling, dependencies, and other maintenance |
| `ci/` | CI/CD workflows |

- **Documentation** follows the same path as code: `docs/` branches start from `develop` and are released with it, so `main` never documents something that is not yet deployed.
- **Releases** are pull requests from `develop` to `main`. There are no `release/` branches.
- **Hotfixes** start from `main` as `hotfix/<short-description>`, merge into `main` through a pull request, and are then merged back into `develop`.
- **Merging.** Work branches are squash-merged into `develop`, so each branch becomes one commit. Releases and hotfixes are merged into `main` with a merge commit, so `main` and `develop` keep a shared history.
- Merged work branches are deleted.
- `develop` and `main` are protected: changes arrive through pull requests, the build must pass, and force pushes and deletion are blocked ([ADR-038](ADR-038-ci-cd-pipeline.md)).

## Consequences

### Positive

- `main` changes only through releases and hotfixes, and every change to it is deployed.
- Finished work can collect on `develop` and be released when it is ready to show.
- A branch name tells what kind of change it holds.

### Negative or trade-offs

- Each change needs two pull requests to reach the demo: one into `develop`, then a release into `main`.
- A hotfix has to be merged back into `develop`, or the next release would undo it.

## Follow-up

- None.
