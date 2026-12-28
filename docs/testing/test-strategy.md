# Test strategy

## Levels

| Level | What | Tools | Runs | Where |
|---|---|---|---|---|
| Unit (`*Test`) | Business rules in `domain`, grid states in `service` – no Spring, no database | JUnit 5, AssertJ | `mvn test` (Surefire) | every build |
| Integration (`*IT` in `api`) | HTTP → security → service → JPA → database (H2 in PostgreSQL mode), with a controlled clock | Spring Boot Test, MockMvc, `@TestBean` clock | `mvn verify` (Failsafe) | every build |
| Database integration | Same rules on a real PostgreSQL 17, including concurrency | Testcontainers | `mvn verify`; **skipped automatically when Docker is missing** (local Windows), runs in CI | CI |
| Acceptance (`*AcceptanceIT`) | Scenarios AS-1…AS-3 + NFR-01 through real HTTP | REST Assured | build (embedded server) **and** against the deployed container (`-Pacceptance -Dnook.baseUrl=…`) | build + `deploy-test` job |
| Smoke | Health, readiness, page, 401, room list, version info | `tools/smoke.sh` (curl) | after every deployment | `deploy-test` job |
| UI walkthrough | Page flows in headless Chrome with screenshots (DoD 1.1) | Playwright (`tools/ui_walkthrough.py`, `tools/ui_walkthrough_desk.py`) | on page changes | local |
| Fault injection | Is a test able to fail? | worktree + `git diff` | for characterization tests (DoD 1.2) | local, evidence committed |

## Test data
Synthetic only: rooms A-1…B-3, LAB-1, LAB-2; users ayse, mert, zeynep, emre (students) and desk (staff),
password `nook-demo`. Seed migration `db/seed/V2__seed_synthetic_data.sql`. Integration tests delete
reservations and blocks before each test; acceptance tests against a deployed system pick days 2+ days
ahead and remove what they create.

## Time
All "now" decisions use the injected clock (ADR-004). Integration tests fix it to Tue 15 Dec 2026 09:00
and move it when a scenario needs it (e.g. 15:10 for end-now).

## Coverage
- **Scope of the gate:** packages `edu.cbu.swe.nook.domain` and `edu.cbu.swe.nook.service` – where the
  business rules and transactions live. Gate: line coverage ≥ 80 % per package, unit + integration data
  merged; the build fails below it.
- **Excluded from the gate (still reported):** `web`, `config`, `persistence` (interfaces), the main class.
  They are thin wiring whose behaviour is covered by the integration tests; a gate on them would reward
  testing framework code.
- **Last measured** (19 Dec 2026, v1.0.0): domain 99.2 % lines, service 98.0 %; v0.3.0 (10 Dec 2026): domain 99.1 %,
  service 98.6 %, web 90 %, config 100 %
  (`target/site/jacoco/index.html`, summary printed by `tools/coverage_summary.py`).

## Test count (v1.0.0, 19 Dec 2026, [run 50542493818](https://github.com/SessizMuezzin/nook/actions/runs/50542493818))
89 unit tests + 94 integration/acceptance tests; all green in CI (1 skipped locally: PostgreSQL without Docker).
History: v0.1.0 52 + 41 · v0.2.0 67 + 54 (`evidence/changes/CR-02/regression.txt`) · v0.3.0 81 + 70 · v1.0.0 89 + 94.

## Concurrency tests
`ConcurrentBookingIT` (8 requests, one room), `ConcurrentQuotaIT` (one student, four rooms – added after
DEF-09) and `PostgresPersistenceIT` (8 requests on PostgreSQL 17; made truly concurrent after DEF-11).

## NFR verification
| NFR | Test | Result |
|---|---|---|
| NFR-01 performance | `PerformanceNfrAcceptanceIT` | build/H2: p95 138 ms < 1000 ms; deployed v1.0.0/PostgreSQL: p95 92 ms ([run 50542493818](https://github.com/SessizMuezzin/nook/actions/runs/50542493818)) |
| NFR-02 concurrency | `ConcurrentBookingIT`, `PostgresPersistenceIT` | 5/5 exactly one winner (H2); PostgreSQL test green in CI; FI-01 shows sensitivity |
| NFR-03 security | `SecurityNfrIT`, `tools/ui_walkthrough_desk.py` | 12/12 endpoints 401 anonymous, 6/6 staff endpoints 403 for students, all passwords bcrypt; HTML in a block reason shown as text, script not run |
| NFR-04 deploy/recovery | `deploy-test` job, `rollback-drill` workflow | met – v1.0.0 healthy after 29 s ([run 50542493818](https://github.com/SessizMuezzin/nook/actions/runs/50542493818)); automatic rollback after 75 s, booking kept ([run 50542949852](https://github.com/SessizMuezzin/nook/actions/runs/50542949852)) |
| NFR-05 coverage | JaCoCo gate | met |
| NFR-06 usability | `usability-test.md` | **not met** – 1 of 3 within target (17 Dec 2026) |
