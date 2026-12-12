# ADR-002 – Serialise bookings per room with a row lock

**Status:** accepted · **Date:** NOOK-5 · **Related:** SR-09, NFR-02, R-1, FI-01

**Context.** "Check for overlap, then insert" is a race: two requests can both pass the check.
The proposal mentioned a database exclusion constraint, but that is PostgreSQL-specific
(`btree_gist`) and cannot run on the H2 database used by the fast integration tests.

**Options.** (a) PostgreSQL exclusion constraint · (b) serializable isolation with retries ·
(c) pessimistic lock on the room row (`SELECT … FOR UPDATE`) before checking.

**Decision.** (c). `RoomRepository.findByCodeForUpdate` locks the room; all booking and blocking
transactions for that room run one after another. Optimistic `@Version` on reservations covers concurrent
cancel/end/approve of the same booking (409 `CONCURRENT_UPDATE`).

**Consequences.** + Same behaviour on H2 and PostgreSQL; tested by `ConcurrentBookingIT` (H2) and
`PostgresPersistenceIT` (PostgreSQL 17). FI-01 shows the test fails without the lock.
− Bookings for one room are serialised (irrelevant at library scale). − Deviation from the proposal is
recorded here.
