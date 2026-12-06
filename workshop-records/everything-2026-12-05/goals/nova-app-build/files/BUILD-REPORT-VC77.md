# BUILD REPORT — vc77 / Nova v15.4.0 — Skills Marketplace & Blueprints

**Status: FROZEN (2026-11-18). The build is green, the
fixture battery of record stands at 2,643 PASS / 0 FAIL,
and the verified binary is staged at
`~/workspace/Nova-v15.4.0.apk` and re-verified from the
staged file. The one earlier red was a fixture premise
factually false against the shipped library; its one-line
gate-expectation correction landed ONLY under the parent's
named sign-off (2026-11-18, pre-freeze, recorded verbatim
in the Verification section below and in the fence), per
the gate-expectation fence. Freeze snapshot:
`step-step-7-frozen-signoff-20261118-163309`. Delivery
(upload) is the parent's job.**
**Base:** the frozen vc73 tree (v15.3.6), copied into
`~/workspace/nova-vc77/` — the frozen tree was never edited.
vc74/v15.3.7, vc75/v15.3.8 and vc76/v15.3.9 are separate builds
on the same base; nothing of theirs is merged here, and the
parent handles install order. Fence of record:
`~/workspace/nova-vc77/FENCE-RECORD-VC77.md`.

## What shipped (two things, per the charter)

**1. Blueprints (scheduled skills).** A skill whose SKILL.md
carries the blueprint block (`metadata.hermes.blueprint`:
schedule, deliver, prompt, no_agent — the Hermes form, verified
live) becomes a repeatable, shareable cron automation. Schedules:
5-field cron (Vixie dom/dow OR rule), `every <n><unit>`
intervals, ISO one-shots — computed by the shipped pure core.
A blueprint is only ever a **suggestion** when its skill is
activated; it runs on schedule only after the owner arms it;
dismissal latches. Scheduling is AlarmManager via the new
`NovaBlueprintReceiver` (the reminder receiver's proven pattern:
per-account partition, fail-closed, read-back-verified arming,
BOOT re-registration, missed runs surfaced — never dropped).
Honest limit: a fired blueprint is recorded and notified at
fire time; the skill's run happens when Nova is next awake,
from the due list in her knowledge. Alarms can land minutes
late under Doze/battery saving without the exact-alarm grant.

**Composition with vc76:** vc76 builds the general scheduler
separately on the same base. The two systems share no state
and neither requires the other; blueprints here are declared
inside their SKILL.md (so they travel with the skill) and fire
only from this build's receiver. Full statement: fence §3.

**2. Marketplace & sharing.** One tool (`skill_shelf`), in
chat and in her knowledge — **no new tab**:
- **The shelf of record** (owner catalogue 2026-11-18 08:29):
  87 skills, 33 bundled / 54 optional, six families, shipped
  as an in-app catalogue (browsing works offline). Fetch
  sources are coded only where verified live (exactly four:
  arxiv, hermes-agent, 1password, antigravity-cli — from the
  Hermes repo); every other card says its fetch source is not
  on record, and the hand-it-to-her route (SKILL.md URL)
  always works. github-pr-workflow carries its
  unresolved-placement flag — name verified, tree placement
  not confirmed; nothing was faked.
- **The in-app library** (owner orders 08:51 + 08:53): the
  full Hermes set ships inside the app — **185 skills
  (44 bundled + 141 optional)** at commit
  0922303631b7ee4ae9a1c3512eab8002da153888, layout mirroring
  the repo exactly, every file byte-identical to the zip of
  record (1,097 files MD5-checked in-lane, 0 differ). The 9
  catalogue names absent from the repo (honcho,
  github-pr-workflow, plan, blender, spotify,
  hugging-face-hub, kanban-orchestrator,
  webhook-subscriptions, airtable) were NOT invented — they
  stay shelf-only, noted in the fence. Loading is the Hermes
  mechanism, copied not designed: name+description index
  always on; the full SKILL.md loads when a job matches;
  related_skills link. Intake law governs running any of
  them.
- **Intake law everywhere**: a fetch only stages a skill; she
  reads it end to end and reports in plain words (card,
  anatomy verdict, instructions, blueprint warning) before
  activation on the owner's word. Every fetch/activation/
  arming/removal/share is journalled with its source.
- **Sharing**: any skill she holds (store, library, or her
  bundled set — learned skills included) exports as an
  installable folder zip in the anatomy of record, with size
  + SHA-256 reported.
- **Phone-side law**: the whole shelf is phone-side, no PC
  labelling, and nothing in this build routes control from a
  PC to the phone — she drives herself (owner orders 08:43 +
  08:49 EST, recorded in the fence).

## Verification

- Baseline: the inherited tree on vc77 badging compiled,
  packaged, signed and passed every build gate except the two
  designed dex markers for this build's new classes.
- Fixture battery (freeze run of record,
  `battery-vc77-signoff-rerun.log` in the lane): **2,643
  PASS / 0 FAIL**. Every suite is ALL PASS; the grudge gate
  passes (10/10 CHECKED-PASS or RETIRED). History, stated
  plainly: the held run stood at 2,642 PASS / 1 FAIL (the
  census red below), and finisher-2's first sign-off re-run
  also printed 2,642 PASS / 1 FAIL because it was launched
  from the lane root — LoginFixture resolves `project/src`
  from the working directory and fell back to a stale lane,
  so that red tested a file not in this build (the
  corrected census pin passed in that run). The battery was
  re-run in full from the tree root; that green run is the
  freeze battery of record. New suite Vc77ShelfFixture drives the shipped core
  and the shipped assets (real arxiv front matter, the
  canonical blueprint template, schedule math, anatomy,
  catalogue census 87/33/54, library census 185/44/141 with
  every SKILL.md parsing and name == folder, the 9 absent
  names pinned absent, shelf↔library consistency, the loading
  match) and stands at all-pass except this single pin:
  - **THE RED — CORRECTED UNDER PARENT SIGN-OFF —
    `vc77: no library skill carries a blueprint block at
    this commit` (count found: 1).** Root cause: the pin's
    premise is factually false. The shipped library's
    `live-dashboard` skill
    (`optional-skills/productivity/live-dashboard/SKILL.md`,
    byte-identical to the zip of record) carries a genuine
    `metadata.hermes.blueprint` block in its front matter
    (schedule `0 8 * * *` + prompt) — verified by reading the
    file and by the shipped parser, which the fixture itself
    uses. The product behaviour is correct by design: a
    library skill's blueprint becomes a suggestion only when
    the skill is activated, never armed silently. No root
    fix exists that is not worse: removing or editing the
    skill breaks the byte-identity of the 185 set (charter);
    blinding the parser breaks the product. The correction
    is a gate-expectation correction — pin the true census
    (exactly one blueprinted library skill: live-dashboard)
    — applied by finisher-2 as ONE line (pin text +
    `withBlueprint == 1`) ONLY after the parent's named
    sign-off, recorded verbatim here and in the fence:

    PARENT SIGN-OFF (2026-11-18, pre-freeze): "Gate-expectation correction APPROVED: Vc77ShelfFixture pin 'no library skill carries a blueprint block at this commit' (withBlueprint == 0) is factually false against the charter-mandated byte-exact Hermes library. Parent verified directly: tree/project/assets/optional-skills/productivity/live-dashboard/SKILL.md carries metadata.hermes.blueprint (schedule '0 8 * * *') at lines 13–15, MD5 21a4db45347be67e2b02ea8970d7d789, byte-identical to the same file inside the delivered zip of record (hermes-skills-all.zip, MD5 3fb6a9ad396fa392f86f6cc23de86571). The skill's own text confirms the designed behaviour — installing OFFERS the sweep as a suggestion, never arms silently. Correct the pin to the true census (exactly one blueprinted library skill: live-dashboard). This corrects a wrong expectation; it hides no product defect. The alternatives (editing the skill, blinding the parser) would break charter byte-identity and the product respectively."
  - One further red was fixed at the root during this run,
    no gate touched: the inherited Vc73TermuxFixture's
    source pins expected the Termux track's citation files
    (`workers/track2/manifest-additions.xml`, `API.md`) at
    the lane root; the vc77 lane copy lacked them. Both
    files were restored byte-identical from the vc73 lane
    root (MD5 `652ebcce5ff3ffefbdde8ef79714974a` /
    `87f11ff22e8a2ec5f4d8485c572bbed7`); the suite went
    112 PASS / 2 FAIL → **118 PASS / 0 FAIL**.
- Dex census (build.sh) covers the new tool's markers
  (NovaSkillShelf, NovaBlueprintReceiver) plus the carried
  surface; bridge census unchanged (no bridge methods added —
  the tool rides NovaBrains/NovaChat like every other tool).
- No Goldfish/fisheye panel (owner ban 2026-11-18). Signer
  unchanged (debug keystore of record).
- Build note: the d8 step runs in two capped-heap passes —
  the stock single pass was OOM-killed three times by the
  kernel while ~8 lanes shared this VM; same tool, flags and
  inputs, recorded in the fence. Compiles were queued one at
  a time in version order on the owner's 2026-11-18 10:56 EST
  order; this lane held and resumed on the parent's GO.

## The shipped file

**STAGED + FROZEN** — the verified binary, staged unchanged
and re-verified from the staged file:

- Path: `~/workspace/Nova-v15.4.0.apk` (staged from
  `~/workspace/nova-vc77/tree/build/Nova-parity-dev.apk`,
  same binary)
- Size: 50,371,930 bytes
- MD5: `c88e581f2b606f411529cf721c2b1158`
- SHA-256: `5d6a49515d1e67cbc1818ee467e271d2476f4c96f73f0b93d412bbfc64c3269c`
- Badging read from the staged binary: versionCode 77,
  versionName 15.4.0, minSdk 26, targetSdk 35
- Signer read from the staged binary (apksigner): debug
  certificate SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
  — UNCHANGED, the signer of record.
- Freeze snapshot:
  `step-step-7-frozen-signoff-20261118-163309` (registered
  in `~/workspace/nova-vc77/snapshots/REGISTER.txt`).
