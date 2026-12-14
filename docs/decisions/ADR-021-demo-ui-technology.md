# ADR-021: Demo UI built with Spring MVC, Thymeleaf, Vanilla JavaScript, and SSE

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.4, §7, §7.1

## Context

The Demo UI is an interactive demonstration dashboard (§2.4). Browsers receive state and activity updates from the Demo UI and send commands that the Demo UI forwards to Edge or Central (§7.1).

## Decision drivers

- The main need is one-way updates from server to browser; commands travel separately over HTTP (§7.1).

## Options considered

### Option 1: Server-Sent Events (SSE)

- Benefits: Simpler, and supports automatic reconnection (§7.1).
- Costs and risks: Not documented in the source.

### Option 2: WebSockets

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. WebSockets can be reconsidered if continuous two-way communication with the browser becomes necessary (§7.1).

## Decision

- The Demo UI is an independent Spring Boot application built with Spring MVC, Thymeleaf, Vanilla JavaScript, and SSE (§2.4, §7).
- Browsers send commands over HTTP and receive updates through SSE (§7.1).

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- Not documented in the source.

## Follow-up

- [ ] **Future:** reconsider WebSockets if continuous two-way communication with the browser becomes necessary (§7.1).
