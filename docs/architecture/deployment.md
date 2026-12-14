# Deployment

This document describes how REMP is deployed and delivered, and how its demo environments are managed. `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## Initial deployment

The initial deployment runs on Docker Compose ([ADR-025](../decisions/ADR-025-docker-compose-deployment.md)) and contains (§9.1):

- One or more Edge containers
- One Central container
- One Demo UI container
- One Kafka broker
- One PostgreSQL database
- One Toxiproxy container between the Edges and Kafka ([ADR-031](../decisions/ADR-031-failure-injection.md))

```mermaid
flowchart LR
    subgraph COMPOSE["Docker Compose deployment"]
        E1["Edge container 1"]
        EN["Edge container n"]
        TP["Toxiproxy"]
        C["Central container"]
        UI["Demo UI container"]
        K[("Kafka broker")]
        DB[("PostgreSQL")]
    end
    E1 -->|"MonitoringEvents, DemoEvents"| TP
    EN -->|"MonitoringEvents, DemoEvents"| TP
    TP --> K
    K -->|"MonitoringEvents"| C
    C -->|"DemoEvents, dead letters"| K
    C --> DB
    K -->|"DemoEvents"| UI
    UI -->|"HTTP"| E1
    UI -->|"HTTP"| EN
    UI -->|"HTTP"| C
    UI -->|"cut or restore the Edge connection"| TP
```

The conventions that let several Compose deployments coexist are in [NFR-028](../requirements/non-functional-requirements.md). Externalised configuration in general is covered by [Spring § Configuration](../../../engineering-standards/stacks/spring.md#configuration) in the engineering standards.

## Delivery and hosting

```mermaid
flowchart LR
    GA["GitHub Actions<br/>Gradle build and tests<br/>Docker image build"] -->|"versioned images"| R[("GHCR")]
    R -->|"deployed with Docker Compose"| V["Hostinger VPS"]
    VIS(["Visitor"]) -->|"HTTPS"| N["Nginx reverse proxy<br/>Certbot certificates"]
    N -->|"Demo UI only"| V
```

The workflow and its tools are decided in [ADR-026](../decisions/ADR-026-delivery-and-hosting.md), and the pipeline in [ADR-038](../decisions/ADR-038-ci-cd-pipeline.md):

- Work happens on branches from `develop` that are merged back into it, and a release is a pull request from `develop` to `main` ([ADR-039](../decisions/ADR-039-branching-strategy.md)).
- **Each push to `develop` and each pull request to `main` or `develop`** run the Gradle build: unit tests, integration tests, and Spring Modulith verification. Branch protection makes it a condition for merging into `main`.
- **Each push to `main`**, that is, each release or hotfix, runs four stages, each only if the previous one passed: the build and tests; images for all three applications, tagged with the commit SHA and pushed to GHCR; the end-to-end tests against a Compose stack started from those images; and deployment to the VPS, where Compose recreates only the containers whose image or configuration changed.
- The commit SHA is the version of the whole system. The Compose file refers to the images through a version variable, so CI never commits to the repository. Rolling back means deploying an earlier SHA.

The server configuration is still open ([OD-13](../decisions/README.md#open-decisions)).

Only the Demo UI is reachable from the internet, through Nginx. Kafka clients authenticate as one user per application, with ACLs; Central uses a restricted database user; and passwords come from an environment file on the VPS ([ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md)).

## Per-visitor environments

V1 has one shared demo environment, so visitors may affect each other's state ([ADR-027](../decisions/ADR-027-shared-demo-environment.md)).

**Future** (§9.3): each visitor or session could get its own Docker Compose project, with separate containers, networks, and volumes.

- An explicit "Start interactive demo" action would create the environment.
- The system would wait for health checks to pass before routing the visitor to it.
- An orchestrator would handle session creation, activity tracking, idle timeout, maximum lifetime, concurrent-session limits, and termination.

Creating a new environment for every ordinary page GET is undesirable.

## Reset and idle lifecycle

Resetting the demo to its initial state is a desired capability. The reset mechanism and the idle policy for the shared demo are open ([OD-09](../decisions/README.md#open-decisions); [FR-028](../requirements/functional-requirements.md)). The source describes two options (§9.4):

- **Infrastructure-level reset:** recreate the Compose deployment and remove its volumes. This gives a clean initial state, but it requires downtime and careful control of destructive operations.
- **Application-level reset:** avoids recreating all the containers, but requires coordinated reset semantics across Edge, Central, Kafka, PostgreSQL, and the Demo UI.

**Future** (§9.4): with isolated sessions, each environment could follow this lifecycle:

```mermaid
stateDiagram-v2
    CREATING --> READY
    READY --> ACTIVE
    ACTIVE --> IDLE
    IDLE --> TERMINATING
    TERMINATING --> TERMINATED
```

An idle timeout, a warning period, a maximum lifetime, and a limit on concurrent sessions would stop abandoned environments from using resources indefinitely (§9.4).
