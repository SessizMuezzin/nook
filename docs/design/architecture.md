# Architecture

Nook is one Spring Boot application (Java 21) with a PostgreSQL database. It is deliberately a small
layered monolith: the course values a coherent, tested workflow over distributed infrastructure.

```mermaid
flowchart TB
  subgraph Browser
    UI["Static page<br/>index.html · app.js"]
  end
  subgraph App["Nook application (Spring Boot)"]
    SEC["SecurityConfig<br/>HTTP Basic, roles STUDENT/STAFF"]
    WEB["web<br/>ReservationController · AvailabilityController<br/>AdminController · RoomController · ApiExceptionHandler"]
    SVC["service<br/>ReservationService · AvailabilityService · AdminService"]
    DOM["domain (framework-free rules)<br/>BookingPolicy · Reservation · TimeSlot · RoomBlock"]
    PER["persistence<br/>Spring Data JPA repositories"]
    ACT["Actuator<br/>health · readiness · info"]
  end
  DB[("PostgreSQL 17<br/>Flyway migrations V1–V3")]
  UI -- "JSON over HTTP /api" --> SEC --> WEB --> SVC --> DOM
  SVC --> PER --> DB
```

## Responsibilities and interfaces

| Part | Responsibility | Interface |
|---|---|---|
| `domain` | All business rules (SR-03…SR-08, SR-11, SR-12, SR-16…SR-18) as plain Java: `BookingPolicy` for request rules, `Reservation` methods for lifecycle transitions | Java methods; throws `BookingRuleViolation(code)` |
| `service` | Transactions, locking, loading data the rules need (e.g. minutes already held), logging | Called by controllers; returns read models (`ReservationView`) |
| `web` | HTTP mapping, input validation, error → problem-details mapping | REST/JSON (SRS §8) |
| `config` | Security, clock, rule parameters from configuration | `nook.rules.*`, `nook.zone` |
| `persistence` | Queries (overlap, held minutes, pending), row lock | Spring Data JPA |
| Database | Durable state, interval CHECK constraints | Flyway-managed schema |

## Decisions and trade-offs (ADRs)

| ADR | Decision | Main trade-off |
|---|---|---|
| [ADR-001](adr/ADR-001-framework-free-domain.md) | Business rules in a framework-free `domain` package | Mapping code vs. fast, focused unit tests and a precise coverage scope |
| [ADR-002](adr/ADR-002-room-row-lock.md) | Serialise bookings per room with a pessimistic row lock | Less parallelism per room vs. correctness on H2 *and* PostgreSQL without vendor-specific constraints |
| [ADR-003](adr/ADR-003-http-basic.md) | HTTP Basic, stateless, two roles, bcrypt | Simple and testable vs. no logout/refresh, password sent on each request (needs HTTPS in production) |
| [ADR-004](adr/ADR-004-injected-clock.md) | One injected `Clock`; tests replace it | One more bean vs. exact, repeatable time-boundary tests |
| [ADR-005](adr/ADR-005-expand-only-migrations.md) | Expand-only migrations; old releases ignore newer migrations | Cannot drop/rename in one step vs. safe rollback with the data kept |

## Tool integration

| Tool | Role | Connected to |
|---|---|---|
| GitHub repository | Code, docs, branches, pull requests, reviews, tags | Actions (triggers), Issues/Projects (board) |
| GitHub Issues + Projects (Kanban) *or* Jira | Work items NOOK-n, board columns, history | PR titles and branch names carry `NOOK-n` |
| GitHub Actions | `ci.yml`: build-test → package → deploy-test; `rollback-drill.yml` | Maven wrapper, Docker, GHCR |
| Maven + JUnit 5 + AssertJ + Mockito + REST Assured + Testcontainers | Build and all test levels | `./mvnw verify` locally and in CI |
| JaCoCo | Coverage report and gate (core ≥ 80 %) | `verify` phase; summary in the CI run |
| Docker / Docker Compose | Reproducible package and test environment (app + PostgreSQL) | `tools/deploy.sh`, `tools/smoke.sh` |
| GitHub Container Registry | Versioned images `sha-<commit>`, `vX.Y.Z` | Pushed by `package`, pulled by `deploy-test` |
