# Traceability matrix

Requirement → design element → test(s) → work item / commit → status. Test classes cite the SR IDs in
their comments, so `grep -r "SR-16" src/test` finds them. AS = acceptance scenario (`scenarios.md`).

| Req | Design element | Unit test | Integration / acceptance test | Work item (commit) | Status |
|---|---|---|---|---|---|
| UR-01 / SR-01 | `AvailabilityService`, `AvailabilityController` | – | AvailabilityApiIT, AS-1 | NOOK-10 (`a682aa7`) | verified |
| SR-02 | `AvailabilityService.stateOf` | AvailabilityStateTest | AvailabilityApiIT | NOOK-10 | verified |
| SR-03 | `TimeSlot.overlaps`, `ReservationService.book`, `ReservationRepository.findOverlapping` | TimeSlotTest | ReservationApiIT, ConflictAcceptanceIT (AS-2) | NOOK-2 (`4f2c3e4`→`76c8095`), NOOK-5 (`b03babb`→`fd0cdf7`) | verified |
| SR-04 | `BookingPolicy.requireInsideOpeningHours`, `requireValidInterval` | BookingPolicyOpeningHoursTest | ReservationApiIT (422) | NOOK-3 (`2fcbc0a`→`aa02451`) | verified |
| SR-05, SR-06 | `BookingPolicy.requireAllowedDuration`, `requireOnGrid` | BookingPolicyDurationTest | AS-1 (4 h request rejected in UI walkthrough) | NOOK-3 (`48d2ba9`→`f1d5cba`→`7e50fe3`) | verified |
| SR-07, SR-08 | `BookingPolicy.checkTiming`, `Clock` (ADR-004) | BookingPolicyTimingTest | – | NOOK-4 (`332b87f`→`16a60f4`) | verified |
| SR-09 / NFR-02 | Row lock `RoomRepository.findByCodeForUpdate` (ADR-002) | – | ConcurrentBookingIT, PostgresPersistenceIT; FI-01 | NOOK-6 (`54671b4`) | verified (H2); PostgreSQL in CI |
| SR-10 | `Reservation.book`, `ReservationController` 201 + Location | ReservationApprovalTest | ReservationApiIT, AS-1 | NOOK-5, changed by CR-02 (`960e31a`) | changed / verified |
| SR-11 | `Reservation.cancel` | ReservationCancelTest | ReservationLifecycleApiIT | NOOK-7 (`90edd32`→`08708a8`), NOOK-9 (`2c5b355`) | changed / verified |
| SR-12 | `Reservation.endNow` | ReservationEndNowTest | ReservationLifecycleApiIT | NOOK-8 (`8ee2f98`→`b00edc4`→`a27504a`), NOOK-9 | verified |
| SR-13 | `AdminService.day` | – | AdminApiIT, DeskAcceptanceIT (AS-3) | NOOK-10 | verified |
| SR-14 | `AdminService.block/unblock`, `BookingPolicy.checkBlockRules` | BookingPolicyBlockRulesTest | AdminApiIT, AS-3 | NOOK-10 | verified |
| SR-15 / NFR-03 | `SecurityConfig` (ADR-003), `esc()` in `app.js` | – | SecurityNfrIT, AdminApiIT, `ui_walkthrough_desk.py` | NOOK-5, NOOK-13 (`ef274c9`), NOOK-21 (`3c31714`) | verified |
| UR-07 / SR-16 | `BookingPolicy.checkDailyQuota`, `ReservationService.minutesHeldOn`, `UserRepository.findByUsernameForUpdate` | BookingPolicyQuotaTest | QuotaApiIT, ConcurrentQuotaIT; FI-02 | NOOK-14 (`7e10545`→`d0b0137`), CR-01; NOOK-21 (`b518446`→`725628f`, `e141d4f`→`1d2e09a`), CR-04 | verified |
| UR-08 / SR-17 | `Reservation.book` (lab → pending), `holdsRoom()` | ReservationApprovalTest | LabApprovalApiIT | NOOK-15 (`bb94b7d`→`960e31a`), CR-02 | verified |
| SR-18 | `Reservation.approve/reject`, `AdminController` | ReservationApprovalTest | LabApprovalApiIT | NOOK-15 | verified |
| SR-19 | `ReservationRepository.findPendingFrom` | – | LabApprovalApiIT | NOOK-15 | verified |
| NFR-01 | – | – | PerformanceNfrAcceptanceIT | NOOK-13 | verified (build); CI pending |
| NFR-04 | `tools/deploy.sh`, `rollback_drill.sh`, ADR-005 | – | smoke + acceptance in `deploy-test` job | NOOK-12 (`c5078a5`) | implemented; CI pending |
| NFR-05 | JaCoCo gate in `pom.xml` | all | all | NOOK-1 | verified |
| NFR-06 | web page | – | usability test (`../testing/usability-test.md`) | – | **not met** (1 of 3 within target, 17 Dec 2026) |
| UR-04 | `ReservationService.mine` | – | ReservationApiIT | NOOK-5 | verified |
| UR-09 / SR-20 | `BookingPolicy.checkCapacity`, `BookingRequest.groupSize` | BookingPolicyCapacityTest | CapacityApiIT | NOOK-17 (`99d4493`→`07eb65d`), CR-03 | verified |
| UR-10 / SR-21 | `Reservation.cancel(actor, now, reason)`, V4 `closed_reason`, desk reason field | ReservationCancelReasonTest | ReservationLifecycleApiIT, `ui_walkthrough_desk.py` | NOOK-18 (`9623c8c`→`caa36f9`), NOOK-21 UI | verified |
| SR-22 | `Reservation.holdsRoomAt(now)` | ReservationApprovalTest | LabApprovalApiIT | NOOK-21 (`ad50a81`→`f73fbf0`), CR-04 | verified |
| SR-23 | `BookingPolicy.checkRoomOpen`, `Room.deactivate` | BookingPolicyRoomOpenTest | InactiveRoomApiIT | NOOK-19 (`270f430`→`564c7a9`), DEF-04 | verified |
| UR-11 / SR-24 | `BookingPolicy.checkNoOwnOverlap`, `ReservationRepository.findOwnedOverlapping` | – | OwnOverlapApiIT | NOOK-20 (`b2d3271`→`a7940f9`→`05e7f19`) | verified |
| SR-25 | `BookingPolicy.checkPendingLimit`, `ReservationRepository.countPendingOwnedFrom` | – | PendingLimitApiIT | NOOK-23 (`791cacd`→`f6728cd`→`025fa3b`), CR-05 | verified |
| SR-27 | `AdminService.unblock` | – | BlockDeleteApiIT | NOOK-25 (6474b0e→fb5a72d), CR-07 | verified |
| SR-28 | `AdminService.block` → `BookingPolicy.checkTiming` | – | BlockHorizonApiIT | NOOK-22 (`8741247`→`85ed0f9`→`8122d28`), CR-08 | verified |
| SR-29 | `Reservation.reject(staff, now, reason)`, `ReservationService.reject`, `AdminController.reject`, `V5` `rejection_reason`, `app.js` | `ReservationRejectTest`, `ReservationApprovalTest` | `LabApprovalApiIT` | NOOK-24 (code-first), reason in API `61aea9d`→`a1c7bb2`, CR-09 | verified |
| SR-30 | `Reservation.endNow(actor, now, reason)`, `ReservationService.endNow`, `ReservationController.endNow`, `app.js` | `ReservationEndNowTest` | `EndNowReasonApiIT` | NOOK-37 RED `36489d7` → GREEN `cc35955` → REFACTOR `e172852`, CR-10 | verified |
