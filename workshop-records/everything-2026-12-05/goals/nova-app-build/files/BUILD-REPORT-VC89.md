# BUILD REPORT — vc89 / Nova v15.5.2 — FROZEN GREEN

Owner order: "Build now" (2026-11-18 18:18 EST). Scope:
`~/workspace/nova-vc89/STEERING.md` — twelve active changes
(1–8, 10–13); Change 9 was withdrawn by the owner before the
build ("The logo is fine") and was not built. Full evidence:
`~/workspace/nova-vc89/FENCE-RECORD-VC89.md`.

## The build

- **APK: `~/workspace/Nova-v15.5.2.apk` — 50,771,399 bytes,
  MD5 `47d5c041e9ddd32b4e138df4c9a823a8`, SHA-256
  `a393bb8618ee05ab9055676c56bf0d887b00767a1a071f25f12e82742c204f2e`.**
- versionCode **89**, versionName **15.5.2**, targetSdk 35,
  signer = the lineage debug certificate (SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`),
  unchanged from every prior build.
- **Battery of record: ALL PASS — 4,512 PASS / 0 FAIL, 61
  recorded suites all ok (incl. all eight new vc89 suites),
  grudge gate PASS (all 11 CHECKED-PASS or RETIRED).**
- Build gates: bridge census 132/132 missing none; the new
  standing NEGATIVE census check (Change 2) finds zero
  privileged-shell traces; NEEDED census PASS; hollow-jar
  guard PASS.
- Hidden-code sweep re-run over tree + frozen APK: **CLEAN**
  (zero NovaShellPriv/Shizuku/self-ADB traces, zero
  credential-shaped literals, zero telemetry endpoints).

## What changed (his 2026-11-18 device reports on v15.5.1)

1. **Local-brain guardrail** — the local brain's job is read,
   write, summarize; documents of any type are read (long ones
   in parts + summarized, never refused); her own files are
   read first, ahead of memory and chat; drive asks (install,
   build, set up) are caught by a pure `driveClass` gate inside
   `engineAnswer()` so the engine never starts on them — on
   every local brain, phone and PC legs alike.
2. **Privileged shell removed at the root** — NovaShellPriv,
   the self-host ADB leg and the Shizuku leg are deleted
   (classes, doors, provider, five jars); the bridge census
   gains a standing negative check that fails any future build
   carrying the subsystem (proven live: it fails the shipped
   v15.5.1 APK, passes this one).
3. **Complete model catalogue** — bundled catalogues
   regenerated with provenance: OpenRouter 480 (fresh fetch,
   verbatim prices), Gemini 50, OpenAI 12, Claude 8, and the
   picker's first-ever local list (exactly the 12 locals of
   record). Provider account states (quota-dead, out of
   credit, key rejected) are badged in plain words; the
   static floor stands when live probes fail.
4. **Panel tab glow fixed at the root** — the remembered tab
   is now recorded at every tab landing, not only at
   panel-open (the vc88 fix's missing half).
5. **Thinking fade leaves nothing** — the live feed now
   follows the turn's real liveness (`live = turnLive`); the
   leftover "Thinking" bar under settled messages is gone at
   the root.
6. **Steps on every model, every conversation** — plain cloud
   chat turns, local-brain turns and fallback turns previously
   landed with EMPTY step lists; real-action steps are now
   emitted at the real points (dispatch, pick, self-consult,
   engine run, queue) and settled before the reply. Tool turns
   already had steps and are unchanged; cron turns ride the
   same path.
7. **Chat stays at the bottom** — the scroll restore now only
   trusts scroll positions sampled from laid-out views; a
   following render with no truthful position falls back to
   the bottom instead of restoring 0 (the send-throws-to-top
   defect). The logo was never the cause and is untouched.
8. **Picker: switch provider + choose your models** — All /
   Gemini / OpenRouter / OpenAI / Claude / Local chips switch
   in place at the chat bar; Pin/Hide curation persists
   (pinned models gather under "Your models" and stay in
   their provider group; hidden ones vanish from groups but
   surface in search with an Unhide pill).
9. — withdrawn, no change (the floating logo stays as it was).
10. **Briefs and relays speak plain** — raw machinery strings
    (the "(NOT_INSTALLED)" brief line and its family) are gone
    at the producers AND translated for legacy journal records
    by a pinned plain-words seam; call-failure records, the
    Google refresh line and relay package-name fallbacks
    rewritten the same way.
11. **The local brain reads her personality** — the local
    system prompt is now the personality of record, whole and
    FIRST, then the active tone line, the local scope and the
    reaction prompt. The personality text itself is unchanged.
12. **Generic talk taken out** — a tight NovaVoiceCheck seam
    strips pure-filler openers ("That is great news!", "I'd be
    happy to help…", "as an AI…") from local and cloud
    answers; a census over all her canned text found zero
    hits, so nothing canned needed rewriting.
13. **His logo on her notifications** — all seven notification
    sites now carry his mark (a white vector silhouette as the
    small icon, the real logo as the large icon) instead of
    Android's generic (i).

## Honest notes

- Two build runs were killed mid-flight by VM cell recycles
  (infrastructure, not code); the build of record is run 6.
- Three gate-expectation corrections were made PRE-freeze,
  each with its reason recorded in the fence (census
  retirement for the removed shell doors; the notify-icon
  fixture re-pinned to the tree's by-name resource form after
  build run 1 proved the pipeline has no app R class; the
  steps fixture's title re-pinned off the vc61 banned
  literal). No check was weakened; the census change is
  strictly stronger (a negative check now guards the removal).
- Named limits carried: the Lfm3Runner specialist leg uses
  the default persona mode (engineAnswer uses his stored
  mode); NovaVoiceCheck does not cover PC surface text,
  notification relays or spoken call lines; all vc88 carried
  limits stand. Device proofs owed on his A16: panel glow in
  real use, thread staying at the bottom across a full cycle,
  steps on plain/local turns, the logo in the shade.
