# Tidbit Review

_Tidbit Review_ is a web application for sharing interesting ideas and tidbits with others, who can help each other learn interesting facts and concepts.
It features a listing of the most upvoted/hot tidbits shared by users, where a user can comment on, curate and upvote tidbits. It also provides a spaced repetition mechanism to help users remember their favorite tidbits.

Please refer to the `docs/ARCHITECTURE.md` document for an overview.

# Development

## Technology Stack

We use Spring Boot (and Spring Framework) for the back-end. It employs PostgreSQL (schema managed by Flyway) for the business logic database and Redis for transient and fast data (such as upvote scores and other runtime statistics).
For the web-facing front-end, we render server-side HTML and present a web UI powered by HTMX, using Tailwind CSS for styling and perhaps a sprinkle of Alpine JS code.

## One-time setup

```bash
# Dev and test databases (local PostgreSQL 19 server, e.g. Homebrew)
createuser tidbit && createdb -O tidbit tidbit_dev && createdb -O tidbit tidbit_tst
```

The `local` profile and the tests connect to `localhost:5432/tidbit_dev` and `tidbit_tst` as `tidbit`; set `DB_PASSWORD` if your server requires one. Tests use the `test` profile and refuse to start on any other database.

Tests share the persistent `tidbit_tst` database, so they must leave no data behind: use `@DataJpaTest` (rolls back) and never `@Commit`; clean up explicitly in any test that has to commit.

CI and fresh clones need a PostgreSQL server with `tidbit_tst` (e.g. a CI service container) to run the tests.

The `prod` profile connects as `DB_USERNAME` (read/write data only) and runs Flyway migrations as `DB_MIGRATION_USERNAME` (owns the schema); both passwords come from the environment too.

## Commands

```bash
# Backend (Spring Boot)
mvn spring-boot:run -Dspring-boot.run.profiles=local   # run app on :8080 with the dev profile

# Frontend (run in a second terminal while the app is running)
npm run build    # one-off build of templates/CSS/JS/SVG into target/classes
npm run watch    # rebuild on change + browser-sync proxy on localhost:8080 (opens Firefox)
```
