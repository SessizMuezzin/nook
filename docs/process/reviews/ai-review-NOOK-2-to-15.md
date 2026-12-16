# Code review of NOOK-2 … NOOK-15 (AI reviewer)

> **Who reviewed:** an independent AI agent (Claude) that did not write the code and was given only the
> diff `2f94e43..NOOK-15-CR02-lab-approval`, on 10 Dec 2026. It is **not** a team member's review; the
> course still requires a member review on every PR. Findings were checked against the code by the
> reviewer; the "Action" column records what was done afterwards.

| Item | Finding | Severity | Action |
|---|---|---|---|
| NOOK-3 | Minimum-duration check can never fail with the default 30-min grid (grid check fires first); deleting it would break no test | test gap | NOOK-21: test with a 15-min grid |
| NOOK-5 | Demo seed (staff `desk`/`nook-demo`) is loaded in every environment, incl. the Docker image | risk | Recorded as limitation (synthetic test env only); production would need a `demo` profile |
| NOOK-5 | Inactive rooms can be booked via the API (same as DEF-04) | gap | NOOK-19 (member kit M-3) |
| NOOK-7 | Javadoc says "up to and including the start minute", code compares instants (14:00:30 refused) | nit | SRS SR-11 wording fixed: "while now ≤ start" |
| NOOK-7 | Status checked before permission: another student gets 422 instead of 403 on a closed booking | nit | Recorded; behaviour kept, SRS lists the order |
| NOOK-11 | Block reason and owner inserted with `innerHTML` unescaped → script injection in the desk view | **bug (security)** | NOOK-21: escape all server text in `app.js` |
| NOOK-11 | "today" uses the browser time zone | nit | Recorded as limitation |
| NOOK-12 | `PostgresPersistenceIT` joins each future before creating the next → requests run one after another; the test cannot catch a race | **bug (test can't fail)** | NOOK-21: start all requests with a latch, then join |
| NOOK-12 | CI deploy step is labelled "automatic rollback" but `.deploy/current` never exists on a fresh runner, so there is nothing to roll back to; the rollback path is only exercised by the rollback-drill workflow | risk | NOOK-21: step renamed and a comment points to the rollback-drill workflow (DEF-12). *Corrected 16 Dec 2026: this row first said the job "passes the previous `:main` image", which the job never did.* The drill was run on GitHub on 15 Dec 2026 (run 49411962294, passed) |
| NOOK-14 | Quota race: two simultaneous requests by one student for *different* rooms both pass (room lock only) → 360 min | **bug** | NOOK-21: lock the owner row before the quota check + concurrent test |
| NOOK-14 | Time used before "end now" is forgotten by the quota | spec question | NOOK-21: ENDED_EARLY counts with its shortened end (decision recorded in change log) |
| NOOK-15 | An undecided pending lab booking keeps holding the lab after its start and nobody can release it | **bug** | NOOK-21: a pending booking whose start has passed no longer holds the room |
| NOOK-15 | Pending list (`start > now`) and approve (`now ≤ start`) disagree at the start instant | nit | NOOK-21: aligned |

Positive notes per item (abridged from the review): NOOK-2 half-open intervals consistent between
`TimeSlot` and the queries; NOOK-4 boundaries on both sides; NOOK-6 real latch-based concurrency test with
row count check; NOOK-8 both edges of end-now tested; NOOK-9 optimistic-lock conflict mapped to 409;
NOOK-10 blocks take the same room lock; NOOK-13 endpoint discovery; NOOK-14 exact quota boundary pinned
(caught FI-02); NOOK-15 DEF-02 fix correct, V3 expand-only.
