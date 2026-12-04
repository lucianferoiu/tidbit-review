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
# Dev database (local PostgreSQL 19 server, e.g. Homebrew)
createuser tidbit && createdb -O tidbit tidbit_dev

# Container runtime for the tests (Testcontainers); with Podman:
podman machine init && podman machine start
export DOCKER_HOST="unix://$(podman machine inspect --format '{{.ConnectionInfo.PodmanSocket.Path}}')"
# Testcontainers' Ryuk (cleanup) container needs the socket path inside the rootless Podman VM
export TESTCONTAINERS_RYUK_CONTAINER_PRIVILEGED=true
export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE="/run/user/$(podman machine ssh id -u)/podman/podman.sock"
```

The `local` profile connects to `localhost:5432/tidbit_dev` as `tidbit`; set `DB_PASSWORD` if your server requires one.

The `prod` profile connects as `DB_USERNAME` (read/write data only) and runs Flyway migrations as `DB_MIGRATION_USERNAME` (owns the schema); both passwords come from the environment too.

## Commands

```bash
# Backend (Spring Boot)
mvn spring-boot:run -Dspring-boot.run.profiles=local   # run app on :8080 with the dev profile

# Frontend (run in a second terminal while the app is running)
npm run build    # one-off build of templates/CSS/JS/SVG into target/classes
npm run watch    # rebuild on change + browser-sync proxy on localhost:8080 (opens Firefox)
```
