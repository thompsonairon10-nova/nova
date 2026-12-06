# Nova — Not Fully Wired: The Whole-App Audit

**Owner's order:** 2026-12-03 17:10 EST — "Go thru the whole app tell me that not fully wired yet."
**Source audited:** the build-34 tree, `~/workspace/nova-vc231` (v15.5.133 / vc225) — the app on his phone. Production source under `project/src` only. Behaviour was traced by callers and dispatch paths, not by settings surfaces.
**Method:** every user-facing capability, tool, engine, registry, door, switch and service was traced from a real turn or user action toward real work. Only gaps are listed. Every item names the file and lines read.

**Classes:** (a) NO CALLER — exists, nothing in production calls it · (b) FAKE RECORD — a state/ledger/record claims work or status that never runs · (c) DEAD CONTROL — a switch, door or button wired to nothing, or display/census only · (d) STUB — a handler returning a canned/placeholder result instead of the work · (e) BROKEN CHAIN — wired, but a link it depends on is absent, so the road cannot complete.

**What is NOT in this list (checked, fully wired):** the plan gate and reasoning verdict do run inside real turns (NovaEngineWiring seams called at NovaChat.kt:6850, 6852, 7741); four Permissions switches are wired to real seams — Shell permission (NovaLinux.kt:4472, 4504), Own-package refusal (NovaSelfEvolve.kt:251, NovaSelfMaintainDoor.kt:232), Money lock (NovaGate.kt:385), Swarm gate (NovaSettings.kt:1199-1202, NovaChat.kt:9753, 10820); 58 of the 64 turn tools trace to real executors; group-room fan-out and sub-agent spawns run real model calls (with the limits named in items C4–C5, E6); the ElevenLabs speak road, Whisper dictation, cron/daemon, auto-reply, HTTP MCP, Snaga tool creation, OpenCode steering, marketplace and book tools were traced end-to-end and work.

---

## (a) NO CALLER — the machinery exists, nothing in the app ever calls it

**A1. The bot registry's whole lifecycle — founders are never filed, no bot can be created, started, or stopped from the app**
NovaBotRegistry.kt: `ensureFounders` :608, `fileBot` :280, `startBot` :327, `pauseBot` :331, `resumeBot` :335, `stopBot` :339, `updateBot` :374, `rollbackBot` :408, `deleteBot` :471 — none has a caller anywhere in production source (the only caller of `ensureFounders` in the whole tree is a test fixture). The only production read of the registry is a name lookup for the group room (NovaChat.kt:10123).
*On his phone:* the six pinned founders (Nudge, Storage, Fetch, Backup, Wake, Checks) do not exist on a fresh install — which is why Nova answered his "do I have any bots" question without naming one. No bot can be filed, started, or managed from chat or any page.

**A2. Creative's bot design — `designBot` is never called by any turn**
NovaEngineBrains.kt:379 defines `designBot(brief, port)`. Nothing calls it. Its helpers are only reached through the registry: `validateDesign` (NovaBotRegistry.kt:225) and `botDefinitionJson` (NovaBotRegistry.kt:264, 392) — inside `fileBotWithId`, which itself has no production caller (see A1).
*On his phone:* asking Nova to design a bot produces no design through this road; the Creative engine's design machinery sits unused.

**A3. The codegen and deployment engine cores — `generate` and `deploy` are never called**
NovaEngineCodegen.kt:69 `generate(...)` and :179 `deploy(...)` have zero call sites outside their own file. These are the claimed standalone cores of the CODEGEN and DEPLOYMENT engines.
*On his phone:* no turn can run the codegen engine or the deployment engine; they exist only as registry entries (see B2).

**A4. Build 34's tool registry — registered at startup, never dispatched**
NovaToolRegistry.kt:195 `dispatch(...)` has zero call sites in the whole source. Its six builtins — files.list :257, memory.search :279, linux.submit :317, jobs.create :363, calls.list :391, live.capture :408 — are registered once at NovaMainActivity.kt:2037 and never run. All 64 real turn tools execute through NovaChat's own dispatch, bypassing this registry entirely — including the schema validation, NovaGate approval and timeout layer its own header (NovaToolRegistry.kt:10-44) claims every dispatch goes through.
*On his phone:* none of the six builtins can ever run, and the validation/approval guarantees the registry describes never apply to an actual tool call.

**A5. Build 34's call records — no producer, no consumer**
NovaCallRecords.kt:89 `saveRecord(...)` has no caller, so no call record is ever created. :182 `deleteRecord`, :256 `fetchRecordingBytes` and :290 `requestCallback` also have no callers. The only reader is `listRecords()` from the never-dispatched registry handler (NovaToolRegistry.kt:401).
*On his phone:* handled-call history is always empty. There is no working way to play a recording, delete a recording/transcript, or call a caller back from a record — despite build 34 being ordered to keep calls both ways (recording + transcript).

**A6. Build 34's durable jobs — created only by the dead registry; reconcile never runs**
NovaJobs.kt:116 `create` is reachable only from the never-dispatched registry handler (NovaToolRegistry.kt:380). :164 `transition`, :190 `appendEvent`, :209 `eventsAfter` have no callers outside NovaJobs.kt. :228 `reconcileOnStart()` — whose header (NovaJobs.kt:36-42) says it "runs at boot" — has no caller in NovaMainActivity, NovaWorkService, or any receiver.
*On his phone:* no durable job is ever created through this system; a job left RUNNING at process death is never moved to INTERRUPTED/review.

**A7. Build 34's streamed chat — `streamChat` is never called**
NovaLiveStream.kt:226 `streamChat(...)` (POST /v1/chat :278, resume GET /v1/events :315) has no call site outside its own file.
*On his phone:* no turn ever streams from the live backend; chat runs only on the older request/response road.

**A8. The promotion gate — cases are never submitted**
NovaPromotionGate.kt:62 `submitCaseJob(...)` has no production caller. The only called function is :77 `readCaseReport`, from a display at NovaScreens.kt:472.
*On his phone:* the promotion gate named in Permissions never receives a case to judge; only its report reader exists, reading reports nothing produces.

**A9. A bot can never be exported — `exportBot`**
NovaBotRegistry.kt:434. No caller anywhere in production source.
*On his phone:* no bot export exists, whatever the registry's shape suggests.

**A10. A bot's work memory is never written — `appendBotMemory`**
NovaBotRegistry.kt:454. No production caller; `bots/<id>/memory.md` is created empty by writeRecord (NovaBotRegistry.kt:182-187) and never appended to.
*On his phone:* every bot's "work memory" is an empty file forever.

**A11. The old Memory settings page — unreachable**
NovaSettingsMemory.kt:109 `memoryPage` (and NovaSettings2.renderMemories, called at :111) has no caller; the Settings router sends the "memory" route to the Cabinet (NovaSettings.kt:556-557).
*On his phone:* no visible break — the Cabinet is the live memory home — but the entire old per-memory Edit/Delete page is dead code.

**A12. The standalone Rollback settings page — unreachable**
NovaSettingsRollback.kt:101 `rollbackPage` has no caller; the "rollback" route goes to the Cabinet (NovaSettings.kt:557). Only its text helpers (:91-99) are still used, by NovaCabinetPage.kt:519 and NovaCabinetRecords.kt:169-170.
*On his phone:* no visible break — rollback lives in the Cabinet — but the standalone page with its restore controls can never be opened.

**A13. Diagnosis sessions — no turn can start one, and build-loop sessions stay empty**
There is no diagnose tool in the dispatch (the seats are `self_maintain` NovaChat.kt:8801, `self_evolve` :8834, `self_drive` :8855), and NovaChat.kt contains no `NovaDiagnose.*` call. Its only production starters are the self-heal pass (NovaSelfHeal.kt:2756, store faults only) and NovaBuildLoop's recordStep (NovaBuildLoop.kt:349-365), which states "Starting the session is all that happens here." `NovaDiagnose.load` (:809) and `iterate` (:897) have zero production callers.
*On his phone:* Nova cannot diagnose a coding/Linux failure inside a turn; a failed automation step can cite a diagnosis session whose record is permanently empty past the symptom. (Also class (b) for those empty session records.)

**A14. Native-generate crash markers — written by nothing**
NovaRecovery.kt:468 `noteNativeGenerateStart` and :484 `noteNativeGenerateEnd` have zero production callers. The consumer still runs at every start (NovaSelfHeal.kt:405), but the local brain that wrote the marker was removed, so nothing can write one.
*On his phone:* a native crash during generation leaves no breadcrumb; the start pass can only report the generic crash record.

**A15. `NovaRecovery.requiresAuthorization` — never called**
NovaRecovery.kt:757. Zero production callers; the management pass hard-codes `ASK_FIRST_ACTIONS[0]` instead (NovaSelfHeal.kt, repair loop).
*On his phone:* no direct effect — the ask-first classification table is dead weight.

**A16. The group room's bot roster — `participants(shapes, botNames)` overload**
NovaGroupChat.kt:218-235 builds a Participant per bot (via `botSpeaker`, :166). No production caller passes a bot-names map; the live room uses the other overload (NovaMainActivity.kt:1146), which lists only You / Nova / PC / OpenCode / agent shapes (NovaGroupChat.kt:196-214). `dmMembers` also delegates to that overload (NovaGroupChat.kt:138-140).
*On his phone:* bots never appear in the group room's participant roster or DM roster.

**A17. `NovaGroupChat.opencodeConnected` — never called**
NovaGroupChat.kt:346-349. The room renders OpenCode state through `opencodeStateLine` instead (:351-367; NovaMainActivity.kt:1190).
*On his phone:* no direct effect — a dead duplicate of the state-line road.

**A18. `NovaGroupChat.standDownText` — never called**
NovaGroupChat.kt:376-377 ("<name> stood down — its job is done."). No caller; settles go through absorbGroupRun (NovaChat.kt:10324+), which posts only the part's own text or a failure line.
*On his phone:* when a room worker's job ends, no "stood down" line ever appears; the member simply goes quiet.

**A19. `NovaSubAgents.Registry.clearForTest` — test seam only**
NovaSubAgents.kt:446-452, declared in its own text as a fixture seam. No production caller.
*On his phone:* no effect — dead in the shipped app.

**A20. Roster asset wrappers — `NovaRosterAssets.candidates` / `instructionsFor`**
NovaRoster.kt:443-447. No production call sites; the staffing path uses `assets.request` / `entries` / `execute` (NovaChat.kt:9666, 9676, 9700) and the core function directly (NovaRoster.kt:378).
*On his phone:* no direct effect — two dead convenience doors onto live core functions.

**A21. The bot seat's fence — `NovaBotSeat.validateSpec`**
NovaBotSeat.kt:103. Its only call site is inside `specFor` (:90), which itself has no production caller (see C1).
*On his phone:* the seat's safety fence (path escape, wall, key material) is never exercised in the shipped app.

---

## (b) FAKE RECORD — a record claims work or status that never runs

**B1. The engines tool's "start" — a RUNNING ledger entry for work never launched**
NovaEngineWiring.kt:343-346: `start` admits a ledger job and transitions it to RUNNING with the note "started from chat". No engine process, call, or job is launched by the handler (dispatch at NovaChat.kt:8091). The reply text does disclose it is "a ledger record holding the engine's seat", but the ledger — the record other surfaces read — stands RUNNING until he stops it. (The one honest exception: PLANNING jobs admitted by the plan gate at NovaEngineWiring.kt:162 are real — a plan is actually held and settled.)
*On his phone:* he is told an engine job started, and the ledger shows it RUNNING, while nothing runs.

**B2. The engine registry names five engines that do not exist**
NovaEngines.kt:64-99 (DESCRIPTORS) claims backings "NovaCreativeEngine (this build)", "NovaReasoningEngine (this build)", "NovaPlanningEngine (this build)", "NovaCodegenEngine (this build)", "NovaDeploymentEngine (this build)". No classes with those names exist anywhere in the source; the only occurrence of any of them is the string "NovaCreativeEngine" written as an `authoredBy` label at NovaEngineBrains.kt:441. The real machinery is NovaEngineBrains.planFor/reasonAbout (planning/reasoning) — and for codegen/deployment, the uncalled NovaEngineCodegen (A3).
*On his phone:* `engines list` presents 18 engines with named machinery behind them; five of those named machines were never built, and two of the five's actual cores are never called.

**B3. Bus pairing — "Paired" is recorded without contacting the PC**
NovaBus.kt:136-151: `pair` validates only format (endpoint starts http(s), code ≥ 4 chars), then writes `paired=true`, the code's hash, and an *empty* peerManifest. No network call of any kind. NovaChat.kt:10903 then reports "Paired with <name> at <endpoint>".
*On his phone:* any plausible-looking address plus any 4+ character code is announced as "Paired"; a wrong or dead PC is discovered only later, when a sync crossing fails.

**B4. TikTok's "Connected" — a status with no driver behind it**
NovaSettingsTikTok.kt:40-48: `doorState` reads CONNECTED purely from app-installed + accessibility-on, and :44 claims "Nova drives TikTok in its own app". There is no NovaTikTok driver, no tiktok tool (excluded at NovaConnectorTools.kt:41-50), and no other production file references TikTok's packages. Unlike Messenger/Instagram/Facebook — which have real driver files — TikTok has none. The page's only button is "Open TikTok in the store" when the app is missing (:81-97); its card's onConnect never opens Accessibility settings (:99-115).
*On his phone:* TikTok can show "Connected" while Nova cannot read, post, or do anything in TikTok.

**B5. WhatsApp's "Connected" — the same shape**
NovaSettingsWhatsApp.kt:40-48: CONNECTED = app installed + accessibility on, with the same "Nova drives WhatsApp" claim. No NovaWhatsApp driver, no whatsapp tool (NovaConnectorTools.kt:41-50), no other production reference to WhatsApp's package. Only a store button when the app is missing (:81-96).
*On his phone:* WhatsApp can show "Connected" while Nova has no road to act in WhatsApp at all.

**B6. Wallet "CONNECTED" — never verified, and nothing ever reads the credential**
NovaSettingsWallet.kt:135-136: a door reads Connected when any non-empty value sits in its vault slot; :142 feeds that into the Settings index pill count. No tool or other production code ever reads the stripe/link/shoppay/paypal slots (only the vault's slot-name map, NovaVault.kt:85-89, and the chat key-capture writer, NovaChatDoors.kt:550-570, reference them). The page itself admits it: "no payment can be charged from the phone in this build" (:247-253).
*On his phone:* he can make a Wallet door read CONNECTED, but the credential is never checked against the service and nothing in Nova can use it.

**B7. The self-maintain "candidate" APK does not contain the change it claims to test**
NovaSelfMaintain.kt:733-765: `harnessProjectFiles` returns only a project marker, a manifest, and a generated MainActivity that displays the report head; its comment (:729-731) claims the change set's sources join it "when the glue stages the project", but the door stages only those returned files (NovaSelfMaintainDoor.kt:461-477). The settled record also carries `candidateSha = ""` for a TEST_APK while the report renders a sha (:1013-1017; record at NovaSelfMaintainDoor.kt:475-488).
*On his phone:* a "CANDIDATE_READY" test APK installs beside Nova and shows a report screen — it does not run, or even contain, the changed code it claims to test.

**B8. A workflow's step is marked done before the workflow runs**
NovaChat.kt:10482: the "Workflow: <name>" step is emitted and `step.done()` is called immediately; the workflow is only submitted to the pool at :10491, and its steps run afterwards (NovaSubAgents.kt:553-590; NovaChat.kt:10495-10520).
*On his phone:* the steps feed shows the workflow step finished at the moment it starts; the real per-step results arrive later, in the run report.

---

## (c) DEAD CONTROL — a control, door, or record with nothing behind it

**C1. The bot seat — there is no execution function at all**
NovaBotSeat.kt is 125 lines containing only `specFor` (:73) and `validateSpec` (:103) plus private helpers. There is no run/execute/launch function, no ProcessBuilder, no call into NovaLinux. Its header (:14-17) claims "production execution rides NovaLinux's standing job road", but `specFor` has no production caller and nothing ever hands a SeatSpec to any interpreter.
*On his phone:* a bot can never actually run its Python/JavaScript script. "Seating" a bot produces, at most, a validated spec object that is never built and never executed.

**C2. Call-handling modes — a preference nothing can ever activate**
NovaSettingsVoices.kt:93-105: tapping a mode (Off / Unknown / Busy / All / VIP / Manual) only stores `callHandlingMode`. Activation requires a `verified` flag: NovaCallHandling.kt:41-42 `activeMode` returns null unless verified, :46-47 `canActivate` likewise — and `callHandlingVerified` is never written anywhere; its only occurrence in the source is the read on the settings page itself (NovaSettingsVoices.kt:88). No telephony code calls `activeMode` outside the settings rendering. The page discloses this ("No call-handling mode is active"), but no verification road exists.
*On his phone:* he can tap any of the six modes and store a preference that will never take effect; no incoming call is ever handled in any mode.

**C3. Addressing a bot in the group room — the line goes nowhere**
NovaGroupChat.kt:449-453: `addresseeOf` designates a bot speaker for "@<bot name>" and name-prefix lines. But in `postGroupMessage`, the `bot-` branch only writes a journal entry — "no run was launched and nothing was authored for it" (NovaChat.kt:10134-10140). No subtask, no seat spec, no reply is appended to the thread.
*On his phone:* he types "@Fetch …" in the room and gets silence — no bot answer, no explanation in the thread; the only trace is a journal entry he doesn't see.

**C4. Nova's group-room seat is toolless by construction**
NovaChat.kt:10072-10090: `ensureGroupNovaSeat` defines her seat with the instruction "This seat has no tools and runs nothing — it is a voice in the conversation, nothing more", running through the read-only worker door (:9857-9865). (Disclosed in the source; listed because it bounds what the room can do.)
*On his phone:* "Nova" in the group room can only talk; she cannot do, fetch, or check anything from inside the room — real work has to happen in the main chat.

**C5. Sub-agent stop — round-boundary only**
NovaSubAgents.kt:425-430: `Registry.requestStop` only sets a flag, checked at a worker's next round head (NovaChat.kt:9902-9905). A worker mid-round or mid-tool-call is not interrupted, and the run layer infers "stopped" only if some result text contains "was stopped before it finished" (NovaChat.kt:10457-10459).
*On his phone:* "stop" on a sub-agent run takes effect only when the current round ends.

**C6. The "Her gates" records card — seven gates named in Permissions with no switch**
NovaSettings.kt:1207-1245 (the records card): Account lock, Promotion gate, Blocker family, Law-book PIN, Approvals, App lock, Watchdog — each named with "no switch governs it". This is disclosed honestly on the page, and the underlying machinery varies: the watchdog's machinery IS wired into turns (NovaChat.kt:7873 `enforceAnswer`, :8047 `enforceCall`), the account/app lock is NovaLogin standing as shipped, the law-book PIN machinery is real (NovaAgentPerms, used at NovaSettingsAgents.kt) — but the promotion gate has no submitter (A8) and the bot money fence (NovaBotRegistry.kt:233) can never run because filing has no caller (A1).
*On his phone:* seven of the eleven named gates cannot be flipped from Permissions at all; four switches (Shell, Own-package, Money lock, Swarm gate) are the only ones in his hand.

**C7. The build loop — record-keeper for phone automation only**
NovaBuildLoop's only production driver is NovaAutoRun: start (NovaAutoRun.kt:591-597), recordStep (:545), finish (:755-763), recordPlan (:2048). No caller exists in the chat turn loop, the shell/build doors, or NovaLinux; it executes nothing and retries nothing.
*On his phone:* the "build loop" (plan → steps → diagnose-on-failure → re-check) exists only around `phone_batch` automation runs; app-building in her Linux gets none of it.

---

## (d) STUB — a canned or placeholder result instead of the work

**D1. Live voice — there is no WebRTC engine in the build**
NovaLiveService.kt:427: `fun nativeEngine(): NovaRealtimeClient.Engine? = null` — the only engine source always returns null. The non-loopback path refuses at NovaLiveService.kt:252-263 ("no WebRTC engine is bundled in this build"), and NovaRealtimeClient.kt:27-39 states the native org.webrtc engine is NOT vendored; `start` with any non-loopback engine reports ERROR "no WebRTC engine bundled".
*On his phone:* tapping the phone/call icon starts nothing real. Only the Settings loopback self-test (NovaLiveService.kt:250; NovaRealtimeClient.kt:343 `startLoopback`) shows the pill/transcript flow — with no provider call behind it.

**D2. Screen capture inside a live session — a note instead of a capture**
The registry handler (NovaToolRegistry.kt:408-424) only records a pending request (NovaLiveCapture.kt:92). The activity tick that consumes it handles camera for real, but for screen it only posts a note: NovaMainActivity.kt:4425-4431 — "Screen capture was requested inside the live session — the screen-share flow completes it on your phone." No MediaProjection / createScreenCaptureIntent code exists anywhere in the source. (Doubly unreachable: its only requester is the never-dispatched registry, A4.)
*On his phone:* a screen capture/share inside a live session never captures anything; he sees a note claiming a flow will complete it.

**D3. The Wallet connect flow — login pages that can never hand a credential back**
NovaSettingsWallet.kt:184-246: Connect opens the services' plain login pages (dashboard.stripe.com/login, link.com, shop.app, paypal.com/signin — :92-117) with a `redirect_uri`/`state` appended. None of those login pages is an OAuth endpoint that returns a credential to `com.nova.agent:/oauth2redirect`, so the flow can only complete if a credential arrives some other way.
*On his phone:* the Wallet connect flow can be walked through without ever connecting anything (see B6).

**D4. Group-room fan-out — every seat gets the identical task**
The unaddressed fan-out is real model work, but `fanOutTask` is built once (NovaChat.kt:10107) and the same task text is added for every shape (:10148-10152); seats differ only by their shape document, never by a per-member assignment. (Scope limit rather than a pure stub — listed because the room presents members as if each had a part.)
*On his phone:* all room agents answer the same prompt in their own persona voice; nobody is given a distinct part of the job.

---

## (e) BROKEN CHAIN — wired, but a link it depends on is absent

**E1. LOOP RECOVERY never sees Linux work — the 8-times loop, traced to its root**
The streak Tracker is per-turn state (NovaLoop.kt:367; NovaTurnContext.kt:354) and there is exactly **one** production call to `Tracker.note(...)` in the whole tree: NovaChat.kt:7119, in the main chat round loop, fed one model-issued tool call at a time. A Linux job is **one** such call: `runShellTool` submits one script (NovaChatDoors.kt:5367, submit at :5491), polls it, and returns one result string (:5297-5329). Everything inside that script — every command, compile attempt, edit and retry inside her Linux — collapses into that single result and a single note. `NovaStepEngine.closeCall` (NovaStepEngine.kt:72-127) only renders a display step and never feeds the Tracker; NovaLinux.kt contains no reference to NovaLoopRecovery at all.
Four shipped mechanisms then split or erase even the streaks that do form:
1. **Target-key instability** — NovaLoopRecovery.kt:167-188: for a shell command naming no file token, the target is `"cmd:" +` the first 120 chars of the command itself. A differently-worded retry is a *different target* with its own streak and can never reach `FAILURE_STREAK_LIMIT = 2` (:96).
2. **Self-inflicted "progress"** — :579-588: on a failure, if any named file's hash changed during that one call, the streak resets. `stateFilesOf` (:233-245) includes instrument files (.log, .patch…), so a failing build that writes anything it names reads as progress every time.
3. **Moving-error "progress"** — :579-588 again: when no file state is measurable, a failure whose identity differs from the last one resets the streak. `recoveryFileHash` (NovaChat.kt:9460-9481) resolves paths only against her Linux home, her source dir, or the process cwd — a file inside a project subfolder (e.g. `~/projects/<project>/…`) named by a relative path resolves to nothing, so Linux project work normally lands in this fallback, and a build error that moves line-to-line resets the count forever.
4. **Wall-classified results never count** — `note()` returns Continue immediately for wall/refusal results (:511-513), and NovaTurnWall.kindFor scans the *whole* result text (NovaTurnWall.kt:243-345) — a shell output tail containing "permission denied" (:319-321) makes the failure a wall, invisible to the Tracker. Symmetrically, a shell result beginning "Shell command finished" is never a failure at all (NovaLoopRecovery.kt:306), whatever its output says.
Roads that bypass the note entirely: the OpenCode provider turn (NovaChat.kt:5778-5835 — no Guard, no Tracker), group-room OpenCode steering (:10207), reaction calls (:6549), roster-worker calls (:10990-11033; shell is also excluded from the worker subset, :11040), and the internal loops inside single calls (NovaSelfDrive.kt:596-718).
*On his phone:* Nova can circle inside her Linux — inside one long script, across differently-worded shell retries, across turns, or on the OpenCode road — indefinitely, and the 2-failure pivot never fires. This is exactly the 8-times loop he reported on 2026-12-02.

**E2. The bot road cannot complete at any link**
Three independent breaks, any one of which is fatal:
- **No execution** — the seat has no run function (C1).
- **Language mismatch** — `interpreterFor` serves only "javascript"/"js"/"node" and "python" (NovaBotSeat.kt:56-62), and `specFor` returns null otherwise (:74); every founder design is built with `language = "script"` (NovaBotRegistry.kt:503, used by all six founders :511-607). Even if `specFor` were called, it would return null for every founder.
- **Triggers are never read** — bot records carry trigger strings ("a text, an email, or a missed call lands", NovaBotRegistry.kt:527; "storage crosses the size line…", :544), but nothing in production reads `BotRecord.trigger` to fire a bot; a bot's RUNNING state is only a string written into record.json by `transition` (:335-351).
*On his phone:* no watcher, sweeper, fetcher, backup or checks ever happens. The bot system is record-keeping with no road to work.

**E3. Bot DMs — no message road exists**
NovaGroupDm.kt:82-89: `isDmMember` returns true only for Nova and defined agent shapes; bots are not in the set, and the file's own header (:42-49) states a bot's seat "is spec-and-validation machinery with no message road in the shipped source". `postGroupDmMessage` returns immediately for a non-member (NovaChat.kt:10241).
*On his phone:* there is no way to DM a bot; a bot never sends or answers a direct message.

**E4. The unified card registry — a renderer with no producer**
Build 33's §CARDS registry renders a unified `{kind, payload}` rider on messages (NovaMainActivity.kt:9316-9321 and :9661, via NovaCardRegistry.render). Nothing in production ever attaches that rider: the only `put("card", …)` calls are NovaBookDoor.kt:105 and NovaJobCardDoor.kt:37, which are different rider shapes for other cards.
*On his phone:* the 11 unified card kinds (decision, day, list, preview, live, schedule, secure entry, approval, map, product, flight+hotel) can only appear if a rider is posted — and no road posts one.

**E5. Build 34's live/call backend — no address can ever be configured**
The backend URL is a settings key defaulting to empty (NovaLiveStream.kt:59 `BACKEND_URL_KEY = "liveBackendUrl"`; :107-108 `backendUrl()` returns `optString(..., "")`). A whole-source search found no writer of `liveBackendUrl` and no caller of `NovaCallSession.storeDeviceToken(...)` (NovaCallSession.kt:78). The guards then refuse: NovaRealtimeClient.kt:285-290 (blank backend → "live backend not configured"; blank token → "no device token — pair the backend first") and NovaLiveStream.kt:233-237.
*On his phone:* even if an engine existed (D1), /v1/session, /v1/chat and the SDP exchange (NovaRealtimeClient.kt:488, :526) point at a backend that is not configured and cannot be paired from any shipped surface. Build 34's Live + Call system cannot run end-to-end in the shipped app; the call server also still needs his host and a Twilio number, which are outside the app.

**E6. The swarm gate does not cover the roads it claims**
NovaSwarmGate.kt:5-11 states the discipline: "every worker result … first goes to a different worker". `verifyParts` is genuinely invoked — with real verifier model runs — on exactly two roads: automatic roster staffing (NovaChat.kt:9753-9770) and the explicit `adversarial_verify` tool (NovaChat.kt:10862-10872). Neither `launchPartsRun` (invoke_subagent / swarm / group fan-out / DM runs) nor `launchWorkflowRun` calls it; those settle straight into the registry (NovaChat.kt:10460-10468).
*On his phone:* results from a swarm he asked Nova to run, and every group-room/DM answer, stand unverified regardless of the Swarm gate switch in Settings.

**E7. Self-update "verification" — no signer check, hash optional**
NovaUpdate.kt:132-137: `judgeStaged` checks only package name + versionCode. The package info is read with no signing flags (:397-399, `getPackageArchiveInfo(path, 0)`). The expected hash is optional — :416 `expectedSha256: String = ""`, tool arg :705 — and settle fails on hash only when one was supplied (:497-498). It then reports success at :509: "Fetched and verified: … it is a newer Nova (version $vc)…". The fetch/install road itself is reachable (NovaChat.kt:8256; NovaMainActivity.kt:1977).
*On his phone:* an APK with Nova's package name and a higher versionCode, from any URL the model supplies and signed by anyone, is staged and announced as "verified". A wrong-signer file is stopped only later, by Android's installer, at his install tap — not by Nova's own check.

**E8. The PC link — paired, but the held connection carries no work**
Pairing, health and presence are wired (NovaLink.kt:702 `pairFromCode`, :865 `checkNow`). After the hello, the watcher discards everything: NovaLink.kt:592-609 — "answers pings, discards later frames" / "text/binary after hello: held, not carried in this build". `sendFrame` (:559) is only ever invoked for pong (:450, :603) and close (:638) — never with a work payload. No turn code sends over NovaLink; NovaChat only reads its state (:7615). (Contrast: OpenCode steering does cross — NovaOpenCodeSeat.kt:533-534 — and is not listed.)
*On his phone:* the PC can show as paired/connected, but Nova cannot send a job, file or instruction to the PC, nor receive work from it, over this link.

**E9. Video generation — every job is born parked, and nothing can move it**
NovaVideoJobs.kt:93-94: every chat-filed job is created with status `STATE_AWAITING_GPU_SEAT` and seat reasons "no GPU seat is reachable from here" / "the LTX-2 weights are not downloaded on a seat" (filed by `fileMake`, :361). `transition(...)` (:126) has no caller outside its own file, so nothing in the app ever moves a job to GENERATING/RENDERING; no GPU-seat/LTX client exists in the source. Minor fake-record note: :368 journals the filing under status "queued" although the job is awaiting a seat. (Delivery is different: NovaVideoPage.kt:53 does call NovaVideoDelivery.scanDownloads, so a clip produced outside the app and dropped in Downloads can be ingested.)
*On his phone:* "make me a video of…" files a job that stands at awaiting_gpu_seat indefinitely on the Video tab; approving its gates renders nothing.

**E10. MCP — no stdio transport**
NovaMcp.kt:30-33 states it in the file itself: "There is NO stdio transport in this build: a server she can use is one with an http(s) endpoint". The HTTP road is wired and dispatched from turns (NovaChat.kt:8918, 8939, 8959; JSON-RPC POST at NovaMcp.kt:306-343).
*On his phone:* an MCP server that runs as a local command (the common `npx …` stdio form) cannot be added or used at all; only a server already serving an http(s) URL works.

**E11. Spotify, Dropbox, YouTube, X — the credential road depends on a baked client ID that this tree's build does not contain**
All four doors are OAuth-only over the baked-client map (NovaBakedClients.kt:56-61 reads `NovaBakedClientData.CLIENTS`), and this tree's generated `build-out/build/gen/NovaBakedClientData.kt:12-14` is `mapOf()` — empty — while the sibling key file did receive injected keys. With no client ID the doors honestly read NOT_CONFIGURED and launch nothing, and none of the four has a fallback road:
- Spotify — NovaSettingsSpotify.kt:99-100, connect driver :388-390 launches nothing; tool refuses pre-network at NovaToolSpotify.kt:964-965. (Contrast GitHub's PAT-paste road, NovaSettingsGithub.kt:414ff.)
- Dropbox — NovaSettingsDropbox.kt:201 ("no Dropbox app key is baked in, so there is no sign-in road to offer"), :315 (`connect()` silently returns when `!hasClient()`); NovaToolDropbox.kt:515-516.
- YouTube — NovaSettingsYouTube.kt:31-32, :43, :51; NovaOAuthDoorEngine.kt:110 (NOT_CONFIGURED plan), :228 (connect launches nothing).
- X — NovaSettingsX.kt:31-32, :43, :51; NovaOAuthDoorEngine.kt:110, 228.
*Caveat:* this item rests on the generated file in this tree's build-out; if a later bake injected the client IDs, this item drops. The production source alone cannot settle it — marked accordingly.
*On his phone (if the empty map is build 34's):* all four services refuse as not connected, and their connect flows dead-end at "not configured in this build".

**E12. Self-maintain's compile leg — the staging link is absent**
NovaSelfMaintain.kt:435-439: `compileScript` requires `$WORK/src/<files>`, `$WORK/compile-list.txt` and `$WORK/compile-list-abs.txt` and fails at step 0 without them; its header (:413-415) says "the glue" stages them. No glue does: NovaSelfMaintainDoor.build writes only `compile.sh` into the work root (:390-395), and `prepare` writes changed files to `work/<path>`, not `work/src/<path>` (:258-265). `compile-list` appears nowhere else in the tree.
*On his phone:* every closed-set `self_maintain build` fails its compile with "compile list missing or empty" — the compile-check link of the self road never runs.

**E13. Self-evolve's crossing refuses a run that passed its compile**
NovaSelfEvolve.kt:204-212: `legsFor` maps only `"CLOSED_SET"` → `"PASS"` and passes any other verdict through unchanged. A successful door build settles with verdict `"CLOSED_PASS"` (NovaSelfMaintainDoor.kt:479, 497). `crossingProblems` then rejects it — "only a passed compile or an honest open wall may cross" (NovaSelfEvolve.kt:268-270) — and `crossingFailure` gates compose/pipeline/build on that (NovaSelfEvolveDoor.kt:227-231).
*On his phone:* only OPEN_WALL (uncompiled, source-only) runs can ever cross; a run that actually compiled is refused by self_evolve. (Compounding E12: CLOSED_PASS is in practice unreachable through the door anyway.)

**E14. The self roads end before signing and installing — by construction**
Trace: edit = a working copy beside the library, the library never written (NovaSelfMaintainDoor.kt:258-265); compile-check = E12; package = a source zip (:492-505) or a harness APK under the foreign namespace `com.nova.built.selfmaintain.*` (NovaSelfMaintain.kt:81-85, 675-680). Sign = absent — "no action produces an APK of Nova or touches her lineage key" (NovaSelfMaintainDoor.kt:41; :20-24). Self-evolve's self-build is real staging plus a full toolchain script (NovaSelfEvolveDoor.kt:640-690) but its output is explicitly unsigned (NovaSelfEvolve.kt:1263, 1270-1271). `verify_return` judges a returned, workshop-signed package (NovaSelfEvolveDoor.kt:830-947) and then stops — its success text says only "It may ride the ordinary update road"; there is no install call in the door.
*On his phone:* Nova can prepare changes and build an unsigned package, but she can never sign or install herself; a finished self-update still requires the workshop signature and his manual install tap. (This matches the standing debugging settlement; it is listed because the doors present a road that ends there.)

**E15. Self-maintain `prepare` refuses her own source in the shipped default state**
NovaSelfMaintainDoor.kt:230-236: `prepare` calls `refuseOwnPackage` for every change and files nothing on a hit (predicate at NovaSelfMaintain.kt:211-228; a settled own-package candidate is also branded a forgery at :956-963). The check is on the file's `package` declaration — every Nova source file declares `com.nova.agent` — and the governing switch defaults to standing (NovaGateSwitches.kt:65-66, read at NovaSelfMaintainDoor.kt:232). The seam IS wired to his Permissions switch; in the switch's shipped (standing) position the road refuses essentially any real change to Nova's own code before filing anything.
*On his phone:* with the switch as shipped, `self_maintain prepare` refuses Nova's own code by default; he must stand the own-package switch down first — and E12–E14 still apply after that.

**E16. WhatsApp's card spec carries TikTok's identity (latent)**
NovaSettingsWhatsApp.kt:100 declares `connectorId = "tiktok"` inside WhatsApp's own CARD_SPEC. The card's connected phase resolves its Disconnect button through `NovaConnectors.tile(spec.connectorId)` (NovaConnectorCard.kt:363), so a WhatsApp card looks up the TikTok tile. No visible break today only because both tiles carry `disconnect = null` (NovaConnectors.kt:95-96).
*On his phone:* nothing today; the WhatsApp card is wired to the wrong connector identity and will misbehave the moment either tile gains a disconnect, or any other consumer trusts `spec.connectorId`.

---

## Counts

- **(a) NO CALLER:** 21 items (A1–A21)
- **(b) FAKE RECORD:** 8 items (B1–B8)
- **(c) DEAD CONTROL:** 7 items (C1–C7)
- **(d) STUB:** 4 items (D1–D4)
- **(e) BROKEN CHAIN:** 16 items (E1–E16)
- **Total: 56 items.** One cluster (E11) is marked as resting on this tree's generated build-out file; everything else is settled from production source alone.

## The five most serious

1. **Loop recovery never sees Linux work (E1)** — the pivot that was supposed to stop her circling cannot fire on the road where she actually loops; the root cause of the 8-times loop is now traced line by line.
2. **Bots cannot run at all (A1, C1, E2)** — founders never filed, no lifecycle caller, no execution function, founders' language unservable, triggers never read. The whole bot system is record-keeping.
3. **Build 34's Live + Call cannot run (D1, E5, A5–A7, C2)** — no WebRTC engine bundled, no backend address can be configured, call records have no producer or consumer, call-handling modes can never activate. The build's headline system is machinery without a road.
4. **Self-update "verification" checks no signer (E7)** — an APK with her package name and a higher versionCode, from any URL and any signer, is announced "Fetched and verified"; only Android's installer stands behind it.
5. **The engines present running work that isn't (B1, B2, A3)** — "start" writes RUNNING with nothing launched, the registry names five engines that don't exist as classes, and the codegen/deployment cores are never called. Planning and reasoning are real; the rest of the registry's face is not.
