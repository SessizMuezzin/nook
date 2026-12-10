# Risk register

Reviewed at every checkpoint (weeks 3 and 6 in the reports). Owners follow the roles in the proposal:
1 Muhammet (flow keeper), 2 Sinem (client liaison), 3 Sema (pipeline owner), 4 Umut (requirements keeper).

| ID | Risk | Likelihood | Impact | Owner | Mitigation | Status (10 Dec 2026) |
|---|---|---|---|---|---|---|
| R-1 | Concurrent bookings slip through (two people get the same slot) | Medium | High | Sema | Row lock on the room (ADR-002) + parallel test + PostgreSQL test | **Mitigated** – ConcurrentBookingIT 5/5, FI-01 shows the test catches a missing lock |
| R-2 | CI or Docker setup eats a whole week | Medium | High | Sema | Pipeline on day 1, Docker in the same increment as the API | **Mitigated** – pipeline in NOOK-1, Docker/deploy in NOOK-12; first CI run on GitHub still to be observed |
| R-3 | Requirements stay vague because the client is simulated | High | Medium | Sinem | Frozen client brief; open questions with assumptions; independent review | **Open** – Q-01…Q-06 await client sessions; AI review done (14 findings), human review not yet |
| R-4 | Work piles up in Review | Medium | Medium | Muhammet | WIP 2 in Review; review before starting | **Open** – 21 stacked PRs wait for review (bottleneck B-1) |
| R-5 | One member ends up doing all the tests | **High** (was Low) | High | Muhammet | Each person owns a documented cycle | **Raised** – all 16 cycles come from one account with AI help (incl. kits M-1…M-4); members' own kits K-5…K-8 assigned |
| R-6 | Scope creep from "nice" features | Medium | Medium | Umut | Deferred list; trade-off rule | **Controlled** – recurring bookings, reminders, no-show penalty still deferred |
| R-7 | Rollback breaks because a migration is not backward compatible | Medium | High | Sema | Expand-only migrations, Flyway ignores future versions (ADR-005), rollback drill | **Mitigated in design**; drill to be run on GitHub |
| R-8 | Over-reliance on AI: members cannot defend the work | **High** | High | all | Member kits K-5…K-8, PR reviews of every change, AI-usage log, defense rehearsal | **Open – highest risk.** Independent reviews showed AI code had real defects (DEF-07…11) |
| R-9 | Hidden behaviour defects behind "verified" statuses | Medium | High | Umut | Independent review before each release; DoD rule 9 | **Mitigated for v0.3.0** – review 1 found 3, all fixed test-first |
