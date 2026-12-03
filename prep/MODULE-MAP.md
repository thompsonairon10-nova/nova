# BUILD 34 — BUNDLE-TO-SOURCE MODULE MAP

Prepared 2026-12-03 09:0x EST, against the build-32 frozen tree of
record (~/workspace/nova-vc227/tree — build 33's base; build 33's
tree is live in lane nova-vc230 and MUST NOT be touched until it
delivers). VERIFY each row against 33's DELIVERED tree at lane cut:
33's Leg A rewrites the panel tab row (bare icons) and the steps
rail; the phone-icon leg lands on 33's settled form, not 32's.

Source of orders: owner's upload
~/workspace/user/files/Nova-Live-and-Call-Setup_0_dz0b.zip
(nova-setup/README.md, RUNTIME.md, ACCEPTANCE.md, config.example.json;
call-runtime/README.md, INTEGRATION.md, app.py, compose.yaml,
Dockerfile). Bundle followed exactly; fights settled in the bundle's
favor. Owner's own words govern the §PANEL-PHONE-ICON shape, the
no-new-screen rule, the transcript rule and the both-ways call rule.

## 1. RUNTIME.md — Android

| Bundle module | Actual class / seam in the tree | Verdict |
|---|---|---|
| NovaLiveService — user-started mic foreground service, persistent notification + stop action | NO such service exists. Nearest: `NovaWorkService` (manifest, `foregroundServiceType="specialUse"`, queued work while closed, persistent notification) + `NovaForegroundMarker` (in-app marker file only). RECORD_AUDIO, INTERNET, FOREGROUND_SERVICE, FOREGROUND_SERVICE_SPECIAL_USE already declared in AndroidManifest.xml. | NEW file `NovaLiveService.kt` + manifest `<service android:foregroundServiceType="microphone">`, reusing the NovaWorkService notification discipline. Never starts on boot; no silent mic. |
| NovaRealtimeClient — short-lived provider session credential from authenticated backend, WebRTC peer connection, audio track + data channel, SDP exchange | NO WebRTC, NO realtime client in the tree (grep: zero hits for webrtc/realtime). Voice today is `NovaVoiceStack` (Whisper ear ONLY, ElevenLabs speaker ONLY, both via her Linux) + `NovaElevenLabs` + `NovaVoice` (speak/stopSpeaking probes) + `NovaMicRoad` (RECORD_AUDIO permission door, Whisper-or-none). | NEW module `NovaRealtimeClient.kt` (states IDLE/CONNECTING/LISTENING/RESPONDING/INTERRUPTED/RECONNECTING/ERROR per the contract; barge-in stops local playback via `NovaVoice.stopSpeaking()`). Session credential comes from the backend `/v1/session` — never a baked key, never the server admin token. Live voice is a NEW road beside the Whisper/ElevenLabs road; the existing road is NOT replaced. |
| Live-voice states, barge-in, truncate unplayed audio | `NovaVoice.isSpeaking()/stopSpeaking()` (stopper probe) is the playback-stop seam. No VAD/interruption events exist. | Wire barge-in through the stopper probe; truncate via provider context where supported; never implicitly cancel a running job on interruption (explicit stop cancels). |
| Text streaming (`POST /v1/chat`, transcript.delta/response.delta) | `NovaChat` (11,991 lines) owns the thread; `NovaChat.appendMessage(kind, text, extra, chatId)` is the ONE landing funnel (stored exactly as written, backstage review is record-only). No streaming endpoint exists; chat today is request/response through the model router. | NEW streaming leg on `NovaChat.appendMessage` — deltas land as messages; dedupe by event id; reconnect with bounded exponential backoff + jitter; restore persisted conversation/job state. Keep existing text chat usable during failures (bundle order: text streaming FIRST). |
| Tool dispatch — structured tool calls, validated schemas, registry with name/schema/permission/timeout/side-effects/location/cancellation | NO registry object exists. Tools are per-file `oaTool`/`gTool` delegates built on `NovaToolSchema` (schema builders only) — e.g. `NovaPhoneHands.toolOaPhoneHands()/toolGPhoneHands()` — plus `NovaSlashRegistry` for slash commands. Approval discipline exists (`NovaConfirm`, `NovaStore.approval(cap)`, `NovaBrowserApproval`). | NEW `NovaToolRegistry.kt`: one register recording name, input/output schema, required permission, timeout, side effects, execution location, cancellation support; every existing oaTool/gTool delegate registers there. Validate arguments + identity OUTSIDE the model. Explicit approval for destructive/financial/credential/installation/externally-visible actions (existing approval doors reused). Tool results carry real exit status + evidence — never success from model text alone. |
| Tool adapters — file list/read/write (canonical paths, atomic writes, diff preview); app launch; doc picker; camera/screen snapshots; web research; code search/patch/lint/test/build; artifact download; remote job submit/cancel; memory search/delete | File: `NovaInHand`/`NovaInHandFiles`/`NovaInHandCabinet` (fingerprint-held files), `NovaStore` atomic writes. App launch/phone: `NovaPhoneHands`/`NovaPhoneTools`. Web: `NovaAgentBrowser`/`NovaBrowserJob`. Code/build: `NovaAppBuild`/`NovaBuildLoop`/`NovaSourceWork`. Memory: `NovaMemoryVault`/`NovaLearn`. Camera: `NovaVideo`/`NovaPendingCapture` (consent-gated). | REUSE each adapter; register each in the new registry with its permission + side effects. No new adapter where one exists. Camera/screen only inside user-started, consented sessions (existing consent gates stand). |
| Persistent jobs — Room tables conversations/messages/events/jobs/approvals/artifacts/memory; durable states QUEUED/RUNNING/WAITING_APPROVAL/SUCCEEDED/FAILED/CANCELLED/INTERRUPTED; WorkManager sync | NO Room in the app (zero androidx.room hits). Persistence is `NovaStore` (single JSON store file, `NovaStore.mutate` atomic compound edits, snapshots) + `NovaVault` + `NovaRoomJobs` (group-room live job BOARD — an in-memory register, NOT a database). No WorkManager usage found in the mapped files. | DO NOT introduce Room. Job durability rides `NovaStore` (new `jobs`/`events` sections, idempotency keys, transactional event sequence via `NovaStore.mutate`) + the existing `NovaWorkService` road for background continuation. Durable states exactly as the contract names them. On process death reconcile with the worker; uncertain side effects go to review, never auto-replayed. |
| Workshop + Nova Powers — private authenticated transport, per-device auth, request ids, replay protection, scoped workspaces; remote worker non-admin, streams stdout/stderr, timeout + process-tree cancel; Windows/Linux adapters use argument arrays | `NovaLinux` (4,662 lines, the Linux bridge), `NovaBridgeHost`, `NovaOpenCodeLink`/`NovaOpenCodeDirect`/`NovaOpenCodeSeat` (paired OpenCode, confirmed paired 2026-12-02), `NovaCliHub`, `NovaDaemon`. Existing pairing protocol is the standing one — inspect + retain, never regenerate. | REUSE the bridge; the live/call legs submit jobs through the existing job door. Remote adapters stay argument-array (no shell interpolation). Release signing stays external (bake road, unchanged). |
| Memory — provenance, retention, deletion; do not retain raw audio by default | `NovaMemoryVault`, `NovaLearn` (always-learn standard), `NovaMemoryPrune`, `NovaStore` settings. NOTE: the owner's both-ways call rule OVERRIDES "do not retain raw audio by default" for HANDLED CALLS ONLY: every handled call keeps its audio recording + full transcript on one call record. Live-chat audio (owner↔Nova voice) is NOT retained as audio — only its words, as chat messages (transcript rule). | Call records carry retention + deletion controls governing recording + transcript together. Live sessions keep words only. |
| Backend interface `/v1/session`, `/v1/chat`, `/v1/jobs`, `/v1/approvals`, `/v1/events`, `/v1/artifacts`, `/healthz`, `/readyz` | NO backend interface exists in the app. The app talks to OpenRouter (baked router key, `NovaBakedKeys`) and her Linux bridge. | NEW server piece: the call-runtime (see §3) + the live backend per RUNTIME.md §Backend. The APK holds NO provider credentials for the new legs — session credential from the backend, device tokens in Keystore-backed storage. |
| UI — keep existing chat design; voice toggle, listening/speaking indicator, interrupt, mute, stop, camera/screen controls, transcript, task cards, approval dialogs, artifact links, connection status, model mode selector, search/export/delete, settings; never fake progress | `NovaMainActivity` (11,346 lines) + `NovaScreens` (2,213) + `NovaUnderLogo` (384, steps rail) + `NovaLayout`/`NovaUi`/`NovaTheme`. Settings: `NovaSettings*` family incl. `NovaSettingsVoices`. | OWNER'S WORDS GOVERN the shape (see §2). Everything else rides the settled surfaces; no new screen for live chat; no fake progress (bundle's own rule + standing law). |

## 2. OWNER'S WORDS — §PANEL-PHONE-ICON + LIVE IN THE ORIGINAL CHAT

Orders 2026-12-03 08:48–08:55 EST; form by his screenshot
~/workspace/user/files/20751_1_304o.jpg (vertical pill, dark, rounded,
hang-up red at top, mic middle, expand arrows bottom — the expand
button is CUT by his word).

- **Phone glyph icon inside the LEFT SIDE PANEL.** Seam:
  `NovaScreens.kt` — `NovaPanelLogic` (TAB_IDS = chat, ideas, goals,
  feeds, book, video; `panelTabRow` at line ~1194 renders each row)
  + `NovaMainActivity` drawer host. The icon lands in the panel's
  settled MotionSites form FROM BUILD 33 (33 Leg A: panel tabs render
  BARE icons only, no labels, no bubble/chip/halo, selected = lit
  tint — verify against 33's delivered tree at lane cut). All other
  rows, words and destinations UNCHANGED. The phone icon is NOT a
  tab destination: it opens the call pill over the flow; it does not
  navigate anywhere.
- **Tap opens the pill up** the way the phone control opens in his
  screenshot: a vertical pill carrying EXACTLY TWO controls and
  nothing else — HANG UP (end call) and MUTE (mic mute/unmute). No
  expand button, no extra controls.
- **Live chat makes NO new screen.** The live voice conversation
  happens INSIDE THE ORIGINAL CHAT INTERFACE — same thread, same
  composer, same top bar. Nothing navigates away. (Caller messages
  and call settings from INTEGRATION.md live where such
  records/settings already live — call records in the settled
  surfaces, call settings in `NovaSettingsVoices`/settings — they
  are NOT a live-chat screen.)
- **Everything said goes on the chat messages.** Every owner line and
  every Nova line during a live session lands in the thread as an
  ordinary chat message, in order, in full, via
  `NovaChat.appendMessage` — the spoken conversation IS the chat
  record; nothing held only in audio, nothing summarized in place of
  the words.
- **Both controls act on the real live session** under RUNTIME.md's
  live-voice contract: hang up ends the session + releases the mic
  (peer connection + `NovaLiveService` stop); mute toggles the
  owner's mic; barge-in + states per the contract, shown in the
  original interface.
- **Fixtures (host):** `PanelPhoneFixture.kt` — tap opens the pill
  with exactly hang-up + mute; both act on a real live session (no
  fake state); a full live exchange renders inside the original chat
  thread — every spoken line from both sides present as a chat
  message — interface otherwise byte-for-byte the settled one; every
  other panel row + destination unchanged. `CallBothWaysFixture.kt`
  — a handled phone call produces BOTH the audio recording AND the
  matching full transcript on ONE call record; deleting the call
  deletes both.

## 3. CALL-RUNTIME — server piece (separate from the APK)

Reference: `call-runtime/` (FastAPI + Twilio receptionist, Docker
compose, SQLite reference). Stand-up status: PREPARED, see
CALL-RUNTIME-DEPLOY.md. Reference boots + answers locally (verified
2026-12-03, test-only dummy env): `/health` ok, `/messages` auth
enforced (401), unsigned webhooks 403, signed /voice 200.

Deploy copy: `call-runtime-deploy/` — reference verbatim EXCEPT the
owner's both-ways delta (see its app.py header): consent prompt names
recording; message step is `<Record transcribe="true">` with
`/transcribed` callback persisting ONE record carrying transcript +
recording_url + recording_sid; `GET /messages/{id}/recording`
proxies the audio under the admin token; DELETE + purge.py delete
recording + transcript together (Twilio-side delete best effort;
failure keeps the row and reports 502 — never a silent orphan).
Verified locally with a computed Twilio signature: consent-yes →
`<Record transcribe="true">`; consent-no → no Record; /transcribed
stores transcript + recording_sid; delete-failure path keeps the
record and reports it.

NOT live-tested (no Twilio account/number, OpenRouter key, public host
or TLS proxy in this workshop): real incoming call, yes/no/no
response, duplicate webhook, provider outage, retention purge
against live Twilio, forwarding loop prevention, VIP routing,
transfer, notification delivery. Those are in ACCEPTANCE-PLAN.md as
owner-credential-gated, named untested until run.

Android side per INTEGRATION.md: call settings modes (Off, Unknown
callers, Busy, All forwarded calls, VIP bypass, manual) live in the
settled settings surface (`NovaSettingsVoices` area — verify at lane
cut); do NOT display a mode as active until verified; scoped session
tokens (never the server admin token in the APK); local cache with
retention + deletion sync (rides `NovaStore`, NOT new Room);
caller message + summary + time + callback action shown where such
records already live; callback ONLY on owner approval. No
ROLE_DIALER; CallScreeningService only if the complete screening
requirements are met — out of scope for this build unless the
bundle's text orders it (it does not order a dialer).

## 4. FENCES (bundle's own, riding because the bundle says them)

- No provider or signing secrets in APK assets. Backend holds
  provider credentials server-side; device tokens in
  Keystore-backed storage. NOTE: the tree already has a baked-key
  mechanism (`NovaBakedKeys` — OpenRouter router key + ElevenLabs,
  injected at bake via env, split + XOR-masked in build-out/ only,
  never in the tree). That mechanism is the STANDING chat-router
  road and is untouched. The fence governs the NEW legs: the live
  session credential and the call-runtime admin token NEVER enter
  the APK — session credential from the backend, call admin token
  server-side only.
- Release signing stays external and separate from the agent
  (parent-side bake road, unchanged).
- Install only after owner authorization.
- No hidden capture — mic/camera/screen only inside user-started,
  consented sessions.
- Explicit approval for destructive, financial, credential,
  installation and externally visible actions.
- Never report success from model text alone — tool results carry
  real exit status and evidence.
- No fake progress in UI.

## 5. DEPLOYMENT ORDER (bundle README, applied)

1. Backup + inspect actual source first (this map; lane cut copies
   33's delivered tree, build/ + build-out/ excluded, hardlinks
   de-linked, link count verified 1).
2. Private backend with TLS, per-device auth, server-side provider
   credentials, quotas (call-runtime stand-up prepared; credentials
   are the owner's — see CREDENTIAL-CHECKLIST.md).
3. Implement in order: text streaming → WebRTC voice → tool
   dispatch → persistent jobs → camera/screen + remote adapters.
   Keep existing text chat usable during failures.
4. ACCEPTANCE.md on the target phone (+ both remote OSes for the
   remote legs). Build with the existing Gradle wrapper, lint +
   tests, verify APK signing certificate matches the installed
   release. Install only after owner authorization. Keep rollback
   source + data backups; Android may reject downgrades.
5. `NovaLogin.kt` byte-untouched unless the bundle's text itself
   orders a change there (it does not — confirmed at lane cut and
   stated in the freeze report). No gate file differs from 33's
   tree (presence+absence checks at freeze).
