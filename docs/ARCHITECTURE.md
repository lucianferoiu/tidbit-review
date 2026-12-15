# Systems Architecture: Tidbit Review

This document describes the high-level vision of the _Tidbit Review_ project, the high-level technical/systems architecture, data flow and feature-oriented core use cases. It loosely follows an Arc42 style.

## 1. Overview & Functional Context

### Core Concepts

The central concept of the project is the _tidbit_. It refers to a piece of text communicating an interesting idea, concept or postulate. The main purpose of the application is to facilitate sharing, refining and learning/remembering these tidbits.

To promote learning, it is important to engage both the social aspect (i.e. through a community that shares and debates ideas) and the psychological mechanisms of retention (using periodical reviews of, and challenges on the learned material).

To encourage community sharing, a user's reputation/standing is based on how often it engages with their own tidbits (e.g. review consistency), how it behaves in upvoting, commenting and refining the public tidbits, etc. This allows earning karma points, which unlocks greater access to making changes on the public data.
To encourage learning, the user is periodically challenged to review the material through a series of quizzes/games based on an spaced-repetition algorithm.

### High-level Functionality

- users can create new tidbits, update/refine their metadata, and post/share them with other users
- users debate the shared tidbits via comments and replies to comments
- users can upvote and refine tidbits' details, contingent on them having good standing (karma points, engagement, etc.)
- the web application presents a ranking of the best-scored (hot) tidbits (similar to Hacker News), so that users can discover and debate interesting items
- the application facilitates the retention (remembering) of interesting tidbits by engaging the users to periodically _review_ their favorite ones

---

## 2. Goals & Constraints

- **Primary Business Goal:** Allow users to discover, learn and share tidbits.
- **Top Quality Goals:**
  1. **Simplicity & Speed:** Fast page loads and minimal frontend complexity via server-rendered HTML.
  2. **Data Integrity:** ACID-compliant transactional consistency for core business records and eventually consistency for runtime statistics.
  3. **Maintainability:** A single cohesive codebase manageable by a small team.
- **Key Constraints:**
  - Must run within a small containerized environment.
  - Compliance/Security: Must follow GDPR rules and protect users data and privacy.

---

## 3. System Context (C4 Level 1)

_TODO_: High-level view of who uses the system and what external services it talks to.

## 4. Building Blocks (C4 Level 2 - Containers)

_TODO_: The deployable units and data stores that make up our system.

```mermaid
C4Container
    title Container Diagram - [Tidbit Review]

    Person(user, "User", "Web Browser")

    Container_Boundary(c1, "[Tidbit Review] System") {
        Container(web_app, "Spring Boot Web Application", "Java 25, Spring Boot, Thymeleaf, HTMX, Tailwind CSS", "Handles HTTP requests, business logic, server-side HTML rendering, and partial DOM swaps.")
        ContainerDb(db, "Primary Database", "PostgreSQL", "Stores core domain entities, user accounts, and audit logs via Spring Data JPA.")
        ContainerDb(cache, "Session, Cache and Statistics Store", "Redis", "Stores HTTP sessions (Spring Session) and caches frequent read queries. Computes high-frequency functional statistics.")
    }

    Rel(user, web_app, "Submits forms & triggers HTMX partial requests", "HTTPS / HTML")
    Rel(web_app, db, "Reads & writes transactional data", "JDBC / TCP (Port 5432)")
    Rel(web_app, cache, "Reads/writes sessions & cached data", "RESP / TCP (Port 6379)")
```

### Container Responsibilities

- **Spring Boot Web Application:** Monolith with packages split by responsibility, not by feature: `mvc` (controllers), `svc` (services), `entity` (JPA entities), `dto` (one record per entity; services take and return these, so entities never leave the service layer), `repo` (repositories), `config` (configuration), `client` (external service clients). Uses **Thymeleaf** for full-page layouts and **HTMX** (`hx-get`, `hx-post`, `hx-swap`) to return HTML fragments for interactive UI updates without a heavy SPA framework. Styled with **Tailwind CSS** (compiled during the Maven/Gradle build).
- **PostgreSQL:** Source of truth. The schema is managed by **Flyway** migrations (`src/main/resources/db/migration`), applied on startup; Hibernate only validates the schema. All environments (dev, test, prod) use PostgreSQL; tests use a separate database (`tidbit_tst`) on the same server.
- **Redis:** Decouples session state from the JVM (allowing zero-downtime restarts or horizontal scaling) and caches expensive read queries.

---

## 5. Key Runtime Flows

_TODO_: How the pieces work together for critical user journeys.

---

## 6. Deployment & Environments

- **Local Development:**
