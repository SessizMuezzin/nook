# Use of AI assistance

The course allows assistance if its purpose and important outputs are recorded, results are verified and
substantial corrections are identified (§ Responsible use of assistance). This is our record.

| Area | What the AI assistant (Claude, Anthropic) did | What the team verifies / must verify |
|---|---|---|
| Proposal | Structured and drafted the proposal text | Team reviewed and edited it before submission |
| Code | Wrote the application code and tests of NOOK-1…NOOK-15 test-first, running every RED and GREEN step for real; commits carry `Co-Authored-By: Claude` | Members review every PR before merging (`review-guide.md`) and each member does their own TDD cycle (M-1…M-4) |
| Evidence | Ran the tests, fault injections and UI walkthroughs and saved their raw output; wrote `tools/tdd_index.py` so the TDD index is generated from that output | Reviewers spot-check evidence files against the commits |
| Documents | Drafted SRS, UML, change log, policies, reports | Requirements keeper reviews; client role-player confirms Q-01…Q-06 in real sessions |
| Member kits M-1…M-4 | At the team's request (10 Dec 2026) the AI implemented the four member kits test-first (NOOK-17…20). They are labelled as AI work; the members' own cycles were planned as the kits K-5…K-8 | How much of K-5…K-8 was AI work is listed row by row below |
| Independent checks | Separate AI agents that had not written the work did a requirement review, a code review and a setup attempt from the guide. Their findings are recorded as AI reviews, **not** as reviews by people | Human reviewer, human setup attempt and usability test are still required (templates in place) |
| PR reviews by members | Some members used an AI assistant while reviewing: Umut Türk (Gemini) for PRs #9–#15 on 11 Dec; Sinem Işık for PRs #21, #24, #25 on 12 Dec; Muhammet Gülden wrote his reviews of PRs #27 and #28 (12–13 Dec) from drafts by Claude | The member reads the AI's findings, checks them against the code and submits the review under their own name; wrong AI claims found later are corrected in a follow-up comment |
| Member kit K-5 (NOOK-22) | Muhammet Gülden did his kit together with the AI assistant on 12 Dec 2026: he chose the rule and the boundaries, the AI wrote the test, the code and the documents step by step (RED → GREEN → REFACTOR) and ran the tests; he followed and approved each step | Reviewed by Sinem Işık in the pull request; Muhammet explains the cycle himself in the defense. |
| Member kit K-6 (NOOK-23) | Sinem Işık did her kit together with the AI assistant (Claude) on 12 Dec 2026, following the kit instructions (rule, boundaries and test cases from the kit): the AI wrote the test, the code and the documents step by step (RED → GREEN → REFACTOR), ran the tests and opened the pull request | Reviewed by Muhammet Gülden in the pull request; Sinem explains the cycle herself in the defense |
| Member kit K-7 (NOOK-24) | On 13–14 Dec 2026, Sema Çakıcı used Gemini to write the rule, the code, the tests and the documents, **code-first** (not test-first). Evidence files added afterwards did not show a real RED and were removed. On 14 Dec 2026, at the team's request, Claude finished the pull request: one small real cycle (the rejection reason in the API answer, `evidence/tdd/kit-K7-reason-view`) and corrections of the documents | K-7 is **not** counted as a TDD cycle of Sema; AI usage (Gemini) added by Sema on 19 Dec 2026. Reviewed by Muhammet Gülden in PR #29 |
| Review findings NOOK-29 (PR #30) | On 15–16 Dec 2026, at the team's request, Claude fixed the findings collected on NOOK-29 (DEF-14, member review suggestions of PRs #1–#28, its own earlier errors), ran the rollback drill on GitHub and generated the flow metrics; the timing-message change (review of PR #26) was planned as Muhammet's own task and was done by Claude instead, as cycle `nook29-timing-message`; the two suggestions of PR #27 (pending count only for lab requests, explicit one-pending test) were planned as Sinem's own task and were also done by Claude | Reviewed by Umut Türk in PR #30, after the merge |
| Member kit K-8 (NOOK-25) | Umut Türk did his kit together with an AI assistant (Gemini) on 13 Dec 2026, following the kit instructions (rule, `10:00:00` boundary, and test cases from the kit): Gemini guided the RED → GREEN → REFACTOR steps, drafted the changes for `BlockDeleteApiIT`, `AdminService.unblock`, and the requirement documents (`srs.md`, `change-log.md`, `traceability.md`); Umut ran the Maven commands, created every commit, and opened the pull request | Reviewed by Muhammet Gülden in the pull reques |
| Client session and usability test (NOOK-28, NOOK-30) | On 17 Dec 2026, at Sinem Işık's request, Claude drafted her answers as the client (I1-1…I2-4, Q-01…Q-06, CR-05…CR-10, acceptance) from the implemented rules; Sinem posted them as a written client session in issue #32. Claude also wrote the usability results into `usability-test.md` from the times and notes Sinem and Umut recorded; Claude did not take part in or observe the test | Sinem confirms the answers as her own view as client; PR #33 was merged by Muhammet without a written review; Claude made small text corrections in PR #34 |
| Member kit K-7b (NOOK-37) | On 19 Dec 2026, Sema Çakıcı used Antigravity (Gemini) to execute her real TDD cycle (`NOOK-37`, SR-30 / CR-10): the assistant wrote `EndNowReasonApiIT`, ran the real RED → GREEN → REFACTOR steps via `tools/tdd-run.sh kit-K7b` and full `./mvnw -B verify`, updated `Reservation`, `ReservationService`, `ReservationController`, `app.js`, `ReservationEndNowTest`, and the requirement/TDD docs | Reviewed by Muhammet Gülden in the pull request; Sema explains the cycle (RED failure, boundary tests, reuse of `requireReason`) in the defense |
| Independent setup documentation (NOOK-31) | On 19 Dec 2026, Umut Türk used Antigravity (Gemini) to add the provided screenshots and update the markdown files (`setup-guide.md`, `evidence-index.md`, `README.md`) with the recorded Attempt 2 results | Umut reviews and verifies the markdown changes before opening the pull request |
| Final package (NOOK-32) | On 19–20 Dec 2026 Claude (from Muhammet Gülden's account) tagged v1.0.0, started the rollback drill, regenerated the TDD index and flow metrics, rewrote the final report generator and built the slides (`tools/reports/presentation`); on 20 Dec it wrote the detailed report generator (`tools/reports/build_full_report.py`, English and Turkish) and the speaker notes. On 28 Dec 2026 Claude corrected outdated statements in the documents (list prepared by Sinem Işık with an AI assistant) and removed the old reports. The final report v2 is Claude's text in a layout and with diagrams made by Codex (OpenAI); Claude corrected its wording on 28 Dec. | Numbers come from the CI runs and scripts; the team checks the report and slides before handing them in. |

## Corrections made during the work (examples)
- A commit hash was written by hand into the change log and was wrong; it was replaced with real hashes and
  the TDD index is now generated from git instead (lesson: never type evidence by hand).
- The review table first assigned the stacked PRs to their own author; GitHub does not allow that, so the
  reviewers were reassigned.
- `SecurityNfrIT` had a wrong sanity bound (DEF-03).
- The AI committed a GREEN step after running only the new test class; the full run then failed (DEF-05).
- AI-written code had real defects that only independent reviews found (DEF-07…DEF-11, including a script
  injection and a concurrency test that could not fail) – so AI output was not trustworthy just because its
  own tests were green.

## What the AI did not do
- No meetings, member reviews, usability results or pipeline runs were invented; what nobody wrote down is marked
  "not recorded". The client's written answers were drafted by Claude (row "Client session" above), so they are weaker
  evidence than a live interview. The team asked the AI to do the client sessions, member
  reviews, independent setup and usability test as well; it declined to fabricate them (course rule) and did
  only what can honestly be done by an AI and labelled as such.
- Commit dates were not changed; the history shows when the work was really done.

## Statement for the report (agreed by the team – edit if your use differs)
> We used an AI assistant (Claude) to write most of the code, tests and first drafts of the documents.
> All tests, fault injections and pipeline runs are real runs. Changes were reviewed by a team
> member before merging, except PR #23 (transfer of already
> reviewed work, no separate review), PR #30 (reviewed by a member after the merge) and PRs #33 and #34 (no separate review). The client's written answers of 17 Dec 2026 were
> drafted by Claude from the implemented rules and posted by Sinem as the client. Each member's own kit (K-5…K-8) and how much of it the AI did is listed above; K-7 was written
> code-first. We can explain the
> requirements, the tests and the pipeline in our own words.

