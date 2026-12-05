# BUILD REPORT — vc85 / Nova v15.4.8 (THINKING-TWICE FIX)

**Status: HELD — NOT FROZEN (2026-11-18).** All source work
is complete and the fixes compile (kotlinc + javac clean in
run-3 before the stop). The final compile is HELD under the
owner's 2026-11-18 10:56 EST queue order (heavy compiles one
at a time in version order; vc85 is #10, after vc76–vc84,
released by the parent's GO). Battery and binary truth fill
in at the freeze. Full record:
~/workspace/nova-vc85/FENCE-RECORD-VC85.md.

## What this build is

vc75 (v15.3.8, the work-display build) whole, plus root
fixes for the four thread-display faults the owner reported
from his A16 on v15.3.8 — nothing else. Base: the frozen
vc75 tree, copied byte-identical into the lane
(diff -rq clean, 562 files).

## The four faults and their root fixes

1. **Thinking twice** (09:05 EST screenshot) + 2. **the
   expanded box below the answer instead of above it**:
   the local turn's settle snapshotted its episodes onto
   the message but never drained them from the live list,
   so renderChat painted them a second time at the live
   position, under her answer. Fix: the settle now drains
   — `NovaSteps.drainSettledEpisodes()` (new; spares
   wire-owned steps of a concurrent PC stream), called by
   `NovaChat.appendNovaWithSteps` right after both
   snapshots. The one remaining box is the settled one, at
   the top of her message.
3. **"The thinking box never close when she finishes"**
   (09:58 EST): the completion fold fired in the model but
   the leftover live render resolved expansion through the
   live default (expanded), masking it forever. The same
   drain removes the mask — a completed turn has no
   live-shaped render; its box's end state is FOLDED,
   tappable to re-read.
4. **"It doesn't automatically scroll down when the
   message finishes"** (10:01 EST): the settle's render
   chain (transcript render + phase render + coalescer)
   rebuilds the ScrollView per render — the first render
   decided "bottom" and consumed the growth baselines,
   but its one-shot scroll action died with its view
   before layout, and the surviving render could only
   "restore". Fix: `NovaMainActivity.pendingBottom` — the
   bottom decision is an intent that survives the chain
   and is applied by the first view that reaches layout,
   against the final content; cleared on application, on
   chat change, or when he has scrolled away. The pure
   decision tables are unchanged.

## Proof

- New fixtures, written and registered (run pending the
  held compile): Vc85SettleFixture (`vc85-settle-check`,
  18 checks — the screenshot turn's composition: exactly
  one thinking element after a completed turn, folded,
  at the head of the record; the fold firing; the live
  masking mechanism; wire-sparing; text-less drain) and
  Vc85ScrollFixture (`vc85-scroll-check`, 12 checks — the
  settle chain over the pure scroll tables + the intent
  wiring by source shape).
- Compile smoke: build run-3 completed kotlinc + javac
  clean on the fixed sources; stopped in d8 by the queue
  order (log: ~/workspace/nova-vc85/workers/
  build-vc85-run3.log). Not a battery number.
- Battery: NOT RUN YET — no freeze is claimed without it
  (no-build-on-red; NOT-RUN counts as error).
- No inherited gate expectation was edited: the fix keeps
  the snapshotted lines Vc75DisplayFixture pins, verbatim;
  the drain is a separate call after them.

## Remaining on the GO

1. `bash build.sh` from ~/workspace/nova-vc85/tree (full
   run; build.sh's internal gates must pass).
2. `bash tests/run-fixtures-parity.sh` from the tree root
   — full battery incl. both new suites + the grudge gate;
   worst honest number into the fence.
3. Verify the APK from the binary (size/MD5/SHA-256,
   badging vc=85/vn=15.4.8/minSdk 26/targetSdk 35, signer
   unchanged 0c18ffe6…e60e6), stage
   ~/workspace/Nova-v15.4.8.apk, snapshot the freeze, and
   complete §6–§7 of the fence.
4. Delivery is the parent's job (not this lane's).

## Device proof owed (his hand, one plain sentence)

Install v15.4.8 and ask her one plain question: ONE
thinking box, folded at the top of her answer when she
finishes, tap to re-open — and the thread sitting at its
newest end when the turn finishes, no hand scroll.
