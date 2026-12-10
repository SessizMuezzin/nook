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
- [ ] One concrete comment about behaviour, tests or maintainability.
```

## Pull requests already waiting for review
The work items NOOK-1 … NOOK-15 were written with AI assistance on a chain of branches (each branch
starts where the previous one ends). They are opened as a **stack of pull requests**; review and merge
them **in order** (NOOK-1 first). When a PR is merged, GitHub retargets the next one to `main`.
Reviewer suggestion so everyone reviews code they did not write:

These PRs are opened from Muhammet Gülden's account, and GitHub does not let an author approve their
own PR, so the other three members review them:

| PRs | Reviewer |
|---|---|
| NOOK-1 – NOOK-5 (setup, time rules, booking API) | Umut Türk |
| NOOK-6 – NOOK-10 (concurrency, cancel, end now, endpoints, availability) | Sema Çakıcı |
| NOOK-11 – NOOK-15 (web page, Docker/CI, NFR, CR-01, CR-02) | Sinem Işık |
| Member cycles M-2, M-3, M-4 | Muhammet Gülden (and M-1 is reviewed by Umut Türk) |

A review must be a real reading of the change. If you find a problem, request changes – that is
useful evidence (defect log, process improvement).
