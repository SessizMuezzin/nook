# Risk register

Reviewed at every checkpoint (weeks 3 and 6 in the reports). Owners follow the roles in the proposal:
1 Muhammet (flow keeper), 2 Sinem (client liaison), 3 Sema (pipeline owner), 4 Umut (requirements keeper).

| ID | Risk | Likelihood | Impact | Owner | Mitigation | Status (20 Dec 2026, v1.0.0) |
|---|---|---|---|---|---|---|
| R-1 | Concurrent bookings slip through (two people get the same slot) | Medium | High | Sema | Row lock on the room (ADR-002) + parallel test + PostgreSQL test | **Closed** – row lock, ConcurrentBookingIT 5/5, FI-01 shows the test catches a missing lock |
| R-2 | CI or Docker setup eats a whole week | Medium | High | Sema | Pipeline on day 1, Docker in the same increment as the API | **Closed** – pipeline and rollback drill green for v1.0.0 |
| R-3 | Requirements stay vague because the client is simulated | High | Medium | Sinem | Frozen client brief; open questions with assumptions; independent review | **Closed late** – the role-played client answered in writing on 17 Dec (issue #32; answers drafted with AI, see `ai-usage.md`); independent review 2 on 19 Dec |
| R-4 | Work piles up in Review | Medium | Medium | Muhammet | WIP 2 in Review; review before starting | **Closed** – all PRs merged, median review wait 1.9 h (`flow-metrics.md`) |
| R-5 | One member ends up doing all the tests | **High** (was Low) | High | Muhammet | Each person owns a documented cycle | **Reduced** – every member owns one cycle (17, 18, 19, 22); most tests still come from one account with AI help |
| R-6 | Scope creep from "nice" features | Medium | Medium | Umut | Deferred list; trade-off rule | **Controlled** – recurring bookings, reminders and no-show tracking stayed deferred |
| R-7 | Rollback breaks because a migration is not backward compatible | Medium | High | Sema | Expand-only migrations, Flyway ignores future versions (ADR-005), rollback drill | **Closed** – two rollback drills passed (15 and 19 Dec), booking kept |
| R-8 | Over-reliance on AI: members cannot defend the work | **High** | High | all | Member kits K-5…K-8, PR reviews of every change, AI-usage log, defense rehearsal | **Open – highest risk.** Independent reviews showed AI code had real defects (DEF-07…11); demo rehearsal and defense preparation remain |
| R-9 | Hidden behaviour defects behind "verified" statuses | Medium | High | Umut | Independent review before each release; DoD rule 9 | **Reduced** – review 1 found 3 defects, all fixed test-first; review 2 (19 Dec) led to SRS 1.7 |
