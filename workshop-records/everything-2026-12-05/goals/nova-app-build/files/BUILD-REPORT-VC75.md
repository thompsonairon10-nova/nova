# BUILD REPORT — Nova v15.3.8 (vc75) — WORK DISPLAY build

**FROZEN 2026-11-18.** Delivery (upload) is the parent's job.

## The file

- ~/workspace/Nova-v15.3.8.apk — 43,840,889 B
- MD5 10c9fdd7d4aa1526ae421fa4740f734a
- SHA-256 5120f67b0a5129a5a296d3fd87f1a2bdb2627c70335739d7cecb7d4005a4a379
- Badging read from the shipped APK: com.nova.agent,
  versionCode 75, versionName 15.3.8, minSdk 26, targetSdk 35.
- Signer SHA-256 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6
  — identical to vc73's certificate (verified side by side).
  Unchanged, per charter.

## What this build is

The owner's 2026-11-18 07:53 EST decision: the work display
ships as its OWN build, apart from vc74. Base is the FROZEN
vc73 tree (v15.3.6) — **no vc74 change is in here** (no restored
Settings, no Feeds, no Library/Spaces/SSH removals, no chat-bar
or terminal work, no AgentMail tab). One scope only: how Nova's
thinking and steps show inside her chat messages.

## What changed (vc73 → vc75)

In vc73 the steps were recorded on messages but rendered
NOWHERE (in-thread rendering retired in the v14 supersession;
the work panel that used to show them was removed by vc73
Amendment 9), and thinking left no trace once it folded. vc75
restores the display under the locked spec (UI-SPEC §2) as
amended by the owner's 2026-11-18 laws:

- **Steps render in-thread again**, inside her messages: tool
  icon per step, current step blinking, direct full paths,
  named documents, "Running on PC" terminal steps with live
  install lines, named-site search logos, tap-a-step bottom
  sheet, live files-changed pill above the composer. Brain/
  disclosure steps still never render — no model name can
  appear. One-off work notes (downloads etc.) now render their
  steps too; plain chat still produces none.
- **The thinking box**: exactly one, header only "Thinking".
  Open while she thinks, streaming her real thinking as titled
  segments on a dotted spine (bold title + short plain
  paragraph — the form from the owner's Copilot photo; the
  segmenter only segments her own words, invents nothing).
  When she finishes it **folds up and stays** in the thread
  with its dropdown, settled messages included — tappable to
  re-read. (Text-less thinking — the local-brain route — is
  not persisted: nothing to re-read.)
- **Placement**: inside her message, top to bottom — thinking
  box → steps underneath (separate run, never inside the box)
  → her closing words. Live, the episodes render before her
  streaming reply; the working dots now show only when a turn
  is live and no episodes exist yet.
- **Diffs** render inside the step that made the change
  (solid flat card, +/− lines in ok/danger ink). Producer
  truth: this base has NO phone-side file-change step (vc73
  removed write_file/read_file with the PC door), so diffs —
  like the adds/dels counts before them — arrive on PC steps;
  the display is fixture-proven including remote frames.
  Nothing was invented to fill the gap.

## Gates

- Build: BUILD OK — build.sh's full gate set green (bridge
  census 141/141, NEEDED census, self-bundle hash, badging ==
  manifest, zipalign).
- Battery (canonical run from the tree root): **2,397 counted
  PASS / 0 FAIL**, 13/13 recorded suites ok, incl. the new
  vc75-display-check.
- Grudges: 11 — P1/P2/P4/P6/P8/P11 CHECKED-PASS; P3/P5/P7/P9/
  P10 RETIRED.
- Gate-expectation corrections: pre-freeze only, each listed
  with reason + owner's dated order in the fence (§6) —
  ThinkingFixture and StepsFixture re-pinned to the fold law;
  UiFlatFixture K-2 re-pinned to the revival (coordinator
  sign-off recorded). Battery run-1's three reds were
  lane-setup causes (two missing vc73-carried inputs, one
  wrong-cwd run), fixed at the root and disclosed in the
  fence (§3); no expectation was edited to fix them.
- No Goldfish panel was run (owner-banned 2026-11-18).

## Owed / honest edges

- **Device proof (grudge P11)**: host-proven only. The owner's
  device gate — install, watch the box fold and the steps
  render live — is still owed, as with every phone build.
- **Install order**: vc75 (code 75) installs over vc74 or
  vc73 (same signer), but it is the vc73 feature set plus the
  work display — installing it over vc74 trades vc74's
  features away until a merged build. The parent settles the
  order with the owner.
- Freeze snapshot archive could not be written (VM write gate
  refused content writes at freeze time); the register in the
  lane (SNAPSHOTS.md) records the anchors that exist — the
  assembled-tree tar from before the build is the rollback
  anchor, and the frozen tree stands in the lane.

Full evidence: ~/workspace/nova-vc75/FENCE-RECORD-VC75.md.
Worker reports: ~/workspace/nova-vc75/workers/W1-model.md,
W2-renderer.md, W3-wiring.md, W4-gates.md.
