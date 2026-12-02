# F-001: Database support (SQLite & PostgreSQL)

- **Branch:** `feature/database-support`
- **Goal:** the application starts with a configured relational database instead of failing for lack of a JDBC driver.
- **Approach:**
  - drivers: `org.xerial:sqlite-jdbc` + `hibernate-community-dialects` (SQLite dialect) and `org.postgresql:postgresql`, all with Boot-managed versions
  - per-profile datasources:
    - `local` (development): file-based SQLite `var/db/tidbit-dev.db` (folder kept in git via `.gitkeep`, its contents ignored), WAL journal, foreign keys on, `ddl-auto=update` while the schema is still evolving
    - `test`: in-memory SQLite, `ddl-auto=create-drop`; tests opt in with `@ActiveProfiles("test")`
    - `prod`: PostgreSQL, connection from the `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` environment variables, `ddl-auto=validate`
  - SQLite allows one writer, so its pool is capped at a single connection
- **Follow-ups:** add schema migrations (Flyway) once the schema settles, before the `prod` profile is used; then add Testcontainers PostgreSQL tests for dialect-specific behaviour.

## Tasks

- [x] add the SQLite driver, Hibernate community dialects and PostgreSQL driver to `pom.xml`
- [x] configure the `local` (SQLite file in `var/db/`), `test` (in-memory SQLite) and `prod` (PostgreSQL from environment) datasources
- [x] run the context test against the `test` profile
- [x] ignore the local database files in git, keeping the `var/db/` folder
