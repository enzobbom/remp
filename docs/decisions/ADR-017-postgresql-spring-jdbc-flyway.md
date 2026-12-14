# ADR-017: PostgreSQL with Spring JDBC and Flyway for Central persistence

- **Status:** Accepted
- **Superseded by:** —
- **Date:** 2026-12-01
- **Decision owners:** Enzo
- **Source:** `architecture.md` §2.4, §6.1

## Context

Central persists MonitoringEvents and registry data (§2.4, §6.2). Its persistence model is relatively focused (§6.1), and duplicate deliveries have to be absorbed by an idempotent insert ([ADR-019](ADR-019-at-least-once-idempotent-persistence.md)).

## Decision drivers

- Make the insert and conflict-handling semantics explicit (§6.1).
- Keep SQL and persistence behaviour explicit (§2.4).

## Options considered

### Option 1: Spring JDBC

- Benefits: Makes the insert and conflict-handling semantics explicit for this focused persistence model (§6.1).
- Costs and risks: JDBC does not inherently provide stronger transaction or idempotency guarantees; those come from database constraints and transaction design (§6.1).

### Option 2: Spring Data JPA / Hibernate

- Benefits: Not documented in the source.
- Costs and risks: Not documented in the source. Not required initially (§6.1).

General guidance on choosing between plain SQL and an ORM is in [Persistence § SQL and ORM](../../../engineering-standards/principles/persistence.md#sql-and-orm).

## Decision

V1 uses (§6.1):

- PostgreSQL.
- Spring JDBC, through `JdbcClient` or `NamedParameterJdbcTemplate`.
- Spring `@Transactional`.
- Flyway database migrations.

## Consequences

### Positive

- Not documented in the source.

### Negative or trade-offs

- A single PostgreSQL instance does not provide database high availability (§11.2).

## Follow-up

- [ ] Choose between `JdbcClient` and `NamedParameterJdbcTemplate` during implementation (§6.1).
- [ ] Retention of persisted events ([OD-33](README.md#open-decisions)).
