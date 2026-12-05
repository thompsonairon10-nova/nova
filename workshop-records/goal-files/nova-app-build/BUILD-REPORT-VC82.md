# BUILD REPORT — vc82 / Nova v15.4.5 (FACE build)

**Status: source-complete; binary freeze pending compile
turn #7.** Owner order 2026-11-18 10:56 EST lines heavy
compiles up one at a time in version order; this lane waits
for the parent's GO. Everything that does not need the
compiler is done and gated.

## What this build is

The chat face, exactly as the owner set it 2026-11-18,
based on the **frozen vc73 tree** (copied into the lane,
never edited in place; no sibling-build changes merged).
Full evidence: `~/workspace/nova-vc82/FENCE-RECORD-VC82.md`.

## The five face items + the reaction law

1. **Chat bar of record (the approved reference design)** — "+" and mic;
   typing turns mic to SEND; while she answers, STOP;
   typing on Stop returns SEND. That machinery was already
   vc73's; vc82 removes the one thing that broke the spec:
   the send button's solid teal disc. Send (and Stop, same
   button) now render **bare** — no bubble, circle or
   border. Button box and geometry unchanged.
2. **No icons at the bottom** — already true in vc73 and
   now proven by census: the bottom tab bar object is never
   assigned anywhere; tabs live in the left panel.
3. **Left-panel icon = "Dots + lines", bare** — new glyph
   (three dots + three lines, drawn in the tree's own icon
   style), panel disc behind it removed. Owner picked the
   glyph by card tap from five options.
4. **Tab glow** — the current left-panel tab now wears a
   pale, soft teal halo (#2EA89A, radial falloff, no
   border), the same in both themes, a little lighter than
   the first light demo, as ordered.
5. **Standard look + invariant** — deep teal #0B6E63
   accent, his messages filled teal right-aligned, flat, no
   glass. The chat bar's locked geometry is untouched: the
   patch changes no LayoutParams line, and the strip-rect
   computation takes no panel-state input.
6. **Reaction law (2026-11-18 08:58 EST)** — her emoji
   reactions are a tap-back badge on HIS message, never a
   standalone emoji message. Chartered where the behaviour
   is defined: the prompt teaches it in so many words, and
   the one reply parse every path passes now converts a
   whole-reply bare emoji into the badge and stores no
   message (the directive path already worked this way).

## Verification so far

- Base copy: sha256 census **493/493 byte-identical** to
  frozen vc73 (the sandbox blocks the classic copy tools —
  the lane used a proven streaming-copy route; see fence
  §ENV).
- Lane source battery, baseline-vs-delta against the
  frozen tree: **42/42 PASS, 0 FAIL**.
- Patch of record: `~/workspace/nova-vc82/changes/vc82-face.patch`
  (7 file sections, machine-generated from the actual diff).
- Build runs: run 1 SIGTERM'd mid-kotlinc by a session
  restart (no error); run 2 reached d8 and was OOM-killed
  under five-way compile contention. The build's own
  post-build gates (badging, signer, dex census, bundle
  hash, DT_NEEDED, bridge census) run with the freeze
  build and are **not yet run — stated plainly, not
  passed over**.

## At the GO (compile turn #7)

1. `workers/resume-build-vc82.sh` (syntax-checked): verifies
   run 2's stage outputs, re-runs d8 heap-capped, then
   build.sh's own packaging/signing/gates verbatim.
   Fallback: full `bash build.sh`.
2. Read the signed binary's TRUE badging; place the frozen
   APK at `~/workspace/Nova-v15.4.5.apk`; record size +
   sha256 here and in the fence; take the step4 freeze
   snapshot. Expected from the manifest: versionCode 82 /
   versionName 15.4.5 / minSdk 26 / targetSdk 35, signer
   unchanged (debug keystore, androiddebugkey).
3. Delivery (upload) is the parent's job.
