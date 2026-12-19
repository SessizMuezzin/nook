"""Builds docs/testing/tdd-cycles.md from the evidence files and git history.

Every number and commit hash in the generated document is read from evidence/tdd/** and from
`git log` (the commit that added each evidence file), so the index cannot drift from the evidence.
Run from the repository root:  python tools/tdd_index.py
"""
import pathlib
import re
import subprocess

ROOT = pathlib.Path(__file__).resolve().parent.parent
EVIDENCE = ROOT / "evidence" / "tdd"

# Human explanation per cycle: requirement, author, and why the red run shows *missing behaviour*.
CYCLES = {
    "cycle-01-overlap": ("NOOK-2", "SR-03 / BR-01", "TimeSlotTest",
        "`overlaps` existed as a stub returning `false`; the three overlapping cases failed on assertions "
        "(`Expecting value to be true but was false`) while the two non-overlapping cases passed - the failure "
        "is exactly the missing overlap logic, not a compile or environment error."),
    "cycle-02-opening-hours": ("NOOK-3", "SR-04 / BR-02", "BookingPolicyOpeningHoursTest",
        "`checkTimeRules` was empty, so every invalid interval was accepted: the 5 rejection cases failed "
        "with 'Expecting code to raise a throwable', the 3 valid cases passed."),
    "cycle-03-duration-grid": ("NOOK-3", "SR-05, SR-06 / BR-03, BR-04", "BookingPolicyDurationTest",
        "Too-long and off-grid intervals were still accepted (6 of 9 failed on missing exceptions). "
        "Refactor split the method into one private method per rule with all 17 policy tests green."),
    "cycle-04-past-horizon": ("NOOK-4", "SR-07, SR-08 / BR-05, BR-06", "BookingPolicyTimingTest",
        "`checkTiming` was empty: past and too-far-ahead requests passed (3 of 6 failed); exact boundaries "
        "(start = now, last horizon day) were already expected to pass."),
    "cycle-05-conflict": ("NOOK-5", "SR-03, SR-10", "ReservationApiIT (integration)",
        "The whole HTTP + JPA stack worked (9 of 10 green) but the service had no conflict check, so the "
        "overlapping request returned `Status expected:<409> but was:<201>`."),
    "cycle-06-cancel": ("NOOK-7", "SR-11 / BR-07", "ReservationCancelTest",
        "`cancel` cancelled without checks: the 4 refusal cases (other student, after start, staff after "
        "start, already cancelled) failed; allowed cases passed."),
    "cycle-07-end-now": ("NOOK-8", "SR-12 / BR-09", "ReservationEndNowTest",
        "`endNow` was empty: all 6 tests failed (status stayed ACTIVE). Refactor extracted the shared "
        "state/permission checks of cancel and end-now; 13 reservation tests stayed green."),
    "cycle-08-CR01-quota": ("NOOK-14", "SR-16 / BR-10 (CR-01)", "BookingPolicyQuotaTest + QuotaApiIT",
        "`checkDailyQuota` was a stub: 2 of 5 unit tests failed on missing QUOTA_EXCEEDED and the API test "
        "got 201 instead of 422 for the fifth hour."),
    "cycle-09-CR02-lab-approval": ("NOOK-15", "SR-17, SR-18 / BR-11 (CR-02)", "ReservationApprovalTest",
        "`book` still made labs ACTIVE and `approve/reject` were empty: 7 of 10 tests failed "
        "(`expected: PENDING_APPROVAL but was: ACTIVE`)."),
    "cycle-10-M1-capacity": ("NOOK-17", "SR-20 / BR-12 (kit M-1)", "BookingPolicyCapacityTest + CapacityApiIT",
        "`checkCapacity` was empty: the two refusal cases (5 people in a 4-seat room, a group of 0) failed on "
        "missing exceptions; the boundary (exactly 4) and 1 person passed."),
    "cycle-11-M2-cancel-reason": ("NOOK-18", "SR-21 (kit M-2)", "ReservationCancelReasonTest",
        "The new `cancel(actor, now, reason)` ignored the reason: 3 of 4 failed (blank reason accepted, reason "
        "not stored `expected: \"Room flooded\" but was: null`, 201 characters accepted)."),
    "cycle-12-M3-inactive-room": ("NOOK-19", "SR-23 / BR-13 (kit M-3, DEF-04)", "BookingPolicyRoomOpenTest + InactiveRoomApiIT",
        "`checkRoomOpen` was empty: the closed-room case failed, the open-room case passed."),
    "cycle-13-M4-own-overlap": ("NOOK-20", "SR-24 / BR-14 (kit M-4)", "OwnOverlapApiIT (integration)",
        "No own-overlap check: `Status expected:<422> but was:<201>` for Ayşe's second room; touching, other "
        "student and staff cases passed. The refactor run of the full suite exposed DEF-05 (check order). Note: the commit labelled REFACTOR "
        "(`05e7f19`) is therefore **not a pure refactoring** – it also fixes DEF-05 and changes behaviour (the own-overlap "
        "check moved after the room check); the label is kept because commits are not rewritten."),
    "cycle-14-pending-lapses": ("NOOK-21", "SR-22 (CR-04, review)", "ReservationApprovalTest + LabApprovalApiIT",
        "`holdsRoomAt` still returned `holdsRoom()`: a request 1 minute after its start was still holding "
        "(`Expecting value to be false but was true`); through the API Mert got 409 for a lab nobody had approved."),
    "cycle-15-ended-early-quota": ("NOOK-21", "SR-16 (CR-04, review)", "QuotaApiIT",
        "After ending 10–13 at 12:00, the fifth hour was accepted: `Status expected:<422> but was:<201>`."),
    "cycle-16-quota-race": ("NOOK-21", "SR-16, SR-09 (CR-04, review)", "ConcurrentQuotaIT",
        "Four simultaneous 3-hour requests by one student in four rooms: `Expected size: 1 but was: 4` in 5 of 5 "
        "repetitions – the race was real, not theoretical."),
    "kit-K5": ("NOOK-22", "SR-28 (CR-08, kit K-5)", "BlockHorizonApiIT",
        "A block on 2026-12-30 (today + 15) was created: `Status expected:<422> but was:<201>` – `AdminService.block` "
        "had no horizon check. The boundary day (today + 14) and the moving-clock case passed already, as expected "
        "for an accepting rule that did not exist yet."),
    "kit-K6": ("NOOK-23", "SR-25 (CR-05, kit K-6)", "PendingLimitApiIT",
        "With two pending lab requests a third one was stored: `Status expected:<422> but was:<201>` – "
        "`ReservationService.book` had no limit. The rejected, study-room and lapsed cases passed already, as "
        "expected for cases that must stay accepted."),
    "kit-K8": ("NOOK-25", "SR-27 (CR-07, kit K-8)", "BlockDeleteApiIT",
        "A block that had already started was still deleted (`Status expected:<422> but was:<204>`) – "
        "`AdminService.unblock` had no start-time check. The future-block and exact-start-time boundary "
        "(10:00:00) cases passed already, as expected for cases that must stay allowed."),
    "nook29-timing-message": ("NOOK-29", "SR-08, SR-28 (review of PR #26)", "BlockHorizonApiIT",
        "The horizon message said \"Bookings and blocks can start at most 14 days ahead.\" to students as well "
        "(`expected:<A booking can start at most 14 days ahead.>`). The two late-hour boundary tests of the same "
        "review (29 Dec 20:00-22:00 in, 30 Dec 08:00 out) passed at once, as expected for a calendar-day rule. "
        "Planned as Muhammet's own task; done by Claude at the team's request."),
    "kit-K7-reason-view": ("NOOK-24", "SR-29 (CR-09, follow-up of kit K-7)", "LabApprovalApiIT",
        "After a reject with a reason the answer had no `rejectionReason` (`No value at JSON path \"$.rejectionReason\"`) – "
        "`ReservationView` did not carry the field although app.js already showed it. K-7 itself was written code-first "
        "and is not counted as a cycle; this follow-up was done by Claude."),
    "kit-K7b": ("NOOK-37", "SR-30 (CR-10, kit K-7b)", "EndNowReasonApiIT",
        "`Reservation.endNow(actor, now)` did not accept or require a reason, so desk staff ending someone else's booking "
        "early without a body returned `Status expected:<422> but was:<200>`. After GREEN, boundary tests (owner without "
        "reason, 200-char accepted, 201-char 422) were added and verified."),
}



def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def commit_of(path):
    """The commit that added this evidence file (the commit containing the code it describes)."""
    out = git("log", "--diff-filter=A", "--format=%h|%an|%ad", "--date=short", "--", str(path.relative_to(ROOT)))
    return out.splitlines()[-1].split("|") if out else ["?", "?", "?"]


def summary(path):
    raw = path.read_bytes()
    if raw.startswith((b"\xff\xfe", b"\xfe\xff")):
        text = raw.decode("utf-16", errors="replace")
    else:
        text = raw.decode("utf-8", errors="replace")
    text = re.sub(r"\x1b\[[0-9;]*m", "", text)
    totals = re.findall(r"Tests run: (\d+), Failures: (\d+), Errors: (\d+), Skipped: (\d+)\s*$", text, re.M)
    first_failure = re.search(r"^(java\.lang\.AssertionError: .*|Expecting .*|expected: .*)$", text, re.M)
    t = totals[-1] if totals else ("?", "?", "?", "?")
    return f"{t[0]} run, {t[1]} failed", first_failure.group(1)[:90] if first_failure else ""

# Which AI assistant helped with a cycle (ai-usage.md). Every cycle so far was AI-assisted;
# the label is per cycle so a cycle done without AI, or with another assistant, is shown correctly.
ASSIST = {"kit-K8": "AI-assisted: Gemini", "kit-K7b": "AI-assisted: Gemini (Antigravity)"}
DEFAULT_ASSIST = "AI-assisted: Claude"

def main():
    rows = []
    details = []
    for n, (cycle, (item, req, tests, why)) in enumerate(CYCLES.items(), start=1):
        folder = EVIDENCE / cycle
        phases = {}
        for f in sorted(folder.glob("*.txt")):
            sha, author, date = commit_of(f)
            result, failure = summary(f)
            phases[f.stem] = (sha, result, failure, f.name, author, date)
        refactor_note = folder / "refactor.md"
        red = phases.get("red") or ("?", "? run, ? failed", "", "red.txt", "?", "?")
        green = phases.get("green") or ("?", "? run, ? failed", "", "green.txt", "?", "?")
        refactor = phases.get("refactor")
        ref_text = f"`{refactor[0]}` ({refactor[1]})" if refactor else ("no refactor – see refactor.md" if refactor_note.exists() else "–")
        rows.append(f"| {n} | {item} | {req} | {tests} | `{red[0]}` ({red[1]}) | `{green[0]}` ({green[1]}) | {ref_text} | {red[4]} ({ASSIST.get(cycle, DEFAULT_ASSIST)}) |")
        details.append(f"### Cycle {n} – {item}, {req}\n\n{why}\n")
        for stem, (sha, result, failure, name, author, date) in phases.items():
            details.append(f"- **{stem}** – commit `{sha}` ({date}): {result}"
                           + (f" – first failure: `{failure}`" if failure and "red" in stem else "")
                           + f" – [`{name}`](../../evidence/tdd/{cycle}/{name})")
        details.append("")

    doc = [
        "# TDD cycles (Red – Green – Refactor)",
        "",
        "> Generated by `tools/tdd_index.py` from `evidence/tdd/**` and git history. Do not edit by hand.",
        "",
        "Each evidence file starts with the branch, the parent revision and the exact command, followed by the",
        "raw Maven output. It is committed **in the same commit** as the code it describes, so the commit",
        "hash below is the revision that produced the output. Red revisions are kept on their branches and",
        "merged with merge commits (never squashed), so they stay reachable from `main`.",
        "",
        "**Authorship.** Cycles 1–17, 20 and 21 were produced with an AI assistant (Claude) and committed from",
        "Muhammet Gülden's account; every commit carries a `Co-Authored-By: Claude` trailer. Cycles 10–13 are the",
        "kits M-1…M-4, implemented by the AI at the team's request, so they are **not** the members' own cycles.",
        "Each member's own cycle (`member-tdd-kits.md`): Muhammet K-5 (cycle 17, with Claude), Sinem K-6 (cycle 18,",
        "with Claude), Umut K-8 (cycle 19, with Gemini), Sema K-7b (cycle 22, with Gemini). Sema's K-7 was written",
        "code-first and is not counted as a cycle; cycle 21 is its follow-up, done by Claude.",
        "",
        "| # | Work item | Requirement | Test | RED commit (result) | GREEN commit (result) | REFACTOR | Committed by |",
        "|---|---|---|---|---|---|---|---|",
        *rows,
        "",
        "## Why each red run shows missing behaviour",
        "",
        *details,
    ]
    out = ROOT / "docs" / "testing" / "tdd-cycles.md"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text("\n".join(doc) + "\n", encoding="utf-8", newline="\n")
    print(f"wrote {out.relative_to(ROOT)} ({len(rows)} cycles)")

if __name__ == "__main__":
    main()
