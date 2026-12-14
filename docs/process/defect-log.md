# Defect log and controlled diagnostic exercises

Linked to requirements, tests, commits and pipeline runs. Exercises (FI-x) are labelled as such –
they are deliberate faults, not defects that happened.

| ID | Kind | Symptom | Discovery | Affected | Root cause | Class | Severity | Correction | Regression evidence |
|---|---|---|---|---|---|---|---|---|---|
| DEF-01 | Defect | "Book / Clear" buttons visible with nothing selected | Manual walkthrough in headless Chrome (`tools/ui_walkthrough.py`) | Web page, UR-02 | `.pending { display:flex }` overrode the HTML `hidden` attribute | UI / configuration | Low | Global rule `[hidden] { display:none !important }` – commit `d30c0e9` | Walkthrough re-run, screenshots `docs/screenshots/ui-2-student.png`, `ui-3-desk.png` |
| DEF-02 | Defect | After requesting a lab, the message could say "Booked" although the request was pending | Code reading after CR-02 | Web page, SR-17 | Message read the first row of "my bookings" (sorted newest start first) instead of the POST response | Logic | Medium (misleads the user) | Use the POST response – commit `8ea1f68` | Walkthrough `tools/ui_walkthrough.py` + lab flow screenshots `ui-4`, `ui-5` |
| DEF-03 | Defect (in a test) | `SecurityNfrIT` failed: "expected ≥ 10 endpoints but was 9" | First run of the new test | NFR-03 | Our own sanity bound was wrong; the product was correct | Test logic | Low | Bound set to 9 and a known endpoint asserted – commit `ef274c9` | `SecurityNfrIT` 3/3 green |
| DEF-04 | Gap | An inactive room can be booked through the API | Code reading while writing member kits (also found by the code review) | SR-23 | `book` loads the room but never checks `active` | Requirement omission | Medium | Fixed test-first in NOOK-19 (`270f430`→`564c7a9`) | InactiveRoomApiIT |
| DEF-05 | Defect | `ConcurrentBookingIT` failed 5/5: a student's second request for the same room got `OVERLAPS_OWN_BOOKING` instead of `ROOM_NOT_AVAILABLE` | Full `verify` run during the NOOK-20 refactor step (GREEN had been committed after running only the new test class) | SR-24, SR-09 | New check placed before the room check | Logic (check order) | Low | Own-overlap checked after the room check – `05e7f19` | ConcurrentBookingIT 5/5 |
| DEF-06 | Defect | Desk view "Cancel" on a student's booking always failed with `REASON_REQUIRED` | Code reading of `app.js` while fixing DEF-10 | SR-21, UR-06 | NOOK-18 changed the API but not the page | Integration (UI not updated) | Medium | Reason field in the desk view – `3c31714` | `tools/ui_walkthrough_desk.py`, screenshot `ui-6-desk-cancel-reason.png` |
| DEF-07 | Defect | An undecided lab request kept blocking the lab after its start; nobody could release it | Independent requirement review 1 and code review (both found it) | SR-17, A-05 | "Holds the room" had no time limit for pending bookings | Requirement/logic | High | SR-22, `holdsRoomAt(now)` – `ad50a81`→`f73fbf0` | ReservationApprovalTest, LabApprovalApiIT |
| DEF-08 | Defect | Ending a booking early removed its used time from the quota (book again after ending) | Requirement review 1, code review | SR-16 | Quota counted only holding statuses | Requirement ambiguity | Medium | ENDED_EARLY counts up to its new end – `b518446`→`725628f` | QuotaApiIT |
| DEF-09 | Defect | One student, 4 simultaneous 3-h requests in 4 rooms: all 4 stored (720 min > 240) | Code review; reproduced by `ConcurrentQuotaIT` RED (5/5 runs) | SR-16, SR-09 | Only the room row was locked | Concurrency | High | Lock the user row first – `e141d4f`→`1d2e09a` | ConcurrentQuotaIT 5/5 |
| DEF-10 | Defect (security) | Block reasons and names were inserted into the page as HTML (script injection in the desk view) | Code review | NFR-03 | `innerHTML` with unescaped server text | Security | High | `esc()` for all server text – `3c31714` | `ui_walkthrough_desk.py`: `<img onerror>` shown as text, script not run |
| DEF-11 | Defect (in a test) | `PostgresPersistenceIT` could not detect a race: requests ran one after another | Code review | NFR-02 | `join` inside the same stream as `supplyAsync` | Test logic | Medium | Latch + futures collected first – `3c31714` | runs in CI (Docker) |
| DEF-12 | Defect (in CI) | Deploy step claimed "automatic rollback" although a fresh runner has no previous release | Code review | NFR-04 | Misleading step; rollback only exercised by the drill | Process/CI | Low | Step renamed, comment points to rollback-drill – `3c31714` | – |
| DEF-13 | Defect (in CI) | First CI runs on GitHub failed in 1 s: `./mvnw: Permission denied` (exit 126), no test ran | First pipeline run (10 Dec 2026) | NFR-04, whole pipeline | Repository created on Windows; git stored `mvnw` and `tools/*.sh` as 100644 | Process/CI | High | Executable bit set: `mvnw` on NOOK-27 (PR #22); scripts first on NOOK-12, which did not reach main (see 12 Dec below), then PR #24 | CI run 48624870857 on NOOK-27: success; scripts: after PR #24 is merged |
| DEF-14 | Defect (in CI) | On 12 Dec the deploy step failed (DEF-13 again), so the acceptance tests against the deployed release never ran – yet the check "Acceptance (deployed)" showed success | PR review of #21 (Sinem Işık, AI-assisted) | NFR-04, pipeline evidence | "Publish acceptance results" runs with `if: always()` and does not require test reports, so it reports green with zero tests | Process/CI | Medium | Publish steps run only when their test step ran and use `require_tests: true` – `564976f` (NOOK-29, PR #30) | first main run after PR #30 (see CI history) |
| FI-01 | Exercise | Removed the room row lock | Controlled fault injection | SR-09 | – | Concurrency | – | Discarded worktree | ConcurrentBookingIT failed 5/5 with the fault (3–8 double bookings), passes 5/5 restored – `evidence/fault-injection/FI-01-remove-room-lock/` |
| FI-02 | Exercise | Quota `>` changed to `>=` | Controlled fault injection | SR-16 | – | Boundary | – | Discarded worktree | Exact-boundary test failed; restored 32/32 – `evidence/fault-injection/FI-02-quota-boundary/` |

## Lessons that changed something

| ID | Lesson | Change made | Where |
|---|---|---|---|
| L-01 | API tests do not see the page; DEF-01 survived 87 green tests | DoD rule 7: UI changes include a walkthrough with screenshots | `kanban-policies.md` DoD 1.1 (improvement P-1) |
| L-02 | A test that passes on its first run proves nothing about its own sensitivity | DoD rule 8: characterization tests of critical rules get a fault injection; applied again in FI-02 | DoD 1.2 (improvement P-2) |
| L-03 | No test had pinned "a lab booking is ACTIVE", so CR-02 changed behaviour without any test noticing | Review checklist: when a rule differs per room type, test each type explicitly | `review-guide.md` checklist; `ReservationApprovalTest.studyRoomBookingIsStillConfirmedImmediately` |
| L-04 | DEF-04 shows that hiding something in the UI is not a rule | Rules live in the domain/service, never only in a view | NOOK-19 |
| L-05 | Requirements marked "verified" hid three real defects (DEF-07…09): our tests checked what we thought of, not what happens when **time passes** or **one person acts twice at once** | DoD 1.3 rule 9: a rule about time or about one person gets two extra questions in review – "what happens after the start / end?" and "what if the same person sends two requests at once?"; independent review before each release | `kanban-policies.md`, `review-guide.md` checklist |
| L-06 | DEF-05 slipped into a GREEN commit because only the new test class was run | DoD 1.3 rule 3 made explicit: run the **full** `mvnw verify` before a GREEN commit, not only the new test | `kanban-policies.md` |
| L-07 | DEF-06: an API change broke the page while all tests were green | Review checklist: "does the page call this endpoint? then run the UI walkthrough" | `review-guide.md` |

## Pipeline failures
Genuine failures from GitHub Actions (repository pushed 10 Dec 2026).

| Run | Ref | Result | Cause | Fix |
|---|---|---|---|---|
| [48624003686](https://github.com/SessizMuezzin/nook/actions/runs/48624003686) | main | failure | DEF-13 `./mvnw: Permission denied` | PR #22 |
| [48624397040](https://github.com/SessizMuezzin/nook/actions/runs/48624397040) | v0.1.0 | failure | DEF-13 | tags are not moved; release runs repeat after the fix is merged |
| [48624402816](https://github.com/SessizMuezzin/nook/actions/runs/48624402816) | v0.2.0 | failure | DEF-13 | as above |
| [48624408245](https://github.com/SessizMuezzin/nook/actions/runs/48624408245) | v0.3.0 | failure | DEF-13 | as above |
| [48624870857](https://github.com/SessizMuezzin/nook/actions/runs/48624870857) | NOOK-27 | success | – | confirms the fix |
| [48961443354](https://github.com/SessizMuezzin/nook/actions/runs/48961443354) | main (12 Dec) | failure | DEF-13 again, deploy step: `tools/deploy.sh: Permission denied`. Build, tests and acceptance passed. The script fix sat on NOOK-12 and never reached main, because PRs #10–#15 were merged into their intermediate branches instead of main (brought in later by PR #23) | PR #24 |

Pull-request events did not start runs on 10 Dec; runs were started by hand (`workflow_dispatch`). On 12 Dec
push and pull_request events started runs by themselves (e.g. 48960701248, 48961911272), so the issue is closed.

Process lesson (12 Dec): in a stack of PRs, merging one without deleting its branch leaves the next PR pointed at
the old intermediate branch. Twice (#10–#15, #20) work was merged there instead of main and had to be brought in
with a catch-up PR (#23, #25). Rule: before *Merge*, check the PR says "into main"; after merging, delete the branch.
