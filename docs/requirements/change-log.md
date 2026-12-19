# Requirements change log

Maintained from the first baseline (SRS 1.0). Each request records requester, reason, affected
requirements, impact, decision and implementation status. Both changes come from the **instructor's
change challenge for Topic 1** in the course guide §13: *"introduce a booking quota or an approval
requirement for a resource category"*. We implemented both parts as separate requests.

---

## CR-01 – Daily booking quota per student

| Field | Value |
|---|---|
| Request ID | CR-01 |
| Requester | Instructor (course guide §13, Topic 1 change challenge) |
| Reason | Fair share during exam weeks (also client brief goal 2) |
| Original criterion (SRS 1.0, SR-10) | "An accepted request shall be stored … A request that passes SR-03..SR-08 is accepted." – a student could book any number of hours per day |
| Approved change | A student may hold at most 240 minutes of bookings that hold a room per calendar day; staff exempt; cancelled time is given back. 240 is a working assumption (Q-02) |
| Affected requirements | new UR-07, SR-16; SR-10 (acceptance now also depends on SR-16); decision table §6.2 rule R5 |
| Impact analysis | Domain: new rule in `BookingPolicy` and new `BookingRules.dailyQuotaMinutes`. Service: sum of the owner's held minutes on the day (new repository query). API: new 422 code `QUOTA_EXCEEDED`. UI: shows the message. Tests: new unit + integration tests; existing tests re-run as regression. Risk: tests that book many hours as one student – checked: none did (performance test books as staff). |
| Decision | Accepted (instructor requirement); parameter value (240 min/day) confirmed by client on 17 Dec 2026 (written session, GitHub issue #32, Q-02) |
| Implementation | Branch `NOOK-14-CR01-daily-quota`; RED `7e10545`, GREEN `d0b0137`; TDD cycle 08 |
| Revised tests | New: `BookingPolicyQuotaTest` (5), `QuotaApiIT` (4). Replaced: none – no existing test expected a student to exceed 4 h in a day |
| Regression | Full `./mvnw verify`: 57 unit + 49 integration/acceptance tests green, coverage gate met (`../../evidence/changes/CR-01/regression.txt`) |
| Fault injection | FI-02 (`>` → `>=`) caught by the exact-boundary test (`../../evidence/fault-injection/FI-02-quota-boundary/`) |
| Status | Implemented in release **v0.2.0** |

---

## CR-02 – Staff approval for computer-lab bookings (changes an implemented rule)

| Field | Value |
|---|---|
| Request ID | CR-02 |
| Requester | Instructor (course guide §13, Topic 1 change challenge) |
| Reason | Labs are scarce and supervised (client brief goal 5) |
| Original criterion (SRS 1.0, SR-10, implemented and tested in v0.1.0) | "An accepted request shall be stored with status **ACTIVE** and answered with 201." Every booking – including labs – was confirmed immediately |
| Original criterion (SRS 1.0, SR-11) | "…cancel an **ACTIVE** booking…" |
| Approved change | A student's booking of a `COMPUTER_LAB` is stored as `PENDING_APPROVAL`; it holds the slot and counts towards the quota; staff approve or reject before the start; the owner may withdraw it. Study rooms and staff bookings unchanged |
| Affected requirements | **changed SR-10, SR-11**; new UR-08, SR-17, SR-18, SR-19; state machine; decision table rule R7 |
| Impact analysis | Domain: two new statuses, `approve/reject`, `holdsRoom()` now includes pending, `cancel` accepts pending. DB: migration V3 adds `decided_by`, `decided_at` (nullable, expand-only, so v0.1.0 can still run after a rollback – ADR-005). Service/API: pending list, approve, reject; quota and overlap use the new holding statuses. UI: Approve/Reject in desk view, "Withdraw" for students, pending message |
| Decision | Accepted (instructor requirement) |
| Implementation | Branch `NOOK-15-CR02-lab-approval`; RED `bb94b7d`, GREEN `960e31a` (UI follow-up fix `8ea1f68`); TDD cycle 09 |
| Revised tests | New: `ReservationApprovalTest` (10), `LabApprovalApiIT` (5). Changed expectation: the cancel rule's state check (message "Only an active booking…" → "Only an active or pending booking…"); no assertion on the old message existed. **Replaced: none** – no test had asserted that a *lab* booking becomes ACTIVE, so the old behaviour was untested for labs; the gap is recorded as a lesson in `../process/defect-log.md` (L-03). Unchanged and still green: all study-room tests (they now act as the regression proof that the old rule still holds for study rooms) |
| Regression | Full `./mvnw verify`: 67 unit + 54 integration/acceptance green; `SecurityNfrIT` covered the 3 new staff endpoints without modification (`../../evidence/changes/CR-02/regression.txt`) |
| Status | Implemented in release **v0.2.0** |

---

## CR-03 – Team requirements from the member TDD kits (new rules)

| Field | Value |
|---|---|
| Request ID | CR-03 |
| Requester | Team (requirements keeper), from member kits M-1…M-4; M-3 also closes defect DEF-04 |
| Reason | Gaps seen while reading the brief and the code: groups larger than the room (brief: rooms of 4–8 seats), unexplained staff cancellations, closed rooms bookable via the API, one student holding two rooms |
| Original criterion | None of these rules existed; SR-11 required no reason from staff |
| Approved change | new SR-20 (capacity), SR-21 (staff cancel reason), SR-23 (closed room), SR-24 (own overlap); **changed SR-11** (reason added to the error order) |
| Impact | API: optional `groupSize` in booking, optional `{reason}` body on cancel; DB: V4 adds nullable `closed_reason` (expand-only); UI: reason field in the desk view (added in NOOK-21 after the change broke desk cancelling – see DEF-06) |
| Client confirmation | **Confirmed** – 17 Dec 2026 (written client session, GitHub issue #32, Q-06): approved all three rules (capacity, staff cancel reason, one student one room at a time) |
| Implementation | NOOK-17 `99d4493`→`07eb65d` · NOOK-18 `9623c8c`→`caa36f9` · NOOK-19 `270f430`→`564c7a9` · NOOK-20 `b2d3271`→`a7940f9`→`05e7f19` |
| Revised tests | Changed: `ReservationCancelTest.staffCancelsSomeoneElsesBooking` and `ReservationLifecycleApiIT.deskStaffCancelsOnSomeonesBehalf` now pass a reason (old expectation contradicted SR-21); acceptance clean-up sends a reason. Replaced: none |
| Regression | full `mvnw verify` green after each item |

## CR-04 – Corrections after the independent reviews (changes implemented rules)

| Field | Value |
|---|---|
| Request ID | CR-04 |
| Requester | Independent requirement review 1 and code review (`validation-review.md`, `../process/reviews/ai-review-NOOK-2-to-15.md`) |
| Reason | Three behaviours contradicted the requirements or the assumptions behind them |
| Original criteria | SR-16: "bookings that hold a room" – ended-early bookings not counted at all; quota protected by the room lock only. SR-17: a pending booking holds the room – with no end, so an undecided request blocked the lab after its start |
| Approved change | SR-16 counts ended-early bookings up to their shortened end and holds under concurrent requests (user row lock); new SR-22: a pending booking holds only while now ≤ start (A-05); SR-19 pending list uses now ≤ start to match SR-18 |
| Impact | Service: user row lock before the room lock (lock order user → room everywhere, no deadlock); holding is now time-dependent (`Reservation.holdsRoomAt(now)`) in booking, availability, blocks and quota |
| Implementation | NOOK-21: `ad50a81`→`f73fbf0` (lapse), `b518446`→`725628f` (ended-early quota), `e141d4f`→`1d2e09a` (quota race), `3c31714` (other review fixes) |
| Revised tests | New: `ConcurrentQuotaIT`, lapse tests in `ReservationApprovalTest`/`LabApprovalApiIT`, `QuotaApiIT.timeUsedBeforeEndingEarlyStillCounts`, `BookingPolicyDurationTest.minimumDurationIsCheckedEvenWhenTheGridIsFiner`. Fixed: `PostgresPersistenceIT` (was not concurrent). Replaced: none |
| Regression | full `mvnw verify`: 81 unit + 70 integration/acceptance green (1 PostgreSQL test skipped without Docker), coverage domain 99 %, service 99 % |
| Status | Implemented in release **v0.3.0** |

---

## CR-08 – Maintenance blocks at most 14 days ahead (member kit K-5)

| Field | Value |
|---|---|
| Request ID | CR-08 (CR-05…CR-07 are reserved for the kits K-6…K-8 of the other members) |
| Requester | Team (Muhammet Gülden, member kit K-5) |
| Reason | A booking may start at most 14 days ahead (SR-08), but a block could be placed any distance into the future, so staff could close a room for dates that students cannot even see yet |
| Original criterion (SR-14) | Errors for a new block: 422 as SR-04/06, 422 `IN_THE_PAST`, 409 `ROOM_NOT_AVAILABLE`, 400 without reason – no limit on how far ahead |
| Approved change | new SR-28; **changed SR-14** (422 `BEYOND_BOOKING_HORIZON` added to its errors) |
| Impact | Service only: `AdminService.block` reuses `BookingPolicy.checkTiming` (same 14-day parameter as bookings, `BookingRules.horizonDays`). No API shape change, no migration, no UI change (the desk view already shows the server's message). The two messages of `checkTiming` now say "booking or block" |
| Client confirmation | **Accepted** – 17 Dec 2026 (written client session, GitHub issue #32) |
| Implementation | NOOK-22 RED `8741247` → GREEN `85ed0f9` → REFACTOR `8122d28` |
| Revised tests | New: `BlockHorizonApiIT` (3). Changed: none – `AdminApiIT.blockInThePastIsRefused` still expects `IN_THE_PAST` and passes. Replaced: none |
| Regression | full `mvnw verify` after GREEN and after REFACTOR: 154 tests, 0 failures (1 PostgreSQL test skipped without Docker) |

---

## CR-05 – At most 2 pending lab requests per student (member kit K-6)

| Field | Value |
|---|---|
| Request ID | CR-05 (reserved for kit K-6; CR-08 was used by K-5) |
| Requester | Team (Sinem Işık, member kit K-6), 12 Dec 2026 |
| Reason | A student could send any number of lab requests that all wait for approval and hold the lab slots, so a few students could keep the scarce labs blocked until the desk decides |
| Original criterion (SR-17) | A student's lab booking is stored as `PENDING_APPROVAL` and holds the slot – no limit on how many at a time |
| Approved change | new SR-25: a third pending lab request that still holds a room → 422 `TOO_MANY_PENDING`; F-1 error list and decision table (C6b / R6b) extended |
| Impact | New `ViolationCode.TOO_MANY_PENDING` (422 through the existing default in `ApiExceptionHandler`), count query `ReservationRepository.countPendingOwnedFrom`, rule `BookingPolicy.checkPendingLimit` (limit `MAX_PENDING_LAB_REQUESTS` = 2) called from `ReservationService.book` after SR-24. No API shape change, no migration, no UI change (the page already shows the server's message). Concurrency: `book` locks the user row (`findByUsernameForUpdate`), so two requests of the same student are counted one after the other |
| Client confirmation | **Accepted** – 17 Dec 2026 (written client session, GitHub issue #32) |
| Implementation | NOOK-23 RED `791cacd` → GREEN `f6728cd` → REFACTOR `025fa3b` |
| Revised tests | New: `PendingLimitApiIT` (4). Changed: none. Replaced: none |
| Regression | full `mvnw verify` after GREEN and after REFACTOR: 81 unit + 77 integration/acceptance, 0 failures (1 PostgreSQL test skipped without Docker) |
---

## CR-09 – Mandatory rejection reason (SR-29, member kit K-7, NOOK-24)

| Field | Content |
| :--- | :--- |
| **Approved change** | new SR-29 (K-7): mandatory 1–200 char rejection reason when rejecting a reservation -> `422 REASON_REQUIRED` on missing/invalid reason; approvals do not require a reason |
| **Impact** | Existing `ViolationCode.REASON_REQUIRED` (`422`), Flyway `V5` migration adding `rejection_reason VARCHAR(200)` on `reservation`, `Reservation.reject(staff, now, reason)` and `ReservationService.reject` enforcing preconditions (`NOT_ALLOWED`, `INVALID_STATE`, `ALREADY_STARTED`) before 1–200 char reason validation (legacy two-arg overloads removed), `AdminController.reject` accepting `RejectRequest(reason)`, and `app.js` forwarding `#desk-reason` from `#day-list` |
| **Client confirmation** | **Accepted** – 17 Dec 2026 (written client session, GitHub issue #32; mandatory rejection reason, visible to the student) |
| **Implementation** | Branch `NOOK-24-reject-reason` (PR #29). The rule was written **code-first** (no TDD cycle, see `../process/ai-usage.md`). Follow-up cycle: the reason in the API answer (`ReservationView.rejectionReason`), RED `61aea9d` → GREEN `a1c7bb2`, evidence `evidence/tdd/kit-K7-reason-view` |
| **Revised tests** | New: `ReservationRejectTest` (1–200 char reason boundaries and missing/blank/null reason checks). Changed: `LabApprovalApiIT` (HTTP 422 `REASON_REQUIRED`, valid rejection flow, reason in the answer), `ReservationApprovalTest` and `PendingLimitApiIT` (reject calls now pass a reason). Replaced: none |
| **Regression** | full `mvnw verify` after the follow-up GREEN: 168 tests, 0 failures (1 PostgreSQL test skipped without Docker) |

---

## CR-07 – A started maintenance block cannot be deleted (member kit K-8)

| Field | Value |
|---|---|
| Request ID | CR-07 (reserved for kit K-8; CR-05 and CR-08 were used by K-6 and K-5) |
| Requester | Team (Umut Türk, member kit K-8), 13 Dec 2026 |
| Reason | A student cannot cancel a booking once it has started (SR-11), yet desk staff could delete a maintenance block after its start time, erasing the record of a closure that was already in effect |
| Original criterion (SR-14) | "Staff can delete a block (204)." – `AdminService.unblock` removed any existing block regardless of whether its start time had passed |
| Approved change | new SR-27: desk staff may delete a maintenance block only while `now ≤ start` (deletion at the exact start time, e.g. 10:00:00 for a 10:00 block, is allowed); once `now > start`, `DELETE /api/admin/blocks/{id}` is rejected with 422 `ALREADY_STARTED`; **changed SR-14** |
| Impact | Service only: `AdminService.unblock` checks `now.isAfter(block.slot().start())` using the injected `Clock` after loading the block (so unknown IDs still return 404) and throws `BookingRuleViolation(ViolationCode.ALREADY_STARTED, …)`. Reuses existing `ALREADY_STARTED` (422); no API shape change, no migration, no UI change |
| Client confirmation | **Accepted** – 17 Dec 2026 (written client session, GitHub issue #32) |
| Implementation | Branch `NOOK-25-started-block`; RED `6474b0e` → GREEN `fb5a72d` → REFACTOR `274b3cc` (`BlockDeleteApiIT`) |
| Revised tests | New: `BlockDeleteApiIT`. Changed: none – `staffRemovesABlockAndTheRoomIsBookableAgain` uses a future block and continues to pass. Replaced: none |
| Regression | full `mvnw verify` after GREEN: 81 unit + 80 integration/acceptance, 0 failures (1 PostgreSQL test skipped without Docker) |

---

## CR-10 – Mandatory reason when staff end someone else's booking early (NOOK-37)

| Field | Value |
|---|---|
| Request ID | CR-10 |
| Requester | Role-played client (Sinem Işık), written client session on 17 Dec 2026 (GitHub issue #32) |
| Reason | Consistency with staff cancellation (SR-21) and lab rejection (SR-29): the owner should know why desk staff ended their booking early |
| Original criterion (SR-12) | Ending an active booking early did not require a reason when performed by desk staff on someone else's booking |
| Approved change | new SR-30: desk staff must provide a 1–200 char reason (trimmed) when ending another user's booking early → 422 `REASON_REQUIRED` if missing/blank/>200 chars; owners need no reason; **changed SR-12** |
| Affected requirements | new SR-30; **changed SR-12** |
| Impact | Domain: `Reservation.endNow(actor, now, reason)` reuses `requireReason` and stores `closedReason`. Service: `ReservationService.endNow(username, id, reason)`. API: `ReservationController.endNow` accepts optional `CancelRequest(reason)` body. UI: `app.js` includes `'end-now'` in `needsDeskReason`. No DB migration needed (`closed_reason` already exists) |
| Client confirmation | **Accepted** – 17 Dec 2026 (written client session, GitHub issue #32) |
| Implementation | Branch `NOOK-37-end-now-reason`; RED `36489d7` → GREEN `cc35955` → REFACTOR `e172852`; evidence `evidence/tdd/kit-K7b` |
| Revised tests | New: `EndNowReasonApiIT` (4: missing reason 422, owner without reason 200, 200-char reason accepted, 201-char reason 422). Changed: `ReservationEndNowTest.staffMayEndSomeoneElsesBooking` now passes a reason and asserts `closedReason`. Replaced: none |
| Regression | Full `./mvnw -B verify` after GREEN: 89 unit + 91 integration/acceptance, 0 failures (1 PostgreSQL test skipped without Docker), coverage gate met |
| Status | Implemented (PR #36, 19 Dec 2026), in release **v1.0.0** |
