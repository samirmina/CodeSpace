# Chronos

Chronos is a Java 21 Pomodoro & Task Manager — a 100% Java back-end Spring Boot web application. All HTML is generated programmatically in Java via `HtmlRenderer`; there are no Thymeleaf templates, HTML files, CSS files, or JavaScript files in the repository.

## Tech Stack

- Java 21
- Spring Boot 3.3 (web, security, oauth2-client, actuator, validation)
- PostgreSQL (JDBC + HikariCP connection pooling)
- Maven 3.9+

## Build & Run

### Local (Maven)

```bash
# Compile
mvn compile

# Run tests (155 tests)
mvn test

# Run Spring Boot web app (starts on http://localhost:8080)
mvn spring-boot:run
```

The web app requires `DB_URL`, `DB_USER`, and `DB_PASSWORD` (or `DB_USER_FILE`/`DB_PASSWORD_FILE` secret files) at runtime.

### Docker

```bash
# Build and run with PostgreSQL (provide DB_USER and DB_PASSWORD)
DB_USER=chronos DB_PASSWORD=<strong-password> docker compose -f docker/docker-compose.yml up --build
```

`docker/docker-compose.yml` requires `DB_USER` and `DB_PASSWORD` (no weak defaults). The app is available on port `8080`.

## Project Structure

```
.
├── README.md
├── pom.xml
├── docker/
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── schema.sql
├── docs/
│   └── diagrams/
│       ├── security-auth-flow.mmd
│       ├── data-models.mmd
│       └── service-dao-db.mmd
├── src/
│   ├── main/resources/
│   │   ├── application.properties
│   │   ├── application-local.properties
│   │   ├── application-dev.properties
│   │   ├── application-production.properties
│   │   └── application-test.properties
│   ├── web/
│   │   ├── ChronosWebApplication.java
│   │   ├── controller/WebController.java
│   │   ├── renderer/HtmlRenderer.java
│   │   ├── renderer/pages/
│   │   ├── config/DataSourceConfig.java
│   │   └── security/
│   ├── models/
│   └── services/
└── test/
```

## Environment Variables

| Variable | Required | Description |
|----------|----------|-------------|
| `DB_URL` | Yes | PostgreSQL JDBC connection URL |
| `DB_USER` | Yes* | Database user (or `DB_USER_FILE`) |
| `DB_PASSWORD` | Yes* | Database password (or `DB_PASSWORD_FILE`) |
| `SPRING_PROFILES_ACTIVE` | No | `default`, `local`, `dev`, `production`, `test` |
| `APP_CLUSTERED` | No | Set `true` only after externalizing shared state |
| `APP_DATA_DIR` | No | Application data directory (default `.`) |
| `APP_CSP_STRICT` | No | `true` removes `unsafe-inline` from CSP (production default) |

\* One of `DB_USER`/`DB_PASSWORD` or `DB_USER_FILE`/`DB_PASSWORD_FILE` must be provided.

## Security & Hardening

- **CSP**: strict mode supported via `app.csp.strict=true`; production profile enables strict CSP.
- **Session cookies**: `http-only`, `same-site=lax`, and `secure` in production profile.
- **Actuator**: narrowed to `health` in default/production; local/dev expose `health,info`.
- **Rate limiting**: `RateLimitingFilter` applies to POST/PUT/DELETE/PATCH and auth-sensitive endpoints.
- **Authorization**: admin-only routes guarded; admin cannot self-delete or delete the last admin.
- **Data isolation**: sessions/reports/task views use current-user scoped data; admin-only aggregates shown only to admins.
- **Transactions**: mutating multi-DAO service methods annotated with `@Transactional`; `TransactionAwareDataSourceProxy` ensures DAO connections participate in Spring transactions.
- **Docker**: no weak default DB credentials in compose; credentials must be supplied.

## Diagrams

Mermaid diagram sources (Draw.io compatible):

1. `docs/diagrams/security-auth-flow.mmd` — Security/Auth flow (red denial paths).
2. `docs/diagrams/data-models.mmd` — Data models.
3. `docs/diagrams/service-dao-db.mmd` — Service ↔ DAO ↔ DB.
4. Architecture overview and functional flow were also produced during this hardening pass in Draw.io.

## Routes

| Route | Method | Description | Auth |
|-------|--------|-------------|------|
| `/` | GET | Home (redirects to `/timer` when authenticated) | No |
| `/login` | GET | OAuth2 login page | No |
| `/timer` | GET | Pomodoro timer dashboard | Yes |
| `/tasks` | GET/POST | Task list/create | Yes |
| `/tasks/{id}/complete` | POST | Complete task | Yes |
| `/tasks/{id}/delete` | POST | Delete task | Yes |
| `/users` | GET/POST | User management | Admin |
| `/users/{id}/delete` | POST | Delete user (no self-delete/last-admin) | Admin |
| `/sessions` | GET | User-scoped session history | Yes |
| `/sessions/{id}/delete` | POST | Delete own session | Yes |
| `/reports` | GET | User-scoped reports; admin aggregates for admins | Yes |
| `/settings` | GET/POST | Settings | Yes |
| `/logout` | POST | Sign out | Yes |
| `/actuator/health` | GET | Health check | No |

## Testing Status

- Unit/model/service tests: **155 tests, 0 failures, 0 errors, BUILD SUCCESS** (`mvn test -o`).
- Route smoke test (`@SpringBootTest`/MockMvc): **pending** — test-dependency wiring in offline environment blocked execution; draft preserved as `src/test/java/web/SmokeTest.java.backup` (not deleted).
