# Setup guide

Two ways to run Nook. Commands are given for **Windows PowerShell / cmd** and **Linux/macOS (bash)**.

## A. Developer mode (no Docker) – in-memory database
Needs: **JDK 21** (`java -version` must show 21) and Git.

```
git clone https://github.com/<owner>/nook.git
cd nook
mvnw.cmd verify             # Windows    |  ./mvnw verify            # Linux/macOS
mvnw.cmd spring-boot:run    # Windows    |  ./mvnw spring-boot:run   # Linux/macOS
```
Open http://localhost:8080 – sign in as `ayse` (student) or `desk` (staff), password `nook-demo`.
Data is lost when the application stops.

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
| Port 8080 in use | `NOOK_PORT=8090` (compose) or `--server.port=8090` (`mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8090`) |
| PostgreSQL test shows "skipped" | Docker is not running; the test runs only with Docker (it always runs in CI) |
| Health is DOWN in compose | `docker compose logs app` – usually the database is still starting; wait 10 s |

---

## Independent setup attempt (course requirement)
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
