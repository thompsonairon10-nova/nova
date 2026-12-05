# BUILD REPORT — vc81 / Nova v15.4.4 (TERMINAL build)

**Status: NOT FROZEN — compile HELD by owner order**
(2026-11-18 10:56 EST: heavy compiles queue one at a time in
version order; vc81 is #6, after vc76–vc80. Resume on the
parent's GO. No compile process of this lane is running.)

## What this build is

The terminal, final form, on the frozen vc73 base — and nothing
else: (1) the terminal panel wired to the vc73 Termux bridge
(installs anything from websites, works files, runs tools;
output rides files under the 100 KB bundle law; line-based, no
TTY, says so); (2) Nova's own shell tool over the same bridge —
the vc73 "Shell tools do not run on this phone" refusal is
retired, the tool is defined in both tool-array shapes,
dispatched in NovaChat + the LFM3 gate, gated under the
`automation` cap, 120 s bounded wait (a wait bound, never a
kill), wearing a terminal step; (3) typing `nova` in the
terminal loads HER there — the same NovaChat pipeline, same
store/memory/tools, replies print in the terminal, `exit`
returns to the shell; (4) the terminal toggle sits on top of
the chat bar beside the model picker (modelBar), out of the
composer input row; composer geometry unchanged; the terminal
surface keeps its vc73 landscape-while-up form.

## What is proven

- All four tracks landed per the lane protocol (rm+mv onto
  fresh inodes; vc73 frozen twins re-verified unchanged —
  bridge `c22743d0…`, manifest `a3f1c84b…`). Per-file hashes and
  diffs: ~/workspace/nova-vc81/FENCE-RECORD-VC81.md §2 and
  workers/trackA–D notes.
- Host fixtures: terminal wiring 37/37, Nova-in-terminal 32/32,
  icon move 20/20 (+16-failure negative control on the vc73
  tree). The shell-tool fixture (36 checks) is written; its
  first run rides the battery, below.
- NovaAutoRun.kt is byte-identical to vc73: the automation
  batch's exec firewall is untouched — the shell tool is
  reachable only as a top-level tool, never from a batch.
- Finisher census: manifest vc=81/vn=15.4.4; all four fixtures
  present and registered in tests/run-fixtures-parity.sh;
  shell routing at NovaChat.kt:2220 + NovaLfm3ToolcallGate.kt:642;
  panel hook at NovaTerminalPanel.kt:468; exactly one
  "Toggle terminal panel" construction site.
- Build attempt 1 (build.sh, `set -eu`): AAR/hollow-jar gates
  PASS, self-bundle PASS (sha `20b02be4…`), aapt2 PASS
  (unsigned.apk 3,814,430 B; vc=81/vn=15.4.4/minSdk 26/
  targetSdk 35), **kotlinc PASS (327 classes, warnings only),
  javac PASS, R classes PASS** — then **d8 was OOM-killed**
  under VM-wide memory pressure from five-plus sibling compiles
  running at once. No red in this build's own code; the failure
  is environmental and is recorded as such in the fence §4.

## What is NOT done (plainly)

- d8 → package → zipalign → sign → build.sh's post-build gates:
  not run (d8 killed; compile then held by the owner's queue
  order before any retry).
- The full parity battery (incl. the grudge verifier and the
  shell-tool fixture's first run): not run. NOT-RUN counts as
  an error — this build does not freeze until it passes.
- No staged APK exists. No binary truth claimed.

## Finish runbook (on the parent's GO)

1. `cd ~/workspace/nova-vc81 && bash build-resume.sh`
   (build.sh's own variables + its d8→end tail, diff-verified
   byte-identical; reuses attempt 1's completed outputs. If d8
   is OOM-killed again, re-run the same script — each attempt
   is cheap; if the resume path itself ever looks suspect,
   fall back to a full `bash tree/build.sh`.)
2. `cd ~/workspace/nova-vc81/tree && bash tests/run-fixtures-parity.sh`
   — full battery; worst honest number stands in the fence.
3. Stage ~/workspace/Nova-v15.4.4.apk from
   tree/build/Nova-parity-dev.apk; verify from the binary:
   vc=81/vn=15.4.4, minSdk 26, targetSdk 35, signer
   0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6;
   record size/MD5/SHA-256 in the fence §6 + battery in §5.
4. Freeze snapshot + REGISTER line; update this report to
   FROZEN. Delivery is the parent's job.

## Snapshots

REGISTER.txt: step0-inherited, step1-version-stamp,
step-trackD/A/C/B, step-integration,
step-finisher-start-20261118-150207,
step-finisher-hold-20261118-155821.
