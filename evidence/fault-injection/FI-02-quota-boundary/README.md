# FI-02 – Does a typical boundary mistake in the quota rule get caught?

**Rule under test:** CR-01 / SR-16 – a student may hold *at most* 240 minutes of bookings per day
(reaching exactly 240 is allowed).

**Fault:** in an isolated `git worktree`, `minutesAlreadyHeld + requestedMinutes > quota` was changed
to `>=` (`fault.diff`). This is the classic off-by-one at a boundary.

**Result with the fault** (`with-fault.txt`): 1 of 32 policy tests failed –
`BookingPolicyQuotaTest.reachingExactlyFourHoursIsAllowed` ("Expecting code not to raise a throwable
but caught … QUOTA_EXCEEDED"). The other quota tests still passed, which shows why the exact-boundary
case is needed: without it the mutant would survive.

**Restored:** the worktree was discarded; on the real code all policy tests pass (`restored.txt`).
