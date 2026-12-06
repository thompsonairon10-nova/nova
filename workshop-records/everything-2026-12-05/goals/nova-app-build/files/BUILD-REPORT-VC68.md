# BUILD REPORT — vc68 / Nova v15.3.1

**FREEZE — 2026-11-17.** Owner's build order 2026-11-17 09:26
EST ("Do this now"): charter placement + P3 due dates + P4
learning gates + emergency builder + legacy preview formats +
Firebase wiring. Base: a copy of the frozen vc67 tree (battery
floor 2,507 PASS / 0 FAIL, re-verified on the copy before any
landing). Six parallel tracks, landed serially A → B → F → C →
E → D, full build + battery after every landing, no build on
red at any step.

## The shipped file

| | |
|---|---|
| APK | `~/workspace/Nova-v15.3.1.apk` |
| Size | 49,072,034 bytes |
| SHA-256 | `d3f9dc72dcd6edec28c6ea95bc127dba8356be820413ef1921eff7fef2733717` |
| MD5 | `9bb2392c2d3ca84ee32fd88c292a092b` |
| Badging | `com.nova.agent` versionCode 68, versionName 15.3.1, minSdk 26 |
| Signer | SHA-256 `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` (lineage of record); v2 + v3 verified |
| Signer SHA-1 | `543c42fe64b114bfa17becc89c760830fca3a4ec` — matches the fingerprint the parent registered in Firebase project nova-70858 (console-verified 2026-11-17 09:27 EST) |

## Final battery — 2,707 PASS / 0 FAIL

`FIXTURES: ALL PASS`, exit 0, on the frozen vc68-stamped tree
(`~/workspace/nova-vc68/final-battery.log`). Growth over the
vc67 floor, all additive except fence entry 1: CharterFixture
+50, Vc68DueDateFixture +33, FirebaseConfigFixture +42,
Vc68WriteBackFixture +24, Vc68LegacyFixture +38,
TrackDEbCacheFixture +13.

## Per-track verdicts

**A — Charter placement: PLACED.** The Ultimate-Assistant
charter digest (north star + two bodies + Areas 1–8, settled
content only) sits byte-identically in `assets/phone-core.txt`
(the live core `NovaContext.coreText` loads into every turn's
system prompt) and `nova-systems.md` Layer 1, with an Amendment
14 entry in the book's record — the chief-of-staff precedent's
exact form factor, zero Kotlin changes. CharterFixture 50/50.
Cost named: phone-core grows 8,863 → 17,898 B, carried in every
turn's prompt.

**B — P3 due dates: SHIPPED.** One optional `dueAt` field
(epoch ms, start-of-day) on goal + task records, owned by the
new pure `NovaDueDate.kt`: absent/null/0 = undated, never
0-as-a-date; clearing removes the key (cleared record is
shape-identical to a legacy one). Editable on the goal detail
page and the furniture editor (strict `yyyy-MM-dd`, invalid
entry writes nothing); the briefing presents dated items as
`Overdue — X (due Nov 15)` / `Due today — X` / `Due Nov 20 — X`,
undated items byte-identical to before. Vc68DueDateFixture
33/33 incl. persistence through the real NovaStore; BriefingFixture
passes unchanged; no fixture pinned the old text (no fence item).

**C — P4 learning gates: SHIPPED as named freeze gates.**
(1) WRITE-BACK GATE — Vc68WriteBackFixture drives the production
memory path (NovaStore `memories` + `NovaJournal` trace +
`NovaChatDoors` recall door; there is no phone memorySearch
service and the gate does not pretend otherwise): a gated job's
PASS and FAIL lessons both land in memory with the job's unique
per-run ref, proven on disk and after a production reload —
24/24, `VC68 WRITE-BACK FIXTURE: ALL PASS` in the freeze run.
(2) GRUDGE GATE — `GRUDGES-VC68.md` at the lane root (3 evidenced
grudges; a 4th candidate dropped as unevidenced, drop recorded
in the file) + `verify-grudges-vc68.sh` as the battery's FINAL
step: freeze run prints `GRUDGE GATE PASS` for P1/P2/P3 and
`GRUDGE GATE: all 3 grudges mapped to passing gates`;
`tests/out/battery-results.json` records `vc68-writeback`,
`vc67-chatbar`, `vc66-eb`, `vc66-preview` all `"ok": true`.
Unrun/red/unmapped = FREEZE BLOCKED, exit 1.

**D — Emergency builder: ROOT CAUSE FOUND + FIX ALREADY IN;
DEVICE ACCEPTANCE STILL OWED.** Track D pinpointed the breaker
with a full evidence chain: vc60's G20 put two unproven carriers
(TERMUXEXEC, PROOT) ahead of the proven linker route in
`NovaEbExec.routesFor`, and libjli's re-exec rule (LD_LIBRARY_PATH
must *begin* with the JDK's `lib/server`) killed the linker route
— proven against the owner's own v15.2.2 APK (last-good ground
truth; its shipped dex has zero proot/termux-exec strings). The
vc66 F6 root fix is byte-identical in this tree (md5-verified) —
vc68 changes nothing there. vc68 adds one hardening on top:
cached probe modes are re-validated against current eligibility
(`cachedRouteUsable`), so a stale cached mode can no longer pin
the builder DOWN with no re-probe (TrackDEbCacheFixture 13/13).
Host-side warm-build analogue PASS: the exact `warmSampleBuild`
pipeline shape (aapt2 → javac → d8 → AddDex → zipalign →
apksigner) produced a signed, verifying sample APK
(`com.nova.emergency.proof`). **The on-device warm build on the
A16 remains the acceptance gate — EB stays DOWN — acceptance
owed, never claimed** (Track D FINDINGS.md §10 wording).

**E — Legacy preview formats: SHIPPED (POI honestly rejected).**
The POI spike measured POI 5.2.5's legacy tail at 9,053,547 jar
bytes / 61,233 method ids after d8 plus a desktop-Java surface
Android lacks — rejected on evidence. Shipped instead:
`NovaLegacyOfficeExtract`, a hand-rolled CFB reader rendering
.doc/.xls/.ppt text on-device under the same "text view
(formatting simplified)" chrome; a file it cannot read surfaces
its named error line in the panel — never a blank, never a fake
render. Vc68LegacyFixture 38/38 against real LibreOffice-produced
samples; Vc66PreviewFixture pins updated pre-freeze (fence
entry 1). Track E's agent ended without a report; its work was
recovered and re-verified from disk (INTEGRATION.md in the lane).

**F — Firebase wiring: SHIPPED to CONFIGURED; sign-in is a
device gate.** `google-services.json` of record ships as an app
asset byte-identical to the console-issued file; `NovaAccounts`
resolves shipped-default ← vault-override per field; corrupt/
missing asset → the honest NOT_SET_UP state, never a crash;
on-device accounts untouched and fully working unconfigured/
offline. FirebaseConfigFixture 42/42 (incl. 8 corrupt-asset
cases); LoginFixture + GoogleFixture pass unchanged. Settings ›
Account wording now states the shipped state. **Named finding
for the parent/owner:** the config's client_type-3 web ID is the
right ID-token audience for Firebase but does not cleanly fit
the leg's authorization flow (ephemeral loopback redirect +
no-secret exchange is the Android type-1 pattern) — named
console step: re-download `google-services.json` now that the
SHA-1 is registered and check for a `client_type: 1` entry.
End-to-end Google sign-in proof remains an A16 device gate.

## Placement manifest (vc68)

| Item | Verdict |
|---|---|
| Charter — North star | PLACED (phone-core + book Layer 1) |
| Charter — Two bodies (she IS the IDE) | PLACED |
| Charter Area 1 — Knows him | ALREADY LAW |
| Charter Area 2 — Anticipates | PLACED |
| Charter Area 3 — Acts | ALREADY LAW |
| Charter Area 4 — Communicates | ALREADY LAW |
| Charter Area 5 — Guards | ALREADY LAW |
| Charter Area 6 — Covers his life | GAP (P1 travel + P2 smart home: approved first steps stated as gaps in the digest; no machinery claimed) |
| Charter Area 7 — Learns | LATER as full loop; its P4 gates PLACED this build (below) |
| Charter Area 8 — Always there | ALREADY LAW |
| P1 travel first door / P2 smart-home intake | GAP (charter text placed; machinery not built) |
| P3 due-date fields | PLACED (Track B) |
| P4 learning gates (write-back + grudge) | PLACED (Track C, named freeze gates) |
| Live weather briefing | ALREADY LAW (landed vc67; WeatherFixture 52/52 in this battery) — on-phone gate still owed (below) |
| Full charter text in Layer 0 / point-of-use playbook placements | UNPLACED (PC book pass) |

## Fence summary

`~/workspace/nova-vc68/FENCE-RECORD-VC68.md` — 4 entries, all
pre-freeze: (1) Vc66PreviewFixture legacy pins moved DOWN →
LEGACY_OFFICE_EXTRACT for the owner-ordered Track E reader, same
strictness; (2) P4 gate machinery ADDED to the runner; (3) Track
F harness wiring landed by verified file copy after context
drift defeated its patch hunk (no expectation changed); (4)
TrackDEbCacheFixture ADDED. No gate was edited to turn a red
green; no red was carried.

## Open device gates (owner's A16 — named, never claimed)

1. **Emergency builder warm build** — setup → `warmSampleBuild()`
   completes → readiness READY. EB stays DOWN until this passes.
2. **Google sign-in end-to-end** — chooser round-trip → signed
   in / pending-link offer (plus the client_type-1 console check
   in Track F's finding).
3. **Legacy preview eyeball** — a real .doc/.xls/.ppt opened in
   the panel.
4. **Due-date eyeball** — set/clear a date on the goal page; the
   morning briefing carries it.
5. Carried from vc67: live SSH test (needs his PC sshd), theme
   eyeball + real System flip, on-device weather fetch smoke.
