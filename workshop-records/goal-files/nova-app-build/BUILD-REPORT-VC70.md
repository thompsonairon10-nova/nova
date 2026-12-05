# BUILD REPORT — vc70 / Nova v15.3.3

**Orders of record:** "And fix the emergency builder"
(2026-11-17 15:26 EST); "Lighten up the blue" (15:27 EST);
the whole-layout sweep + "fix everything" (15:26 EST, spec
`LAYOUT-SWEEP-V1532.md`); the GLASSY LAYOUT adoption (15:51
EST — scope decision at §7). Lane `~/workspace/nova-vc70/` on
a byte-identical copy of the frozen vc69 tree (never edited).
Gate-expectation changes: `~/workspace/nova-vc70/FENCE-RECORD-VC70.md`
(every entry pre-freeze, each with its reason).

## 1. Identity (staged file)

- File: `~/workspace/Nova-v15.3.3.apk`
- Size: **52,619,373 bytes**
- MD5: `42e7b23fb91bb75c32ddac0f32dcbd81`
- SHA-256: `c81983c9e0945fcd7d3403b406a025757354383ab7b727efecaed35985d526c8`
- Badging (from the staged file): `com.nova.agent`,
  versionCode **70**, versionName **15.3.3**
- Signer (verified on the staged file): SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
  — the lineage certificate (a debug cert, CN=Android Debug,
  named plainly as in every report; unchanged, so updates
  install over v15.3.2 and Firebase registration holds).

## 2. Battery — floor and every landing (no build on red)

| Run | PASS | FAIL |
|---|---|---|
| Floor on the unmodified copy (vc69's floor reproduced) | 3,232 | 0 |
| THEME landing (+1: new M7 contrast gate) | 3,233 | 0 |
| TUNNEL landing (+23: D1/D2 checks) | 3,256 | 0 |
| EB-FIX first run (1 FAIL = the coordinator's own over-broad manifest assertion, corrected at F-E2 with the reason recorded) | 3,273 | 1 |
| EB-FIX clean re-run (9/9 grudges) | 3,275 | 0 |
| LAYOUT-A first run (1 FAIL = accent() census meeting sweep E-1's new sites; allowed set extended at F-L1a) | 3,274 | 1 |
| LAYOUT-A clean | 3,275 | 0 |
| LAYOUT-B (first build caught a Kotlin capture-order defect in staging; fixed at F-L2a, re-run clean) | 3,275 | 0 |
| LAYOUT-C | 3,275 | 0 |
| **FREEZE (version roll landed)** | **3,392** | **0** |

Freeze delta +117 explained: the vc70 stale-text fixture's
global scan checks each banned string against each scanned
asset; the roll added one banned string (the vc69 contract
stamp) × 117 scanned text assets = +117 PASS lines.
**Grudges: all 9 CHECKED-PASS** (P1–P8 carried, P9 new — §3).
The needed-census gate also runs FATAL inside build.sh and
passed in the freeze build.

Environment note: two early floor attempts died on a
transient JVM-wide file-write block in this VM (javac/kotlinc
EPERM on every path while shell/Python/Node writes passed; no
permission request was pending; it cleared on its own —
fence F-V1). The floor of record is the clean rc=0 run.

## 3. EB-FIX — the emergency builder ships COMPLETE (owner order 15:26)

The three-layer diagnosis, closed layer by layer:

1. **vc60 G20 ordering** — the vc66 fix (linker route first,
   libjli rule) is intact; the restored machinery is
   byte-identical to vc68's wherever vc69 only extracted.
2. **The load blocker (Ghidra/REA F3, device-confirmed)** —
   libproot.so NEEDs `libtalloc.so.2` and
   `libandroid-shmem.so`; neither shipped in any build
   through v15.3.2. vc70 ships both in jniLibs, extracted
   from the pinned Termux debs (deb sha256 verified before
   extraction: libtalloc `556591f4…`, libandroid-shmem
   `0da3a24d…`). Shipped libs, all sha256-verified in the
   tree: libproot.so `3621937c…`, libproot-loader.so
   `1da54355…`, libtermux-exec-ld-preload.so `90833787…`
   (the three carriers byte-identical to the vc68 v1 pins),
   libtalloc.so.2 `742b438c…`, libandroid-shmem.so
   `84475798…`.
   **Proof on the shipped file:** `libproot.so NEEDS
   libtalloc.so.2 -> shipped`, `libproot.so NEEDS
   libandroid-shmem.so -> shipped` — NEEDED CENSUS: PASS,
   11 shipped libraries, every DT_NEEDED resolves. The gate
   itself had the same blindness (it collected only `*.so`
   names); vc70 extends it to versioned sonames, runs it as a
   recorded battery suite (`eb-needed-census-check`), and
   pins it as new **grudge P9** (fence F-E3).
3. **The exec path** — NovaEbExec + NovaEmergency restored
   to vc68 form (carrier constants, eligibility measurement,
   applyRoute + its 3 call sites, fetch steps for
   termux-exec + the proot rootfs; prepare() = 9 steps), and
   NovaEmergencyBridge.java's termuxexec/proot branches
   restored (the vc68↔vc70 diff was exactly that hunk —
   without it the routes would have been inert at the
   bridge). vc69's T2 pill-ledger removals stay removed.
   Decisions: **libtalloc ships in-APK**, not as vc68's
   runtime download (prootEnv's LD_LIBRARY_PATH already
   includes the native lib dir; one less network dependency
   in the failing path — F-E1a). **liblandlock-apply.so is
   EXCLUDED, not wired** — zero callsites or contracts exist
   for it in any lane; wiring it would mean inventing one.
   build.sh keeps its FATAL guard against it (F-E1b).

Host proofs (tracks/EB-FIX/NOTES.md §5): the census
reproduces F3 against the vc68 lib set (FAIL naming both
libraries) and passes on the vc70 set; vc68 Track D's
warm-build analogue re-run against THIS payload set,
extracted the way the phone extracts it — **PASS**, signed
sample APK 12,691 B (same size as vc68's recorded output).
The on-host proot load test is **BLOCKED on this VM** (no
qemu-aarch64, empty binfmt_misc, x86_64 host) and is
recorded as such; the static census covers the load
question, and the device warm build (G-1) is the real proof.

**Verdict language, held throughout: the builder is READY
TO PROVE. EB remains DOWN pending G-1. Nothing in this
build claims the on-device warm build has passed.**

## 4. EB-PAGE + LAYOUT — the sweep, closed (135 items)

Per-item ledgers: `tracks/LAYOUT-A/NOTES.md`,
`tracks/LAYOUT-B/NOTES.md`, `tracks/LAYOUT-C/NOTES.md`,
`tracks/EB-PAGE/NOTES.md`. Accounting: **130 of 135 closed
by a code change or the root fix; 2 closed by an evidence
verdict (named below); 3 named open.**

- **The root fix (§2 of the sweep):** the three NovaScreens
  button helpers now add every button with a default 8dp
  bottom margin — the pinch class (~28 pairs: EB,
  Monitor's Take over/Copy/Paste pill, spacePage's view
  switch, SSH cards, memory/rollback confirms, pairing)
  dies at the root; horizontal pairs got explicit margins
  per item.
- **EB page (the owner's screenshot):** readiness renders
  as human lines (JDK / Gradle / Android platform / D8
  converter / APK signer / Signing key / Warm build /
  Sample app — "ready" / "not yet"), never the raw JSON;
  Prepare is the page's sole primary; Build + Install are
  secondary with the root-fix gap between them; the plan
  text names the real restored plan. The logo-over-text
  tile in his screenshot was the v15.3.1 live-activity
  pill, already deleted in vc69 — plus one real residual
  of the class found and fixed (the jump-to-latest pill
  could linger over a settings page; its stand-down now
  covers leaving chat).
- **Blue weight (demotions):** keysPage 9–10 primaries →
  ≤2; deepeningPage's per-candidate primaries → secondary;
  pairingPage 5 → Pair (+ Connect-to-PC only in its
  paired-but-offline branch); googleConnectCard 4 → 1;
  goalPage 4 → 1 ("Save notes" kept); accountPage's
  duplicate "Save timezone" deleted (Save profile saves
  it); herProfileEdit 3 → 1; SSH per-session "Open" →
  secondary; step-box options → secondary style.
- **Raw machine text → human words:** healthPage's JSON
  dump (now a plain-field parser), sitePage's QA JSON,
  gmailPage's five whole-JSON error fallbacks, monitorInto's
  state dump, personPage's raw store keys, plaidPage's
  epoch-ms (now a formatted date), Drive file IDs and MIME
  strings, Calendar's raw ISO times, the model picker's
  probe errors — all render as plain sentences or named
  fields; bridge returns and `e.message` leaks closed at
  every site the sweep named.
- **Layout order class:** async results/forms now land in
  dedicated containers under their own sections (dataPage
  Share buttons, voice rows, gmail inboxes, Docs/Sheets
  lists, libraryHome's New-project form); Sheets'
  per-tap duplicating append-row is one reusable container.
- **Sign-in gate:** the text-"N" disc is gone — her real
  artwork via the existing logo helper; the gate ships
  **THEME-FOLLOWING** (its LOCK_* constants are now live
  theme-token reads; ground is the theme background). The
  owner's stay-dark-vs-theme answer was still pending at
  freeze; if he charters the gate stay-dark, the flip back
  is one block (the LOCK_* names were kept for exactly
  that).
- **Radius/targets/misc:** preview cards 14 → 16 (nine
  sites); sub-40dp targets raised (work-panel Expand/Close
  48×48, preview download + chevrons 40×40, terminal
  chevrons 40×40 + Clear min-height, step-box ask row
  margins, thinking header min-height); herPage pill tint
  built from the accent token (AD-30 settled for accent);
  Monitor driving fill is a never-mode-flipping constant;
  row() titles/subtitles ellipsize; title-only rows meet
  the 40dp floor by minimum height (S-17 reconciled with
  A-2's padding snap — fence F-L1).
- **Evidence verdicts (closed, no change):** P-8 — the
  step box's only primary fill is the permission ask's
  "Yes", which the sweep itself clears as clean; AD-10 —
  the terminal's IME clearance is already carried by the
  traced shell leg; wiring NovaInsets there would
  double-pad.
- **Named open (3):** AD-16 (herMonitorPane full-page
  tension — two owner texts conflict; the standalone
  Monitor screen already satisfies the strict reading) and
  H-5 (herPage pill icon-only vs labels) — both are the
  owner's call, untouched. F-2's files-pill padding snap —
  stopped as a chat-bar-invariant risk (the pill is a named
  strip member; 7→8dp vertical would grow the strip's
  measured height); its padding stands at 13/7 as a named
  exception, every other F-2 snap landed.

## 5. THEME — "Lighten up the blue" (owner order 15:27)

Single token source (NovaTheme), census in
tracks/THEME/NOTES.md. Midnight primary **#426FD1 →
#6E97E8** (the ordered range's floor); pressed re-derived
#3559AB → #4277E1 by the old pair's exact lightness step.
Computed WCAG: new primary vs Midnight background 6.80:1,
vs card 6.08:1 — the chartered gate passes (the OLD primary
failed this pair at 4.15/3.71); new gate M7 pins it. White
info blue **#315D9C → #4A7DC6** (same lightness step,
family consistency); accentDeep #274B73 → #3564A8; White's
charcoal primary untouched. Named cost, answered not
hidden: white ink on the new primary computes to 2.90:1 —
§7's dark-ink ruling answers it. Hardcoded bypasses the
census found were closed by the layout tracks (login
LOCK_PRIMARY → token reads; herPage pill literals →
accent-derived; the Monitor mon* set stays the frozen
Midnight family by the stay-dark rule).

## 6. TUNNEL-PHONE — the phone half of G-9

From the WG endpoint build's FOLD-IN §5, gated in
LinkFixture (pairing + contract suites): **D1** — pairing
now saves the NOVA1- code's `wg` value into the existing
tunnelPcPubKey field the config builder already reads
(legacy/empty codes leave it untouched; `wgp` parsed but
deliberately unsaved — 51820 is a both-sides constant and
no port field exists). **D2** — on link connect, the phone
sends exactly one `{"type":"tunnel.peer","wgPubKey":…}`
frame carrying NovaTunnel.publicKey() (nothing sent when
no key exists; the link is unaffected). The live handshake
remains device gate G-9 (needs the PC side — FIX3 — and
both devices).

## 7. GLASS — scope decision (owner adoption 15:51)

The full glassy finish (gradient + inset highlight + rim +
shadow paint over solid fills, per-surface census +
dual-theme contrast gates) does **NOT** land in vc70; it
opens **vc71 as its first track**. Reason (fence F-V2): the
lane already carried seven landings on the same hot files;
glass is a further surface-wide paint change needing its
own gate suite, and stacking it pre-freeze would have put
the EB core's freeze at risk. Two of the preview's rulings
DO land here because they are token-layer facts: Midnight
onPrimary ink is now the preview's dark ink **#0A1120**
(computed 6.51:1 on the lightened primary, re-computed at
landing; Vc67ThemeFixture's pin updated at F-T3), and the
preview's White warning #A87B1F is NOT adopted — the
palette-of-record #A96709 stands (the preview itself flags
#A87B1F failing at 3.81:1). Opacity law and the
geometry/ledger split are recorded for the vc71 track:
paint only, solid fills only, chat-bar invariant untouched.

## 8. Panel fold-in

`GOLDFISH-REVIEW-VC69.md` had **not landed** when vc70
froze. Nothing was folded; its fixable findings queue for
vc71 as that build's second track, after GLASS.

## 9. Device gates (the owner's phone is the proof)

- **G-1 — EB warm build (the acceptance gate).** On his
  A16 with v15.3.3 installed: open Nova → Settings →
  Emergency builder. The readiness block now reads as
  lines (JDK / Gradle / Android platform / D8 converter /
  APK signer / Signing key / Warm build / Sample app).
  Tap **Prepare the toolchain** (the page's one blue
  button) if provisioning has not already run — it
  resumes on its own if interrupted. Then tap **Build
  the sample app**. PASS = the Warm build and Sample app
  lines flip to "ready" and the build outcome text names
  success (the sample APK produced through the restored
  routes); then **Install the sample app** hands it to
  Android's installer (his tap). Any failure names its
  step and cause in plain words on the page — that text
  plus a screenshot is the report to send back.
- **G-9 — tunnel handshake:** with the PC running FIX3 (or
  later), pair fresh (the code now carries the PC's tunnel
  key) and connect; the phone sends its key on connect.
  PASS = the tunnel reports handshaked on both sides.
- **Sweep §9 device checks (5):** chat face keyboard-up +
  panel-open composer rect; herMonitorPane with a long PC
  status line (occlusion refuted by construction, confirm
  visually); White-mode pass over keysPage / pairingPage /
  Connectors-Google card / herPage / Monitor driving state;
  narrow-width (360dp) localModelsPage rows; the EB page
  re-shot (readiness lines + separated buttons — the
  owner's original screenshot, re-taken).
- **G-11 — AppFlow ordering (AD-13):** open an AppFlow
  preview; on Close, the preview dock should NOT already
  be open behind the overlay (the offer is deferred until
  the overlay closes).
- **Sign-in gate eyeball:** the gate now follows the theme
  (White mode = light gate with her real artwork). If the
  owner rules stay-dark, say so — the flip is one block.
- Carried gates from vc69 stand (G-2 Google sign-in and
  the rest of the vc69 list) — unchanged by this build
  except where the sweep touched those surfaces' layout.

## 10. vc71 opening tracks (named, not dropped)

1. GLASS — the full glassy finish per §7.
2. Goldfish vc69 panel findings (when the review lands).
3. Owner rulings owed: AD-16 (Monitor pane reading), H-5
   (herPage pill labels), sign-in gate stay-dark charter.
