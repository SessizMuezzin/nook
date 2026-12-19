# Process improvements (before → after, with evidence)

The course asks for at least two improvements with before-and-after evidence. Each item below names
the observation that triggered it and the artefact that shows the change.

## P-1 – UI walkthrough became part of Done (after DEF-01)
- **Before:** Done meant "all automated tests green". NOOK-11 had 87 green tests (52 unit, 35 integration) while the page showed
  "Book / Clear" with nothing selected (DEF-01).
- **Change:** DoD 1.1 rule 7 – a change to the web page includes a run of `tools/ui_walkthrough.py`
  (headless Chrome) with screenshots committed in `docs/screenshots/`.
- **After:** CR-02 (NOOK-15) changed the page; the walkthrough was run and the lab flow screenshots
  `ui-4-lab-pending.png`, `ui-5-desk-approve.png` were committed with it. While preparing that run the
  page code was also re-read (AI-assisted) and DEF-02 was found.
- **Evidence:** commits `d30c0e9` (DEF-01), `8ea1f68` (DEF-02 + screenshots).

## P-2 – Fault injection for tests written after the code (after FI-01)
- **Before:** `ConcurrentBookingIT` was written after the lock existed and passed on its first run – it
  could have been a test that never fails.
- **Change:** DoD 1.2 rule 8 – a characterization test of a critical rule gets a fault-injection check
  in an isolated worktree.
- **After:** FI-01 showed the concurrency test fails 5/5 without the lock. The same practice was applied
  to the new quota rule (FI-02), where it showed that only the exact-boundary test catches `>=`.
- **Evidence:** `evidence/fault-injection/FI-01-…/`, `FI-02-…/`.

## P-3 – Endpoint security checked by discovery instead of by list
- **Before:** authorization tests listed endpoints by hand (`AdminApiIT.studentsCannotUseAdminEndpoints`
  checks 2 endpoints). A new endpoint without a matching test would be unprotected silently.
- **Change:** `SecurityNfrIT` (NOOK-13) asks Spring for every registered `/api` mapping at test time.
- **After:** CR-02 added three staff endpoints; `SecurityNfrIT` covered them without being edited and the
  regression stayed green (`evidence/changes/CR-02/regression.txt`).

## P-4 – Review bottleneck (measured)
- **Observation:** NOOK-10…NOOK-21 reached Review at once as a stack of PRs (#9–#20, all opened on
  10 Dec 18:36), while the WIP limit in Review is 2. This is the expected bottleneck B-1.
- **Action:** reviewers per range (`review-guide.md`), one PR per member kit, and a fixed review slot.
- **Measured** (`tools/flow_metrics.py`, generated `flow-metrics.md`, 15 Dec 2026, numbers from GitHub, not typed):

  | PRs | Review wait (PR opened → merge) |
  |---|---|
  | Stack #9–#20 (before) | 38.4–39.6 h each |
  | Member kits #26, #27, #28 (after) | 3.3 h, 0.2 h, 1.0 h |
  | #29 (K-7) | 26.7 h – not queueing: two rounds of requested changes (rework, see the PR) |

- **Result:** the queue wait disappeared once work arrived one item at a time; the remaining long wait (#29)
  is rework after review, so the next improvement target is "fewer review rounds" (smaller PRs, run
  `mvnw verify` and `tools/tdd-run.sh` before opening the PR).
- **At the end (19 Dec 2026, 37 merged PRs):** median review wait 1.9 h (`flow-metrics.md`). New finding:
  four PRs (#23, #30, #33, #34) were merged without a prior member review – speed must not skip the review.

## P-5 – Independent review before a release (after DEF-07…DEF-09)
- **Before:** requirements were marked "verified" when our own tests passed. 87 → 121 green tests, coverage
  98–99 %, and still three behaviour defects: a lab blocked by an undecided request after its start, ended-early
  time lost from the quota, and a quota race across rooms.
- **Change:** an independent requirement review and an independent code review were run on 10 Dec 2026
  (by AI agents that had not written the work – see the records); DoD 1.3 rule 9 adds two review questions
  ("after the start/end?", "two requests at once?"), and statuses that rest on an unanswered client
  question are now "verified (assumption)".
- **After:** the three defects were reproduced by failing tests first (cycles 14–16: e.g. 4 of 4 concurrent
  requests accepted in 5/5 runs) and fixed; plus DEF-10 (script injection) and DEF-11 (a test that could not
  fail) were found and fixed. Evidence: `../requirements/validation-review.md`,
  `reviews/ai-review-NOOK-2-to-15.md`, `defect-log.md`, release v0.3.0.
- **Done 19 Dec 2026:** the human independent review (Review 2) by Berra Söyler, a classmate outside the team;
  her seven answers led to SRS 1.7 (`../requirements/validation-review.md`, PR #37).
