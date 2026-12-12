# ADR-001 – Business rules in a framework-free domain package

**Status:** accepted · **Date:** NOOK-2 (first cycle)

**Context.** The grade weights TDD and test quality at 25 %. The rules (overlap, opening hours, duration,
grid, horizon, cancel, end-now, quota, approval) are the part that must be developed test-first.

**Decision.** Put the rules in `edu.cbu.swe.nook.domain` as plain Java: `TimeSlot`, `BookingPolicy`
(request rules, pure functions of their inputs) and methods on the `Reservation` entity for lifecycle
transitions. Services only load data and call them.

**Consequences.** + Unit tests run in milliseconds without Spring; RED/GREEN cycles are fast.
+ The coverage gate can target exactly the core (`domain`, `service`).
− The service must pass in values such as "minutes already held" (CR-01) instead of the rule querying them.
− JPA annotations are on the domain entities – accepted to avoid a separate mapping layer.
