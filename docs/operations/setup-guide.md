# Setup guide

Two ways to run Nook. Windows commands were tested in PowerShell (5.1 and 7.7) and work in cmd too; Linux/macOS
commands are for bash. Version 1.2 of this guide – updated after the independent attempts below.

## A. Developer mode (no Docker) – in-memory database
Needs: **JDK 21+** (tested with JDK 21 and JDK 27.0.1) – `JAVA_HOME` must point to that JDK (the wrapper uses
`JAVA_HOME`) – Git, and internet access for the first build.

| Step | Windows (PowerShell **and** cmd) | Linux / macOS |
|---|---|---|
| Get the code | `git clone https://github.com/<owner>/nook.git` then `cd nook` | same |
| Build and test (first run ~3 min: downloads Maven and libraries) | `.\mvnw.cmd verify` | `./mvnw verify` |
| Start (keeps the terminal busy; stop with Ctrl+C) | `.\mvnw.cmd spring-boot:run` | `./mvnw spring-boot:run` |
| Check | `curl.exe http://localhost:8080/actuator/health` → `{"status":"UP"}` (`curl` also works in PowerShell 7+ and cmd) | `curl http://localhost:8080/actuator/health` |
| Check sign-in | `curl.exe -u ayse:nook-demo http://localhost:8080/api/rooms` → room list (`curl` in PowerShell 7+ and cmd) | `curl -u ayse:nook-demo http://localhost:8080/api/rooms` |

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
| `mvnw` "JAVA_HOME not set" | install JDK 21+ and set `JAVA_HOME` to its folder |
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

### Attempt 2 – 19 Dec 2026, by Mehmet (outside the team)
> Performed by Mehmet, a classmate outside the team who did not write this guide, following this guide on
> 19 Dec 2026 **on Umut Türk's computer** (the screenshots show his user folder). The 3rd party used
> **JDK 27.0.1** (`27.0.1.0.3`) and did not run into any problem regarding the Java version during
> either `.\mvnw.cmd verify` or `.\mvnw.cmd spring-boot:run`.

| Field | Result |
|---|---|
| Date, person (not from the team) | 19 Dec 2026, Mehmet (classmate, not in the Nook team), on Umut Türk's computer |
| OS, Java version, Docker yes/no | Windows 11, PowerShell 7.7.1, JDK 27.0.1 (`27.0.1.0.3`), no Docker |
| Mode tried (A / B) | A (B not attempted: no Docker) |
| Time from clone to page open | **~67 s** (`.\mvnw.cmd verify` = `01:03 min` / `63 s` + `.\mvnw.cmd spring-boot:run` = `3.5 s`, with Maven cache warm on the test machine). JDK, the clone and the Maven cache were already on Umut's computer, so this time does not include installing them |
| Outcome | Build green on JDK 27.0.1 with no Java-version issues (`Tests run: 94, Failures: 0, Errors: 0, Skipped: 1` – `PostgresPersistenceIT` skipped without Docker; JaCoCo coverage gate met), `/actuator/health` returned `{"status":"UP"}` in both browser and PowerShell 7.7.1 `curl`, `/api/rooms` returned the room list with `ayse:nook-demo`, student (`ayse`) signed in, booked and cancelled rooms, and staff (`desk`) signed in and cancelled a student's booking with a reason (`test cancel`) |
| Steps that failed or were unclear | No steps failed. Two points noted: (1) the guide previously stated `java -version` *must* show 21, whereas the 3rd party used **JDK 27.0.1** and encountered no problem regarding the Java version; (2) `curl -u` worked as written in PowerShell 7.7.1, whereas Windows PowerShell 5.1 aliases `curl` to `Invoke-WebRequest` and needs `curl.exe` |
| Changes made to this guide afterwards (commit) | Guide v1.2: updated requirement to **JDK 21+** (noting JDK 27.0.1 works without issues) and changed Windows `curl` examples to `curl.exe` (with a note that `curl` also works in PowerShell 7+ and cmd) |

#### Screenshots – Attempt 2

**1. Health check and UI walkthrough (browser)**

![01 – Health check endpoint UP](../screenshots/setup-attempt-2/01-health-check.png)

![02 – Sign-in page at localhost:8080](../screenshots/setup-attempt-2/02-sign-in-page.png)

![03 – Entering student credentials (ayse)](../screenshots/setup-attempt-2/03-student-sign-in.png)

![04 – Student view: free rooms grid](../screenshots/setup-attempt-2/04-student-free-rooms.png)

![05 – Selecting room A-3 (11:00–12:00)](../screenshots/setup-attempt-2/05-student-select-slot.png)

![06 – Student booking confirmed (A-3, 11:00–12:00)](../screenshots/setup-attempt-2/06-student-booking-confirmed.png)

![07 – Student cancelling own booking](../screenshots/setup-attempt-2/07-student-booking-cancelled.png)

![08 – Student creating second booking (A-3, 11:00–13:00)](../screenshots/setup-attempt-2/08-student-second-booking.png)

![09 – Staff desk view signed in as desk](../screenshots/setup-attempt-2/09-staff-desk-view.png)

![10 – Staff cancelling student's booking with reason](../screenshots/setup-attempt-2/10-staff-cancel-with-reason.png)

**2. Terminal `curl` checks (PowerShell 7.7.1)**

![11 – PowerShell 7.7.1 curl health and sign-in checks](../screenshots/setup-attempt-2/11-powershell-curl-checks.png)

**3. Test for `.\mvnw.cmd verify` (JDK 27.0.1)**

![12 – Test for .\mvnw.cmd verify (1/5): PerformanceNfrAcceptanceIT and AdminApiIT on Java 27.0.1](../screenshots/setup-attempt-2/12-test-mvnw-verify-1.jpg)

![13 – Test for .\mvnw.cmd verify (2/5): Availability, block, capacity and concurrency ITs](../screenshots/setup-attempt-2/13-test-mvnw-verify-2.jpg)

![14 – Test for .\mvnw.cmd verify (3/5): Quota, end-now reason, inactive room, lab approval and overlap ITs](../screenshots/setup-attempt-2/14-test-mvnw-verify-3.jpg)

![15 – Test for .\mvnw.cmd verify (4/5): Pending limit, PostgresPersistenceIT skipped without Docker, quota and reservation ITs](../screenshots/setup-attempt-2/15-test-mvnw-verify-4.jpg)

![16 – Test for .\mvnw.cmd verify (5/5): 94 tests passed, JaCoCo coverage gate met, BUILD SUCCESS in 01:03 min](../screenshots/setup-attempt-2/16-test-mvnw-verify-5.jpg)
