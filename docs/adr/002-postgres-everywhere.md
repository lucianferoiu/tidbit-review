# ADR 002: PostgreSQL in All Environments, Schema Managed by Flyway

- **Date:** 2026-12-04
- **Status:** Accepted
- **Supersedes:** the SQLite part of F-001

## Context

F-001 used SQLite for development and tests and PostgreSQL for production. In F-002 this caused trouble: the community SQLite dialect needed a patch for a Hibernate DDL bug, SQLite allows a single writer, and tests ran on a different database than production. The schema was also created by Hibernate (`ddl-auto`), which cannot evolve a schema safely.

## Decision

- Use **PostgreSQL 19** everywhere: a local server for development (`tidbit_dev`) and tests (`tidbit_tst`), the configured server in production. Tests originally used Testcontainers; [F-004](../features/F-004-external-test-db.md) replaced them with the external database.
- Manage the schema with **Flyway** migrations in `src/main/resources/db/migration`; Hibernate only validates it (`ddl-auto=validate`).
- In production, migrations run as a schema-owner user; the app's own user only reads and writes data.

## Consequences

### Positive

- Tests and development exercise the same SQL, types and constraints as production.
- Schema changes are versioned, reviewed and repeatable.
- No dialect workarounds or single-connection pool.

### Negative / Trade-offs

- Developers need a local PostgreSQL server with both databases to run the tests; tests share a persistent database, so they must clean up after themselves (e.g. transactional rollback).
- Every entity change needs a matching migration.
