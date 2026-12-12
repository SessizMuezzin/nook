# Defect log and controlled diagnostic exercises

Linked to requirements, tests, commits and pipeline runs. Exercises (FI-x) are labelled as such –
they are deliberate faults, not defects that happened.

| ID | Kind | Symptom | Discovery | Affected | Root cause | Class | Severity | Correction | Regression evidence |
|---|---|---|---|---|---|---|---|---|---|
| DEF-01 | Defect | "Book / Clear" buttons visible with nothing selected | Manual walkthrough in headless Chrome (`tools/ui_walkthrough.py`) | Web page, UR-02 | `.pending { display:flex }` overrode the HTML `hidden` attribute | UI / configuration | Low | Global rule `[hidden] { display:none !important }` – commit `d30c0e9` | Walkthrough re-run, screenshots `docs/screenshots/ui-2-student.png`, `ui-3-desk.png` |
| DEF-02 | Defect | After requesting a lab, the message could say "Booked" although the request was pending | Code reading after CR-02 | Web page, SR-17 | Message read the first row of "my bookings" (sorted newest start first) instead of the POST response | Logic | Medium (misleads the user) | Use the POST response – commit `8ea1f68` | Walkthrough `tools/ui_walkthrough.py` + lab flow screenshots `ui-4`, `ui-5` |
| DEF-03 | Defect (in a test) | `SecurityNfrIT` failed: "expected ≥ 10 endpoints but was 9" | First run of the new test | NFR-03 | Our own sanity bound was wrong; the product was correct | Test logic | Low | Bound set to 9 and a known endpoint asserted – commit `ef274c9` | `SecurityNfrIT` 3/3 green |
| DEF-04 | Gap (open) | An inactive room can be booked through the API | Code reading while writing member kits | SR-03 / room status | `book` loads the room but never checks `active` | Requirement omission | Medium | **Assigned as member kit M-3 (NOOK-19)** – to be fixed test-first | – |
| FI-01 | Exercise | Removed the room row lock | Controlled fault injection | SR-09 | – | Concurrency | – | Discarded worktree | ConcurrentBookingIT failed 5/5 with the fault (3–8 double bookings), passes 5/5 restored – `evidence/fault-injection/FI-01-remove-room-lock/` |
| FI-02 | Exercise | Quota `>` changed to `>=` | Controlled fault injection | SR-16 | – | Boundary | – | Discarded worktree | Exact-boundary test failed; restored 32/32 – `evidence/fault-injection/FI-02-quota-boundary/` |

## Lessons that changed something

| ID | Lesson | Change made | Where |
|---|---|---|---|
| L-01 | API tests do not see the page; DEF-01 survived 87 green tests | DoD rule 7: UI changes include a walkthrough with screenshots | `kanban-policies.md` DoD 1.1 (improvement P-1) |
| L-02 | A test that passes on its first run proves nothing about its own sensitivity | DoD rule 8: characterization tests of critical rules get a fault injection; applied again in FI-02 | DoD 1.2 (improvement P-2) |
| L-03 | No test had pinned "a lab booking is ACTIVE", so CR-02 changed behaviour without any test noticing | Review checklist: when a rule differs per room type, test each type explicitly | `review-guide.md` checklist; `ReservationApprovalTest.studyRoomBookingIsStillConfirmedImmediately` |
| L-04 | DEF-04 shows that hiding something in the UI is not a rule | Rules live in the domain/service, never only in a view | member kit M-3 |

## Pipeline failures
To be filled from GitHub Actions once the repository is pushed: run ID, cause, fix commit. If no genuine
failure occurs, a controlled failure exercise must be labelled as such (course §8).
