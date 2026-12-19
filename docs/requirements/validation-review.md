# Requirements validation review

Because the client role-player (Sinem Işık) is also a team member, the course asks for at least one
**independent** review of the requirements – by the instructor, a teaching assistant or another team.

## Review 1 – 10 Dec 2026, independent AI agent (SRS 1.2)
> Performed by an AI agent (Claude) that had not written the requirements and was given only the
> requirement documents and read access to the code. Real findings, but **not** the instructor or another
> team – the course-required human review is Review 2 below.

| # | Finding | Severity | Action (SRS 1.3 / work item) |
|---|---|---|---|
| 1 | A-05 says an undecided lab request "lapses", but the code keeps it PENDING after its start: it blocks the lab, counts towards the quota and nobody can release it | major | **defect** → NOOK-21 fix + new SR-22; A-05 now implemented |
| 2 | SR-16 implies ENDED_EARLY counts, code drops it completely – a student can end early and rebook | major | **defect** → NOOK-21: ended-early bookings count with their shortened end |
| 3 | Quota checked under the room lock only: one student, two simultaneous requests for different rooms → over 240 min | major | **defect** → NOOK-21: owner row locked; concurrent test |
| 4 | SR-18 "before its start" vs F-3/code `now ≤ start` | major | SR-18 reworded "while now ≤ start" |
| 5 | SR-11 "start minute" but code compares instants (14:00:30 refused) | minor | SR-11 reworded |
| 6 | SR-04 "inclusive of both bounds" suggests a 22:00 start | minor | SR-04 reworded (start ≥ 08:00, end ≤ 22:00) |
| 7 | SR-08 boundary vague (code compares dates) | minor | SR-08 example added |
| 8 | PAST and room "active" not defined | minor | glossary extended |
| 9 | Precedence of competing error codes not stated (SR-11, SR-12, SR-14) | minor | precedence + 403 for SR-12 + SR-14 codes added |
| 10 | F-1 pre-condition "interval is free" is checked, not assumed; SR-03↔SR-10 circular; SR-09 lacks HTTP status | minor | fixed |
| 11 | BR-01…BR-11 cited but no BR list exists; NFRs lack sources; OR-02/NFR-05 duplicate | major | §6.0 business-rule table added; NFR sources added; OR-02 refers to NFR-05 |
| 12 | NFR-01 single client, runner unspecified; NFR-04 "keeping the data" unmeasurable; NFR-06 error undefined | minor | NFR-01/04/06 sharpened |
| 13 | Room inventory missing; "who is in the lab" (goal 5) only partly covered; quota per student lets a group stack quotas | minor | inventory added as domain data; goal 5 → SR-13 day view (owner of each booking); group loophole recorded as limitation |
| 14 | A-02…A-05 unanswered but dependent SRs marked "verified"; A-01 over-claims confirmation | major | status "verified (assumption)" for SR-11, SR-16…18 until the client answers; A-01/A-03 reworded |

**Verdict of the reviewer (summary):** well structured, nearly every SR has an error code and a test and the
decision table matches the code; not to be signed off before #1–#4, #11, #14 are fixed. Three findings were
real behaviour defects hidden behind "verified" statuses. → Lesson L-05 in `../process/defect-log.md`.

## AI pre-check – 19 Dec 2026 (SRS 1.6 → 1.7)
> **Labelled AI check — NOT the required human Review 2.** Performed by an AI assistant at Sema Çakıcı's
> request to catch document inconsistencies before sending `srs.md` to an external human reviewer.
> Review 2 below remains intentionally blank until completed by a real reviewer outside the Nook team.

| # | Check area | Finding (verified against files/code) | Action taken in SRS 1.7 |
|---|---|---|---|
| A-1 | V-1 / V-2 | `SR-18` and `F-3` omitted `SR-29` (mandatory rejection reason, `422 REASON_REQUIRED`, `rejectionReason` output) | Updated `SR-18` and `F-3` |
| A-2 | V-1 / V-4 | `ReservationRejectTest.java` existed in `src/test/` but was missing from `SR-29` and `traceability.md` | Added `ReservationRejectTest` to both |
| A-3 | V-2 | `SR-11`, `SR-16`, `SR-17`, `SR-22` and `A-02`…`A-05` still read `working assumption` after NOOK-28 (issue #32, PR #35) confirmed `Q-01`…`Q-04` | Updated statuses to confirmed (17 Dec 2026, issue #32) |
| A-4 | V-2 | SRS header and §11 omitted CR-09 (`SR-29`); `SR-29` version read `1.0`; `SR-14` version still read `1.0` after CR-07/CR-08 | Updated versions and added §11 row 1.7 |
| A-5 | V-2 | `F-1` `Action` list skipped `SR-25` (`TOO_MANY_PENDING`), although `Errors` and §6.2 (`C6b`/`R6b`) included it | Added step 10 (`SR-25`) to `F-1` |
| A-6 | V-2 | `SR-14` returns HTTP `400` (`@NotBlank @Size(max = 200)` in `AdminController.BlockRequest`) while `SR-21`/`SR-29` return `422 REASON_REQUIRED` | Documented explicitly in `SR-14` (code unchanged) |
| A-7 | V-2 | §2 prose said `HTTP`, §2 Mermaid diagram said `HTTPS JSON /api` | Changed diagram label to `HTTP JSON /api` |
| A-8 | V-4 | `SR-22` and `SR-29` lacked direct `UR` references | Added `UR-08` to both |
| A-9 | V-5 | `NFR-01`/`NFR-02`/`NFR-04` still lacked updated CI timings/results; `NFR-03` endpoint counts and `NFR-05` date pre-date NOOK-24 | Left unchanged (no fresh CI/Docker run performed in this session) |
| A-10 | V-6 | `CR-10` (accepted in issue #32, tracked as `NOOK-37`) is not yet in `srs.md` | Left for `NOOK-37`; added since as `SR-30` (PR #36) |

## Review 2 – human reviewer (required)

**Screenshot / photo of the review:**

![Validation review – 19 Dec 2026 (Berra Söyler)](../meetings/validation-review-2026-12-19.png)

| Field | Value |
|---|---|
| Date | 19 Dec 2026 |
| Reviewer (name, role) – not a Nook team member | Berra Söyler – classmate (outside the Nook team) |
| Version reviewed | SRS 1.6 |

## Checklist given to the reviewer
| # | Question | Finding (reviewer) | Action / requirement changed |
|---|---|---|---|
| V-1 | Is every SR testable (clear pass/fail)? | Most SRs are testable with expected behaviour, error codes, bounds, and tests (especially SR-04, SR-05, SR-08). Minor gap: SR-10 does not specify the exact format of the `Location` header. | Clarified `SR-10` (`Location: /api/reservations/{id}`, matching `ReservationController.book`) in SRS 1.7. |
| V-2 | Are any two requirements in conflict? | No direct conflict found. Minor timing ambiguity between SR-18 and SR-22: SR-18 allows approval at the exact start time, while SR-22 lapses undecided requests after start; priority when both happen concurrently should be explained. | Noted: `approve` evaluates `now ≤ start` against the server `Clock` instant (`Reservation.validateDecisionPreconditions`); exact start is allowed, anything after returns `ALREADY_STARTED`. |
| V-3 | Are the boundaries clear (22:00, 180 min, day 14, 240 min, start minute)? | Yes, boundaries are generally clear (08:00–22:00, 30–180 min, 14 days, 240-min daily quota, start-time rules for cancel and block deletion). Concurrent boundary enforcement could be clarified slightly. | Noted alongside V-2 (all time checks compare against the server `Clock` instant). |
| V-4 | Does every SR trace to a UR or a change request? | Most sources are stated, but some UR/CR links are missing or implicit: SR-03, SR-04…SR-08, SR-09, and SR-23 could show `UR-02` more explicitly; SR-22 should cite `CR-04`; SR-29 could link to `UR-08` or its CR. Traceability table should be re-checked. | Added `CR-04` to `SR-22`, `UR-02` to `SR-23`, and `UR-08, CR-09` to `SR-29` in SRS 1.7 (`traceability.md` updated for `SR-29` test ref). Further explicit `UR-02` links for SR-03…SR-09 noted as optional polish. |
| V-5 | Are the NFRs measurable (number, unit, conditions)? | Yes, most NFRs are measurable (NFR-01 `< 1000 ms`, NFR-02 `8 concurrent × 5`, NFR-05 `≥ 80%` coverage). NFR-06 is measurable via user tests (1 of 3 met target). NFR-03 security test scope could be described in more detail. | Noted (NFR-03 tests runtime-discovered `/api` and `/api/admin` endpoints, bcrypt hashes, and UI escaping via `tools/ui_walkthrough_desk.py`). |
| V-6 | Is anything the client said missing? (compare with `client-brief.md`) | Core expectations from `client-brief.md` are covered (6 study rooms + 2 labs, hours, durations, overlap prevention, desk day view, end-early, cancel). Daily 240-min quota, staff exemptions, and start-minute cancellation were assumptions needing confirmation; CR-02/CR-03 changes also benefit from client validation. How the student is notified on lab approval/rejection could be defined more clearly. | Client confirmed Q-01…Q-04 and Q-06 on 17 Dec 2026 (issue #32, PR #35). Email/push notifications remain deferred post-MVP (issue #32); status is currently visible in `GET /api/reservations/mine`. |
| V-7 | Are the assumptions A-01…A-05 acceptable or must they be confirmed first? | Generally reasonable, but business-rule assumptions need client confirmation: A-01 (timezone & midnight rule), A-02 (cancel until start), A-03 (staff exemptions), A-04 (240-min quota), A-05 (auto-lapse after start). | A-02…A-05 confirmed by client on 17 Dec 2026 (issue #32, Q-01…Q-04); A-01 remains partly confirmed (local time in brief). |

## Self-check done by the team before the review (10 Dec 2026)
- Every SR has at least one automated test (traceability matrix) except NFR-06 (usability, needs people).
- One gap found by code reading: the requirements do not say what happens with an inactive room (DEF-04 →
  member kit M-3).
