# ADR-026: Delivery and hosting with GitHub Actions, GHCR, a Hostinger VPS, and Nginx

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.4, §9.2, §12

## Context

The demonstration environment has to be built, published as container images, and made publicly reachable (§2.4, §9.2).

## Decision drivers

- Prefer established technologies that provide meaningful engineering experience (§2.4).
- Keep the initial stack small enough to understand and operate independently (§2.4).

## Options considered

### Option 1: A single VPS with images published to GHCR

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source.

### Option 2: AWS or another cloud platform

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. **Future:** cloud technology choices are still to be evaluated (§2.4, §12).

## Decision

The intended deployment workflow is (§9.2):

1. Gradle build and tests.
2. Docker image build.
3. Publishing versioned images to GitHub Container Registry (GHCR).
4. Deployment to a Hostinger VPS using Docker Compose.
5. An Nginx reverse proxy and HTTPS.

The tools are GitHub Actions for CI/CD, GHCR as the container registry, Nginx with Certbot for public access and TLS termination, and a Hostinger VPS for the initial demonstration environment (§2.4). The exact CI/CD workflow and server configuration are designed during implementation (§9.2).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [x] CI/CD workflow ([ADR-038](ADR-038-ci-cd-pipeline.md)).
- [ ] Server configuration ([OD-13](README.md#open-decisions)).
- [x] Which services are publicly exposed, and how they are protected ([ADR-032](ADR-032-security-model-for-the-public-demo.md)).
- [ ] **Future:** cloud deployment ([OD-35](README.md#open-decisions)).
