# BUILD REPORT — vc96 / Nova v15.5.9 — the device-verdict fix build

Built and frozen 2026-11-19. Base: the frozen v15.5.7 source. Charter: ~/workspace/nova-vc96/STEERING.md.
Full record: ~/workspace/nova-vc96/FENCE-RECORD-VC96.md.

## The file

- ~/workspace/Nova-v15.5.9.apk — 43,963,471 B
- MD5 fff0741497b1f7724edf67a8162cb0aa · SHA-256 670015b69525aad9666df29d514818b1b52d7e1963fd90022350d854998437da
- com.nova.agent · versionCode 96 · versionName 15.5.9 · minSdk 26 · targetSdk 35
- Lineage signer (SHA-256 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6) — installs over v15.5.7, data preserved.
- Battery of record: **92 suites, 5,097 PASS / 0 FAIL**, grudge gate green, bridge + NEEDED censuses PASS.
- Not uploaded by the coordinator lane — the parent verifies from the binary and delivers.

**Nothing in this build is claimed proven on a device. His phone is the only proof; device proof is pending for every item.**

## What it fixes — the owner's four device verdicts on v15.5.7

**A — messages stay at the bottom.** Root cause: her finished message grows in place for up to 5 s with no render to follow, vc94's settle pin (two equal heights, 12 passes) died on the first pause in that growth, and the dock's height animation shrank the view unpinned. Fix: following is a standing state — the thread re-pins on ANY height change while he is at the bottom; no cap, no settle window; a scrolled-up reader is never yanked. Proven by Vc96ScrollFixture (22 checks) modelling the device timeline, with vc94's predicate re-run as a negative control.

**B — the tab glow follows.** Root cause: the dock only shows while the live screen is Chat, and the panel derived its tab from that live screen — the comparison vc93 added could only ever compare "chat" to "chat". Fix: the panel takes its selected tab from the remembered tab alone (new seam NovaPanelLogic.selectedTab); landing on Chat no longer overwrites it. Proven by Vc96PanelGlowFixture (30 checks) whose Mirror computes dock visibility from the screen — the invariant the vc93 fixture lacked.

**C — self-heal: the verdict is YES.** v15.5.7 could still restore over a healthy divergent file, two ways: the startup management pass restored unconditionally when a file parsed and carried data but failed only the settings leg of the health test (the background pass had the guard; the management pass did not), and a pass reading the store mid-write by one of the three non-atomic sister-process writers saw torn bytes and restored over a file whose settled state was healthy. The screenshot's report wording is fully composable from v15.5.7, including a case that names a restore when a rewrite was taken; the defect ledger also reset on every watcher start, re-posting standing defects. vc94's "never restored over" claim holds only for files passing the FULL health test — the capabilities master (rows 189/191) is restated to say so. Fix: one shared restore-warranted predicate for both passes; settings-only failures get a settings-only repair, named as such; an unparseable file must read unparseable twice, settled, before any restore; the management pass reports the repair it actually did (restore / rewrite-from-memory / settings repair / deferred); the ledger resets once per process. Proven by Vc96SelfHealFixture (7 cases incl. the staged reproduction: the marker entry survives byte-for-byte and no restore is claimed).

**D — the Search pill reads "Search".** Root cause: pill and label both sized by leftover width against 220 dp of overhead; at the shipped dock width (271 dp fitted on his phone) the label's share fell below the word's width and it wrapped letter by letter — and the label had no single-line guard. Fix: the label sizes to content on one line with the ellipsis guard the tab rows already carry; 20 dp of dead inset reclaimed (overhead 220→200 dp); the pill keeps its designed stretch (a recorded deviation from the root-cause report's wrap-content proposal, for design preservation); the dock's "Chats" caption got the same guard. At font scale 1.5 the label ellipsizes rather than stacking. Proven by Vc96PanelLayoutFixture (36 checks) across dock widths and font scales, with a falsifiability leg.

## Adopted the same day (owner, 2026-11-19)

**E — NovaLog.** From the external review (323 empty catches; 53 in NovaBridge.java): the new NovaLog helper, and the catches that matter converted — NovaBridge.java 38 sites, NovaMainActivity.kt 7, NovaAutoRun.kt 4 (network, file, permission, database paths). Routine cleanup stays silent with its why. Applied from the external patch of record; its build.sh release-signing hunk was NOT applied (the public release is deleted entire — no release machinery). The review's sharper suspect — a swallowed exception behind defects A/B — was hunted directly and **ruled out**: the scroll and panel render paths contain no try/catch at all in v15.5.7. NovaLog's component document (assets/docs/logging.md) was created in this build.

**F — extractNativeLibs="false".** Set in the manifest and verified in the shipped binary. Her three libraries have always shipped STORED and page-aligned; Vc96NativeLibsFixture proves that shape against the shipped APK (conscrypt web path + both local-model paths). No release key or store material was created; build.sh reads its keystore from the environment with the lineage values as defaults — the shipped certificate is unchanged. build.sh is also path-portable now (tree located from its own path; toolchain via NOVA_TOOLCHAIN).

## Documents

updates.md (vc96 section, items 1–6, correcting vc94's item-8 claim inline), self-healing-and-recovery.md (the Defect C verdict + fix), logging.md (new), index.md, and the capabilities master (scroll/glow/Search rows; rows 189/191 restated) — all updated in this build. Every gate-expectation correction is listed with its reason in the fence; all were pre-freeze. Two fixture flakes found during the battery were staging races against the store's own save thread and were fixed in the staging, expectations untouched — the fence tells the whole battery history, batteries 1–5.

## Device proof owed (his phone)

Long reply holds the bottom · glow follows every tab · no restore-style heal report over healthy data · "Search" on one line · first local-model run and a web fetch (Change F loads). Until then: code-level root causes, fixture-proven — not device-proven.
