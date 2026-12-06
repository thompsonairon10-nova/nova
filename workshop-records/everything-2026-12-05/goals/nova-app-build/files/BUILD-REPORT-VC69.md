# BUILD REPORT — vc69 / Nova v15.3.2

**Build:** vc69, versionCode 69, versionName 15.3.2.
**Freeze date:** 2026-11-17.
**Owner's build order:** "Build vc69 to fix the Goldfish findings"
(2026-11-17 10:57 EST, card tap), plus the phone UI review findings
(UI-REVIEW-PHONE-V1531.md) added to scope the same day as Track T9,
plus the Ghidra/REA binary findings on v15.3.1
(GHIDRA-REA-V1531.md) landed pre-freeze as the REA addendum.
**Base:** a copy of the FROZEN vc68 tree (`~/workspace/nova-vc68/tree`,
never edited). vc68 froze at battery 2,707 PASS / 0 FAIL; that floor
was re-verified on this tree at the first landing (T8's landed
battery: 2,707 / 0).
**Landing order (serial, battery after each):** T8 → T2 → T5+T4 →
T3 → T6 → T1 → T9+T7 → REA addendum → freeze.
**Coordinator's note on method:** every track staged its work with
an INTEGRATION.md; overlapping files were landed as diffs against
the pristine base applied onto the landed state, never as serial
full-file copies, so no track's work overwrote another's. All
builds ran solo — this VM's filesystem throws intermittent
"Disk quota exceeded" errors under parallel build load, and every
environmental failure encountered was re-run solo and traced to
that cause, never read as a source failure.

---

## 1. The shipped file

- **Staged file:** `~/workspace/Nova-v15.3.2.apk` (byte-identical
  copy of the freeze build's `tree/build/Nova-parity-dev.apk`).
- **Size:** 52,164,327 B.
- **SHA-256:** `36fc60aa34716cf45e2d0cd8101c93609303404d683594299de9044e77ee3788`
- **MD5:** `fcafef609eec572c2fb05a2875a6cbf6`
- **Badging:** package `com.nova.agent`, versionCode 69,
  versionName 15.3.2, minSdk 26, targetSdk 35, label "Nova",
  launchable activity `com.nova.agent.NovaMainActivity`.
- **ABI:** arm64-v8a only (`native-code: 'arm64-v8a'`). Any other
  ABI is unsupported; both owner handsets are arm64.

> Signer: Android debug certificate (CN=Android Debug,
> O=Android, C=US), the lineage of record; custody/rotation is
> an open question for the owner; NOT changed in vc69 (changing
> it would break the update lineage and the Firebase SHA-1
> registration).

Signer digests, re-read from the frozen vc69 file (census §5):
SHA-256 `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`,
SHA-1 `543c42fe64b114bfa17becc89c760830fca3a4ec` — the lineage of
record, and the SHA-1 is the fingerprint registered in Firebase.

---

## 2. Final battery

**3,232 PASS / 0 FAIL** (freeze run: `freeze2-battery.log`;
build: `freeze2-build.log`, BUILD OK with every post-build gate
green, including the new tunnel census and NEEDED census).

Growth ledger over the vc68 floor (2,707), per landing:

| Step | Total | Δ | Cause (fence entry) |
|---|---|---|---|
| vc68 floor, re-verified on this tree | 2,707 | — | — |
| T8 code health | 2,707 | ±0 | behaviour-neutral by construction |
| T2 removals | 2,560 | −147 net | PillFixture retired with its subject (F-T2-5), net of the new Vc69RemovalCensusFixture and the KitWire/ActSeams rewrites (F-T2-3/4/6) |
| T5 Firebase | 2,564 | +4 | FirebaseConfigFixture 42 → 46 checks, additive pinning (F-T5-1) |
| T4 charter truth | 2,564 | ±0 | text only; CharterFixture unchanged at 50/0 |
| T3 stale texts | 2,564 | ±0 | text only (its fixture joins at T7) |
| T6 EB extraction | 2,545 | −19 net | the three EB fixtures' check sets rewritten as extraction pins (F-T6-1..3) |
| T1 tunnel | 2,602 | +57 | TunnelFixture: 47 JVM + 10 census (F-T1-B) |
| T9+T7 | 3,232 | +630 | Vc69StaleTextFixture +610, Vc69LegacyFaceFixture +20 (F-T7-2, F-T9-3) |
| REA addendum | 3,232 | ±0 | build gates + native packaging only |

The vc68 fence entry-1 PASS-count delta is **Δ = 0** (Track T7's
fence-delta.md: Vc66PreviewFixture prints 246 PASS in all 8
recorded vc68 batteries, pre- and post-fence; Track E's growth was
entirely Vc68LegacyFixture's +38).

The grudge gate is a **zero-count gate**: it contributes no PASS
count to the total; it can only block the freeze. Its result at
freeze: **all 8 grudges CHECKED-PASS** (GRUDGES-VC69.md +
verify-grudges-vc69.sh). `battery-results.json` at freeze, in
full:

```json
{
"build": "vc69",
"suites": {
"firebase-config-check": {"ok": true},
"vc68-writeback-check": {"ok": true},
"vc67-chatbar-check": {"ok": true},
"vc66-eb-check": {"ok": true},
"vc66-preview-check": {"ok": true},
"stale-text-check": {"ok": true},
"tunnel-presence-check": {"ok": true},
"island-feed-absence-check": {"ok": true}
}
}
```

A `-check` key records that a fixture passed; it says nothing
about whether the feature works on a device. Device states are
stated separately wherever they differ (Emergency Builder:
CHECKED-PASS at the gate, DOWN as a feature — both printed, never
merged).

---

## 3. Per-track verdicts

### T1 — Embedded WireGuard tunnel (Goldfish F-1, Blocker 1): **PARTIAL**

Proven legs (from the shipped file): the WireGuard tunnel library
`com.wireguard.android:tunnel:1.0.20260102` (Apache-2.0) is in the
file — AAR sha256 `2b9c16db026496123e4db695d26d03d1958a201096c7c4c89b21077dc70f3119`
re-verified against the intake pin at landing; its
`GoBackend$VpnService` is declared in the shipped manifest
(BIND_VPN_SERVICE + `android.net.VpnService` filter); the arm64
JNI trio (libwg.so / libwg-go.so / libwg-quick.so) ships; the
build's own tunnel census gate passes on the frozen file.
Keypairs are generated on-device; the private key exists only in
the SecureKeyStore vault (`enc1:` token, slot
`wg_tunnel_privkey_v1`). The peer config is peer-only
(`AllowedIPs = 10.77.66.2/32`, no 0.0.0.0/0, no DNS), built from
the NOVA1- pairing values plus a new PC-tunnel-key settings
field, with named refusals (no-pc-pubkey / bad-pc-pubkey /
no-endpoints). The surface is a "Nova's own tunnel" section in
Settings → Pair with your PC beside the socket status, with
honest states — DOWN in words when down; "connected" is claimed
only on a real handshake read back from backend statistics.
Routing: `NovaLinkStream.candidates()` offers the tunnel address
first only when connected-with-handshake; otherwise the link is
byte-for-byte as before. TunnelFixture 57/57 (47 JVM + 10 census
against the built APK); LinkFixture 7/7 sections (the link
behaves exactly as before with the tunnel never configured).

Unproven leg: a live end-to-end handshake. The PC-side WireGuard
endpoint does not exist — the IDE lane left it UNPLACED — so no
live proof is possible yet, and none is claimed. Until a PC peer
exists, Connect on a real device honestly reports
unreachable/DOWN. This is open gate **G-9**, the paired gate.

### T2 — Island + Feed removals made real (Goldfish F-2 + F-6, Blocker 2): **SHIPPED**

Removed from code, assets, page, and store, and proven absent
from the shipped file: PillCore.kt (1,102 lines) and
NovaPillCenter.kt (401 lines) deleted with all 18 publisher call
sites across 9 files; the builder-kit `island/` asset deleted
(the kit registry is now empty and a descriptor naming "island"
is refused by name); the carried page stripped of its Feed
machinery (feed store fields, feedKey plumbing, TAB_META entry,
FEED-01 block, the Feed prompt bullet, tab-listing strings);
`"feed"` dropped from NovaStore defaults with a load-time
removal so old state migrates harmlessly. One load-bearing seam
was preserved by design: the call readout lives on in the new
NovaCallReadout.kt with its formatters verbatim (ActSeamsFixture
passes unchanged). The Monitor pill is provably independent of
the removed machinery (zero Pill* references in the Monitor
sources) and is untouched. Proof: Vc69RemovalCensusFixture ALL
PASS against the frozen file (2 dex, 186 assets; 16 removed
identifiers at zero hits; 7/7 positive controls present,
including the Monitor and the call readout). The stripped page
is the migration fallback's data source and ships byte-pinned
(see T3 for its final hash).

### T3 — Stale texts (Goldfish F-5): **SHIPPED**

`assets/nova-contract.txt` rewritten to current truth (it is
loaded verbatim into the system prompt): the real tool set, the
real terminal/SSH surfaces, the emergency builder stated DOWN,
the stamp `15.3.2 · 2026-11-17`. The nova-systems.md CURRENT
STATE page rewritten to vc69's real state (its tunnel bullet,
finalized from T1's result, reads: "vc69: tunnel build lands
this build; live proof is a paired gate."). The index.html
MotionSites comment corrected (the in-app surface was removed;
the skill + 55 files ship as knowledge the builder reads). The
emergency proof sample's "v13.4" header and docs/link.md's two
stale paragraphs corrected. Dated history was left standing
deliberately, and is named as history. Vc69StaleTextFixture:
610 passed / 0 failed at freeze (against the base tree it fails
17 targeted checks — it catches what it exists to catch). The
page's final byte-pin after this track's comment correction:
sha256 `ea49484a536af3220322ae7ba642c71ca9b7979ff09ef2202fe784ca5dca5fb9`
(fence F-T3-1).

### T4 — Charter truth (Goldfish F-7): **PLACED**

The charter digest's Area 7 line now keeps the duty and states
the built scope exactly: the P4 machinery only — the WRITE-BACK
gate and the GRUDGE gate, each described as what it is — and
states that the full on-device learning loop is not yet built.
The evidence the old text was false as fact: production source
contains zero memory.search/memory.write call sites outside the
write-back fixture itself. The patch is confined to the digest
span in both files; the digest remains byte-identical between
phone-core.txt and nova-systems.md (verified at freeze by
substring match and by CharterFixture 50/0). phone-core.txt is
now 18,376 B. Areas 1–6 and 8 were swept line by line; no other
change was needed (one flag carried: Area 3's Loop list includes
"learn" as standing procedure — procedure, not a built-state
claim; left, named here).

### T5 — Firebase complete (Goldfish F-3): **CONFIGURED**

The shipped `google-services.json` is the config of record,
byte-identical (sha256
`d5efcfc6c54473fd35d5dfef8f38e323738a6ca274bdc729f82d2ba8a51e871c`,
1,299 B): it carries the `client_type: 1` Android OAuth client
whose `certificate_hash 543c42fe64b114bfa17becc89c760830fca3a4ec`
is the shipped signer's SHA-1, plus the `client_type: 3` web
client the leg resolves. FirebaseConfigFixture 46/46 — none of
vc68's 42 checks removed or relaxed; 4 added (fence F-T5-1),
including the check that would have caught F-3: the vc68 fixture
passes against the new config too, proving it never pinned the
oauth entries. The in-app wording no longer claims availability:
both rendered instances (NovaSettings2.kt) now state "Sign in
with Google is not yet proven on this device — it has not
completed a sign-in here yet." Sign-in end-to-end remains a
device gate (**G-2**); that is why the word is CONFIGURED, not
more. Assessed and named, not fixed: the exported `.MainActivity`
BROWSABLE scheme serves the Workspace OAuth door (not Firebase,
which rides the 127.0.0.1 loopback door with PKCE S256); the
exposure is real but PKCE-bounded, with two named residuals —
the Workspace `state` is a constant leg discriminator rather
than a per-flow nonce, and a racing app learns a single-use
code. A real fix (retire door 2 / verified links / per-flow
state) is not trivially safe and was not attempted.

### T6 — EB carriers weighed (Goldfish F-10): **SHIPPED** (the extraction); the Emergency Builder itself stays **DOWN**

Decision: **EXTRACTION** — the linker-only carriage of v15.2.2.
libproot.so, libproot-loader.so and libtermux-exec-ld-preload.so
no longer ship (331,768 B → 0); `routesFor` offers only
direct/linker/jnijvm; the bridge refuses the carrier modes by
name; their runtime downloads are unpinned (toolchain-manifest
total 365,014,734 → 360,842,977 B); build.sh restores the vc59
FATAL-on-carrier fence. Evidence: the pending acceptance is one
`pipeline` warm build whose probes try DIRECT → LINKER first —
the carriers were never the acceptance path; the last-good
v15.2.2 build shipped none of it; the carriers' only device
record is failure. Weights: total EB carriage 375,714,888 →
**371,540,875 B**. If the linker route fails on the A16, the
build fails honestly with classified causes and stays DOWN;
a carrier returns only after passing the A16 warm build (the
re-admission rule is recorded in code, eb-routes.json, and the
eb-exec README). EB fixtures green under the extraction pins
(Vc66EbFixture, Vc66EbProvFixture 34/34 unchanged,
TrackDEbCacheFixture, KitWireFixture); host warm-build analogue
passes (signed sample APK verified). **EB verdict: DOWN**,
unchanged, pending gate **G-1**.

### T7 — Report machinery (Goldfish F-4, F-8, F-9, F-13, F-14): **SHIPPED**

This report is its product: the verdict vocabulary (§3's words
are §1 of the skeleton, applied uniformly), the whole-app census
(§5 below), the growth ledger with fence deltas (§2), the
unbundled open-gates list (§7), and the findings table (§8).
Grudge semantics repaired: keys carry the `-check` suffix; a key
without it is UNMAPPED even if a same-stem key exists (proven:
vc68-shaped results make all 8 vc69 grudges UNMAPPED, exit 1 —
the F-9 collision cannot recur). GRUDGES-VC69.md defines
CHECKED-PASS in its header: the past failure was CHECKED against
a passing gate; it says nothing about whether the feature works
on a device; device states print on separate lines. Token
pricing, measured at freeze on the final file (§4).

### T8 — Code health (audit DEFECTs): **SHIPPED**

All DEFECT verdicts of the phone code-health audit fixed or
named, zero fixture expectations changed, landed battery-neutral
at the floor (2,707). Fixed: the 3 shipped SSH test fakes
removed; NovaBrains' duplicated wire builders deduplicated (the
sync copies were token-identical — no divergent live bug; sync
paths now call the builders); NovaPreviewPanel's 3 WebView
factories unified behind one parameterized factory (fixture-
pinned expressions preserved verbatim; NovaAppFlow's fourth copy
named, not touched — different semantics); NovaSettings'
duplicated 39-line Test-connection block extracted; 6 substantive
silent exception swallows now journal; 4 provably-uncalled
private helpers removed with one-occurrence evidence. Named, not
touched: ~43 remaining uncalled helpers as a class (plausible
PC-face/bridge API surface), NovaAttach resume/cancel +
NovaBigDownload.setListener (unwired API surface), NovaMonitor's
2 self-documented INERT functions (COSMETIC, owner's call).

### T9 — Legacy face closure (UI review 6.1 / 3.1 / 1.1 / 6.3): **PARTIAL**

Proven legs (from the shipped file, Vc69LegacyFaceFixture
20/20): every door into the retired face was censused and
disposed. The voice-assistant door (NovaVoiceSessionService)
and four more doors (pinned home-screen shortcut, settings-
toggle return, reminder notification tap, work-service
notification tap) are re-pointed to `.NovaMainActivity`.
`.MainActivity` is load-bearing only as (a) the OAuth postbox
trampoline and (b) the ask-once permission utility — its dead
WebView body, unreachable behind the always-true gate but
shipped in dex, is **deleted**: the retired face has no
rendering code left in the file. `assets/index.html` stays
byte-pinned as NovaMigration's data source (WebView localStorage
is origin-scoped; any other URL reads an empty origin) — the
sole remaining dex reader, fixture-proven. The work panel's
Expand is capped at the lawful docked width (chat keeps ≥40%
and ≥140dp). The White-theme send circle and NovaPreviewPanel's
action fills now use the palette's primary (White charcoal
#252B35; Midnight unchanged) — fixed at the fill sites after a
census showed `accent()` has correct live link uses, so the
token itself was not touched. The stale "live-activity pill
overlay" class header is corrected. Named, not done:
`renderTabs()` is left in place — it is called (from `show()`
and `openTabReorder`) but no-ops because `tabBar` is never
built, and two fixtures pin its body; removal is a
gate-expectation rewrite for a cosmetic item and is recorded as
a future cleanup. Unproven leg: on-device confirmation that
assistant invocation opens the native face — gate **G-10**.

### REA addendum — binary findings on v15.3.1: **SHIPPED**

- **F3 (libproot unloadable):** in v15.3.1, libproot.so NEEDed
  `libtalloc.so.2` and `libandroid-shmem.so`, neither present
  anywhere in that APK — a second, deeper root cause under the
  EB, beneath the vc60 carrier-ordering cause. In vc69 the
  question is closed by T6's extraction (proot does not ship),
  and the defect class is now gated for everything that does
  ship: gates/needed_census.py runs in build.sh and FAILS the
  build if any shipped .so's DT_NEEDED set does not resolve
  (shipped set or the Android system set). Proven both ways:
  the gate fails on the v15.3.1 file naming both missing
  libraries, and passes on the frozen vc69 file — **6 shipped
  libraries, 27 NEEDED edges, every one resolves**.
- **F4 (dead liblandlock-apply.so):** REMOVED. The 8,400 B
  fail-closed confinement helper was referenced by nothing
  (zero "landlock" strings in dex, source, or assets). It is
  deleted, dropped from the packaging lines, and guarded by a
  FATAL-if-packaged check beside the carrier fence. It returns,
  wired into the EB exec path, only with a future EB build that
  proves the wiring — the carriers' re-admission pattern.
- **F6 (libnova_llama.so export surface):** noted, per the
  finding's own terms. The carried library exports its whole
  C++ surface (8,659 defined dynamic exports measured by the
  REA pass) against exactly **7** real JNI doors
  (`Java_com_nova_agent_NovaLocalBrain_*`, re-verified in the
  vc69 file). Not a vulnerability by itself (symbols are
  callable only inside the app's own process); recorded so it
  is not silent. Fixing (symbol-visibility restriction) is a
  future build's option, not vc69's.

---

## 4. Token pricing (Goldfish F-13) — measured at freeze

Priced with the Qwen3.5 tokenizer (llama-tokenize, llama.cpp
b12383, pinned Qwen3.5-2B GGUF, `--no-bos`) on the exact shipped
texts, re-measured at freeze on the post-T4 files:

| Text | Bytes | Tokens |
|---|---|---|
| `assets/phone-core.txt` (whole file) | 18,376 | **4,238** |
| Charter digest block within it (lines 42–63) | 9,513 | **2,148** |
| Remainder of phone-core | 8,863 | 2,090 |

Every turn carries 4,238 tokens of phone-core before any other
prompt assembly; the digest is 50.7% of it. Cross-checks: the
remainder's 2,090 tokens are identical to the pre-vc69
measurement (that text is untouched); the digest's +103 tokens
over the base measurement (2,045) are exactly T4's Area-7
correction; the digest span is byte-identical in
`assets/nova-systems.md` (substring-verified at freeze). No
Gemma number is stated: no Gemma tokenizer is exposed in the VM
lanes, and a wrong number is worse than none — 4,238 is the
Qwen-route measurement. **Named-carried (F-13's second half):**
no per-turn budget, ceiling, or eviction rule was built in
vc69, and point-of-use retrieval of the full charter text
remains UNPLACED (PC book pass).

---

## 5. Whole-app census (Goldfish F-4)

Verbatim output of `python3 tracks/T7/census.py` run on the
frozen file at freeze (the full listing is preserved at
`~/workspace/nova-vc69/census-vc69.txt`; headline facts: 6 native
libraries, 2 dex files, 13 manifest components — vc68's 12 plus
the tunnel's GoBackend$VpnService — 34 permissions, arm64-v8a
only, signer as §1):

```
========================================================================
WHOLE-APP CENSUS — Nova APK
========================================================================
File:        tree/build/Nova-parity-dev.apk
Size:        52,164,327 B
SHA-256:     36fc60aa34716cf45e2d0cd8101c93609303404d683594299de9044e77ee3788
MD5:         fcafef609eec572c2fb05a2875a6cbf6

------------------------------------------------------------------------
BADGING (aapt dump badging)
------------------------------------------------------------------------
package: name='com.nova.agent' versionCode='69' versionName='15.3.2' platformBuildVersionName='15' platformBuildVersionCode='35' compileSdkVersion='35' compileSdkVersionCodename='15'
sdkVersion:'26'
targetSdkVersion:'35'
application-label:'Nova'
launchable-activity: name='com.nova.agent.NovaMainActivity'  label='' icon=''
native-code: 'arm64-v8a'

------------------------------------------------------------------------
ZIP CENSUS — per-partition totals (uncompressed bytes)
------------------------------------------------------------------------
partition                                    entries          bytes
lib/arm64-v8a                                      6     37,835,624
dex                                                2     17,030,004
assets/emergency-build                            61     10,697,927
assets/self                                        2      4,774,533
assets/(root files)                                9      3,064,164
assets/skills                                     64        767,246
res/mipmap-xxxhdpi-v4                              3        177,633
res/mipmap-xxhdpi-v4                               3        108,244
res/drawable                                      88         91,092
META-INF                                           5         70,893
assets/connectors                                 29         59,485
res/mipmap-xhdpi-v4                                3         54,918
res/mipmap-hdpi-v4                                 3         34,056
(apk root)                                         2         25,636
assets/docs                                        7         23,930
assets/egm                                        11         23,765
res/mipmap-mdpi-v4                                 3         17,632
assets/builder-kit                                 3          3,674
res/xml                                            2          1,124
assets/third-party                                 1          1,031
res/mipmap-anydpi-v26                              2            896
TOTAL                                            309     74,863,507
Compressed total (as stored in the APK): 52,073,480 B

------------------------------------------------------------------------
ZIP CENSUS — dex files
------------------------------------------------------------------------
classes.dex                   8,724,308 B
classes2.dex                  8,305,696 B

------------------------------------------------------------------------
ZIP CENSUS — native libraries (lib/)
------------------------------------------------------------------------
lib/arm64-v8a/libconscrypt_jni.so                         2,103,592 B
lib/arm64-v8a/liblitertlm_jni.so                         22,692,856 B
lib/arm64-v8a/libnova_llama.so                            9,562,256 B
lib/arm64-v8a/libwg-go.so                                 3,365,264 B
lib/arm64-v8a/libwg-quick.so                                 29,952 B
lib/arm64-v8a/libwg.so                                       81,704 B

------------------------------------------------------------------------
ZIP CENSUS — full entry listing by partition (name, uncompressed B)
------------------------------------------------------------------------
[(apk root)]
  AndroidManifest.xml  15196
  resources.arsc  10440
[META-INF]
  META-INF/ANDROIDD.RSA  1221
  META-INF/ANDROIDD.SF  34251
  META-INF/MANIFEST.MF  34124
  META-INF/javamail.default.providers  598
  META-INF/mailcap  699
[assets/(root files)]
  assets/device-survival.json  3532
  assets/google-services.json  1299
  assets/index.html  1513827
  assets/model-catalogs.json  107335
  assets/nova-contract.txt  9588
  assets/nova-logo.png  936918
  assets/nova-n-top.png  197881
  assets/nova-systems.md  275408
  assets/phone-core.txt  18376
[assets/builder-kit]
  assets/builder-kit/README.md  1081
  assets/builder-kit/eb-exec/README.md  1698
  assets/builder-kit/eb-exec/eb-routes.json  895
[assets/connectors]
  assets/connectors/INDEX.md  1275
  assets/connectors/browser.md  1418
  assets/connectors/calendar.md  1383
  assets/connectors/canva.md  1967
  assets/connectors/contacts.md  1200
  assets/connectors/dropbox.md  2004
  assets/connectors/facebook.md  1795
  assets/connectors/finances-plaid.md  1948
  assets/connectors/function-health.md  1758
  assets/connectors/github.md  2485
  assets/connectors/gmail.md  2909
  assets/connectors/google-calendar.md  3832
  assets/connectors/google-docs.md  3786
  assets/connectors/google-drive.md  3632
  assets/connectors/google-sheets.md  3984
  assets/connectors/healthex.md  1737
  assets/connectors/instagram-messages.md  1825
  assets/connectors/instagram.md  1800
  assets/connectors/messages.md  1024
  assets/connectors/messenger.md  1754
  assets/connectors/meta-business-manager.md  1803
  assets/connectors/notifications.md  1309
  assets/connectors/outlook-mail.md  2099
  assets/connectors/peloton.md  1747
  assets/connectors/phone-dialer.md  1109
  assets/connectors/spotify.md  2215
  assets/connectors/threads.md  1730
  assets/connectors/withings.md  2020
  assets/connectors/zoom.md  1937
[assets/docs]
  assets/docs/book-skills-docs.md  2938
  assets/docs/data-and-privacy.md  3613
  assets/docs/index.md  2295
  assets/docs/link.md  5605
  assets/docs/memory-and-documents.md  3730
  assets/docs/monitor.md  1901
  assets/docs/routines-and-proactive.md  3848
[assets/egm]
  assets/egm/PANEL.md  5356
  assets/egm/agents/bootstrap_orchestrator.md  1921
  assets/egm/agents/codebase_details.md  1943
  assets/egm/agents/comprehension.md  1807
  assets/egm/agents/design_critic.md  1773
  assets/egm/agents/implementation_readiness.md  1879
  assets/egm/agents/inventive_catalyst.md  1971
  assets/egm/agents/structural.md  1791
  assets/egm/agents/style.md  1676
  assets/egm/agents/synthesizer.md  1834
  assets/egm/agents/zoom_out.md  1814
[assets/emergency-build]
  assets/emergency-build/native/aapt2  3595544
  assets/emergency-build/native/libabsl_base.so  43320
  assets/emergency-build/native/libabsl_city.so  6568
  assets/emergency-build/native/libabsl_cord.so  113296
  assets/emergency-build/native/libabsl_cord_internal.so  86448
  assets/emergency-build/native/libabsl_cordz_functions.so  6056
  assets/emergency-build/native/libabsl_cordz_handle.so  38320
  assets/emergency-build/native/libabsl_cordz_info.so  43944
  assets/emergency-build/native/libabsl_crc32c.so  40080
  assets/emergency-build/native/libabsl_crc_cord_state.so  46984
  assets/emergency-build/native/libabsl_crc_internal.so  41936
  assets/emergency-build/native/libabsl_die_if_null.so  6192
  assets/emergency-build/native/libabsl_examine_stack.so  6920
  assets/emergency-build/native/libabsl_exponential_biased.so  7344
  assets/emergency-build/native/libabsl_hash.so  6544
  assets/emergency-build/native/libabsl_hashtablez_sampler.so  44032
  assets/emergency-build/native/libabsl_int128.so  44984
  assets/emergency-build/native/libabsl_kernel_timeout_internal.so  9440
  assets/emergency-build/native/libabsl_leak_check.so  4896
  assets/emergency-build/native/libabsl_log_globals.so  41768
  assets/emergency-build/native/libabsl_log_internal_check_op.so  53624
  assets/emergency-build/native/libabsl_log_internal_conditions.so  7176
  assets/emergency-build/native/libabsl_log_internal_format.so  9256
  assets/emergency-build/native/libabsl_log_internal_globals.so  8808
  assets/emergency-build/native/libabsl_log_internal_log_sink_set.so  45336
  assets/emergency-build/native/libabsl_log_internal_message.so  78264
  assets/emergency-build/native/libabsl_log_internal_nullguard.so  4312
  assets/emergency-build/native/libabsl_log_internal_proto.so  7464
  assets/emergency-build/native/libabsl_log_internal_structured_proto.so  7272
  assets/emergency-build/native/libabsl_log_sink.so  5072
  assets/emergency-build/native/libabsl_malloc_internal.so  46136
  assets/emergency-build/native/libabsl_raw_hash_set.so  33328
  assets/emergency-build/native/libabsl_raw_logging_internal.so  36320
  assets/emergency-build/native/libabsl_spinlock_wait.so  34256
  assets/emergency-build/native/libabsl_stacktrace.so  6856
  assets/emergency-build/native/libabsl_status.so  72312
  assets/emergency-build/native/libabsl_statusor.so  43312
  assets/emergency-build/native/libabsl_str_format_internal.so  132312
  assets/emergency-build/native/libabsl_strerror.so  34736
  assets/emergency-build/native/libabsl_strings.so  162416
  assets/emergency-build/native/libabsl_strings_internal.so  38120
  assets/emergency-build/native/libabsl_symbolize.so  5080
  assets/emergency-build/native/libabsl_synchronization.so  85552
  assets/emergency-build/native/libabsl_throw_delegate.so  42040
  assets/emergency-build/native/libabsl_time.so  92680
  assets/emergency-build/native/libabsl_time_zone.so  138664
  assets/emergency-build/native/libabsl_tracing_internal.so  4352
  assets/emergency-build/native/libc++_shared.so  1423696
  assets/emergency-build/native/libexpat.so.1  148512
  assets/emergency-build/native/libfmt.so  166608
  assets/emergency-build/native/libpng16.so  178248
  assets/emergency-build/native/libprotobuf.so  2997784
  assets/emergency-build/native/libutf8_validity.so  7088
  assets/emergency-build/native/libz.so.1  74056
  assets/emergency-build/native/zipalign  217432
  assets/emergency-build/sample/AndroidManifest.xml  631
  assets/emergency-build/sample/nova-build.json  183
  assets/emergency-build/sample/res/values/strings.xml  207
  assets/emergency-build/sample/src/com/nova/emergency/proof/MainActivity.java  699
  assets/emergency-build/toolchain-manifest.json  10066
  assets/emergency-build/tools/AddDex.java  3045
[assets/self]
  assets/self/manifest.json  31767
  assets/self/self-bundle.txt  4742766
[assets/skills]
  assets/skills/INDEX.md  2731
  assets/skills/accounts-and-mail.md  2312
  assets/skills/browser-and-web.md  3803
  assets/skills/builds-and-delivery.md  4188
  assets/skills/connection-and-jobs.md  2967
  assets/skills/intake.md  8497
  assets/skills/media-and-voice.md  3894
  assets/skills/motionsites-web-builder.md  9070
  assets/skills/motionsites/examples/3d-character-studio.md  6250
  assets/skills/motionsites/examples/3d-collectible-hero.md  5749
  assets/skills/motionsites/examples/3d-jack-portfolio-hero.md  14424
  assets/skills/motionsites/examples/INDEX.md  9041
  assets/skills/motionsites/examples/aethera-hero.md  3547
  assets/skills/motionsites/examples/aetheris-voyage-hero.md  10805
  assets/skills/motionsites/examples/agent-wave.md  17317
  assets/skills/motionsites/examples/ai-runtime.md  10163
  assets/skills/motionsites/examples/ai-workflow.md  17109
  assets/skills/motionsites/examples/asme-hero.md  4883
  assets/skills/motionsites/examples/bloom-ai-hero.md  4294
  assets/skills/motionsites/examples/bold-studio.md  6431
  assets/skills/motionsites/examples/contact-cybernetic.md  6809
  assets/skills/motionsites/examples/creative-studio.md  5865
  assets/skills/motionsites/examples/digital-epoch-hero.md  4984
  assets/skills/motionsites/examples/digital-experiences.md  9390
  assets/skills/motionsites/examples/email-landing-page.md  19950
  assets/skills/motionsites/examples/equilibrium.md  5157
  assets/skills/motionsites/examples/halo-usd-landing.md  8978
  assets/skills/motionsites/examples/immersive-ocean.md  4406
  assets/skills/motionsites/examples/innovation-landing.md  9380
  assets/skills/motionsites/examples/intelligence-layer.md  14617
  assets/skills/motionsites/examples/intelligent-operations.md  11087
  assets/skills/motionsites/examples/interactive-discovery.md  7476
  assets/skills/motionsites/examples/mindloop-landing.md  7654
  assets/skills/motionsites/examples/modern-agency.md  10719
  assets/skills/motionsites/examples/mostar-guide.md  28766
  assets/skills/motionsites/examples/neo-museum.md  15400
  assets/skills/motionsites/examples/neon-logic.md  13970
  assets/skills/motionsites/examples/network-hero.md  7910
  assets/skills/motionsites/examples/portal-hero.md  7030
  assets/skills/motionsites/examples/portfolio-cosmic-hero.md  8730
  assets/skills/motionsites/examples/prisma-landing.md  8978
  assets/skills/motionsites/examples/prompt-hero.md  13713
  assets/skills/motionsites/examples/prosthetics-hero.md  3804
  assets/skills/motionsites/examples/retro-futurist.md  6090
  assets/skills/motionsites/examples/securify-hero.md  4219
  assets/skills/motionsites/examples/stillmind.md  6383
  assets/skills/motionsites/examples/tech-forward.md  3767
  assets/skills/motionsites/examples/velorah-hero.md  4161
  assets/skills/motionsites/examples/vex-ventures-hero.md  5436
  assets/skills/motionsites/media/MEDIA.md  27829
  assets/skills/motionsites/references/assets.md  6755
  assets/skills/motionsites/references/builders.md  2106
  assets/skills/motionsites/references/craft.md  17316
  assets/skills/motionsites/references/review.md  4356
  assets/skills/motionsites/references/spec-template.md  7489
  assets/skills/motionsites/references/techniques/3d-and-webgl.md  27837
  assets/skills/motionsites/references/techniques/INDEX.md  9535
  assets/skills/motionsites/references/techniques/depth-and-interaction.md  32730
  assets/skills/motionsites/references/techniques/layout-and-ui.md  55079
  assets/skills/motionsites/references/techniques/scroll.md  35595
  assets/skills/motionsites/references/techniques/surfaces-and-buttons.md  33111
  assets/skills/motionsites/references/techniques/type-and-text-motion.md  52672
  assets/skills/motionsites/references/techniques/video-and-media.md  38644
  assets/skills/workshop.md  3888
[assets/third-party]
  assets/third-party/NOTICES-tunnel.txt  1031
[dex]
  classes.dex  8724308
  classes2.dex  8305696
[lib/arm64-v8a]
  lib/arm64-v8a/libconscrypt_jni.so  2103592
  lib/arm64-v8a/liblitertlm_jni.so  22692856
  lib/arm64-v8a/libnova_llama.so  9562256
  lib/arm64-v8a/libwg-go.so  3365264
  lib/arm64-v8a/libwg-quick.so  29952
  lib/arm64-v8a/libwg.so  81704
[res/drawable]
  res/drawable/ic_download.xml  1160
  res/drawable/ic_github.xml  1264
  res/drawable/ic_line_camera.xml  1028
  res/drawable/ic_line_chevron_down.xml  736
  res/drawable/ic_line_chevron_left.xml  740
  res/drawable/ic_line_chevron_right.xml  736
  res/drawable/ic_line_chevron_up.xml  740
  res/drawable/ic_line_edit.xml  972
  res/drawable/ic_line_edit_box.xml  1024
  res/drawable/ic_line_gear.xml  1624
  res/drawable/ic_line_goals_check.xml  1008
  res/drawable/ic_line_heart.xml  864
  res/drawable/ic_line_menu.xml  744
  res/drawable/ic_line_mic.xml  1192
  res/drawable/ic_line_paperclip.xml  840
  res/drawable/ic_line_pencil.xml  776
  res/drawable/ic_line_phone.xml  1024
  res/drawable/ic_line_play_circle.xml  892
  res/drawable/ic_line_plus.xml  736
  res/drawable/ic_line_plus_square.xml  1000
  res/drawable/ic_line_shapes.xml  1156
  res/drawable/ic_line_share.xml  1160
  res/drawable/ic_line_x.xml  740
  res/drawable/ic_panel_right.xml  952
  res/drawable/ic_panel_terminal.xml  932
  res/drawable/ic_set_appearance.xml  960
  res/drawable/ic_set_bell.xml  984
  res/drawable/ic_set_book.xml  996
  res/drawable/ic_set_card.xml  988
  res/drawable/ic_set_clock.xml  968
  res/drawable/ic_set_cpu.xml  2484
  res/drawable/ic_set_devices.xml  992
  res/drawable/ic_set_heart.xml  864
  res/drawable/ic_set_home.xml  972
  res/drawable/ic_set_house_lock.xml  1264
  res/drawable/ic_set_info.xml  1212
  res/drawable/ic_set_key.xml  1372
  res/drawable/ic_set_layers.xml  1148
  res/drawable/ic_set_legal.xml  972
  res/drawable/ic_set_lifebuoy.xml  1388
  res/drawable/ic_set_link.xml  1036
  res/drawable/ic_set_lock.xml  1008
  res/drawable/ic_set_logout.xml  1164
  res/drawable/ic_set_rollback.xml  952
  res/drawable/ic_set_shield.xml  768
  res/drawable/ic_set_terminal.xml  932
  res/drawable/ic_set_tool.xml  880
  res/drawable/ic_set_user.xml  988
  res/drawable/ic_step_book.xml  1000
  res/drawable/ic_step_calendar.xml  1384
  res/drawable/ic_step_clock.xml  1076
  res/drawable/ic_step_download.xml  1168
  res/drawable/ic_step_eye.xml  1128
  res/drawable/ic_step_file.xml  976
  res/drawable/ic_step_folder.xml  800
  res/drawable/ic_step_globe.xml  1352
  res/drawable/ic_step_grid.xml  1336
  res/drawable/ic_step_image.xml  1384
  res/drawable/ic_step_link.xml  1036
  res/drawable/ic_step_mail.xml  1016
  res/drawable/ic_step_monitor.xml  1188
  res/drawable/ic_step_package.xml  1472
  res/drawable/ic_step_phone.xml  1032
  res/drawable/ic_step_pin.xml  1124
  res/drawable/ic_step_search.xml  1092
  res/drawable/ic_step_shield.xml  768
  res/drawable/ic_step_spark.xml  616
  res/drawable/ic_step_swipe.xml  1140
  res/drawable/ic_step_tap.xml  964
  res/drawable/ic_step_terminal.xml  940
  res/drawable/ic_step_upload.xml  1164
  res/drawable/ic_step_video.xml  1008
  res/drawable/ic_step_wrench.xml  880
  res/drawable/ic_tab_chat.xml  924
  res/drawable/ic_tab_chat_filled.xml  748
  res/drawable/ic_tab_chat_outline.xml  924
  res/drawable/ic_tab_goals.xml  1008
  res/drawable/ic_tab_goals_filled.xml  716
  res/drawable/ic_tab_goals_outline.xml  1008
  res/drawable/ic_tab_her.xml  976
  res/drawable/ic_tab_her_filled.xml  672
  res/drawable/ic_tab_her_outline.xml  976
  res/drawable/ic_tab_ideas.xml  1204
  res/drawable/ic_tab_ideas_filled.xml  888
  res/drawable/ic_tab_ideas_outline.xml  1204
  res/drawable/ic_tab_library.xml  1156
  res/drawable/ic_tab_library_filled.xml  1156
  res/drawable/ic_tab_library_outline.xml  1156
[res/mipmap-anydpi-v26]
  res/mipmap-anydpi-v26/ic_launcher.xml  448
  res/mipmap-anydpi-v26/ic_launcher_round.xml  448
[res/mipmap-hdpi-v4]
  res/mipmap-hdpi-v4/ic_launcher.png  6439
  res/mipmap-hdpi-v4/ic_launcher_foreground.png  19869
  res/mipmap-hdpi-v4/ic_launcher_round.png  7748
[res/mipmap-mdpi-v4]
  res/mipmap-mdpi-v4/ic_launcher.png  3421
  res/mipmap-mdpi-v4/ic_launcher_foreground.png  10088
  res/mipmap-mdpi-v4/ic_launcher_round.png  4123
[res/mipmap-xhdpi-v4]
  res/mipmap-xhdpi-v4/ic_launcher.png  10291
  res/mipmap-xhdpi-v4/ic_launcher_foreground.png  32470
  res/mipmap-xhdpi-v4/ic_launcher_round.png  12157
[res/mipmap-xxhdpi-v4]
  res/mipmap-xxhdpi-v4/ic_launcher.png  19943
  res/mipmap-xxhdpi-v4/ic_launcher_foreground.png  65242
  res/mipmap-xxhdpi-v4/ic_launcher_round.png  23059
[res/mipmap-xxxhdpi-v4]
  res/mipmap-xxxhdpi-v4/ic_launcher.png  32417
  res/mipmap-xxxhdpi-v4/ic_launcher_foreground.png  108369
  res/mipmap-xxxhdpi-v4/ic_launcher_round.png  36847
[res/xml]
  res/xml/nova_accessibility_service.xml  648
  res/xml/voice_interaction_service.xml  476

------------------------------------------------------------------------
ABI
------------------------------------------------------------------------
Native ABIs shipped (lib/ directories): arm64-v8a
aapt native-code: arm64-v8a
Single-ABI build: arm64-v8a only — devices without this ABI are unsupported.

------------------------------------------------------------------------
MANIFEST — components (aapt dump xmltree AndroidManifest.xml)
------------------------------------------------------------------------
activity (2):
  .NovaMainActivity
  .MainActivity
service (7):
  .NovaAccessibilityService  [not-exported]
  .NovaNotificationListener  [not-exported]
  com.wireguard.android.backend.GoBackend$VpnService  [not-exported]
  .NovaWorkService  [not-exported]
  .NovaVoiceInteractionService
  .NovaVoiceSessionService
  .NovaRecognitionService
receiver (2):
  .NovaReminderReceiver  [not-exported]
  .NovaChatReplyReceiver  [not-exported]
provider (2):
  .NovaFileProvider  [not-exported]
  rikka.shizuku.ShizukuProvider
Total components: 13

------------------------------------------------------------------------
MANIFEST — permissions (aapt dump permissions)
------------------------------------------------------------------------
  android.permission.INTERNET
  android.permission.SEND_SMS
  android.permission.CALL_PHONE
  android.permission.READ_CONTACTS
  android.permission.ACCESS_FINE_LOCATION
  android.permission.ACCESS_COARSE_LOCATION
  android.permission.RECORD_AUDIO
  android.permission.POST_NOTIFICATIONS
  android.permission.MODIFY_AUDIO_SETTINGS
  android.permission.WRITE_SETTINGS
  android.permission.REQUEST_INSTALL_PACKAGES
  android.permission.VIBRATE
  android.permission.SCHEDULE_EXACT_ALARM
  android.permission.RECEIVE_BOOT_COMPLETED
  android.permission.BLUETOOTH_CONNECT
  android.permission.BLUETOOTH
  android.permission.ACCESS_WIFI_STATE
  android.permission.ACCESS_NETWORK_STATE
  android.permission.ANSWER_PHONE_CALLS
  android.permission.READ_PHONE_STATE
  com.android.alarm.permission.SET_ALARM
  android.permission.READ_CALENDAR
  android.permission.WRITE_CALENDAR
  android.permission.FOREGROUND_SERVICE
  android.permission.FOREGROUND_SERVICE_SPECIAL_USE
  android.permission.health.READ_STEPS
  android.permission.health.READ_HEART_RATE
  android.permission.health.READ_HEART_RATE_VARIABILITY
  android.permission.health.READ_SLEEP
  android.permission.health.READ_EXERCISE
  android.permission.health.READ_DISTANCE
  android.permission.health.READ_TOTAL_CALORIES_BURNED
  android.permission.health.READ_WEIGHT
  android.permission.health.READ_BLOOD_PRESSURE
Total permissions: 34

------------------------------------------------------------------------
SIGNER (apksigner verify --print-certs / -v)
------------------------------------------------------------------------
Signer #1 certificate DN: CN=Android Debug, O=Android, C=US
Signer #1 certificate SHA-256 digest: 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6
Signer #1 certificate SHA-1 digest: 543c42fe64b114bfa17becc89c760830fca3a4ec
Signer #1 certificate MD5 digest: 310fea95f1fc5b6f622b1a3d2aa5098c
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): true
Verified using v3 scheme (APK Signature Scheme v3): true

END OF CENSUS
```

---

## 6. Placement manifest

| Item | Verdict |
|---|---|
| Charter — North star | PLACED (phone-core + book Layer 1) |
| Charter — Two bodies (she IS the IDE) | PLACED |
| Charter Area 1 — Knows him | PLACED (earlier builds; re-verified) |
| Charter Area 2 — Anticipates | PLACED |
| Charter Area 3 — Acts | PLACED (earlier builds; re-verified) |
| Charter Area 4 — Communicates | PLACED (earlier builds; re-verified) |
| Charter Area 5 — Guards | PLACED (earlier builds; re-verified) |
| Charter Area 6 — Covers his life | GAP (P1 travel + P2 smart home: approved first steps stated as gaps in the digest; no machinery claimed) |
| Charter Area 7 — Learns | PARTIAL (full loop not built; its P4 gates PLACED — write-back + grudge, vc68 Track C; digest text corrected by vc69 T4 so the in-core claim matches this row) |
| Charter Area 8 — Always there | PLACED (earlier builds; re-verified) — phone side; the tunnel leg's vc69 state is the Tunnel row below |
| P1 travel first door / P2 smart-home intake | GAP (charter text placed; machinery not built) |
| P3 due-date fields | PLACED (vc68 Track B); device eyeball = open gate G-4 |
| P4 learning gates (write-back + grudge) | PLACED (vc68 Track C, named freeze gates; vc69 grudge semantics relabelled by T7, same strictness) |
| Embedded tunnel (WireGuard, one-tap Connect) | PARTIAL (T1: machinery in the shipped file, host gates green; live proof = open gate G-9; PC-side endpoint UNPLACED on the IDE lane) |
| Island + Feed removal (whole-file) | SHIPPED (T2; absence proven from the shipped file, grudge P6) |
| Stale in-file texts (contract, CURRENT STATE, sample label, MotionSites comment) | SHIPPED (T3; grudge P8) |
| Charter digest ↔ built-state reconciliation | PLACED (T4) |
| **Firebase** | **CONFIGURED** (T5: config of record complete incl. client_type 1 with the shipped signer's hash; sign-in leg = open gate G-2) |
| **Emergency Builder** | **DOWN** (device acceptance owed = open gate G-1; carriers extracted by T6 — carriage now 371,540,875 B, carriers 0 B) |
| **Legacy Preview** | **SHIPPED** (T5's row: reader in the build since vc68; on-device eyeball = open gate G-3) |
| EB carrier set (proot / termux-exec) | REMOVED (T6 extraction; FATAL-guarded in build.sh; re-admission only via the A16 warm build) |
| liblandlock-apply.so | REMOVED (REA F4; FATAL-guarded; returns only wired, with a future EB build) |
| Legacy face (retired WebView face) | CLOSED as a rendered surface (T9: rendering code deleted; doors re-pointed; `.MainActivity` remains as the no-face OAuth trampoline + permission utility; index.html remains as the migration data source) |
| Live weather briefing | PLACED (vc67; WeatherFixture in battery) — on-phone fetch = open gate G-8 |
| Full charter text in Layer 0 / point-of-use playbook placements | UNPLACED (PC book pass) — now priced: the resident digest costs 2,148 of phone-core's 4,238 per-turn tokens (§4) |

---

## 7. Fence summary

Every gate-expectation change was made pre-freeze and is
recorded with its reason in
`~/workspace/nova-vc69/FENCE-RECORD-VC69.md`. In brief:
F-T1-A/B (tunnel inputs + fixture, additive); F-T2-1..6 (page
re-pin to the stripped page; dex markers −PillMath/−IslandStore
+NovaCallReadout; KitWire island sections rewritten; one
ActSeams check deleted with its removed subject; PillFixture
retired; census fixture added); F-T3-1 (page re-pin to
`ea49484a…` after the comment correction); F-T5-1 (Firebase
expectations updated to the new config of record, 4 checks
added, none relaxed) + F-T5-2 (verification-method note);
F-T6-1..4 (EB fixtures + build.sh fence reversed to the
extraction); F-T7-1/2 (grudge keys relabelled to `-check`,
verifier replaced — gate machinery relabelled, same strictness,
no check weakened; new suite wrappers + shipped-file census
gates added); F-T9-1 (page gate disposition: no change),
F-T9-2/2b (LoginFixture legacy-door check replaced by a strictly
stronger form; its stale hardcoded source root corrected to the
tree under test), F-T9-3 (legacy-face fixture added);
F-REA-1 (NEEDED census gate added), F-REA-2 (landlock removed
from the packaging lines, FATAL-guarded). T4 and T8 required no
fence entries. No gate was edited merely to turn red green.

---

## 8. Open device gates (unbundled — one gate per entry)

Full text with device, procedure, and pass criterion for each:
`~/workspace/nova-vc69/tracks/T7/open-gates.md`, reproduced in
the freeze packet. In brief:

- **G-1** Emergency builder warm build (A16) — EB stays DOWN until passed.
- **G-2** Google sign-in end-to-end (A16) — Firebase's live leg.
- **G-3** Legacy preview eyeball (A16) — real .doc/.xls/.ppt, not fixture files.
- **G-4** Due-date eyeball + morning briefing (A16) — the shipped briefing forms are **Overdue**, **Due today**, **Due tomorrow**, **Due \<date\>** (all four; vc68's report omitted the third).
- **G-5** Live SSH test (A16 + PC sshd).
- **G-6** Theme eyeball (A16).
- **G-7** Real System theme flip (A16).
- **G-8** Weather fetch smoke (A16, live connection).
- **G-9** Tunnel live end-to-end (A16 away + PC) — prerequisite named: the PC-side WireGuard endpoint is UNPLACED on the IDE lane; until it exists this gate cannot be attempted, and Connect on-device honestly reports DOWN.
- **G-10** Assistant invocation (A16) — added by T9: invoke Nova as the device assistant and confirm the native face opens (the vc68 defect was the retired face opening; the cause is removed and file-proven, the device observation is this gate). Also carried from the UI review: the chat-bar on-device pixel pair, and the Monitor stream + takeover live check (IDE lane's sitting).

No gate on this list is claimed passed. A gate leaves the list
only when its pass criterion is observed on the named device
and recorded.

---

## 9. Findings disposition

### Goldfish review of vc68 (F-1…F-20)

| Finding | vc69 disposition |
|---|---|
| F-1 Tunnel absent, named DOWN nowhere (Blocker) | **Fixed by T1** — tunnel built into the phone file; presence gated by grudge P5; live proof = G-9; PC endpoint UNPLACED, named. In-app states name DOWN in words. |
| F-2 Island still compiled in dex (Blocker) | **Fixed by T2** — removed whole-file; absence proven from the shipped file; grudge P6. |
| F-3 Firebase config/label/wording | **Fixed by T5** — client_type-1 config ships; fixture pins it (P7); wording states configured-but-unproven. Device leg = G-2. |
| F-4 No whole-app census | **Fixed by T7** — §5 is the standing census, run on the frozen file. |
| F-5 Stale in-file texts | **Fixed by T3** — contract + CURRENT STATE rewritten, sample + comment corrected; grudge P8. |
| F-6 Feed machinery/text remain | **Fixed by T2** — with F-2 under P6, including the model-facing Feed description. |
| F-7 Digest asserts Area 7 loop as fact | **Fixed by T4** — digest states the P4-gates scope exactly; manifest row agrees (PARTIAL). |
| F-8 Manifest omissions + uncalibrated vocabulary | **Fixed by T7** — §6 carries every row incl. Firebase / EB / Legacy Preview; one verdict word per track in §3. |
| F-9 Battery completeness (fence delta; grudge "ok" collision) | **Fixed by T7** — vc68 fence entry-1 delta stated: Δ = 0 (§2); grudge semantics relabelled so CHECKED can never read as "works" (§2, §3 T7). |
| F-10 EB carriers demoted not removed; carriage unpriced | **Fixed by T6** — extraction decided on evidence and executed: carriers removed, downloads unpinned, weights stated (§3 T6: total EB carriage 371,540,875 B). REA F3 later showed the proot route was also unloadable as shipped in v15.3.1 — closed by the same removal. |
| F-11 Signer is a debug certificate, unnamed | **Fixed in reporting** — §1 names it plainly with digests. Custody/rotation remains an open question for the owner; not changed (lineage + Firebase). |
| F-12 WebView + bridge + maximal-permissions concentration | **Named-carried** — no vc69 track was chartered to mitigate it. The census (§5) enumerates the surface it rests on: 34 permissions, 13 components, the exported Shizuku provider among them. Recorded so it does not vanish silently. (T9 did close the legacy face's rendering surface, which removes one WebView from the product; the concentration finding as framed — bridge + permissions — stands.) |
| F-13 Prompt cost in bytes; no budget | **Priced** (§4: 4,238 tokens/turn, digest 2,148, measured). **Named-carried:** no budget/ceiling/eviction built; point-of-use retrieval UNPLACED. |
| F-14 Device-gate queue grows; bundled gates | **Fixed by T7** — §8: ten gates, one per entry, each with device/procedure/pass criterion. The queue shrinks only on the owner's devices. |
| F-15 Dual inference engines; corpus shipped up to 3× | **Named-carried** — both engines still ship (priced in §5: liblitertlm_jni.so 22,692,856 B + libnova_llama.so 9,562,256 B); the self-bundle still duplicates loose-shipped content. Recorded, not smoothed. |
| F-16 Retired-surface code reachability unproven | **Named-carried in part** — the retired FACE's reachability was censused and closed by T9 (every door disposed, rendering code deleted). The finding's other subjects (NovaAdbManager/NovaAdbCert, the terminal-emulator stack) remain in dex as censused; no reachability audit of them was chartered in vc69. |
| F-17 Learning gates not provable from the shipped file | **Named-carried, with the standing mitigation** — the gates are lane/battery machinery by design; this report cites their artefacts by path with counts (§2, §10) so a reader can re-run them. "Plausible, not file-provable" remains the honest label for the gates themselves. |
| F-18 Hand-rolled CFB parser on hostile input | **Named-carried** — the parser ships as vc68 left it; the named-error-line fallback bounds the honesty risk, nothing bounds the memory-safety risk of a hand parser on arbitrary third-party files. Fixture coverage remains LibreOffice-produced samples. |
| F-19 Report completeness/prose nits | **Fixed** — glossary + cited paths (§10); the census names both activities incl. the exported `.MainActivity` trampoline; all four briefing forms listed (G-4). |
| F-20 phone-core size off by one | **Fixed** — vc68's shipped figure was 17,899 B; every vc69 size in this report is taken from the census run on the frozen file (phone-core is now 18,376 B after T4). |

### Phone UI review of v15.3.1

| Item | Disposition |
|---|---|
| 6.1 Major — assistant door opens the retired face | **Fixed by T9** (§3): doors censused D1–D8, five re-pointed, rendering code deleted, trampoline kept with reason; fixture-proven from the shipped manifest + dex. Device observation = G-10. |
| 6.2 Major — Firebase wording | **Fixed by T5** (same defect as Goldfish F-3). |
| 3.1 Minor — work-panel Expand reaches full width | **Fixed by T9** — capped at the lawful docked width; fixture-pinned. |
| 1.1 Minor — White send circle in info blue | **Fixed by T9** — primary fill at the fill sites; token untouched (correct link uses). |
| 7.3 Stale texts | **Fixed by T3**; one item no track owned: NovaBriefing.kt's header still claims "NO weather fetch exists anywhere in this tree" — the behaviour is correct (live weather shipped in vc67), the header text is stale. **Named-carried** here so it is not lost; a one-line correction for the next build. |
| 6.3 Cosmetic — dead renderTabs() + stale pill header | Header **fixed by T9**; renderTabs() **left + named** (§3 T9: called-but-no-op, two fixtures pin its body — removal is a future cleanup with its fixture updates named up front). |
| Fisheye-watch (1) legacy-face doors censused from the file | Answered: T9's door census + Vc69LegacyFaceFixture against the frozen file. |
| Fisheye-watch (2) tunnel presence in the file | Answered: build.sh tunnel census + TunnelFixture census + grudge P5, all on the frozen file. |
| Fisheye-watch (3) honesty strings diffed vc68→vc69 | Answered: the only rendered honesty-string changes are the two NovaSettings2.kt Firebase lines (§3 T5) — "is available on the sign-in surface" (×2 in vc68) → the not-yet-proven wording (×2 in vc69); grep-verified zero remaining instances of the old claim in source and in the compiled class. |

### Ghidra/REA review of v15.3.1

| Finding | Disposition |
|---|---|
| F1 Tunnel absent (triple-proven from the binary) | Confirms Goldfish F-1; fixed by T1 (above). |
| F2 Island a complete compiled feature (429 functions) | Confirms Goldfish F-2; fixed by T2 (above). |
| F3 libproot.so unloadable (NEEDED deps absent) | **Fixed two ways** (§3 REA): proot removed by T6; the NEEDED-resolution gate now guards every shipped library, proven to fail on the v15.3.1 file and pass on this one. |
| F4 liblandlock-apply.so referenced by nothing | **Fixed** (§3 REA): removed, FATAL-guarded. |
| F5 EB surface = one gated class; dormancy real | Confirms the EB's DOWN honesty; vc69 keeps the gate and removes the carriers behind it (T6). |
| F6 libnova_llama.so exports its whole C++ surface | **Noted** (§3 REA): 8,659 exports vs 7 JNI doors; hardening item for a future build, recorded not silent. |
| F7 Two exported activities | **Answered by T9's census**: `.NovaMainActivity` is the launcher; `.MainActivity` is exported because the Workspace OAuth redirect must be — it now renders nothing (postbox or bounce, then finish). One exported activity more than the product would choose, with the reason named; retiring door 2 is the same not-trivially-safe fix T5 assessed. |

---

## 10. Carried items, glossary, cited evidence

**Carried items index (nothing vanishes silently):** F-12
(WebView/bridge/permission concentration), F-13's unbuilt
budget, F-15 (dual engines + bundle duplication), F-16's ADB/
terminal reachability, F-17's not-file-provable label, F-18
(CFB parser), the NovaBriefing.kt stale header, renderTabs()
cleanup, the Workspace scheme residuals (T5 §5), the signer
custody/rotation question (owner), and every device gate in §8.

**Glossary.** *Battery:* the full host fixture suite
(run-fixtures-parity.sh) run against the built file. *Fixture:*
one host-side checker in that suite. *Fence:* the rule that a
gate-expectation change is made pre-freeze only, with its reason
recorded. *Freeze:* the build of record — green battery, report
and staged file complete. *Grudge:* a past failure carried
forward as a named freeze gate. *CHECKED-PASS:* the grudge's
gate passed; nothing about device behaviour. *EB:* the
emergency builder. *CFB:* the Compound File Binary (legacy
Office) container format. *client_type 1 / 3:* Google's Android
/ web OAuth client kinds in google-services.json. *CONFIGURED:*
§6's word — config complete and resolved by shipped code, live
leg unproven. *A16:* the owner's Galaxy A16, the phone line's
acceptance device.

**Evidence cited, by path.** Freeze build/battery logs:
`~/workspace/nova-vc69/freeze2-build.log`,
`~/workspace/nova-vc69/freeze2-battery.log` (per-landing logs
`landT*-build.log` / `landT*-battery.log` beside them). Fence
record: `~/workspace/nova-vc69/FENCE-RECORD-VC69.md`. Whole-app
census: `~/workspace/nova-vc69/census-vc69.txt`. Track records:
`~/workspace/nova-vc69/tracks/T<n>/INTEGRATION.md` (T7's
machinery: GRUDGES-VC69.md at the lane root; census.py,
token-pricing.md, open-gates.md, fence-delta.md under
`tracks/T7/`). Findings of record:
`~/workspace/goals/nova-app-build/files/GOLDFISH-REVIEW-VC68.md`,
`UI-REVIEW-PHONE-V1531.md`, `GHIDRA-REA-V1531.md`. Staged file:
`~/workspace/Nova-v15.3.2.apk`.

**The two Blockers, answered in one line each.**
F-1 — the tunnel is BUILT: the WireGuard library, its VpnService,
and her vault-held keys are in the shipped file and gated there;
a live handshake waits only on the PC-side endpoint, named as
the paired gate G-9.
F-2 — the island and the Feed are REMOVED: code, assets, page,
and store, proven by a census fixture against the shipped file
at zero hits, with the Monitor pill asserted alive.
