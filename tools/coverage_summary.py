"""Prints a Markdown coverage table per package from JaCoCo's CSV report (used in the CI run summary)."""
import csv
import sys

CORE = {"edu.cbu.swe.nook.domain", "edu.cbu.swe.nook.service"}
rows = list(csv.DictReader(open(sys.argv[1], encoding="utf-8")))
agg = {}
for r in rows:
    a = agg.setdefault(r["PACKAGE"], [0, 0, 0, 0])
    a[0] += int(r["LINE_MISSED"]); a[1] += int(r["LINE_COVERED"])
    a[2] += int(r["BRANCH_MISSED"]); a[3] += int(r["BRANCH_COVERED"])
print("| package | core | lines | branches |\n|---|---|---|---|")
for pkg, (lm, lc, bm, bc) in sorted(agg.items()):
    line = f"{lc}/{lm + lc} ({lc / (lm + lc):.1%})" if lm + lc else "-"
    branch = f"{bc}/{bm + bc} ({bc / (bm + bc):.1%})" if bm + bc else "-"
    print(f"| {pkg} | {'yes' if pkg in CORE else ''} | {line} | {branch} |")
