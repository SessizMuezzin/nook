# FI-01 – Does the concurrency test notice a missing lock?

**Rule under test:** SR-09 / BR-08 – if several students ask for the same free slot at the
same moment, exactly one booking is stored.

**Fault:** in an isolated working copy (a separate `git worktree`, not a branch), the service
loaded the room with `findByCode` instead of `findByCodeForUpdate`, i.e. without the
`SELECT … FOR UPDATE` row lock. See `fault.diff` (one line).

**Result with the fault** (`with-fault.txt`): `ConcurrentBookingIT` failed in all 5 repetitions.
Instead of one booking, 8, 3, 3, 4 and 6 requests were accepted for the same room and interval.

**Restored:** the working copy was discarded. The correct implementation passes 5/5
(`restored.txt`, same file as `evidence/tdd/concurrency-check/characterization.txt`).

**Lesson:** the lock is what makes the rule hold; the overlap check alone is a
check-then-act race. The test is sensitive to this fault, so it stays in the CI suite.
