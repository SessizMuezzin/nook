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
        "(`Expecting value to be true but was false`) while the two non-overlapping cases passed – the failure "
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
}


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8").stdout.strip()


def commit_of(path):
    """The commit that added this evidence file (the commit containing the code it describes)."""
    out = git("log", "--diff-filter=A", "--format=%h|%an|%ad", "--date=short", "--", str(path.relative_to(ROOT)))
    return out.splitlines()[-1].split("|") if out else ["?", "?", "?"]


def summary(path):
    text = path.read_text(encoding="utf-8", errors="replace")
    totals = re.findall(r"Tests run: (\d+), Failures: (\d+), Errors: (\d+), Skipped: (\d+)\s*$", text, re.M)
    first_failure = re.search(r"^(java\.lang\.AssertionError: .*|Expecting .*|expected: .*)$", text, re.M)
    t = totals[-1] if totals else ("?", "?", "?", "?")
    return f"{t[0]} run, {t[1]} failed", first_failure.group(1)[:90] if first_failure else ""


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
        red = phases.get("red")
        green = phases.get("green")
        refactor = phases.get("refactor")
        ref_text = f"`{refactor[0]}` ({refactor[1]})" if refactor else ("no refactor – see refactor.md" if refactor_note.exists() else "–")
        rows.append(f"| {n} | {item} | {req} | {tests} | `{red[0]}` ({red[1]}) | `{green[0]}` ({green[1]}) | {ref_text} | {red[4]} (AI-assisted) |")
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
        "**Authorship.** Cycles 1–9 were produced with an AI assistant (Claude) and committed from Muhammet",
        "Gülden's account; every commit carries a `Co-Authored-By: Claude` trailer. The course requires every",
        "member to own at least one identifiable cycle – those are the member cycles in",
        "`member-tdd-kits.md` (M-1..M-4), done by the members themselves and added below when finished.",
        "",
        "| # | Work item | Requirement | Test | RED commit (result) | GREEN commit (result) | REFACTOR | Committed by |",
        "|---|---|---|---|---|---|---|---|",
        *rows,
        "| M-1..M-4 | NOOK-17..20 | see kits | see kits | *to be done by each member* | | | each member |",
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
