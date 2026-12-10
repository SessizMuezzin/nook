# Cycle 05 – refactor step

No refactoring. The GREEN change is one guarded query call in `ReservationService.book`. The holding
statuses were extracted into the constant `HOLDING_STATUSES` in the GREEN commit itself, because the
same set is needed by the availability grid (NOOK-10) and later by CR-02.
