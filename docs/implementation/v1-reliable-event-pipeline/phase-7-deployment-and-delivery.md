# Phase 7: Deployment and delivery

- **Plan:** [V1 — Reliable Edge-to-Central Event Pipeline](plan.md)
- **Status:** Not started

## Goal

Build container images and publish them through GHCR, then deploy the platform with Docker Compose on the Hostinger VPS behind Nginx with HTTPS, applying the security model in [ADR-032](../../decisions/ADR-032-security-model-for-the-public-demo.md) before anything is exposed publicly. Reset is implemented if it is in scope ([OD-09](../../decisions/README.md#open-decisions)).

## Affected components

| Component/file | Intended change |
|---|---|
| `infrastructure/docker/` | Container images for Edge, Central, and the Demo UI ([ADR-025](../../decisions/ADR-025-docker-compose-deployment.md)) |
| `infrastructure/compose/` | Compose configuration for the deployment, following the coexistence conventions, with Kafka users and ACLs, database users, and secrets from the environment ([NFR-027](../../requirements/non-functional-requirements.md), [NFR-028](../../requirements/non-functional-requirements.md), [ADR-032](../../decisions/ADR-032-security-model-for-the-public-demo.md)) |
| `infrastructure/scripts/` | Deployment scripts, and a reset script if reset is in scope ([FR-028](../../requirements/functional-requirements.md)) |
| `.github/` | Workflow for pushes to `main`: build and tests, images tagged with the commit SHA and pushed to GHCR, end-to-end tests, and deployment to the VPS ([ADR-026](../../decisions/ADR-026-delivery-and-hosting.md), [ADR-038](../../decisions/ADR-038-ci-cd-pipeline.md)) |
| VPS configuration | Nginx reverse proxy with Certbot certificates, forwarding only to the Demo UI and rate-limiting the commands ([ADR-026](../../decisions/ADR-026-delivery-and-hosting.md), [ADR-032](../../decisions/ADR-032-security-model-for-the-public-demo.md)) |

## Steps

- [ ] Apply the security model before exposing anything publicly: Kafka users and ACLs, database users, secrets from the environment, and the Nginx routes and rate limits ([ADR-032](../../decisions/ADR-032-security-model-for-the-public-demo.md), [NFR-032](../../requirements/non-functional-requirements.md) to [NFR-034](../../requirements/non-functional-requirements.md)).
- [ ] Resolve these open decisions:
  - [OD-13](../../decisions/README.md#open-decisions): the server configuration: the VPS, deploy access from CI, and Nginx.
  - [OD-33](../../decisions/README.md#open-decisions): retention and topic sizing.
  - [OD-09](../../decisions/README.md#open-decisions): reset and the idle policy.
- [ ] Choose the image build tool, and build a reproducible Docker image for each application ([ADR-025](../../decisions/ADR-025-docker-compose-deployment.md), [ADR-038](../../decisions/ADR-038-ci-cd-pipeline.md)).
- [ ] Write the Compose configuration for the deployment, including Toxiproxy and a restart policy for Central ([NFR-027](../../requirements/non-functional-requirements.md), [NFR-028](../../requirements/non-functional-requirements.md), [ADR-031](../../decisions/ADR-031-failure-injection.md)).
- [ ] Add the delivery workflow for pushes to `main`: build and tests, images tagged with the commit SHA and pushed to GHCR, end-to-end tests against those images, and deployment through the `demo` environment to the Hostinger VPS ([NFR-030](../../requirements/non-functional-requirements.md), [ADR-038](../../decisions/ADR-038-ci-cd-pipeline.md)).
- [ ] Configure the Nginx reverse proxy with HTTPS through Certbot.
- [ ] Implement the reset capability as decided in OD-09 ([FR-028](../../requirements/functional-requirements.md)).

## Testing and verification

- [ ] Focused tests: none in this phase.
- [ ] Relevant integration tests: two Compose deployments run side by side on one host ([NFR-028](../../requirements/non-functional-requirements.md)).
- [ ] Relevant end-to-end tests: the deployed environment passes its health checks, the failure demonstrations work on the VPS, and from outside the VPS only the Demo UI is reachable ([NFR-032](../../requirements/non-functional-requirements.md)).
- [ ] Build, formatting, or static checks: the CI workflow publishes versioned images.
- [ ] Documentation updated: record the resolved open decisions, and update [Deployment](../../architecture/deployment.md).

## Completion report

Not started.
