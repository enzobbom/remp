# System context

This page describes REMP's boundary, the people and systems around it, and the interfaces that cross the boundary. `§N.N` refers to a section of [`architecture.md`](../../architecture.md).

## Boundary

REMP runs as a single Docker Compose deployment (§9.1). The deployment contains:

- one or more Edge instances
- Central
- the Demo UI
- a Kafka broker
- a PostgreSQL database
- Toxiproxy, between the Edges and Kafka ([ADR-031](../decisions/ADR-031-failure-injection.md))

Physical DAQ hardware sits outside the boundary. Edge does not read a device; it generates one representative value for each preprocessed chunk (§4.1). The simulator does not reproduce hardware buffering or overrun behaviour (§11.2).

How the applications inside the boundary talk to each other is described in [System architecture](../architecture/system-architecture.md#communication).

## Actors and external systems

| Actor or system | Role | § |
|---|---|---|
| Visitor | Uses the Demo UI in a browser to watch the system, change its configuration, and inject failures. In V1 every visitor uses the same environment, and visitors are anonymous ([ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md)). | §1.1, §7, §9.3 |
| GitHub Actions | Builds and tests the code, builds the images, and deploys them. | §2.4, §9.2 |
| GitHub Container Registry (GHCR) | Stores the versioned application images. | §2.4, §9.2 |
| Hostinger VPS | Hosts the initial demonstration environment. | §2.4, §9.2 |
| Nginx with Certbot | Reverse proxy that provides public access and terminates TLS. It forwards requests only to the Demo UI ([ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md)). | §2.4, §9.2 |

## Context diagram

```mermaid
flowchart LR
    V(["Visitor's browser"])
    N["Nginx reverse proxy<br/>HTTPS via Certbot"]
    R["REMP deployment on the Hostinger VPS<br/>Edge instances, Central, Demo UI,<br/>Kafka, PostgreSQL, Toxiproxy"]
    GA["GitHub Actions"]
    GH[("GHCR")]
    V -->|"HTTPS"| N
    N -->|"Demo UI only"| R
    GA -->|"versioned images"| GH
    GH -->|"deployed with Docker Compose"| R
```

## Interfaces that cross the boundary

| Interface | Between | Mechanism | Details |
|---|---|---|---|
| Demo commands and live updates | Visitor's browser and Demo UI | The browser sends commands over HTTP and receives updates through SSE (§7.1). Nginx provides public access and TLS termination (§2.4), and forwards requests only to the Demo UI ([ADR-032](../decisions/ADR-032-security-model-for-the-public-demo.md)). | [Demo UI](../architecture/demo-ui.md#browser-communication) |
| Image delivery | GHCR and the VPS deployment | Versioned images are deployed with Docker Compose (§9.2). | [Deployment](../architecture/deployment.md#delivery-and-hosting) |
