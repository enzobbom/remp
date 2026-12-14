# ADR-039: Branching strategy and commit messages

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-14
- **Decision owners:** Enzo
- **Source:** Decided on 2026-12-14. Not covered by `architecture.md`.

## Context

REMP deploys every push to `main` to the public demo ([ADR-038](ADR-038-ci-cd-pipeline.md)). Work is done on short-lived branches. Enzo wants conventional branch names, such as `feat/` and `docs/`, and an integration branch, `develop`, so that work does not branch directly from `main`. REMP has one developer, so pull requests add value where a change is released, not where work is integrated.

## Decision drivers

- `main` should hold only what is, or is about to be, deployed.
- Finished work should have one place to come together and be tested before it is released.
- Branch names and commit messages should say what kind of change they hold.
- Keep the process light enough for one developer.

## Options considered

### Option 1: Trunk-based development, branching from `main`

- Benefits: the simplest model; every merge is a release.
- Costs and risks: every merge deploys, so work that is complete but not ready to show publicly cannot wait anywhere.

### Option 2: Git Flow in full, with pull requests into `develop` and `release/` branches

- Benefits: a widely known model; every change is reviewed and checked before it is integrated.
- Costs and risks: for one developer, a pull request per work branch and a branch per release add ceremony without a reviewer to benefit from it.

### Option 3: Git Flow without release branches, with direct merges into `develop`

- Benefits: `develop` collects finished work, and a pull request from `develop` to `main` is the release, checked before anything is deployed.
- Costs and risks: a work branch is checked by CI only after it is merged into `develop`.

## Decision

Option 3.

**Long-lived branches.**

- `main`: what is deployed, and the repository's default branch. Every push to it runs the delivery pipeline ([ADR-038](ADR-038-ci-cd-pipeline.md)).
- `develop`: the integration branch. Finished work is merged here first.

**Work branches** start from `develop` and are named `<type>/<short-description>`, in lowercase with hyphens, for example `chore/build-foundation`. The types are:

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
- **Merging into `develop`.** A finished work branch is merged into `develop` directly, without a pull request, as a merge commit (`git merge --no-ff`), so the history shows which commits belonged to which branch. The merged work branch is then deleted.
- **Releases** are pull requests from `develop` to `main`, merged with a merge commit. There are no `release/` branches.
- **Hotfixes** start from `main` as `hotfix/<short-description>`, reach `main` through a pull request, and are then merged into `develop`.
- **Protection.** `main` accepts changes only through pull requests whose build passed; no review is required. `develop` accepts direct pushes, but not force pushes or deletion. Both are set up in [ADR-038](ADR-038-ci-cd-pipeline.md).

**Commit messages** follow [Conventional Commits](https://www.conventionalcommits.org/en/v1.0.0/):

- The subject line is `<type>: <description>`, or `<type>(<scope>): <description>`, in the imperative and without a final full stop, for example `feat(edge): add the bounded measurement queue`.
- The types are those of the work branches, plus `build` for the build system. A hotfix uses `fix`.
- The scope is optional and names the part of REMP affected: `edge`, `central`, `demo-ui`, `contracts`, `infrastructure`, or `docs`.
- A breaking change to a public contract adds `!` after the type or scope and explains the change in a `BREAKING CHANGE:` footer.
- Merge commits keep Git's default message.

## Consequences

### Positive

- `main` changes only through releases and hotfixes, and every change to it is checked by a pull request and deployed.
- Finished work can collect on `develop` and be released when it is ready to show.
- Branch names and commit subjects tell what kind of change they hold.

### Negative or trade-offs

- A defect in a work branch can reach `develop` before CI catches it; the build on `develop` reports it, and the release pull request stops it from reaching `main`.
- A hotfix has to be merged into `develop` as well, or the next release would undo it.

## Follow-up

- None.
