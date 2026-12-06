# BUILD REPORT — vc98 / Nova v15.5.11

Frozen 2026-11-19. Lane: ~/workspace/nova-vc98/. Fence: FENCE-RECORD-VC98.md in that lane.

## The file

- ~/workspace/Nova-v15.5.11.apk — 44,078,456 B
- MD5 85214da607d30ffc4ad30868166c1ba3 · SHA-256 e677f55b184f0aca651922a77a9cc89f8cf0e8e1c428a6475fcef2a4acdb33ce
- com.nova.agent, versionCode 98, versionName 15.5.11, minSdk 26, targetSdk 35, lineage signer (installs over v15.5.10, data preserved)
- Battery of record: 102 suites, ALL PASS (6,024 PASS check lines), grudge gate green. NOT uploaded by the lane — the parent verifies and delivers.
- **Device proof is PENDING for everything below.**

## What shipped

1. **Her debugging loop, rebuilt to the owner's ten steps** (his text of 2026-11-19 13:21 EST). Her self-repair now runs as a diagnosis session: exact symptom + baseline snapshot first; cheapest checks next (snapshotted, so a later mismatch reads as a diff); causes ranked by probability and ease, each with its prediction; one test at a time with a snapshot before and after; the root cause with its evidence chain; the smallest fix — originals kept, nothing changed in place; verify against the baseline with the unverified named out loud; a side-effect diff; a new result becomes the new baseline with the history kept; and where she can't run it, timestamped log excerpts are the evidence, saved before anything overwrites them. Her repair reports take that shape, and every conclusion points at a saved snapshot or journal entry. The loop adds no new repair power — vc96's restore-warrant law stands untouched, and anything beyond her repair domain is reported, not attempted.
2. **Her app-building loop in the run machinery** (steer 13:28 EST). Every multi-step run now keeps a build record: goal + acceptance checks pinned and snapshotted before work starts, her measured environment read recorded first, a snapshot after each completed step (every one a known-good point), real error text journalled when a step fails, a break dropping into the debugging loop as a cited diagnosis session, the acceptance checks re-read at the end, and a closing statement of what ran and what didn't — gaps named, never smoothed.
3. **The coding loop's patch form** (steer 13:29 EST). The debugging loop's fix step records the fix as a reviewable patch — the full patch text verbatim in the session record, the original untouched in the snapshot — naming the procedure the repair will actually run, the exact keys it touches, and the source snapshots; where a value can't be known before the fix, the patch says so instead of inventing one.
4. **vc97's PARTIAL closed.** A settled chat's original is now exported to Download/Nova-Exports and indexed BEFORE its summary replaces it — in the automatic pass itself, not just where a publisher is handed in — and a failed export blocks the conversion with the transcript intact. The no-export path is closed off (fail-closed), and the Logs & snapshots page states the process in one line.
5. **The name rule** (orders 13:35 + 13:47 EST). Her in-app documents carry no "Muse" at all — 16 occurrences renamed or reworded truthfully, the doc map rewritten in her own terms — and a permanent validation gate scans all her documentation in the source tree AND inside the shipped APK, line-precise, failing the build if the word ever returns. Functional provider/API names were NOT renamed; 20 of them plus the model catalogue's pairs are listed with locations and reasons in the lane's CLEANUP-CORRECTIONS.md, for the owner's word.
6. **Documents** (go-order 13:30 EST): all three loop documents ship in-app and indexed (debugging.md, app-building.md, coding-loop.md — docs set 28), the affected component documents updated to match what shipped, updates.md's vc98 section written, and the capabilities master gained its rows in-build.

## Honest limits

- Everything above is code-level, fixture-proven on the host. None of it is proven on the owner's phone yet.
- The diagnosis patch names procedures, keys and source snapshots exactly; the VALUES a settings repair copies are chosen by the procedure at repair time from the verified snapshot it selects then, and the patch text says so — no value is ever pre-claimed.
- Build-loop acceptance checks are re-read at settle, never re-executed (a run's tools are not re-run against the world); the record states which checks could not be re-read, with reasons.
