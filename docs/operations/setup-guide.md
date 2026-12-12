# Setup guide

Two ways to run Nook. Windows commands were tested in PowerShell 5.1 and work in cmd too; Linux/macOS
commands are for bash. Version 1.1 of this guide – corrected after the independent attempt below.

## A. Developer mode (no Docker) – in-memory database
Needs: **JDK 21** – `java -version` must show 21 and `JAVA_HOME` must point to that JDK (the wrapper uses
`JAVA_HOME`) – Git, and internet access for the first build.

| Step | Windows (PowerShell **and** cmd) | Linux / macOS |
|---|---|---|
| Get the code | `git clone https://github.com/<owner>/nook.git` then `cd nook` | same |
| Build and test (first run ~3 min: downloads Maven and libraries) | `.\mvnw.cmd verify` | `./mvnw verify` |
| Start (keeps the terminal busy; stop with Ctrl+C) | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |
| Check | `curl http://localhost:8080/actuator/health` → `{"status":"UP"}` | same |
| Check sign-in | `curl -u ayse:nook-demo http://localhost:8080/api/rooms` → room list | same |

Open http://localhost:8080 (or your chosen port) and sign in with the form at the top of the page:
`ayse` (student) or `desk` (staff), password `nook-demo`. Data is lost when the application stops.

## B. Test environment (Docker) – PostgreSQL, same as CI
Needs: Docker Desktop (Windows/macOS) or Docker Engine + Compose plugin (Linux).

```
docker compose build                      # builds nook:local
docker compose up -d                      # app + PostgreSQL 17, data in volume nook-db
curl http://localhost:8080/actuator/health
```
Use a released image instead of building: set `NOOK_IMAGE=ghcr.io/<owner>/nook:v0.2.0` before `up`
(PowerShell: `$env:NOOK_IMAGE="ghcr.io/<owner>/nook:v0.2.0"`).
Stop: `docker compose down` (keeps data) · reset everything: `docker compose down -v`.

## Troubleshooting
| Symptom | Fix |
|---|---|
| `mvnw` "JAVA_HOME not set" | install JDK 21 and set `JAVA_HOME` to its folder |
| Port 8080 in use | Docker: `NOOK_PORT=8090`. Developer mode: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8090"` – **the quotes are required in PowerShell** (`./mvnw` on Linux/macOS) |
| PostgreSQL test shows "skipped" | Docker is not running; the test runs only with Docker (it always runs in CI) |
| Health is DOWN in compose | `docker compose logs app` – usually the database is still starting; wait 10 s |

---

## Independent setup attempt (course requirement)

### Attempt 1 – 10 Dec 2026, by an AI agent (not a team member, did not write the guide)
> This attempt was performed by an independent AI agent (Claude) that followed only this page. It is
> real but it is **not** a person from another team; the course asks for a human attempt below.

| Field | Result |
|---|---|
| Date | 10 Dec 2026, 15:58–16:01 (+03:00) |
| Environment | Windows 11 Pro, Windows PowerShell 5.1, OpenJDK 21.0.10, no Docker |
| Mode | A (B not attempted: no Docker) |
| Deviation | Cloned the local repository (branch NOOK-16-documentation) because no GitHub remote existed yet |
| Clone → page open | **203 s** (verify ≈ 150 s) |
| Outcome | Build green (coverage gate met, PostgreSQL test skipped without Docker), health UP, page served, `ayse` and `desk` sign in, wrong password → 401 |
| Failed as written | (1) `mvnw.cmd verify` → "not recognized" in PowerShell (needs `.\`); (2) port change `-Dspring-boot.run.arguments=…` split by PowerShell → needs quotes |
| Unclear | no health check in mode A; no sign-in check; first-build duration; Ctrl+C to stop; `JAVA_HOME` must be JDK 21; "open :8080" when the port was changed |
| Changes made | Guide v1.1: all eight points fixed in the table and troubleshooting above (commit with this record) |

### Attempt 2 – by a person outside the team
> **To be done by someone who did not write the guide** (another team or a classmate), on their own
> computer, following only this page. Record what really happened.

**Screenshot:** `[ PASTE SCREENSHOT – independent setup ]`

| Field | Fill in |
|---|---|
| Date, person (not from the team) | |
| OS, Java version, Docker yes/no | |
| Mode tried (A / B) | |
| Time from clone to page open | |
| Steps that failed or were unclear | |
| Changes made to this guide afterwards (commit) | |
