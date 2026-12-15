# F-004: Tests on the external PostgreSQL server

- **Goal:** run tests against a dedicated database (`tidbit_tst`) on the same PostgreSQL server as development, instead of a Testcontainers container; no container runtime needed to build.
- **Approach:**
  - `src/test/resources/application.properties`: `jdbc:postgresql://localhost:5432/tidbit_tst`, user `tidbit`, password from `DB_PASSWORD`
  - Flyway migrates `tidbit_tst` on startup; repository tests roll back, so the data stays clean
  - `TestcontainersConfiguration`, the Testcontainers dependencies and the Podman/Ryuk setup are removed
- **Supersedes:** the Testcontainers part of F-003 / [ADR 002](../adr/002-postgres-everywhere.md).

## Tasks

- [x] feature doc, `FEATURES.md` entry; amend ADR 002, ARCHITECTURE.md, README.md, F-003 and the java-be skill
- [x] tests use `tidbit_tst` via test properties; `TestcontainersConfiguration` and Testcontainers dependencies removed; all tests pass
