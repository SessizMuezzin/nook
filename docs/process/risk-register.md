# Risk register

Reviewed at every checkpoint (weeks 3 and 6 in the reports). Owners follow the roles in the proposal:
1 Muhammet (flow keeper), 2 Sinem (client liaison), 3 Sema (pipeline owner), 4 Umut (requirements keeper).

| ID | Risk | Likelihood | Impact | Owner | Mitigation | Status (10 Dec 2026) |
|---|---|---|---|---|---|---|
| R-1 | Concurrent bookings slip through (two people get the same slot) | Medium | High | Sema | Row lock on the room (ADR-002) + parallel test + PostgreSQL test | **Mitigated** – ConcurrentBookingIT 5/5, FI-01 shows the test catches a missing lock |
| R-2 | CI or Docker setup eats a whole week | Medium | High | Sema | Pipeline on day 1, Docker in the same increment as the API | **Mitigated** – pipeline in NOOK-1, Docker/deploy in NOOK-12; first CI run on GitHub still to be observed |
| R-3 | Requirements stay vague because the client is simulated | High | Medium | Sinem | Frozen client brief; open questions with assumptions; independent review | **Open** – Q-01…Q-04 await client sessions; independent review not done yet |
| R-4 | Work piles up in Review | Medium | Medium | Muhammet | WIP 2 in Review; review before starting | **Open / now the main risk** – 15 stacked PRs wait for review (see bottleneck B-1 in the reports) |
| R-5 | One member ends up doing all the tests | **High** (was Low) | High | Muhammet | Each person owns a documented cycle | **Raised** – cycles 1–9 come from one account with AI help; member kits M-1…M-4 assigned |
| R-6 | Scope creep from "nice" features | Medium | Medium | Umut | Deferred list; trade-off rule | **Controlled** – recurring bookings, reminders, no-show penalty still deferred |
| R-7 | Rollback breaks because a migration is not backward compatible | Medium | High | Sema | Expand-only migrations, Flyway ignores future versions (ADR-005), rollback drill | **Mitigated in design**; drill to be run on GitHub |
| R-8 | Over-reliance on AI: members cannot defend the work | **High** | High | all | Member kits, PR reviews of every change, AI-usage log, defense rehearsal | **Open** |
