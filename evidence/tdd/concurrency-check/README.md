# Concurrency check – characterization test, not a TDD cycle

`ConcurrentBookingIT` was written *after* the row lock existed (the lock was part of NOOK-5,
see ADR-002), so it passed on its first run. We label it honestly as a characterization test.
Its sensitivity is demonstrated separately by fault injection FI-01
(`evidence/fault-injection/FI-01-remove-room-lock/`).
