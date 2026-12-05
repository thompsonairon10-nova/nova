# Goldfish Review — Nova v15.3.2 (vc69)

**Panel:** the original ten Goldfish personas, each isolated, each seeing only the finished work (shipped `Nova-v15.3.2.apk` + BUILD-REPORT-VC69 + UI-REVIEW-PHONE-V1531 + GHIDRA-REA-V1531 + the owner's standing rules in MEMORY.md). Judged as delivered; later builds (vc70) were outside the pack and are not credited or blamed here.
**Seating note:** this panel is the recovery seating — the first seating (2026-11-17 ~14:40 EST) ended with no report on disk and is void. This seating ran clean; all ten verdicts are on disk in `~/workspace/nova-vc69-panel/personas/`.
**Date:** 2026-11-17.

## Panel result: PASS WITH FINDINGS 10/10 · PASS 0/10 · FAIL 0/10

Unanimous — no dissents on the verdict. Every persona independently re-checked the package (hash, census, dex censuses, readelf) rather than taking the report's word, and every scoped claim that the evidence pack lets anyone test, passed. The findings below are about the distance between "delivered" and "done," two shipped-text contradictions, and the precision of the record — not about a broken build.

## Per-persona verdicts

| Persona | Verdict | Blockers | Headline |
|---|---|---|---|
| bootstrap_orchestrator | PASS WITH FINDINGS | 1 | Everything reproduces; but the gate list has no cold-start gate — fresh-install first run is unproven and unnamed |
| codebase_details | PASS WITH FINDINGS | 0 | Everything the APK can prove, it proves exactly; T6 carriage accounting and Feed word-residue are the majors |
| comprehension | PASS WITH FINDINGS | 1 | Shipped brain texts contradict each other on credential entry; report never names it |
| design_critic | PASS WITH FINDINGS | 1 | The vc68 dissent ground is gone; but the shipped rulebook still lists Feed as a current tab |
| implementation_readiness | PASS WITH FINDINGS | 2 | Every PARTIAL/DOWN label is earned; G-9 is structurally unattemptable and the other nine gates are unobserved |
| inventive_catalyst | PASS WITH FINDINGS | 0 | The census/grudge machinery turns one-off discoveries into permanent gates; caution bought more than it cost |
| structural | PASS WITH FINDINGS | 0 | Trampoline proven by disassembly; the NEEDED gate's stated scope overclaims its proven scope |
| style | PASS WITH FINDINGS | 0 | T5 wording is an exact pass; three majors of text calibration, incl. the credential contradiction |
| synthesizer | PASS WITH FINDINGS | 10 gates | The report under-claims where it errs; "done" waits on G-1…G-10, four of which gate this build's own claims |
| zoom_out | PASS WITH FINDINGS | 2 | A corrective/honesty build, not a forward build; "delivered for the owner's device verdict" is the right word |

## Unanimously verified against the shipped file

- **Identity & census exact:** 52,164,327 B, SHA-256 `36fc60aa…`, vc69/15.3.2, 13 components, 34 permissions, 6 native libs, 309 zip entries — reproduced independently by nearly every persona.
- **T1 PARTIAL is honest in the file:** WireGuard library + `GoBackend$VpnService` (BIND_VPN_SERVICE) ship, private key lives only in the vault slot `wg_tunnel_privkey_v1`, routing is peer-only (`AllowedIPs = 10.77.66.2/32`, zero `0.0.0.0/0`), and the shipped text itself says the PC side "is not built yet… Connect will honestly report unreachable."
- **T2 removals are real at machinery level:** island/Pill identifiers and Feed machinery (FEED-01, feedKey, store key) at zero across both dex and assets; NovaCallReadout and the Monitor pill survive as chartered.
- **T5 CONFIGURED is the honest word:** the shipped google-services.json carries the client_type 1 client whose certificate_hash equals the signer's SHA-1; "not yet proven on this device" ×2 in dex, the old "is available" ×0.
- **T4 charter truth:** Area 7 states the P4-only scope exactly, byte-identical in phone-core.txt and nova-systems.md; token arithmetic closes (2,148 + 2,090 = 4,238; digest 50.7%).
- **T6 extraction complete + the F3/F4 response is sound:** no proot/termux-exec/landlock anywhere in the file; five personas independently re-ran the DT_NEEDED closure on lib/ — 27 edges, all resolve.
- **T9 trampoline proven:** `.MainActivity` disassembles to gateEntry + finish() with zero WebView references; index.html matches the byte-pin `ea49484a…` exactly with NovaMigration as sole reader.
- **Battery arithmetic closes:** the growth ledger reconciles 2,707 → 3,232 exactly at every step; no gate silently edited.

## Block-list for calling vc69 "done"

No item blocks the delivery, which already happened on the owner's instruction. These block the word "done":

1. **The device gates G-1…G-10 are all open — zero passed** (zoom_out, synthesizer, implementation_readiness). Four gate this build's own headline claims: G-9 (tunnel handshake), G-2 (Google sign-in), G-1 (EB warm build), G-10 (assistant door). Under the owner's law his phone report is the final gate; vc69 is *delivered for the owner's device verdict*, not done.
2. **G-9 is structurally unattemptable as shipped** (implementation_readiness, zoom_out): the PC-side WireGuard endpoint was UNPLACED when this build froze, so T1 cannot leave PARTIAL no matter what the phone does. Riding inside it (bootstrap_orchestrator): tunnel first-run asks the owner to hand-transcribe the PC's tunnel public key into a settings field — a divergence from the one-tap/NOVA1- law the report doesn't name.
3. **The shipped brain texts contradict each other on credential entry** (comprehension — blocker; style — Major). T3's rewritten contract says password/verification-code/payment fields are refused by the bridge and handed off to Airon; phone-core Area 3 and the owner's 2026-11-15 standing law say Nova enters credentials herself in work he set running. The dex sides with the contract. Neither text names the scope distinction, and the report never names the contradiction. Resolve it or carry it explicitly — on a safety-relevant act, silence is the defect.
4. **Feed still stands as a current tab in the shipped rulebook** (design_critic — blocker). `assets/nova-systems.md`'s "Tabs and memory" rule enumerates "(Feed, Ideas, Goals, Library)" as the user's tabs, duplicated in `self-bundle.txt` — in the same APK whose own docs correctly say "There is no Feed tab." Until that line is fixed or the T2/T3 claims qualified, "Feed truly gone from assets / stale texts rewritten" is not literally true of the shipped file.
5. **No cold-start gate exists** (bootstrap_orchestrator — blocker). G-1…G-10 contain no fresh-install first-run gate: first launch → live device read → automatic multi-GB offline-model provisioning → first pairing, plus the v15.3.1→v15.3.2 upgrade migration, are unproven and — unlike every other unproven leg — not even named as gates. A G-11 should be named and passed on the A16 before "stands up on her own" is claimed.
6. **The NEEDED-census gate's stated scope overclaims its proof** (structural — Major; implementation_readiness — Major). The gate is proven on lib/ (27/27, unanimous), but the report's wording ("any shipped .so", "everything that does ship") covers 53 asset-carried .so files under `assets/emergency-build/` that the proof never touched. **The personas' own runs diverge here, and the divergence stands:** codebase_details counted 253 asset edges, all resolving; structural counted 258 edges and found aapt2, libc++_shared.so and libprotobuf.so NEEDing glibc sonames (libc.so.6, libdl.so.2, …) that exist nowhere in the APK. Both agree on the requirement: extend the census to the asset payload or correct the gate's stated scope to lib/ — before the gate is relied on for EB re-admission. EB is honestly DOWN today, so no shipped-function claim is falsified; the risk is a future re-admission trusting the gate as written.
7. **The EB carriage figure does not reconcile** (raised by seven personas, severity nit-to-major). Recomputed from the file's own components: 360,842,977 + 10,697,927 = 371,540,904 B, not the claimed 371,540,875 — 29 B unexplained, the term "carriage" undefined, and the old→new delta is almost entirely the download unpinning rather than the 331,768 B of removed carriers. Every component number is individually consistent; the composed headline is not derivable. Fix the ledger line and define the term in the next report.
8. **Battery headline composition** (zoom_out). +610 of the 3,232 PASS is the stale-text fixture checking the build's own prose. It is honest in the ledger — and inflationary as a headline number. The count stands; the framing should carry the composition with it.

## Standing dissents and divergences (un-averaged, per panel law)

- **Blocker philosophy splits the panel.** codebase_details, inventive_catalyst, structural and style record **zero** blockers — the build is done *as scoped*, its open gates pre-named by its own report. zoom_out, synthesizer and implementation_readiness hold that pre-named open gates still block the word "done." Both readings are recorded; the difference is what "done" means, not what the file contains.
- **The credential contradiction** is a blocker for comprehension, a Major for style, and unraised by the other eight — it stands at the higher severity.
- **The asset-.so edge counts diverge** (253 all-resolving vs 258 with unresolved glibc sonames) — see item 6. Unresolved between the personas; the safe requirement both signed is identical.
- **design_critic's vc68 FAIL does not carry over:** its ground (island shipping compiled) is verifiably gone from this file, and the persona itself records the dissent as discharged.

## What the panel credits

- The honesty machinery worked end-to-end: PARTIAL, CONFIGURED and DOWN each turned out to be backed by in-file machinery refusing the stronger claim, and the report's CHECKED-PASS ≠ device-truth separation is applied uniformly.
- The needed-census gate is the model response to a binary-only defect class: it fails on the v15.3.1 file naming both missing libraries and passes here — a real gate, not a rubber stamp (subject to item 6's scope correction).
- Where the report errs, it under-claims (synthesizer): the file is at least as good as the prose at every divergence found.
