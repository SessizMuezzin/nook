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
| Decision | Accepted (instructor requirement); parameter value pending client confirmation |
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
