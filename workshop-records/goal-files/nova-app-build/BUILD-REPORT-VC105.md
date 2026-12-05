# BUILD REPORT — vc105 / Nova v15.5.18 — the steps form, amended

**Status: FROZEN. Not uploaded — the parent verifies from the binary and delivers.**
Fence of record: `~/workspace/nova-vc105/FENCE-RECORD-VC105.md` · Charter: `~/workspace/nova-vc105/STEERING.md` · Phase 1 design: `~/workspace/nova-vc105/INSPECTION-AND-DESIGN.md` · Approved preview of record: `~/workspace/nova-debugging-preview/steps-fade-preview.html` (owner's "That's it", 2026-11-19 19:10 EST).

## The frozen file

- `~/workspace/Nova-v15.5.18.apk` — 44,652,537 B, MD5 `af9f869fd6a1e318953fcfe0485bc967`, SHA-256 `597a733bcad41817613c5b6c0bafced964b76cbfb8b5157c81a24ab01b13a5e7`
- com.nova.agent · versionCode 105 · versionName 15.5.18 · minSdk 26 · targetSdk 35 · lineage signer `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` — verified from the binary.
- 36 documents inside the shipped APK (new: steps-and-thinking.md, 3,048 B); shipped-docs name scan = 0. Installs over v15.5.17, data preserved.
- Base: the vc104 frozen tree, copied before any change (source file-list verified identical); the vc104 lane untouched.

## Battery of record (battery-2, coordinator-run, final frozen tree)

**111 suites — 6,313 PASS / 4 FAIL.** Grudge gate green (11/11); bridge census PASS in build.sh. The 4 fails are the vc102-link-check live-socket legs — environment-blocked by this VM's Java-TCP gate (`other_tcp=Deny`), byte-identical code since vc102, carried under the owner's named exception from the vc102 delivery; cross-evidence of record stands (fixture server proven end-to-end by a Python client in vc102). If the setting is ever flipped to Ask, the 4 can be rerun for real on this frozen tree with no code change. Battery-1 (6,303 / 10) dispositions are all recorded in the fence: 2 lane-paperwork stagings, 4 ordering-pin corrections (chartered census shapes; ordering proven by character offsets), and 1 root source fix (below).

## What shipped — the owner's five changes to the steps/thinking form

1. **The header names the deed.** The fixed header word is deleted root-and-branch. Every step now carries a `doing` phrase (a short gerund in her voice — "Searching the web" — distinct from the tool-name title and the tell sentence), and the header shows the current step's phrase, keeping the last one at rest. The phrase is a REQUIRED emit parameter (no default, no `@JvmOverloads`): an unphrased step is a compile error. Census: 33 direct sites + 46 helper-door callers phrased (incl. a third door, NovaCalendarDoor, the first census missed; NovaAutoRun derives per-action phrases); the tree's one Java caller phrased; 5 never-rendered model/brain sites exempt by name in the fixture. The census fixture scans Kotlin AND Java.
2. **Steps fade and their space closes.** Settle timestamps are persisted model data stamped through ONE settle door (the single `state=` write-point, fixture-pinned); the run's settle moment is stamped once on the message. A settled step holds 450 ms, then fades over 800 ms (alpha + height, cosine ease) on a 50 ms clock ticker — the house clock-drawn idiom; hosts are transparent, never a colour wash. The blue files-changed bar fades at run end, height collapsing with it. **Her answer does not wait for the sequence.**
3. **The Thinking fades too.** When the steps finish, the Thinking goes with them; at rest the thread holds her answer + the steps header, nothing else of the run.
4. **The header is the record's door.** One pure `blockMode` door (LIVE / LIVE_ORPHAN / TRANSITIONAL / CLEAN / RECORD) decides every block's rendering. Tap the header → the FULL record returns (every step, the blue bar with its working diff index, the Thinking folded to its slim tab); tap again → clean. Record DATA is permanent in the transcript JSON; the door's open state is per-activity-instance (named). Transition guards prevent snaps and cross-run fade theft. No separator lines — the verdict stands (hairlines died in vc94; remaining strokes are inside pieces only; a pin asserts no divider returns).
5. **No separators** — as above; regression-pinned.

**Two charter questions disposed in-design:** thinking-only turns get a door too (header phrase "Answering", keyed by thinking episode) — previously the one block the fade could not reach; her between-steps notes ride the same door uniformly (a one-line gate exists if ever ordered otherwise). **Flagged, not changed (§4.5):** the diff index still shows a file's latest episode diff — pre-existing vc91 behaviour, named in the fence for the owner's word if he wants it changed.

**Root fix the fixtures caught:** the lane's first full-source compile failed at javac — the tree's only Java emit caller (NovaWorkService, scheduled jobs) predated the new required phrase parameter. Fixed in source with its phrase ("Running your scheduled job"); the strict signature that caught it was kept deliberately, and the census gained its Java leg in the same motion.

**Seam reconciliation:** the model and renderer workers each built the pure seams; the model's set is the single implementation of record (11 duplicate definitions deleted, 12 call sites re-pointed, defined-once grep-verified; JSON keys matched; two renderer guards folded into the model set, not lost).

## Documents (law, in-build) + the IDE part

- NEW `steps-and-thinking.md` — the component's law had no document of its own since vc91 (ruling R1); stale carriers corrected in place (ide.md, phone-core.txt, nova-contract.txt §11, terminal.md). `index.md` updated; `updates.md` v15.5.18 section states the five changes and the supersession explicitly (historical sections not rewritten — ruling R2). Shipped set 35 → 36.
- **IDE part (owner 19:12 + 19:13 EST):** the IDE capabilities record carries the amended form as a full exact-copy entry (five changes in full; counts unchanged at 132; no status upgraded), its implementation note corrected to the evening's disposition — the IDE app carrying the form is delivered whole by the PC IDE lane (`~/workspace/nova-ide-vc105`). Her in-app ide.md kept true in the same build. **Flag carried:** the record's vc101 router entry still says "the PC implementation is the owner's build" — stale against the 19:13 disposition, named in the fence, out of this build's chartered scope.

## Gate-expectation corrections (all PRE-FREEZE, reasons in the fence)

G1–G7 from the Phase 1 gate audit (steps-law pins inverted to the amended law; vc73-era render pins re-expressed over the door; the vc89 fade pins replaced by the one vc105 system; settle-door re-pins; the deleted `stepsExpanded` pins carried to `recordOpen`; separator absence pinned by addition), G8 + G9 found by the fixtures worker (a docs-census pin strengthened to assert both namings; a vc93 pin re-bound from a symbol dead since vc91 so it reads its fact again), the docs census 35 → 36, and the 4 battery-1 ordering pins. Sign-off of record: the owner's 2026-11-19 19:10 EST "That's it" + the charter. No assertion deleted without a stronger or equal replacement; the one production defect was fixed in source, not in a gate.

## DEVICE PROOF PENDING

The amended form on a real run on his phone: the header naming each deed as it changes; steps fading with their space closing; the Thinking going at run end; the thread resting at answer + header; the full record returning on a header tap (diff index working, Thinking as its slim tab). Plus: a thinking-only turn behind its "Answering" door; a note's record behind the door; blocks resting CLEAN after an app restart over permanent record data. Motion is 50 ms ticker-cadence clock drawing — fixtures pin the arithmetic; only his phone proves the feel.
