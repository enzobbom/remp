# ADR-032: Security model for the public demo

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** Resolves [OD-32](README.md#resolved-decisions); decided on 2026-12-01. Background: `architecture.md` §4.5, §6.4, §6.9, §9.2, §9.3

## Context

The V1 demo is one shared Docker Compose deployment on a VPS, behind Nginx with HTTPS ([ADR-025](ADR-025-docker-compose-deployment.md), [ADR-026](ADR-026-delivery-and-hosting.md), [ADR-027](ADR-027-shared-demo-environment.md)), and anyone on the internet can open it. The browser talks only to the Demo UI, which forwards commands to the Edge and Central APIs ([FR-015](../requirements/functional-requirements.md)). Central checks that the `edgeId` in an event is registered and authorised ([FR-011](../requirements/functional-requirements.md)). `architecture.md` defines no security model; the engineering standards' [Security](../../../engineering-standards/principles/security.md) principles apply.

## Decision drivers

- A simple, yet solid setup.
- Expose as little as possible to the internet.
- Give each application and database user only the permissions it needs.

## Options considered

### Option 1: Network isolation alone, without Kafka authentication

- Benefits: the simplest to run.
- Costs and risks: without authentication, every Kafka client is the same anonymous user, so permissions cannot differ between applications. A compromised Demo UI, the application exposed to the internet, could publish MonitoringEvents.

### Option 2: Network isolation, plus SASL/SCRAM authentication and ACLs in Kafka

- Benefits: each application gets only the Kafka permissions it needs, through Kafka's built-in username-and-password mechanism.
- Costs and risks: users and ACLs to set up in the deployment.

### Option 3: Mutual TLS for Kafka clients

- Benefits: encrypted traffic, and each client is identified by a certificate.
- Costs and risks: certificates to issue and renew for every client, for little gain while all traffic stays on one host.

## Decision

Option 2.

- **Public surface.** Only Nginx accepts connections from the internet. It forwards the Demo UI's pages, SSE stream, and command endpoints, and nothing else, so the Actuator endpoints are not reachable. Edge, Central, Kafka, and PostgreSQL have no public route and publish no ports on the host. Ports that Docker publishes bypass a host firewall such as `ufw`, so not publishing them is the control that counts.
- **CORS.** Not configured. The pages, the SSE stream, and the commands share one origin, and CORS only ever relaxes the browser's same-origin rules.
- **Visitors.** Visitors are anonymous, and anyone can use the demo's controls. Every setting is checked against its allowed range ([FR-009](../requirements/functional-requirements.md), [OD-04](README.md#open-decisions)), and Nginx rate-limits the command endpoints.
- **Kafka.** Clients authenticate with SASL/SCRAM. Each application has its own user, and an admin user sets up the topics. ACLs deny everything not explicitly allowed:
  - `edge` writes to `monitoring.events` and `demo.events`.
  - `central` reads `monitoring.events` as consumer group `central-ingestion`, and writes to `demo.events` and `monitoring.events.dlt`.
  - `demo-ui` reads `demo.events`, and reads the offsets it needs to compute lag ([ADR-030](ADR-030-demo-ui-collects-dashboard-data.md)).

  Kafka traffic is not encrypted, because it does not leave the host. Users are per application, not per instance: Kafka does not tell a consumer which user produced a record, so a user per Edge would not let Central verify an `edgeId`.
- **Edge identity.** Central trusts the `edgeId` in an event from an authenticated Edge client, after its registry checks ([FR-011](../requirements/functional-requirements.md)).
- **PostgreSQL.** Flyway runs the migrations as a user that owns the schema, and Central runs as a separate user with only the privileges it needs on the tables. Neither is the `postgres` superuser.
- **Secrets.** Passwords live in an environment file on the VPS, filled from GitHub Actions secrets, and are never committed ([Security § Credentials and secrets](../../../engineering-standards/principles/security.md#credentials-and-secrets)).

## Consequences

### Positive

- The internet reaches one application, through one origin.
- A compromised Demo UI can neither publish MonitoringEvents nor reach the database.
- Each Kafka and database user has only the access it needs.

### Negative or trade-offs

- Anyone can change the shared demo's settings and inject failures, which affects every visitor. This departs from the standards' guidance on authentication, authorisation, and administrative endpoints, and is recorded as a deviation in [docs/README.md](../README.md#deviations-from-engineering-standards).
- An authenticated Edge could claim another Edge's `edgeId`. Trusting it departs from a MUST rule, and is recorded as a deviation in [docs/README.md](../README.md#deviations-from-engineering-standards).
- Kafka traffic inside the host is unencrypted.
- The deployment has to create the Kafka users, the ACLs, and the database users.

## Follow-up

- [ ] Set up the Kafka users and ACLs, the database users, the secrets, and the Nginx routes and rate limits in the deployment ([Phase 7](../implementation/v1-reliable-event-pipeline/phase-7-deployment-and-delivery.md)).
- [ ] Test the boundaries: the internal services and the Actuator endpoints cannot be reached from outside, and each Kafka user is limited to its ACLs ([Security § Security testing](../../../engineering-standards/principles/security.md#security-testing)).
