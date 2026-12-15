# F-004: Tests on the external PostgreSQL server

- **Goal:** run tests against a dedicated database (`tidbit_tst`) on the same PostgreSQL server as development, instead of a Testcontainers container; no container runtime needed to build.
- **Approach:**
  - `src/test/resources/application-test.properties` (profile `test`, via `@ActiveProfiles` on the tests, so the main `application.properties` still applies): `jdbc:postgresql://localhost:5432/tidbit_tst`, user `tidbit`, password from `DB_PASSWORD`
  - Flyway migrates `tidbit_tst` on startup; repository tests roll back, so the data stays clean
  - `TestDatabaseGuard` (initializer in `spring.factories`) aborts if the datasource URL is not `tidbit_tst`, e.g. when an environment variable overrides it
  - tests must leave no data behind (rollback); documented in the README
  - trade-off: CI and fresh clones need a provisioned PostgreSQL server with `tidbit_tst`
  - `TestcontainersConfiguration`, the Testcontainers dependencies and the Podman/Ryuk setup are removed
- **Supersedes:** the Testcontainers part of F-003 / [ADR 002](../adr/002-postgres-everywhere.md).

## Tasks

- [x] feature doc, `FEATURES.md` entry; amend ADR 002, ARCHITECTURE.md, README.md, F-003 and the java-be skill
- [x] tests use `tidbit_tst` via the `test` profile; all tests pass
- [x] `TestcontainersConfiguration` and Testcontainers dependencies removed
- [x] review fixes: `test` profile keeps main settings (`validate`), `TestDatabaseGuard`, rollback rule and CI note in the README, java-be skill cleaned up
