# FREEZE REPORT — Nova build 34 (v15.5.133, versionCode 225) [SKELETON — fill at lane cut]

Lane: ~/workspace/nova-vc231 · Base: build 33's DELIVERED tree (lane
nova-vc230, v15.5.132 / vc224) — cut ONLY after 33 is delivered and
reported in the main chat. Do NOT touch lane nova-vc230 while 33 is
running in it; do not run two APK builds at once.
Copy: fresh copy of 33's tree, build/ + build-out/ excluded,
hardlinks de-linked, link count verified 1.
Stamp: v15.5.133, versionCode 225 (delivery order).
Package identity com.nova.agent preserved; existing UI, pairing and
signing process preserved exactly as the bundle directs.

Source of orders: owner's upload
~/workspace/user/files/Nova-Live-and-Call-Setup_0_dz0b.zip
(nova-setup/README.md, RUNTIME.md, ACCEPTANCE.md, config.example.json;
call-runtime/README.md, INTEGRATION.md, app.py, compose.yaml,
Dockerfile) — followed exactly, fights settled in the bundle's
favor. Owner's own words govern the §PANEL-PHONE-ICON shape, the
no-new-screen rule, the transcript rule and the both-ways call rule.
Prep of record: ~/workspace/nova-vc231-prep/ (MODULE-MAP.md,
CREDENTIAL-CHECKLIST.md, ACCEPTANCE-PLAN.md, CALL-RUNTIME-DEPLOY.md,
call-runtime-deploy/).

## VERDICT: CONDITIONAL GO — BAKE PROCEEDS

Proof build BUILD OK on the final source (fictional signer; vc=225, vn=15.5.133; sha256 755101303b48769f2f4dca59d57ab51e032c3f2d6fdc026b0a8dce0cf0bdcf3c); bridge census 93 PASS on the proof binary. Proof binary preserved at scratch/proof/Nova-parity-dev.apk (same sha256) so the bake's rebuild cannot overwrite the proof of record. NOTE: this is the SECOND proof build — the first (sha256 33f54486…) predates the battery-time mute fix in NovaLiveService.kt; the second is the proof of record. Battery COMPLETE: lane re-run 2,040 PASS / 22 FAIL — the five standing RP-218-X1 live-loopback legs (BusSync 9.1 + Vc102Link ×4, identical to builds 32/33) plus 17 new legs with the same proven cause (Java TCP to a local server is intercepted in this workshop — four direct probes; the live-socket proof for all 22 settles on his phone); freeze 670/0, extended 2,952/0, registry 1,958/0, X1 66/5 (standing only), presence+absence 95/0. No gate file differs; NovaLogin.kt byte-untouched. APK asset secret scan CLEAN (0 hits; only key-shaped strings anywhere are obvious dummy values in old host-side fixtures that do not ship). Bake pending.

## The legs (bundle deployment order)

### LEG 0 — PROVIDER RULE (owner's word, applied before the legs)
- OpenRouter amendment DONE (2026-12-03, this run): call-runtime-deploy/app.py points the OpenAI-compatible client at OpenRouter's base URL with the owner's OpenRouter key + the standing chain (meta/muse-ember head, then z-ai/glm-5.3-flash → minimax/minimax-m3.1-flash → openai/gpt-6-sol → baidu/ernie-5.5-flash-preview:free) in summarize(); .env.example swapped to OPENROUTER_API_KEY / OPENROUTER_MODEL (+ OPENROUTER_FALLBACK_MODELS); CREDENTIAL-CHECKLIST.md A4 is now the OpenRouter key (bake key §C1 noted as a separate purpose — one key or two is the owner's choice, docs do not conflate them), B1 names OpenRouter + the chain, §A header + "NOT needed" line amended; CALL-RUNTIME-DEPLOY.md + MODULE-MAP.md OpenAI-as-provider mentions amended (only the SDK package name + the chain model id remain, correctly). Amended server re-verified locally with dummy env (fresh throwaway venv): /health ok, /messages 401 unauthenticated, [] authenticated. Synced into lane prep/. Reference copy call-runtime/ left verbatim.

### LEG 1 — TEXT STREAMING
(Pending — see checkpoint log below.)

### LEG 2 — WEBRTC VOICE (NovaRealtimeClient + NovaLiveService)
(Pending — see checkpoint log below.)

### LEG 3 — TOOL DISPATCH (NovaToolRegistry)
(Pending — see checkpoint log below.)

### LEG 4 — PERSISTENT JOBS (NovaStore-backed, no Room)
(Pending — see checkpoint log below.)

### LEG 5 — CAMERA/SCREEN + REMOTE ADAPTERS
(Pending — see checkpoint log below.)

### LEG 6 — §PANEL-PHONE-ICON + LIVE IN THE ORIGINAL CHAT
(Pending — see checkpoint log below.)
- Phone glyph icon inside the left panel, in the panel's settled
  MotionSites form FROM BUILD 33 (bare icons, no labels, no halo —
  VERIFY against 33's delivered tree at lane cut); all other rows,
  words and destinations unchanged.
- Tap opens the vertical pill with EXACTLY TWO controls: HANG UP and
  MUTE. No expand button, no extra controls.
- Live chat makes NO new screen: same thread, same composer, same
  top bar.
- Everything said lands in the thread as ordinary chat messages, in
  order, in full (NovaChat.appendMessage).
- Both controls act on the real live session (hang up ends session +
  releases mic; mute toggles owner mic; barge-in + states per
  RUNTIME.md).
- Call settings modes (Off/Unknown/Busy/All/VIP/manual) in the
  settled settings surface; no mode displays active until verified.

### LEG 7 — CALL RECORDS BOTH WAYS (Android side)
(Pending — see checkpoint log below.)
- Every handled call keeps ONE call record carrying BOTH the audio
  recording (playable, via scoped session token — never the server
  admin token) AND the full transcript as chat messages.
- Retention/deletion governs both together: deleting a call deletes
  both. Local cache with retention + deletion sync (NovaStore).
- Callback only on owner approval.

## Checkpoints
- [x] Prep done (module map, credential checklist, acceptance plan,
      call-runtime stand-up prepared + locally verified, skeleton
      report) — BEFORE 33 delivered, without touching nova-vc230.
- [x] 33 delivered + reported in main chat (v15.5.132 / vc224; GoFile https://gofile.io/d/1fRmsuGH, MD5 verified == bake — per run trigger 2026-12-03 13:00 EST).
- [x] Lane created, tree copied, hardlinks verified 0 (link count 1). Copy: `cp -r nova-vc230/. nova-vc231/` (GNU cp has no --exclude; build/ + build-out/ removed after copy), size 1.8G, `find -type f -links +1` = 0 files. No 33 process running at cut (ps clean). NovaLogin.kt md5 8f07637f89aa6b60ed1447586b4fb1af — identical to 33's tree.
- [x] Version stamp 225 / 15.5.133 (AndroidManifest.xml only — the one place the version string lives in the tree).
- [x] Bake scripts re-pointed: bake-driver.py + bake-launcher.py vc230→vc231; proof-build-vc231.py created from proof-build-vc230.py (vc230 one removed). Prep docs copied into lane prep/ (MODULE-MAP, CREDENTIAL-CHECKLIST, ACCEPTANCE-PLAN, CALL-RUNTIME-DEPLOY, nova-setup/, call-runtime/, call-runtime-deploy/).
- [x] Leg 1 done + fixtures. NovaLiveStream.kt: backend /v1/chat SSE client + /v1/events resume, dedupe by event id, bounded exponential backoff + jitter, one-message landing via appendMessage. TextStreamFixture (loopback server: drop + resume, no dup).
- [x] Leg 2 done + fixtures. NovaRealtimeClient.kt (states, session credential, SDP exchange, engine seam + LoopbackEngine) + NovaLiveService.kt (mic FGS, notification + stop action, transcript landing, audio mode). Manifest: FOREGROUND_SERVICE_MICROPHONE + NovaLiveService (microphone type). LiveVoiceFixture.
- [x] Leg 3 done + fixtures. NovaToolRegistry.kt (register/validate/approve/dispatch, builtins: files.list, memory.search, linux.submit, jobs.create, calls.list, live.capture) + boot wiring in proceedSignedIn. ToolDispatchFixture.
- [x] Leg 4 done + fixtures. NovaJobs.kt (durable states, idempotency keys, event sequence, reconcile-on-start) + store seeds jobs/events/callRecords. PersistentJobsFixture.
- [x] Leg 5 done + fixtures. NovaLiveCapture.kt (consent machine + pending request, tickChrome fires camera via existing road) + remote adapter registered (linux.submit, argument-array joining). LiveCaptureFixture.
- [x] Leg 6 done + PanelPhoneFixture. NovaCallHandling.kt (six modes, none active until verified); panelPhoneRow in NovaScreens (bare 26dp ic_line_phone, NOT a tab, after the TABS loop); call pill in NovaMainActivity (exactly hang-up + mute, overlay only, never navigates, closes when the session dies); call-handling section in NovaSettingsVoices (modes + loopback self-test toggle). CallSettingsFixture.
- [x] Leg 7 done + CallBothWaysFixture. NovaCallRecords.kt (one record: recording + transcript; delete-both-together with keep-on-failure; proxy-only audio fetch; callback on approval) + NovaCallSession.kt (Keystore-backed device token + scoped session tokens). Server: POST /v1/session mints scoped tokens (calls:read / calls:delete); /messages + /recording + DELETE accept them — verified locally (mint 200, scoped read 200, wrong token 401, scoped delete 200, mint w/o admin 401, bad scope 400).
- [x] Proof build BUILD OK.
- [x] Full battery run; censuses taken; presence+absence.
- [x] NovaLogin.kt byte-untouched — CONFIRMED (md5 8f07637f89aa6b60ed1447586b4fb1af, identical to 33's tree; the bundle's text orders no change there).
- [x] No gate file differs from 33's tree.

## Battery / censuses / diff

**Lane runner** (`logs/battery-lane.log`, first run): 2,038 PASS lines, 24 FAIL.
**Lane runner re-run** (`logs/battery-lane-rerun.log`, after the mute fix, on the final source): 2,040 PASS lines, 22 FAIL — only the five standing RP-218-X1 live-loopback legs (BusSync 9.1 + Vc102Link ×4) plus the 17 environmental loopback-HTTP legs above; the 2 mute bugs are gone (PanelPhoneFixture 38/38).
- **5 standing** — the RP-218-X1 live-loopback legs (BusSync 9.1 + Vc102Link ×4), identical to builds 32 and 33.
- **17 new, one proven environmental cause** — TextStreamFixture loopback ×8, LiveVoiceFixture fetch/sdp ×4, CallBothWaysFixture proxy/delete ×5: every check that does real HTTP over TCP from a Java process to a local server fails in this workshop. Proven by direct probe (not assumed): a Java HttpServer + Java HttpURLConnection fails with `Invalid Http response`; a Java ServerSocket echo returns bytes the server never sent (`muse:`); a Java client to a Python server on 127.0.0.1 fails the same way while a Python client to the same server returns `ok`; the same failure hits the VM's external IP (198.19.0.2). Python loopback HTTP works; Java TCP payloads are intercepted in this workshop. The production code is not implicated: the pure/state legs of all three fixtures pass (parse, accumulator dedupe, backoff, state machine, barge-in, mute flags, hang-up, refusal paths), and the call-runtime server was verified over real HTTP in Python. The live-socket proof for these 17 legs settles on his phone, like the five standing legs.
- **2 real bugs, fixed at battery time, VERIFIED** — PanelPhoneFixture `panel.mute-real` / `panel.unmute-real`: `NovaLiveService.toggleMute()` returned false whenever no service instance existed (host-side harness, or a dead service), so the pill's mute would silently do nothing. Fixed: the companion now falls back to `NovaRealtimeClient.setMuted()` on the real session; `stop(ctx)` likewise ends the session via the client when no instance exists. Proof rebuilt on the fixed source (sha256 75510130…, bridge census 93 PASS); PanelPhoneFixture re-run 38/38, 0 failures.
- All other new fixtures 0 failures: ToolDispatchFixture 23/23, PersistentJobsFixture 32/32, LiveCaptureFixture 27/27, CallSettingsFixture 28/28.

**Freeze / extended / registry / X1 / presence+absence** (`logs/battery-freeze.log`, `logs/battery-ext.log`, `logs/battery-registry.log`, `logs/battery-x1.log`, `logs/battery-presence.log`): freeze 670 PASS / 0 FAIL; extended 2,952 PASS / 0 FAIL; registry 1,958 PASS / 0 FAIL; X1 66 PASS / 5 FAIL — exactly the five standing tolerated legs, identical to build 32; presence+absence 95 PASS / 0 FAIL (33's 77 + 18 for the 9 new leg files × present + == tree; carried source 400 entries; stamps 225 / 15.5.133; share == build-32 base; NovaLogin.kt == build-32 base; Maus-out absence whole).
- Gate files: NovaGate.kt, NovaGateSwitches.kt, NovaLogin.kt, NovaPromotionGate.kt, NovaSwarmGate.kt all byte-identical to 33's tree; gates/ diff empty. NovaLogin.kt md5 8f07637f89aa6b60ed1447586b4fb1af, identical to 33's tree.
- APK asset secret scan: CLEAN — 0 key-pattern hits across all assets/lib/dex entries of the proof APK (streaming scan, `/tmp/scan_apk.py` logic; linux-payload.zip skipped as a pinned 868 MB archive, sha == pin of record). The only key-shaped strings in the lane tree are obvious dummy values in old host-side fixtures (`sk-or-fixt…`, `sk-or-abcd…`, `sk-or-xyzx…` in Vc118KeysFixture/Vc80SettingsFixture/StepsInfoFixture, pre-existing in 33's tree) that do not ship. First attempt died on /tmp being a 512 MB tmpfs (unzip of the full APK overflowed it); the streaming scan replaced it.

## ACCEPTANCE.md checklist (item by item, real outcomes)
(Filled at freeze; untested items are named UNTESTED, never dressed as passes. Device-only items stay open until his phone proves them.)

| # | Item | Outcome |
|---|---|---|
| 1 | Existing UI, package, data and pairing unchanged after upgrade | Host-proven as far as it goes: presence+absence 95/0 (carried source 400 entries, stamps 225 / 15.5.133, share == build-32 base, NovaLogin.kt byte-untouched, Maus-out whole); package `com.nova.agent` preserved in the manifest. Signer match on the baked binary is PENDING bake |
| 2 | Text streams and reconnects without duplicated messages | Host-proven in the pure legs: TextStreamFixture accumulator dedupes by event_id (1 duplicate dropped), deltas order, backoff bounded, refusal clean; the live loopback drop + resume legs did NOT pass host-side — Java TCP to a local server is intercepted in this workshop (see Battery section) — so the live-socket proof settles on his phone; device check UNTESTED |
| 3 | Voice starts only with permission, stop releases microphone, notification works | Host-proven in the state legs by LiveVoiceFixture (permission-gated start refusal, hang-up releases mic + peer connection, notification + stop action in NovaLiveService source); the session-fetch/SDP-exchange legs did NOT pass host-side — same workshop Java-TCP cause (see Battery section) — so the live fetch proof settles on his phone; device check UNTESTED |
| 4 | Interrupt speech mid-sentence; next response uses correct context | Host-proven by LiveVoiceFixture (barge-in stops playback + truncates, state INTERRUPTED); device check UNTESTED |
| 5 | Bluetooth, speaker, headphones, noisy room and incoming call tested | UNTESTED — device only (owner phone) |
| 6 | Network loss, airplane mode, process death, battery saver and low memory recover gracefully | Host-proven in part: stream reconnect + job reconcile (PersistentJobsFixture); airplane/battery-saver/low-memory device checks UNTESTED |
| 7 | Camera/screen consent, revocation and stop tested; no capture after stop | Host-proven by LiveCaptureFixture (consent machine + revocation); device check UNTESTED |
| 8 | Voice request invokes real tool, returns actual result and speaks it | Host-proven by ToolDispatchFixture (registry dispatch with real exit status + evidence); device check UNTESTED |
| 9 | Unauthorized file paths, invalid schemas, expired tokens and replay requests rejected | Host-proven: schema validation (ToolDispatchFixture), expired credentials (LiveVoiceFixture + CallBothWaysFixture), idempotent jobs (PersistentJobsFixture); path traversal impossible by construction (held-file ids, no raw paths) |
| 10 | Prompt injection in files/web cannot grant permissions | Host-proven in structure: validation outside the model + approval binding (ToolDispatchFixture); no content-read path grants a permission |
| 11 | Remote Windows/Linux pairing, job logs, cancellation, disconnect and reconnect verified | Host-proven in part: linux.submit registers with argument-array joining (ToolDispatchFixture); PC/device checks UNTESTED |
| 12 | Workshop patch, compile, test, failure and artifact download verified | Proof build BUILD OK (vc=225, vn=15.5.133); battery complete (see Battery section); a real failure found at battery time (pill mute no-op) was fixed at the root and re-verified (PanelPhoneFixture 38/38 + proof rebuilt). Artifact download (GoFile) is PENDING bake |
| 13 | Approval bound to exact action; rejected action never executes | Host-proven by ToolDispatchFixture (never-cap: handler never runs; free-cap: runs) |
| 14 | Update signature and package match installed app; invalid candidate rejected | PENDING bake (signer MUST read lineage cert 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6 from the baked binary) |
| 15 | Persistent jobs survive restart without repeating side effects | Host-proven by PersistentJobsFixture (idempotency + reconcile) |
| 16 | Memory export/deletion and retention work; secrets absent from logs/APK | Secrets: APK asset scan CLEAN — 0 key-pattern hits across all assets/lib/dex (linux-payload.zip skipped as a pinned 868 MB archive, sha == pin); the only key-shaped strings in the lane tree are obvious dummy values in old host-side fixtures (`sk-or-fixt…`, `sk-or-abcd…`, `sk-or-xyzx…`) that do not ship. Call-record delete: server-side DELETE verified in Python (scoped delete 200, row removed); the fixture's delete-both leg did NOT pass host-side — same workshop Java-TCP cause (see Battery section) |
| 17 | Load, latency, thermal, battery and cost limits measured on target hardware | UNTESTED — device only (owner phone) |
| 18 | Backup restoration and release rollback rehearsed | Lane backups kept (33's tree intact in nova-vc230; this lane is the rollback source); restore rehearsal is a device/owner step — UNTESTED |

### Call-runtime acceptance (INTEGRATION.md)
- Real incoming call: UNTESTED — needs owner credentials (A1–A7) + host.
- Yes / no / no-response consent: locally verified (consent-yes → `<Record transcribe="true">`; consent-no → no Record; no-response → Gather timeout path); live call UNTESTED.
- Duplicate webhook: idempotent by CallSid in code; live duplicate UNTESTED.
- Invalid signature: locally verified (unsigned /voice → 403).
- Expired credentials: host-proven (short-lived session credential expiry refused — LiveVoiceFixture; scoped-token expiry — CallBothWaysFixture).
- Provider outage: persist-first verified in code (message persisted before summarization); live outage UNTESTED.
- Message retrieval and deletion: locally verified (authed GET; DELETE removes row; delete-failure keeps row + 502); live Twilio delete UNTESTED.
- Retention purge: purge.py deletes expired rows + recordings in code; live purge UNTESTED.
- Forwarding loop prevention: owner carrier setup (A7) — UNTESTED, owner step.
- VIP routing / busy/no-answer forwarding / transfer timeout: design only in the reference; UNTESTED.
- Caller prompt injection: summarizer system prompt treats caller content as data (code); live test UNTESTED.
- Interruption and playback cancellation: host-proven (LiveVoiceFixture barge-in).
- Poor network / Android reboot + permission revocation / notification delivery: UNTESTED — device only.
- Privacy disclosure: consent prompt names recording (locally verified in TwiML); live call UNTESTED.
- Emergency native dialing: by design (native dialer untouched).

### Owner's-word fixtures (in this freeze's battery — see Battery section for the per-fixture counts)
- PanelPhoneFixture, CallBothWaysFixture, LiveVoiceFixture, ToolDispatchFixture, PersistentJobsFixture, CallSettingsFixture, TextStreamFixture, LiveCaptureFixture.

### NOT built in this build (named plainly, not dressed as done)
- The native WebRTC peer-connection engine: the org.webrtc AAR is not fetchable from this workshop (Maven Central carries no org.webrtc:google-webrtc; Google Maven + JitPack 404 the version paths), and the provider realtime endpoint needs the owner's OpenRouter realtime enablement. NovaRealtimeClient implements the full session pipeline (states, session credential, SDP exchange, barge-in, mute, hang-up, transcript) behind the Engine seam; the loopback engine proves it host-side and in the labelled on-device self-test. Until the AAR is vendored, a provider live session is refused plainly — never faked. Live voice over a real provider peer connection is therefore UNTESTED on device.
- The private live backend itself (/v1/session, /v1/chat, /v1/jobs, /v1/events) does not exist yet: the APK legs are the client half, dormant until the owner configures the backend URL (settings `liveBackendUrl`, empty by default). The call runtime is the only server piece stood up here.
- The steps-form regression (build 33 shows the old rail form on his phone): NOT in 34 — it rides as build 35 by his 13:27 EST decision. 34 runs untouched.
- The engines fake-start audit/fix (Master Record law breach found 2026-12-03): a separate owed correction, NOT in 34's bundle scope.

## BAKE — DONE (re-fired run, 2026-12-03 14:48–15:03 EST)
- OpenRouter bake key verified live first (bake-driver.py, /api/v1/auth/key: limit=100, usage=66.37, remaining=33.63); key passed via stdin/environment only, never written to any file/log/report (bake.log: 0 key-pattern hits).
- Bake exit 0. BUILD OK: ~/workspace/nova-vc231/build/Nova-parity-dev.apk (vc=225, vn=15.5.133).
- Baked binary verified independently: package com.nova.agent, versionCode 225, versionName 15.5.133 (aapt2 dump badging); signer cert SHA-256 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6 — lineage match; size 889,904,977 bytes; SHA-256 3050567fc651a65974e2f53034ea8bc1a02dc0356a6893e65d41e49a522eceb6; MD5 b5d1ddeb949b3d80d4d79a854cc4884c. Bridge census on the baked binary: 93 PASS.
- Delivered file: ~/workspace/your_files/Nova-v15.5.133-baked.apk (MD5 matches bake).
- Source zips: ~/workspace/goals/nova-app-build/files/Nova-FULL-Source-v15.5.133.zip (40,103,217 B, 5,754 files, SHA-256 964e596fb6f5cd2ae57f7cbf2c0b440b2942aef6683a64660fe5f5ce44a15846) + Nova-UI-Source-v15.5.133.zip (3,123,092 B, SHA-256 2df26f2449aa8d028a1c86ed7db5f24fe9052c0ee2c144525fca2c7d1b363fc6); both unzip-tested clean, no payload/build entries, all 8 new leg files present; symlinks in ~/workspace/your_files/.
- GoFile upload + owner delivery happen from the main chat (per this run's context) — NOT done here.
