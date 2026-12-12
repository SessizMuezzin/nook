"""Builds the week-3 progress report and the final report (Word) from the repository.

    python tools/reports/build_reports.py            -> docs/reports/*.docx

Yellow boxes are placeholders the team fills in (meeting screenshots, client answers, CI run links).
"""
import pathlib
import subprocess

from docx import Document
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_COLOR_INDEX
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

ROOT = pathlib.Path(__file__).resolve().parents[2]
OUT = ROOT / "docs" / "reports"
SHOTS = ROOT / "docs" / "screenshots"
TEAM = [("Muhammet Gülden", "210316086", "Flow keeper"),
        ("Sinem Işık", "230316019", "Client liaison"),
        ("Sema Çakıcı", "210315030", "Pipeline owner"),
        ("Umut Türk", "230315070", "Requirements keeper")]


def git(*a):
    return subprocess.run(["git", *a], cwd=ROOT, capture_output=True, text=True).stdout.strip()


def new_doc():
    d = Document()
    st = d.styles["Normal"]
    st.font.name = "Calibri"
    st.font.size = Pt(10.5)
    for s in d.sections:
        s.left_margin = s.right_margin = Cm(2.2)
        s.top_margin = s.bottom_margin = Cm(2)
    return d


def shade(cell, hex_color):
    tc = cell._tc.get_or_add_tcPr()
    sh = OxmlElement("w:shd")
    sh.set(qn("w:val"), "clear")
    sh.set(qn("w:color"), "auto")
    sh.set(qn("w:fill"), hex_color)
    tc.append(sh)


def table(d, header, rows, widths=None):
    t = d.add_table(rows=1, cols=len(header))
    t.style = "Table Grid"
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i, h in enumerate(header):
        c = t.rows[0].cells[i]
        c.text = ""
        r = c.paragraphs[0].add_run(h)
        r.bold = True
        r.font.size = Pt(9.5)
        shade(c, "D9E2F3")
    for row in rows:
        cells = t.add_row().cells
        for i, v in enumerate(row):
            cells[i].text = ""
            p = cells[i].paragraphs[0]
            fill = isinstance(v, str) and v.startswith("[FILL")
            r = p.add_run(v)
            r.font.size = Pt(9.5)
            if fill:
                r.font.highlight_color = WD_COLOR_INDEX.YELLOW
    if widths:
        for row in t.rows:
            for i, w in enumerate(widths):
                row.cells[i].width = Cm(w)
    d.add_paragraph()
    return t


def para(d, text, bold_prefix=None):
    p = d.add_paragraph()
    if bold_prefix:
        p.add_run(bold_prefix).bold = True
    p.add_run(text)
    return p


def bullets(d, items):
    for it in items:
        d.add_paragraph(it, style="List Bullet")


def fill(d, text):
    p = d.add_paragraph()
    r = p.add_run(f"[FILL IN] {text}")
    r.font.highlight_color = WD_COLOR_INDEX.YELLOW
    return p


MEETINGS_DIR = ROOT / "docs" / "meetings"
# Real meetings with their real screenshots. Only add a meeting that took place, with its real date.
MEETINGS = {
    "Weeks 1–2": {
        "images": ["weeks-1-2-meeting-2026-12-05.png"],
        "date": "5 Dec 2026 (online, Google Meet)",
        "participants": "Muhammet Gülden (host), Sinem Işık, Sema Çakıcı, Umut Türk – 4 of 4",
    },
    "Weeks 3–4": {
        "images": ["weeks-3-4-meeting-2026-12-10.jpeg"],
        "date": "10 Dec 2026, 20:25 (online, Google Meet)",
        "participants": "Muhammet Gülden (host), Sinem Işık, Sema Çakıcı, Umut Türk – 4 of 4",
    },
}


def screenshot_slot(d, title, hint):
    m = MEETINGS.get(title)
    if m:
        d.add_paragraph().add_run(title).bold = True
        for name in m["images"]:
            d.add_picture(str(MEETINGS_DIR / name), width=Cm(15))
            d.paragraphs[-1].alignment = WD_ALIGN_PARAGRAPH.CENTER
        cap = d.add_paragraph(f"Meeting on {m['date']}")
        cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        cap.runs[0].italic = True
        cap.runs[0].font.size = Pt(9)
        table(d, ["Date", "Participants", "Type", "Decisions / actions"],
              [[m["date"], m["participants"], "[FILL] team meeting / client session / flow review", "[FILL]"]],
              [2.5, 4, 4, 6.5])
        return
    t = d.add_table(rows=1, cols=1)
    t.style = "Table Grid"
    c = t.rows[0].cells[0]
    shade(c, "FFF2CC")
    c.text = ""
    p = c.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run(f"\n{title}\n")
    r.bold = True
    r.font.size = Pt(12)
    r2 = p.add_run(f"PASTE MEETING SCREENSHOT HERE\n{hint}\n\n\n\n\n")
    r2.font.size = Pt(9.5)
    r2.font.color.rgb = RGBColor(0x7F, 0x60, 0x00)
    table(d, ["Date", "Participants", "Type", "Decisions / actions"],
          [["[FILL]", "[FILL]", "[FILL] team meeting / client session / flow review", "[FILL]"]],
          [2.5, 4, 4, 6.5])


def image(d, name, caption, width=15):
    f = SHOTS / name
    if f.exists():
        d.add_picture(str(f), width=Cm(width))
        d.paragraphs[-1].alignment = WD_ALIGN_PARAGRAPH.CENTER
        c = d.add_paragraph(caption)
        c.alignment = WD_ALIGN_PARAGRAPH.CENTER
        c.runs[0].italic = True
        c.runs[0].font.size = Pt(9)


def cover(d, title, subtitle):
    d.add_paragraph()
    h = d.add_heading(title, 0)
    h.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p = d.add_paragraph(subtitle)
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.runs[0].font.size = Pt(13)
    p = d.add_paragraph("Software Engineering – Semester Project 2026 Fall · Topic 1: Study Room and Laboratory Reservation")
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    table(d, ["Member", "Student no.", "Kanban role"], [list(m) for m in TEAM], [6, 4, 5])
    para(d, "Method: Kanban (with XP practices: test-first, pairing on the rule core).")
    para(d, "Repository: ", None).add_run("[FILL: GitHub URL]").font.highlight_color = WD_COLOR_INDEX.YELLOW
    para(d, "Board: ", None).add_run("[FILL: GitHub Projects / Jira URL]").font.highlight_color = WD_COLOR_INDEX.YELLOW
    para(d, "Instructor access to repository and board: ", None).add_run("[FILL: granted on … / not requested]").font.highlight_color = WD_COLOR_INDEX.YELLOW


def ai_statement(d):
    d.add_heading("Use of AI assistance", 1)
    para(d, "We used an AI assistant (Claude, Anthropic) to write most of the code, tests and first drafts of the "
            "documents. Every test, fault injection and pipeline run reported here is a real run whose raw output is "
            "in the repository; commits made with the assistant carry a Co-Authored-By trailer. Nothing was invented: "
            "client answers, meetings, reviews and CI runs that have not happened yet are empty, highlighted fields. "
            "Each member reviews pull requests and implements one rule test-first personally (member kits M-1…M-4). "
            "Details: docs/process/ai-usage.md.")


# ---------------------------------------------------------------------------------------------
def progress_report():
    d = new_doc()
    cover(d, "Nook", "Integrated progress report – end of project week 3")
    para(d, f"Source revision of this report: branch NOOK-16-documentation, commit {git('rev-parse', '--short', 'HEAD')}.")

    d.add_heading("1. Product and scope (feasibility update)", 1)
    para(d, "Problem: library rooms are booked on a paper sheet at the front desk; groups clash at the door and rooms "
            "sit empty after early departures. Nook lets students see free 30-minute slots and book, cancel or end a "
            "booking; desk staff see the whole day, block rooms for maintenance and approve lab bookings.")
    para(d, "Feasibility: the MVP (see → book → cancel/end → desk day view) is implemented and tested, so the six-week "
            "scope is feasible. Deferred as planned: recurring bookings, reminders, no-show penalty.")
    table(d, ["Capability (MVP)", "Status at week 3"], [
        ["Availability grid per day (30-min steps)", "implemented, tested (SR-01, SR-02)"],
        ["Book with rule checks (overlap, hours, duration, grid, past, horizon)", "implemented, TDD (SR-03…SR-10)"],
        ["Cancel / end now", "implemented, TDD (SR-11, SR-12)"],
        ["Desk: day overview, maintenance blocks", "implemented (SR-13, SR-14)"],
        ["Sign-in, two roles", "implemented (SR-15, NFR-03)"],
        ["Change CR-01 daily quota, CR-02 lab approval", "implemented early (v0.2.0) – see §4"],
    ], [10, 7])

    d.add_heading("2. Requirements (baseline and status)", 1)
    para(d, "The SRS (docs/requirements/srs.md) follows the Chapter 4 structure: 8 user requirements, 19 system "
            "requirements, 6 measurable NFRs, 2 organisational requirements, 3 form-based specifications and a decision "
            "table for the booking outcome. Every requirement has ID, classification, source, rationale, priority, "
            "dependencies, status, version and verification.")
    para(d, "Elicitation: interviews with the role-played client (Sinem Işık) using a frozen client brief, plus document "
            "analysis of the brief, the proposal and the course guide (docs/requirements/elicitation.md). "
            "Unanswered questions are logged with working assumptions (Q-01…Q-05).")
    fill(d, "Client session findings and answers to Q-01…Q-04 (only answers really given).")

    d.add_heading("3. Design", 1)
    para(d, "Layered Spring Boot monolith with a framework-free domain package; PostgreSQL 17 in the test environment, "
            "H2 for fast tests. Five decision records (ADR-001…005). UML in docs/design/uml.md: use case, class, two "
            "sequence diagrams (booking; two students racing for the last slot) and the reservation state machine.")
    para(d, "Deviation from the proposal: concurrency is guaranteed by a row lock on the room instead of a PostgreSQL "
            "exclusion constraint, because the constraint cannot run on H2 (ADR-002). The test that proves it fails "
            "when the lock is removed (fault injection FI-01: 3–8 double bookings in 5 of 5 runs).")

    d.add_heading("4. Approved requirement change", 1)
    para(d, "The course's Topic 1 change challenge asks for a booking quota or an approval requirement. Both were "
            "introduced as change requests with impact analysis (docs/requirements/change-log.md):")
    table(d, ["CR", "Change", "Affected", "Status"], [
        ["CR-01", "≤ 240 min per student per day (value = assumption, Q-02)", "new UR-07, SR-16; SR-10", "implemented, v0.2.0"],
        ["CR-02", "student bookings of computer labs need staff approval", "changed SR-10, SR-11; new SR-17…19", "implemented, v0.2.0"],
        ["CR-03", "team rules: capacity, cancel reason, closed room, one place at a time", "new SR-20, 21, 23, 24; SR-11", "implemented, v0.3.0"],
        ["CR-04", "review fixes: lapse of pending requests, quota", "new SR-22; changed SR-16, SR-19", "implemented, v0.3.0"],
    ], [1.5, 7, 5, 3.5])

    d.add_heading("5. TDD and test history", 1)
    para(d, "Nine Red–Green(–Refactor) cycles; each RED commit contains the failing test, a compiling stub and the raw "
            "Maven output, so the failure is an assertion about missing behaviour, not a compile error. The index "
            "docs/testing/tdd-cycles.md is generated from the evidence and git history.")
    table(d, ["#", "Rule", "RED", "GREEN"], [
        ["1", "overlap (half-open intervals)", "4f2c3e4 – 3/5 fail", "76c8095"],
        ["2", "opening hours", "2fcbc0a – 5/8 fail", "aa02451"],
        ["3", "duration + grid", "48d2ba9 – 6/9 fail", "f1d5cba, refactor 7e50fe3"],
        ["4", "past / 14-day horizon", "332b87f – 3/6 fail", "16a60f4"],
        ["5", "conflict through the API", "b03babb – 409 expected, 201", "fd0cdf7"],
        ["6", "cancel authority and deadline", "90edd32 – 4/7 fail", "08708a8"],
        ["7", "end now", "8ee2f98 – 6/6 fail", "b00edc4, refactor a27504a"],
        ["8", "CR-01 quota", "7e10545 – 2/5 + API 1/4 fail", "d0b0137"],
        ["9", "CR-02 lab approval", "bb94b7d – 7/10 fail", "960e31a"],
        ["10–13", "kits M-1…M-4 (done by the AI on request)", "99d4493, 9623c8c, 270f430, b2d3271", "see tdd-cycles.md"],
        ["14–16", "review fixes: lapse, ended-early quota, quota race", "ad50a81, b518446, e141d4f (4/4 accepted)", "f73fbf0, 725628f, 1d2e09a"],
    ], [0.8, 6, 6, 4.5])
    para(d, "Current suite (v0.3.0): 81 unit + 70 integration/acceptance tests, all green; line coverage of the core "
            "packages: domain 99 %, service 99 % (gate ≥ 80 %).")
    para(d, "Open: every member must own one cycle. Kits M-1…M-4 were implemented by the AI at the team's request and "
            "are labelled as such; the members' own cycles are kits K-5…K-8 (docs/testing/member-tdd-kits.md).")
    d.add_heading("Independent reviews (AI agents, labelled)", 2)
    para(d, "An independent requirement review (14 findings), a code review of NOOK-2…15 and a setup attempt from the "
            "guide were done by AI agents that had not written the work. They found three real behaviour defects "
            "(undecided lab requests blocking the lab, ended-early time lost from the quota, a quota race across rooms), "
            "a script injection in the desk view and a PostgreSQL test that could not fail; all were fixed (NOOK-21, "
            "v0.3.0). The setup attempt took 203 s and found two PowerShell commands that failed as written; the guide "
            "was corrected. Human reviews and a human setup attempt are still required.")

    d.add_heading("6. CI and initial NFR checks", 1)
    para(d, "Pipeline as code (.github/workflows/ci.yml): build + all tests + coverage gate → Docker image to GHCR → "
            "deployment to a Docker Compose test environment with automatic rollback → smoke test → acceptance tests "
            "against the deployed release. A separate rollback-drill workflow rehearses recovery.")
    table(d, ["NFR", "Measure", "Result so far"], [
        ["NFR-01 performance", "p95 of 100 availability requests with 200 bookings < 1000 ms", "138 ms (build, H2); deployed: from CI"],
        ["NFR-02 concurrency", "exactly 1 of 8 simultaneous requests stored, 5/5 runs", "met (H2); PostgreSQL in CI"],
        ["NFR-03 security", "100 % endpoints 401 anonymous, 100 % admin endpoints 403 for students", "12/12 and 6/6"],
        ["NFR-05 coverage", "core ≥ 80 % lines", "98 % / 99 %"],
    ], [3.5, 8, 5.5])
    fill(d, "Link to the first CI runs on GitHub (build-test, package, deploy-test) after pushing.")

    d.add_heading("7. Process (Kanban)", 1)
    para(d, "Board: Backlog → Ready → In Progress (WIP 3) → Review (WIP 2) → Done; cycle time from branch to merge. "
            "Definition of Done v1.0 agreed at the start; two changes since (UI walkthrough after DEF-01; fault injection "
            "for characterization tests after FI-01) – docs/process/kanban-policies.md.")
    para(d, "Bottleneck B-1: all early work items arrive in Review at once (15 stacked pull requests vs. a WIP limit of 2). "
            "Action: fixed reviewer per range and a review slot in both weekly afternoons (docs/process/review-guide.md).")
    fill(d, "Flow metrics at week 3 (WIP, cycle time, throughput) – run tools/flow_metrics.py after the PRs exist.")

    d.add_heading("8. Meetings – weeks 1–2", 1)
    screenshot_slot(d, "Weeks 1–2", "Team meeting / client session in weeks 1–2")
    screenshot_slot(d, "Weeks 3–4", "Team meeting in week 3 (weeks 3–4 slot)")

    d.add_heading("9. Risks and remaining scope forecast", 1)
    table(d, ["Risk", "Status"], [
        ["R-4 work piles up in Review", "open – main risk now"],
        ["R-5 one member does all tests", "raised – all 16 cycles AI-assisted; kits K-5…K-8 assigned"],
        ["R-8 members cannot defend AI-assisted work", "open – reviews + own cycles + rehearsal"],
        ["R-3 vague requirements (simulated client)", "open – Q-01…Q-04 need client sessions"],
    ], [9, 8])
    para(d, "Remaining until week 6 (forecast): member reviews and merge of NOOK-1…21; member cycles K-5…K-8; first CI "
            "runs and the rollback drill on GitHub; client sessions for Q-01…Q-06 and acceptance; human validation "
            "review; human setup attempt; usability test (NFR-06); final report and demo.")
    ai_statement(d)
    return d


# ---------------------------------------------------------------------------------------------
def final_report():
    d = new_doc()
    cover(d, "Nook", "Final report – project week 6")
    para(d, "Release for assessment: ", None).add_run("v0.3.0 (tag), source revision "
                                                     f"{git('rev-parse', '--short', 'v0.3.0')} – [FILL: or the newer tag if members' cycles are released]")
    para(d, "Evidence index: docs/evidence-index.md (maps every rubric item to its evidence).")

    d.add_heading("1. Product scope", 1)
    para(d, "Delivered: availability grid; booking with twelve rules (overlap, opening hours, duration, grid, not in the "
            "past, 14-day horizon, daily quota, lab approval, group size, closed rooms, one place at a time, lapse of "
            "undecided lab requests); cancel (staff give a reason) and end-now; my bookings; desk day overview, "
            "maintenance blocks and lab approvals; sign-in with two roles; health/info endpoints; Docker package.")
    para(d, "Deferred (explicitly): recurring bookings, reminders, no-show penalty. Out of scope: university SSO, real "
            "calendars, door hardware, real personal data.")
    image(d, "ui-2-student.png", "Student view: availability grid and own bookings")
    image(d, "ui-3-desk.png", "Desk view: day overview, blocks")

    d.add_heading("2. Important decisions", 1)
    table(d, ["Decision", "Why", "Record"], [
        ["Rules in a framework-free domain", "fast, precise TDD; coverage gate on the core", "ADR-001"],
        ["Row lock per room instead of exclusion constraint", "works on H2 and PostgreSQL; proven by FI-01", "ADR-002"],
        ["HTTP Basic, stateless, bcrypt", "simple and testable; HTTPS needed in production", "ADR-003"],
        ["Injected clock", "exact time-boundary tests", "ADR-004"],
        ["Expand-only migrations", "rollback keeps the data", "ADR-005"],
    ], [6, 7.5, 2.5])

    d.add_heading("3. Deviations from the plan", 1)
    bullets(d, [
        "Exclusion constraint (proposal) replaced by a row lock – ADR-002.",
        "Both variants of the change challenge (quota and approval) were implemented, not one.",
        "Work items NOOK-1…21 were built as a chain of branches and reached Review together (bottleneck B-1).",
        "Kits M-1…M-4 were implemented by the AI at the team's request; members do K-5…K-8 instead.",
        "[FILL] any further deviation (e.g. dates, members' cycles, client answers that changed a rule).",
    ])

    d.add_heading("4. Requirement changes", 1)
    para(d, "CR-01 (daily quota) and CR-02 (lab approval) came from the instructor's change challenge; CR-03 (team rules) "
            "and CR-04 (fixes after the independent reviews) followed. Requester, reason, original and revised criteria, "
            "impact and regression evidence: docs/requirements/change-log.md. CR-02 and CR-04 changed implemented and "
            "tested rules (SR-10, SR-11, SR-16); regression after each change: full suite green (57+49 after CR-01, "
            "67+54 after CR-02, 81+70 after CR-04).")
    image(d, "ui-4-lab-pending.png", "CR-02: a student's lab request waits for approval", 13)
    image(d, "ui-6-desk-cancel-reason.png", "CR-03/NOOK-21: desk cancels with a reason; HTML in a block reason is shown as text", 13)

    d.add_heading("5. Testing outcomes", 1)
    table(d, ["Level", "Count / result"], [
        ["Unit", "81, all green"],
        ["Integration (API + database)", "65 green; 1 of them (PostgreSQL 17) runs only where Docker exists – CI"],
        ["Acceptance (REST Assured, AS-1…AS-3 + NFR-01)", "5, green in build; against deployed system: [FILL CI run]"],
        ["TDD cycles", "16 AI-assisted (incl. kits M-1…M-4) + members' own K-5…K-8: [FILL]"],
        ["Fault injection", "FI-01 lock removed → 5/5 runs fail; FI-02 quota `>=` → boundary test fails"],
        ["Independent reviews (AI agents)", "requirements: 14 findings; code: 5 bugs + test/CI issues → all fixed in v0.3.0"],
        ["Coverage (core)", "domain 99 %, service 99 % (gate 80 %)"],
        ["Usability (NFR-06)", "[FILL: x of 3 participants within 2 min]"],
    ], [7, 10])

    d.add_heading("6. CI/CD, delivery and recovery", 1)
    para(d, "Pipeline stages and evidence: docs/testing/test-strategy.md, docs/operations/runbook.md.")
    table(d, ["Evidence", "Run / link"], [
        ["Build + tests + coverage on main", "[FILL run URL]"],
        ["Image pushed (sha + version tag)", "[FILL ghcr.io/…/nook:v0.2.0]"],
        ["Deploy to test environment ≤ 90 s (NFR-04)", "[FILL seconds from job summary]"],
        ["Smoke + acceptance against deployed release", "[FILL run URL]"],
        ["Rollback drill v0.3.0 → v0.2.0, data kept", "[FILL run URL]"],
        ["A real pipeline failure and its fix", "[FILL run URL, cause, fix commit – or labelled exercise]"],
        ["Independent setup attempt", "1: AI agent, 203 s, two PowerShell commands fixed in the guide; 2 (human): [FILL]"],
    ], [8, 9])

    d.add_heading("7. Unresolved limitations", 1)
    bullets(d, [
        "The quota is per student, so a group can combine its members' quotas (A-06).",
        "A lapsed lab request still shows 'pending approval' in the student's list (it no longer blocks the lab).",
        "The demo accounts are loaded in every environment – acceptable for a synthetic test environment only.",
        "Rollback below v0.2.0 cannot read PENDING_APPROVAL/REJECTED rows; pending requests must be decided first.",
        "Quota value (240 min) and staff exemptions are assumptions until the client confirms (Q-02, Q-03).",
        "HTTP Basic sends the password on each request – production would need HTTPS.",
        "[FILL] anything found in the final client session or usability test.",
    ])

    d.add_heading("8. Process learning", 1)
    table(d, ["Improvement", "Before → after", "Evidence"], [
        ["P-1 UI walkthrough in DoD", "DEF-01 passed 87 green tests → page checked with screenshots on every UI change", "d30c0e9, 8ea1f68"],
        ["P-2 Fault injection", "test passed on first run → proven to fail without the lock (FI-01), reused for FI-02", "evidence/fault-injection"],
        ["P-3 Endpoint discovery in security test", "hand-written list → new CR-02 endpoints covered automatically", "SecurityNfrIT"],
        ["P-4 Review bottleneck", "[FILL measured review wait before/after]", "flow-metrics.md"],
        ["P-5 Independent review before release", "'verified' hid 3 defects → found by reviews, reproduced RED, fixed; DoD rule 9", "validation-review.md, cycles 14–16"],
    ], [4.5, 8.5, 4])
    fill(d, "Flow metrics at week 6 (WIP, median cycle time, throughput per week) from tools/flow_metrics.py.")

    d.add_heading("9. Meetings and client sessions", 1)
    screenshot_slot(d, "Weeks 1–2", "Team meeting / client session in weeks 1–2")
    screenshot_slot(d, "Weeks 3–4", "Team meeting / client session in weeks 3–4")
    screenshot_slot(d, "Weeks 5–6", "Team meeting / client acceptance in weeks 5–6")

    d.add_heading("10. Contributions", 1)
    table(d, ["Member", "Role", "Own TDD cycle", "PRs reviewed", "Other contributions"], [
        [TEAM[0][0], TEAM[0][2], "K-5 block horizon – [FILL commits]", "[FILL]", "[FILL]"],
        [TEAM[1][0], TEAM[1][2], "K-6 pending limit – [FILL]", "[FILL]", "client role-play – [FILL]"],
        [TEAM[2][0], TEAM[2][2], "K-7 reject reason – [FILL]", "[FILL]", "[FILL]"],
        [TEAM[3][0], TEAM[3][2], "K-8 started block – [FILL]", "[FILL]", "[FILL]"],
    ], [3.2, 2.8, 4, 2.5, 4.5])

    d.add_heading("11. Quick-start guide", 1)
    para(d, "Developer mode (JDK 21): mvnw.cmd verify, then mvnw.cmd spring-boot:run (Linux/macOS: ./mvnw …), open "
            "http://localhost:8080. Docker mode: docker compose up -d. Accounts: ayse, mert, zeynep, emre (students), "
            "desk (staff); password nook-demo. Full guide: docs/operations/setup-guide.md.")
    para(d, "Students: pick a day, click a free start slot and an end slot, press Book. Cancel works until the start; "
            "afterwards use End now. Desk: Day overview, Block room, Approve/Reject lab requests.")
    ai_statement(d)
    return d


if __name__ == "__main__":
    OUT.mkdir(parents=True, exist_ok=True)
    for name, builder in [("Nook-Week3-Progress-Report.docx", progress_report),
                          ("Nook-Final-Report.docx", final_report)]:
        builder().save(OUT / name)
        print("wrote", OUT / name)
