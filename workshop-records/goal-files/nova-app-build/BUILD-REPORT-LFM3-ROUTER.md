# BUILD REPORT — vc64 / Nova v15.2.7: the LFM3 family + on-device router (Qwen-first)

**Charter:** owner orders 2026-11-16 19:03–19:05 EST (add ALL of the LFM3 family
behind a router), as amended 19:45 EST (QWEN-FIRST: "On the brain make qwen do
everything that lfm3 can do"). Spec of record: `LFM3-ROUTER-SPEC.md`.
**Landing:** the parallel UI build froze first (vc63 / v15.2.6, 21:40 EST) and
took that number per the landing protocol; this build is **vc64 / v15.2.7**,
folded onto the UI build's frozen tree and re-gated there before freezing.
**Record of record:** `~/workspace/nova-lfm3-router-build/FENCE-RECORD-LFM3-ROUTER.md`
(lane), `~/workspace/nova-vc64-fold/work/track-fold.md` (fold). Worker track
files in the lane's `work/track-*.md`.

## Freeze artifact

- **File:** `~/workspace/nova-vc64-fold/build/Nova-v15.2.7.apk`
- **Size:** 48,597,112 B · **MD5:** `92523157c66342439fb8889d351d9bd5` ·
  **SHA-256:** `34d4c03ab9e92d69dabc87b83ffe6f6c71070236030ac589aa9116bd041a7bef`
- **Package:** com.nova.agent, versionCode 64, versionName 15.2.7.
- **Signer:** lineage cert SHA-256
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` — the same
  signer as vc62 and vc63; installs over both.
- **Freeze gates (folded tree):** build GREEN (`logs/build-fold.log`; bridge
  census **PASS 161/161**, dex census PASS, self-knowledge bundle hash ==
  manifest); full battery **1,676 PASS / 0 FAIL** (`logs/battery-fold.log`) ==
  UI freeze battery 1,453 + Lfm3Fixture 223. No gate was edited to reach green;
  the single pre-freeze gate-expectation correction in this build is the
  D1-flag item in §7, signed in the fence record.

## Per-item verdicts

### S1 — Pinned-manifest provisioning: DONE
The proven ladder harness (background, resume, SHA-256 verify-or-delete,
journalled, zero user steps) now carries three families. A member is READY
only when **all** its files verify at pinned size. Provisioning order
(`NovaFallback.provisionRouterMembers`): ladder plan → Qwen core by measured
RAM band → Qwen optional cargo → LFM3 challengers on the remaining budget.
Storage guard sheds in reverse: LFM3 challengers (d1-Omni first) → Qwen
optional → Qwen core. Bands come from the measured device read (never a device
name); unread RAM provisions nothing on a guess. **Named inheritance:** the
current line has no Wi-Fi/metered guard and no cancel for model downloads;
the new families inherit exactly that (disclosed, not introduced here).

### The LFM3 family (challengers on every route — see route table)
Pins: `~/workspace/nova-fallback-brain-build/PINNED-LFM3-MANIFEST.json`
(family total 8,540,555,104 B; core four 5,065,548,352 B).

| Member | File(s) | Bytes | SHA-256 | Verdict |
|---|---|---|---|---|
| LFM3-1.7B (text) | `LFM3-1.7B-Q4_K_M.gguf` | 1,099,627,808 | `3793e1e6e2266919…c93c4` | Provisioned; host text answer verified; challenger, audition PENDING |
| LFM3-VL-2B | `LFM3-VL-2B-Q4_K_M.gguf` + `mmproj-LFM3-VL-2B-Q8_0.gguf` | 1,099,627,808 + 203,031,872 | `56dac2e192ff0d9a…f21eb` / `c5c5b58d544a18da…918ab` | Provisioned; host image read verified ("MEN WALK ON MOON"); challenger, audition PENDING |
| LFM3-Audio-2B | `LFM3-Audio-2B-Q4_K_M.gguf` + `mmproj-LFM3-Audio-2B-Q4_K_M.gguf` | 1,099,626,016 + 172,418,048 | `9a773289bd321ed8…25be2` / `1a3a895160aad17c…e81d` | Provisioned; ears host-proven (clean transcript); speech-out host-proven (WAV round-trip); ships **ears-first in naming** until the A16 speech-out gate |
| LFM3-Omni-2B | `LFM3-Omni-2B-Q4_K_M.gguf` + `mmproj-LFM3-Omni-2B-Q4_K_M.gguf` | 1,099,630,080 + 291,586,720 | `9f8d30e9d4fd7a93…9893e2` / `0a746c0794782a16…7a39a` | Provisioned; challenger, audition PENDING; ears-first naming |
| d1-2B | `d1-2B-Q4_K_M.gguf` + `mmproj-d1-2B-Q8_0.gguf` | 1,099,629,888 + 203,031,584 | `adca5789ad30ae60…a50b4` / `62cc6d74fd1e5b1d…1e0d1` | Provisioned; runner host-proven (below); challenger, audition PENDING |
| d1-Omni-2B (optional cargo, first shed) | `d1-Omni-2B-Q8_0.gguf` + `mmproj-d1-Omni-2B-Q8_0.gguf` | 1,846,241,184 + 326,104,096 | `aedf1a7c341b4281…b0861` / `31778160ac0ec70f…8d674` | **PARTIAL by design:** provisioned as cargo; its media-state decision runner is NOT built (nativeDecide refuses it) — named in its display name |

### Added Qwen specialists (QWEN-FIRST amendment — the incumbents)
Pins: `~/workspace/nova-fallback-brain-build/PINNED-QWEN-SPECIALISTS-MANIFEST.json`
(all from ggml-org, which publishes the GGUFs; family total 14,896,798,048 B).

| Member | File(s) | Bytes | SHA-256 | Licence / tier |
|---|---|---|---|---|
| **qwen3-asr-0.6b-gguf** (speech-in, all tiers) | `Qwen3-ASR-0.6B-Q8_0.gguf` + `mmproj-Qwen3-ASR-0.6B-Q8_0.gguf` | 804,749,248 + 214,392,480 | `bca259818b50ca7c4c05e9bdb35a5dc04fa039653a6d6f3f0f331f96f6aa1971` / `41a342b5e4c514e968cb756de6cd1b7be39eff43c44c57a2ef5fc6522e36603d` | Apache-2.0 |
| **qwen3-tts-1.7b-base-gguf** (speech-out, all tiers) | `Qwen3-TTS-12Hz-1.7B-Base-Q4_K_M.gguf` + `mmproj-Qwen3-TTS-12Hz-1.7B-Base-Q8_0.gguf` | 1,035,965,280 + 446,422,912 | `8d18c94acb2addd042f97da63c98be144eafa76d0d9495177eab65130cf85129` / `6fd65188839bcd6ecc91b277ad471e22a0edfada4699a0fe82f1165c18cfcce2` | Apache-2.0 |
| **qwen2.5-omni-3b-gguf** (omni, 8 GB band) | `Qwen2.5-Omni-3B-Q4_K_M.gguf` + `mmproj-Qwen2.5-Omni-3B-Q8_0.gguf` | 2,104,931,648 + 1,538,031,328 | `4b0bd358c1e9ec55dd3055ef6d71c958c821533d85916a10cfa89c4552a86e29` / `4e6c816cd33f7298d07cb780c136a396631e50e62f6501660271f8c6e302e565` | **Qwen Research License (not Apache)** — recorded in pin + manifest |
| qwen3-asr-1.7b-gguf (optional cargo) | `Qwen3-ASR-1.7B-Q8_0.gguf` + `mmproj-Qwen3-ASR-1.7B-Q8_0.gguf` | 2,165,034,944 + 355,709,344 | `58e22d0532d4eacaf034cfac17a6fed159f37c41390c710186783be439d1fc57` / `46c1d533af3f354ceb37ce855dbceff7da7fa7cf1e6a523df3b13440bd164c0d` | Apache-2.0 |
| qwen2.5-omni-7b-gguf (optional, 12 GB+ only — neither current phone provisions it) | `Qwen2.5-Omni-7B-Q4_K_M.gguf` + `mmproj-Qwen2.5-Omni-7B-Q8_0.gguf` | 4,683,072,384 + 1,548,488,480 | `09883dff531dc56923a041c9c99c7c779e26ffde32caa83adeeb7502ec3b50fe` / `4a7bc5478a2ec8c5d186d63532eb22e75b79ba75ec3c0ce821676157318ef4ad` | Licence conflict on its card — recorded in the manifest |

Engine support for every pinned specialist was verified in the vendored
llama.cpp tree (W-QWEN-SPEC) and cross-checked independently by W-NATIVE —
the two agree. Rejected with facts (in `work/track-qwen-spec.md`):
Qwen3-Omni-30B-A3B (19.9 GB weights), Qwen2-Audio-7B (dominated),
Qwen3-TTS-0.6B (no complete GGUF set), Omni Talker speech-out (no path
in-tree).

### S2 — The router: DONE (Qwen-first assignments)
`NovaLfm3Router.kt` (decision + dispatch) + `NovaLfm3Runner.kt` (execution) +
the NovaChat local-leg seam. Assignments are data; **every audition ships
PENDING, so no LFM3 member is selectable at ship** — LFM3 can only take a
route by passing its §5 audition on the A16 after delivery. The owner's
per-side pick is read fresh at every `route()` and overrides the text-family
routes — with one panel-driven exception: the tool route runs only the
gate-examined member (below). Fallback invariant: dispatch journals the member
that **actually** ran; a member that cannot serve a job is *skipped* (never
failure-marked); genuine failures count toward DOWN at the second failure,
cleared on re-provision; an exhausted chain returns queued with no answer
attributed. Residency is route-level discipline with journalled load/unload
intents — honestly **not** a memory manager (the engine has no unload API).
Light coding and multi-step work are never routed locally — they queue (her
local-mode law); a panel-caught over-broad classifier that also queued plain
drafting was fixed at the root and is fixture-bound both directions.
Specialist execution is wired end-to-end (photo seam live; speech/omni/triage
doors implemented behind the same dispatch; platform-winner routes hand back
to the caller untouched).

### S3 — Engine (mtmd linkage): DONE
The original JNI wrapper source was **found** (provenance proven: its build
output is byte-identical to the shipped `.so`); the shipped text path is
verbatim in the extended wrapper (zero original lines changed); new family-
agnostic JNI below a vc63 marker: `nativeGenerateImage`, `nativeGenerateAudio`,
`nativeGenerateSpeech`, `nativeMultimodalInfo`, `nativeDecide`. New
`libnova_llama.so`: 9,562,256 B, MD5 `18ec9e712e440380241ec81505b90c20`,
SHA-256 `df5e3781cf7bc9fb7bb030c4c74ccfafbe0dcaad9bfe6b2aba215b3c2e481d59`.
Host evidence: Qwen3.5-0.8B reply byte-identical to the original binary;
image/audio/speech paths exercised per member (track-native/track-native2).
Qwen3-TTS speech-out is wired (gen-type branch) and host-proven; the
no-speaker-reference default voice is an A16-gate decision. Qwen Omni talkers
have **no** speech-out path at this commit (named, not faked). No video JNI
exists (MTMD_VIDEO off in this build shape).

### S4 — GATE LFM3-TOOLCALL: DONE (harness), DARK at ship, runnable on device
Exercise derived from the real tool layer (one disclosed substitution:
save-memory-note uses `NovaBridge.saveData` — no memory tool exists in
executeTool); pass only at full marks. The gate record is validated
(modelId, per-item tool, freshness vs the install's lastUpdateTime) through
one path both doors share. The tool route ships **dark** and opens only for
the examined member (LFM3-1.7B) on a valid on-device pass — the owner pick
does not transfer the pass. The on-device run is reachable: Settings › Local
models carries the gate's outcome line and a "Run the tool-call gate" button
(enabled when LFM3-1.7B is READY).

### S5 — d1 runner spike: REACHABLE — runner landed
The spike ran the decision path live on host (noul 0.99657 vs 0.00209 across
flipped states; graded scores; zero output tokens). **Spec correction:**
§2's "embeddings→logits" framing is wrong for d1 — the runner is template
render + one non-causal decode → label-token logits → softmax at the GGUF
temperature. `nativeDecide` is a faithful port, compiled into the shipped
`.so`; its answers are byte-identical to the spike's server references on all
four cases, with the run artifact saved (`work/eval-logs/decide-run.log`).
Bounds: text states only; noul/choice/score kinds only — extraction/span/
location stay prompted jobs; d1-Omni media states refused.

### S6 — Ears-first naming: DONE
`SPEECH_OUT_PROVEN` ships false; LFM3 Audio/Omni names and pin roles carry
the ears-first hedge everywhere user- or journal-visible (fixture-bound).
Speech-out is host-proven for both LFM3-Audio and Qwen3-TTS, but naming waits
for the device gate, per the charter.

### Spec §2 regression fence (ladder eval re-run): PASS
Re-run on the new engine through the real JNI symbols, models SHA-verified
against the ladder manifest first (`work/eval-logs/SCORES.md`): chat
Qwen3.5-0.8B **5/5**, 2B **5/5**, 4B **5/5** (reasoning OFF, recorded
expectations); vision 2B **3/3** by the original method (the recorded V2
fragmentary defect does not recur). Method delta named in `track-eval.md`.

### Regression fence — vc62 + UI-carried behavior: HOLDS
This lane changed no vc62 face behavior beyond the LFM3 track's needs
(full-tree diff verified by the panel). The fold then carried the UI build's
frozen face (dock, her page, thinking display, every-tab conformance) intact:
the folded battery includes the UI build's own 1,453 checks, all passing
against the merged files, and the three merged sources (NovaChat,
NovaFallback, NovaSettings) are proven to contain exactly both builds' hunks
and nothing else. J1–J7 verdicts and the link layer are untouched by this
delta.

## Qwen-first route table

| Route | Qwen assigned (incumbent) | LFM3 challenger | What the A16 device gates must decide |
|---|---|---|---|
| Text chat | Ladder pick (owner's per-side pick) | LFM3-1.7B | §5 audition: speed/quality vs the pick |
| Reasoning | Ladder pick | LFM3-1.7B | §5 audition |
| Tool calls | Ladder pick via the shipped path; the **routed** tool path is dark until the gate passes, then runs only the examined member | LFM3-1.7B (the examined member) | **GATE LFM3-TOOLCALL on-device run** (Settings door) |
| Triage / classify-decide | Small Qwen, prompted job | d1-2B (nativeDecide; host-proven runner) | d1 audition vs prompted classification (accuracy + latency) |
| Photo | Qwen2.5-Omni-3B (8 GB band); ladder pick's in-model vision below 8 GB | LFM3-VL-2B | §5 audition per band |
| Video | **NONE — named DOWN for Qwen-first** (both Omni GGUF cards mark video unsupported) | LFM3-VL-2B, by capability audition only | Whether LFM3-VL takes video by capability, else video queues. (An unpinned Qwen3-VL video candidate exists — owner's option, not in this build) |
| Speech-in | Qwen3-ASR-0.6B (all tiers; 1.7B step-up as optional cargo) | LFM3-Audio-2B | §5 audition (accuracy + speed) |
| Speech-out / talk-back | Qwen3-TTS-1.7B-Base (platform TTS is the fallback chain) | LFM3-Audio-2B (LiquidCodec) | Intelligibility judged by the owner + the **default-voice decision** (no speaker reference was used in host proof) |
| Mixed / omni | Qwen2.5-Omni-3B (8 GB band; 7B at 12 GB+ as optional cargo); below 8 GB the route **decomposes** (ladder VL stills + ASR + ladder text) | LFM3-Omni-2B | §5 audition per band |
| Light coding / multi-step | **Never routed locally — queues** (her local-mode law) | — (excluded by charter) | Nothing; the queue is the behavior |

If LFM3 ends with zero routes after the auditions, that is the legitimate
outcome this design produces — every assignment above already works without it.

## Panel record (delta Goldfish panel, 3 seats from the original-ten pool)
- **panel63-gates:** no NO-SHIP; 4 FIX + 4 NAME-IT — all FIXes landed
  (gate-record validation, Qwen-manifest fixture binding + full-URL equality,
  pin-role wording, gate trigger).
- **panel63-func:** **2 NO-SHIP** (DOWN-on-first-failure with an unwired
  recovery; PHOTO dispatch failure-marking a member that never ran) + FIXes
  (drafting queued by an over-broad classifier; gate pass spendable by the
  owner pick; platform-member dispatch) — all landed at the root in
  W-PANELFIX and re-gated.
- **panel63-engine:** **1 NO-SHIP** (the §2 eval re-run had never been run) +
  the nativeDecide evidence artifact — both closed by W-EVAL (§2 fence PASS;
  decide artifact byte-identical). The `.so` itself verified clean first-hand
  (provenance, hashes, exports, alignment, source fidelity).
- One pre-freeze gate-expectation correction in the whole build, coordinator-
  signed in the fence record: `router.flags.allDarkAtShip` →
  `router.flags.shipState` (the D1 runner landed, so the flag's evidenced
  state changed; the corrected check is equal-or-stronger and adds
  d1-unselectable assertions; count unchanged at the time). W-PANELFIX needed
  **no** further corrections — its two candidate sites pass unedited.

## Named residuals (carried, not hidden)
1. No Wi-Fi/metered guard and no cancel on model downloads (inherited from
   the current line; named in S1). The same no-cancel inheritance exists on
   the generate side: a generate past the runner's 300 s bound returns null
   while the native job may still finish, serially blocking the next chain
   member's attempt (panel F7).
2. Provisioning budget accounting is conservative (charges the full carried
   ladder set), so a skip reason can overstate storage pressure; direction is
   safe, every skip is named (panel F10).
3. Part of the fixture battery binds behavior by source shape where the code
   is Context-bound on host (disclosed in the fixture's own header); the
   executed data-level checks underneath are solid, and on-device routing
   proof remains a device gate (panel gates-6).
4. The gate scorer's "real result" rests on the in-app runner's own harness
   flag — inherent to the in-app design (panel gates-8).
5. The wrapper's speech entry falls through to the LFM3A prompt shape for any
   non-Qwen gen type; unreachable with the shipped pin set (only LFM3A +
   Qwen3TTS are pinned), but a gen-type guard is owed before any new speech
   member is pinned (panel E6).
6. Text-parity evidence is source identity + the §2 eval sets + spot
   byte-identical replies — not an exhaustive sampler sweep (panel E3).
7. Qwen audio-in via the family-general prompt shape is host-proven for
   Qwen3-ASR (clean transcript; the runner strips its `language …<asr_text>`
   protocol prefix for that member only); Qwen Omni ears are first exercised
   on device.
8. A mid-build VM disk-quota exhaustion killed one build attempt at the dex
   step (root-caused, cleaned, re-run green serially; recorded in the fence
   record). No artifact impact.

## Device gates (A16 decides, post-delivery)
Per-member provision / cold-load (incl. SIGILL watch) / first answer /
measured speed for all 11 new members; router truth on device (journal vs
actual member run); **GATE LFM3-TOOLCALL on-device run** via the Settings
door; every §5 audition in the route table; speech-out intelligibility +
TTS default-voice decision; d1 audition vs prompted classification; plus the
UI build's own device gates (its report §10) for the carried face, since this
artifact ships it.

## Track 2 note
The whole-UI conformance pass of record was added to this charter at 19:40 EST
and removed at 19:41 EST ("This has its own build call it ui"); its workers
were closed in their read phase and a coordinator audit verified every file
it touched byte-identical to frozen vc62 — nothing from it shipped here. It
landed separately as vc63 (see `BUILD-REPORT-UI.md`) and this build folds
onto it, per the landing protocol.
