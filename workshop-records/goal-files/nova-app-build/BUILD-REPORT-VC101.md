# BUILD REPORT — vc101 / Nova v15.5.14 — the Nova router

Date: 2026-11-19 · Lane: `~/workspace/nova-vc101/` · Fence record:
`~/workspace/nova-vc101/FENCE-RECORD-VC101.md`
Base: the vc100 frozen tree. Status: **FROZEN GREEN — DEVICE PROOF PENDING.**

## What this build is

Nova gains a router, called **Nova**, behind one OpenRouter door: one stored
key, one entry on her provider list, four seats chosen by the kind of work —
the owner's routing table of record (2026-11-19, final form 15:44 EST):

- **Planning → MiMo-V2.6-Flash** (`xiaomi/mimo-v2.6-flash`) — the deciding
  call's opening round.
- **Coding, debugging, tool calling → Muse Ember** (`meta/muse-ember`) —
  the working seat; unnamed work falls to it too, including worker calls, the
  answering pass, and the background synthesisers.
- **Phone automation → GPT-6 Sol** (`openai/gpt-6-sol`) — turns carrying a
  phone batch.
- **Call / voice talk back → Muse Spark 1.3, standard tier**
  (`meta/muse-spark-1.3`) — dictation-originated and spoken turns, spoken
  through her own on-device speech engine.

The standard tier was chosen over the Contributor tier with the terms in front
of the owner: the Contributor id is paid for with training rights over prompts
and completions, and Nova's context carries her memory of him. The Contributor
id is barred from the build; a fixture pin proves its absence.

## The rules the router keeps

- **Fallback is her local model.** A failed router call returns one exact
  error naming the seat and the provider's error; her existing turn-error path
  falls back to her local model and says so. No seat ever substitutes for
  another seat; no other cloud provider is tried behind the router — the
  router legs bypass the generic provider chain that silently appends every
  keyed provider.
- **No key, plain refusal.** With no router key stored, picking Nova refuses
  plainly in the picker and dispatches nothing; one predicate
  (`routerCanRun()`) is read by both the picker and the dispatch, so the two
  can never disagree.
- **No silent seat-swapping, ever.** The seat is chosen by the kind of work
  only, by a pure classification seam the fixture pins case by case.
- **Distinct from the peer provider.** OpenRouter already existed on her list
  as a peer provider with its own key slot and model field; the router is a
  separate entry over the same upstream, with its own vault slot, and the two
  are never conflated. OpenRouter is the models' source — the router is Nova.

## How it was built

The lane opened with inspection, per the charter: her real brain-call
architecture was mapped from the source first (one dispatch object, four
doors, the deciding call as the single dispatch point for coding/debugging/
tool calling, phone batches authored by the deciding call, no separable voice
path, the existing local fallback hand-off), and the seats were wired at the
decision points that inspection named. Voice scope is honest: Nova has no call
surface (removed in vc90), so the voice seat attaches to dictation-originated
and spoken turns — flagged where dictation arms the composer and where the
speak tool fires — and no call surface was invented.

Documents law, in-build: a new component document `router.md` (the shipped set
is now 31 documents), the index and doc map updated, `models-and-picker.md`
amended, the `updates.md` v15.5.14 section written, and the capabilities
master gained the §1 router row. The master's §8 vault row was also corrected
from a stale 23 slots to the true 14 (the 23 dated from before vc94 removed
the ten connector slots; this build adds exactly one slot) — the drift is
named in the row itself.

## Verification

- **Battery of record: 6,077 PASS / 0 FAIL across 105 recorded suites**,
  including the new `vc101-router-check` (35/35: every routing case pinned
  individually, the Contributor negative pin, the no-key refusal for all four
  kinds) and the documentation validation gate, green on the source and inside
  the APK (0 hits, coordinator re-verified in the shipped file).
- Battery-1 ran 6,074/3; the three failures were pins written before this
  build colliding with the chartered changes (a census that gained the
  router's stop-predicate declaration, a region window the dictation-marker
  block outgrew, a picker census that gained the Nova group). Each was
  corrected pre-freeze with the reason recorded in the fixture and in the
  fence, each correction proven by a live mutation control — the corrected
  gate still fails when the behaviour it proves is removed. No production file
  was edited to satisfy a gate.
- **Frozen file, verified from the binary:** `~/workspace/Nova-v15.5.14.apk` —
  44,095,038 B; MD5 `375f1b6f12b767497da11125f415bf6f`; SHA-256
  `5034702350f5858e6c1609f0000355c28e738ef8c728ab4aa23a6056bd99ee54`;
  com.nova.agent, versionCode 101 / versionName 15.5.14, minSdk 26,
  targetSdk 35; lineage signer (certificate SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`);
  `extractNativeLibs="false"`; 31 documents inside, `router.md` among them.

## What is not proven

**DEVICE PROOF PENDING** — nothing in this build has run on the owner's
phone. The proof owed: a real OpenRouter key stored in the router's slot, the
router picked, and one live call in each of the four seats (a planning turn, a
coding/tool turn, a phone-automation turn, a dictated/spoken turn), plus the
no-key refusal seen once with the slot empty and a forced router failure seen
falling back to the local model with the failure named.

Nova AI inherits the router at her next build; she is untouched by this one.
This frozen tree is the chartered base for vc102.
