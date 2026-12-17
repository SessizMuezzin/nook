# Usability test (NFR-06)

> **Done on 17 Dec 2026 with real participants:** nobody from the team, 3 students who had not seen
> Nook. Rule for this test: record the real times; if the target is missed, that is a finding, not a failure of the report.

**Target (NFR-06):** each participant completes the task in **≤ 2 minutes** with **≤ 1 error**.

**Setup:** run the application (`docs/operations/setup-guide.md`), open http://localhost:8080, sign in
details on a card: user `mert`, password `nook-demo`. One observer with a stopwatch; do not help.

**Task card (give only this):**
> "Book any study room for 2 hours tomorrow afternoon. Then cancel the booking."

**Error =** a wrong click that needs undoing, a rejected request, or asking the observer for help.

| Participant (initials only) | Date | Time (mm:ss) | Errors | Done? | Comment / where they hesitated |
|---|---|---|---|---|---|
| P1 – A.N.G. | 17 Dec 2026 | 01:30 | 0 | yes | No hesitation |
| P2 – E.I. | 17 Dec 2026 | 02:30 | 0 | yes | No hesitation; over the time target |
| P3 – B.U. | 17 Dec 2026 | 04:00 | not counted | yes | Hesitated when cancelling the booking |

**Observers:** Umut Türk and Sinem Işık (stopwatch). Participants are students outside the team who had not
seen Nook before.

**Result:** 1 of 3 within target → **NFR-06 not met.** P2 finished without hesitation but over 2 minutes;
P3 needed twice the target and hesitated at the cancel step. The observers recorded no errors for P1 and P2;
P3's errors were not counted, so only P3's time is used for the result. **Change made because of the test:**
none yet. Finding: one of three participants hesitated at the cancel step, so it is a candidate improvement
for after the MVP; why P2 was over the target was not recorded.

**Screenshot of the session (optional):** none taken.
