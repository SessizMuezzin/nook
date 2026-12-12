# Requirements validation review

Because the client role-player (Sinem Işık) is also a team member, the course asks for at least one
**independent** review of the requirements – by the instructor, a teaching assistant or another team.

## Review 1 – 10 Dec 2026, independent AI agent (SRS 1.2)
> Performed by an AI agent (Claude) that had not written the requirements and was given only the
> requirement documents and read access to the code. Real findings, but **not** the instructor or another
> team – the course-required human review is Review 2 below.

| # | Finding | Severity | Action (SRS 1.3 / work item) |
|---|---|---|---|
| 1 | A-05 says an undecided lab request "lapses", but the code keeps it PENDING after its start: it blocks the lab, counts towards the quota and nobody can release it | major | **defect** → NOOK-21 fix + new SR-22; A-05 now implemented |
| 2 | SR-16 implies ENDED_EARLY counts, code drops it completely – a student can end early and rebook | major | **defect** → NOOK-21: ended-early bookings count with their shortened end |
| 3 | Quota checked under the room lock only: one student, two simultaneous requests for different rooms → over 240 min | major | **defect** → NOOK-21: owner row locked; concurrent test |
| 4 | SR-18 "before its start" vs F-3/code `now ≤ start` | major | SR-18 reworded "while now ≤ start" |
| 5 | SR-11 "start minute" but code compares instants (14:00:30 refused) | minor | SR-11 reworded |
| 6 | SR-04 "inclusive of both bounds" suggests a 22:00 start | minor | SR-04 reworded (start ≥ 08:00, end ≤ 22:00) |
| 7 | SR-08 boundary vague (code compares dates) | minor | SR-08 example added |
| 8 | PAST and room "active" not defined | minor | glossary extended |
| 9 | Precedence of competing error codes not stated (SR-11, SR-12, SR-14) | minor | precedence + 403 for SR-12 + SR-14 codes added |
| 10 | F-1 pre-condition "interval is free" is checked, not assumed; SR-03↔SR-10 circular; SR-09 lacks HTTP status | minor | fixed |
| 11 | BR-01…BR-11 cited but no BR list exists; NFRs lack sources; OR-02/NFR-05 duplicate | major | §6.0 business-rule table added; NFR sources added; OR-02 refers to NFR-05 |
| 12 | NFR-01 single client, runner unspecified; NFR-04 "keeping the data" unmeasurable; NFR-06 error undefined | minor | NFR-01/04/06 sharpened |
| 13 | Room inventory missing; "who is in the lab" (goal 5) only partly covered; quota per student lets a group stack quotas | minor | inventory added as domain data; goal 5 → SR-13 day view (owner of each booking); group loophole recorded as limitation |
| 14 | A-02…A-05 unanswered but dependent SRs marked "verified"; A-01 over-claims confirmation | major | status "verified (assumption)" for SR-11, SR-16…18 until the client answers; A-01/A-03 reworded |

**Verdict of the reviewer (summary):** well structured, nearly every SR has an error code and a test and the
decision table matches the code; not to be signed off before #1–#4, #11, #14 are fixed. Three findings were
real behaviour defects hidden behind "verified" statuses. → Lesson L-05 in `../process/defect-log.md`.

## Review 2 – human reviewer (required)
> **To be completed with the real reviewer.** Do not fill in findings that were not given.

**Screenshot / photo of the review:** `[ PASTE SCREENSHOT – validation review ]`

| Field | Fill in |
|---|---|
| Date | |
| Reviewer (name, role) – not a Nook team member | |
| Version reviewed | SRS 1.2 |

## Checklist given to the reviewer
| # | Question | Finding (reviewer) | Action / requirement changed |
|---|---|---|---|
| V-1 | Is every SR testable (clear pass/fail)? | | |
| V-2 | Are any two requirements in conflict? | | |
| V-3 | Are the boundaries clear (22:00, 180 min, day 14, 240 min, start minute)? | | |
| V-4 | Does every SR trace to a UR or a change request? | | |
| V-5 | Are the NFRs measurable (number, unit, conditions)? | | |
| V-6 | Is anything the client said missing? (compare with `client-brief.md`) | | |
| V-7 | Are the assumptions A-01…A-05 acceptable or must they be confirmed first? | | |

## Self-check done by the team before the review (10 Dec 2026)
- Every SR has at least one automated test (traceability matrix) except NFR-06 (usability, needs people).
- One gap found by code reading: the requirements do not say what happens with an inactive room (DEF-04 →
  member kit M-3).
