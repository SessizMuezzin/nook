# Cycle 10 (member kit M-1) – refactor step

No refactoring: the rule follows the one-method-per-rule shape of BookingPolicy. The only design choice
was keeping the old 4-argument ReservationService.book (group of one) so existing callers stay unchanged.
