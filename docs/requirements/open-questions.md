# Open questions and working assumptions

When the simulated client cannot answer, the question is logged here with the assumption the team
works under until it is answered. Nothing here is presented as a client statement.

| ID | Question | Asked | Working assumption (implemented) | Affects | Answer / decision (fill in) |
|---|---|---|---|---|---|
| Q-01 | Is cancelling at exactly the start minute still a cancellation? | prepared for interview 1 | Yes – cancel allowed while `now ≤ start`; after that only end-now | SR-11, A-02 | |
| Q-02 | How many hours per student per day is a "fair share"? | prepared for interview 2 | 240 minutes per calendar day (configurable `nook.rules.daily-quota-minutes`) | SR-16, A-04 | |
| Q-03 | Do desk-staff bookings follow the quota and lab approval? | prepared for interview 2 | No – staff are exempt from both | SR-16, SR-17, A-03 | |
| Q-04 | What happens to a lab request nobody decides before it starts? | prepared for interview 2 | It lapses: it can no longer be approved and frees the lab (SR-22) | SR-18, SR-22, A-05 | |
| Q-06 | Do you agree with the team's rules CR-03: group must fit the room; staff give a reason when cancelling; one student one room at a time? | prepared for interview 2 | Implemented (v0.3.0), confirmation pending | SR-20, SR-21, SR-24 | |
| Q-05 | Should a no-show be penalised? | proposal | Deferred feature, not in the MVP | — | |
