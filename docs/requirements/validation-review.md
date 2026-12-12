# Requirements validation review

Because the client role-player (Sinem Işık) is also a team member, the course asks for at least one
**independent** review of the requirements – by the instructor, a teaching assistant or another team.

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
