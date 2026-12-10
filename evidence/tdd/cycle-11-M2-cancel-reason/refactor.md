# Cycle 11 (member kit M-2) – refactor step

No refactoring commit. The reason check is one private helper (requireReason) placed after the existing
state/permission/time checks, so the order of errors stays: INVALID_STATE, NOT_ALLOWED, ALREADY_STARTED, REASON_REQUIRED.
Changed existing test: ReservationCancelTest.staffCancelsSomeoneElsesBooking now passes a reason (rule changed by NOOK-18).
