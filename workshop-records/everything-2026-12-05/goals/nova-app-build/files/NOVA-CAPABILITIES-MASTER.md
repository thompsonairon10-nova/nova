# NOVA — MASTER CAPABILITY DOCUMENT

**The application as it exists today: Nova v15.5.5 (vc92), frozen 2026-11-19.**

Compiled under the owner's MANDATORY ADDITION (2026-11-19 01:09 EST): live
app inspection before documentation updates. The frozen application is the
source of truth; this document was written from a fresh inspection of the
frozen tree + shipped binary (`~/workspace/nova-vc92/audit/APP-INSPECTION-V1555.md`
+ its four part files), cross-checked against `FENCE-RECORD-VC92.md`,
`BUILD-REPORT-VC92.md` and `SELF-HEAL-REPORT.md`. Where a bundled document
and the code disagree, this document states the **code** truth and names
the disagreement (§11).

**Status key — nothing is claimed beyond its evidence:**
- **IMPLEMENTED+TESTED** — in the shipped code, wired, and proven by the
  frozen build's central battery (75 suites, 4,859 PASS, 0 not-ok) or an
  equivalent fixture of record.
- **IMPLEMENTED, DEVICE PROOF PENDING** — in the shipped code and wired;
  the proof that closes it can only happen on the owner's phone (named).
- **PARTIAL** — a real part ships; the rest is named.
- **NOT IMPLEMENTED** — not in the app. Named so no document can imply it.
- **UNVERIFIED** — static inspection cannot settle it; the settler is named.

**The build:** `~/workspace/Nova-v15.5.5.apk` — 43,652,763 B, MD5
`32459902b99e93fdae8497188945dc30`, SHA-256
`84f22dadb3c1bdc5e734180d78f0356b3a0dbb92d65f06de48007d247899e2e4`,
versionCode 92 / versionName 15.5.5 / targetSdk 35 / minSdk 26, signer =
the lineage cert `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`.
Package `com.nova.agent`. Phone Nova is standalone and unpaired — no PC
connection exists in any build. **[Superseded in part by vc102
(2026-11-19): the connection to her computer face is restored by the
owner's order of 2026-11-19 — see §1's connection row. The sentence
above stands as the vc92-era record it was written as.]**

---

## 1. Face, tabs, navigation

| Capability | Status | Evidence / note |
|---|---|---|
| Tabs: Chat · Ideas · Goals · **Feeds** | IMPLEMENTED+TESTED | Single definition `NovaPanelLogic.TAB_IDS`; Feeds is the owner-ordered RSS/social reader (vc79 line), not an authored editorial Feed. **vc94 Order 15 (shipped v15.5.7):** the Feeds surface is rebuilt to the Feed card form of record — every story a card: source + short relative age ("1 hr"), headline whole and unwrapped, the story's own image where the source provides one (never a substitute), a summary that is the curation brain's or the source's own description, an info line, thumbs up/down recorded and fed into the next curation, and Discuss opening a chat seeded with the story. Feeds component document (`assets/docs/feeds.md`) created in the same build. On-device rendering of remote story images is DEVICE PROOF PENDING |
| Library tab/page | NOT IMPLEMENTED | Removed vc78; no route or screen exists. (A skills-shelf query source named "library" is not the surface) |
| Singular "Feed" (the removed machinery) | NOT IMPLEMENTED | Removed by owner order 2026-11-14; stays out |
| Her page — Identity pane (name, live status, identity/SOUL/MEMORY editors, profile door) | IMPLEMENTED+TESTED | One pane, one pill; stored non-identity panes coerce to Identity. **Owner order in flight (vc94 Order 9, 2026-11-19):** the MEMORY card comes off her page (Memory lives in Settings; the store is untouched) and her page shows the SOUL as documented in her soul, read-only, with NO edit option — lands with vc94 |
| Monitor pane / Monitor page | NOT IMPLEMENTED | Deleted entire in vc92 — 0 hits in tree and APK dex. Non-surface residues only (theme tokens, a step icon, a removal-record doc) |
| Composer (flat pill, + attach Camera/Photos/Videos/Files unfiltered, mic→SEND, Send→STOP) | IMPLEMENTED+TESTED | Unchanged from v15.5.4 |
| Chat Open menu (top-right icon) — exactly three rows: Share · Download · Branch | IMPLEMENTED+TESTED | `NovaChatExport.kt`; Share = share the chat, Download = export (PDF/TXT/MD/DOCX, secret-scanned), Branch = fork to a new side chat. **Branch carry, as shipped in v15.5.7 (vc94 Order 11, corrected): the branch carries ONLY the source chat's last message** (deep copy), is titled "(branch)", becomes the active chat, and the original is untouched — the v15.5.6 full-history copy is superseded |
| Chat actions in the left panel (per chat): Rename · Delete (long-press also: Clear messages · Compact) | IMPLEMENTED+TESTED (as shipped in v15.5.7) | Branch is NOT a panel action — it lives in the chat Open menu. **vc94:** the panel's Share row is OUT (Order 8; the chat-header Share and per-message Share stand — whether the Open menu's Share is also meant remains an open question put to him, card untapped), and the panel's adjustable drag handles are OUT (Order 10); the panel keeps its set size and slide/dismiss. **vc104 (v15.5.17, 2026-11-19, Scope C — the owner's 18:24 EST amendment "it should come out regular"):** the handle removal of vc94 stands verified in the tree (the tree's only live drag handler is the terminal's), and this build finishes the size half the removal left behind — a width dragged before vc94 could still be stored and survive forever, so the stored LEFT size now normalizes to `LEFT_DEFAULT` (272dp) at decode and the panel always opens at its regular size. LEFT only: the bottom (terminal) dock's decode, grip and size behaviour are untouched. DEVICE PROOF PENDING — the settler is the panel opening at its regular size on his phone |
| Model picker (own bar, native sheet, pin/hide curation) | IMPLEMENTED+TESTED | Hidden entries reappear in search |
| Nova router (picker entry labelled Nova) | IMPLEMENTED+TESTED (code level) / DEVICE PROOF PENDING for the live route | **vc101 (v15.5.14, 2026-11-19):** the router is hers — chosen in the picker like a brain, labelled **Nova**; behind it one door (OpenRouter, the models' source) serving all seats through the one upstream route, and one key held in her vault in its own slot, separate from the existing OpenRouter provider's key (that provider stands as it was, a peer with its own key and list — the router is not it). Four seats, by the owner's routing table of record (2026-11-19): planning → the MiMo seat; coding, debugging, tool calling and everything else → the Ember seat (the working seat); phone automation → the Sol seat; call and voice talk back → the Spark seat, standard tier (both halves of a spoken conversation, never mixed; the contributor variant is wired nowhere — it is paid for with training rights over what is said, and her calls carry her memory of him). The seat set is pinned in the catalogue as the router's set. **No substitution:** a dearer or cheaper seat is never swapped in silently — the routing is the owner's cost design; a failed router call falls back to her local model, announced, with the failing seat and the provider's own error named — never another seat, never another cloud provider. **No-key refusal:** the entry stands in the picker, but picked without its key it refuses plainly and runs nothing; one can-run predicate (a saved router key) is read by picker and dispatch alike. Her other providers and her local brain are untouched; the router governs only its own route. Component document: `assets/docs/router.md` (new in vc101). DEVICE PROOF PENDING — the live route (real calls in each seat, with a real key, on his phone) is not proven yet |
| The connection to her computer face (Tailscale road) | IMPLEMENTED (phone half, vc102 / v15.5.15) / DEVICE PROOF PENDING | **vc102 (v15.5.15, 2026-11-19):** owner order 2026-11-19 (card tap, after the vc73 no-link position was put to him plainly): a real Tailscale connection built into Nova, the IDE record to match. Transport: the phone's official Tailscale app (no embedded VPN). Target found by name (`desktop-tsl2l30`, MagicDNS, live-resolved, confirmed by reaching); pairing by QR scan of the computer's `NOVA1-` code (payload per the IDE record: v/h/p/s; the secret vault-stored, only its SHA-256 ever presented). Door: hand-rolled WebSocket client to the computer's link server (port 17655), presence = the held connection. Channel scope in this build: pairing, discovery, state, presence. NOT IMPLEMENTED in this build: PC jobs both directions, live steps from the PC, Monitor, takeover, PC terminal — defined in the IDE record, named in `assets/docs/connection.md`. The pair has never run live: DEVICE PROOF PENDING until his phone reaches his PC on his tailnet |
| Themes Dark / Light / System | IMPLEMENTED+TESTED | **vc99 (v15.5.12, 2026-11-19):** her two themes are tokenised from one token source — her light theme (background and primary surfaces #FFFFFF, secondary surfaces #F7F7F8, dividers #E5E5E5, charcoal text, user messages on subtle light-grey, primary buttons charcoal with white text) and her dark theme (background and primary surfaces #212121, secondary surfaces #2F2F2F, elevated panels #303030, dividers #424242, soft white text, user messages on #2F2F2F, primary buttons light with dark text). System = live device-night read; switching rebuilds the whole face at once with no restart and the preference is saved per account; the old accent presets are retired — chat colours come from the theme alone. Component document: `assets/docs/themes.md` (new in vc99). DEVICE PROOF PENDING — the themes are proven only when they show on his phone |
| Her IDE face (computer body) — layout | SPEC OF RECORD (owner order 2026-11-19) | She IS the IDE on the computer — one Nova, two bodies, never a separate product. **Layout law (2026-11-19): her IDE face is laid out like Nova on the phone** — same four tabs Chat/Ideas/Goals/Feeds in the same order, chat as the home face (her mark high, messages underneath, composer fixed, panels resize and the chat bar never moves), steps/thinking in the exact law form, her terminal/files/memory inside as her own surfaces arranged off the chat, the vc99 premium theme tokens on both bodies, one documents set + one memory + one personality across both bodies. Spec of record: `files/NOVA-IDE-LAYOUT-SPEC.md`. The PC build is the owner's (his 2026-11-18 call: Muse builds no PC builds; he runs the PC side with Codex) — no Muse build is chartered. Her in-app document for the IDE face (`assets/docs/ide.md` + its index entry) **ships in vc100 / v15.5.13**, carrying the package: the exact-copy rule, the identical layout and steps/thinking, the computer necessities that stay (her terminal inside the IDE, self-install with terminal registration, her computer surfaces), the one exception (the phone builder tool is not copied — its function there is her own terminal inside the IDE), the storage rule (her logs, journal, archive, snapshots and exports on that body live in the computer's file storage), the 100-agent roster and all three loops (debugging, app-building, coding) named in, and her personality identical — one documents set, one memory, one personality across both bodies — with the honest status that the IDE face is a design/spec of record and the computer build is the owner's |
| Floating logo over the thread | IMPLEMENTED+TESTED (vc94, as corrected) / DEVICE PROOF PENDING (owner's scroll test) | Messages flowing UNDERNEATH the floating logo is the intended design and stays. **vc94 Defect 1 as corrected by Order 13 (shipped v15.5.7):** the NEW logo of record (owner's 2026-11-19 artwork, background removed, glow preserved) at reference-avatar size (40dp), box equal to the emblem (1043×711 aspect), placed HIGH at the shipped 52dp top margin — the pulled-up preview the owner approved "Perfect" (2026-11-19 08:15 EST) is the reference of record. NO thread-layout change (an interim viewport reserve was removed pre-freeze on his correction). Her self-watch exempts the correctly sized mark by identity and still faults every other overlay, aggregated per defect |
| Chat thread scroll — bottom pin | IMPLEMENTED+TESTED (vc96, code level) / DEVICE PROOF PENDING | vc94's settle pin (two consecutive equal heights, 12-pass cap) FAILED the owner's device verdict in v15.5.7: her finished message grows in place for up to 5 s with no render, and the pin died on the first plateau, leaving the thread short of the bottom. **vc96 (v15.5.9, 2026-11-19):** following is a state — persistent layout-change listeners on the message list and the scroll view re-pin on ANY height change while following; no cap, no settle window; the pin ends only when he scrolls away (>48dp) or the view is destroyed; the bottom dock's 280ms height animation is covered the same way; the keyboard one-shot pin race is removed |
| Panel tab glow | IMPLEMENTED+TESTED (vc96, code level) / DEVICE PROOF PENDING | The vc93 fix FAILED the owner's device verdict in v15.5.7: it compared the rendered tab against the live screen, which is always "chat" while the dock is up, so the glow could never follow the remembered tab. **vc96 (v15.5.9, 2026-11-19):** the panel derives its selected tab from the remembered tab alone (`NovaPanelLogic.selectedTab`); landing on Chat no longer overwrites the remembered tab; tapping a side chat or starting a new chat writes the remembered tab to Chat; the render policy re-renders the dock whenever the remembered tab differs from what is rendered |
| Panel Search pill | IMPLEMENTED+TESTED (vc96, code level) / DEVICE PROOF PENDING | In v15.5.7 the pill's label was squeezed from both sides by two weights (pill and label) and, at the shipped dock width (272dp stored, 271dp fitted on the owner's 411dp-wide phone), its slot fell below the ~53dp "Search" needs, wrapping it letter-by-letter ("Se/arc/h"). **vc96 (v15.5.9, 2026-11-19):** the label sizes to its content on one line with an ellipsis guard (the guard the tab rows and side-chat titles already had); 12dp of dead inset reclaimed (row overhead 220dp → 200dp); the pill keeps its stretch (design preserved); the dock header "Chats" caption carries the same one-line guard. Honest envelope: at font scale 1.5 the label ellipsizes rather than stacks; the row never breaks |
| Terminal panel (bottom dock) — layout + the `/term` chat door | IMPLEMENTED (vc104 / v15.5.17, code level) / DEVICE PROOF PENDING | **The defect, of record:** on the owner's phone (device report 2026-11-19 18:22 EST, screenshot of v15.5.16) the summoned terminal showed its header and a clipped control bar and NO command input line anywhere. Root cause (vc104 Phase 1 inspection, file+line chain in the lane's track reports): summoning forces landscape, where the dock row is ~224–257dp, and `NovaLayoutState.fit()` capped the bottom dock at `rowH − CHAT_MIN_H(160)` → a fitted dock of ~64–97dp against the panel's ~151dp of non-yielding rows (grip 24 + header 40 + control bar ~33 + input row 54) — the weighted output collapsed to 0 and the fixed rows were laid out past the root's bottom edge and clipped; the input row existed in code the whole time. `BOTTOM_MIN = 120` was itself below the fixed-row total (never re-derived after vc70/vc93 grew the rows), so the defect was reachable in portrait at the drag minimum too. **vc104 Scope A fixes it at the cause:** one constant of record, `BOTTOM_USABLE_MIN_DP = 200` (the fixed rows + a 48dp minimum output viewport; a fixture sums the panel's real row heights against it so it cannot drift silently); `fit()` floors an OPEN bottom dock at `min(200, availH)` — the summoned panel outranks the chat reserve and the scrolling chat thread yields; `BOTTOM_MIN` rises to the same floor and persisted 120–199dp sizes heal at decode. Two named legs complete it: the IME-hide legs stand down while the terminal's own input field holds focus (before this build, tapping the field raised the keyboard and hid the dock — the panel could not be typed into even correctly sized), and the pending-ask card stands down while the bottom dock is open (it overlays the input row's band; it returns the moment the dock closes; vc102 Scope C behaviour otherwise unchanged). **vc104 Scope B — commands from chat, one terminal two doors:** `/term <command>`, intercepted at the head of `NovaChat.sendUser` beside `/model` and `/key` (`/term` alone → a one-line how-to, nothing runs; `/term ` / `/term:` → the remainder verbatim is the command; an unmarked line, however command-like, never executes — plain chat never runs; a marked line is never stored as a chat message and never reaches the brain). The door runs through the panel's own session door (`NovaTerminalPanel.runExternalCommand` / `recordExternalSettled`): same Termux bridge, same tracked cwd, same one-at-a-time slot, same history — a chat run stands in the panel's record with its prompt and output, indistinguishable from a panel-typed run; the panel-local `clear`/`help` behave the same, and the `nova` hook is NOT offered to chat lines (panel-only). Gates: NovaPermDoor only, exactly as the panel (diagnosis first at NO_PERMISSION; no grant, no run; NovaGate NOT added — his typed marker is the instruction, as his hands in the panel are). Busy: refuse, never queue — a busy slot or a mid-turn chat answers with a plain refusal and runs nothing. Two output caps, one per surface: chat shows the exit state + a log tail capped at 4000 chars; the full record (≤200 lines, the panel's own settle rule) lands in the panel history. The brain's `shell` tool path (`runShellTool`, NovaGate first) is untouched. Component document: `assets/docs/terminal.md` (new in vc104 — no shipped document covered the terminal before this build; docs set 34 → 35). **DEVICE PROOF PENDING — the settler is his phone: the command line visible in the open panel, a command run from it, and a `/term` command run from chat standing in the panel's record** |
| Documents home (bundled product docs listed + rendered read-only) | IMPLEMENTED+TESTED | On the `mddocs` documents page (Search-reachable), **not** on Her page — see §11 item 4 |

## 2. Steps and thinking (the LAW form, owner 2026-11-18 22:23 EST; amended by the owner 2026-11-19 19:00–19:10 EST — vc105)

| Capability | Status | Evidence / note |
|---|---|---|
| Steps dropdown whose header names exactly what she is doing — the current step's doing-phrase, changing step to step, never the fixed word "Working" — flat on the chat, VS Code/editor look, every tool its own named step with a telling sentence + full path, live diffs, blue files-changed bar = diff index; every step fades when its work finishes and its space closes (diffs fade with their steps, the blue bar fades at the run's end); the full record persists behind the header — tap the header and every step, every diff and the bar return, tap again and it closes back to clean; no separator lines between steps in the live view or the reopened record; no "done", no checkmarks | IMPLEMENTED+TESTED | `NovaStepsView` sole renderer; `NovaStepBox` deleted root-and-branch (0 hits tree + dex). Amended form vc105 (v15.5.18, 2026-11-19): the fixed-"Working" header and the steps-never-disappear rule of vc91 are superseded by the owner's amendment; fixtures pin the header's doing-phrase, the fade + space-close, and the header-door record |
| Thinking: header only "Thinking", real reasoning as plain text, fast typewriter while she thinks; when the steps finish the Thinking fades away entirely — it does not stay in the thread as a folded tab; inside the reopened record (header tap) it stands folded to the slim "Thinking ›" tab, tappable to reopen | IMPLEMENTED+TESTED | As above; form = vc91 as amended vc105 (2026-11-19) — the stays-as-a-tab resting state is superseded; the folded tab survives only inside the reopened record |
| One thinking episode per turn | IMPLEMENTED+TESTED | `turnThinking()` — all rounds append to the one episode (was: one per round, 6–7 tabs) |
| No "null" thinking episodes | IMPLEMENTED+TESTED | org.json "null" coercion killed at all three NovaBrains legs + the Google answer leg; the thinking guard rejects "null" like blank |
| No "Deciding" step, no model/provider/role tag in any turn header | IMPLEMENTED+TESTED | Deleted at source + blocked at the render gate |
| Tool loop stops at a capability wall and names it exactly | IMPLEMENTED+TESTED | `NovaTurnWall.kt`; loop returns at a wall naming wall + tool + result; canned stop line deleted |
| Exact failure telling everywhere (Fix 10) | IMPLEMENTED+TESTED | Fallback lines lead with the brain's actual failure; loop stops name round/tool/result; step settles carry the failing call's own words; her five named behaviour failure modes are written into her bundled documents as hers |
| Rendering fidelity of the LAW form on a real screen | IMPLEMENTED, DEVICE PROOF PENDING | Settler: the owner's on-device use of v15.5.5 |

## 3. Tools — the closed set of 19

All 19 are declared identically on every provider route and dispatched to
substantive executors. Status for the set: **IMPLEMENTED+TESTED** as
machinery; live happy-paths that depend on the device (Termux, Google,
accessibility) are **DEVICE PROOF PENDING** where noted in §10.

| # | Tool | What it does |
|---|---|---|
| 1 | `download_file` | Fetch a file from a URL into her storage |
| 2 | `skill_shelf` | Browse/run her skills library |
| 3 | `nova_tabs` | Work her tabs/surfaces |
| 4 | `phone_batch` | Batched phone automation |
| 5 | `shell` | Non-interactive bash inside Termux (the builder's door) |
| 6 | `google_workspace` | Google Workspace doors |
| 7 | `nova_calendar` | Her own calendar (knowledge, not a tab) |
| 8 | `messenger` | Facebook Messenger |
| 9 | `sms` | Send texts (under the Calls & texts setting) |
| 10 | `call_phone` | Place real calls (under the Calls & texts setting) |
| 11 | `contacts` | Read/search contacts |
| 12 | `device_calendar` | The phone's calendar |
| 13 | `notifications` | Read her notification intake |
| 14 | `phone_settings` | Phone settings actions — `state` (every toggle as it stands, read from the system) and `set` over the 7 PhoneControlSpec kinds (wifi, bluetooth, airplane, data, hotspot, nfc, location) + dnd (the 8th control, via the system interruption filter). A set is verified by the bridge's own re-read, never assumed. **vc103 (v15.5.16): the toggle engine's perception is fixed — see the §12 row; the pre-vc103 engine FAILED on the owner's device for Bluetooth (below)** |
| 15 | `apps` | App listing/actions |
| 16 | `device_files` | Files on the device |
| 17 | `web_search` | **New in vc92** — keyless DuckDuckGo HTML search; numbered title + URL + snippet; max 10 results |
| 18 | `web_fetch` | **New in vc92** — fetch a page as text; 12,000-char cap with the cut named; non-text refused; failures exact |
| 19 | `speak` | **New in vc92** — speak through the standalone TTS engine (§5) |

The reaction pseudo-call (`nova.react_to_user_message`) is a dispatcher
branch, never a declared tool — the set is 19, not 20.

**Not tools, by design:** the automatic context compressor is machinery,
not a callable tool — and she no longer denies having it: the truth stands
in her contract, her system prompt and her capability answer.

## 4. Browser

| Capability | Status | Evidence / note |
|---|---|---|
| Web search | IMPLEMENTED+TESTED | `NovaWeb.kt`; parser fixture-proven against samples |
| Web fetch / page reading | IMPLEMENTED+TESTED | 12,000-char cap, cut named; non-text named and refused |
| Failure exactness (status/host/reason; JS and sign-in walls named) | IMPLEMENTED+TESTED | Vc92WebVoiceFixture |
| Live DuckDuckGo result shape on the real service | IMPLEMENTED, DEVICE PROOF PENDING | DDG HTML is an external surface; settler: a live search from the phone |
| Interactive browsing (clicking, forms, logged-in flows in a browser) | NOT IMPLEMENTED | Her web reach is search + fetch (text-only, no JS). Form-filling happens through her phone hands (accessibility), not a browser engine |

## 5. Voice and speech

| Capability | Status | Evidence / note |
|---|---|---|
| Standalone speech engine (TTS) | IMPLEMENTED+TESTED | `NovaSpeech.kt` — platform TTS, lazy init, pending queue, exact failure strings |
| `speak` tool on every brain route | IMPLEMENTED+TESTED | §3 |
| Stored voice speed actually applies | IMPLEMENTED+TESTED | `voiceSpeed` → `ttsRate` → `setSpeechRate` on every utterance (was stored, never consumed) |
| "Hear her voice" test on the Voice settings page | IMPLEMENTED+TESTED | Working button |
| Voice CHOICE — a Voices list in Voice and Avatar to pick her voice from | IMPLEMENTED+TESTED (vc94 Order 14, shipped v15.5.7) / DEVICE PROOF PENDING (the on-device voice set + hearing a preview) | Settings › Voice and Avatar lists every voice her on-device speech engine (NovaSpeech / platform TTS) can actually speak, the reference way: named voices, tap to hear — the tap previews the voice AND makes it hers; the first row is Phone default (clears the pick). The pick is stored (voiceName/voiceURI) and applied by the engine at every utterance. The voices are the device's own real set — not Meta's hosted set, which she has no route to. voice.md updated in the same build |
| Audible speech on the owner's phone | IMPLEMENTED, DEVICE PROOF PENDING | Settler: "speak" on device |
| Auto-speaking replies / relays (a spoken-replies switch) | NOT IMPLEMENTED | Described in the bundled `voice.md` — **the doc is wrong** (§11 item 2). No such switch or behaviour exists |
| In-chat voice call | NOT IMPLEMENTED | Removed entire in vc90 by owner order; stays out. Real calls via `call_phone` are unaffected |

## 6. The 100 agents (roster)

| Capability | Status | Evidence / note |
|---|---|---|
| Roster documents: all 100, rewritten against the shipped Nova | IMPLEMENTED+TESTED | Index ↔ files 1:1 both directions; each document names exactly her 19 tools; slugs/index untouched |
| Spawn **executes** workers | IMPLEMENTED+TESTED | `RosterExecutor`: bounded pool; a multi-part task spawning ≥ 2 workers concurrently is fixture-proven (Vc92RosterSpawnFixture 21/21); each spawn emits a named "Worker: <Name>" step + journal entry |
| Staffing rule | IMPLEMENTED+TESTED | `rosterStaffingBlock`: shortlist score ≥ 6, ≤ 3 subtasks/workers |
| Worker tool access | IMPLEMENTED+TESTED | Read-only, gate-free subset, enforced per action; anything gated returns a named "Worker gate refusal" — workers never park on a UI latch; ≤ 4 rounds per worker |
| Local-brain turns reaching the staffing head | NOT IMPLEMENTED (by design) | Named boundary: local-brain turns never staff workers |
| Live multi-worker behaviour on the device | IMPLEMENTED, DEVICE PROOF PENDING | Settler: a multi-part job on the owner's phone |

## 7. Skills library

| Capability | Status | Evidence / note |
|---|---|---|
| Final library: **131 skills**, every one runnable as hers | IMPLEMENTED+TESTED | Single root `assets/skills/`; all declare `platforms: [android]`, author Nova |
| Dispositions of record | IMPLEMENTED+TESTED | Of the old 192: 107 runnable-as-hers / 85 out by name with reasons; the reference set's 58: 33 in (24 authored new, 9 already hers) / 25 named out. Per-skill record: `~/workspace/nova-vc92/DISPOSITIONS.md` |
| Indexes agree with the shipped tree | IMPLEMENTED+TESTED | `nova-skills-index.json` (131, optional 0) + `marketplace/catalogue.json` (131) — exact set agreement, both directions, fixture-proven |
| `optional-skills/` in shipped assets | NOT IMPLEMENTED (removed) | Deleted entire. Named remainder: the on-device runtime skill **store** still stages fetched skills in a folder named `optional-skills/` — store layout, not shipped assets; renaming would orphan installed data |
| Skills needing a runtime she does not have | NOT IMPLEMENTED | Out by name (85 + 25). No skill ships that she would offer and fail |

## 8. Memory, store, accounts, import/export

| Capability | Status | Evidence / note |
|---|---|---|
| Automatic memory (the way of record); owner ADD / EDIT / DELETE over the one store | IMPLEMENTED+TESTED | One renderer behind Settings, Her page and chat doors |
| Timestamped snapshots + rollback (newest 100; restore force-snapshots first) | IMPLEMENTED+TESTED | NovaStore + Settings › Rollback |
| Export (recovery file) | IMPLEMENTED+TESTED | `exportStateJson` wired — Data controls door + Memory page (was definition-only) |
| Import memory / Import chats | IMPLEMENTED+TESTED | `NovaImport.kt`: snapshot-before-import enforced (failed snapshot refuses); cross-account stamped exports refused by name; merges into the signed-in partition only; exact counts reported |
| Importing other assistants' ZIP formats | NOT IMPLEMENTED | Not parsed; named in `memory-import.md` |
| Sealed multi-account login (PIN + biometric, per-account partitions) | IMPLEMENTED+TESTED | Sealing is partition/logic-level; one device-wide Keystore alias serves all accounts (not per-account cryptography) |
| Encryption at rest | PARTIAL (stated plainly) | Credential values: AES-256-GCM in AndroidKeystore (`enc1:` tokens), vault fail-closed. **The store JSON itself (chats, memories, journal) is plaintext** in app-private storage; protection is the Android sandbox + `allowBackup="false"` |
| Secure vault | IMPLEMENTED+TESTED | **14 slots** (`NovaVault.KEY_SLOTS` as shipped in vc101; PayPal added in vc92, the Nova router's own key slot added in vc101 — the vc92-era figure of 23 in this row included the ten connector slots removed in vc94 and was not corrected then), fail-closed |
| Real snapshots — named, timestamped, restorable (vc97 Item 2) | IMPLEMENTED+TESTED (vc97, code level) / DEVICE PROOF PENDING | **vc97 (v15.5.10, 2026-11-19):** `NovaSnapshots` — named snapshots under `<storeDir>/archive/snapshots/<id>/` (`<ts>-<slug(name)>`), each holding the SETTLED store body (`store.json`, double-read discipline; a take over moving bytes defers and lands nothing), copies of named working files, and `manifest.json` {id, ts, name, reason, storeFile, entries with each file's original absolute path}; `index.json` is the snapshot log of one-line entries {id, ts, name, reason, bytes}. `NovaAutoRun.beginRun` takes one at every multi-step run start ("auto-<runId>", "run start", store-only — the run record names no working files at begin time; best-effort, never blocks a run). Restore follows vc96's law: warrant = `NovaSelfHeal.storeRestoreWarranted(...)` CALLED (not mirrored) OR `ownerRequested`; outcomes RESTORED / REFUSED_HEALTHY (healthy settled state, no warrant — store and files byte-untouched, refusal journalled) / NOT_FOUND / DEFERRED_MOVING (unparseable store still being written); a pre-restore safety snapshot is forced first (loaded partition → NovaStore's Rollback net via `snapshotBackupNow()`; other partition → an archive snapshot named "pre-restore") and the restore refuses to land if reversibility cannot be secured; the restore is journalled AFTER it lands. DISTINCT from NovaStore's internal Rollback net above (unnamed, store-only, minute-bucketed — untouched). Component document: `assets/docs/snapshots-and-exports.md` (new in vc97) |
| Export door + export index (vc97 Item 3) | IMPLEMENTED+TESTED (vc97, code level) / DEVICE PROOF PENDING | **vc97 (v15.5.10, 2026-11-19):** `NovaArchive` — one lifecycle over the archive home `<storeDir>/archive/` (journal + snapshots + `exports.json`). Caps of record: snapshots max **24** entries AND **64 MB**; journal **300** summary keys AND **768 KB** on disk (3 × 256 KB raw budget; measured over everything under the journal dir, summary included, so the warning trips early rather than late); near-cap at **80%** of either leg per store — trip-once journal entry ("archive"/"near-cap") + marker file + a "Close to full" banner on the surface; falling back under the line re-arms the trip. Pruning is snapshots oldest-first back inside both caps, every prune journalled ("archive"/"prune", id + size + why), the newest snapshot never pruned (the pass stops at one entry even if it alone exceeds the byte cap), a failed delete stops the pass and is journalled as failed. Export door behind the `NovaArchive.Publisher` seam with ONE production implementation (`MediaStorePublisher`: MediaStore.Files IS_PENDING dance, `RELATIVE_PATH = "Download/Nova-Exports"`; pre-API-29 writes the public folder directly and refuses honestly without the storage permission): the journal exports as `nova-journal-<ts>.json` (summary entries + raw segments' text), a snapshot as `nova-snapshot-<name>-<ts>.zip`; on success an `archive/exports.json` entry {ts, kind, name, displayName, relativePath, holds, bytes} is appended and the export journalled — on failure no index entry, the failure journalled, an honest error returned. Surface: Settings list row "Logs & snapshots" (page key `"archive"`, title "Logs & snapshots") directly under the Memory/Rollback card — deliberately NOT a 22nd Settings category (§9's 21 stand); the page shows the near-cap banner, the journal summary line + usage + Export, per-snapshot name/stamp/size/reason with Restore (inline confirm; the owner's tap passes `ownerRequested = true`) and Export, and the Exported list from the index. Component document: `assets/docs/snapshots-and-exports.md` |
| Memory-first retrieval (vc97 Item 4) | IMPLEMENTED+TESTED (vc97, code level) / DEVICE PROOF PENDING | **vc97 (v15.5.10, 2026-11-19):** `NovaRetrieval` — a staged resolver whose stage order IS the owner's order: MEMORY (memories array, then the actions ring) → ARCHIVE (the journal's `summary.json` FIRST — summaries are what search reads: sample/newest/where/key — then the snapshot `index.json` by name/reason/id) → EXPORT_INDEX (`archive/exports.json` by name/holds/displayName/kind; the hit's ref is the entry's relativePath — "so she can still find them") → STORAGE last, only through the resolver. Wired into the principal lookup: `device_files` gains a **`search`** action (both provider schemas; the pre-freeze Vc86 enum correction is recorded in the vc97 fence) whose STORAGE stage is a bounded name walk (maxDepth 8, 5,000-entry visit cap) invoked only when no earlier stage answers; the answer names where the thing was found. Existing device_files actions (photos / files / read_text) are byte-unchanged — no behaviour change beyond ORDER. Surveyed and NOT wired, named in the lane report with reasons: the Termux shell tool (no resolver can be interposed inside arbitrary bash), NovaSkillShelf's known-folder share walk and catalogue search, NovaAutoRun's APK resolver, NovaProjectContext's fixed-name probes. Documented in `assets/docs/memory-and-documents.md` |
| Chat summarization (vc97 Item 6) | IMPLEMENTED+TESTED (vc97, code level) / DEVICE PROOF PENDING | **vc97 (v15.5.10, 2026-11-19):** `NovaChatSummaries` — a settled chat older than **5 days** from its last activity (derived: an explicit lastActivity/updatedAt/lastTs field if present, else the newest message ts, else createdAt; unknown = never converted) is converted at startup: the pass is wired in `NovaMainActivity` on its own thread beside the management pass, using `BrainSummaryProvider` (her existing synchronous brain seam, mirroring the compaction-brief precedent leg for leg); a null/failed summary BLOCKS conversion with the transcript intact (`PROVIDER_FAILED`). "Settled" is a wide marker net — record flags/state/id references, an in-flight compaction note, a draft job card (record or store registry), an unanswered last user message, an unchosen options card at the thread's end, plus the session registries (compaction lock, turn-reply in flight, and for the ACTIVE chat only: turn busy/streaming/typing, a queued message, a parked gate ask, a pending card, a pending smart reply, an unsettled AutoRun run, the pending reminder capture); any doubt = live, any unreadable registry = live. Conversion is IN PLACE (same id/title/createdAt/list position): a `summary` object {topic, decisions, facts, summarizedAt, originalMessageCount, originalBytes} is added, `lastActivity` is written explicitly, stale compaction-prep fields are removed, and `messages` becomes ONE note message (`kind:"note"`, `chatSummary:true`) rendering the summary — so the chat stays listed and searchable through the existing search leg, which scans title + message text. Facts are appended to the memories array in the remember-record shape plus provenance {source:"chat-summary", chatId, chatTitle, date}. Export-first runs through the same `NovaArchive.Publisher` seam: when a publisher is passed, the transcript (via NovaChatExport's seam) is published and indexed in `exports.json` (kind "chat-transcript") BEFORE replacement, and any failure returns EXPORT_FAILED with the chat untouched. **vc98 (v15.5.11, 2026-11-19) — the vc97 PARTIAL is CLOSED:** in vc97 the production startup pass passed NO publisher (the seam existed, the automatic pass did not use it — that build's named PARTIAL); since vc98 the startup wiring in `NovaMainActivity` calls `runPass` WITH the production publisher (the MediaStore door into `Download/Nova-Exports`), so the automatic pass exports and indexes the full transcript BEFORE conversion, and an export failure blocks conversion with the transcript intact. The Logs & snapshots page states the process in one line under its journal section. DEVICE PROOF PENDING Conversions and blocks are journalled (kind "chat-summary"); NOT_SETTLED is deliberately not journalled. Idempotent — an already-summarized chat never re-converts. A deterministic `ExtractiveSummaryProvider` exists in the code as a clearly-marked FALLBACK for host use; it is NOT the production default and is not wired into the startup pass. Documented in `assets/docs/memory-and-documents.md` |

## 9. Settings — 21 categories, each its own page

**IMPLEMENTED+TESTED** as a set (21/21 dispatch to distinct real pages):
Permissions · Wallet · Secure credentials · Notifications · Appearance ·
API keys · Email · Set as default assistant · Voice and Avatar · Memory ·
Rollback · **Connectors · Devices · Data controls · Report an issue ·
Help & support · Legal info · Your account · Add to home screen ·
App lock · Log out** (bold = added in vc92).
Named mechanisms: Devices = live device read with UNREAD naming; Data
controls = the export door; Report = prefilled mailto with build/device
facts; Help/Legal render the bundled docs; Add to home screen = real
ShortcutManager pin with already-pinned detection; App lock = per-account
flag gating cold start + resume onto the PIN/biometric gate; Log out →
confirm → account gate.

**Wallet — PARTIAL, remainder named:** doors for Stripe, Link, Shop Pay
and **PayPal (new)** + vault slots; the page states plainly that **no
payment can be charged from the phone in this build** — no payment SDK or
provider session exists on the phone; the wallet is a credential drawer
by mechanism. Payment-method retrieval / checkout payment:
**NOT IMPLEMENTED**.

## 10. Self-healing & self-recovery (one system) + self-observation

Machinery: `NovaRecovery.kt` + `NovaSelfHeal.kt` + `NovaSelfWatch.kt`.
No tab, page or button anywhere — background only, reports through chat.
Fixture evidence in the frozen battery: Vc92SelfRecoveryFixture 46 ALL
PASS, Vc92SelfWatchFixture 39 ALL PASS, SelfHealFixture ALL PASS.
Full per-item record: `~/workspace/nova-vc92/SELF-HEAL-REPORT.md`.

| Component | Status | How it works |
|---|---|---|
| 1. Corruption/missing-file detection | IMPLEMENTED+TESTED (vc94 Defect 3 — the open question is ANSWERED and fixed, shipped v15.5.7) | SHA-256 checksum manifest over her writable store. The vc93 question resolved: her write paths did NOT refresh the manifest, so her own saves tripped MANIFEST_MISMATCH and restores rolled back healthy state. vc94: every landed write updates its partition's manifest at write time (NovaStore.onAfterSave → NovaSelfHeal.installStoreHooks), and a manifest-divergent store file that parses and passes integrity on disk is judged HEALTHY and re-baselined (manifest-rebaseline) in both the startup management pass and the background pass — never restored over. **vc96 correction (2026-11-19, code verdict against the shipped v15.5.7 source):** that re-baseline protection held ONLY for files passing the FULL health test (parse + settings integrity on disk). A valid, loadable file failing only the settings leg could still be restored over — the management (startup) pass restored unconditionally (it lacked the background pass's bare-root guard) — and a healthy file read mid-write by one of the three non-atomic sister-process writers could be restored over on torn bytes. **vc96 (v15.5.9) fixes this at code level:** one shared restore-warranted predicate for both passes (restore only when a file does not parse, or the live root is bare AND the file fails the full health test); a parseable file failing only settings gets a settings-only repair, named as such, never a restore; an unparseable file must read unparseable twice, settled, before any restore (a file still being written defers); the management pass reports the repair it actually did (restore / rewrite-from-memory / settings repair / deferred). DEVICE PROOF PENDING |
| 2. Recovery from verified backups only | IMPLEMENTED+TESTED | Checksums recorded at verified-good moments; a backup failing verification is quarantined aside (`.tampered-<ts>`, bytes kept) and **never** used |
| 3. Crash detection + safe recovery | IMPLEMENTED+TESTED (vc94 Defect 3 — FIXED, shipped v15.5.7) / DEVICE PROOF PENDING (owner's install-over on his damaged state) | vc94: the crash-loop verdict counts RECORDED crashes only (NovaRecovery keeps two histories — unclean exits journal and can never arm anything; pre-vc94 marker entries are never promoted to crashes). The clean marker is also written at backgrounding (onPause). Rollback reports name their evidence (recorded-crash count + window). **Against the owner's 2026-11-19 08:41 EST report (v15.5.6 kicking him out on open and mid-use):** the fixed build starts clean on a state damaged by repeated restores — the divergent-but-healthy store file is re-baselined, not restored over — and no recovery action can arm on counted (non-recorded) evidence; the heal machinery contains no process-restart path. Verified from the shipped code + Vc94Defect3Fixture; the on-device proof is his install. **vc96 (2026-11-19):** the restore-style heal report in the owner's thread (2026-11-19 09:14 EST screenshot) CAN have been emitted by v15.5.7 itself, under the row-189 residue above — it does not have to predate the install; and the management pass could report "restore-from-verified-backup" even when the action actually taken was a rewrite-from-memory (vc96: the report names the action taken). Also vc96: the self-watch defect ledger was reset on every watcher start in v15.5.7, so standing defects re-posted after every activity recreate; vc96 resets it only on the watcher's first install per process. All vc96 self-heal fixes are code-level; DEVICE PROOF PENDING |
| 4. Integrity checks | IMPLEMENTED+TESTED (verdict) / DEVICE PROOF PENDING (PackageManager read) | Signing cert vs the lineage cert of record + the file manifest; mismatch and unreadable cert named exactly; runs before every heal pass |
| 5. Automatic restoration of essential settings/data | IMPLEMENTED+TESTED | Settings object only, from the newest verified snapshot; sealed account data digest-proven byte-identical after every restore class |
| 6. Secure recovery updates + rollback | IMPLEMENTED+TESTED | Lineage-signed updates only (via component 4's gate); pre-update snapshot; health failure → **data/settings** rollback + exact report. No in-app update downloader exists — builds arrive by the owner's install |
| Self-observation (Fix 11) | IMPLEMENTED+TESTED (hooks) / DEVICE PROOF PENDING (real view hierarchy) | Content post-conditions on every step/thinking settle + layout read-back after every render; defects journalled, told in chat, state-class faults routed into self-heal |
| Management layer — she is the managing intelligence | IMPLEMENTED+TESTED | Monitors, diagnoses by name (component + evidence + cause, or honestly undiagnosed), initiates approved procedures, self-tests after repairs (a repair counts only when executed **and** verified), reports *what failed / what she repaired / what still needs attention*, asks before boundary-crossing repairs. Pending-report queue persists across processes |
| Error journal — in-app, she can read it (vc97 Item 1) | IMPLEMENTED+TESTED (vc97, code level) / DEVICE PROOF PENDING | **vc97 (v15.5.10, 2026-11-19):** vc96's `NovaLog` wrote only to Android's system log, which Nova herself cannot read back. Every `NovaLog.w(...)` call now ALSO appends to a rolling journal inside her own files — `<storeDir>/archive/journal/` (`NovaLog.init(File archiveHome)` → `<archiveHome>/journal`, called from both `NovaStore.init` and `NovaStore.initForAccount`, per-account by construction): one raw line in `raw.log` (`<epochMs>` tab `<where>` tab `<Class>: <msg>`, message flattened and capped at 300 chars) plus the summary update, in the same synchronized block. The system-log write stays first and unchanged; logging still never throws, and an uninitialised journal is a safe no-op. Read path: `NovaErrorJournal` (dir-based, total — a missing/unreadable summary reads empty/zero) with `summary`, `countFor`, `countToday`, `topFailures` and `summaryLine` (e.g. "5 failures logged today; most repeated: net ×3"). Wired into `NovaSelfHeal.runManagementPass`'s report composition: the pass appends "Error journal: <line>." when the line is non-empty — read-only, and an empty journal leaves the vc96 report byte-identical. Component document: `assets/docs/logging.md` (extended in vc97) |
| Debugging loop — her repair flow runs the owner's ten steps (vc98) | IMPLEMENTED+TESTED (vc98, code level) / DEVICE PROOF PENDING | **vc98 (v15.5.11, 2026-11-19):** the owner's ten-step debugging loop of record (given 2026-11-19 13:21 EST, replacing the prior loop) is her self-diagnosis flow. `NovaDiagnose` — a diagnosis is a SESSION: a JSON record under `<storeDir>/archive/diagnoses/<id>.json`, re-saved at every step and journalled at every step (`NovaJournal`, kind "diagnosis"), with snapshots taken through `NovaSnapshots` (vc97) at the chartered points — baseline at start (exact symptom: error text, failing step, app/OS/device facts, saved untouched), before and after each test, the ORIGINALS at fix time (taken before the caller's fix lands, so the cited snapshot is the backup and rollback is trivial), at verify, and at the side-effect check; reasons prefixed `diagnosis <id>: `; a snapshot that cannot be taken is recorded honestly in the session (null id + note), never silently skipped. Causes are stored ranked (probability desc, then test-ease desc), each with its prediction and a verdict (confirmed / ruled-out); the root cause is recorded with its evidence chain; verify records checked vs a named unverified list, compared against the step-1 baseline; a follow-up result starts a NEW session linked by `previousId`, the old record untouched (step 9). Wiring: `NovaSelfHeal.runManagementPass`'s store-repair leg runs inside a session — symptom = the failing check, cheap checks = the pass's existing probes (storeDiskHealthy, storeParses, newestGoodSnapshot, storeRootBare), store-domain causes (torn write / healthy divergent / damaged store / damaged settings leg), the vc96 settle double-read as the torn-vs-damaged test, the fix = the EXISTING repair procedures only under vc96's warrant law (the loop adds NO new repair power; a defect beyond the repair domain is recorded and reported, not attempted), verify re-runs the probes (unverified starts with "her face and chat surfaces", "device-only state"), side effects = the settings-keys before/after diff. No defect found → no session started. The pass's owner-facing report appends `session.report()` in the chartered shape: symptom → ranked causes → tests and verdicts → root cause → fix (backup snapshot cited) → verified / unverified → side effects. Fixtures stage a torn-state diagnosis, a false-cause diagnosis (first-ranked cause ruled out, no repair, store byte-identical) and a real repair diagnosis. Component document: `assets/docs/debugging.md` (new in vc98; docs set 25 → 26) |
| App-building loop — her run machinery runs the owner's ten steps (vc98) | IMPLEMENTED+TESTED (vc98, code level) / DEVICE PROOF PENDING | **vc98 (v15.5.11, 2026-11-19):** the owner's ten-step app-building loop of record (given 2026-11-19 13:28 EST, the coding counterpart to the debugging loop above) is the discipline her multi-step run machinery works under. The goal and its acceptance checks are pinned and snapshotted at run start (through the vc97 snapshot machinery — the run-start snapshot every multi-step run takes), so the checks a run is judged against at the end are the ones it started with; the environment is read first (her measured device read: device/OS facts, versions, constraints) and snapshotted with the starting state; work proceeds in the smallest end-to-end slices, one piece at a time, with a snapshot after each completed step — every snapshot a known-good point, the state between steps always runnable, a snapshot taken before risky changes so rollback beats repair; tests run as she goes and a failure's real error text is journalled in her error journal as it actually read; a break opens a debugging-loop diagnosis (NovaDiagnose session, see the row above) and the fix is the smallest one the diagnosis supports; earlier checks are re-run for side effects; at the end the pinned acceptance checks are re-read and the run's final report states what ran and what didn't, gaps named, never smoothed. Nova AI's builder inherits this loop at her next build — FUTURE, not in this build; nothing in vc98 changes Nova AI. Component document: `assets/docs/app-building.md` (new in vc98; docs set 26 → 27) |
| Coding loop — changing and reviewing code runs the owner's nine steps (vc98) | IMPLEMENTED+TESTED (vc98, code level) / DEVICE PROOF PENDING | **vc98 (v15.5.11, 2026-11-19):** the owner's nine-step coding loop of record (given 2026-11-19 13:29 EST, the third loop, beside the debugging and app-building loops above) governs changing and reviewing code: the exact symptom first (error text, failing step, device and version, snapshotted as the baseline), cheapest checks first, causes ranked by probability and ease of test (each with what it predicts), one test at a time (state and logs snapshotted before and after), the root cause not just the symptom (the loop's own example: only the empty catches that hide real failures, not all of them), the smallest fix, verification with the unverified named, side effects checked (its example: confirm nothing reads a value before changing it), and repeat with the new error as the new symptom, old snapshots kept as history. Its rules: snapshot before and after; where code can't run, logs are the only evidence — saved first; every conclusion points to a saved state of memory, logs, and phone-storage files. The document ships in-app, and the debugging loop's fix step conforms to its step-6 patch form: `NovaDiagnose.Session.recordFix` takes the snapshot of the ORIGINALS before the caller's fix lands (that snapshot is the backup the report cites) and stores the FULL patch text verbatim in the session record's fix section — for her repair domain, the named procedure plus the exact keys/values it will set, or the literal patch where a file changes — cited in the report's Fix line beside the backup snapshot id, so original + patch make rollback trivial; the conformance adds NO new repair power (vc96's warrant law stands). Component document: `assets/docs/coding-loop.md` (new in vc98; docs set 27 → 28) |
| Log summarization (vc97 Item 5) | IMPLEMENTED+TESTED (vc97, code level) / DEVICE PROOF PENDING | **vc97 (v15.5.10, 2026-11-19):** the journal condenses as it is written. Failure KEY = `where + "|" + exception class + "|" + message with every digit collapsed to #` (per digit), so the same failure with different numbers is ONE entry {key, where, sample, newest, count, firstSeen, lastSeen}: **sample = the FIRST full line ever seen, never overwritten** (a failure type's first occurrence keeps its full line until it has been summarized); newest/count/first/last maintained; `summary.json` written atomically. Caps of record: raw segment rolls at **256 KB** into `raw-archive-<ts>.log`, at most **2** archives kept, the roll journalled ("archive"/"journal-roll") when the store is live — and a roll never loses a count, because the summary is updated in the same write, before any prune. Summary capped at **300 keys**: eviction folds the least-recently-seen keys into a single `__folded__` aggregate (counts summed, earliest firstSeen + earliest sample preserved; the first fold folds two keys so the cap is actually reached; the just-added key is never its own victim); `__folded__` never answers `countFor` for a real site and is never a top failure. Counting truth, named: counts are lifetime-per-entry at summary granularity — `countToday` sums entries whose lastSeen is today, at their lifetime count (per-day buckets would require the raw log summarization prunes). The snapshot log follows the same principle (one-line index entries by design). Summaries are what her search reads first (§8, memory-first retrieval). Component document: `assets/docs/logging.md` |

**The boundary, verified against the code** (`NovaRecovery.kt`,
`APPROVED_PROCEDURES` / `ASK_FIRST_ACTIONS` — exact counts in code):

She may run **on her own authority (exactly 4)**:
1. `restore-from-verified-backup`
2. `repair-recoverable-configuration-or-data`
3. `restart-wedged-state`
4. `roll-back-update-data` (data only — the binary is never part of any autonomous procedure)

She must **ask the owner first (exactly 6)**:
1. `restore-from-an-unverified-backup`
2. `wipe-or-rebuild-account-data`
3. `touch-another-accounts-partition`
4. `delete-quarantined-evidence`
5. `install-or-downgrade-the-app-binary`
6. `change-security-or-credential-state`

Code defects (non-state-repairable watch faults, bundled-asset failures,
signing mismatches, semantic faults outside settings) are neither repaired
nor asked over: they are named exactly as defects for the next build.

**Platform restrictions — CANNOT-IMPLEMENT, with the implemented permitted alternative:**
1. **Silent binary self-downgrade / self-reinstall.** Android does not let
   an app install, reinstall or downgrade its own package without the
   user's install interaction, and refuses downgrades outright.
   *Alternative (implemented):* data/settings roll back to the verified
   pre-update snapshot; the prior build's file is kept ready; installing
   it stays the owner's tap — named plainly in the rollback report line.
2. **A watchdog for a process that never starts.** Nothing in-app runs
   before the process starts. *Alternative (implemented):* next-start
   detection — the clean-exit marker + crash record are read at the next
   successful start; the threshold triggers safe recovery + exact report
   on that start. If no start ever succeeds, no in-app report is possible
   — stated plainly, not papered over.
3. **Play Integrity verdicts.** Unavailable to a sideloaded,
   lineage-signed build. *Alternative (implemented):* the PackageManager
   signing-certificate check against the lineage cert (component 4).

**Also named, not implemented (no claim made):** in-app update delivery
(no downloader/installer, same restriction as 1); repair of bundled
assets or code defects from inside the app (bundled files are read-only;
she detects, names exactly, and prepares patch-ready defect reports).
**In-app binary self-recompilation/re-signing is out of scope** by the
owner's standing line and is NOT IMPLEMENTED.

## 11. Where the shipped documents disagree with the shipped app

The app wins. These bundled documents ship inside the APK and can only be
corrected by a new build; they are named here and in the audit report so
no reader takes them as truth:

1. `assets/docs/browser.md` — claims a lite-endpoint fallback (none
   exists), results "capped at 8" (code: 10), web_fetch returning "up to
   40 resolved links" (it returns none). (The connector doc
   `assets/connectors/browser.md` is correct.)
2. `assets/docs/voice.md` — describes an unbuilt auto-speak feature
   (spoken-replies switch, auto-spoken replies/relays, stored voice pick
   applied by the engine, markdown/link ear-shaping). None exists (§5).
3. `assets/docs/workers-and-roster.md` — "at most 4 workers" (code: ≤ 3),
   "one brain call" per worker (code: ≤ 4 rounds), workers "share her
   tool set and gates" (opposite: read-only subset, gates refused),
   splitting/planning credited to the executor (done by the staffing block).

Everything else in the bundled set was verified claim-by-claim in the
inspection: `phone-core.txt` (rewritten entire; superseded-law census
clean), `nova-contract.txt` (re-stamped 15.5.5 · vc92, Termux-truth shell),
`updates.md` (vc91 + vc92 entries present), the 19 product docs, the 120
connector docs, the 131 skills, the 100 roster documents.

## 12. Connectors, scheduling, notifications, builder

| Capability | Status | Evidence / note |
|---|---|---|
| Connectors catalogue | IMPLEMENTED+TESTED (vc94 Order 12, shipped v15.5.7) | The catalogue is GONE: every connector except AgentMail removed root-and-branch (registry, pages, chat doors, tools, vault slots, 119 connector docs, the google-workspace skill). Settings › Connectors now carries exactly ONE tile — AgentMail — reading the same door state as Settings › Email, the chat setup card and first run. Brain-provider keys and the Wallet sign-in doors were never connectors and stand |
| Scheduling (cron store, exact alarms, boot re-register) | IMPLEMENTED+TESTED (machinery) / DEVICE PROOF PENDING (firing) | A job actually firing on the owner's phone is still owed from vc76 |
| Notifications: she receives all apps' notifications, relays in character when he is not in the app | IMPLEMENTED+TESTED | NotificationListenerService + accessibility service declared and implemented |
| Inside-Linux builder (NovaLinux) — her ONLY builder engine (the Termux bridge this row used to name was REMOVED entire in vc107) | IMPLEMENTED+TESTED (machinery, fixture level) / DEVICE PROOF PENDING (vc124 packaging proof) | **Post-vc124 truth, rewritten whole in vc124:** a bundled, pinned, checksum-verified closure from the official Termux repository — the inherited closure plus OpenJDK 17 (17.0.21.1) plus the Android packaging toolchain (as shipped in THIS build — vc124, versionCode 118 / versionName 15.5.26, payload v6, 532,160,133 B: the Android SDK build-tools 37.0.0 ARM64 set — aapt2, aapt and zipalign as statically linked ARM64 binaries (the AndroidIDE-Dev androidide-tools ARM64 builds of Google's build-tools, Apache-2.0) plus platform-tools adb and fastboot (ARM64) in `bin/`; the d8, apksigner and core-lambda-stubs jars from build-tools 37.0.0 in `lib/`, all three verified byte-identical to Google's official build-tools 37.0.0 archives; the Android platform API 34 and API 35 `android.jar`s in `platforms/`, the pipeline linking the jar matching a project's targetSdk when the kit carries it, else API 34; the Kotlin compiler 2.2.21 with its standard library — and, named as the vc127 build line's addition and NOT inside code 118: the wider SDK-merge tools aidl, dexdump, split-select and the full cmdline-tools) — ships as `assets/linux-payload.zip` and extracts into her own storage (`files/linux/usr` prefix, `home`, `jobs`, `tmp`); jobs run as her own processes, each writing a log + one-line status and showing in her steps. Setup = extraction + self-test with **three hard gates** (Python, the JVM leg, and the APK leg packaging a hello-world project end to end through the shipped pipeline, throwaway-key signing only), no owner taps. Build jobs walk the ladder build.sh → make → npm → **the Android rung** (project marker `nova-apk.project` + `AndroidManifest.xml` → the shipped no-Gradle pipeline: aapt2 compile/link against the platform jar matching the project's targetSdk when the kit carries it (API 34 and API 35 both ship), else API 34, kotlinc/javac, d8, assemble with the JDK's `jar` tool, zipalign, apksigner sign + verify, badging checked against the manifest) → the Gradle branch, whose refusals stand in their vc124 forms (out-of-scope Android named by its missing piece; Gradle+manifest without marker offered the scaffold step; non-Android Gradle refused with the updated tool list). v1 scope: single-module Java/Kotlin, no Compose, framework Views/XML, vendored plain `.jar` libraries. Signing: one per-app key generated inside her Linux at the first packaging build (never in the payload, never her lineage signer), fingerprint checked per build; key loss means no update-install, only uninstall + fresh install with data loss. Landing: the finished `.apk` copies from the pipeline's deterministic output path to her exports under its real name, and the completion note names app, version, size and SHA-256 — each witnessed from the exports file; the install tap is the owner's. Scope line stands: Nova herself is never built on the phone. **DEVICE PROOF PENDING (vc124 form): a real "build me an app" ask packaged in her Linux on his phone, the .apk installing and running there, and a rebuilt version update-installing over it without losing its data; her Linux setup itself is device-proven (2026-11-20).** Component document: `assets/docs/linux.md` |
| Phone settings toggles — the toggle engine (`NovaBridge.toggleKind` + `PhoneControlSpec`) | IMPLEMENTED+TESTED (machinery, fixture level) / DEVICE PROOF PENDING | **The defect, of record:** in v15.5.14 on the owner's Galaxy A16 (Android 17, One UI 9.0), "turn Bluetooth off" failed end-to-end (owner device report 2026-11-19 17:00 EST) — the Quick Settings tile route ran its bounded attempts (state re-read before every tap) and the Settings route ran, and the state still read ON; she stopped and reported with evidence. The stopping, re-read verification and evidence-bearing failure text were correct and are unchanged. Root cause (parent read of the shipped code, confirmed or replaced by the vc103 lane inspection): (1) One UI's Bluetooth tile tap opens a detail panel carrying its own switch — her tap opened it and nothing toggled; (2) text-matching clicked a node that was not the toggle — the Settings route found the switch by text, not by the switch widget near the label (the stronger `switchStateNear` pattern existed only in the hotspot leg). **vc103 (v15.5.16, 2026-11-19) fixes the perception at the root:** after a tap she reads what is actually on screen; a showing detail panel's own switch is found by the label's neighbourhood (`switchStateNear`, extended from hotspot to every kind that needs it) and toggled; tiles match on content-description as well as visible text; the Settings route locates the switch widget by the label's neighbourhood and reads its checked state instead of relying on a text click alone. Discipline preserved at full strength: bounded attempts, state re-read before every actuation, verify by re-read after, honest evidence-bearing BLOCKED. Fixtures at the machinery level against recorded panel shapes: (a) the One UI detail-panel shape, (b) the plain-toggle tile shape, (c) a panel with no matching control → recovery re-open, then BLOCKED. Component document: `assets/docs/phone-settings.md` (new in vc103 — no shipped document covered `phone_settings` before this build). **DEVICE PROOF PENDING — the settler is the owner's phone: Bluetooth actually turning off and back on at her word; no fixture counts as that proof** |
| Her own direct route — the privileged helper (Scope A) | IMPLEMENTED+TESTED (machinery, fixture level) / DEVICE PROOF PENDING | **vc103 (v15.5.16, 2026-11-19; owner order 2026-11-19 17:08 EST — the owner declined the separate privileged-access app; the mechanism is built in as her own component):** a privileged helper process of hers, started with shell (ADB) identity (app_process payload + a Binder door her app calls; the established open pattern for the mechanism is the reference architecture), through which settings-class work — the toggle kinds first — is done DIRECTLY against the system services: no panel, no tap, verified by reading the system state back. **Route order for the toggle kinds:** (1) this direct route when the helper is running; (2) the fixed tapping routes (the toggle-engine row above); (3) the honest BLOCKED. Her result names the route that did the work. **Named exceptions in this build:** Mobile Hotspot's raw-binder direct leg is unverified, so hotspot stays on the tapping routes and never claims the direct route; Location's toggle likewise has no shell route in the evidence and stays on the tapping routes (the helper's Location state read is a read only). The direct route's kinds are bluetooth, wifi, data, nfc and airplane. **The honest physics, stated in the charter and not papered over here:** no app can elevate itself — the helper can only be started from ADB identity (wireless debugging on-device, Android 11+, no computer required; a computer's adb; or root), it dies at reboot and must be restarted the same way; she drives the restart herself as far as the platform allows (opening the wireless-debugging screens, guiding by card in chat, reading what the platform shows her where her accessibility service lawfully can). The `WRITE_SECURE_SETTINGS` self-restart leg ships as best-effort only and is UNVERIFIED on Android 17 / One UI 9 — never claimed. Component document: `assets/docs/direct-route.md` (new in vc103). **DEVICE PROOF PENDING — the settler is the owner's phone: the helper started the on-device way, a Bluetooth set travelling this route and reading back changed, and the post-reboot restart driven as far as claimed** |
| AgentMail in-app connect | IMPLEMENTED, DEVICE PROOF PENDING | In-app verify on the A16 still never run |
| Slash doors `{model, key, compress, skills, egm, systems, rules}` | IMPLEMENTED+TESTED | Promised set == dispatch set, fixture census; `/systems` opens her live core text. **vc104 (v15.5.17):** `/term` joins the dispatch at the same head-of-`sendUser` seat — a command door, not a promised-set slash door of the older kind: it is never stored as a chat message and never reaches the brain (see §1's terminal row) |

## 13. Named NOT IMPLEMENTED register (complete)

- Payment charging from the phone (§9).
- Hosted surfaces with no phone runtime: artifacts/spaces UI,
  media generation, booking engines as tools (service access runs
  through the connectors catalogue).
- Interactive browser automation (§4).
- Auto-speak of replies (§5); in-chat voice call (§5).
- Other assistants' ZIP import formats (§8).
- In-app update delivery; bundled-asset/code self-repair; binary
  self-recompilation/re-signing (§10).
- Library tab; singular Feed; switchable personality modes;
  Monitor (§1). **vc102 correction
  (2026-11-19):** the PC link leaves this register — restored in
  vc102 / v15.5.15 by his order of 2026-11-19 (see §1's connection
  row); the Monitor stays NOT IMPLEMENTED. **vc125 correction
  (2026-11-20; re-frozen 2026-11-21):** the self-knowledge corpus leaves this register in
  its vc125 form — vc125, versionCode 122 / versionName 15.5.30 (frozen 2026-11-21 on the vc127 chain; the 2026-11-20 side freeze's stamp 119 / 15.5.27 was superseded before delivery): her
  complete app source carried as a pinned bundle in her Linux,
  consultable through her shell, wired into her debugging loop for
  failure diagnosis; carriage + consultation only, no signer, no
  generated key data. It makes her neither her own builder nor her
  own repairer: bundled-asset/code self-repair and binary
  self-recompilation/re-signing stay in this register (§10).
- The NovaBridge `String?` protocol return type change (a build-level
  decision for a future build, not taken in vc92); two kin error lines
  outside the audit's named set, recorded in Lane K's report.
- A standalone privacy-policy file under `~/workspace/goals/` (the
  bundled `legal.md` names the gap; the policy of record governs).

## 14. Carried items that ship as-is, named

- The LFM3 router layer and `rl-and-training.md` carry no owner order in
  the vc92 record; both ship as-is (fence P-27). LFM3 challengers remain
  `Audition.PENDING`, unselectable, dark until an audition record passes.
- The `mon*` theme tokens — caller-less definitions kept as
  fixture-pinned theme data (fence D-12/R5), not a surface.
- Definition-only routes `today`, `project`, `languages`, `sites` —
  kept per the Vc78 R-1 keep-set with census + reasoning in Lane E's
  report; they are not working features and no document presents them
  as such.

## 15. Nova AI (vc95 / v15.5.8) — the separate app

Nova AI is a SEPARATE app (owner's orders, 2026-11-19 08:43–09:11 EST)
that installs beside Nova and is described here so this master covers
both shipped apps. Sections 1–14 describe Nova (com.nova.agent); where
Nova AI differs, this section governs for Nova AI. Everything not
named here carries from Nova v15.5.7 unchanged: chat, memory
machinery, tabs, the vc94 fixes entire, the LAW steps/thinking form,
themes, logo, and the AgentMail-only connector catalogue.

| Capability | Status | Notes |
|---|---|---|
| Identity | IMPLEMENTED+TESTED / DEVICE PROOF PENDING (install) | Package **com.nova.ai**, label **Nova AI**, versionCode 95, versionName 15.5.8, minSdk 26, **targetSdk 28** (Way 2 — the owner's dated order is the sign-off; named costs accepted: the older Android level, future-Android risk), lineage signer (same certificate as every Nova build). Installs beside Nova; Nova untouched on her own line. Frozen file: `~/workspace/nova-vc95/track-b/NovaAI-v15.5.8.apk`, 280,499,347 B, SHA-256 `5363347447079a5a10c71a22060be6d082830c15d73937c2eb954dcfcb8b2fdc`; battery 89 suites, 5,010 PASS / 0 FAIL |
| Inside-Linux builder (NovaLinux) | IMPLEMENTED+TESTED / DEVICE PROOF PENDING (first-run setup + a real job on his A16) | Her ONLY builder engine. A bundled, pinned, checksum-verified 72-package closure from the official Termux repository (busybox, bash, Python 3.14.10, git, Node.js, clang, make + dependencies; licences journalled at intake and listed in the shipped legal.md) ships as `assets/linux-payload.zip` (236,528,030 B, SHA-256 pinned in code + gated in build) and extracts into her own storage (`files/linux/usr` prefix, `home`, `jobs`, `tmp`). Jobs run as her own processes; every job writes a log + one-line status and shows in her steps. Setup = extraction + self-test (python3 hard gate), no owner taps. Build jobs run the project's own entry (build.sh → make → `npm run build`); a finished APK lands in her exports and the install door offers it. A Gradle-only project is refused honestly in its log — Nova AI's own vc95 Linux carries neither a JDK nor Gradle. (That is this separate app's vc95 truth, not the main line's: the main line's builder is §12's row, which carries OpenJDK 17 since vc107 and the Android packaging toolchain since vc124.) Component document: `assets/docs/linux.md` |
| Termux-bridge builder | REMOVED (vc95) | The RUN_COMMAND door to an outside Termux, the Termux grant flow, the builder-setup machinery and narration for an outside Termux, and the Downloads-folder job logs are removed root-and-branch; a standing negative census (dex + manifest) gates every build. His personal Termux + Ubuntu stay his, untouched, and are not hers |
| Carry-over door | IMPLEMENTED+TESTED / DEVICE PROOF PENDING (his real export) | First-run offer (door 1 of 5) + Settings › Memory door. Imports the current Nova's exported backup file (memory + chats), owner-picked, on-device. Verified whole before anything is applied (strict validation + the account guard her rollback machinery applies to saves), snapshot-before-merge; a bad or foreign file is refused plainly and never half-applied. The current Nova is not modified. Documented in `assets/docs/memory-import.md` |

*Section 15 added 2026-11-19 in the vc95 build (documents law).
Companion records: the fence
(`~/workspace/nova-vc95/track-b/FENCE-RECORD-VC95.md`), the build
report (`~/workspace/nova-vc95/track-b/FULL-BUILD-REPORT.md`), the
charter (`~/workspace/nova-vc95/STEERING.md`), and the payload intake
journals (`~/workspace/nova-vc95/track-b/intake/`).*

---

*Compiled 2026-11-19 from the frozen vc92 app. Precedence: the owner's
dated orders > this document > any older description. When this document
and the shipped app ever disagree, the app is right and this document is
the defect. Companion records: the inspection
(`~/workspace/nova-vc92/audit/APP-INSPECTION-V1555.md`), the fence
(`~/workspace/nova-vc92/FENCE-RECORD-VC92.md`), the build report
(`BUILD-REPORT-VC92.md`, this folder), the self-heal report
(`~/workspace/nova-vc92/SELF-HEAL-REPORT.md`), the skills dispositions
(`~/workspace/nova-vc92/DISPOSITIONS.md`), and the reconciliation record
(`DOCUMENTATION-AUDIT-REPORT.md`, this folder).*

**vc127 rebase note (2026-11-20), amending the §12 merged line's vc127 clause:** the vc127 build line has landed as a true rebase on vc124's frozen tree (versionCode 118 / 15.5.26 base). Its payload of record is **v8**, 534,446,639 B, SHA-256 69331eb3310445df321d16f6464b6f6191f862dc17adf52774b5e26f219137b7 (reassembled after the original file's loss; content proven entry-identical to the lost file, whose pin was 37194771…), census 19,169 entries: vc124's kit payload plus the wider SDK-merge tools **aidl, dexdump, split-select** at `usr/opt/android/bin/`, the eight Termux dep-closure libraries removed (statically linked 37.0.0 natives; no consumer), and the packaging script at d854175c… (vc124's d87a791d… plus the step-9 dual-spelling badging repair). **Correction to the merged line above: the full cmdline-tools are NOT carried by the vc127 build line** — they are excluded by charter as a network-fetching SDK duplicator with no role in her offline kit; the merged line's clause naming them as vc127's addition is superseded by this note. vc127 is prepared, not frozen; its freeze slot follows the kit build's delivery in the line.
