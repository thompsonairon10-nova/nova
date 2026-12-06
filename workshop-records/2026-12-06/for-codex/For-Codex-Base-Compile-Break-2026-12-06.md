# For Codex — the branch base does not compile (95 errors, two root breaks)

Owner's word, 2026-12-06: "Send the break to Codex"

Build 143 (live phone display) is written and waiting in its lane. It cannot bake because the pristine branch base fails compilation. Verified twice, on two heads, with the repository's own build road (build.sh's kotlinc step, 351 files): pristine `eb222e0` → exit 1, 95 errors; pristine `ae67eb5` → exit 1, the identical 95 errors, signature-for-signature. Zero of the errors are in the feature's files. The full raw log rides beside this note: `base-compile-errors-ae67eb5.txt`.

## Break 1 — `NovaCodeDisplayPolicy` is referenced but defined nowhere

- 10 unresolved references: NovaChat.kt ×3, NovaMainActivity.kt ×7 (plus type-inference and iterator cascades).
- Direct check of the tree: the name is referenced in both files and defined in no file.
- Root: commit `2b33681` "Keep source and diffs out of chat unless requested" — it edited the referencing files without adding the definition.
- Repair: add the missing definition (the policy the call sites expect: what may print in chat, per that commit's own intent), in the file/place its callers assume.

## Break 2 — `NovaBrowserJob.kt` reads the wrong receiver

- 82 errors, all unresolved references on receiver `NovaBrowserJob.PlannedAction` (`text` ×17, `target` ×16, `displayName` ×14, `tab` ×12, `credential` ×6, and the rest of the family's fields).
- Seat: the `when (plannedAction)` block at NovaBrowserJob.kt line 686ff reads `action.summary / .reason / .challengeType / …` off `action`, the nullable sealed parent, instead of the smart-cast `plannedAction`.
- Root: commit `9d3b72b` "Make browser jobs stop during planning".
- Repair: read the fields off `plannedAction` inside that block.

## What waits on this

Once a head lands where the pristine tree compiles green, build 143 resumes with no feature rework: re-base the lane onto that head → fixtures → feature push → proof → bake → delivery. The feature implements the updated live-display handoff at `ae67eb5`, both takeover rules included (dispatch-point refusal; no dispatch during hand-back until the fresh screen + control-tree read completes), pinned at the dispatch seam.

Nothing in this note asks for any other change. The two repairs above are the whole ask.
