# F-003: PostgreSQL everywhere + Flyway

- **Goal:** run every environment on PostgreSQL and manage the schema with Flyway migrations; remove SQLite (see [ADR 002](../adr/002-postgres-everywhere.md)).
- **Approach:**
  - `local`: local PostgreSQL server, `jdbc:postgresql://localhost:5432/tidbit_dev`, user `tidbit`, password from `DB_PASSWORD` (empty by default)
  - tests (superseded by F-004): Testcontainers `postgres:19-alpine`, wired by a shared `TestcontainersConfiguration` (`@ServiceConnection`); the `test` profile is dropped
  - `prod`: unchanged (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)
  - schema: Flyway migrations in `src/main/resources/db/migration`, starting with `V1__create_tidbit.sql`; `ddl-auto=validate` in all profiles
  - SQLite removed: drivers, community dialects, `PatchedSQLiteDialect`, datasource settings, the `var/db/` folder
  - one-time setup (dev database, Podman for Testcontainers) is in the README
- **Closes:** F-002 review items 4 (dialect patch), 5 (SQLite id reuse), 8 (enum changes need migrations) and the F-001 follow-ups.

## Tasks

- [x] add this feature doc, its `FEATURES.md` entry and ADR 002; update ARCHITECTURE.md and README.md
- [x] Testcontainers: test dependencies, `TestcontainersConfiguration`, tests switched from the `test` profile; all tests pass on PostgreSQL
- [x] Flyway: dependencies, `V1__create_tidbit.sql`, `ddl-auto=validate` everywhere; tests pass against the migrated schema
- [x] remove SQLite: `local` points to PostgreSQL, SQLite dependencies, `PatchedSQLiteDialect` and `application-test.properties` removed; the app starts with `local`
- [x] review fixes: separate Flyway user in `prod`, Ryuk enabled under Podman, unused `testcontainers-junit-jupiter` and `var/db/` removed, test for the `trust` CHECK constraint, PostgreSQL 19 stated
