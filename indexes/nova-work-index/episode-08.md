# Episode 8 — The disk that was "not full" but full (all era, worst on 2026-11-20/21)

**Symptom:** Builds and batteries dying at packaging, signing, and temp-file steps while the disk showed ~45 GB free. Deaths of record: vc125's build runs 1–2; vc127's first three freeze builds; vc128's freeze battery attempt 1; vc129's freeze run 1 (a temp-file failure mid-run); vc130 build 1; vc131's packaging; vc132 runs 1–4 (with silent kills at the dex/link stages); vc134 builds 1–2; vc135 builds 1–2; and the bake window of 2026-11-21 00:11 EST, when seven builds running at once filled the quota and blocked all writes.

**Cause:** The account quota on the home volume is the binding limit, not the volume — writes fail with a quota error while space looks plentiful; the 512 MB temp disk filling to 100% killed two more runs.

**Fix / rule:** The lane-close sweep law — when a build closes, its working copies are purged **permanently** (never via trash; trash still counts — 16 GB once sat in trash, 14 GB of it one old toolchain copy). Purges of record: ~50.6 GB of closed-build scratch before vc125's run 3; ~7.3 GB after vc128's bake; ~9.2 GB at vc129's freeze; ~5.9 GB at vc126's deletion; and on 2026-11-21 the build-output scratch of 14 closed/finished builds (disk 104 GB → 85 GB used, 65 GB free). No tree, record, fence, or delivered file was touched by any purge.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
