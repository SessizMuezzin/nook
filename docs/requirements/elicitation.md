# Elicitation records

The course asks for at least two complementary techniques, one with direct stakeholder interaction.
We use **(1) structured interviews with the role-played client** and **(2) document analysis** of the
written sources. Prototype evaluation (3) starts once a working increment exists.

---

## Technique 1 – Interviews with the simulated client (direct interaction)

> **To be completed by the team after each real session.** Fill in date, participants, the answers
> actually given and the decisions. Do not fill in answers that were not given; put them in
> `open-questions.md` instead. Attach the meeting screenshot in `../process/meetings.md`.

### Interview 1 – prepared questions (week 1)

| # | Question | Purpose | Answer given (fill in) | Requirement candidate |
|---|---|---|---|---|
| I1-1 | Walk us through what happens today when a group wants a room. | Current process, pain points | | UR-01, UR-05 |
| I1-2 | What goes wrong most often with the paper sheet? | Prioritise | | SR-03, UR-03 |
| I1-3 | What are the opening hours, and are they the same every day? | Domain rule | | SR-04 |
| I1-4 | What is the shortest and the longest booking you accept? Why? | Domain rule | | SR-05 |
| I1-5 | How far ahead may students book? | Domain rule | | SR-08 |
| I1-6 | Who may cancel a booking? Until when? | Authority + deadline (Q-01) | | SR-11 |
| I1-7 | A group leaves 50 minutes early – what should happen to the rest of the slot? | Cancel vs. end early | | SR-12 |
| I1-8 | What should the desk see on one screen? | Admin view | | SR-13 |
| I1-9 | How do cleaning and events close a room today? | Blocks | | SR-14 |
| I1-10 | Do labs work the same way as study rooms? | Room types (later CR-02) | | SR-17 |

| Field | Value (fill in) |
|---|---|
| Date | |
| Participants | |
| Findings | |
| Decisions | |
| New open questions | |

### Interview 2 – prototype walk-through (week 2–3)
Show the running page (`docs/screenshots/`), let the client book, cancel and end a booking.

| # | Observation focus | What happened (fill in) | Resulting change / requirement |
|---|---|---|---|
| I2-1 | Can the client find a free room without help? | | |
| I2-2 | Is the error text for a clash understandable? | | |
| I2-3 | Does the desk view answer "who is in B-2 now?" | | |
| I2-4 | Reaction to the quota and lab approval (CR-01, CR-02) | | |

---

## Technique 2 – Document analysis (performed, 10 Dec 2026)

Documents analysed: the client brief (`client-brief.md`), the team proposal (§1–§4) and the course guide
§13 Topic 1. The library's paper sheet does not exist (simulated client), so it was **not** analysed;
we do not claim otherwise.

| Source statement | Finding | Requirement candidate | Status |
|---|---|---|---|
| Brief: "No more two groups at the same door" | Overlap must be impossible, including at the same moment | SR-03, SR-09 | approved → implemented |
| Brief rules table: 08:00–22:00, 30 min – 3 h, two weeks | Precise bounds → boundary tests at 08:00, 22:00, 30, 180 min, day 14/15 | SR-04, SR-05, SR-08 | approved → implemented |
| Proposal rule "Touching is fine: 10–11 and 11–12" | Intervals are half-open | SR-03 | approved → implemented |
| Proposal scenario "cancellation refused after start, offers *end now*" | Two different operations with different time windows | SR-11, SR-12 | approved; boundary minute → Q-01 |
| Brief: "one screen for the desk" | Day view must include cancelled/ended bookings so the desk can explain what happened | SR-13 | approved → implemented |
| Proposal: cleaning staff "affected, not users" | Represent them through blocks created by the desk | SR-14 | approved → implemented |
| Proposal: "two students ask for the last slot at the same moment" | Needs a locking strategy, not only a check | SR-09, ADR-002 | approved → implemented |
| Course guide Topic 1 change challenge: "booking quota or approval requirement for a resource category" | Two candidate changes | CR-01, CR-02 | approved by instructor's guide → implemented |
| Brief: "Labs are expensive and supervised" | Supports CR-02 choice of labs as the category | CR-02 | consistent |

### Conflicts found and how they were resolved
| Conflict | Between | Resolution | Record |
|---|---|---|---|
| Long bookings (students) vs. fair share (administrator) | Student ↔ Administrator | Keep 3 h maximum (client rule) and add a daily quota (CR-01) instead of shortening the maximum | CR-01 |
| Desk override powers vs. administrator control | Desk ↔ Administrator | Desk may cancel/end/block, but not change rules; rules are configuration | SR-11, SR-14, A-03 |
| "Cancel" at the start minute: ambiguous | Proposal text | Allowed up to and including the start minute; afterwards only end-now | A-02, Q-01 |
