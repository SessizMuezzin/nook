# Member TDD kits (one cycle per member)

The course requires that **every student contributes at least one identifiable Red–Green–Refactor
cycle** and can defend it. Cycles 1–9 in `tdd-cycles.md` were produced with AI assistance from one
account, so each member does one of the cycles below **personally**, on their own branch, with their own
GitHub account, and opens a pull request that another member reviews.

Each kit is a small, real rule that is *not yet implemented*. Kit M-3 is an actual gap we found while
reading the code (an inactive room can still be booked through the API).

| Kit | Member | Work item | Rule |
|---|---|---|---|
| M-1 | Muhammet Gülden | NOOK-17 | Group size must not exceed the room's capacity |
| M-2 | Sinem Işık | NOOK-18 | Staff must give a reason when cancelling someone else's booking |
| M-3 | Sema Çakıcı | NOOK-19 | An inactive (closed) room cannot be booked |
| M-4 | Umut Türk | NOOK-20 | A student cannot hold two overlapping bookings in different rooms |

---

## How to do a cycle (same steps for every kit)

Commands work in **PowerShell** and **cmd**. Run them in the project folder.

1. **Branch** from the latest `main`:
   `git checkout main` → `git pull` → `git checkout -b NOOK-17-capacity` (use your kit's ID)
2. **RED.** Write the test first (see your kit). Add only the smallest stub that makes the code
   *compile* (for example a method that does nothing). Run the test and save the output:
   `mvnw.cmd -B test -Dtest=YourTestClass > evidence\tdd\member-M1\red.txt 2>&1`
   Open `red.txt`: the test must fail **on an assertion** (e.g. `Expecting code to raise a throwable`),
   not on a compile error. Commit: `git add -A` → `git commit -m "NOOK-17 RED: <what the test expects>"`
3. **GREEN.** Write the simplest code that makes the test pass. Run again into `green.txt`.
   Then run everything: `mvnw.cmd -B verify` (must be green). Commit `NOOK-17 GREEN: …`.
4. **REFACTOR** if something is duplicated or unclear; run the tests into `refactor.txt` and commit
   `NOOK-17 REFACTOR: …`. If nothing is worth changing, write two sentences why in `refactor.md`.
5. Add your requirement line to `docs/requirements/srs.md` (next free SR number) and a row to
   `docs/requirements/traceability.md`. Commit.
6. `git push -u origin NOOK-17-capacity` and open a pull request to `main`. Ask another member to
   review it (see `../process/review-guide.md`). Merge with **"Create a merge commit"** (never squash –
   the RED commit must stay in history).
7. Run `python tools/tdd_index.py` after merging (it lists your cycle once your evidence folder is added
   to `CYCLES` in the script) – or ask the requirements keeper to do it.

**Be ready to explain in the defense:** what the test checks, why it failed in RED, what you changed
to make it pass, and which boundary you tested.

---

## M-1 – Group size within room capacity (Muhammet, NOOK-17)

- **Requirement (new SR):** A booking request may include `groupSize` (1 or more). If it is larger than
  the room's `capacity`, the system shall reject it with 422 `OVER_CAPACITY`. Missing `groupSize` means 1.
- **Where:** `BookingPolicy` (new method `checkCapacity(Room room, int groupSize)`), `ViolationCode`,
  `BookingRequest` (optional field), `ReservationService.book`.
- **Tests to write first** (`BookingPolicyCapacityTest`): room A-3 has capacity 4 →
  groupSize 4 accepted (boundary), 5 rejected with `OVER_CAPACITY`, 1 accepted, 0 rejected (invalid).
- **Hint for the stub:** `public void checkCapacity(Room room, int groupSize) { }`

## M-2 – Reason required when staff cancel someone else's booking (Sinem, NOOK-18)

- **Requirement (new SR):** When desk staff cancel a booking they do not own, the request shall carry a
  non-empty reason (max 200 characters), stored with the booking; otherwise 422 `REASON_REQUIRED`.
  Owners cancelling their own booking need no reason.
- **Where:** `Reservation.cancel(actor, now, reason)`, new nullable column `closed_reason`
  (**new migration `V4__cancel_reason.sql`, add a column only** – see ADR-005), `ReservationView`.
- **Tests to write first** (`ReservationCancelReasonTest`): staff + blank reason → `REASON_REQUIRED`
  and status still ACTIVE; staff + "Room flooded" → CANCELLED and reason stored; owner + no reason → CANCELLED.

## M-3 – An inactive room cannot be booked (Sema, NOOK-19) – real gap

- **Finding:** `Room.active=false` hides the room from the availability grid, but
  `POST /api/reservations` with that room code is still accepted. Reproduce it in a test before fixing.
- **Requirement (new SR):** A booking for a room whose `active` flag is false shall be rejected with
  409 `ROOM_NOT_AVAILABLE` and the message "Room … is closed".
- **Where:** `ReservationService.book` (or a new `BookingPolicy.checkRoomOpen(Room)`).
- **Tests to write first:** unit test on the policy *or* an integration test that first sets a room
  inactive (add a small `Room.deactivate()` method used by the test) and then expects 409.
  Log the gap in `../process/defect-log.md` as a defect found by code reading (DEF-04).

## M-4 – A student cannot be in two places at once (Umut, NOOK-20)

- **Requirement (new SR):** A student's request shall be rejected with 422 `OVERLAPS_OWN_BOOKING`
  if it overlaps another booking of the same student that holds a room, in any room. Staff exempt.
  Touching intervals are allowed.
- **Where:** new repository query (owner's holding bookings overlapping the interval),
  `BookingPolicy` or `ReservationService`.
- **Tests to write first** (`OwnOverlapApiIT`): Ayşe has A-1 10:00–11:00 → Ayşe asks B-1 10:30–11:30
  → 422; Ayşe asks B-1 11:00–12:00 → 201 (touching); Mert asks B-1 10:30–11:30 → 201.
