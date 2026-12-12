# ADR-004 – One injected clock

**Status:** accepted · **Date:** NOOK-4 · **Related:** SR-07, SR-08, SR-11, SR-12, SR-18

**Decision.** "Now" comes only from a `java.time.Clock` bean in the library time zone
(`nook.zone=Europe/Istanbul`). Domain methods take `now` as a parameter. Integration tests replace the bean
with `MutableClock` through `@TestBean`, defaulting to Tuesday 15 Dec 2026 09:00.

**Consequences.** + Boundaries like "cancel at exactly the start minute" or "approve one minute late" are
tested exactly and repeatably. − Acceptance tests that run against a deployed system use the real clock, so
they pick days relative to today and clean up after themselves.
