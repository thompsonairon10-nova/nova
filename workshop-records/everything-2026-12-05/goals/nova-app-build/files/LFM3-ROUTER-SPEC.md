# LFM3 FAMILY + ON-DEVICE ROUTER — SPEC (PREP LANE)

**Owner order:** 2026-11-16 19:03 EST — "add all of it and have a router to route what each one does on the phone when I do something."
**Status:** PREP ONLY. This lane prepares the ground; it does not build into any Nova lane and does not touch the running vc62 build. Nothing in this spec is device-proven yet — every member carries the device gates in §6 and must pass the audition bar in §5 against the incumbent Qwen3.5 ladder before it takes a slot.
**Prepared:** 2026-11-16. All model facts verified first-hand against the Hugging Face API and the official LiquidAI model cards on that date. All performance/quality claims by Liquid AI are labelled **vendor-reported**; none has been independently replicated and none has been run on the owner's hardware.

---

## 1. The models, verified from Hugging Face (LiquidAI official repos)

Every family member has an **official GGUF repo** under the `LiquidAI` org — all six can ride her llama.cpp engine format-wise (engine support per member is a separate question, §2). All six cards carry licence `other` / `license_name: lfm1.0` — the **LFM Open License v1.0** (§4). None is gated.

Ship quant convention: **Q4_K_M** for the main weights (the same Q4_K class as her pinned Qwen ladder), plus the smallest official projector (`mmproj`) file that pairs with it. Sizes and SHA-256 below are the HF LFS values from the API (`?blobs=true`), i.e. the exact pins a provisioning manifest would carry.

### 1.1 LFM3-1.7B — text (the talker)

- **Base card:** `LiquidAI/LFM3-1.7B` — pipeline `text-generation`. Text in → text out. Reasoning on by default (card). Post-trained for agentic harnesses and tool calling (vendor-reported). 16 languages.
- **Context:** 256K tokens (input + output), per card.
- **GGUF repo:** `LiquidAI/LFM3-1.7B-GGUF` @ `cd0c74c575b5c416f3011b5b4c298077f26ca8c2`
- **Ship file:** `LFM3-1.7B-Q4_K_M.gguf` — **1,099,627,808 B** — SHA-256 `3793e1e6e2266919d6e015287221b41100175a98eddaba92e111aed3b05c93c4`
- No projector needed. Vendor-reported: ~1 GB at 4-bit; a full 128K-token KV cache adds ~1.6 GB (vendor-reported — her app-side context cap keeps real residency far below this; measured at the §5 gate).

### 1.2 LFM3-VL-2B — vision (the eyes)

- **Base card:** `LiquidAI/LFM3-VL-2B` — pipeline `image-text-to-text`. Text + images + **video** in (video sampled at 2 fps by default, 4–768 frames, card) → text out, with step-by-step thinking.
- **Context:** 128K tokens (input + output), per card.
- **GGUF repo:** `LiquidAI/LFM3-VL-2B-GGUF` @ `1add221a5ea6c047fcf1eaaf2d247939d7cf8849`
- **Ship files:** `LFM3-VL-2B-Q4_K_M.gguf` — **1,099,627,808 B** — SHA-256 `56dac2e192ff0d9ab8507f4f1aeb4aed0463449bbbefaac79497f041c95f21eb`; projector `mmproj-LFM3-VL-2B-Q8_0.gguf` — **203,031,872 B** — SHA-256 `c5c5b58d544a18da919172d2d0368090ea1a4a351b6feb7f8a326a264a5918ab` (no Q4-class mmproj is published for VL; Q8_0 is the smallest). **Total 1,302,659,680 B.**

### 1.3 LFM3-Audio-2B — ears and mouth

- **Base card:** `LiquidAI/LFM3-Audio-2B` — pipeline `any-to-any`. Text or audio in → text, speech, or both out (card). Voice chat currently English-only (card); transcription/translation across 18 languages; spoken requests can become tool calls (card). Uses Liquid's in-house audio encoder + LiquidCodec tokenizer.
- **Context:** 32K tokens (input + output), per card.
- **GGUF repo:** `LiquidAI/LFM3-Audio-2B-GGUF` @ `39670cb5c42e9c4bfe046519ba7ffbe47f9552ad`
- **Ship files:** `LFM3-Audio-2B-Q4_K_M.gguf` — **1,099,626,016 B** — SHA-256 `9a773289bd321ed879cd3a76545f6aca506e403851a45fb315420aee45625be2`; projector `mmproj-LFM3-Audio-2B-Q4_K_M.gguf` — **172,418,048 B** — SHA-256 `1a3a895160aad17c1f52117a6ee4cea8e68988651ea5a33c5b990539e8eae81d`. **Total 1,272,044,064 B.**
- **Honest caveat:** audio *input* through llama.cpp's mtmd path is one thing; *speech output* (LiquidCodec decode) on Android is another. The vendored tree contains an `lfm3a-gen.cpp` mtmd model (audio generation), which is promising, but speech-out from the GGUF on her engine is **unproven** until the §6 gate. Until then her existing talk-back path stays the speech-out route and Audio-2B is spec'd as ears-first.

### 1.4 LFM3-Omni-2B — all of it in one

- **Base card:** `LiquidAI/LFM3-Omni-2B` — pipeline `any-to-any`. Text + images + video (with soundtrack) + audio in → text and speech out (card). One model standing in for ASR + VL + LLM + TTS (vendor framing).
- **Context:** 32K tokens (input + output), per card.
- **GGUF repo:** `LiquidAI/LFM3-Omni-2B-GGUF` @ `d508b88f08a5b4286f2d2805a6a8d69a0ff44c72`
- **Ship files:** `LFM3-Omni-2B-Q4_K_M.gguf` — **1,099,630,080 B** — SHA-256 `9f8d30e9d4fd7a9349d586e077988229b3ca0a0e4ad730897563d1eccc9893e2`; projector `mmproj-LFM3-Omni-2B-Q4_K_M.gguf` — **291,586,720 B** — SHA-256 `0a746c0794782a16d4456b230c2a0b5888a2d94a6677211edbed7d7a4177a39a`. **Total 1,391,216,800 B.**
- Same speech-out caveat as §1.3.

### 1.5 d1-2B — the decider (vision)

- **Base card:** `LiquidAI/d1-2B` — pipeline `image-text-to-text`, built on LFM3-VL-2B. A **decision model**: it takes a state (text, pictures, video, or JSON) plus a set of named typed questions (yes/no, choice, number, extraction with spans, object location, quantity estimates) and returns **typed answers with calibrated probabilities in one forward pass, generating no tokens** (card). Card warns answers get less reliable past ~64K tokens of state, and knowledge-heavy questions favour larger models.
- **Context:** 128K tokens, per card.
- **GGUF repo:** `LiquidAI/d1-2B-GGUF` @ `4a181094d1b6addfaa3a0956f78e7ab2aa406a0c`
- **Ship files:** `d1-2B-Q4_K_M.gguf` — **1,099,629,888 B** — SHA-256 `adca5789ad30ae6027e8e936749bb9f19673097492ab26fa1c5b69643ca50b4b`; projector `mmproj-d1-2B-Q8_0.gguf` — **203,031,584 B** — SHA-256 `62cc6d74fd1e5b1d6b48518566bf4c0cfd2468079a0c096ea323b74eed01e0d1` (smallest published). **Total 1,302,661,472 B.**
- **Honest caveat:** d1 does not chat and does not use the normal generate loop — it needs the embeddings→logits decision path exposed to the app. That path's availability through her JNI engine surface is **unverified** (§2). d1 is therefore spec'd as a Phase-2 member: pinned and routed in design, gated on a runner spike.

### 1.6 d1-Omni-2B — the decider (with ears)

- **Base card:** `LiquidAI/d1-Omni-2B` — pipeline `audio-text-to-text`, built on LFM3-Omni-2B. Same decision contract as d1-2B, with audio states/clips as first-class input (card).
- **Context:** 128K tokens, per card.
- **GGUF repo:** `LiquidAI/d1-Omni-2B-GGUF` @ `36707287af55fc9ab03e34bda6a6cc82075499b1`
- **Plain fact: this repo publishes NO Q4-class file.** The smallest main file is `d1-Omni-2B-Q8_0.gguf` — **1,846,241,184 B** — SHA-256 `aedf1a7c341b4281979423dbc39e9c3d3ad1da8834156c8e75af5399ca3b0861`; projector `mmproj-d1-Omni-2B-Q8_0.gguf` — **326,104,096 B** — SHA-256 `31778160ac0ec70f9b59f296aa1c8e70cbd1eb7e3a3ff873d695aaa4c7b8d674`. **Total 2,172,345,280 B** — nearly double a Q4 sibling. The router treats d1-Omni as optional cargo (§3.4): it is the first member stepped down when storage is tight, and nothing else depends on it.

### 1.7 Family storage total at ship quants

| Member | Bytes | ≈ GiB |
|---|---:|---:|
| LFM3-1.7B | 1,099,627,808 | 1.02 |
| LFM3-VL-2B (+mmproj) | 1,302,659,680 | 1.21 |
| LFM3-Audio-2B (+mmproj) | 1,272,044,064 | 1.19 |
| LFM3-Omni-2B (+mmproj) | 1,391,216,800 | 1.30 |
| d1-2B (+mmproj) | 1,302,661,472 | 1.21 |
| d1-Omni-2B Q8 (+mmproj) | 2,172,345,280 | 2.02 |
| **Full family** | **8,540,555,104** | **7.95** |
| Core four (text/VL/Audio/Omni) | 5,065,548,352 | 4.72 |
| Family minus d1-Omni | 6,368,209,824 | 5.93 |

For scale: the whole LFM3 family at Q4 costs less storage than her current pinned Qwen ladder's top three tiers combined, and roughly half the ~17.5 GB full-family carry her fallback-brain amendment already plans for when storage allows.

---

## 2. The engine question — NO bump needed for the architecture; wiring is owed for the multimodal members

**What Nova ships today.** Both the frozen vc61 lane (`~/workspace/nova-muse-look-fix4/`) and the running vc62 lane (`~/workspace/nova-muse-look-fix5/`) ship the **identical** native engine: `project/jniLibs/arm64-v8a/libnova_llama.so`, 6,894,168 B, **MD5 `2f74a0f74fda666394100cc790a6310a`** in both trees (verified first-hand).

**What it was built from.** The binary's embedded paths name its source tree: `~/workspace/nova-apk/tests/v122-tracks/e1-uitars/local/tooling/llama.cpp`, a vendored llama.cpp at git commit **`8ca5a8008b57aa39f2601546c0d07912045080a5` dated 2026-11-12**. Upstream added LFM3 architecture support on **2026-10-28 (llama.cpp b11960 / v0.8.0)** — the vendored tree is ~2 weeks *newer* than that.

**Proof the support is in the shipped binary, not just the tree:**

- The vendored tree contains `src/models/lfm3.cpp`, `LLM_ARCH_LFM3` ("lfm3") in `llama-arch`, and the mtmd model files `lfm3vl.cpp` (VL projector), `lfm3a.cpp` and `lfm3a-gen.cpp` (Audio, incl. generation).
- The shipped `.so` itself contains the `llama_model_lfm3` class symbol and LFM3 runtime validation strings ("LFM3 requires both post norms or neither", "LFM3 requires sliding window attention layers", …) — 29 `lfm3` string hits. **LFM3 text inference is compiled into the engine Nova already ships.**

**Verdict:** no llama.cpp version bump is required to add the LFM3 family. The architecture, the VL projector model, and the Audio models all exist at the vendored commit.

**What IS owed (build work, not an upstream bump):**

1. **mtmd linkage.** The shipped `libnova_llama.so` shows only one incidental `mtmd` string — the multimodal runtime (projector loading, image/audio chunk evaluation) does **not** appear to be linked into the shipped library, even though the vendored tree has it. VL-2B, Audio-2B, Omni-2B (and the d1 projectors) need the mtmd objects compiled into her native build plus the JNI surface to drive them. Text 1.7B needs none of this.
2. **d1 runner spike.** d1 models answer typed questions from a single forward pass (embeddings→logits; the vendored gguf constants carry the `A_ENC_EMBD_TO_LOGITS` path for the LFM line). Whether that decision API is reachable through her engine wrapper is unverified. A short spike — load `d1-2B-Q4_K_M.gguf` on the host build of the same vendored tree, run one typed question, read back a probability — decides whether d1 ships in phase 1 or phase 2. Do not promise d1 behaviour before the spike.
3. **Speech-out verification.** `lfm3a-gen.cpp` existing in mtmd is not proof that LiquidCodec speech output runs end-to-end on Android arm64. Treated as a §6 device gate, not a spec assumption.

**Risk to existing Qwen/Gemma support:** minimal and containable. No upstream rebase means no arch regressions are imported. The only change is *adding* mtmd objects to the native build (binary grows; possible symbol collisions are a compile-time, catchable class of failure). Regression fence for the build that does this: re-run the pinned ladder's recorded eval sets on the new `.so` before it ships — Qwen3.5-0.8B / 2B / 4B chat evals (recorded 5/5, reasoning OFF) and the 2B vision set (recorded 3/3) from `PINNED-MODEL-MANIFEST.json` — and keep the worst honest number, per standing practice.

---

## 3. Router design

The router is a local-mode component: it chooses **which on-device model runs a job** when Nova is on her local brain, and for the on-device quick jobs she already performs locally (notification triage). It never touches her main brain — provider/linked/cloud routing is unchanged. A member is only routable after it has (a) been provisioned and checksum-verified, and (b) passed its §5 audition. A member that fails either is simply absent from the table at runtime.

### 3.1 Routing table

| Job (when she does something) | Primary | Fallback chain (in order) |
|---|---|---|
| Plain chat, summaries, drafting, memory Q&A | LFM3-1.7B | Owner's ladder pick (Qwen3.5 tier for the device) |
| Reasoning turns (thinking) | LFM3-1.7B, reasoning ON only if the §6 A16 gate shows answers land inside the token budget; otherwise reasoning OFF — the same deployment rule the incumbent 0.8B ships under (thinking-on burned its whole budget with no answer in Lane B's smoke test) | Ladder pick under the same rule |
| Tool calls in local mode | LFM3-1.7B — **only after GATE LFM3-TOOLCALL (§6) passes** | Job queues for the main brain (her standing local-mode law: multi-step/tool work queues rather than being driven by a small model) |
| Photo question | LFM3-VL-2B | LFM3-Omni-2B → queue for main brain (a text-only model is never handed an image job and asked to pretend) |
| Video question | LFM3-VL-2B (the incumbent ladder has **no** video capability — this is a new-capability slot) | LFM3-Omni-2B → queue for main brain |
| Voice note / spoken question (speech in → text out) | LFM3-Audio-2B | LFM3-Omni-2B → platform ASR transcript → LFM3-1.7B (a real degraded path, labelled as such in the journal) |
| Spoken reply (speech out) | LFM3-Audio-2B or LFM3-Omni-2B speech-out — **only if the §6 speech-out gate passes** | Her existing talk-back path reads the text answer aloud (the answer is never withheld because speech-out is down) |
| Mixed media (photo + voice question; video with soundtrack) | LFM3-Omni-2B | Decompose: VL-2B reads the visual, Audio-2B/1.7B handles the words, 1.7B merges — a real decomposition, journalled as one |
| Notification triage; classify/extract jobs needing typed answers (yes/no, bucket, number, span) over text | d1-2B (Phase 2 — after the §2 runner spike and its §5 audition) | LFM3-1.7B prompted classification (the incumbent method — nothing is lost while d1 is unproven) |
| Same, over voice notes / audio states | d1-Omni-2B (Phase 2, optional cargo) | Audio-2B transcribes → d1-2B or 1.7B classifies the transcript |
| Light coding; multi-step work | **Not routed to any LFM3 member.** Her local-mode law stands: this work queues for the main brain. Liquid's own card says the 1.7B is not recommended for agentic coding or complex multi-step reasoning (vendor's own words) — the router does not overrule the vendor on its own model | Queue |

### 3.2 Residency policy (RAM)

Weights on disk are not weights in RAM. Working-set estimate per resident Q4 1.7B-class member: ~1.1 GB weights + KV cache and activations at her app-side context cap ≈ **1.5–2 GB** (estimate — the §6 gates replace it with measured A16 numbers; the vendor's 128K-context KV figure of ~1.6 GB is a ceiling her context cap stays well under).

- **≤6 GB tier (the A16's band — it is recorded as the 2B-class tier): ONE resident at a time.** LFM3-1.7B is the standing resident: pre-warmed when local mode activates, kept warm between jobs. A specialist job **swaps**: unload the current model, load the specialist, run, and let the text model reload lazily on the next text job. Swap cost is a load (incumbent 2B-class loads measured 1.25–3.72 s in the VM; handset figures are device-owed) — fine for deliberate jobs (a photo question, a voice note), wrong for per-notification bursts: on this tier, d1 triage runs as a **batched swap** (accumulate, swap once, decide the batch, swap back), and if d1 is not provisioned the text model classifies inline instead.
- **8 GB tier (S23 FE): text + one specialist may co-reside.** VL-2B is the natural co-resident (photo questions are the most common specialist job). Audio/Omni swap in on demand. d1-2B may co-reside during notification-heavy periods only where the measured fit rule (free-RAM headroom, the same measured-fit discipline as the ladder's 8 GB alternate rule) says it fits.
- **12 GB+ tier: text + VL + one of Audio/Omni may co-reside**; the rest still swap. Co-residency is a latency optimisation, never a correctness requirement — every route must also work under swap discipline.
- Pre-warm is limited to the text model. No specialist is ever loaded speculatively; a cold specialist load shows as a working step (her steps law), never as a stall dressed up as instant.

### 3.3 Provisioning (per her standing model law)

A new pinned manifest, `PINNED-LFM3-MANIFEST.json`, sits beside `PINNED-MODEL-MANIFEST.json` and carries exactly the §1 pins (repo @ HEAD revision, filename, bytes, SHA-256). Provisioning reuses the proven harness semantics from the fallback-brain build, unchanged:

- Background download while online; chat never blocked; zero user steps.
- Range-resume `.part` file → size check → **SHA-256 verify (mismatch deletes the file)** → atomic rename → READY.
- Every step journalled (which member, measured device read it was provisioned under, checksum result).
- Storage guard: provision in priority order (1.7B → VL-2B → Audio-2B → Omni-2B → d1-2B → d1-Omni-2B) against `free storage − 1.5 GB reserve` (the reserve rule already in her provisioning harness); a member that does not fit is **named as skipped in the journal**, never silently dropped and never forced.
- Unpinned or checksum-failing members are refused, exactly as the incumbent harness refuses unpinned manifests.
- Build-lane check owed: the v13.4.7-era residual recorded that model auto-download had **no Wi-Fi/metered guard and no cancel**. The router build must state which guard the current line carries and inherit it; this spec does not invent one.

### 3.4 Storage budget vs his devices

Full family at ship quants: **8,540,555,104 B ≈ 7.95 GiB** (§1.7); core four 4.72 GiB; family minus d1-Omni 5.93 GiB.

- Both handsets are 128 GB-storage devices (Galaxy A16 SM-A166U; Galaxy S23 FE SM-S711U). The full family is ~6.7% of raw capacity — the binding constraint is *free* space at provisioning time, not capacity.
- Recorded figures, stated honestly: the only free-space number in the build records is the S23 free-space **floor** of 16,534,707,847 B computed for the v12.4 footprint gate (2026-11-13) — a stale planning floor, **not** a live read, and not used here as one. No current live free-space read for either phone exists in the records; per her standing law she reads the device **live** at provisioning (an unread value is asked or the member is stepped down — never guessed). Against even that stale floor, the full family (7.95 GiB) fits with ~8.4 GiB to spare; against a tighter real-world phone, the §3.3 step-down order sheds d1-Omni (2.02 GiB) first, then d1-2B, then Omni.
- RAM tiers as recorded: A16 = 2B-class band (≤6 GB policy, §3.2); S23 FE = 8 GB (8 GB policy).

### 3.5 Fallback behaviour — never fake

- **Specialist absent** (not provisioned, stepped down, or not yet auditioned): follow the §3.1 fallback chain. If the chain ends at "queue", the job queues for the main brain under her existing local-mode queue law and she says so in one quiet line — the job is never answered by a model that lacks the modality.
- **Specialist fails to load or crashes mid-job:** the member is marked DOWN with the reason journalled; the job re-routes down the chain; provisioning retries once in the background. A member that fails twice stays DOWN until the next app update or a re-provision — no crash loops.
- **Router invariant:** an answer is only ever produced by the model named in the journal entry for that job. If no model ran, no answer exists — she reports the DOWN/queued state plainly (her standing PARTIAL/DOWN honesty law applies to every route).

### 3.6 Coexistence with the Qwen ladder and the owner's picks

- The ladder is **not** deleted. It remains the default local family; an LFM3 member takes a slot only by passing its §5 audition, and the swap happens in a build of record, slot by slot.
- **The owner's per-side pick overrides the router, always.** If he picks Qwen3.5-2B as the phone's local model, text jobs route to his pick; auditioned LFM3 specialists then only fill jobs his pick cannot do (video, speech, decisions). His pick is read at every local-mode entry, not cached from an old session.
- Brain-change disclosure follows D9: entering/leaving local mode is told once per change in one quiet line; swaps *between local specialists* are background machinery and stay silent, except a swap that makes a job visibly wait, which shows as a working step.
- The PC face is out of this spec's scope except one note: the same family could serve the PC's local provider later (the 1.7B is not the PC tier's answer — the ladder's 9B class stays); nothing here changes any PC placement.

---

## 4. Licence note — LFM Open License v1.0 (facts only)

Read first-hand from the `LICENSE` file in `LiquidAI/LFM3-1.7B` (identical `license_name: lfm1.0` on all six cards). The licence is structured on Apache 2.0 — copyright and patent grants, redistribution conditions, AS-IS disclaimer — **plus one material addition**:

- **§5 Commercial Use limitation.** The grants are conditioned on the user (individual or Legal Entity) **not exceeding a Threshold of $10,000,000 annual revenue**. Commercial Use — defined as *any* use for direct or indirect commercial advantage or monetary compensation — by an entity at or above the Threshold is **not licensed** under this licence; it requires a separate agreement with Liquid AI. Qualified non-profits are exempt for non-commercial/research purposes.
- **§4 Redistribution conditions** (they apply to anyone passing the weights on): include a copy of the licence; mark modified files with prominent change notices; retain all copyright/patent/trademark/attribution notices; reproduce the NOTICE file's attribution where one is included.
- **§7:** no trademark rights granted. **§11:** breach terminates the licence automatically, and all copies must be deleted.

**(a) His personal Nova.** Personal, non-commercial use by an individual sits squarely inside the grant — no fee, no threshold question (the Threshold is an annual-revenue test for commercial use; his personal use of Nova is not a commercial product). The §4 conditions still describe any redistribution *he* would do of the weights themselves; Nova downloading the weights from Liquid's own HF repos into her own storage is use, not redistribution by him.

**(b) The parked public-release goal.** Two facts the release goal must carry: (1) if Nova is ever distributed with the LFM3 weights bundled, or as a paid/commercial product that redistributes them, the §4 conditions attach — licence copy and notices must ship in the product; (2) the $10M line is a hard ceiling on the *licence*, not a pricing tier — if the releasing entity's annual revenue reaches the Threshold, commercial use of these weights is unlicensed until a separate Liquid AI agreement exists. Under the Threshold, a commercial Nova remains licensed. This is a facts note for the release goal's legal pass, not legal advice, and it is one more reason the weights stay **downloaded by the app, never baked into an installer** (her standing law already requires exactly that).

---

## 5. The audition bar (owner criterion, 2026-11-16 19:07 EST)

**The bar, in the owner's framing:** the incumbent local family — the pinned Qwen3.5 ladder — already covers **reasoning** (hybrid thinking), **tool calling**, and **light coding** on his phones today. LFM3 does not get slots for existing. **An LFM3 model takes a slot only if it beats the incumbent it would replace ON HIS DEVICE (the A16 gates, §6) — on speed, on quality, or on a capability the incumbent lacks** (e.g. Audio/Omni speech). The family is **per-member, not all-or-nothing**: each member auditions alone, earns or fails its own slot, and one member's failure says nothing about the others. A member that fails its audition is not provisioned (or is removed at the next build of record); the incumbent keeps the slot and nothing else changes.

Vendor claims set the audition questions, never the results. In particular, Liquid's claim that the 1.7B beats Qwen3.5-9B on its benchmark average and leads on tool calling (BFCL V4) is **vendor-reported and independently unconfirmed** — and the audition doesn't even use the 9B as the bar: the bar is the incumbent the member would actually replace, on the phone it would actually run on.

### 5.1 Per-member auditions

| Member | Incumbent it auditions against | It takes the slot only if, on the A16… |
|---|---|---|
| **LFM3-1.7B** (text) | Qwen3.5-2B (the A16's ladder tier; vision-capable incumbent) for the 6 GB-band text slot; Qwen3.5-0.8B for the under-6 GB slot | It beats the incumbent on **speed** (load + generation, measured) at **equal-or-better quality** on the fixed chat eval set — **or** beats it on quality at equal-or-better speed — **and** passes **GATE LFM3-TOOLCALL** (§6). A tie keeps the incumbent: the challenger must win something real. |
| **LFM3-VL-2B** (vision) | Qwen3.5-2B + its mmproj (vision recorded 3/3 on the fixed set) | It matches-or-beats the incumbent on the still-image set (quality + speed) — stills parity alone is enough **only because video is a capability the incumbent lacks entirely**; if stills regress, video does not rescue it. |
| **LFM3-Audio-2B** (speech) | **No incumbent.** The ladder has no local speech model — her phone speech today is platform ASR/TTS plumbing, not a brain | Capability slot: it earns the slot by **working end-to-end at usable quality and speed** on the §6 speech gates (understand a spoken question; transcribe a known clip; speech-out intelligible *if* that path is wired). No quality bar against a model that doesn't exist — the bar is "real and usable", judged on the device. |
| **LFM3-Omni-2B** (mixed media) | No single incumbent — the ladder would need VL + platform ASR + text chained by hand | Capability slot: it earns the slot if a **single-pass** mixed-media job (voice question about a photo; question about a video's picture *and* sound) completes on-device at usable quality — something no incumbent routing can do in one pass — without regressing the plain photo route it would share with VL-2B. |
| **d1-2B** (decisions) | LFM3-1.7B / ladder-pick **prompted classification** (the incumbent method for triage) | It beats prompted classification on the fixed triage set on **accuracy**, or matches accuracy at a **decisively lower cost** (one forward pass, no generation — latency and battery measured per batch). Calibrated probabilities count as a quality edge only if the triage set shows them tracking reality. If prompted classification is as good, d1 stays out — a second engine path must pay for itself. |
| **d1-Omni-2B** (decisions + audio) | The chain: Audio-2B transcribes → d1-2B / 1.7B decides | The highest bar in the family, because it carries the Q8 storage penalty (§1.6): it must beat the transcribe-then-decide chain on voice-note triage (accuracy or end-to-end latency) by a margin worth ~0.8 GiB of extra storage over d1-2B. Otherwise the chain wins and d1-Omni is not carried. |

### 5.2 Audition rules

- **Same sets, same device, same conditions.** Challenger and incumbent run the identical fixed sets back-to-back on the A16 (the Lane B fixed eval set for chat; the recorded vision set; a fixed labelled triage set; scripted tool-call set for the gate). VM numbers never decide an audition — the fallback manifest's VM figures are explicitly labelled not-handset numbers, and the same discipline applies here.
- **Recorded per member, worst honest number kept.** Each audition produces a line in the build report: sets run, scores, measured load/generation figures, verdict (TAKES SLOT / INCUMBENT KEEPS SLOT), and the deciding margin. No family-level verdict exists.
- **A passed audition is per-slot, not per-model-forever.** If a later incumbent (a new ladder pin) beats a seated LFM3 member on the same sets, the slot reverts at the next build of record. Slots are earned, not owned.
- **The owner's pick outranks the audition.** If he picks a model for a side, that pick stands regardless of audition outcomes (standing law); auditions govern only what the *router* may choose on its own.

---

## 6. Device gates — the A16 proofs owed before any member is called FIXED

All gates run on **his Galaxy A16** (the current handset; the S23 FE repeats the load + speed + specialty lines before the member is claimed on that device). A member is FIXED only when every line for it passes on-device; until then it is PARTIAL, and a failed line is DOWN with the reason named. Proof standard is the standing one: from the shipped file on his device, never from the VM.

**Common gates, every member:**

1. **Provision:** background download completes; size matches the §1 pin; SHA-256 verifies; journal shows the pin, the measured device read, and the READY stamp. A corrupted-download drill (truncated `.part`) is refused by checksum, not installed.
2. **Cold load:** the member loads from a cold app start with no crash — including the SIGILL watch carried from the ladder's device gates (the engine's KleidiAI instruction dispatch is unproven on this SoC until it survives these loads).
3. **First answer:** the member produces a correct first answer to a known prompt through Nova's own UI (not a test harness).
4. **Measured speed + footprint:** load time, generation tok/s, and peak RSS recorded on the A16 and written into the build report next to the incumbent's same-day figures (these are the §5 audition numbers).
5. **Router truth:** with the member DOWN-drummed (file renamed), the router follows the §3.1 fallback chain and journals the truth — no answer is attributed to a model that did not run.

**Per-member specialty gates:**

- **LFM3-1.7B:** the fixed chat eval set (Lane B set) scored against the incumbent's recorded result; a reasoning-ON turn that lands a real answer inside the token budget (this decides the §3.1 reasoning default); **GATE LFM3-TOOLCALL** (below).
- **LFM3-VL-2B:** the recorded still-image set (the 3-question set the incumbent scored 3/3 on) plus one **video** question answered from a phone-recorded clip — the new-capability proof.
- **LFM3-Audio-2B:** a spoken question understood and answered correctly in text; a known audio clip transcribed with the transcript checked against the script; **speech-out gate** — if the generation path is wired, a spoken reply played and judged intelligible by the owner; if the path is not wired, speech-out is recorded NOT-IMPLEMENTED and the member ships ears-only, named as such.
- **LFM3-Omni-2B:** a voice question *about a photo* answered correctly in one pass; a question about a short video that needs its soundtrack (answer impossible from frames alone).
- **d1-2B:** *(after the §2 runner spike)* the fixed labelled notification-triage set — typed answers with probabilities recorded per item, accuracy scored against the labels and against the prompted-classification incumbent run on the same set.
- **d1-Omni-2B:** the same triage set delivered as voice notes, scored the same way, plus its end-to-end latency vs the transcribe-then-decide chain.

### GATE LFM3-TOOLCALL — the named tool-calling gate (LFM3-1.7B)

Liquid claims the 1.7B leads its class on tool calling (BFCL V4) — **vendor-reported, independently unconfirmed**. This gate is how the claim is settled on his phone, through **Nova's own harness** (her real bridge/tool layer, not a benchmark runner):

- A fixed scripted exercise of tool-requiring requests run in local mode on the A16, spanning her local-allowed tool families (e.g. set a reminder, read a named file, queue a job for the PC, save a memory note) — each item states the request, the one correct tool, and its correct arguments.
- **Pass condition:** every item calls the correct tool with correct arguments and the tool's real result comes back into the thread; any wrong-tool, wrong-argument, or invented-result item fails that item, and the gate records the per-item pass/fail — the gate passes only at full marks, because a local brain that mis-fires tools is worse than one that queues (her local-mode law already prefers queueing).
- The incumbent ladder pick runs the identical exercise the same day; both scorecards land in the build report. The 1.7B takes the tool-calling route (§3.1) only if its scorecard is at least the incumbent's **and** full-marks clean.
- Until this gate passes, local-mode tool calls route exactly as they do today (queue for the main brain) — the router ships with the tool route dark rather than hopeful.

---

## 7. Open items this spec does not settle

1. **mtmd linkage** into `libnova_llama.so` and its JNI surface (§2) — build-lane work with the regression fence named there.
2. **d1 runner spike** (§2) — decides d1's phase; the router design is complete either way because d1's fallback (prompted classification) is the incumbent method.
3. **Speech-out on Android arm64** (§1.3/§1.4) — a gate, not an assumption; ears-first is the shippable shape.
4. **Live free-space reads** for both phones (§3.4) — taken by Nova at provisioning time per her law; no number in this spec substitutes for them.
5. **Sequencing** — this prep lane deliberately does not name a target build. The natural home is the next phone build of record after vc62 freezes, chartered by the parent with the §5/§6 gates written into its fence; vc62 itself is untouched.
