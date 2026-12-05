# BUILD REPORT — vc94 / Nova v15.5.7

**FROZEN GREEN and ready to deliver.** The coordinator's run ended
mid-build; this build was recovered from the workspace by the finisher
(report-to-disk rule) and finished against the full charter — Defects
1–4 and Orders 5–15, including the three orders that landed after the
original fence was written (13 logo, 14 voices, 15 Feeds) and the
Defect 1 correction inside Order 13.

## The file

- `~/workspace/Nova-v15.5.7.apk` — 43,963,403 bytes
- MD5 `5a06ed69ea1f9cc067bd104ca2a7a10e`
- SHA-256 `cd2d1f501a6f02b287a0c7dd12b1ab4b179deb2720ade8c54ebf70a0a1d663ad`
- Package `com.nova.agent`, versionCode **94**, versionName **15.5.7**,
  minSdk 26, targetSdk 35 (read from the file with aapt2)
- Signer: the lineage debug certificate, SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` —
  installs over v15.5.6 with his data preserved.

## The battery

Full fixture battery against the shipped classes: **87 suites, 87 ok,
0 failed — 4,936 checks PASS, 0 FAIL** ("FIXTURES: ALL PASS", exit 0).
Bridge-method census PASS on the final binary. Every gate correction
made along the way is recorded with its reason in
`~/workspace/nova-vc94/FENCE-RECORD-VC94.md` (29 items, all pre-freeze;
the census correction for the seven removed-connector methods carries
the parent's named sign-off per the gate-expectation fence). No gate was
edited to turn a red green.

## What shipped, item by item

- **Defect 1 — the floating logo (FIXED as corrected by Order 13).**
  The 550×550 box is gone. The mark is the new logo's emblem with the
  background removed, its box exactly the emblem, at **reference-avatar
  size (40dp)**, placed **high at the top** of the thread — the
  pulled-up preview he approved "Perfect" (08:15 EST) is the reference
  of record. Messages flow underneath it, as he ordered; the thread
  layout was NOT inset (an interim reserve built before his correction
  was removed pre-freeze). Her self-watch exempts the correctly sized
  mark by name and still faults every other overlay.
- **Defect 2 — self-watch flood (FIXED).** One defect now posts once
  when it appears and once when it clears, silent while unchanged —
  aggregated per defect, for every fault kind.
- **Defect 3 — the counted-not-real crash loop + MANIFEST_MISMATCH
  (FIXED).** Three root fixes: her own writes now update the checksum
  manifest at write time (her saves can no longer trip the alarm); the
  crash-loop verdict counts **recorded crashes only** — marker-only
  unclean exits (install force-stops, OS kills) journal and can never
  arm anything; and a store file that diverges from the manifest but is
  healthy on disk is **re-baselined, never restored over**.
  **Against his 08:41 EST report (v15.5.6 kicking him out on open and
  mid-use), verified from the shipped code:** this build starts clean
  on a state damaged by a morning of repeated restores — the healthy
  file is re-baselined instead of triggering another restore loop —
  and no recovery action can throw him out mid-use on counted
  evidence: rollback arms only on recorded crashes or genuine
  integrity failure, the heal machinery has no process-restart path,
  and both heal passes run at startup, before the face builds. (The
  Samsung Device Care "crashing frequently" flag from 08:33 is the
  same false count on the OS side; this fix is what stops it
  recurring.)
- **Defect 4 — "Give all my models" (FIXED).** One classification,
  driven by the key check itself: his Gemini key's 65 models all list,
  the 50 chat-capable ones count as chat in both the probe line and
  the picker (no more 50-vs-28), and OpenRouter's 480 are all
  reachable — the old shared 200-row cap is now a first window with a
  "Show all — N more" row that expands in place.
- **Order 5 — local-brain personality document (DONE).** The local
  models now speak from a compact distilled document (1,184 chars)
  shipped in her documents; the real personality text is
  byte-identical (hash-pinned in the battery).
- **Order 6 — no separator lines between steps (DONE).** The hairline
  under every step row is removed; the steps LAW form otherwise stands.
- **Order 7 — scroll pinned to the bottom (DONE).** Every landing —
  her finished message, a step block, his send — ends on the newest
  message, re-pinned until the content settles; a deliberate scroll-up
  is never yanked.
- **Order 8 — panel Share button out (DONE).** The left panel's Share
  row is deleted; the side-chat long-press menu is Rename · Clear
  messages · Compact · Delete. Chat-header Share and per-message Share
  stand. (Whether he also wants the Open menu's Share out was asked by
  card at 07:49 and never answered — not widened.)
- **Order 9 — her page (DONE).** The Memory card is off her page
  (memory lives in Settings › Memory, hand controls untouched); the
  SOUL card shows the documented soul, read-only, no edit option.
- **Order 10 — panel adjustable handles out (DONE).** The drag handle
  is deleted entire; the panel keeps its set size and slide/dismiss.
- **Order 11 — Branch (DONE as corrected).** Branch stays where it
  already lived — the chat's top-right Open menu — and now carries
  **only the last message** into the new "(branch)" chat.
- **Order 12 — all connectors out except AgentMail (DONE).** The whole
  connector world is removed root-and-branch: doors, pages, tools,
  vault slots, 119 connector documents, the google-workspace skill
  (library 131 → 130). Settings › Connectors carries exactly one tile
  — AgentMail — reading the same state as everywhere else. Brain keys
  and the Wallet doors were never connectors and stand.
- **Order 13 — new logo of record (DONE).** His new artwork with the
  **background removed** (emblem + wordmark on transparency, glow
  preserved) on every surface: floating mark, her page, login,
  account tiles, notifications, and regenerated launcher icons at all
  densities. His original upload is untouched as the record.
- **Order 14 — Voices list (DONE).** Settings › Voice and Avatar now
  lists every voice her on-device speech engine can actually speak —
  tap a voice to hear it and make it hers; "Phone default" clears the
  pick. The pick is stored and used every time she speaks. Honest
  limit, stated in her voice document: these are the device's own
  voices — Meta's hosted voices are not reachable from the phone, and
  none are faked.
- **Order 15 — Feeds in the Feed card form of record (DONE).** Every story is a
  card now: source + relative time ("1 hr"), the headline whole and
  unwrapped (the mid-word clipping is gone), the story's own image
  where the source provides one, a summary (the curation brain's when
  it wrote one), thumbs up/down that are recorded and fed into the
  next curation, and Discuss, which opens a chat about the story.

## Documents (his law — updated in the same build)

updates.md carries all fifteen items (item 1 corrected to the Order-13
form); connectors.md rewritten to the AgentMail-only truth and the 119
removed connector documents deleted with their components; voice.md
gained the voices-list section; **feeds.md created** as the Feeds
component document; the picker's component document
(models-and-picker.md) stands from Defect 4; the her-page wording in
index.md, documents-home.md and help-and-support.md corrected per
Order 9; the AAA engineering standard inside her documents is his full
verbatim text (MD5-verified); the capabilities master
(`NOVA-CAPABILITIES-MASTER.md`) is flipped to the shipped truth for the
Feeds, Branch, panel, logo, voice-choice, manifest, crash-detection and
connectors rows.

## Device proofs still owed (his phone is the final gate)

Fixtures prove the seams; these need his handset after install:

1. **Defect 3:** install over the damaged v15.5.6 state — clean start,
   no MANIFEST_MISMATCH, no rollback, no kick-outs in ordinary use;
   AgentMail setup intact (it was rolled back once this morning).
2. **Defect 1 / Order 13:** scroll the thread — avatar-size mark high
   at the top, messages flowing underneath, no self-watch logo faults;
   the new logo on her page, login and the launcher.
3. **Defect 2:** no repeated defect posts in chat during ordinary use.
4. **Defect 4:** picker on his keys — Gemini shows all 65 (50 for
   chat), OpenRouter's 480 reachable via Show all.
5. **Order 7:** send while scrolled up — the thread lands on the new
   message at the bottom.
6. **Order 14:** the voices list shows his A16's real voices; tapping
   one previews it and her next spoken line uses it.
7. **Order 15:** Feeds cards render with images, thumbs respond, and
   Discuss opens a seeded chat.
8. Carried from vc93: the tab glow following the selected tab
   on-device.

## Not uploaded by the finisher

The parent verifies from the binary and delivers under the owner's
standing full delivery approval. Full record:
`~/workspace/nova-vc94/FENCE-RECORD-VC94.md`; snapshots step-0 through
step-12 in `~/workspace/nova-vc94/snapshots/REGISTER.txt` (step-12 =
the frozen tree).
