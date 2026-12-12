# Nook – Software Requirements Specification

| | |
|---|---|
| Product | Nook – study room and computer-lab reservation |
| Course topic | Topic 1: Study Room and Laboratory Reservation |
| Document version | 1.2 (baseline 1.0 + CR-01 + CR-02, see §11) |
| Owner | Requirements keeper (Umut Türk); every member edits through pull requests |
| Structure | Educational adaptation of the Chapter 4 (Sommerville) SRS outline; ISO/IEC/IEEE 29148 used as a reference for requirement quality, not as a compliance claim |

---

## 1. Introduction

### 1.1 Purpose
This document states what Nook must do and how well, so that the team, the simulated client and the
instructor share one definition of the product. Every requirement has an ID that appears in tests,
commits and the traceability matrix (`traceability.md`).

### 1.2 Product in one paragraph
A faculty library has six group study rooms and two computer labs. Today rooms are booked on a paper
sheet at the front desk that only the desk can see; groups turn up for the same room and rooms sit empty
because nobody cancels. Nook lets students see free slots and book, cancel or end a booking from the
browser, and gives the desk one screen for the day, maintenance blocks and lab approvals.

### 1.3 Definitions (glossary)

| Term | Meaning in this document |
|---|---|
| Room | A bookable space: `STUDY_ROOM` (group room) or `COMPUTER_LAB` |
| Slot / step | A 30-minute interval of the day grid, e.g. 10:00–10:30 |
| Booking / reservation | One room held by one user for an interval `[start, end)` |
| Holds the room | Status `ACTIVE` or `PENDING_APPROVAL`; such a booking blocks the interval for others |
| Half-open interval | `[start, end)`: 10:00–11:00 and 11:00–12:00 touch but do not overlap |
| Opening hours | 08:00–22:00, library local time (Europe/Istanbul) |
| Horizon | How far ahead a booking may start: 14 calendar days |
| Block | Staff closes a room for an interval (cleaning, event). Not a booking |
| Desk staff | Users with role `STAFF`; act for the library administrator during the day |
| End now | Shortening a booking that has started, so the rest of the interval is free |
| Daily quota | (CR-01) Maximum minutes one student may hold on one calendar day |
| MVP | The smallest useful loop: see free slot → book → cancel → desk sees the day |

### 1.4 References
- Course guide *Software Engineering Semester Project 2026 Fall* (§3 requirements, §13 Topic 1)
- Team proposal *Nook – booking a study room without walking the corridors* (v. Nov 2026)
- Client brief: `client-brief.md`; elicitation records: `elicitation.md`; open questions: `open-questions.md`

---

## 2. Scope and system boundary

**Inside the boundary (MVP):** availability grid, booking with rule checks, cancellation, end now,
desk day view, maintenance blocks, sign-in with two roles. After CR-01/CR-02: daily quota and lab approval.

**Interfaces:** one REST/JSON API over HTTP (`/api/**`), a static web page served by the same
application, health and info endpoints (`/actuator/health`, `/actuator/info`). No other system calls Nook
and Nook calls no external system.

**Deferred (could be added if time allows):** recurring weekly bookings; e-mail/calendar reminders;
a no-show penalty.

**Out of scope:** university single sign-on, real calendar sync, door locks/card readers, any real
personal data. All users and bookings are synthetic.

```mermaid
flowchart LR
  S[Student] -->|browser| UI[Nook web page]
  D[Desk staff] -->|browser| UI
  UI -->|HTTPS JSON /api| API[Nook application]
  API --> DB[(PostgreSQL)]
  subgraph boundary [Nook system boundary]
    UI
    API
    DB
  end
  A[Library administrator] -. sets rules via configuration .-> API
  C[Cleaning / lab staff] -. affected by blocks .-> D
```

---

## 3. Stakeholders

| Stakeholder | Role towards the system | Goals | Conflicts | Decision authority |
|---|---|---|---|---|
| Library administrator (simulated client) | Owner of the rules; does not use the system daily | No double bookings, fair share in exam weeks, fewer desk questions | Wants long bookings and far-ahead bookings limited; students want the opposite | Opening hours, limits, room list, approval policy |
| Student | Main user (books rooms) | Find a free room fast; cancel without hassle | Wants long and early bookings | None; feedback shapes the flow |
| Front-desk staff | Operator (uses it all day) | See today at a glance; act on someone's behalf | Needs override powers the administrator may want to restrict | Desk procedures only |
| Lab assistant / cleaning staff | Affected, not a user | Rooms empty at maintenance times | Students booking until closing time | None; represented by the administrator |
| Instructor | Independent reviewer | Verifiable, testable requirements | — | Approves scope and change challenges |

Contact arrangement: weekly 20-minute session with the role-played administrator, logged in
`../process/meetings.md`; unresolved questions go to `open-questions.md` with the working assumption.

---

## 4. Requirement attributes and classification

Every requirement records: **ID, statement, classification, source, rationale, priority, dependencies,
status, version, verification**. Statements use *shall* for mandatory behaviour.

Two independent classification dimensions are used:
- **Level:** `U` = user requirement (stakeholder language) · `S` = system requirement (precise, testable)
- **Nature:** `F` = functional · `NF` = non-functional · additionally `D` = domain-derived (source: library rules)
  and `O` = organisational/development requirement (not user-visible)

Priority: **M** must (MVP) · **S** should · **C** could. Status: *proposed · approved · implemented · verified · changed*.

---

## 5. User requirements

| ID | Statement | Class | Source | Rationale | Prio | Depends | Status | Ver | Verification |
|---|---|---|---|---|---|---|---|---|---|
| UR-01 | A student shall be able to see which rooms are free on a chosen day, in 30-minute steps. | U, F | Proposal C-01; client brief | Ends door-to-door searching | M | — | verified | 1.0 | AS-1, AvailabilityApiIT |
| UR-02 | A student shall be able to book a free room for an interval that follows the library rules. | U, F, D | Client brief; proposal §4 | Core value | M | UR-01 | verified | 1.0 | AS-1, AS-2 |
| UR-03 | A student shall be able to cancel their booking before it starts and to end it early once it has started. | U, F | Proposal scenario; open question Q-01 | Rooms sitting empty after early departure | M | UR-02 | verified | 1.0 | ReservationLifecycleApiIT |
| UR-04 | A student shall be able to see a list of their own bookings and their status. | U, F | Client brief | Fewer desk questions | M | UR-02 | verified | 1.0 | ReservationApiIT |
| UR-05 | Desk staff shall be able to see all bookings and blocks of a day on one screen. | U, F | Client brief ("one screen for today") | Desk answers the same question 40 times | M | UR-02 | verified | 1.0 | AdminApiIT, AS-3 |
| UR-06 | Desk staff shall be able to cancel or end a booking on someone's behalf and block a room for maintenance. | U, F, D | Stakeholder table (desk, cleaning staff) | Operational control | M | UR-05 | verified | 1.0 | AdminApiIT, AS-3 |
| UR-07 | The library shall be able to limit how many hours one student holds on one day. | U, F | **CR-01** (instructor change challenge) | Fair share during exam weeks | M | UR-02 | verified | 1.1 | QuotaApiIT |
| UR-08 | Desk staff shall confirm student bookings of computer labs before they become final. | U, F | **CR-02** (instructor change challenge) | Labs are scarce and supervised | M | UR-02, UR-05 | verified | 1.2 | LabApprovalApiIT |
| OR-01 | Every change shall be reviewed by a member other than its author and pass CI before it reaches `main`. | U, O | Course guide §6 | Quality and shared ownership | M | — | approved | 1.0 | Branch protection, PR history |
| OR-02 | Core business rules shall be developed test-first (Red–Green–Refactor) and covered ≥ 80 % by lines. | U, O | Course guide §7 | Evidence of TDD | M | — | verified | 1.0 | `../testing/tdd-cycles.md`, JaCoCo gate |

---

## 6. System requirements

Business rules (BR) are the domain rules behind the system requirements; tests name both.

| ID | Statement | Class | Source / BR | Prio | Depends | Status | Ver | Verification |
|---|---|---|---|---|---|---|---|---|
| SR-01 | `GET /api/availability?date=D` shall return every active room with 28 steps from 08:00 to 22:00 for day D. | S, F | UR-01 | M | — | verified | 1.0 | AvailabilityApiIT |
| SR-02 | Each step shall have exactly one state with precedence BLOCKED > BOOKED > PAST > FREE; a step is BOOKED if any booking that holds the room overlaps it. | S, F | UR-01 | M | SR-01 | verified | 1.0 | AvailabilityStateTest |
| SR-03 | The system shall reject a booking whose interval overlaps a booking that holds the same room or a block of that room (409 `ROOM_NOT_AVAILABLE`), and shall leave existing bookings unchanged. Touching intervals do not overlap. | S, F, D | BR-01, proposal C-02 | M | SR-10 | verified | 1.0 | TimeSlotTest, ReservationApiIT, AS-2 |
| SR-04 | A booking shall start and end on the same day between 08:00 and 22:00 inclusive of both bounds (422 `OUTSIDE_OPENING_HOURS`); end before or equal to start is 422 `INVALID_INTERVAL`. | S, F, D | BR-02 | M | — | verified | 1.0 | BookingPolicyOpeningHoursTest |
| SR-05 | A booking shall last at least 30 and at most 180 minutes (422 `INVALID_DURATION`). | S, F, D | BR-03 | M | SR-06 | verified | 1.0 | BookingPolicyDurationTest |
| SR-06 | Start and end shall lie on the 30-minute grid with zero seconds (422 `NOT_ON_GRID`). | S, F | BR-04 | M | — | verified | 1.0 | BookingPolicyDurationTest |
| SR-07 | A booking shall not start before the current time; starting exactly now is allowed (422 `IN_THE_PAST`). | S, F | BR-05 | M | — | verified | 1.0 | BookingPolicyTimingTest |
| SR-08 | A booking shall start no later than 14 calendar days after today (422 `BEYOND_BOOKING_HORIZON`). | S, F, D | BR-06 | M | — | verified | 1.0 | BookingPolicyTimingTest |
| SR-09 | When several requests for the same room and an overlapping interval arrive at the same time, exactly one shall be stored and all others shall receive `ROOM_NOT_AVAILABLE`. | S, F | BR-08 | M | SR-03 | verified | 1.0 | ConcurrentBookingIT, PostgresPersistenceIT, FI-01 |
| SR-10 | An accepted request shall be stored and answered with 201, a `Location` header and the booking. *Revised by CR-02:* the status is `ACTIVE`, except for a student's booking of a `COMPUTER_LAB`, which is `PENDING_APPROVAL`. | S, F | UR-02 | M | SR-03..SR-08, SR-16 | changed | 1.2 | ReservationApiIT, ReservationApprovalTest |
| SR-11 | The owner or desk staff shall be able to cancel a booking that holds the room up to and including its start minute; others get 403 `NOT_ALLOWED`, later attempts 422 `ALREADY_STARTED`, non-holding bookings 422 `INVALID_STATE`. | S, F | BR-07, UR-03 | M | SR-10 | changed | 1.2 | ReservationCancelTest, ReservationLifecycleApiIT |
| SR-12 | The owner or desk staff shall be able to end an `ACTIVE` booking while `start < now < end`; its end becomes *now*, status `ENDED_EARLY`, and the rest of the interval is free. Otherwise 422 `NOT_IN_PROGRESS` / `INVALID_STATE`. | S, F | BR-09, UR-03 | M | SR-10 | verified | 1.0 | ReservationEndNowTest, ReservationLifecycleApiIT |
| SR-13 | `GET /api/admin/day?date=D` shall return every booking of day D in any status, with owner, plus the blocks of that day. | S, F | UR-05 | M | — | verified | 1.0 | AdminApiIT |
| SR-14 | Desk staff shall be able to create a block with a reason for a valid on-grid interval inside opening hours with no maximum length, not in the past, not overlapping bookings that hold the room or other blocks, and to delete a block. | S, F, D | UR-06 | M | SR-03 | verified | 1.0 | AdminApiIT, BookingPolicyBlockRulesTest |
| SR-15 | Every `/api/**` endpoint shall require sign-in (401); every `/api/admin/**` endpoint shall require role STAFF (403). | S, F | UR-05, UR-06 | M | — | verified | 1.0 | SecurityNfrIT |
| SR-16 | *(CR-01)* A request by a student shall be rejected with 422 `QUOTA_EXCEEDED` when the minutes of the student's bookings that hold a room and start on the same calendar day plus the requested minutes exceed 240. Staff are exempt; cancelled and rejected bookings do not count. | S, F, D | BR-10, CR-01 | M | SR-10 | verified | 1.1 | BookingPolicyQuotaTest, QuotaApiIT, FI-02 |
| SR-17 | *(CR-02)* A student's booking of a `COMPUTER_LAB` shall be stored as `PENDING_APPROVAL`, shall hold the slot and shall count towards the quota. | S, F | BR-11, CR-02 | M | SR-10, SR-16 | verified | 1.2 | ReservationApprovalTest, LabApprovalApiIT |
| SR-18 | *(CR-02)* Desk staff shall be able to approve (→ `ACTIVE`) or reject (→ `REJECTED`, slot free) a pending booking before its start; the decision and decider are stored. Students get 403; late decisions 422 `ALREADY_STARTED`. | S, F | BR-11, CR-02 | M | SR-17 | verified | 1.2 | ReservationApprovalTest, LabApprovalApiIT |
| SR-19 | *(CR-02)* `GET /api/admin/pending` shall list pending bookings that have not started, oldest request first; the owner may withdraw a pending booking (SR-11). | S, F | CR-02 | M | SR-17 | verified | 1.2 | LabApprovalApiIT |

### 6.1 Form-based specifications

**F-1 Book a room** (SR-03..SR-10, SR-16, SR-17)

| Field | Content |
|---|---|
| Function | Book a room |
| Description | Creates a booking for the signed-in user if every rule holds |
| Inputs | `roomCode`, `start`, `end` (ISO local date-time, library time zone); credentials |
| Source | Student or desk staff via the web page or API |
| Outputs | 201 + booking (`id, roomCode, owner, start, end, status`) or a problem response with `code` |
| Action | 1. authenticate · 2. lock the room row · 3. check interval, opening hours, grid, duration · 4. check not in the past and within the horizon · 5. student only: check the daily quota · 6. check no overlap with bookings that hold the room or blocks · 7. store with status per SR-10 |
| Requires | Room exists; user exists |
| Pre-condition | The interval is free for this room |
| Post-condition | Exactly one new booking holds the interval; nothing else changed |
| Side effects | Log line `booking created id=… room=… owner=…`; slot shows BOOKED in the grid |
| Errors | 400 malformed body · 401 not signed in · 404 unknown room · 409 `ROOM_NOT_AVAILABLE` · 422 `INVALID_INTERVAL`, `OUTSIDE_OPENING_HOURS`, `NOT_ON_GRID`, `INVALID_DURATION`, `IN_THE_PAST`, `BEYOND_BOOKING_HORIZON`, `QUOTA_EXCEEDED` |

**F-2 Cancel a booking** (SR-11)

| Field | Content |
|---|---|
| Function | Cancel a booking |
| Inputs | Booking `id`; credentials of the actor |
| Outputs | 200 + booking with `status=CANCELLED`, `closedBy`, `closedAt`, or a problem response |
| Action | Load booking → booking must hold the room → actor must be owner or STAFF → `now ≤ start` → set CANCELLED, closedBy, closedAt |
| Pre-condition | Booking status `ACTIVE` or `PENDING_APPROVAL` |
| Post-condition | The interval is free; quota minutes are given back |
| Errors | 403 `NOT_ALLOWED` · 404 · 409 `CONCURRENT_UPDATE` (optimistic lock) · 422 `ALREADY_STARTED`, `INVALID_STATE` |

**F-3 Decide a lab booking** (SR-18, CR-02)

| Field | Content |
|---|---|
| Function | Approve or reject a pending computer-lab booking |
| Inputs | Booking `id`; decision (`approve`/`reject`); STAFF credentials |
| Outputs | 200 + booking with new status and `decidedBy` |
| Action | Booking must be `PENDING_APPROVAL` → actor must be STAFF → `now ≤ start` → set status, decidedBy, decidedAt |
| Post-condition | Approve: `ACTIVE` (still holds the slot). Reject: `REJECTED`, slot free, quota minutes given back |
| Errors | 403 (student) · 404 · 422 `INVALID_STATE`, `ALREADY_STARTED` |

### 6.2 Decision table – outcome of a booking request (F-1)

Conditions are evaluated top to bottom; "–" means *not evaluated / irrelevant*.

| Rule | R1 | R2 | R3 | R4 | R5 | R6 | R7 | R8 |
|---|---|---|---|---|---|---|---|---|
| C1 Signed in with valid credentials | N | Y | Y | Y | Y | Y | Y | Y |
| C2 Room exists | – | N | Y | Y | Y | Y | Y | Y |
| C3 Interval, hours, grid, duration valid (SR-04..06) | – | – | N | Y | Y | Y | Y | Y |
| C4 Not in past, within horizon (SR-07, 08) | – | – | – | N | Y | Y | Y | Y |
| C5 Requester is a student over the daily quota (SR-16) | – | – | – | – | Y | N | N | N |
| C6 Overlaps a holding booking or a block (SR-03) | – | – | – | – | – | Y | N | N |
| C7 Student booking a COMPUTER_LAB (SR-17) | – | – | – | – | – | – | Y | N |
| **Outcome** | 401 | 404 | 422 rule code | 422 `IN_THE_PAST` / `BEYOND_BOOKING_HORIZON` | 422 `QUOTA_EXCEEDED` | 409 `ROOM_NOT_AVAILABLE` | 201 `PENDING_APPROVAL` | 201 `ACTIVE` |

Verification: R1 ReservationApiIT.anonymous… · R2 unknownRoomReturns404 · R3 ruleViolationReturns422WithCode ·
R4 BookingPolicyTimingTest · R5 QuotaApiIT · R6 ReservationApiIT.overlapping… · R7 LabApprovalApiIT · R8 studentBooksAFreeRoom.

---

## 7. Non-functional requirements (measurable)

| ID | Statement (measure · threshold · conditions) | Class | Prio | Status | Verification & last result |
|---|---|---|---|---|---|
| NFR-01 Performance | With 200 bookings stored, 100 consecutive `GET /api/availability` requests by a signed-in student (after 10 warm-up requests) shall have a **95th-percentile response time below 1000 ms**, measured in the test environment (application + PostgreSQL in Docker on the CI runner) and in the build (embedded H2). | S, NF | S | verified (build) / CI pending first run | PerformanceNfrAcceptanceIT; build run on 10 Dec 2026: p50 123 ms, **p95 138 ms**, max 145 ms (`../../evidence/nfr/`) |
| NFR-02 Integrity under concurrency | Of 8 simultaneous requests for the same room and interval, **exactly 1** shall be stored, in 5 of 5 repetitions on H2 and on PostgreSQL 17. | S, NF | M | verified (H2) / PostgreSQL in CI | ConcurrentBookingIT (5/5), PostgresPersistenceIT; sensitivity shown by FI-01 |
| NFR-03 Security | **100 %** of registered `/api` endpoints answer 401 to anonymous requests; **100 %** of `/api/admin` endpoints answer 403 to students; **100 %** of stored passwords are bcrypt hashes. The endpoint list is discovered at runtime. | S, NF | M | verified | SecurityNfrIT: 12/12 endpoints 401, 6/6 admin endpoints 403 (after CR-02) |
| NFR-04 Deployability and recovery | From `tools/deploy.sh <image>` to `/actuator/health = UP` in **≤ 90 s** in the test environment; a deployment that fails its health check shall be **rolled back automatically** to the previous image within a further 90 s, keeping the data. | S, NF | M | implemented; measured in CI | `deploy-test` job summary; `rollback-drill` workflow |
| NFR-05 Maintainability | Line coverage of the core packages (`domain`, `service`) **≥ 80 %**; the build fails below it. | S, NF, O | M | verified | JaCoCo gate; 10 Dec 2026: domain 98 %, service 99 % |
| NFR-06 Usability | 3 participants who have not seen Nook (other students), each given only the task card in `../testing/usability-test.md`, shall complete "book a 2-hour room tomorrow afternoon, then cancel it" in **≤ 2 minutes** with **≤ 1 error**. | U, NF | S | **not yet measured** – requires real participants; template ready | `../testing/usability-test.md` (to be filled by the team) |

---

## 8. Interfaces

| Interface | Method and path | Who | Notes |
|---|---|---|---|
| Rooms | `GET /api/rooms` | signed in | list |
| Availability | `GET /api/availability?date=YYYY-MM-DD` | signed in | SR-01, SR-02 |
| Book | `POST /api/reservations` | signed in | F-1 |
| My bookings | `GET /api/reservations/mine` | signed in | UR-04 |
| Cancel / end now | `POST /api/reservations/{id}/cancel` · `/end-now` | owner or staff | F-2, SR-12 |
| Day overview | `GET /api/admin/day?date=` | staff | SR-13 |
| Blocks | `POST /api/admin/blocks` · `DELETE /api/admin/blocks/{id}` | staff | SR-14 |
| Lab approvals | `GET /api/admin/pending` · `POST /api/admin/reservations/{id}/approve` · `/reject` | staff | SR-18, SR-19 |
| Operations | `GET /actuator/health`, `/actuator/health/readiness`, `/actuator/info` | public | NFR-04 |

Errors use RFC 9457 problem details with a stable `code` property (see §6.2).

---

## 9. System models

The UML models live in `../design/uml.md` (use case, class, two sequence diagrams incl. a failure path,
reservation state machine) and the architecture in `../design/architecture.md`.

---

## 10. Assumptions and constraints

| ID | Assumption | Why we need it | Status |
|---|---|---|---|
| A-01 | All times are library local time (Europe/Istanbul); no booking crosses midnight. | Opening hours are local | confirmed by client brief |
| A-02 | Cancelling is allowed up to and **including** the start minute; after that only "end now". | Proposal left "cancel vs. end early" open | working assumption → Q-01 |
| A-03 | Staff bookings are not limited by the quota and labs booked by staff need no approval. | Staff book for events and on behalf of others | working assumption → Q-03 |
| A-04 | Quota = 240 min per student per calendar day, counted on bookings that hold a room. | CR-01 gives no number | working assumption → Q-02 |
| A-05 | A pending lab request that nobody decides before its start simply lapses (cannot be approved). | Avoids surprise confirmations | working assumption → Q-04 |
| C-01 | Synthetic data only; demo password `nook-demo` for every account. | Course rule: no personal data | constraint |

---

## 11. Change history

| Version | Date | Change | Affected requirements |
|---|---|---|---|
| 1.0 | 10 Dec 2026 | First baseline from client brief, proposal and course guide | UR-01..06, SR-01..15, NFR-01..06 |
| 1.1 | 10 Dec 2026 | CR-01 daily quota | new UR-07, SR-16; SR-10 depends on SR-16 |
| 1.2 | 10 Dec 2026 | CR-02 approval for computer labs | new UR-08, SR-17..19; **changed SR-10, SR-11** |

Details, impact and decisions: `change-log.md`.
