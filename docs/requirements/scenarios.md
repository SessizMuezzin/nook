# Scenarios and acceptance criteria

Scenarios AS-1…AS-3 are automated as REST Assured acceptance tests (`src/test/java/.../acceptance`). They
run in the build (against an embedded server) and again in the `deploy-test` CI job **against the deployed
container** (`-Pacceptance -Dnook.baseUrl=…`).

## AS-1 – Ayşe books, sees and cancels a study room (normal flow) · UR-01..UR-03, SR-01, SR-10, SR-11
- **Given** Ayşe is signed in and the availability grid for day D lists the room as free
- **When** she books it
- **Then** she gets 201 with status ACTIVE, the booking appears in her bookings, and when she cancels it
  before the start she gets 200 with status CANCELLED.
- Test: `BookingWorkflowAcceptanceIT.studentBooksSeesAndCancelsAStudyRoom`

## AS-2 – Two groups want the same room (conflict, course example) · SR-03, SR-09
- **Given** Ayşe holds B-2 14:00–15:00 on day D
- **When** Mert requests B-2 14:30–15:30
- **Then** he gets 409 `ROOM_NOT_AVAILABLE` and Ayşe's booking is unchanged (still ACTIVE, ends 15:00);
  **when** Mert requests 15:00–16:00 it is accepted (touching is allowed).
- Test: `ConflictAcceptanceIT`; the simultaneous variant is `ConcurrentBookingIT` (exactly 1 of 8 wins).

## AS-3 – The desk closes a room for cleaning · UR-05, UR-06, SR-13, SR-14, SR-15
- **Given** the desk is signed in as staff
- **When** they block a room on day D with reason "Deep cleaning"
- **Then** a student request for that room in the blocked interval gets 409 `ROOM_NOT_AVAILABLE`, a student
  calling the day overview gets 403, the desk sees the block in the day overview, and the block can be
  deleted (204). Anonymous calls to the API get 401 while health stays public.
- Test: `DeskAcceptanceIT`

## AS-4 – Cancel or end early (proposal scenario) · SR-11, SR-12
- **Given** Zeynep holds A-1 14:00–16:00 and it is 15:10
- **When** she presses Cancel
- **Then** she gets 422 `ALREADY_STARTED`; **when** she presses "End now" instead, the booking ends at
  15:10 with status ENDED_EARLY, and Emre – who was refused A-1 earlier – can now book A-1 15:30–16:00.
- Test: `ReservationLifecycleApiIT.cancellingAfterTheStartReturns422`,
  `proposalScenarioEndNowFreesTheRestOfTheAfternoon` (with a controlled clock)

## AS-5 – A student requests a computer lab (CR-02) · SR-17, SR-18
- **Given** Emre is signed in and LAB-1 is free
- **When** he books LAB-1 10:00–12:00
- **Then** he gets 201 with status PENDING_APPROVAL; the slot is not available to others; the desk sees it
  under pending and approves it → ACTIVE (or rejects it → REJECTED and the slot is free).
- Test: `LabApprovalApiIT`; UI screenshots `docs/screenshots/ui-4-lab-pending.png`, `ui-5-desk-approve.png`
