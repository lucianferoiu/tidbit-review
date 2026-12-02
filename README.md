# Tidbit Review

_Tidbit Review_ is a web application for sharing interesting ideas and tidbits with others, who can help each other learn interesting facts and concepts.
It features a listing of the most upvoted/hot tidbits shared by users, where a user can comment on, curate and upvote tidbits. It also provides a spaced repetition mechanism to help users remember their favorite tidbits.

Please refer to the `docs/ARCHITECTURE.md` document for an overview.

# Development

## Technology Stack

We use Spring Boot (and Spring Framework) for the back-end. It employs a RDBMS (Postgres or SQLite) for business logic database and Redis for transient and fast data (such as upvote scores and other runtime statistics).
For the web-facing front-end, we render server-side HTML and present a web UI powered by HTMX, using Tailwind CSS for styling and perhaps a sprinkle of Alpine JS code.

## Commands

```bash
# Backend (Spring Boot)
./mvnw spring-boot:run -Dspring-boot.run.profiles=local   # run app on :8080 with the dev profile

# Frontend (run in a second terminal while the app is running)
npm run build    # one-off build of templates/CSS/JS/SVG into target/classes
npm run watch    # rebuild on change + browser-sync proxy on localhost:8080 (opens Firefox)
```
