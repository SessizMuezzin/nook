# Runbook – test environment

The test environment is Docker Compose (application + PostgreSQL 17) on the CI runner; locally the same
commands work on any machine with Docker. Images are in GitHub Container Registry:
`ghcr.io/<owner>/nook:sha-<commit>` (every main build), `:main`, `:vX.Y.Z` (tags).

## Deploy a version
```
tools/deploy.sh ghcr.io/<owner>/nook:v0.2.0
```
Steps: remember the current image (`.deploy/current`) → start the new image → wait up to 90 s for
`/actuator/health` = UP → on success record it; **on failure start the previous image again
automatically** and exit with status 1.

## Check it
| What | Command / URL | Expected |
|---|---|---|
| Health | `curl localhost:8080/actuator/health` | `{"status":"UP"}` |
| Readiness | `/actuator/health/readiness` | UP |
| Which version runs | `/actuator/info` | `app.version`, `app.revision` (git commit), build time |
| All smoke checks | `tools/smoke.sh` | 5 × PASS |
| Acceptance against it | `./mvnw -Pacceptance verify -Dnook.baseUrl=http://localhost:8080` | all green |

## Logs
`docker compose logs -f app` · each booking change is logged as
`booking created id=… room=… owner=… slot=…`, `booking cancelled`, `booking ended early`,
`lab booking approved/rejected`, `room blocked`, `room block removed` (with id and user).

## Roll back manually
```
tools/deploy.sh "$(cat .deploy/previous)"      # or name the tag: tools/deploy.sh ghcr.io/<owner>/nook:v0.1.0
```
Then `tools/smoke.sh`. The rehearsal of the whole path is the **Rollback drill** workflow
(GitHub → Actions → *Rollback drill* → Run workflow, inputs current `v1.0.0`, previous an older image such as `sha-2ad7368`):
deploy previous → create a booking → upgrade → simulate a failed release → automatic rollback → manual
rollback → booking still present at every step.

**Drill run on GitHub (15 Dec 2026):** [run 49411962294](https://github.com/SessizMuezzin/nook/actions/runs/49411962294),
previous `sha-2ad7368` (main after PR #28, schema V4) → current `sha-38dd780` (main after PR #29, adds V5
`rejection_reason`): upgrade kept the booking, the broken release was detected and rolled back automatically
after 73 s, and the older release started on the V5 schema – **passed**. Log: `../../evidence/operations/rollback-drill-2026-12-15.txt`.
The images of the tags `v0.1.0`…`v0.3.0` were never published (their release runs failed on DEF-13), so the
drill used the `sha-…` images that every main run pushes.

**Drill with the final release (19 Dec 2026, 21:38 UTC):** [run 50542949852](https://github.com/SessizMuezzin/nook/actions/runs/50542949852),
previous `sha-2ad7368` (schema V4) → current `v1.0.0` (schema V5, image pushed by the release run
[50542493818](https://github.com/SessizMuezzin/nook/actions/runs/50542493818)): upgrade healthy after 14 s with the
booking kept; the broken release was detected and rolled back automatically after 75 s; the older release started
on the V5 schema and still showed the booking – **passed**. Log: `../../evidence/operations/rollback-drill-v1.0.0.txt`.
Note: the image reports `app.version = v1.0.0`; the Maven project version inside it (`build.version`) was left at
0.3.0 – the release is identified by the tag and the image tag.

## Data compatibility on rollback
The database volume is **kept**. Migrations are expand-only (ADR-005) and old versions ignore newer
migrations (`ignore-migration-patterns: "*:future"`), so v0.1.0 runs on the v0.2.0 schema. Limitation:
the statuses `PENDING_APPROVAL`/`REJECTED` (CR-02) do not exist in v0.1.0, so loading such a row there fails
(e.g. "my bookings" of that student). Before rolling back past v0.2.0, decide all pending lab requests in the
desk view; rejected rows remain a known limitation of a rollback (not tested by the drill, which uses a study room).
v0.3.0 → v0.2.0 is safe: V4 only adds the nullable `closed_reason` column, which v0.2.0 ignores.

## Reset
`docker compose down -v` deletes the database volume; the next start recreates schema and seed data.
