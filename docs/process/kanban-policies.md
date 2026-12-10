# Kanban: workflow, policies and Definition of Done

Method: **Kanban** (course rule: 3–5 students; we are 4). Reasons are in the proposal §5: timetables
overlap only two afternoons a week, work arrives with client feedback rather than on a calendar, and flow
measures are more honest for us than velocity. Borrowed XP practices: test-first for every business rule,
pairing on the rule-heavy core.

## Work item
One work item = one change a reviewer can read in one sitting and a client can see or test
(a rule, an endpoint, a page change, a pipeline stage). Key `NOOK-n`. A requirement change is a work item
that links its CR ID.

## Board and explicit policies

| Column | Enter when | Leave when | WIP limit |
|---|---|---|---|
| Backlog | Anyone adds it with a one-line goal | Acceptance criteria written and the client has seen it | – |
| Ready | Acceptance criteria (Given–When–Then) + requirement IDs exist | Someone pulls it and creates the branch | – |
| In Progress | Branch `NOOK-n-…` created – **cycle-time clock starts** | PR opened with CI green | **3** |
| Review | PR open, CI green | One approving review by a non-author | **2** |
| Done | PR merged – **cycle-time clock stops** | – | – |

- **Pull, don't push:** nobody starts new work while Review holds 2 PRs – review first.
- **Blocked:** add the `blocked` label with a one-line reason and the date. Blocked for more than
  2 days → first topic of the next meeting.
- **WIP breach:** allowed only with a note on the card saying why; breaches are counted in the
  weekly flow review.

## Definition of Done (agreed before the first increment; changes recorded below)
An item is Done only when:
1. its acceptance criteria are met and shown by automated tests;
2. for a business rule: a RED commit precedes the GREEN commit (evidence in `evidence/tdd/`);
3. `mvnw verify` is green in CI, including the coverage gate (core ≥ 80 % lines);
4. another member reviewed and approved the PR;
5. SRS / traceability / change log are updated when behaviour changed;
6. no unresolved critical defect prevents the intended use.

**Release readiness** (separate from Done): tagged version, `deploy-test` job green
(deploy + smoke + acceptance on the released image), setup guide still valid.

| DoD version | Date | Change | Why |
|---|---|---|---|
| 1.0 | project start | rules 1–6 | course minimum |
| 1.1 | 10 Dec 2026 | rule 7: *a change to the web page includes a run of `tools/ui_walkthrough.py` with screenshots* | DEF-01 was invisible to the API tests (improvement P-1) |
| 1.2 | 10 Dec 2026 | rule 8: *a characterization test of a critical rule (one written after the code) gets a fault-injection check* | a passing-on-first-run test proved nothing until FI-01 (improvement P-2) |
| 1.3 | 10 Dec 2026 | rule 3 sharpened: *full `mvnw verify` before a GREEN commit*; rule 9: *rules about time or about one person are reviewed for "after the start/end" and "two requests at once"*; independent review before each release | DEF-05; DEF-07…09 found only by independent reviews (improvement P-5) |

## Flow measures (definitions)
- **WIP:** items in In Progress + Review at a point in time.
- **Throughput:** items moved to Done per week.
- **Cycle time:** from the first commit on the item's branch (In Progress) to the merge of its PR (Done).
- **Work item age:** for an unfinished item, now − first commit on its branch.

The numbers are computed from GitHub, not typed by hand: `python tools/flow_metrics.py` reads the pull
requests (opened, merged, first commit) and writes `flow-metrics.md`. The weekly review discusses the
oldest item and one bottleneck.
