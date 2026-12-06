# BUILD REPORT — vc78 / Nova v15.4.1 (REMOVALS build)

**Status: FROZEN 2026-11-18 (finisher 2, compile turn #3) — see the FREEZE addendum at the end of this report. `~/workspace/Nova-v15.4.1.apk` is the build of record.**

(Historical, superseded by the freeze addendum: the lane was complete and verified up to the build step, blocked first by the VM write gate and then held by the owner's compile-queue order. The removals were landed, hash-verified file by file, and the source-level absence census was green; per the no-build-on-red law — NOT-RUN gates count as errors — nothing was claimed beyond that line until the freeze run below.)

## What this build is

- Removals only, split out of the vc74 monolith by owner order (2026-11-18 08:27 EST): **Library OUT (tab + knowledge), Spaces OUT (tab, knowledge, lines, codes), SSH OUT (surface + knowledge).** Nothing else changes. No Goldfish panel (owner-banned). Signer unchanged. Based on the FROZEN vc73 tree; sibling builds (vc75/vc76/vc77) not merged.
- Starting material: vc74 Track 1's landed removals (snapshot step-2, 2026-11-18 12:38 UTC), verified three ways before harvest: the coordinator's own hash delta, an independent base-census worker, and an independent delta-review worker. All three agree: the delta is exactly the removals + lane adaptations + one new census fixture.

## What landed (all hash-verified against the vc74 step-2 snapshot)

- 19 files patched to their post-removal state (NovaScreens.kt, NovaScreens2.kt, NovaMainActivity.kt, NovaStore.kt, NovaContext.kt, NovaChat.kt, NovaAppFlow.kt, nova-systems.md, nova-contract.txt, 4 docs, 6 re-pinned fixtures) — each lane file's SHA-256 equals the snapshot member's.
- Census fixture created byte-identical, then renamed/adapted for vc78 (`Vc78RemovalCensusFixture`, battery key `vc78-removal-check`); no check weakened — the TAB_IDS assertion is the step-2 original, which already expected chat/ideas/goals on this base.
- Battery script re-pointed to the vc78 lane (final hash == transform target; zero vc74 paths remain).
- 4 drawables deleted (ic_tab_library ×3, ic_line_shapes). Manifest stamped versionCode 78 / versionName 15.4.1 (only diff vs base, with the lane-path lines in build.sh).
- Deliberately NOT harvested: vc74's 3-line `workers/track2→track5` re-point inside Vc73TermuxFixture (vc74 lane bookkeeping). vc78 keeps vc73's fixture and carries the genuine track2 deliverables byte-identical (md5-verified), so those checks run as they did in the vc73 lane.

## Absence census (source level, coordinator-measured on the landed lane)

| Item | Before (vc73 base) | After (vc78 lane) |
|---|---|---|
| `library` tokens — src / assets | 67 / 69 | **29 / 63** (all survivors are named false friends) |
| `\bspaces?\b` tokens — src / assets | 182 / 159 | **39 / 159** (layout/disk wording only; no feature carrier in assets) |
| `\bssh\b\|openssh` tokens — src / assets | 5 / 23 | **0 / 15** (the 15 = protected roster keep-set) |
| 17 Spaces/Library feature symbols | present | **0 occurrences** |
| TAB_IDS | chat/ideas/goals/library | **chat/ideas/goals** |
| Store `"spaces"` default | present | **gone; `root.remove("spaces")` migration in** |

The frozen vc73 base was re-hashed after all work: tree-sha unchanged (`652a965b…`) — it was never edited, directly or through the lane's hardlinks.

## The blocker (evidence, not excuse)

This VM's write gate blocks the build toolchain in every session available to this coordinator:
- `javac`: `error while writing T: Operation not permitted` (clean-room probe, worker session, 2026-11-18 13:32 UTC).
- `cp` exit 1 / `rsync` exit 11 / `tar` extract exit 2 on pre-existing content; python writes land as 0-byte files (probe worker, 13:31 UTC).
The file tools work (that's how the lane was built), but javac→d8→aapt2→sign cannot run. Battery counts: **0 suites run — worst honest number: NOT RUN.**

## To finish (write-capable session; lane is build-ready)

1. `cd ~/workspace/nova-vc78/tree && bash build.sh`
2. `bash tests/run-fixtures-parity.sh` (includes `vc78-removal-check`, which asserts the census above against source AND the built APK)
3. Read badging from the binary (versionCode 78 / versionName 15.4.1 expected; targetSdk as actually built), verify signer SHA-256 `0c18ffe6…e60e6`, stage `~/workspace/Nova-v15.4.1.apk`, then complete this report + the fence with the real counts.

Full evidence: `~/workspace/nova-vc78/FENCE-RECORD-VC78.md`; lane workers: `~/workspace/nova-vc78/workers/base-census.md`, `~/workspace/nova-vc78/workers/delta-review.md`; snapshots: `~/workspace/nova-vc78/snapshots/REGISTER.txt` (step-0 inherited, step-1 removals landed).

---

## Finisher addendum — 2026-11-18 (HOLD, compile queue #3)

A write-capable finisher session took the runbook: the write gate probed **OPEN** (trivial javac compile-write succeeded with the tree's JDK 17). Two build attempts, neither completed:

- **Run 1** (`~/workspace/nova-vc78/build-run.log`): kotlinc, javac and generated-R stages completed; **d8 was OOM-killed (exit 137)** — five lanes compiling at once on a 7.9 GB VM (a sibling lane's d8 alone resident at -Xmx2G). Environment contention, not a tree defect.
- **Run 2** (`~/workspace/nova-vc78/build-run2.log`): re-run behind a memory-wait driver; reached the javac stage, then **stopped on the owner's order (2026-11-18 10:56 EST): heavy compiles line up one at a time in version order.** The driver/build process tree was killed and verified gone.

Lane snapshot `step-2-finisher-hold-20261118-155805` (REGISTER.txt): tree-sha `12fcb27a…` — the only delta vs step-1 is build.sh's own regenerated self-bundle (2 files); every removal source is byte-identical. No APK exists; the battery has still NOT RUN; **status remains NOT FROZEN**. The lane is build-ready and HELD — vc78's compile turn is #3, after vc76 and vc77, on the parent's one-word GO.

---

## Finisher 2 addendum — 2026-11-18 — **FROZEN** (compile turn #3)

Ran the §7 runbook on the parent's GO, as the only compile on the machine (owner's one-at-a-time queue; vc76 and vc77 already frozen).

**Pre-flight.** The lane's only in-tree build writes are the self-bundle files (`project/assets/self/manifest.json` + `self-bundle.txt`); both are lane-owned inodes (links=1) — no write-through path into the frozen base. All other build outputs go to `build-out/` + `build/` (created fresh; stale run-1/2 intermediates wiped first). The frozen vc73 aggregate (fence §1 formula) was taken before the build and re-taken after: **identical** (`6a6006cdc00f29f1e4e9af72d8f97e11aa38b4eddc1253961b857c9cf3e2ecfa`) — this run never touched the base. Note on that number: it differs from the coordinator's recorded freeze figure `652a965b…`; the delta predates this run and is confined to build-generated files — vc73's `tests/out/` battery outputs sit inside the formula's scope, and its two self-bundle files carry a 2026-11-18 15:04 mtime with a self-consistent manifest (bundleSha256 == bundle hash, i.e. a deterministic regeneration over unchanged sources). No vc73 source file changed.

**Build run 3** (`~/workspace/nova-vc78/build-run3.log`): `bash build.sh` clean end to end — **BUILD OK**. Self-bundle regenerated deterministically (3,825,781 B, same size as run 1's). All internal gates PASS, incl. bridge census (141 methods of record, missing: []) and the shipped self-bundle hash == manifest gate. No FATAL/FAIL/ERROR in the log.

**Battery** (`~/workspace/nova-vc78/battery-run.log`): `bash tests/run-fixtures-parity.sh`, exit 0 — **2,388 PASS / 0 FAIL; FIXTURES: ALL PASS.** The `vc78-removal-check` suite (Vc78RemovalCensusFixture) is **ALL PASS** against source AND the built APK (absence census of record: library src 67→29, spaces src 182→39, ssh src 5→0, TAB_IDS = chat/ideas/goals, all survivors named false friends / roster keep-set). Grudge gate: **10/10** (5 CHECKED-PASS, 5 RETIRED). No red was met; no gate was edited; the worst honest number is the only number: 2,388 / 0.

**Binary truth (read from the shipped file, not the manifest):**
- Staged: `~/workspace/Nova-v15.4.1.apk` — **43,791,414 B**, MD5 `5fb4a272d75d1b00eb73876347bcdda2`, SHA-256 `ee53e9d8dae82c4c6edfd8cfe594b47cc3a6eb5843790d86fe7cf44c082ed74e` (staged copy hash-identical to the built binary).
- Badging: `com.nova.agent`, **versionCode 78 / versionName 15.4.1**, minSdk 26, **targetSdk 35**.
- Signer: SHA-256 `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` — **UNCHANGED**.

**Freeze snapshot:** `step-3-frozen-20261118-164417` (snapshots/REGISTER.txt + manifest). Not uploaded — delivery is the parent's job. On-device proof still owed from the owner's A16 (one plain sentence, per the gates rule).
