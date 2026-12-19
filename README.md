# Nook – study room and lab reservation

Software Engineering semester project (Topic 1: Study Room and Laboratory Reservation).
Team: Muhammet Gülden, Sinem Işık, Sema Çakıcı, Umut Türk. Method: Kanban.

## Quick start (developer)

Requirements: JDK 21+ (tested on JDK 21 and JDK 27). Maven is downloaded automatically by the wrapper.

```bash
./mvnw verify            # build + all tests + coverage gate
./mvnw spring-boot:run   # start on http://localhost:8080 with an in-memory database
```

On Windows PowerShell or cmd use `mvnw.cmd` instead of `./mvnw`.

## Docker test environment

```bash
docker compose build && docker compose up -d      # app + PostgreSQL 17
tools/smoke.sh http://localhost:8080
```

Demo accounts (synthetic): `ayse`, `mert`, `zeynep`, `emre` (students), `desk` (staff) – password `nook-demo`.

## Documentation

Start at **[docs/evidence-index.md](docs/evidence-index.md)** – it maps every part of the course
assessment to the document or evidence that shows it.

| Area | Documents |
|---|---|
| Requirements | [SRS](docs/requirements/srs.md) · [scenarios](docs/requirements/scenarios.md) · [change log](docs/requirements/change-log.md) · [traceability](docs/requirements/traceability.md) |
| Design | [architecture](docs/design/architecture.md) · [UML](docs/design/uml.md) · [ADRs](docs/design/adr/) |
| Testing | [TDD cycles](docs/testing/tdd-cycles.md) · [strategy](docs/testing/test-strategy.md) · [member kits](docs/testing/member-tdd-kits.md) |
| Process | [Kanban policies](docs/process/kanban-policies.md) · [reviews](docs/process/review-guide.md) · [defects](docs/process/defect-log.md) · [improvements](docs/process/improvements.md) · [AI usage](docs/process/ai-usage.md) |
| Operations | [setup guide](docs/operations/setup-guide.md) · [runbook](docs/operations/runbook.md) |

Releases: `v0.1.0` (baseline), `v0.2.0` (CR-01 daily quota, CR-02 lab approval), `v0.3.0` (CR-03 capacity,
cancel reason, closed rooms, one place at a time; CR-04 fixes from the independent reviews), `v1.0.0` (final release:
CR-05…CR-10 and the members' own cycles; final report and slides in `docs/reports/`).
