# BUILD REPORT — Nova v15.3.4 (vc71)

**Identity (staged file, re-verified after freeze):**
`~/workspace/Nova-v15.3.4.apk` — 52,635,757 B · MD5
`b90d44011f2eacba912fea5e3641efc9` · sha256
`1ab3703508d586181586ac0572eef1af01e0a12aa597ec1e380235a2252a80fb`
· com.nova.agent, versionCode 71 / versionName 15.3.4 ·
signer SHA-256
`0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
(the lineage cert — a debug cert, CN=Android Debug, named
plainly; unchanged, so it updates over v15.3.3 in place).

**Battery:** floor re-verified on the pristine copy first
(baseline: ALL PASS, RC=0, grudges 9/9). Freeze run on the
version-rolled tree: **FIXTURES: ALL PASS, BATTERY-RC=0** —
3,637 raw PASS lines / 0 FAIL (count method: lines beginning
"PASS" in `freeze-battery.log`; battery-2 on the un-rolled
tree read 3,519 by the same method, +118 = the stale-text
succession's one new banned string over the scanned assets,
see the fence record F-R2). All **9 grudges CHECKED-PASS**.
Needed census re-run on the staged file: PASS (11 shipped
libraries, every DT_NEEDED resolves).

## §0 — Recovery accounting (read this first)

The vc71 coordinator ended silently — no report, no fence,
no staged APK. A finisher recovered the build from the lane.
What the first coordinator HAD done, from lane evidence:
the GLASS design of record + per-surface censuses
(`tracks/GLASS/`), the EB-G1-FIX diagnosis + fix design +
host simulation harness (`tracks/EB-G1-FIX/`), both tracks'
sources and fixtures landed in the tree, the floor baseline,
and two batteries (battery-1: 24 reds against the landing —
all flat-form expectations or landing-completion items,
none carried; battery-2: ALL PASS on the then-current
tree). What it had NOT done: the version roll (the tree
still stamped 70 / 15.3.3; the "Vc71" stale-text fixture was
a renamed copy of vc70's, asserting the old stamps), the
freeze build + battery, the staged-file census, staging,
and any record. The finisher executed the roll (fence F-R1
/F-R2), the freeze build, the freeze battery, staging and
identity verification, and wrote the records.

## Per-track ledger

- **TRACK 1 — GLASS: LANDED.** The owner-adopted glassy
  finish (adoption 2026-11-17 15:51 EST) is on every
  surface, per the design of record in
  `tracks/GLASS/NOTES.md` and the censuses in
  `tracks/GLASS/census-*.md`: glossy gradient fills (Hi stop
  → base) + rim + sheen, carried by the NovaUi glass
  builders (glassCard / glassPanel / glassInput /
  glassPrimary / glassSecondary / glassDanger / glassCircle
  family), tokenised in NovaTheme (bgHi / cardHi / inputHi /
  primaryHi / panelHi / rim + the stay-dark Monitor and
  terminal constants). OPACITY HELD AS LAW:
  Vc71GlassFixture ALL PASS, including G2 (no NovaTheme
  token outside the named effect set is translucent) and G3
  (Color.argb survives ONLY at the named non-fill sites —
  theme effects, logo halo/glow, scrims; the translucent
  glassFill/glassStroke/mon* fills and pillGlassFill are
  retired and asserted absent), G5 (worst-stop contrast
  ≥4.5 for every asserted pair, both themes), G4 (the send
  disc wears the preview's mic glass with its proper ink —
  the hardcoded-white defect family closed; the composer
  card is glassInput, paint only, geometry untouched — the
  chat-bar grudge P2 stands CHECKED-PASS). Chat rows stay
  plain text: the shipped face has no bubble surface, and
  paint-only forbids inventing one (the preview's bubbles
  have no counterpart; the one primary chat chip — the
  reaction badge — wears glassPrimary with corrected ink).
  NAMED NON-LANDING, from the track's own notes: the
  recipe's soft-shadow leg has no carrier in this codebase's
  idiom (elevation is zeroed by the flat-face law) and is
  NOT faked with a new mechanism — rim + sheen carry the
  depth, exactly as the vc61 material note recorded.
- **TRACK 2 — PANEL FOLD-IN: NOT LANDED — opens vc72.**
  The condition was the review file
  `GOLDFISH-REVIEW-VC69.md`; at freeze it does not exist.
  The re-seated panel has written all ten persona verdicts
  (`~/workspace/nova-vc69-panel/personas/`) but not its
  synthesis, and personas without the synthesis are not the
  review of record — nothing was folded and nothing was
  invented. The CURRENT STATE page in this build names the
  fold-in as standing open.
- **TRACK 3 — SWEEP RESIDUE: as chartered.** AD-16 and H-5
  are the owner's calls and are untouched. F-2 (files-pill
  snap) was not taken: the chat-bar invariant outranks it
  (grudge P2 CHECKED-PASS).
- **EB-G1-FIX: LANDED — "ready to prove" again.** The
  diagnosis (track notes, proot 5.1.0 source read in full):
  the v15.3.3 device error is proot's which() failing on the
  guest-coordinate resolution of the identity-bound host
  path — the binding canonicalization depends on placeholder
  / glue machinery that evidently fails on the A16; the
  error's "$PATH=(null)" is a constant of that message and
  carries no information (the vc66-era reading is refuted
  and corrected in the source comment). The fix, layered:
  F1 provisioning pre-creates the identity bind's guest
  chain as real directories inside the rootfs (bridge
  wiring: ebExecStart); F2 the toolchain is ALSO bound at
  the short guest path /nova-tc and a toolchain payload is
  executed by its /nova-tc guest path, with the proot PATH
  pinned guest-first (NovaEbExec.prootArgv / prootEnv);
  F3 a failed exec journals its FULL stderr before the
  error tail is composed, and classifyFailure names this
  failure shape in plain words; F4 the EB page headline is
  ONE plain line (step + cause in the owner's words) with
  the full diagnostic behind a details disclosure.
  Vc71EbFixture ALL PASS, including the regression pin on
  the EXACT A16 error string and the rule that no proot argv
  may carry a bare host-coordinate toolchain program path
  again. Host simulation (the lane's simulate-proot.sh,
  Debian proot, exact device coordinates, pinned rootfs):
  post-fix argv runs end-to-end (EXIT=0) with the guest
  chain pre-created AND with it absent — the guest-coordinate
  exec is what is now tested, closing the structural
  blindness of the vc68 host analogue. **Verdict language
  held: the emergency builder stays DOWN until the owner's
  A16 warm build passes (gate G-1). This build is ready to
  prove, never proven.**

## Open gates / the owner's device steps

- **G-1 — EB re-test (the headline):** install v15.3.4 →
  open Nova → Settings → **Emergency builder**. Readiness
  reads as lines (JDK / Gradle / Android platform / D8
  converter / APK signer / Signing key / Warm build /
  Sample app). Tap **Prepare the toolchain** if provisioning
  hasn't run (it resumes on its own if interrupted). Then
  tap **Build the sample app**. PASS = the Warm build and
  Sample app lines flip to "ready" and the outcome names
  success; then **Install the sample app** hands it to
  Android's installer (his tap). Any failure now headlines
  in ONE plain line naming the step and cause, with the
  full diagnostic behind the page's details disclosure —
  that headline plus the details text is the report to send
  back.
- **Glass eyeball:** the adopted finish on the real face,
  both themes (Midnight + White), panels open and closed.
- **Sign-in gate eyeball:** the gate ships theme-following
  (vc70); the owner's stay-dark answer is still his to give.
- **Carried gates, unchanged:** G-2 Google sign-in
  end-to-end; G-9 tunnel handshake (PC FIX3 installed +
  fresh pairing; both ends now carry the tunnel keys);
  the layout sweep §9 device checks; vc69's remaining
  open gates as listed in its report.

## Process note

Several tool outputs during this recovery were flagged by
the runtime's injection check. They were used as state
evidence only (lane logs, diffs, file contents); no
instruction was taken from any of them. Every action in
this freeze follows the build charter and the phone line's
own recorded procedures (the vc70 fence's version-roll
precedent included).
