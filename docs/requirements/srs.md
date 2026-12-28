# Nook – Software Requirements Specification

| | |
|---|---|
| Product | Nook – study room and computer-lab reservation |
| Course topic | Topic 1: Study Room and Laboratory Reservation |
| Document version | 1.7 (baseline 1.0 + CR-01 + CR-02 + CR-03 + CR-04 and independent review 1, CR-05, CR-07, CR-08, CR-09, NOOK-28 client confirmations, AI pre-check and review 2 fixes, CR-10; see §11) |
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
| Holds the room | Status `ACTIVE`, or `PENDING_APPROVAL` while now ≤ start (SR-22); such a booking blocks the interval for others |
| Half-open interval | `[start, end)`: 10:00–11:00 and 11:00–12:00 touch but do not overlap |
| Opening hours | 08:00–22:00, library local time (Europe/Istanbul) |
| Horizon | How far ahead a booking may start: the start **date** may be at most today + 14 (on 10 Dec any start on 24 Dec is allowed, 25 Dec is not) |
| Active / closed room | A room is *active* (bookable) unless the desk closed it, e.g. for renovation. Not to be confused with the booking status `ACTIVE` |
| PAST (grid state) | A grid step whose start is before now; the step in progress therefore shows PAST |
| Lapsed request | (CR-04) A pending lab request whose start has passed without a decision; it no longer holds the room |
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

**Room inventory (domain data, seed migration V2):** study rooms A-1 (6 seats), A-2 (6), A-3 (4), B-1 (8),
B-2 (6), B-3 (4); computer labs LAB-1 (20), LAB-2 (16).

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
  UI -->|HTTP JSON /api| API[Nook application]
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
| UR-09 | A student shall be able to say how many people come, and a room that is too small shall be refused. | U, F | CR-03 (team, member kit M-1) | Groups arriving at a 4-seat room with 6 people | S | UR-02 | verified | 1.3 | CapacityApiIT |
| UR-10 | Desk staff shall record why they cancelled someone else's booking. | U, F | CR-03 (team, M-2) | Students ask the desk why their booking disappeared | S | UR-06 | verified | 1.3 | ReservationCancelReasonTest |
| UR-11 | A student shall not hold rooms in two places at the same time. | U, F, D | CR-03 (team, M-4); client goal 2 (fair share) | Prevents one person blocking two rooms | S | UR-02 | verified | 1.3 | OwnOverlapApiIT |
| OR-01 | Every change shall be reviewed by a member other than its author and pass CI before it reaches `main`. | U, O | Course guide §6 | Quality and shared ownership | M | — | approved | 1.0 | Branch protection, PR history |
| OR-02 | Core business rules shall be developed test-first (Red–Green–Refactor); the coverage threshold is NFR-05. | U, O | Course guide §7 | Evidence of TDD | M | NFR-05 | verified | 1.3 | `../testing/tdd-cycles.md` |

---

## 6. System requirements

Business rules (BR) are the domain rules behind the system requirements; tests name both.

### 6.0 Business rules

| BR | Rule | Source |
|---|---|---|
| BR-01 | Two bookings of the same room must not overlap; touching intervals are allowed | brief goal 1; proposal |
| BR-02 | Bookings lie inside opening hours 08:00–22:00 on one day | brief rules table |
| BR-03 | A booking lasts 30 min to 3 h | brief rules table |
| BR-04 | Times lie on the 30-minute grid | proposal (grid UI) |
| BR-05 | No bookings in the past | proposal; common sense |
| BR-06 | At most two weeks ahead | brief rules table |
| BR-07 | The owner or the desk may cancel, before the start | brief rules table |
| BR-08 | Of simultaneous requests for one slot exactly one wins | proposal scenario |
| BR-09 | A group leaving early frees the rest of the slot | brief goal 4 |
| BR-10 | Fair share: at most 4 h per student per day | CR-01 (value: assumption A-04) |
| BR-11 | Labs need desk approval for students | CR-02; brief goal 5 |
| BR-12 | A group must fit the room | CR-03 |
| BR-13 | A closed room cannot be booked | DEF-04 |
| BR-14 | One student, one place at a time | CR-03 |

| ID | Statement | Class | Source / BR | Prio | Depends | Status | Ver | Verification |
|---|---|---|---|---|---|---|---|---|
| SR-01 | `GET /api/availability?date=D` shall return every active room with 28 steps from 08:00 to 22:00 for day D. | S, F | UR-01 | M | — | verified | 1.0 | AvailabilityApiIT |
| SR-02 | Each step shall have exactly one state with precedence BLOCKED > BOOKED > PAST > FREE; a step is BOOKED if any booking that holds the room overlaps it. | S, F | UR-01 | M | SR-01 | verified | 1.0 | AvailabilityStateTest |
| SR-03 | The system shall reject a booking whose interval overlaps a booking that holds the same room or a block of that room (409 `ROOM_NOT_AVAILABLE`), and shall leave existing bookings unchanged. Touching intervals do not overlap. | S, F, D | BR-01, proposal C-02 | M | SR-22 | verified | 1.0 | TimeSlotTest, ReservationApiIT, AS-2 |
| SR-04 | A booking shall have start ≥ 08:00 and end ≤ 22:00 on the same date: 21:30–22:00 is accepted, 21:30–22:30 or one ending 00:00 the next day is 422 `OUTSIDE_OPENING_HOURS`; end ≤ start is 422 `INVALID_INTERVAL`. | S, F, D | BR-02 | M | — | verified | 1.0 | BookingPolicyOpeningHoursTest |
| SR-05 | A booking shall last at least 30 and at most 180 minutes (422 `INVALID_DURATION`). | S, F, D | BR-03 | M | SR-06 | verified | 1.0 | BookingPolicyDurationTest |
| SR-06 | Start and end shall lie on the 30-minute grid with zero seconds (422 `NOT_ON_GRID`). | S, F | BR-04 | M | — | verified | 1.0 | BookingPolicyDurationTest |
| SR-07 | A booking shall not start before the current time; starting exactly now is allowed (422 `IN_THE_PAST`). | S, F | BR-05 | M | — | verified | 1.0 | BookingPolicyTimingTest |
| SR-08 | The start **date** of a booking shall be at most today + 14 (any time on that day is allowed); later dates are 422 `BEYOND_BOOKING_HORIZON`. | S, F, D | BR-06 | M | — | verified | 1.0 | BookingPolicyTimingTest |
| SR-09 | When several requests for the same room and an overlapping interval arrive at the same time, exactly one shall be stored and all others shall receive 409 `ROOM_NOT_AVAILABLE`. Rules about one person (SR-16, SR-24) shall also hold when that person's requests for different rooms arrive at the same time. | S, F | BR-08 | M | SR-03 | verified | 1.0 | ConcurrentBookingIT, PostgresPersistenceIT, FI-01 |
| SR-10 | An accepted request shall be stored and answered with 201, a `Location` header (`/api/reservations/{id}`) and the booking. *Revised by CR-02:* the status is `ACTIVE`, except for a student's booking of a `COMPUTER_LAB`, which is `PENDING_APPROVAL`. | S, F | UR-02 | M | SR-03..SR-08, SR-16 | changed | 1.7 | ReservationApiIT, ReservationApprovalTest |
| SR-11 | The owner or desk staff shall be able to cancel a booking that holds the room while now ≤ start (compared to the second: at 14:00:00 allowed, 14:00:01 refused). Errors in this order: non-holding booking 422 `INVALID_STATE`, other user 403 `NOT_ALLOWED`, after start 422 `ALREADY_STARTED`, staff without reason 422 `REASON_REQUIRED` (SR-21). | S, F | BR-07, UR-03 | M | SR-10 | verified (confirmed, Q-01) | 1.3 | ReservationCancelTest, ReservationLifecycleApiIT |
| SR-12 | The owner or desk staff shall be able to end an `ACTIVE` booking while `start < now < end`; its end becomes *now*, status `ENDED_EARLY`, and the rest of the interval is free. Errors in this order: not ACTIVE 422 `INVALID_STATE`, other user 403 `NOT_ALLOWED`, outside the interval 422 `NOT_IN_PROGRESS`, staff without reason on someone else's booking 422 `REASON_REQUIRED` (SR-30). | S, F | BR-09, UR-03 | M | SR-10 | verified | 1.7 | ReservationEndNowTest, ReservationLifecycleApiIT, EndNowReasonApiIT |
| SR-13 | `GET /api/admin/day?date=D` shall return every booking of day D in any status, with owner, plus the blocks of that day. | S, F | UR-05 | M | — | verified | 1.0 | AdminApiIT |
| SR-14 | Desk staff shall be able to create a block with a reason (1–200 characters) for an interval that satisfies SR-04 and SR-06 with no maximum length; errors: 422 as SR-04/06, 422 `IN_THE_PAST`, 422 `BEYOND_BOOKING_HORIZON` (SR-28), 409 `ROOM_NOT_AVAILABLE` if it overlaps a booking that holds the room or another block, 400 without/blank/over-200-char reason (Bean Validation; differs from 422 `REASON_REQUIRED` in SR-21/SR-29). Staff can delete a block before it starts (204, SR-27). | S, F, D | UR-06 | M | SR-03 | verified | 1.6 | AdminApiIT, BookingPolicyBlockRulesTest |
| SR-15 | Every `/api/**` endpoint shall require sign-in (401); every `/api/admin/**` endpoint shall require role STAFF (403). | S, F | UR-05, UR-06 | M | — | verified | 1.0 | SecurityNfrIT |
| SR-16 | *(CR-01, revised by CR-04)* A request by a student shall be rejected with 422 `QUOTA_EXCEEDED` when the minutes of the student's bookings that start on the same calendar day and either hold a room or were ended early (counted up to their shortened end) plus the requested minutes exceed 240. Staff are exempt; cancelled, rejected and lapsed bookings do not count. Must hold under concurrent requests (SR-09). | S, F, D | BR-10, CR-01, CR-04 | M | SR-10 | verified (confirmed, Q-02/Q-03) | 1.3 | BookingPolicyQuotaTest, QuotaApiIT, ConcurrentQuotaIT, FI-02 |
| SR-17 | *(CR-02)* A student's booking of a `COMPUTER_LAB` shall be stored as `PENDING_APPROVAL`, shall hold the slot and shall count towards the quota (until it lapses, SR-22). | S, F | BR-11, CR-02 | M | SR-10, SR-16 | verified (confirmed, Q-03) | 1.3 | ReservationApprovalTest, LabApprovalApiIT |
| SR-18 | *(CR-02, revised by CR-09)* Desk staff shall be able to approve (→ `ACTIVE`) or reject (→ `REJECTED`, mandatory 1–200 char reason per SR-29, slot free) a pending booking while now ≤ start (to the second); the decision and decider are stored. Students get 403; later decisions 422 `ALREADY_STARTED`; missing/invalid rejection reason 422 `REASON_REQUIRED` (SR-29). | S, F | BR-11, CR-02, CR-09 | M | SR-17 | verified | 1.7 | ReservationApprovalTest, ReservationRejectTest, LabApprovalApiIT |
| SR-19 | *(CR-02)* `GET /api/admin/pending` shall list pending bookings with now ≤ start, oldest request first; the owner may withdraw a pending booking (SR-11). | S, F | CR-02 | M | SR-17 | verified | 1.3 | LabApprovalApiIT |
| SR-20 | *(CR-03)* A booking request may carry `groupSize` (default 1). A value below 1 is 422 `INVALID_GROUP_SIZE`; a value above the room's capacity is 422 `OVER_CAPACITY` (capacity itself is accepted). | S, F, D | BR-12, UR-09 | S | SR-10 | verified | 1.3 | BookingPolicyCapacityTest, CapacityApiIT |
| SR-21 | *(CR-03)* Desk staff cancelling a booking they do not own shall give a reason of 1–200 characters, stored and shown with the booking; otherwise 422 `REASON_REQUIRED` and the booking is unchanged. Owners need no reason. | S, F | UR-10 | S | SR-11 | verified | 1.3 | ReservationCancelReasonTest, ReservationLifecycleApiIT |
| SR-22 | *(CR-04)* A pending booking holds the room only while now ≤ start; afterwards it has lapsed: it no longer blocks the room, counts towards no quota and can no longer be decided. | S, F | A-05, CR-04, review 1 #1, UR-08 | M | SR-17 | verified (confirmed, Q-04) | 1.7 | ReservationApprovalTest, LabApprovalApiIT |
| SR-23 | A booking for a closed (inactive) room shall be rejected with 409 `ROOM_NOT_AVAILABLE` ("Room … is closed"), even if the client knows the room code. | S, F | BR-13, DEF-04, UR-02 | M | SR-03 | verified | 1.7 | BookingPolicyRoomOpenTest, InactiveRoomApiIT |
| SR-24 | *(CR-03)* A student's request that overlaps another booking of the same student that holds a room, in any room, shall be rejected with 422 `OVERLAPS_OWN_BOOKING` (checked after SR-03, so a taken room still answers 409). Touching intervals are allowed; staff are exempt. | S, F, D | BR-14, UR-11 | S | SR-03 | verified | 1.3 | OwnOverlapApiIT |
| SR-25 | *(CR-05)* A student who already has 2 lab requests in `PENDING_APPROVAL` that still hold a room (not lapsed, SR-22) shall get 422 `TOO_MANY_PENDING` for a third `COMPUTER_LAB` request, and nothing is stored (checked after SR-24). Rejected, approved and lapsed requests do not count; study rooms and staff are not limited. | S, F | BR-11, UR-08 | S | SR-17, SR-22 | verified | 1.5 | PendingLimitApiIT |
| SR-27 | *(CR-07)* Desk staff shall be able to delete a maintenance block only while now ≤ start (at the exact start time, e.g. 10:00:00 for a 10:00 block, deletion is allowed); once `now > start`, deletion shall be rejected with 422 `ALREADY_STARTED` and the block remains unchanged. Students get 403 (SR-15); an unknown block returns 404. | S, F | UR-06 | S | SR-14 | verified | 1.6 | BlockDeleteApiIT |
| SR-28 | *(CR-08)* The start **date** of a maintenance block shall be at most today + 14, as for bookings (SR-08); later dates are 422 `BEYOND_BOOKING_HORIZON` and no block is stored. | S, F | UR-06, BR-06 | S | SR-14 | verified | 1.4 | BlockHorizonApiIT |
| SR-29 | *(CR-09, K-7)* When staff rejects a reservation, a non-blank rejection reason of 1 to 200 characters (after trimming) shall be required; missing, blank, or >200-character reasons shall return HTTP 422 with `REASON_REQUIRED` and keep the reservation in `PENDING_APPROVAL`, while valid reasons set status to `REJECTED` and store `rejection_reason` (`VARCHAR(200)`). Approving a reservation does not require a reason. | S, F | BR-11, UR-08, CR-09 | M | SR-22 | verified | 1.7 | `ReservationRejectTest`, `ReservationApprovalTest`, `LabApprovalApiIT` |
| SR-30 | *(CR-10, NOOK-37)* Desk staff ending an `ACTIVE` booking they do not own early (`end-now`) shall give a non-blank reason of 1–200 characters (after trimming), stored in `closedReason`; otherwise 422 `REASON_REQUIRED` and the booking remains unchanged. Owners may end their own booking without a reason. | S, F | UR-06, CR-10 | S | SR-12 | verified | 1.7 | EndNowReasonApiIT, ReservationEndNowTest |
### 6.1 Form-based specifications

**F-1 Book a room** (SR-03..SR-10, SR-16, SR-17)

| Field | Content |
|---|---|
| Function | Book a room |
| Description | Creates a booking for the signed-in user if every rule holds |
| Inputs | `roomCode`, `start`, `end` (ISO local date-time, library time zone), optional `groupSize`; credentials |
| Source | Student or desk staff via the web page or API |
| Outputs | 201 + booking (`id, roomCode, owner, start, end, status`) or a problem response with `code` |
| Action | 1. authenticate · 2. lock the user row, then the room row · 3. room open · 4. interval, opening hours, grid, duration · 5. group size · 6. not in the past, within the horizon · 7. student: daily quota · 8. no overlap with bookings that hold the room or blocks · 9. student: no overlap with own bookings · 10. student booking a `COMPUTER_LAB`: fewer than 2 non-lapsed pending lab requests (SR-25) · 11. store with status per SR-10 |
| Requires | Room exists; user exists |
| Pre-condition | User signed in (whether the interval is free is *checked* in step 8, not assumed) |
| Post-condition | Exactly one new booking holds the interval; nothing else changed |
| Side effects | Log line `booking created id=… room=… owner=…`; slot shows BOOKED in the grid |
| Errors | 400 malformed body · 401 not signed in · 404 unknown room · 409 `ROOM_NOT_AVAILABLE` (taken or closed) · 422 `INVALID_INTERVAL`, `OUTSIDE_OPENING_HOURS`, `NOT_ON_GRID`, `INVALID_DURATION`, `INVALID_GROUP_SIZE`, `OVER_CAPACITY`, `IN_THE_PAST`, `BEYOND_BOOKING_HORIZON`, `QUOTA_EXCEEDED`, `OVERLAPS_OWN_BOOKING`, `TOO_MANY_PENDING` |

**F-2 Cancel a booking** (SR-11)

| Field | Content |
|---|---|
| Function | Cancel a booking |
| Inputs | Booking `id`; credentials of the actor; optional body `{"reason": …}` (required for staff cancelling someone else's booking, SR-21) |
| Outputs | 200 + booking with `status=CANCELLED`, `closedBy`, `closedAt`, or a problem response |
| Action | Load booking → booking must hold the room → actor must be owner or STAFF → `now ≤ start` → staff on someone else's booking: reason 1–200 chars → set CANCELLED, closedBy, closedAt, closedReason |
| Pre-condition | Booking status `ACTIVE` or `PENDING_APPROVAL` |
| Post-condition | The interval is free; quota minutes are given back |
| Errors | 403 `NOT_ALLOWED` · 404 · 409 `CONCURRENT_UPDATE` (optimistic lock) · 422 `ALREADY_STARTED`, `INVALID_STATE`, `REASON_REQUIRED` |

**F-3 Decide a lab booking** (SR-18, SR-29, CR-02, CR-09)

| Field | Content |
|---|---|
| Function | Approve or reject a pending computer-lab booking |
| Inputs | Booking `id`; decision (`approve`/`reject`); optional body `{"reason": …}` (mandatory 1–200 chars trimmed when rejecting, SR-29); STAFF credentials |
| Outputs | 200 + booking with new status, `decidedBy` (and `rejectionReason` on reject) |
| Action | Booking must be `PENDING_APPROVAL` → actor must be STAFF → `now ≤ start` → on reject: reason 1–200 chars after trimming → set status, `decidedBy`, `decidedAt` (and `rejectionReason` on reject) |
| Post-condition | Approve: `ACTIVE` (still holds the slot). Reject: `REJECTED`, slot free, quota minutes given back |
| Errors | 403 (student) · 404 · 422 `INVALID_STATE`, `ALREADY_STARTED`, `REASON_REQUIRED` (reject only) |

### 6.2 Decision table – outcome of a booking request (F-1)

Conditions are evaluated top to bottom; "–" means *not evaluated / irrelevant*.

| Rule | R1 | R2 | R2a | R3 | R3a | R4 | R5 | R6 | R6a | R6b | R7 | R8 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| C1 Signed in with valid credentials | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C2 Room exists | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C2a Room open (SR-23) | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y | Y |
| C3 Interval, hours, grid, duration valid (SR-04..06) | – | – | – | N | Y | Y | Y | Y | Y | Y | Y | Y |
| C3a Group size 1..capacity (SR-20) | – | – | – | – | N | Y | Y | Y | Y | Y | Y | Y |
| C4 Not in past, within horizon (SR-07, 08) | – | – | – | – | – | N | Y | Y | Y | Y | Y | Y |
| C5 Requester is a student over the daily quota (SR-16) | – | – | – | – | – | – | Y | N | N | N | N | N |
| C6 Overlaps a holding booking or a block of the room (SR-03) | – | – | – | – | – | – | – | Y | N | N | N | N |
| C6a Student overlaps own holding booking elsewhere (SR-24) | – | – | – | – | – | – | – | – | Y | N | N | N |
| C6b Student already has 2 pending lab requests and asks for a COMPUTER_LAB (SR-25) | – | – | – | – | – | – | – | – | – | Y | N | N |
| C7 Student booking a COMPUTER_LAB (SR-17) | – | – | – | – | – | – | – | – | – | – | Y | N |
| **Outcome** | 401 | 404 | 409 `ROOM_NOT_AVAILABLE` (closed) | 422 rule code | 422 `INVALID_GROUP_SIZE` / `OVER_CAPACITY` | 422 `IN_THE_PAST` / `BEYOND_BOOKING_HORIZON` | 422 `QUOTA_EXCEEDED` | 409 `ROOM_NOT_AVAILABLE` | 422 `OVERLAPS_OWN_BOOKING` | 422 `TOO_MANY_PENDING` | 201 `PENDING_APPROVAL` | 201 `ACTIVE` |

Verification: R1 ReservationApiIT.anonymous… · R2 unknownRoomReturns404 · R2a InactiveRoomApiIT · R3 ruleViolationReturns422WithCode ·
R3a CapacityApiIT · R4 BookingPolicyTimingTest · R5 QuotaApiIT · R6 ReservationApiIT.overlapping… · R6a OwnOverlapApiIT · R6b PendingLimitApiIT ·
R7 LabApprovalApiIT · R8 studentBooksAFreeRoom.

---

## 7. Non-functional requirements (measurable)

| ID | Statement (measure · threshold · conditions) | Class | Prio | Status | Verification & last result |
|---|---|---|---|---|---|
| NFR-01 Performance *(source: proposal "find a free room fast"; client goal 3)* | With 200 bookings stored, 100 consecutive `GET /api/availability` requests by one signed-in student (after 10 warm-up requests) shall have a **95th-percentile response time below 1000 ms**, measured in the test environment (application + PostgreSQL in Docker on a GitHub-hosted `ubuntu-latest` runner, 4 vCPU) and in the build (embedded H2). One sequential client; concurrent load is not specified for a library of 8 rooms. | S, NF | S | verified | PerformanceNfrAcceptanceIT; v1.0.0 on the deployed release (19 Dec 2026, [run 50542493818](https://github.com/SessizMuezzin/nook/actions/runs/50542493818)): p50 73 ms, **p95 92 ms**, max 115 ms; build run on 10 Dec 2026: p50 123 ms, **p95 138 ms**, max 145 ms (`../../evidence/nfr/`) |
| NFR-02 Integrity under concurrency *(source: proposal scenario, BR-08)* | Of 8 simultaneous requests for the same room and interval, **exactly 1** shall be stored, in 5 of 5 repetitions on H2 and on PostgreSQL 17. | S, NF | M | verified (H2: 5 of 5; PostgreSQL: one run per CI build, green) | ConcurrentBookingIT (5/5), PostgresPersistenceIT; sensitivity shown by FI-01 |
| NFR-03 Security *(source: client brief – desk-only actions; course: synthetic data)* | **100 %** of registered `/api` endpoints answer 401 to anonymous requests; **100 %** of `/api/admin` endpoints answer 403 to students; **100 %** of stored passwords are bcrypt hashes; server text is escaped in the page. The endpoint list is discovered at runtime. | S, NF | M | verified | SecurityNfrIT: 12/12 endpoints 401, 6/6 admin endpoints 403; escaping checked by `tools/ui_walkthrough_desk.py` (NOOK-21) |
| NFR-04 Deployability and recovery *(source: course guide §8)* | From `tools/deploy.sh <image>` to `/actuator/health = UP` in **≤ 90 s** in the test environment; a deployment that fails its health check shall be **rolled back automatically** to the previous image within a further 90 s, and a booking created before the upgrade shall still be returned by the API after the rollback (rollback drill). | S, NF | M | verified | v1.0.0 (19 Dec 2026): healthy after 29 s ([run 50542493818](https://github.com/SessizMuezzin/nook/actions/runs/50542493818)); rollback drill: automatic rollback after 75 s, booking kept ([run 50542949852](https://github.com/SessizMuezzin/nook/actions/runs/50542949852)) |
| NFR-05 Maintainability *(source: course guide §7)* | Line coverage of the core packages (`domain`, `service`) **≥ 80 %**; the build fails below it. | S, NF, O | M | verified | JaCoCo gate; 10 Dec 2026 (v0.3.0): domain 99 %, service 99 %; v1.0.0: domain 99.2 %, service 98.0 % |
| NFR-06 Usability *(source: proposal; client goal "fewer desk questions")* | **3 of 3** participants who have not seen Nook (other students), each given only the task card in `../testing/usability-test.md`, shall complete "book a 2-hour room tomorrow afternoon, then cancel it" in **≤ 2 minutes** with **≤ 1 error** (error = a click that must be undone, a rejected request, or asking for help). | U, NF | S | **not met** – 1 of 3 within target (17 Dec 2026) | `../testing/usability-test.md` (results of 17 Dec 2026) |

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
| Blocks | `POST /api/admin/blocks` · `DELETE /api/admin/blocks/{id}` | staff | SR-14, SR-27 |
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
| A-01 | All times are library local time (Europe/Istanbul); no booking crosses midnight. | Opening hours are local | partly confirmed: the brief says "local time"; the zone and midnight rule are ours |
| A-02 | Cancelling is allowed up to and **including** the start minute; after that only "end now". | Proposal left "cancel vs. end early" open | confirmed by client on 17 Dec 2026 (issue #32, Q-01) |
| A-03 | Staff follow all time rules (hours, duration, grid, horizon) but are exempt from the quota, lab approval and the own-overlap rule. | Staff book for events and on behalf of others | confirmed by client on 17 Dec 2026 (issue #32, Q-03) |
| A-04 | Quota = 240 min per student per calendar day, counted on bookings that hold a room. | CR-01 gives no number | confirmed by client on 17 Dec 2026 (issue #32, Q-02) |
| A-05 | A pending lab request that nobody decides before its start lapses: it can no longer be approved and frees the lab (SR-22). | Avoids surprise confirmations and labs blocked by nobody | confirmed by client on 17 Dec 2026 (issue #32, Q-04); implemented in v0.3.0 |
| A-06 | The quota is per student, so a group can combine its members' quotas. | The system does not know group membership | known limitation (review 1 #13) |
| C-01 | Synthetic data only; demo password `nook-demo` for every account. | Course rule: no personal data | constraint |

---

## 11. Change history

| Version | Date | Change | Affected requirements |
|---|---|---|---|
| 1.0 | 10 Dec 2026 | First baseline from client brief, proposal and course guide | UR-01..06, SR-01..15, NFR-01..06 |
| 1.1 | 10 Dec 2026 | CR-01 daily quota | new UR-07, SR-16; SR-10 depends on SR-16 |
| 1.2 | 10 Dec 2026 | CR-02 approval for computer labs | new UR-08, SR-17..19; **changed SR-10, SR-11** |
| 1.3 | 10 Dec 2026 | CR-03 team requirements (member kits), CR-04 review fixes, independent review 1 (`validation-review.md`) | new UR-09..11, SR-20..24, BR table, glossary; **changed SR-04, SR-08, SR-09, SR-11, SR-12, SR-14, SR-16, SR-18, SR-19**, NFR-01/03/04/06 |
| 1.4 | 12 Dec 2026 | CR-08 maintenance blocks at most 14 days ahead (member kit K-5, NOOK-22) | new SR-28; **changed SR-14** |
| 1.5 | 12 Dec 2026 | CR-05 at most 2 pending lab requests per student (member kit K-6, NOOK-23) | new SR-25; F-1 errors and decision table (C6b / R6b) |
| 1.6 | 13 Dec 2026 | CR-07 a started maintenance block cannot be deleted (member kit K-8, NOOK-25) | new SR-27; **changed SR-14** |
| 1.7 | 19 Dec 2026 | Recorded missing CR-09 (`SR-29`) history entry; synced client confirmations from NOOK-28 (issue #32); AI pre-check and Review 2 clarifications (`SR-10` `Location` header, `SR-22` `CR-04`, `SR-23` `UR-02`, F-1, F-3, HTTP diagram, versions, test refs); CR-10: staff give a reason when ending someone else's booking early (NOOK-37, kit K-7b) | **new SR-30; changed SR-10, SR-11, SR-12, SR-14, SR-16, SR-17, SR-18, SR-22, SR-23, SR-29**, F-1, F-3, A-02..A-05 |

Details, impact and decisions: `change-log.md`.
