# F-002: Tidbit entity

- **Goal:** add the core domain entity, `Tidbit`, with its persistence and service layer, as a base for later features (UI, upvoting, reviews).
- **Out of scope:** author (waits for the User feature), UI, score computation.
- **Approach:**
  - packages by responsibility: `entity` (`Tidbit`, `Trust`), `repo` (`TidbitRepository`), `svc` (`TidbitService`, `TidbitNotFoundException`)
  - `Tidbit` fields:
    - `id`: `Long`, DB-generated (IDENTITY)
    - `content`: required, max 500 Unicode characters (`@CodePointLength`)
    - `details`: optional free text, max 2000 characters
    - `source`: optional http(s) URL, max 2048
    - `aiGenerated`: boolean flag, default `false`
    - `trust`: required enum `Trust` (`PRIMARY`, `SECONDARY`, `FOLKLORE`, `AI_GENERATED`, `OTHER`), stored as a string
    - `score`: int, default 0
    - `createdAt`, `updatedAt`: Hibernate timestamps
  - `trust` and `aiGenerated` are independent
  - Bean Validation on the entity, enforced by JPA on persist and update
  - `TidbitService` (transactional): create, findById, update (throws `TidbitNotFoundException` for an unknown id), delete; no score changes yet
  - tests: `@DataJpaTest` on the in-memory SQLite `test` profile
  - `config/PatchedSQLiteDialect` (used by the `local` and `test` profiles) works around a Hibernate 7.4 DDL bug that leaves SQLite identity columns untyped, so ids would be NULL
- **Follow-ups:** author relation, once users exist; score algorithm; Flyway migration before the `prod` profile is used (see F-001).

## Tasks

- [x] add this feature doc and its `FEATURES.md` entry; update ARCHITECTURE.md to package-by-responsibility
- [x] add `spring-boot-starter-validation` and `spring-boot-starter-data-jpa-test` (test) to `pom.xml`; `contextLoads` still passes
- [x] `repo/TidbitRepositoryTest` first, then `entity/Trust`, `entity/Tidbit`, `repo/TidbitRepository`
- [x] `svc/TidbitServiceTest` first, then `svc/TidbitService`, `svc/TidbitNotFoundException`
