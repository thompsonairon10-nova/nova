# BUILD REPORT — vc67 / Nova v15.3.0 (FROZEN)

**Owner assembly:** 2026-11-17 06:17–06:27 EST (themes approved 06:17,
chat-bar workstream 06:22, ConnectBot released 06:26, "everything in
parallel" 06:27). **Plan of record:** `BUILD-PLAN-VC67.md` (lane
`~/workspace/nova-vc67-connectbot/`). **Base:** the frozen vc66 tree
(v15.2.9, versionCode 66).

## The frozen candidate

| | |
|---|---|
| APK (tree) | `tree/build/Nova-parity-dev.apk` |
| APK (staged) | `~/workspace/Nova-v15.3.0.apk` |
| versionCode / versionName | **67 / 15.3.0** |
| Size | **49,022,809 B** |
| SHA-256 | `869ffaf54b5f631f474d6d813facfd7e1eb373b284ca68935a0ff8759df74dfa` |
| MD5 | `26c874c0ad9063c748bdff5c8597246f` |
| Signer | lineage debug cert, SHA-256 `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` |
| Final build | `build.sh` BUILD OK on the exact frozen tree |
| Final battery | **2,507 PASS / 0 FAIL**, exit 0, "FIXTURES: ALL PASS" — run against the frozen build's classes |
| Build gates | dex census PASS (incl. the SSH markers) · bridge census PASS (161 methods of record, missing: []) · carried page byte-identical to frozen v14.0.0 · self-knowledge bundle hash == manifest |

Delivery (GoFile upload + verified link) is the parent's step and is
not claimed here.

## Per-workstream verdicts

### Workstream M — Professional themes + Appearance setting: COMPLETE

Midnight Professional (dark) and White Professional (light) are the
phone's design system, in the owner's exact adopted values
(2026-11-17 06:04 + 06:07 EST), with the three-way Appearance setting
(Dark / White / System) in Settings and on her Identity page.
NovaTheme fully re-based (both palettes, Radius/Spacing scales, pure
`resolveDark`, stay-dark terminal/Monitor constants); the White
ground is actually flat (the vc66 nebula painter was removed at the
root during recovery). **Vc67ThemeFixture 21/21** — owner-exact
palettes, the Appearance matrix through the production resolver,
retired-palette audit zero stragglers, stay-dark proven constant in
both modes, button census primary 65 / secondary 48 / danger 22.
Report of record: `BUILD-REPORT-VC67-THEMES.md` (the first
coordinator ended without a report; the workstream was recovered
from disk by a finisher under the report-to-disk rule, and its three
unclosed gate failures were closed at the root).

### The chat-bar invariant — COMPLETE (structural)

The composer geometry is computed once and locked (`NovaComposerLock
.stripRect`); the strip is parented to the face column; panel code
paths may not write the composer rect. **Vc67ChatBarFixture 42/42**,
gated against the owner's approved touchable prototype
(`~/workspace/layout-preview/nova-touch.html`): the strip rect is
byte-identical through scripted panel sequences — including the
v15.2.9 panel-open state from his own screenshots — in BOTH themes,
with `fit()` proven to genuinely narrow the chat.

### Workstream S — the built-in SSH client: COMPLETE (one device gate open, §Open gates)

Landed on the real tree by `stage1/apply-integration.py` (every
anchor asserted exactly once), after end-to-end proof on a copy
(SSH report §6). What shipped:

- **Surface:** left-panel row **SSH** → `act.show("ssh")`; screens
  `ssh` (sessions), `sshProfile` (profile editor), `sshTerm` (live
  terminal). The vc66 external ConnectBot hand-off is superseded
  exactly as planned: `openConnectBot()` deleted (31 lines), the
  `org.connectbot` `<queries>` entry removed — there is no external
  app anymore.
- **Stack:** sshj 0.41.2 (Apache-2.0) behind the `SshTransport`
  seam; crypto provider = the Conscrypt Nova already ships (spike
  arm 1, **26/26**; all three arms passed 26/26). New size 736,882 B
  (sshj + slf4j-api + asn-one); BouncyCastle NOT bundled.
- **Profile of record** seeded on first open: Watson @
  100.89.181.28 port 22 (`pc-watson`), password auth; profiles
  addable/editable/deletable; key auth (PEM/PKCS8/OpenSSH import,
  optional passphrase) ships too.
- **Credentials** only in NovaVault `enc1:` slots
  (`sshPw:` / `sshKey:` / `sshKeyPass:`), fails closed; the profile
  record cannot hold a credential (field set pinned by test).
- **Host-key law enforced in the transport:** OpenSSH-form SHA256
  fingerprint; FIRST_USE waits for his confirmation (only a "yes"
  pins, and a pin cannot be overwritten); MATCH connects silently;
  CHANGED is a hard stop with no override path anywhere.
- **Saved sessions** mirror the Monitor library (add / rename —
  blank refused / delete / re-enter).
- **Counts:** provider spike 26/26 × 3 arms · Stage-0 smoke ALL
  PASS (35) · Stage-1 store tests **33/33** (re-run at landing,
  green) · full battery green after landing (2,455/0 before W).
- Upstream watch item discharged: sshj issue #1046 is CLOSED-fixed
  and the fix commit is an ancestor of the pinned v0.41.2 tag
  (fence entry 12).
- Report of record: `BUILD-REPORT-VC67-SSH.md`.

### Workstream W — the briefing weather leg: COMPLETE (one device gate open, §Open gates)

The briefing core's `WeatherSource` seam (null since vc66, printing
its honest DOWN line) is now bound to Open-Meteo — keyless free
tier, CC-BY 4.0. Landed per `weather-module/INTEGRATION-CHECKLIST.md`:
`NovaWeather.kt` + `NovaWeatherDevice.kt` copied in, and exactly two
wiring lines in `NovaContext.wireBriefingLocation` (after the
location wiring, inside the existing fail-closed try). Design: no
network I/O on the briefing path — serves the NovaStore cache
(fresh ≤3 h plainly; ageing ≤24 h age-labelled, stale "now" temp
dropped), single-flight background refresh; only the ~1 km rounded
coordinate pair ever reaches the URL; the attribution line
"Weather data by Open-Meteo.com" is appended exactly once on every
LIVE serve. **WeatherFixture 52 passed / 0 failed**, now running
inside the tree battery against the production classes (the
combined battery total 2,507 = 2,455 + 52). Live proof at module
stage: the real API answered from this VM and the captured bodies
through the production parser produced her lines in both unit
systems. Report of record: `BUILD-REPORT-VC67-WEATHER.md`.
**Carried flag:** Open-Meteo's free tier is non-commercial — a
public/commercial release must move to the paid plan or another
source (recorded in the code header; the parked release goal
inherits it knowingly).

### Workstream T — tab removals: NOT LANDED (owner stop)

Stopped by the owner 2026-11-17 06:28 EST ("No stop all tab
removers") before any landing. The Main chat / Ideas / Goals /
Library rows stay exactly as they are. Nothing in this freeze
touches them.

### Workstream P — preview legacy formats: UNCHANGED, honestly DOWN

No POI reader landed in vc67. Legacy binary .doc/.xls/.ppt and
unknown types remain named DOWN in the panel, exactly as shipped
in v15.2.9 — the plan's honest-DOWN success state, not a silent
absence (the DOWN lines are in the shipped code and the family is
pinned green by Vc66PreviewFixture).

## Fence summary (FENCE-RECORD-VC67.md — 13 entries, all pre-freeze)

- **Entries 1–7 (Workstream M):** ThemeFixture seed "light"→"white";
  System-leg checks added; F10c strip parent re-pinned to the face
  column; N2/T/§2 value pins moved to the Professional pair;
  Vc66ThemeFixture F5 evaluated values; UiFlatFixture construction
  pins re-based on the Professional tokens; two new gates added
  (Vc67ThemeFixture, Vc67ChatBarFixture) — no existing gate weakened.
- **Entries 8–10 (finisher recovery):** HER-1 I1 card count 3→4
  (the chartered Appearance card; all other I1 assertions verified
  unchanged); CB4 locators corrected to the functions' real
  (public) form after hand-verifying both bodies contain zero strip
  references; CB5 classifier gained two READ shapes (a margins
  cast-read, an init guard) — every geometry write verb still fails.
- **Entry 11 (S landing):** the vc66 F11 ConnectBot-door fixture
  expectations retired under the owner's 06:01 + 06:26 EST orders
  and re-pinned at the same strictness on the built-in client (SSH
  row, three `show()` branches, hand-off asserted absent, profile
  of record pinned in the module).
- **Entry 12 (S landing):** the sshj pin-time record — upstream
  #1046 closed-fixed, fix an ancestor of v0.41.2 (plan §2 required
  this record; no gate changed).
- **Entry 13 (landing run):** entry 11's screens absence pin scoped
  from the bare word "ConnectBot" to the `"ConnectBot"` row-label
  literal — the first form failed on exactly one documentary
  comment the applier wrote recording the supersession itself;
  hand-verified the activity and manifest carry zero hits of any
  kind. The gate still fails if the row, the function, or the
  package reference returns.
- Named derivations (owner named no value; closest step in-family)
  stand as recorded in NovaTheme's header: dark faint, dark
  borderStrong, dark primaryPressed, dark danger (vc66 readable
  red kept), dark info, dark badge grounds, hisInk steps, tab-cell
  steps, Monitor glass alphas.

## PLACEMENT MANIFEST — the chief-of-staff blueprint (19 sections)

Same format as vc66: **PLACED** = this build (or a named earlier
build) added it; **ALREADY LAW** = an earlier build carries it and
vc67 didn't re-prove it; **LATER** = rides a surface that doesn't
exist yet; **GAP** = nothing carries it, stated not papered over.

| # | Section | State |
|---|---|---|
| 1 | Personal life management | PLACED (vc66 — the mandate; machinery already shipped) |
| 2 | Calendar | ALREADY LAW (reminders + calendar connections; no on-phone calendar-event store — named limit) |
| 3 | Communications | ALREADY LAW (mail/messages connections, notification relay, calls under your approval rules) |
| 4 | Intelligent memory | ALREADY LAW (layered memory, your hand controls, snapshots and rollback) |
| 5 | Research | ALREADY LAW (web skills; the workaround-search rule; intake verdicts) |
| 6 | Device control | **PLACED (vc67 — the built-in SSH client: his own door into his machines, inside Nova; full-control law already carried the rest)** |
| 7 | Coding | ALREADY LAW (PC is the workshop; emergency builder for PC-down) |
| 8 | Task management | PLACED (vc66 — the briefing surfaces tasks/goals/tracked items before you ask) |
| 9 | Finance | ALREADY LAW (bank connection level; no on-phone finance store — named limit) |
| 10 | Shopping | LATER (web/PC connections only; no phone-native surface yet) |
| 11 | Travel | GAP (no itinerary machinery on the phone) |
| 12 | Health organization | ALREADY LAW (health connection bridge; read/organize level) |
| 13 | Smart home | GAP (no machinery anywhere yet) |
| 14 | Voice | ALREADY LAW (calls, voice interaction, her voice law) |
| 15 | Proactive intelligence | **PLACED (vc66 the day briefing; vc67 its weather leg — the vc66 DOWN line is now wired to a real source)** |
| 16 | Agent capabilities | ALREADY LAW (she may staff asked work with worker agents) |
| 17 | Specialized agents | ALREADY LAW (the ten reviewers; PC worker staffing) |
| 18 | Security / permissions | ALREADY LAW (approval matrix, vault, grants stay your tap; vc67's SSH credentials ride the same vault law) |
| 19 | The ten exceptional traits | PLACED (vc66 — bound into the mandate in both placements) |

Totals: PLACED 5 · ALREADY LAW 11 · LATER 1 · GAP 2 — 19 of 19,
none dropped.

**Charter note (Ultimate Personal Assistant, Amendment 14):**
vc67's themes, SSH client, and weather leg serve Charter Areas 2
(Anticipates), 3 (Acts), and 5 (Guards) — they were built under
those laws before the charter named them, and this manifest
records the correspondence; the charter itself was written after
this build's workstreams and lands in the book at the next
amendment pass. **P3 (real due-date fields) and P4 (learning
gates as named freeze gates) are NOT in vc67** — approved by the
owner 2026-11-17 07:22 EST, after this build was assembled; they
ride the vc68 manifest.

## Open gates — named, none claimed by this freeze

1. **Live A16 → PC SSH device test** (plan §9.4a/b): a real
   session from his A16 to his PC — password login, a full-screen
   program, a resize — with the phone's first-use fingerprint
   matching the host-key fingerprint read on the PC itself. Needs
   **OpenSSH.Server Running with password auth on his PC** (his
   hands, admin PowerShell; unproven at last check). Until it
   passes, the surface's on-device behaviour is unproven and the
   Conscrypt pick's on-device confirmation rides this same gate.
2. **On-device theme eyeball + System flip:** both palettes in
   the hand, the Appearance flip, and System following a real
   device dark-mode flip on the A16. Host fixtures prove values
   and structure; his phone report is the deciding gate.
3. **On-device weather fetch smoke:** a fresh-morning briefing on
   the A16 with a location grant — LIVE with the attribution line,
   or the honest DOWN line on a first-ever run before the
   prefetch lands, LIVE from the next showing. The JVM fetcher
   cannot call live from this VM (Java TCP gate) and was proven
   fail-closed here; the on-device fetch is the remaining proof.

## Landing log (this run)

1. S landed via the applier (anchors all matched exactly once) →
   build OK (signer lineage, dex + bridge censuses PASS) →
   battery 2,455 PASS / 0 FAIL after fence entries 11–13.
2. SSH host tests re-run: store tests 33/33 PASS.
3. W landed per its checklist (2 files + 2 lines; WeatherFixture
   added to the battery) → combined build OK → battery
   **2,507 PASS / 0 FAIL**.
4. Freeze: versionCode 66 → 67, versionName 15.2.9 → 15.3.0 in
   the manifest → final full build OK → final battery on the
   frozen build **2,507 PASS / 0 FAIL** → APK staged at
   `~/workspace/Nova-v15.3.0.apk`.

No red was carried: every failure met on the way (one fixture
absence pin over-matching a documentary comment) was corrected
pre-freeze with its reason in the fence, at the same strictness.
