# BUILD REPORT — vc90 / Nova v15.5.3

**Status: FROZEN GREEN.** Full battery: **4,366 PASS / 0 FAIL**
(BATTERY-EXIT=0, FIXTURES: ALL PASS, grudge gate pass, bridge census
PASS). Full record: `~/workspace/nova-vc90/FENCE-RECORD-VC90.md`.

## The file

- **~/workspace/Nova-v15.5.3.apk**
- 49,558,839 bytes
- MD5 `eb7e083e786a1ced19821df25d146f43`
- SHA-256 `6c34538a18c1ba7093c9d630fbbe75ba45bdd2d004d5b14ef6728bae9344a28a`
- versionCode 90 · versionName 15.5.3 · targetSdk 35 (from the binary)
- Signer: lineage debug cert SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`

Not uploaded — the parent verifies from the binary and delivers.

## What changed (owner orders, 2026-11-18 evening)

1. **Builder-setup narration** — she reads the Termux bridge's live
   state before speaking; no F-Droid/install checklist; the grant is
   her runtime permission pop-up.
2. **Logo glow OUT** — no colour cycle, no halo, ever; the logo keeps
   its own colours in all states.
3. **Telephone + knowledge OUT, root-and-branch** — the in-chat voice
   call and the self-knowledge corpus are deleted entire.
   **Named consequence: NovaCall held the tree's only TTS engine —
   v15.5.3 ships no speech engine; her answers are text-only.**
   Real Calls & texts capability untouched.
4. **App preview OUT** (the work panel itself was already out in
   vc73; vc90 removed NovaAppFlow + the preview host/doors). Steps
   in the chat thread stay.
5. **Settings → Memory page** — edit/delete/save over the one store,
   timestamped saves, edits honoured on next load.
6. **Settings → Rollback page** — automatic saves listed with
   date+time; delete any save; pick a save and restore.
7. **Personality: one blend, modes OUT** — all six registers + seven
   traits always on from first run; no mode state or switching
   anywhere; she just does it.
8. **Clear messages + Compact** in each chat's management controls;
   compact keeps a visible brief in the chat; her long-term memory
   store is never touched (battery-proven byte-identical).
9. **Automatic compact — the whole Hermes system**, natively in
   Kotlin: dual layers (usage-anchor + 85% hygiene backstop),
   thresholds (50% / ≥75% floor under 512K / absolute cap /
   per-model), three phases (free pruning, protected head, one
   uncapped reference-only summary call), prepared compaction that
   applies visibly + atomically, micro-compaction, empty-summary =
   failure with escalating cooldowns (60s→300s→900s), per-chat locks
   + commit fences, finished line states Compact #N + amounts
   (~70% folded, oldest first). No Hermes behaviour lacked a native
   equivalent — none was dropped.
10. **Thinking box** — header only "Thinking"; no model/provider/
    role strings in any turn header in any state; regular plain-text
    thinking with a TYPEWRITER reveal; her answers bubble-free.
    **Correction (owner 21:52 EST):** a finished episode folds to a
    slim "Thinking ›" tab that STAYS in the thread, tappable to
    reopen — it does not fade away.

## Battery path

run2: 4,185 PASS / 33 FAIL → every failure classified in the fence
(30 STALE by a named vc90 change, 1 STALE over-broad token, 2 LANE,
1 REAL production bug — a phase-1 compact dedupe defect, fixed at
the root in NovaChat.cleanupPhase1). run3: 11 FAIL (correction-group
re-pins + two checks the run2 fixture crash had hidden). run4:
**4,366 / 0 — freeze.** All gate corrections are pre-freeze, each
listed with its reason in the fence under the parent's sign-off.

## Honest limits

- Nothing here is device-proven: the A16 has not run vc90; his
  on-device report is the final gate.
- No TTS ships (see change 3).
