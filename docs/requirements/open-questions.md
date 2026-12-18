# Open questions and working assumptions

When the simulated client cannot answer, the question is logged here with the assumption the team
works under until it is answered. Nothing here is presented as a client statement.

| ID | Question | Asked | Working assumption (implemented) | Affects | Answer / decision |
|---|---|---|---|---|---|
| Q-01 | Is cancelling at exactly the start minute still a cancellation? | prepared for interview 1 | Yes – cancel allowed while `now ≤ start`; after that only end-now | SR-11, A-02 | **Confirmed (17 Dec 2026, issue #32):** Yes – cancelling at the exact start minute still counts as a cancellation; afterwards "end early" should be used. *(closed)* |
| Q-02 | How many hours per student per day is a "fair share"? | prepared for interview 2 | 240 minutes per calendar day (configurable `nook.rules.daily-quota-minutes`) | SR-16, A-04 | **Confirmed (17 Dec 2026, issue #32):** Yes – 240 minutes per day is fair. *(closed)* |
| Q-03 | Do desk-staff bookings follow the quota and lab approval? | prepared for interview 2 | No – staff are exempt from both | SR-16, SR-17, A-03 | **Confirmed (17 Dec 2026, issue #32):** Yes – desk staff are exempt from both the quota and lab approval. *(closed)* |
| Q-04 | What happens to a lab request nobody decides before it starts? | prepared for interview 2 | It lapses: it can no longer be approved and frees the lab (SR-22) | SR-18, SR-22, A-05 | **Confirmed (17 Dec 2026, issue #32):** Yes – an undecided request lapses at its start time and frees the lab. *(closed)* |
| Q-06 | Do you agree with the team's rules CR-03: group must fit the room; staff give a reason when cancelling; one student one room at a time? | prepared for interview 2 | Implemented (v0.3.0), confirmation pending | SR-20, SR-21, SR-24 | **Confirmed (17 Dec 2026, issue #32):** Approved all three rules (group must fit room capacity, staff give a reason when cancelling, one student holds one room at a time). *(closed)* |
| Q-05 | Should a no-show be penalised? | proposal | Deferred feature, not in the MVP | — | **Deferred (17 Dec 2026, issue #32):** Not for now – kept for after the MVP (noted by the client as a missing post-MVP item alongside email/notifications). *(deferred)* |
