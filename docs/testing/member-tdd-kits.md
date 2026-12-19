# Member TDD kits (one cycle per member)

The course requires that **every student contributes at least one identifiable Red–Green–Refactor
cycle** and can defend it.

## Status of the first kits (M-1…M-4)

The first four kits were **implemented by the AI assistant on 10 Dec 2026 at the team's request**
(cycles 10–13 in `tdd-cycles.md`, work items NOOK-17…NOOK-20). They are real, test-first cycles, but they
are not the members' own work and must not be presented as such. Use them as worked examples:

| Kit | Rule | Branch | Example to study |
|---|---|---|---|
| M-1 | Group size within room capacity (SR-20) | NOOK-17-group-capacity | `BookingPolicyCapacityTest` |
| M-2 | Reason when staff cancel someone else's booking (SR-21) | NOOK-18-cancel-reason | `ReservationCancelReasonTest` |
| M-3 | Closed room cannot be booked (SR-23, DEF-04) | NOOK-19-inactive-room | `BookingPolicyRoomOpenTest` |
| M-4 | One student, one place at a time (SR-24) | NOOK-20-own-overlap | `OwnOverlapApiIT` (and DEF-05) |

## Kits for the members' own cycles (K-5…K-8) – all done

Each is a small, real rule that does **not** exist in the code yet (checked on 10 Dec 2026).

| Kit | Member | Work item | Rule |
|---|---|---|---|
| K-5 | Muhammet Gülden | NOOK-22 | A maintenance block may start at most 14 days ahead (like bookings) – **done 12 Dec 2026 with AI assistance** (`ai-usage.md`), SR-28 / CR-08, evidence `evidence/tdd/kit-K5` |
| K-6 | Sinem Işık | NOOK-23 | A student may have at most 2 pending lab requests at a time – **done 12 Dec 2026 with AI assistance** (`ai-usage.md`), SR-25 / CR-05, evidence `evidence/tdd/kit-K6` |
| K-7 | Sema Çakıcı | NOOK-24 | Staff must give a reason when rejecting a lab request – **written code-first, not counted as a TDD cycle** (`ai-usage.md`), SR-29 / CR-09; follow-up cycle by Claude in `evidence/tdd/kit-K7-reason-view`; own cycle: **NOOK-37** (SR-30 / CR-10, `evidence/tdd/kit-K7b`, AI-assisted) |
| K-8 | Umut Türk | NOOK-25 | A block that has already started cannot be deleted – **done 13 Dec 2026 with AI assistance (Gemini)** (`ai-usage.md`), SR-27 / CR-07, evidence `evidence/tdd/kit-K8` |

---

## How to do a cycle (same steps for every kit)

Commands work in **PowerShell** and **cmd** (Linux/macOS: `./mvnw` instead of `.\mvnw.cmd`). Run them in the
project folder.

1. **Branch** from the latest `main`:
   `git checkout main` → `git pull` → `git checkout -b NOOK-22-block-horizon` (use your kit's ID)
2. **RED.** Write the test first. Add only the smallest stub that makes the code *compile* (e.g. a method
   that does nothing). Run the test and save the output (the quotes are needed in PowerShell):
   `.\mvnw.cmd -B test "-Dtest=YourTestClass" > evidence\tdd\kit-K5\red.txt 2>&1`
   (Git Bash alternative that also records branch and commit: `bash tools/tdd-run.sh kit-K5 red YourTestClass`)
   Open `red.txt`: the test must fail **on an assertion** (e.g. `Expecting code to raise a throwable`), not on
   a compile error. Commit: `git add -A` → `git commit -m "NOOK-22 RED: <what the test expects>"`
3. **GREEN.** Write the simplest code that makes the test pass; save `green.txt` the same way.
   Then run **everything**: `.\mvnw.cmd -B verify` – it must be green before you commit (DoD rule 3; see
   DEF-05 for what happens otherwise). Commit `NOOK-22 GREEN: …`.
4. **REFACTOR** if something is duplicated or unclear; run the tests into `refactor.txt` and commit
   `NOOK-22 REFACTOR: …`. If nothing is worth changing, write two sentences why in `refactor.md`.
5. Add your requirement to `docs/requirements/srs.md` (next free SR number, now SR-25), a row to
   `traceability.md` and a line to `change-log.md` (CR-05). Commit.
6. `git push -u origin NOOK-22-block-horizon`, open a pull request, ask another member to review it
   (`../process/review-guide.md`). Merge with **"Create a merge commit"** (never squash).
7. Add your evidence folder to `CYCLES` in `tools/tdd_index.py` and run `python tools/tdd_index.py`.

**Be ready to explain in the defense:** what the test checks, why it failed in RED, what you changed to make
it pass, which boundary you tested, and which review question (time passing? two requests at once?) applies.

---

## K-5 – Blocks at most 14 days ahead (Muhammet, NOOK-22)
- **Rule:** `POST /api/admin/blocks` with a start date later than today + 14 → 422 `BEYOND_BOOKING_HORIZON`.
- **Where:** `AdminService.block` (reuse `BookingPolicy.checkTiming` or add `checkBlockTiming`).
- **Tests first:** today + 14 accepted (boundary), today + 15 rejected. Use the controlled clock (`CLOCK`)
  in an integration test, or a unit test on the policy method.

## K-6 – At most 2 pending lab requests per student (Sinem, NOOK-23)
- **Rule:** a student who already has 2 requests in `PENDING_APPROVAL` that have not lapsed (SR-22) gets
  422 `TOO_MANY_PENDING` for a third lab request. Study rooms and staff are not affected.
- **Where:** new `ViolationCode`, a count query in `ReservationRepository`, check in `ReservationService.book`.
- **Tests first** (`PendingLimitApiIT`): 2 pending → third lab request refused; after one is rejected, the
  third is accepted; a study-room booking is still accepted.

## K-7 – Reason required when rejecting (Sema, NOOK-24)
- **Rule:** `POST /api/admin/reservations/{id}/reject` needs a body `{"reason": "..."}` (1–200 characters),
  stored with the booking; otherwise 422 `REASON_REQUIRED`. Approve needs no reason.
- **Where:** `Reservation.reject(staff, now, reason)` (look at how SR-21 stores `closedReason`),
  `AdminController`, maybe a new nullable column (**new migration V5, add a column only** – ADR-005).
- **Tests first** (unit, like `ReservationCancelReasonTest`): blank reason refused and status still
  PENDING_APPROVAL; with reason → REJECTED and reason stored.

## K-8 – A started block cannot be deleted (Umut, NOOK-25)
- **Rule:** deleting a block whose start is before now → 422 `ALREADY_STARTED`; future blocks can still be
  deleted (204).
- **Where:** `AdminService.unblock` (it currently deletes without any check).
- **Tests first** (integration, with `CLOCK`): block 10:00–12:00; at 09:59 delete → 204; create again; at
  10:01 delete → 422 and the block is still listed in the day overview.
