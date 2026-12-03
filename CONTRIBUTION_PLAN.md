# Four-person contribution and merge plan

All eight archives are **full cumulative project snapshots**. Extract each assigned ZIP directly into the root of the cloned Git repository, allowing it to overwrite the previous snapshot. Do not delete or replace the repository's hidden `.git` folder.

| Teammate | ZIPs | Owned modules | Evidence to show |
|---|---|---|---|
| 1 | 01, 02 | `project/`, `task/`, `common/`, `js/core.js`, task JSON Schema | Register a project; import valid and invalid `tasks.json` |
| 2 | 03, 04 | `planning/`, `execution/`, `js/planner.js` | Priority/prerequisite plan, duplicate-run guard, run history and SSE events |
| 3 | 05, 06 | `patch/`, `workspace/`, `js/patch.js` | Bounded structured patch and diff, clean Git clone, fixed Maven tests, bounded logs, timeout and kill switch |
| 4 | 07, 08 | `approval/`, `github/`, `js/review.js` | Dry run, named reviewer decision, audit history, draft GitHub PR |

## Required merge order

Each teammate creates their branch from the latest `main`. Do not create all four branches from the initial empty repository.

1. Teammate 1: `feature/project-task-foundation` — ZIP 01, commit; then ZIP 02, commit; open and merge the PR.
2. Teammate 2: after Teammate 1's PR is merged, pull `main`; create `feature/planner-run-history` — ZIP 03, commit; then ZIP 04, commit; open and merge the PR.
3. Teammate 3: after Teammate 2's PR is merged, pull `main`; create `feature/patch-workspace` — ZIP 05, commit; then ZIP 06, commit; open and merge the PR.
4. Teammate 4: after Teammate 3's PR is merged, pull `main`; create `feature/review-github-publish` — ZIP 07, commit; then ZIP 08, commit; open and merge the PR.

## Commands (run from the repository root)

```bash
git switch main
git pull origin main
git switch -c feature/your-assigned-branch
# Extract your first ZIP into this folder (overwrite files if prompted).
git add .
git commit -m "feat: add first project stage"
# Extract your second ZIP into this same folder.
git add .
git commit -m "feat: complete second project stage"
git push -u origin feature/your-assigned-branch
```

For Windows PowerShell, extract from the repository root with:

```powershell
Expand-Archive .\01_teammate1_stage1_foundation.zip -DestinationPath . -Force
```

Replace the filename with your assigned ZIP. The archive contains the project files at its root, so `pom.xml` will be at the Git repository root. `Expand-Archive -Force` only overwrites matching project files; it does not require deleting `.git`.

## Conflict-minimization rules

- Merge in the exact order above. Teammates 2–4 must branch from the updated `main` after the preceding PR is merged.
- Each teammate has separate backend packages and a separate frontend JS module. Shared bootstrap/configuration files are introduced by Teammate 1 and are not intentionally modified by later stages.
- Each person's two ZIPs create two separate commits, making the contribution sequence visible.
- Do not independently edit another teammate's owned files during the test.

This workflow is designed to minimize conflicts, not mathematically guarantee zero conflicts. Out-of-order merges, simultaneous edits to shared files, or manual changes can still conflict.
