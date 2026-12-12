# Use of AI assistance

The course allows assistance if its purpose and important outputs are recorded, results are verified and
substantial corrections are identified (§ Responsible use of assistance). This is our record.

| Area | What the AI assistant (Claude, Anthropic) did | What the team verifies / must verify |
|---|---|---|
| Proposal | Structured and drafted the proposal text | Team reviewed and edited it before submission |
| Code | Wrote the application code and tests of NOOK-1…NOOK-15 test-first, running every RED and GREEN step for real; commits carry `Co-Authored-By: Claude` | Members review every PR before merging (`review-guide.md`) and each member does their own TDD cycle (M-1…M-4) |
| Evidence | Ran the tests, fault injections and UI walkthroughs and saved their raw output; wrote `tools/tdd_index.py` so the TDD index is generated from that output | Reviewers spot-check evidence files against the commits |
| Documents | Drafted SRS, UML, change log, policies, reports | Requirements keeper reviews; client role-player confirms Q-01…Q-04 in real sessions |

## Corrections made during the work (examples)
- A commit hash was written by hand into the change log and was wrong; it was replaced with real hashes and
  the TDD index is now generated from git instead (lesson: never type evidence by hand).
- The review table first assigned the stacked PRs to their own author; GitHub does not allow that, so the
  reviewers were reassigned.
- `SecurityNfrIT` had a wrong sanity bound (DEF-03).

## What the AI did not do
- No client sessions, meetings, reviews or pipeline runs were invented. Sections that need them are empty
  templates marked "fill in".
- Commit dates were not changed; the history shows when the work was really done.

## Statement for the report (agreed by the team – edit if your use differs)
> We used an AI assistant (Claude) to write most of the code, tests and first drafts of the documents.
> All tests, fault injections and pipeline runs are real runs. Every change was reviewed by a team member
> before merging, and each member implemented one rule test-first on their own. We can explain the
> requirements, the tests and the pipeline in our own words.
