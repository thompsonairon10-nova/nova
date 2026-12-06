# BUILD REPORT — Nova v15.3.6 (vc73)

**The cleanup build.** Everything you ordered out is out — the
emergency builder, the whole PC-remote stack, the Google setup, the
right-side panels, the working dim, and all of Settings. The Termux
builder and your Top 100 roster are in. The finish is your standard
look, dark, fixed. Frozen 2026-11-18, battery green, ready to prove
on your A16 — nothing below claims a device pass.

## Owner summary — what changed, in plain words

- **Gone:** the emergency builder and every trace of it (plus a
  one-time cleanup on first run that deletes the ~365 MB of builder
  files old versions left in Nova's storage on your phone — it
  counts what it deletes and writes the number in her journal).
  The PC link, tunnel, pairing, Monitor, phone-jobs and the
  built-in SSH client. Google sign-in and its gate — the app opens
  straight to chat. The right-side panels (steps and Preview) with
  everything that fed them. The dim while she works. **All of
  Settings** — every page, the index, and the gear itself.
- **In:** the **Termux builder** — Nova drives the Termux app to
  build on the phone. Setup is chat-first: she walks you through
  the one-time taps in chat and reads the state herself. Finished
  builds land in Downloads with an install offer. And the **Top
  100 roster** — your ranked 100 specialists, working as her
  workers behind the chat, invisible machinery.
- **Fixed:** `/model` and `/key` work as chat commands again, with
  no working model needed. `/key` now runs entirely in chat (she
  asks, you paste, it's saved and confirmed masked). The "show my
  notifications" chat door's bug is fixed.
- **The terminal** does what you settled: pull it up from the
  bottom and the app turns sideways while it's up; put it away and
  it's upright again. (The record shows my two wrong readings and
  your corrections — see the fence, §3.10.)
- **The look:** your standard-look file, exactly — flat, solid,
  dark. No glass, nothing see-through. There is no theme switch
  anymore because it lived in Settings; the dark standard is the
  fixed appearance.
- **Two things lost their only door** when the panels went
  (fence-recorded as RE-HOME PENDING your word — nothing new was
  invented): previewing/editing a produced file's source (its Save
  door still works), and the steps replay view. Say the word if
  you want either re-homed.
- **Still owed on your phone (no lab can prove these):** the
  Termux proof (gate G-13) and the terminal sideways check (G-14),
  plus the finish's eyeball. The build is **ready to prove**.

## File identity (from the binary)

| | |
|---|---|
| File | `~/workspace/Nova-v15.3.6.apk` |
| Size | 43,824,505 bytes (vc72: 52,648,122 — the removals show) |
| MD5 | `04412b8b5999b60f852a62f4bae202d9` |
| SHA-256 | `41a9242f63609740ed18b2c799750257c3239cb4c5bcd97f456679bbbb29a7a4` |
| Package | com.nova.agent |
| versionCode / versionName | 73 / 15.3.6 |
| targetSdk (binary) | **35** — vc72's paperwork claimed 37 for a binary that was 35; this build keeps 35 and says so (fence §1) |
| Signer | SHA-256 `0c18ffe6…e60e6` — unchanged debug-lineage keystore (a standing finding; release needs the owner's keystore ruling) |

## Battery

**2,347 counted PASS / 0 FAIL**, every suite ALL PASS (STEPS /
ATTACH / ROLE / FIXTURES), grudge gate: all 10 grudges
CHECKED-PASS or RETIRED (recorded). Build gates inside `build.sh`:
bridge census PASS (141 methods), NEEDED census PASS.
Floor method: vc72's battery (4,148) minus gates whose subjects
your 2026-11-18 orders removed (EB, Firebase, tunnel, glass,
preview, Settings fixtures, the old stale-text suite) plus the new
named gates (Termux 118/0, roster 24/0, standard look 126, dim-out
15/15, panel-out 47, Settings-out 64, terminal 20/20, EB cleanup
10/10, the new stale-text census). Every retirement and re-pin is
listed with its order in the fence §6 — no gate was edited to turn
a red green. The coordinator re-ran the build and the full battery
independently at the freeze; the build reproduced the worker's APK
byte-for-byte.

## Per-track landing evidence

Worker reports live in `~/workspace/nova-vc73/workers/track1…10/`;
the fence (`~/workspace/nova-vc73/FENCE-RECORD-VC73.md`) is the
record of detail. Headlines:

- **Track 1 (removals):** absence censuses pass for every removed
  system; `assets/index.html` (1.5 MB retired face) out on
  evidence; `.MainActivity` kept whole — its OAuth trampoline
  serves the kept Workspace leg, not the removed sign-in; EB
  on-device cleanup landed (census-then-delete, journalled).
- **Track 2 (Termux bridge):** wire format pinned from Termux's own
  source; aapt2 arm64 overlay pinned by sha256
  (`b859b41f…3e4a0`); fixture 118/0; manifest entries verified in
  the shipped binary.
- **Track 3 (roster):** 100/100 mapped from the MIT agency-agents
  clone (provenance recorded); selection fixture 24/0; spawn rides
  the deciding phase (the PC spawn road was removed by the same
  day's orders — named deviation, fence §3.3).
- **Track 4 (wiring):** Phone builder page built — then deleted
  with Settings under Amendment 13, its job carried into chat;
  slash dispatch + notifications fix live in the shipped tree.
- **Amendments 8/9/10/11/13 workers:** standard look (126-check
  fixture), both panels out (47), dim out (15/15), terminal final
  spec (20/20), Settings out (64) — each with its own report and
  snapshots.
- **Amendment 12 sweep:** keep-set census over the whole tree;
  accounting and the 4-item UNPLACED list in fence §3.11/§5.

## Reconciliation against the audits

- **Audit A:** notifications machinery present-but-buried → the
  chat door is fixed and is now the front door (the Settings row
  died with Settings; the inbox surface itself survives). F-2
  residual and the H-5 observation were panel/shell items — the
  panels are deleted; the sign-in-gate defect (A-3) is moot, the
  gate is gone.
- **Audit B:** stub/absent list — (1) EB absent → removed by
  order, replaced by the Termux bridge; (2) `/model` + `/key`
  absent → restored, model-less; (3) Monitor stream not
  completable from the phone → removed by order, G-9 retired;
  (4) stale pairing text → removed with the slot. Wired-but-
  unproven items keep their state honestly (LiteRT-LM leg, voice
  audio, cold-start provisioning G-12).
- **Audit C:** (1) G-1 → the builder it gated is removed; the
  successor's proof is G-13. (2) EB carriage figure → corrected in
  fence §1 (true vc72: 11,089,783 B). (3) targetSdk misstatement →
  corrected; vc73 ships and states 35. (4) "phone-shell WIRED on
  the sandbox" contract claim → rewritten; the sweep's stale-text
  census now gates present-tense claims of every removed system.
  (5) Headline device gates → G-2/G-9 retired unproven; the rest
  carried openly. (6) The 1.5 MB retired face → removed.
  (7) Gradle-engine ceiling → the EB is gone; Termux runs real
  Gradle on the phone, bounded by the A16's RAM (named in the
  research of record). (8) Debug signer → unchanged by
  instruction; still the owner's ruling to make.

## Gate register

OPEN: **G-13** (Termux proof on the A16 — ready to prove),
**G-14** (terminal sideways eyeball), carried G-10/G-11/G-12 and
the new finish's eyeball. RETIRED: G-2, G-9. Grudges:
GRUDGES-VC73.md — P1/P2/P6 carried on live gates, P4 re-mapped,
P8 on the new stale-text gate, P3/P5/P7/P9/P10 retired by your
2026-11-18 orders (recorded, not passed).

## Honest residue

- RE-HOME PENDING (2) and UNPLACED (4) — fence §4/§5. Nothing
  else is left standing outside the keep-set.
- The LFM3 tool route is dark until a fresh full-marks v2 exercise
  runs on device (its exercise changed when sendToPC left) — the
  gate's own law, stated not hidden.
- The roster's on-device asset loading and the bridge's live
  behaviour are unproven until G-13 runs on your phone.
- Amendment 14 (terminal icon move) was held by your word at
  05:47 EST before any work began; it belongs to the next build,
  with the Library/Spaces/SSH items and the Feeds addition.
