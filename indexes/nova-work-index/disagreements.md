# Where the records disagree with each other

These are carried unresolved exactly as the report names them.

## 1.
Two builds wear v15.5.26 / code 118. vc124's fence carries paper stamp 118/15.5.26; vc128 delivered at 118/15.5.26. The same collision exists at 119/15.5.27 (vc125's paper freeze vs vc129's delivery). The delivery-order ruling resolves it in principle — paper stamps re-stamp at their own bakes — but the collision is still visible in the files, and one daily extraction flags vc129's reported identity as needing correction.

## 2.
vc112's frozen file and vc114's delivered file are both recorded at exactly 417,732,668 B with different MD5s and different trees. Neither build's record explains the identical size.

## 3.
vc109's delivery. A build report calls its file "only FROZEN"; the line of record counts codes 87–116 as delivered. Its actual delivery is not in the lane records sampled. Its file is gone either way.

## 4.
vc96. Its build record says FROZEN and its one upload was declined; the line of record's blanket "codes 87–116 delivered" would include it. No delivery link for vc96 exists in the register.

## 5.
vc128's Phase 2 arithmetic. The fence's FAIL dispositions (4 exception + 9 environment loss + 3 flakes + 3 corrected pins) sum to 19 against the manifest's 18 FAIL lines (6,830 PASS / 18 FAIL). The manifest number is the one the report carries.

## 6.
vc116's battery. The final report's merged view (125 ok / 2 false) vs the fence's run #1 (122 ok / 5 failed). The report carries run #1 as the worst honest number.

## 7.
vc117's battery. The daily summary ("7,137 passing, only the 4 exception legs failing") vs the build's final report (run 1: 7,137 PASS / 9 FAIL, the other 5 resolved standalone). Both stand; the report carries the 9.

## 8.
vc133's freeze state on paper. Its FINAL-REPORT.md still reads "FREEZE NOT DECLARED — battery outstanding," while its FREEZE-REPORT.md and the later daily entries declare it FROZEN at 120/15.5.28 with the 7,303/4 battery. The FINAL was never updated after the ruling that let the freeze proceed. The report follows the freeze report.

## 9.
vc126's two final reports. FINAL-REPORT.md closes the build RED (compile error, no APK, battery not run); FINAL-REPORT-2.md supersedes it (BUILD OK, battery 124/131 gates). Only the second report's header states the supersession.

## 10.
vc127's freeze-battery logs. A snapshot attributes the 4,197 PASS / 2 FAIL count to `freeze-battery.log`; on disk that count lives in `freeze-battery-seg1.log`, and `freeze-battery.log` is a different partial segment (1,758 PASS / 1 FAIL counted from the file). No final freeze number exists.

## 11.
vc133's bake verification gap. The bake logs end at the packaging stage, and the only APK inside the bake copy carries the freeze proof's MD5 — so no distinct baked binary can be confirmed from the files. The bake cannot be confirmed complete from the records.

## 12.
vc107's library census exists in both forms on disk — a raw FAIL on `libaaudio.so` and a PASS after a pre-freeze judgement that the library is OS-provided. Not a clean re-run.

## 13.
vc108's tool budget — the design derives 72,000 characters; the shipped constant is 78,000 by a ruling on a re-measured census.

## 14.
vc86 / vc87 / vc88 share one MD5 (`f503680a…`) — three version identities over substantially one binary (documents-only re-publications). They must not be read as three feature builds.

## 15.
vc78 carries two version identities in the records — the held-forever v15.4.1 and an in-chain v15.4.7 — a conflict inherited from that era's paperwork.

## 16.
vc96's battery totals differ between its fence (5,097 PASS) and a later rebuild (a 6,998 vs 7,000 total-checks conflict) — two legs' outputs were environment-lost in the later run and restored from archived outputs. The report carries the fence's freeze battery.

## 17.
vc132's base numbers. Its Phase 1 design was derived on the vc118-A base (census 37, tools 25); Phase 2 landed on the vc133 base (census 40, tools 27). The fence records the re-derivation; the design's numbers and the fence's numbers disagree on their faces.

## 18.
vc95's base. Chartered on the frozen vc93 tree — but that tree had been deleted in the post-vc94 cleanup, so the build actually ran on the v15.5.7 / vc94 source. Both statements stand in the same steering file.

## 19.
vc102's document census was recorded as 30 → 31 → 32 in one correction; the vc101 base already carried the router document, so the first step of that arithmetic was stale when written.

## 20.
vc101's vault census — the capabilities master said 23 slots; the shipped truth was 13 + 1 new = 14 (stale since vc94), corrected in-build.

## 21.
vc127's payload lineage — the rebase brief expected the kit payload at v6 while the kit fence froze at v7, forcing the merged payload to stamp v8; and the kit fence's merged lines attributed one tool set to the vc127 line that its charter excludes. Both capability masters were later corrected with dated notes.

## 22.
Delivery wording, era-wide. Build fences say "not uploaded / not delivered" (the build teams never upload), while the daily logs record the same builds as delivered afterwards by the lead. Both are true at their timestamps.

## 23.
Every battery from vc100 to vc106 carries an inherited results header reading `"build": "vc99"` — named cosmetic in every fence; no check reads it.

## 24.
Early-era count conflicts (vc61–vc93 records).

- **vc61:** vc61's battery is recorded three ways (1,241 baseline PASS lines; 1,209 in a post-expectation-change run; 1,213 in the freeze battery), none reconciled to one number.
- **vc69:** vc69's T8 landing is recorded at both 2,707 PASS / 0 FAIL and 2,560 PASS / 0 FAIL (−147 attributed to rewrites).
- **vc73:** vc73's fence counts 2,347 PASS / 0 FAIL under a floor method while its sibling builds' reports use raw PASS-line counting that yields materially larger totals, and the fence flags an inherited "37" claim it does not reconcile.
- **vc94:** vc94's own fence counts its freeze battery two ways (4,930 vs 4,936 PASS lines — a count-method difference, recorded but not resolved; the report carries 4,936 as the battery of record and 4,910/20 as the worst run).
- **vc93:** vc93's fence gives no single total PASS count (an all-pass footer only).
- **vc79 / vc84:** vc79/vc84 have no standalone battery or freeze numbers at all — not in the records.

## 25.
v11.1's several "final" files. Multiple different files of identical size (771,536 B) were each called final in turn: one was sent as frozen, then superseded minutes later by another; an earlier direct-order send and three more on-disk candidates compound it.

## 26.
v12.4's language registry counts shift between records — the recomposition reads 8 PREINSTALLED / 88 ON-DEMAND with a PROVIDER class still present; the shipped record abolishes that class and reads 43 CANNOT-INSTALL / 16 BY-NATURE.

## 27.
vc67 and vc78 are directly opposed on the same base lineage — vc67 builds the SSH client in and removes the external door; vc78 (a sibling split build, not a descendant) removes the SSH surface and its knowledge entirely.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
