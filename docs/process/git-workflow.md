# Git workflow

- `main` is protected (settings → Branches): pull request required, 1 approval, status check
  **Build and test** must pass, no force-push, no deletion.
- One branch per work item: `NOOK-<n>-<short-name>`, created from the latest `main`.
- Commit messages start with the item: `NOOK-7 RED: …`, `NOOK-7 GREEN: …`, `NOOK-7 REFACTOR: …`.
  A RED commit contains the failing test, a compiling stub and `evidence/tdd/<cycle>/red.txt`.
- Merge with **"Create a merge commit"** only (disable squash and rebase merging in the repository
  settings) – the RED commits are evidence and must stay in `main`'s history.
- Releases: tag `vX.Y.Z` on `main` after merging; CI builds and pushes the image `:vX.Y.Z`.
  Tags so far: `v0.1.0` (baseline before the change requests), `v0.2.0` (CR-01, CR-02), `v0.3.0` (CR-03, CR-04).

## Stacked pull requests NOOK-1 … NOOK-21
The first fifteen items were built one on top of the other. They are opened as fifteen PRs, each
targeting the previous branch (NOOK-2 → NOOK-1-…, …), and merged **from the bottom up**:
1. Review and merge the NOOK-1 PR into `main`.
2. GitHub retargets the NOOK-2 PR to `main` automatically (if not: *Edit* → base `main`).
3. Repeat. Reviewers: see `review-guide.md`.
After NOOK-21 is merged nothing else is needed: the tags `v0.1.0`…`v0.3.0` already point at commits
inside the merged history.

## Commands (PowerShell and bash)
```
git checkout main
git pull
git checkout -b NOOK-17-capacity
# … work, test …
git add -A
git commit -m "NOOK-17 RED: group size above capacity is refused"
git push -u origin NOOK-17-capacity
```
