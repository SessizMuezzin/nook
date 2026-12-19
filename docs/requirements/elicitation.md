# Elicitation records

The course asks for at least two complementary techniques, one with direct stakeholder interaction.
We use **(1) structured interviews with the role-played client** and **(2) document analysis** of the
written sources. Prototype evaluation (3) starts once a working increment exists.

---

## Technique 1 – Interviews with the simulated client (direct interaction)

> **Session record (late – written session):** Held as a **written role-played client session on
> 17 Dec 2026** (Sinem Işık as client; recorded in GitHub issue #32), following the team meeting and
> demo on 16 Dec 2026. This session took place late, after implementation had already started; this
> is intentionally documented rather than hidden. See also `../process/meetings.md` and
> `../process/ai-usage.md`.

### Interview 1 – prepared questions (week 1; answered late in writing on 17 Dec 2026)

| # | Question | Purpose | Answer given | Requirement candidate |
|---|---|---|---|---|
| I1-1 | Walk us through what happens today when a group wants a room. | Current process, pain points | The group comes to the desk and asks for a free room. Desk staff check the paper list and write their name down if a room is free. Queues form during busy hours. | UR-01, UR-05 |
| I1-2 | What goes wrong most often with the paper sheet? | Prioritise | Clashes: two groups are written into the same slot. Entries get erased or become unreadable. It is unknown who fails to show up, so rooms are held unnecessarily. | SR-03, UR-03 |
| I1-3 | What are the opening hours, and are they the same every day? | Domain rule | 08:00–22:00, the same every day. | SR-04 |
| I1-4 | What is the shortest and the longest booking you accept? Why? | Domain rule | Minimum 30 minutes, maximum 3 hours. If bookings were longer, a few groups would hold the room all day. | SR-05 |
| I1-5 | How far ahead may students book? | Domain rule | At most 14 days ahead. When booked earlier, most bookings are forgotten. | SR-08 |
| I1-6 | Who may cancel a booking? Until when? | Authority + deadline (Q-01) | The owner and desk staff, until the start time. If desk staff cancel someone else's booking, they should write a reason. | SR-11, SR-21 |
| I1-7 | A group leaves 50 minutes early – what should happen to the rest of the slot? | Cancel vs. end early | The booking should be able to be ended early so the remaining time is freed for others. | SR-12 |
| I1-8 | What should the desk see on one screen? | Admin view | All bookings for the day, who is in which room, pending lab requests, and closed rooms (blocks). | SR-13 |
| I1-9 | How do cleaning and events close a room today? | Blocks | Currently a paper note is hung on the door. In the system, a block with a reason should be placed for that time range. | SR-14 |
| I1-10 | Do labs work the same way as study rooms? | Room types (later CR-02) | No. Labs are scarce, so they should require staff approval. | SR-17 |

| Field | Value |
|---|---|
| Date | 17 Dec 2026 (written client session, GitHub issue #32; held late, after the 16 Dec 2026 team meeting) |
| Participants | Sinem Işık (role-played client), Sema Çakıcı (requirements recorder, async via GitHub issue #32); Muhammet Gülden mentioned in issue #32 |
| Findings | Paper sheets cause double bookings, erased/unreadable entries, queues at peak hours, and unknown no-shows. Labs need approval due to scarcity. Staff actions (cancellation, blocks) need reasons. |
| Decisions | Confirmed 08:00–22:00 daily hours, 30 min – 3 h duration, 14-day horizon, cancel until start minute (then end early), staff reason on cancelling another user's booking, single desk view contents, reasoned blocks, and lab approval. |
| New open questions | No-show tracking (deferred, Q-05) and email/notifications to students (post-MVP gap noted by the client). |

### Interview 2 – prototype walk-through (week 2–3; answered late in writing on 17 Dec 2026)
Show the running page (`docs/screenshots/`), let the client book, cancel and end a booking.

| # | Observation focus | What happened | Resulting change / requirement |
|---|---|---|---|
| I2-1 | Can the client find a free room without help? | Yes – found a free room unaided using the day table. | None (SR-01, SR-02 confirmed) |
| I2-2 | Is the error text for a clash understandable? | Yes – understandable; states which room is occupied. | None (SR-03 confirmed) |
| I2-3 | Does the desk view answer "who is in B-2 now?" | Yes – visible on the day view together with the owner. | None (SR-13 confirmed) |
| I2-4 | Reaction to the quota and lab approval (CR-01, CR-02) | 240 minutes per day is fair; lab approval is what the client wanted. | CR-01 (240 min quota) and CR-02 (lab approval) confirmed |

| Field | Value |
|---|---|
| Date | 17 Dec 2026 (written client session, GitHub issue #32; held late, after the 16 Dec 2026 demo meeting) |
| Participants | Sinem Işık (role-played client), Sema Çakıcı (requirements recorder, async via GitHub issue #32) |
| Findings | Overall MVP satisfies the client's needs. Missing items noted by the client: no-show tracking and sending email/notifications to students. |
| Decisions | Confirmed Q-01…Q-04 and Q-06; deferred Q-05. Accepted CR-05, CR-07, CR-08, CR-09, and CR-10 (new work item: **NOOK-37** – staff must give a reason when ending another user's booking early). |
| New open questions | Post-MVP candidates: no-show tracking (Q-05) and student email/notifications. |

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
