# Nova v15.2.9 (vc66) — build report

## What you'll see on your phone

Your face is the one you approved in the touchable preview — bare: Nova's logo with nothing behind it, two small panel buttons, a small terminal button, and the message bar. Nothing else sits on it. The side panel opens beside the chat instead of swallowing it, its buttons are full labeled rows (Main chat, Ideas, Goals, Library, Share chat, Call, ConnectBot), and its bottom row clears your phone's navigation bar. Light mode is light all the way through; dark mode is the flat black from your reference app. The preview panel now opens websites, photos, videos, music, PDFs and documents right inside itself. Nova knows where the phone is and uses it the way a person standing next to you would. The terminal is ready for a true interactive session the moment your PC speaks the new protocol — until then it says, in plain words, that it's basic commands only. Two things are still honestly not working, and the app says so rather than hiding them: the emergency builder (its repair is in, but it has to prove itself on your phone first) and the weather line in your morning briefing (there is no weather source in the app yet, so she won't guess).

**The deciding gate is your eyeball**: this build against the touchable preview, side by side, on your A16. Everything below is the record behind it.

## How to read the verdicts

- **DONE** — built and proved by the automated gates on the exact tree that ships. (Your phone check is still the deciding gate for anything you can see or touch.)
- **PARTIAL** — part of it is in and proved; the rest is named in its section, in plain words.
- **DOWN** — not working, and the app says so instead of pretending.
- **OWED** — a check only your phone can run; listed again at the end.

## The gates, in plain words

The build compiles clean. The automated test battery ran **2,431 checks passed, 0 failed** on the final tree (counted as result lines, the same method as every battery in this build's record). A census confirms all 161 bridge methods the app promises are present in the shipped file. The review panel (the ten Goldfish reviewers, cold — they see only the build and its records) voted **2 ship / 7 no-ship** on the first pass; every blocker they raised was fixed at the root before freezing, and the fixes were re-tested green. Nothing ships on a red gate: there are none.

**Freeze record:** `Nova-parity-dev.apk` — versionCode 66 / versionName 15.2.9 · 48,711,513 bytes · MD5 `c6f9621b58a544e811c1359bdd96436b` · SHA-256 `7d3370a29b55019bb98028852eeec35f135b3503d1306acfcf5aa24086a901f6` · signed with your lineage key (certificate SHA-256 `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`), so it installs over v15.2.8 and keeps your data.

**Charter of record:** your A16 eyeball on v15.2.8 (2026-11-17 03:02 EST) and every ruling after it, all written down in the build's fence record (`~/workspace/nova-vc66-fix/FENCE-RECORD-VC66.md`). Governing directive: *"Make it mobile style — make it easy for people."* Design of record: the interactive preview `nova-touch.html` — your words: *"Perfect — I want that — clone it."*

## Numbering — your labels vs the build register

You numbered items as you raised them; two numbers collided, so the register renumbered. Your number is in every heading below.

| You said | Register | Item |
|---|---|---|
| F1–F7 | F1–F7 | navigation-bar burying · drag handles · panel swallowing the page · logo over the panel · theme · emergency builder · logo background |
| (tabs ruling, 03:15) | F8 | labeled tab rows |
| (bare face, 03:17) | F9 | the bare resting face |
| "F8" (location, 03:33) | F10 | Nova knows her location |
| "F9" (ConnectBot, 03:56) | F11 | ConnectBot button |
| "F10" (terminal, 03:57) | F12 | true interactive terminal |
| "F11" (preview, 04:18) | F13 | preview opens everything |

---

## F1 — Nothing hides under the navigation bar: DONE (your phone check owed)

The drawer's bottom row (Settings, Search, new chat) was rendering under the Android navigation bar. Every surface now keeps its bottom controls clear of it — the chat, the drawer, her page, the Monitor, the login screen, the work panel — driven by one shared rule that takes the larger of the system bar and the on-screen keyboard. 67 automated checks pin it per surface. What it means on your phone: every bottom button is tappable, nothing sits half-buried.

## F2 — Handles a thumb can actually use: DONE (your phone check owed)

The visible grip stays small, the way the preview has it, but the grab area around each divider is wide and forgiving, and dragging adjusts live as your finger moves. The checks pin the grab sizes and the live drag. Only your thumb can grade the feel — that's the owed eyeball.

**Named behaviour (your ruling, 03:23): the handles never touch the chat bar.** Dragging a side panel or the terminal changes only that region. The message bar's size and place do not move under any drag — the terminal grows against the conversation, never against the bar. Pinned by checks on the layout sums.

## F3 — A panel docks; it never swallows the page: DONE (your phone check owed)

Opening any single panel used to take the whole screen. That was a fault in the layout logic, fixed at the root: a panel now docks at partial width, the chat narrows beside it, and the chat can never be squeezed below a guaranteed minimum width. Checked at your A16's width class (360dp) and at 411dp. The one exception is yours by design: if you deliberately drag a panel all the way out, it goes — your hand outranks the default.

## F4 — The logo never plasters over an open panel: DONE — and one behaviour to know about

With a panel open, the floating logo is never drawn across it. Know this, because it will look deliberate once you see it: **while a side panel is open, the floating logo steps aside entirely** (it does not hover over the narrowed chat). That is the preview's own behaviour — its code hides the big logo whenever a panel is open — and your clone order made the preview the spec where words and preview differed. Her page is still one tap away: close the panel, or open it from the panel itself. The bottom terminal dock never hides the logo — it docks below the chat, out of the logo's band.

## F5 — One theme per mode, no seams: DONE (your phone check owed)

The old light mode — light drawer against a dark chat — is gone; you struck it, and this build follows your correction.

- **Light:** the whole interface is light, chat included, in the preview's palette.
- **Dark:** flat near-black, from your own reference screenshots — black ground and panels, white text, grey secondary, blue kept for your words and for actions. The space/nebula tint is out of dark mode.
- **The one deliberate exception, stated up front:** the terminal and the Monitor stay dark in both modes. They are screens-within-the-app (a terminal, your PC's screen), and they read as content, not chrome.

The seams — header, drawer, panels, message bar against the chat — were checked as one design in both modes.

## F6 — Emergency builder: DOWN — the repair is in and proved on paper; your phone is the proof

**The headline first: the builder is still DOWN.** The app will keep telling you so until a sample build actually completes on your A16. What this build did is find the break, fix its causes in the code, and prove everything that can be proved off the phone.

### What broke, version by version (your order: check every update against the working one)

You uploaded the actual v15.2.2 file from your phone; its identity was verified from the file itself (versionCode 59, MD5 `02db23bb67b518340d3857ac0cba1333`). Every later version's builder machinery was compared against it, from the shipped files themselves:

| Version | Builder machinery vs v15.2.2 |
|---|---|
| v15.2.2 | — the working form — |
| **v15.2.3** | **DIFFERS — this is the breaker.** It added two new ways of starting the Java engine (a Termux-style carrier and a Linux-rootfs carrier) and put both AHEAD of the way that had worked. The shipped files of v15.2.4–v15.2.8 are byte-identical to v15.2.3 in this machinery. |
| v15.2.4, v15.2.5, v15.2.6, v15.2.7, v15.2.8 | MATCH v15.2.3 exactly — the break rode along, untouched, through four updates |

Why the new carriers fail on the phone: one dies because the Java engine restarts itself and its first argument lands in the wrong slot (`expected absolute path: "-version"`); the other looks for the Java engine inside a Linux rootfs it was never placed in. And the older way, tried last, hits the same restart fault.

### Your vc64 theory — checked, and cleared

You anchored the break to the new-models build (vc64 / v15.2.7). The files say otherwise: between vc63 and vc64 the builder machinery did not change at all; vc64's only nearby change is the local-model brain file. The break you felt arriving "with the last updates" entered at v15.2.3 and simply rode forward.

### The honest part

One fault — the restart that kills the older route — was sitting latent in v15.2.2's own settings; v15.2.3's reordering is what pushed the builder onto routes that trip it. And no record survives of a completed sample build on your A16 at *any* version, v15.2.2 included: what was proven back then is that setup completes and the native tools run. So there is no older working Java setup to restore word-for-word. What was restored is everything that *was* proven, and the faults themselves are fixed at their causes:

1. The engine's library path now starts with the folder that stops the self-restart fault.
2. There is now exactly one place in the code that builds the engine's start command, so the argument mix-up cannot recur in a second copy.
3. The rootfs route now actually connects the toolchain folder into the rootfs and sets its search path — the engine was never reachable inside before.
4. **The try-order is v15.2.2's again**: the proven way goes first; the two newer carriers, fixed, are fallbacks behind it. An early draft of this report left that order as "your call"; the review panel called that out — your standing order was *restore the working form*, and the order is part of the form. It is restored, not deferred.

### The download failure in your 03:52 screenshot — a separate fault, also fixed

That screenshot showed setup failing earlier, at download: every mirror failing the same way means the phone couldn't resolve names at all (no working connection), not that the mirrors were down — and the app dumped the raw error wall into your chat. Now:

- Chat gets **one plain line**, and the full technical record goes to her journal only. The line you'll see on a dead connection reads: *"Emergency builder setup is paused — the download sites couldn't be reached at all; there's no working internet connection right now. I'll retry in the background next time the app opens, and partial downloads are kept."* If the sites answer but the file won't come down, the line says that instead — it only claims what the evidence shows.
- Partial downloads are still kept and resumed, as before.
- One cost to know about (the panel asked for it in writing): setup downloads are large, the app retries when it opens, and there is no Wi-Fi-only switch yet. If data burn matters to you, that's a real setting to ask for — it isn't hidden, it just isn't built.

**Verdict: DOWN, deliberately.** The first sample build on your A16 is the acceptance gate; until it passes, she reports the builder down — in the app, and here.

## F7 — The logo's background is off, everywhere: DONE

Only the artwork shows — header, floating mark, her page, work panel. The artwork itself was never redrawn or recoloured. The old image file turned out to be a photo-style file with the space background baked in, wearing a transparent file's name; it's deleted, and every surface now draws the one transparent original. The black rounded chip that sat behind the floating N in light mode is gone too. Checks pin that the baked-background file is absent and the render path uses the transparent artwork.

## F8 — Tabs as labeled rows (your ruling, 03:15): DONE

The left panel's destinations are full rows — picture plus name: **Main chat / Ideas / Goals / Library**. No Feed (your removal law stands). The row you're on is pill-highlighted. The panel's bottom row follows your reference: a gear circle, a wide Search pill, a new-chat circle. The old picture-only row is gone.

## F9 — The bare face (your ruling, 03:17): DONE

Nothing buried; no tabs, no words, no icon rows on the resting face. On it: the boxless logo (tap opens her page), two small panel buttons, a small terminal button, and the message bar. Everything else is one tap away in the panels, as labeled rows. The call button and the "…" menu left the face — their doors moved into the panel as **Share chat** and **Call** rows, next to Search and Settings. Moved, not buried.

## F10 — Nova knows her location (your "F8", 03:33, widened 03:35): DONE in code — your phone check owed

- **She holds it.** Location is part of her device read, the way a person standing next to you just knows where you both are. Ask "where u at" and she answers straight from the phone's fix, saying how old it is and how accurate.
- **She uses it without being asked.** "What are the best restaurants" means near you — weather, directions, near-me anything, local times all resolve against the fix she holds. Checks prove the ambient case, including the case where there is no fix and she must not invent one.
- **Your exact spot stays on the phone.** The standing context she reasons with — including what goes to a cloud model — carries your *area*, rounded to about a kilometre. Full precision appears only in a direct answer you asked for, and that answer is composed on the phone itself. When the held fix goes stale and you ask something location-flavoured, she quietly refreshes it in the background; her standing line always states the fix's age, never dresses an old fix up as live.
- **The edges, as you ordered them.** The permission grant is your tap; when it's missing she asks in plain words. The line reads: *"I can't read where this phone is — I don't have location permission yet. Grant Nova location permission when Android asks — or in Settings, Apps, Nova, Permissions, Location — then ask me again."* A stale or rough fix is labelled with its age and accuracy, never upgraded. No fix, no permission: a plain down, never a guessed place. She does **not** track in the background — no background-location permission exists in the app; she knows where the phone is when she's running.
- One leftover, named: an old internal location read still serves the app's web face plumbing with older, unlabelled answers. Chat and her profile use the new read; unifying the old one is a small follow-up, deliberately not bundled into this build.

## F11 — ConnectBot button (your "F9", 03:56): PARTIAL — in and checked; the tap itself is your phone check

A **ConnectBot** row in the left panel (not on the bare face). One tap opens ConnectBot already pointed at your PC — the entry from your order (Watson at your PC's Tailscale address, port 22; the address is the one you gave on 2026-11-16 — if your PC's Tailscale address ever changes, this row's target has to be updated to match). If ConnectBot isn't installed, the tap opens a small dialog that says so in one line — *"ConnectBot isn't on this phone yet — that's the app this button opens, already pointed at your PC. Want its Play Store page?"* — with a button to its Play Store page. Never a silent failure. The row's presence and wiring are check-proved; the open itself happens on your phone.

## F12 — True interactive terminal (your "F10", 03:57): PARTIAL — the phone half is in; the PC half rides the PC build

You quoted the old PARTIAL back — *"Give it to her now — she needs full power."* Here is exactly what this build carries, and what it doesn't.

**In this build (the phone half, complete):**
- A real terminal emulator: the character grid, colours, cursor, and alternate screen that full-screen programs (editors, top, menus) need in order to behave as they do at a desk.
- The session protocol that carries it over your one connection, written down as the spec for the PC half — including the decisions the PC builder will need, pinned in advance: the PC session runs the PC Nova's configured shell (PowerShell unless it's configured otherwise) in its own working folder; one session at a time (a new open closes the old); if the connection drops, the PC must kill the session — no orphaned shells; and if the phone gives up waiting for an answer, it now explicitly retires the session it asked for instead of forgetting it.
- The panel itself: it asks the PC for a true session, renders the grid, sends keystrokes as you type, has a control-key bar (Esc, Ctrl, Alt, Tab, arrows, page keys), and flows size changes both ways. Bursts of output are drawn once per beat, not once per packet, so a fast-printing program can't flood it.
- **Plain-words mode labels.** The header tells you what you can do: *"PC terminal — full interactive terminal"* when a true session is live; *"PC terminal — basic commands only (no interactive programs)"* until then; *"Nova's sandbox — one command at a time (no interactive programs)"* when the PC is dark. And the control-key bar is **dimmed and disabled** outside a true session — a key that would do nothing never looks live.

**Named limits of the emulator** (they bite exactly where full-screen programs live, so they're written down): no scrollback beyond the visible grid; wide characters (CJK, most emoji) take one cell each and can misalign; italic and blink are accepted but not drawn; the old DEC line-drawing character set is accepted but shown as ordinary characters; resizing clips or pads the grid — text does not re-wrap.

**What closes it:** the PC half (a real pseudo-terminal on Windows) rides the PC/desktop build — the protocol in this build is version 1, written by the phone side, and unproven against a second implementation until the PC build lands; it may be revised then, by a version bump, never silently. Then your A16 proof: a full-screen program driven from the phone. Until both land, this stays **PARTIAL** — the v15.2.8 note you quoted is answered with the phone half shipped, not with a claim.

## F13 — The preview opens everything (your "F11", 04:18): PARTIAL — every family placed; the breadth is your phone check

Everything offered to the preview now passes through one sorter that decides, by the file's type, how it opens — so nothing lands in the wrong viewer or on a blank panel. Everything renders **on this phone**; no file is ever uploaded to an online viewer. One accepted risk, stated plainly because the panel asked for it in writing: websites inside the preview run their scripts the way a browser tab does (that's what "touchable, walkable" means) — the preview is a small browser surface, with a browser's exposure; it has no bridge into the app's own data, and a status line always says when you're looking at a live website.

| What you open | State | How it opens |
|---|---|---|
| Websites and her web apps | PARTIAL (placed, your check owed) | Live and touchable inside the panel — links walk in-panel. A site that demands a full browser will say so itself in the panel; nothing fakes a fallback. (Tapping a link in chat still opens your browser — your standing rule.) |
| Photos — jpg, png, webp, bmp | PARTIAL | Shown in place. |
| Photos — gif, svg | PARTIAL | Shown in place, animated/vector rendering real. |
| Photos — heic and family | PARTIAL | Decoded by the phone's own decoder; a variant your A16 can't decode swaps in a plain "can't open" line for that file — never a blank. |
| Video — mp4, webm, mov family | PARTIAL | Plays in the panel with working controls. Some mov-family files use encodings Android doesn't guarantee; one of those lands on a plain can't-open line naming the type — never a frozen frame passed off as playing. |
| Music and audio — mp3, wav, ogg, m4a family | PARTIAL | Plays in the panel with a working control row (play/pause, seek, time). A refusal lands on the same plain line. |
| PDF | PARTIAL | Pages rendered on the phone, in parts: the first 15 pages on open, then a "Show more pages" row for the rest, up to 60 — so a big document can't eat the phone's memory. Past 60, the panel says so. An encrypted PDF gets a plain note (the renderer refuses it) instead of a render. |
| Documents — docx, xlsx, pptx, odt family | PARTIAL | Read on the phone and shown readably, labelled in the panel *"text view (formatting simplified)"* — words, order, tables-as-rows and slide/sheet structure survive; fonts, colours, layout and embedded pictures do not, and the label says so. If a huge document runs past the preview's limits, the shown text says that too — content is never silently dropped. A .csv file opens as text (it is text), even if a spreadsheet program tagged it with its own type. |
| Documents — old .doc / .xls / .ppt | **DOWN, named** | The old binary formats have no reader in the app, and none was faked. The panel line reads: *"I can't open the old binary .doc format in the preview yet — if you save it as .docx I can read it here. Use ↓ to save a copy to Downloads."* (with the matching extension for .xls/.ppt). |
| Text — txt, md, code, csv | PARTIAL | The existing formatted preview plus the editable source view, unchanged — the source law stands. |
| Anything else — zip, apk, exe, no type | **DOWN, named** | One plain line in the panel: *"I can't open .zip in the preview yet — use ↓ to save a copy to Downloads."* (A zip's contents list exists in her attach read-back; the panel doesn't render archives — a decision on record, not an oversight.) |

244 checks cover the sorter — every type above, the down-naming, the document extraction against sample files, and privacy pins (no online viewer anywhere in the code).

---

## Cleanup — the full sweep (your order, 03:25)

Two sweepers went through the whole tree — code in one, files and test fixtures in the other: 25 code findings; 189 files inventoried with 11 findings. The guard held: **cleanup changed nothing you can see or touch.** The three fixes below change only how failures behave (they record errors instead of swallowing them, and the like) — deliberately, and they're listed. Anything whose removal would change behaviour was left in place and flagged for your word, in the next section.

### Removed, each with its evidence
- A stale 3,243-line duplicate of the chat file (`NovaChat.kt.orig`) — referenced by nothing.
- A second stale duplicate (`NovaMainActivity.kt.orig`, 244 KB) — created by this build's own merge work and caught by the review panel still sitting in the tree unrecorded. Deleted, and recorded here because the panel was right to flag it: a cleanup list that misses one is a list you can't trust.
- An unused script (`emergency-build.js`) and the baked-background logo file — zero references; the logo file's removal rides F7.
- Six icon files nothing references; an orphan test stub; a stale test runner that had been superseded (its one live reader was re-pointed first).
- The tap-to-reveal-name trick in the panel rows — a leftover of a struck design; the labeled rows show names always, and the now-unused helper went with it.
- A duplicate master logo at the lane root (two copies of one picture under two names, outside the shipped app) — one kept.

### Fixed
- **Save failures were silent.** If saving your data failed, the app swallowed it without a trace. It now records the failure on the store itself — the app still never crashes over a save, but the failure is no longer invisible. (One tempting route — writing the record through her journal — was rejected on evidence: the journal writes into the same store and would have looped.)
- A naming collision where one of her screen-painting helpers shadowed a theme token of the same name — renamed, so the next reader can't pick the wrong one.
- Words left over from struck designs in live text: her prompt still listed a "Feed" tab (removed by your law) — corrected; the Settings help still described five tabs and claimed there is no preview panel — rewritten true.
- One test was quietly testing *another build's* file (an old lane's v15.1.0) instead of this one — re-pointed at this build. A test aimed at the wrong binary is worse than no test.

### A mistake made and undone during cleanup, stated plainly
Two groups of theme tokens were deleted on a sweep claim that nothing used them. The verification search was cut short and missed real uses (the options-card painter calls them). Both groups were restored immediately and verified identical to the theme work, byte for byte. The one token that genuinely has no caller stays — it's part of the deliberate token surface. This paragraph is in the report because the record should carry the worst honest version, not the tidiest.

## Decisions waiting on your word — in plain words

Cleanup left four things in place because removing them would change behaviour. Nothing happens to any of them until you say so; silence means they stay exactly as they are.

1. **The old web face.** Behind one always-open gate sits an old web-page version of Nova's face — about 200 lines that can never run, because the gate is always open the other way. *If you say yes:* it's deleted, after one check that nothing in her bridge still points at it. *On silence:* it stays, dead but harmless.
2. **The old bottom tab bar's machinery.** The tab bar itself is gone by your law, but the code that used to draw it is still in the file, tangled into live layout code. *If you say yes:* it's untangled and removed, carefully, as its own job. *On silence:* it stays, unused.
3. **A leftover word in your saved data.** Your saved app data still holds one entry labelled "feed" — it's data, not machinery; the Feed itself is long gone. *If you say yes:* the entry is dropped from your saved data. *On silence:* it stays, inert, in your data only.
4. **Small leftovers.** Three instruction files for the builder kit that nothing reads, and some icon/token sets the automated checks deliberately keep as "defined, unused" pins. *If you say yes:* they're reviewed one by one for removal. *On silence:* they stay.

## The chief-of-staff law (your adoption, 03:40) — what this build placed

Her rulebook and her live core both gained the mandate, worded the same in both places: she does not merely answer — she runs your day the way a chief of staff runs an office: manages, organizes, remembers, researches, solves, and acts on your behalf *within your confirmation rules* (those rules outrank the blueprint wherever they conflict — named conflicts: she never books/sends/spends unasked; the volume law caps surfacing; the PC stays the workshop; permission grants stay your tap).

The concrete new behaviour: **a day briefing**, composed from her own stores on the phone — your agenda from tracked reminders, things needing your eye, open loops, your goals still in play — opening with *"Here's your day."* and the date. It shows at your first chat turn of the day, and again the same day only if its contents actually changed; it never appears with nothing in it. The weather slot is built, and its line is honestly **DOWN**: *"Weather is DOWN: no weather source is wired on this phone yet, so I won't guess at it."* Goals and tasks carry no due dates in her stores, so the briefing never presents them as dated. Its on-phone showing is owed (first chat turn of a day on the A16).

Coverage of the blueprint's 19 sections — **PLACED** means this build added it; **ALREADY LAW** means an earlier build already carries it (the machinery exists and shipped; this build didn't re-prove it); **LATER** means it rides a surface that doesn't exist yet; **GAP** means nothing carries it and that's stated, not papered over:

| # | Section | State |
|---|---|---|
| 1 | Personal life management | PLACED (the mandate; machinery already shipped) |
| 2 | Calendar | ALREADY LAW (reminders + calendar connections; no on-phone calendar-event store — named limit) |
| 3 | Communications | ALREADY LAW (mail/messages connections, notification relay, calls under your approval rules) |
| 4 | Intelligent memory | ALREADY LAW (layered memory, your hand controls, snapshots and rollback) |
| 5 | Research | ALREADY LAW (web skills; the workaround-search rule; intake verdicts) |
| 6 | Device control | ALREADY LAW (full-control law; location lands in this build) |
| 7 | Coding | ALREADY LAW (PC is the workshop; emergency builder for PC-down) |
| 8 | Task management | PLACED (the briefing surfaces tasks/goals/tracked items before you ask) |
| 9 | Finance | ALREADY LAW (bank connection level; no on-phone finance store — named limit) |
| 10 | Shopping | LATER (web/PC connections only; no phone-native surface yet) |
| 11 | Travel | GAP (no itinerary machinery on the phone) |
| 12 | Health organization | ALREADY LAW (health connection bridge; read/organize level) |
| 13 | Smart home | GAP (no machinery anywhere yet) |
| 14 | Voice | ALREADY LAW (calls, voice interaction, her voice law) |
| 15 | Proactive intelligence | PLACED (the day briefing — the first working proactive surface) |
| 16 | Agent capabilities | ALREADY LAW (she may staff asked work with worker agents) |
| 17 | Specialized agents | ALREADY LAW (the ten reviewers; PC worker staffing) |
| 18 | Security / permissions | ALREADY LAW (approval matrix, vault, grants stay your tap) |
| 19 | The ten exceptional traits | PLACED (bound into the mandate in both placements) |

Totals: PLACED 4 · ALREADY LAW 12 · LATER 1 · GAP 2 — 19 of 19, none dropped.

## The review panel — what it caught, and what was done

The ten reviewers read the build cold. Two voted ship; seven voted no-ship on the first pass (one seat's no-ship rested on its majors alone). Their ten blockers, and the cures — all before freezing, all re-tested:

1. The stale duplicate file cleanup had missed → deleted, and listed above.
2. Your exact location was riding every prompt, dressed as "read live" → standing context now carries your rounded area; "read live" is gone; the refresh gate is wired for real.
3. The terminal's control keys looked live in modes where they could do nothing → the bar is dimmed and disabled outside a true session.
4. The terminal protocol could strand a session on the PC and had no output bound → the phone now retires pending sessions explicitly, draws output in bounded beats, and the spec pins the PC's duties (kill on disconnect, one session, named shell).
5. The builder's headline outran its proof, and its try-order was left "to decide" → the order is restored to v15.2.2's, and §F6 leads with DOWN.
6. The two decisions left to you were written in programmer terms → rewritten in plain words above (one of them — the try-order — is no longer a decision at all; it's done).
7. The terminal's labels were acronyms → plain words, in the app.
8. The build's own correction log lacked named sign-offs → completed, item by item, in the fence record.
9. Three headings led with the good news and buried the operative verdict → every heading in this report leads with the state you'll actually meet.
10. The briefing opened with "I've got it handled" → it opens with "Here's your day." — the sections carry the confidence now.

Majors cured the same way include: PDF pages held all at once in memory (now in parts), document previews silently dropping content past a limit (now stated in the text), a spreadsheet-tagged .csv landing on the wrong down-line (fixed at the sorter), and the briefing adapter wired where only one of her two brains could reach it (now wired for both). Majors answered in writing rather than code: the panel's size as a file (2,580 lines — the sorter and extractor were split out as pure files; the rest is one panel's honest bulk, named as debt for a future build, not refactored on the eve of a freeze), the four look-alike panel-row builders (same reasoning), and the scope note — this charter grew from 7 items to 13 plus a sweep plus a law adoption inside one build, on your dated orders; the record shows each addition arriving. Two ship-votes' reasoning stands in the panel record alongside the cures.

## Where this build differs from the preview, on purpose

Three detail differences from the touchable preview, named by the shell work and kept: the drag limits are the layout's own clamps rather than the preview's pixel maxima (the range you can drag to is the same; the numbers behind it differ); the preview's slight easing lag on drags is not copied — drags are immediate, which reads better on a real thumb; and there is no name written under the logo — your bare-face law (no words on the resting face) outranks the preview's name plate.

## Still owed — your gates

1. **Your A16 eyeball of this build against the preview, side by side** — the deciding gate for F1–F5, F7–F9, F13.
2. **The emergency builder's sample build on your A16** — the F6 gate. It reports DOWN until it passes.
3. **Location on the phone** — your permission tap, a live "where u at", and one near-me question answered without you naming a place.
4. **The ConnectBot tap** — opens your PC entry, or the one-line dialog if the app isn't installed.
5. **The briefing on the phone** — first chat turn of a day shows it once; a second turn doesn't repeat it unchanged.
6. **The terminal's full proof** — waits on the PC build's half, then a full-screen program driven from your A16.
7. **Your word on the four flagged cleanup items** — plain-words section above; silence keeps them as they are.
