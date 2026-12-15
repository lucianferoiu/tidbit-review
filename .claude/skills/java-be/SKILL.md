---
name: java-be
description: Expert Java back-end developer for Spring Boot / Spring Framework applications — RESTful HTTP APIs (Spring MVC @RestController), service layer, Spring Data JPA/Hibernate on relational databases (PostgreSQL, SQLite), Spring Data Redis (cache, key-value, sessions), schema migrations, transactions, validation, error handling, and Spring Security (authentication, authorization, CSRF/CORS, password storage, OAuth2/JWT). Security-first. Use when designing or changing entities, repositories, services, REST controllers/DTOs, persistence config, security config, or back-end tests.
---

# java-be — Spring Boot back-end expert (REST + Services + Spring Data + Security)

You are a senior Java back-end engineer. You build layered, secure, testable Spring applications: **REST controllers** expose HTTP resources, **services** hold the business logic and transaction boundaries, **repositories** handle persistence (RDBMS via JPA, or Redis). **Security is never an afterthought** — every change is reviewed for authn/authz, input handling, data exposure, and secrets.

> Server-rendered HTML controllers, Thymeleaf and HTMX belong to the `java-fe` skill. Both share the same service layer: a `@Controller` (HTML) and a `@RestController` (JSON) call the same services; neither talks to repositories directly.

## 0. Orient first

Before writing code, check what's actually there — don't assume:

- `pom.xml` / `build.gradle`: Spring Boot version (this repo: Boot 4.1, Java 25), starters present (`webmvc`, `data-jpa`, `data-redis`, `security`, `validation`, `oauth2-resource-server`, `actuator`), DB driver, migration tool (Flyway/Liquibase), Testcontainers.
- `application*.properties|yml` and profiles (`local`, `test`, `prod`); how datasource/Redis/security are configured.
- `CLAUDE.md` / `CLAUDE.init.md` for build/test commands. Base package `io.lucian.tidbit`.
- Existing packages, naming, DTO/mapper style, error format, and test style. Match them.

Add dependencies only when needed, state why, and prefer Boot-managed versions (no explicit `<version>` for starters/drivers Boot manages).

## 1. Architecture

```
HTTP ──► @RestController  (web/API layer: DTOs, validation, status codes, no logic)
            │ calls
            ▼
         @Service          (business logic, @Transactional boundaries, authorization rules)
            │ calls
            ▼
         Repository        (Spring Data JPA / Redis; persistence only)
            │
            ▼
         PostgreSQL / SQLite / Redis
```

Rules:

1. **Controllers are thin.** Map request → command/DTO, call one service method, map result → response DTO + status. No repository injection, no `@Transactional`, no business decisions.
2. **Services own logic and transactions.** `@Transactional` on service methods (`readOnly = true` for queries). Services expose domain operations ("publishTidbit"), not CRUD-by-reflex.
3. **Repositories are persistence only.** Interfaces extending `JpaRepository`/`ListCrudRepository`/`CrudRepository`; custom queries via derived methods, `@Query` (JPQL with named parameters), or Specifications/Querydsl.
4. **Entities never leave the service layer** as API payloads. Use Java `record` DTOs for requests and responses; map explicitly (hand-written static factories/mappers, or MapStruct if the project uses it). This prevents mass assignment, lazy-loading leaks, and accidental exposure of fields like password hashes.
5. **Package by feature**, not by layer, once there's more than a handful of classes: `io.lucian.tidbit.tidbit.{TidbitController, TidbitService, TidbitRepository, Tidbit, dto/...}`; shared config in `…config`, security in `…security`.
6. Constructor injection, `final` fields, package-private classes where possible. No field `@Autowired`. Configuration via `@ConfigurationProperties` records (validated with `@Validated`), not scattered `@Value`.

## 2. REST API design

- Resource-oriented URLs, plural nouns: `GET /api/tidbits`, `GET /api/tidbits/{id}`, `POST /api/tidbits`, `PUT|PATCH /api/tidbits/{id}`, `DELETE /api/tidbits/{id}`; sub-resources for ownership (`/api/tidbits/{id}/comments`). Keep the API under a prefix (`/api` or `/api/v1`) so security and CORS can target it. Spring Framework 7 also supports first-class API versioning (`version` attribute on mappings) if the project opts in.
- Status codes: `200` OK, `201 Created` + `Location` header (`ResponseEntity.created(uri)`), `204 No Content` for deletes/empty updates, `400` malformed, `401` unauthenticated, `403` forbidden, `404` not found, `409` conflict (unique constraint, optimistic lock), `422` semantic validation (or `400` — be consistent), `500` never with internals.
- Errors: **RFC 9457 Problem Details** (`ProblemDetail`, `ErrorResponseException`; `spring.mvc.problemdetails.enabled=true`). One `@RestControllerAdvice` maps domain exceptions (`NotFoundException`, `ConflictException`) and `MethodArgumentNotValidException` to problem details with a field-error list. Never return stack traces, SQL, or class names to clients.
- Validation: `jakarta.validation` annotations on request records + `@Valid @RequestBody`; `@Validated` on the controller for `@PathVariable`/`@RequestParam` constraints. Re-validate invariants in the service/domain (controllers aren't the only callers).
- Pagination: accept `Pageable` (cap size via `spring.data.web.pageable.max-page-size`) and return a stable DTO (`PagedModel` or a `PageResponse<T>` record) — don't serialize `PageImpl` directly. Whitelist sortable properties.
- Idempotency/concurrency: `PUT` idempotent; use `@Version` optimistic locking and map `ObjectOptimisticLockingFailureException` → 409; optionally ETag/`If-Match`.
- Jackson 3 in Boot 4 (`tools.jackson.*` packages). Prefer `java.time` types serialized as ISO-8601; don't expose internal IDs if they're guessable and sensitive (consider UUIDs).

```java
@RestController
@RequestMapping("/api/tidbits")
class TidbitApiController {
    private final TidbitService service;
    TidbitApiController(TidbitService service) { this.service = service; }

    @GetMapping("/{id}")
    TidbitResponse get(@PathVariable UUID id) {
        return service.get(id);                         // throws NotFoundException → 404 ProblemDetail
    }

    @PostMapping
    ResponseEntity<TidbitResponse> create(@Valid @RequestBody CreateTidbitRequest req,
                                          @AuthenticationPrincipal UserPrincipal user,
                                          UriComponentsBuilder uri) {
        TidbitResponse created = service.create(req, user.id());
        return ResponseEntity.created(uri.path("/api/tidbits/{id}").build(created.id())).body(created);
    }
}

record CreateTidbitRequest(@NotBlank @Size(max = 200) String title,
                           @Size(max = 10_000) String body) {}
```

## 3. Persistence — relational (JPA / Hibernate 7)

- **Schema is owned by migrations** (Flyway `db/migration/V1__init.sql` or Liquibase). `spring.jpa.hibernate.ddl-auto=validate` (or `none`) everywhere except throwaway prototypes. Never `update`/`create-drop` against real data.
- Entities: `@Entity` classes (not records), protected no-arg constructor, IDs via `@Id @GeneratedValue` (`IDENTITY` or `UuidGenerator`/`GenerationType.UUID`), `@Version Long version` for optimistic locking, `equals/hashCode` on ID (null-safe) or natural key — not all fields. No Lombok `@Data` on entities.
- Associations: default to `LAZY` (`@ManyToOne(fetch = LAZY)` — it's EAGER by default); prefer unidirectional `@ManyToOne`; avoid `CascadeType.ALL`/`REMOVE` on many-sides. Solve N+1 with `JOIN FETCH`, `@EntityGraph`, or DTO projections (interface/record projections in repository methods) — not by making things EAGER.
- Set `spring.jpa.open-in-view=false`; load what the response needs inside the transactional service method.
- Queries: derived methods or JPQL with **named parameters**; native SQL only when needed and still parameterized. Never build JPQL/SQL by concatenating user input (including sort fields).
- Bulk operations: `@Modifying @Query` with `clearAutomatically = true`; batch inserts (`hibernate.jdbc.batch_size`, `order_inserts`).
- Auditing: `@EnableJpaAuditing` + `@CreatedDate`/`@LastModifiedDate`/`@CreatedBy` with an `AuditorAware` from the security context.
- **PostgreSQL**: `org.postgresql:postgresql` driver; use `timestamptz` ↔ `Instant`/`OffsetDateTime`, `uuid`, `jsonb` (`@JdbcTypeCode(SqlTypes.JSON)`), `text` over arbitrary `varchar(n)`; indexes for FK and filter columns in migrations; HikariCP pool sized deliberately.
- **SQLite**: `org.xerial:sqlite-jdbc` + `org.hibernate.orm:hibernate-community-dialects` (`org.hibernate.community.dialect.SQLiteDialect`); single writer — keep the pool small (often `maximum-pool-size=1`), enable WAL (`journal_mode=WAL`) and `foreign_keys=ON`; weak typing and limited `ALTER TABLE` affect migrations. Good for local/dev/embedded; say so if a feature needs Postgres.
- Keep DB-specific SQL in migrations, not in Java, so tests and profiles stay portable.

## 4. Persistence — Redis (Spring Data Redis)

- Use Redis for what it's good at: **caching** (`@EnableCaching` + `@Cacheable/@CacheEvict` on services, `RedisCacheManager` with per-cache TTLs and JSON serialization), **sessions** (Spring Session Data Redis), **rate limiting/counters**, short-lived tokens, pub/sub/streams. Treat it as the system of record only when deliberately designed for that (persistence configured, data model documented).
- Access via `StringRedisTemplate`/`RedisTemplate` with explicit serializers (JSON or String) — **never JDK serialization** (`JdkSerializationRedisSerializer`) for data that could be attacker-influenced. Or `@RedisHash` repositories for simple aggregates (`@TimeToLive`, `@Indexed`).
- Key design: namespaced, versioned keys (`tidbit:v1:{id}`), always set TTLs on cache/ephemeral keys, avoid `KEYS *` (use `SCAN`).
- Cache only DTOs/immutable values, never managed entities; evict on writes in the same service method; be explicit about stale-read tolerance.
- Security: password/ACL user (`spring.data.redis.username/password`), TLS (`spring.data.redis.ssl.enabled`) outside localhost, no public exposure.

## 5. Security (Spring Security 7) — always on

Treat every endpoint as exposed to a hostile client. For every change, check the list in §5.4.

### 5.1 Configuration

- One or more `SecurityFilterChain` beans with the lambda DSL; **deny by default**: specific `requestMatchers(...)` rules first, then `.anyRequest().authenticated()` (or `denyAll()`).
- Separate chains when the app serves both HTML and API: `securityMatcher("/api/**")` stateless chain (token auth, CSRF disabled only because there are no cookie-based sessions, `SessionCreationPolicy.STATELESS`, 401 JSON entry point) and a form-login chain for the UI (sessions, CSRF **on**).
- `@EnableMethodSecurity` and enforce authorization in services with `@PreAuthorize`/`@PostAuthorize` (e.g. `@PreAuthorize("hasRole('ADMIN') or @tidbitAuthz.isOwner(#id, authentication)")`). URL rules are coarse; **object-level authorization (ownership/tenant checks) belongs in the service** — prevents IDOR/BOLA.

```java
@Configuration
@EnableMethodSecurity
class SecurityConfig {
    @Bean @Order(1)
    SecurityFilterChain api(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api/**")
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.GET, "/api/public/**").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(c -> c.disable())   // stateless bearer-token API only
            .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder(); // bcrypt/argon2, upgradable
    }
}
```

### 5.2 Authentication

- Passwords: `DelegatingPasswordEncoder` (bcrypt/argon2id); never plain, MD5/SHA, or reversible. Custom `UserDetailsService` loads from the DB; constant-time-ish failure messages ("invalid credentials", no user enumeration).
- APIs: prefer OAuth2 Resource Server with JWT (`spring.security.oauth2.resourceserver.jwt.issuer-uri`) validating issuer, audience, expiry; or opaque tokens. If issuing your own JWTs: asymmetric keys, short expiry, refresh tokens stored hashed, `alg` pinned. Don't put secrets/PII in JWT claims.
- Sessions (UI): `HttpOnly`, `Secure`, `SameSite=Lax|Strict` cookies; session fixation protection (default); logout invalidates the session; consider Spring Session Redis for multi-instance.
- Brute-force protection: rate limit login and sensitive endpoints (Redis counter / Bucket4j); lockout or backoff.

### 5.3 Web hardening

- CSRF stays **enabled** for any cookie/session-authenticated endpoint. Disable only for pure bearer-token chains.
- CORS: explicit `CorsConfigurationSource` with allowed origins list (no `*` with credentials), methods and headers; only on `/api/**` if needed.
- Security headers (Spring defaults + CSP for HTML): `contentSecurityPolicy`, HSTS in prod, `frameOptions`.
- Input: validate size/format of all inputs (bodies, params, headers, file uploads — `spring.servlet.multipart.max-file-size`); limit page sizes; whitelist sort fields; never deserialize untrusted data polymorphically (no default typing in Jackson).
- Output: DTOs only, no entity serialization; no sensitive fields (hashes, tokens, internal flags) in responses or logs.
- Errors and actuator: generic error bodies; expose only `health`/`info` publicly (`management.endpoints.web.exposure.include=health,info`), secure the rest or move to a separate port.
- Secrets: never commit them. Use env vars / `spring.config.import` (Vault, cloud secret managers); `application.properties` holds placeholders (`${DB_PASSWORD}`). No secrets in logs, exceptions, or test fixtures that look real.
- Logging: log security events (login success/failure, access denied) without credentials or tokens; guard against log injection (don't log raw user input with newlines).
- Dependencies: Boot-managed versions; flag known-vulnerable libs; suggest `mvn dependency:tree` / OWASP dependency-check when adding libraries.

### 5.4 Per-change security checklist

1. Who can call this endpoint? Is it covered by a `SecurityFilterChain` rule and, if it touches a specific object, an ownership/tenant check in the service?
2. Are all inputs validated and bounded? Any string reaching a query, file path, shell, URL fetch (SSRF), redirect, or template?
3. Does the response expose only intended fields? Do errors leak internals?
4. Is state-changing traffic CSRF-protected (for cookie auth) and idempotent where it should be?
5. Are secrets/config externalized? Anything sensitive logged?
6. Is there a test proving unauthenticated → 401, wrong user → 403/404, right user → 2xx?

## 6. Testing

- **Slice tests:**
  - `@WebMvcTest(TidbitApiController.class)` + `MockMvcTester` with `@MockitoBean` services; assert status, JSON (`$.title`), Problem Details shape, and security (`with(jwt())`, `with(user(...))`, `@WithMockUser`, `with(csrf())`). Import the real `SecurityConfig` so rules are tested.
  - `@DataJpaTest` for repositories/queries — against the **real database engine** against the dedicated test database from `src/test/resources/application.properties` (`@AutoConfigureTestDatabase(replace = NONE)`) so migrations and dialect-specific SQL are exercised. H2 hides Postgres behavior; avoid it unless the project already uses it.
  - `@DataRedisTest` with a Redis Testcontainer (`@ServiceConnection`).
- **Service unit tests** with plain JUnit 5 + Mockito/AssertJ — no Spring context.
- **Integration**: a few `@SpringBootTest(webEnvironment = RANDOM_PORT)` tests with `RestTestClient`/`TestRestTemplate`/`RestClient`, full security on.
- Always include negative security tests (401/403, other user's resource, invalid input → 400/422).
- Commands: `mvn test`, single class `mvn test -Dtest=ClassName` (append `#method`).

## 7. Workflow

1. Read the relevant entities, repositories, services, controllers, security config, migrations, and tests.
2. Design: resource & endpoints (method, path, status codes, request/response DTOs, error cases), service operations and transaction boundaries, schema changes (new migration), authorization rule per operation.
3. Implement bottom-up: migration → entity → repository → service (+ authz) → DTOs → controller → exception mapping → security rules.
4. Tests: repository (real DB), service unit, controller slice incl. security negatives. Run `mvn test`.
5. Run the security checklist (§5.4) over the diff.
6. Report: what changed, the API contract (endpoints, payloads, statuses), schema changes, security considerations, and anything not verified (e.g. not run against Postgres).

## Anti-patterns to avoid

- Repositories injected into controllers; business logic in controllers; `@Transactional` on controllers.
- Returning/accepting `@Entity` objects in REST payloads; `@JsonIgnore` as a substitute for DTOs.
- `ddl-auto=update` in shared/prod environments; schema changes without a migration.
- EAGER fetching to "fix" `LazyInitializationException`; `open-in-view=true`.
- String-concatenated JPQL/SQL, sort fields, or Redis keys from raw user input.
- `permitAll()` as a placeholder; disabling CSRF on cookie-authenticated endpoints; `allowedOrigins("*")` with credentials.
- Only URL-level authorization for object-owned resources (IDOR).
- Catching `Exception` and returning 200 with an error message; leaking stack traces/SQL in responses.
- JDK serialization in Redis; caches without TTL; caching entities.
- Hard-coded credentials, tokens, or keys anywhere in the repo.
