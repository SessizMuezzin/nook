# Pull request and review guide

Course rule (§6): every normal feature or bug-fix request is reviewed by **another member** before it is
merged; for paired work a third member reviews. Comments should be about behaviour, requirements, tests
or maintainability – a bare "LGTM" is weak evidence.

## Policy
- `main` is protected: merge only through a pull request, with the `Build and test` check green and
  **1 approving review from someone who did not write the code**.
- Branch names start with the work item: `NOOK-12-docker-deploy`. Commit messages start with it too.
- Merge with **"Create a merge commit"**. Never squash or rebase-merge: RED commits and evidence hashes
  must stay in history.
- Emergency exception (e.g. broken `main` before a demo): merge, write `EMERGENCY` in the PR, and get the
  review within 24 hours. Record it in `defect-log.md`.

## Reviewer checklist (copy into your review)
```
- [ ] The PR names its work item and requirement IDs (SR-xx / CR-xx).
- [ ] For a rule: there is a RED commit before the GREEN commit, with evidence/tdd/**/red.txt failing on an assertion.
- [ ] Tests cover the boundary (e.g. exactly 22:00, exactly 240 min) and at least one refusal case.
- [ ] Error responses use an existing ViolationCode or add one to the SRS decision table.
- [ ] SRS / traceability / change log updated if behaviour changed.
- [ ] No credentials or real personal data; only synthetic records.
- [ ] CI is green; I ran `mvnw verify` locally (or read the CI report).
- [ ] Rule about time: what happens after the start / after the end? (DEF-07, DEF-08)
- [ ] Rule about one person or one room: what if two requests arrive at once? (DEF-09)
- [ ] Does the page call a changed endpoint? Then the UI walkthrough was run (DEF-06).
- [ ] Server text shown in the page is escaped (DEF-10).
- [ ] One concrete comment about behaviour, tests or maintainability.
```

## Reviews already done
- **AI code review** of NOOK-2…NOOK-15 by an independent agent (not a member): findings and actions in
  `reviews/ai-review-NOOK-2-to-15.md`; all bugs were fixed in NOOK-21. It does **not** replace the member
  reviews required by the course.

## Pull requests already waiting for review
The work items NOOK-1 … NOOK-21 were written with AI assistance on a chain of branches (each branch
starts where the previous one ends). They are opened as a **stack of pull requests**; review and merge
them **in order** (NOOK-1 first). When a PR is merged, GitHub retargets the next one to `main`.
Reviewer suggestion so everyone reviews code they did not write:

These PRs are opened from Muhammet Gülden's account, and GitHub does not let an author approve their
own PR, so the other three members review them:

| PRs | Reviewer |
|---|---|
| NOOK-1 – NOOK-5 (setup, time rules, booking API) | Umut Türk |
| NOOK-6 – NOOK-10 (concurrency, cancel, end now, endpoints, availability) | Sema Çakıcı |
| NOOK-11 – NOOK-16 (web page, Docker/CI, NFR, CR-01, CR-02, documents) | Sinem Işık |
| NOOK-17 – NOOK-21 (capacity, cancel reason, closed room, own overlap, review fixes) | Umut Türk + Sema Çakıcı |

**What actually happened** (from the GitHub reviews; the plan above was changed during the work – review of PR #15):

| PRs | Items | Reviewed by |
|---|---|---|
| #1 – #8 | NOOK-2 … NOOK-9 | Sinem Işık |
| #9 – #15 | NOOK-10 … NOOK-16 | Umut Türk (review comments, AI-assisted – `ai-usage.md`) |
| #16 – #20 | NOOK-17 … NOOK-21 | Sema Çakıcı |
| #21, #22, #24, #25 | NOOK-26, NOOK-27, transfer PRs | Sinem Işık |
| #23 | transfer of NOOK-16 into `main` (stacked-PR fix) | merged without a separate review |
| #26 | NOOK-22 (kit K-5, Muhammet) | Sinem Işık |
| #27, #28, #29 | NOOK-23, NOOK-25, NOOK-24 (kits K-6, K-8, K-7) | Muhammet Gülden (drafts by Claude – `ai-usage.md`) |
| #30 | NOOK-29 (review findings, written by Claude) | Umut Türk, **after** the merge |
| #31 | NOOK-29 (suggestions of PR #27, written by Claude) | Sinem Işık |
| #33 | NOOK-30 (usability test, Sinem) | merged without a member review; AI check (Claude) after the merge |

A review must be a real reading of the change. If you find a problem, request changes – that is
useful evidence (defect log, process improvement).
