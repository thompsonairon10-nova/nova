# Nova — the full coding & debugging report

**What this is.** Every coding and debugging attempt in this whole chat, from the first Nova on 2026-11-10 to tonight, 2026-11-21 — what was built, what passed, what failed, why it failed, and what happened next. Nothing is smoothed over. Where the records keep a bad number, this report keeps the bad number.

**How to read it.**
- **PASS** = a check, a build, or a delivery that succeeded, with its number.
- **FAIL** = a check, a build, or an attempt that failed. Every FAIL that mattered carries its cause and what was done about it.
- **Battery** = the full check run a build must survive before it can ship. A full battery in the recent builds is **7,000+ checks** across 120+ suites.
- **The named exception.** Four checks in one suite (`vc102-link-check`) try to open live network sockets from inside the build machine. The build machine's own permission gate blocks Java programs from opening network connections, so those 4 legs cannot run here — the code behind them was proven a second way (a Python client ran the same checks end to end and passed). The owner was told, and on 2026-11-19 he said "Send it." Those 4 legs are called **the named exception** everywhere below. They are the only standing red in the line, and they are red because of the room the checks run in, not because of the app.
- **Worst honest number.** When a build ran its battery more than once and the runs differ, this report names the worse run as the number that counts and says the better run exists. That is the house rule and it is followed throughout.

## The totals

| | Count |
|---|---|
| Builds covered in the main line (vc94–vc136) | 40 build numbers — vc119–vc123 were never used (no builds exist under those numbers in the records) |
| Delivered to the owner's phone (in this span) | vc94, vc95 (Nova AI, a separate app), vc97, vc98, vc99, vc100, vc101, vc102, vc103, vc104, vc105, vc106, vc107, vc108, vc109 (shipped as code 116), vc112 (re-stamped 115), vc114, vc118-A (117), vc128 (118), vc129 (119) |
| Frozen, delivery still owed | vc96 (see the note in its entry), vc124 (the kit), vc125 (she carries her source), vc133 (the auto-update fix) |
| Built and checked, waiting for their freeze turn | vc110, vc111, vc115, vc116, vc117, vc118-B, vc127 (close-out) |
| Deleted / removed by the owner's order | vc126 (voice — built, parked, then deleted), vc113 (relay — removed before it ever went live) |
| In flight tonight (2026-11-21) | vc133's bake, vc127's freeze, and the vc130–vc136 builds |
| Full battery scale today | 7,303 PASS / 4 FAIL is the latest battery of record (vc133's freeze) — the 4 are the named exception |
| Device proof | The owner's phone is the final gate. Most builds carry "device proof pending" legs; the proofs he has given are named in their entries (Nova AI's Linux, chat edits, the Book file arriving whole) |

Every delivered build was verified from the shipped file itself before delivery: size, MD5, SHA-256, version stamp, and the lineage signer (certificate SHA-256 `0c18ffe6…`) — the same signer on every build in the line.

---

## Before the main line — the first days in brief (2026-11-10 → 2026-11-13)

Nova started as a web page, then a small installable app that grew version by version (v1–v11.5, then the v12 line). The honest shape of those days: fast building, real defects found by review panels and by the owner, and several builds shipped as PARTIAL with their open defects named. The ones that matter for this report:

- **v1–v8 (2026-11-10).** First APKs: WebView chat, then native phone powers, contacts, on-device memory, the reference tab layout. A review of v8 found 1 Blocker + 9 Majors (worst: the active tab invisible in light theme) — all fixed and rebuilt before delivery.
- **v9.** The headline defect of the early era: in v6–v8 the Feed, Ideas, Goals and Library pages never actually appeared — a display rule hid every page except Chat, and the proof screenshots only covered Chat, so it shipped unnoticed three times. Found by a full click-through; fixed; 161 checks PASS. Rule that came out of it: a proof set that covers only some screens proves only those screens.
- **v10 / v10.1.** 256/256 checks PASS on v10. The owner's report "open YouTube says not installed" was a real defect: Android's package-visibility rules plus an opener that turned "no answer" into "not installed." Fixed in v10.1 (273 checks PASS), final audit still PARTIAL — the native open-app path had no test, and that was stated.
- **v11 / v11.1 / v11.2.** v11 delivered as PARTIAL with named open defects (a reminder could confirm falsely, Feed posts had no timestamps because a helper was called but never defined, duplicates accumulated). v11.1's review rounds kept returning PARTIAL; one headline correction: the "forget everything" cloud revocation did not work as described — the wipe cleared the login token before its own delete requests were built, so they fired unauthenticated. v11.2 shipped at the owner's word with one known minor defect aboard (a duplicate "Welcome back" after upgrade, 837/840 checks — the 3 failures were that defect plus a known test flake; the record keeps the worse 32/34 number for the flaky phase, not the clean re-run).
- **v11.4 — frozen, never sent.** The battery caught a real defect: the "New in v11.4" post re-appeared at EVERY app open, because a flag was written in two of its three homes and never restored. The owner chose HOLD. The one-line fix shipped as v11.4.1 (941/942 checks). A later full audit of v11.4.1 found one Blocker: "Forget everything" silently deleted only the main store — an annotation sat on the wrong method — and the owner was told not to rely on the wipe until the fix build (v11.5) landed.
- **v11.5.** The wipe proven three ways (round trip 18/18; a test against the real bridge class 2/2). Battery 1,067/1,068 — the one failure was paperwork plus a live-execution leg blocked by the environment. Delivered.
- **v11.6 — stalled, never shipped.** Three successive build leads stalled with no file produced. No frozen build exists in the records.
- **v12.4 — the 4 GiB wall.** A full-language build died twice at packaging: first a dexing tool crashed on a library file (cured by switching the dexer, proven first), then the archive crossed 4 GiB — a hard limit of the Android packaging tools. The owner cut the scope to the major languages built in, the rest on demand. The battery of record for the shipped file read OVERALL FAIL as composed (2,073/2,128 web-side checks; the phone-side suites passed), the review panel voted it a test build only, and it carried a named head defect (the in-app version text still read "12.3"). It shipped as a test build with all of that stated. Its 851 MB file then defeated every normal delivery route (the file host refuses above a cap proven by probe: 100 MB parts pass, 200 MB refused); it reached the owner as nine parts that re-joined to the exact shipped hash. No install on his phone is recorded.
- **vc61–vc93 (the lane era before vc94).** Thirty-plus builds: faces, terminal, assistant duties, learning, the steps form, audits. Several sat HELD or freeze-ready for days because parallel builds kept killing the dexer out of memory (exit 137 — the machine, not the code); a compile queue was imposed, and their content was finally proven inside the vc87 combined build. vc84 has a charter but no freeze record. vc86/vc87/vc88 shipped files share one MD5 — they were documents-only re-publications of one binary, not three separate feature builds (see "Where the records disagree").

---

## Build by build — the main line

### vc94 / v15.5.7 — defect fixes + orders (2026-11-19)
What: a floating logo covering messages, a self-watch flooding chat with duplicate defect posts, a self-heal "crash loop" that was really a manifest mismatch, the full model list, and a set of face orders.
Attempts: four battery runs before the freeze — run 2 read **4,910 PASS / 20 FAIL** (stale expectations and pin collisions, all triaged); the frozen battery of record: 87 suites, all ok, **4,936 PASS / 0 FAIL**.
Outcome: **FROZEN**, code 94, 43,963,403 B, MD5 `5a06ed69…`. Delivered.

### vc95 / v15.5.8 — Nova AI, a separate app with her own Linux (2026-11-19)
What: a second app (`com.nova.ai`) that installs beside Nova, with a full Linux inside her as her only builder, plus a door that imports her memory/chats from Nova's backup file (a bad file is refused whole, never half-applied).
Attempts: 4 builds — build 1 failed the badging gate (component names would have resolved to nothing), build 2 failed on an invalid manifest, build 3's new payload gate died silently and was repaired to fail loudly. Battery run 1: **4,992 PASS / 13 FAIL**, all 13 triaged to named causes (two were the battery being run from the wrong folder — a recurring trap, see the debugging section). Battery of record: 89 suites, **5,010 PASS / 0 FAIL**; her Linux packages verified 72/72 against the official index.
Device proof: **PASSED** — the owner installed the proof on his A16; his screenshot shows her Linux alive inside the new app (shell, Python 3.14.10, all exit 0). That proof opened the full build.
Outcome: **DELIVERED** 2026-11-19, code 95, 280,499,347 B, MD5 `1898c859…`.

### vc96 / v15.5.9 — steering build + environment-driven signing config (2026-11-19)
What: a steering build on the vc94 line; the signing setup moved to environment variables with the lineage values as defaults — no new key material was created and the shipped file carries the same lineage certificate.
Attempts: five batteries. Battery-1 (**5,070 PASS / 11 FAIL**) was run from the wrong working directory and read a stale lane — recorded as an artefact, not a product number. Battery of record: 92 suites, **5,097 PASS / 0 FAIL**.
Outcome: **FROZEN** 2026-11-19, code 96, MD5 `fff07414…`. Its one upload attempt (2026-11-19) was declined at the approval step and never retried; the register of delivered links carries no vc96 link. (The line of record's blanket line "codes 87–116 delivered" and this build's own record disagree — see the last section.)

### vc97 / v15.5.10 — journal, snapshots, archive, retrieval, chat summaries (2026-11-19)
What: her memory machinery — a journal that keeps raw lines, snapshots, an archive, retrieval, and chat summaries (five new check suites, 198 checks, each green alone before joining).
Attempts: battery-1 had 4 failed suites (stale wording in the new documents — fixed by rewording the documents, not the gate; two harness faults; a census). Battery of record: 97 suites, **5,275 PASS / 0 FAIL**.
Outcome: **DELIVERED**, code 97, MD5 `e751ef10…`.

### vc98 / v15.5.11 — the three loops + the name rule (2026-11-19)
What: the owner's own ten-step debugging loop, app-building loop, and coding loop carried into the app as her working method, plus the permanent rule that her documents and build records carry no maker's name (functional provider/model names excepted), enforced by an automatic scan that blocks release.
Attempts: a probe battery flagged 6 failures outside the new work; each was fixed at its root or corrected pre-freeze with its reason recorded. Battery of record: 102 suites, **6,024 PASS / 0 FAIL**.
Outcome: **DELIVERED**, code 98, MD5 `85214da6…`.

### vc99 / v15.5.12 — premium themes (2026-11-19)
What: complete light and dark themes rebuilt token for token to the owner's spec; documents set 28 → 29, verified inside the shipped file.
Attempts: battery of record (run 2): 104 suites, **6,032 PASS / 0 FAIL**. (Run 1's total is not quoted in the fence — not in the records.)
Outcome: **DELIVERED**, code 99, MD5 `5990ec1f…`. Device proof (both themes on his phone) still pending.

### vc100 / v15.5.13 — documents only: her IDE face enters her documents (2026-11-19)
What: no behaviour change — one new document (`ide.md`) and its plumbing; the tree differs from vc99 in exactly six files.
Attempts: battery-1 **6,027 PASS / 3 FAIL** — all three were the build team's own staging omissions (standing record files not copied into the build folder), fixed by copying them byte-identical; no app file changed. Battery of record: **6,037 PASS / 0 FAIL**.
Outcome: **DELIVERED**, code 100, MD5 `03b743ba…`.

### vc101 / v15.5.14 — the router (2026-11-19)
What: one "Nova" entry on her provider list running four seats over one stored key: Planning → `xiaomi/mimo-v2.6-flash`; coding/debugging/tools → `meta/muse-ember`; phone automation → `openai/gpt-6-sol`; voice → `meta/muse-spark-1.3` (standard tier only; the contributor id is barred and a check proves its absence). No key → the picker refuses plainly and nothing is sent.
Attempts: battery-1 **6,074 PASS / 3 FAIL** — three pre-existing pins collided with the chartered change; each was corrected pre-freeze and proven with a mutation control (a deliberately broken copy fails, the real tree passes). Battery of record: **6,077 PASS / 0 FAIL**; the router suite 35/35.
Outcome: **DELIVERED**, code 101, MD5 `375f1b6f…`.

### vc102 / v15.5.15 — the PC connection build — and the named exception is born (2026-11-19)
What: the phone↔PC connection restored (rides the phone's Tailscale app, pairing by QR, the secret stored only as an encrypted token), a permission-diagnosis door, and a single pending-action card over the chat bar.
Attempts: battery-1 failed 6 suites (staging omissions, five pre-freeze gate corrections, and one real code fix — two hard-coded colours the theme census caught). Battery of record: **6,118 PASS / 4 FAIL**.
The 4 FAILs: all in `vc102-link-check` (18/22 in that suite) — live-socket legs (health probe, name resolution, WebSocket connect, hello frame). Cause: the build machine denies Java programs any network connection (its permission gate answers with a plain-text banner instead of the destination); the same server half was proven end to end by a Python client (health 200; right key → connected + hello; wrong key → 403). The owner was offered "flip the gate and re-run" vs "deliver with the gap" and said **"Send it"** — the named exception.
Outcome: **DELIVERED under the named exception**, code 102, MD5 `3815b007…`.

### vc103 / v15.5.16 — her own direct route + the tapping fix (2026-11-19)
What: her own privileged helper for phone settings (started through her own ADB leg, token-guarded, no general proxy), route order direct → fixed routes → honest BLOCKED, every route verified by her own re-read; and a fix so after a tap she reads the screen and works the panel's own switch.
Attempts: the spike passed first. Battery of record: 109 suites, **6,155 PASS / 4 FAIL** (the named exception).
Outcome: **DELIVERED**, code 103.

### vc104 / v15.5.17 — terminal command line + commands from chat (2026-11-19)
Attempts: battery-1 **6,230 PASS / 7 FAIL**; battery of record **6,233 PASS / 4 FAIL** (the named exception; the other 3 from run 1 were disposed before run 2).
Outcome: **DELIVERED**, code 104.

### vc105 / v15.5.18 — the steps form, amended (2026-11-19)
What: the owner's five changes to how her work steps show.
Attempts: battery-1 **6,303 PASS / 10 FAIL**; battery of record **6,313 PASS / 4 FAIL** (the named exception).
Outcome: **DELIVERED**, code 105. The PC IDE received this same build as a whole-app update the same day (see the PC IDE entry).

### vc106 / v15.5.19 — when she's blocked, she pivots (2026-11-19)
Attempts: battery-1 **6,373 PASS / 6 FAIL**; battery of record **6,379 PASS / 4 FAIL** (the named exception).
Outcome: **DELIVERED**, code 106.

### vc107 / v15.5.20 — her Linux moves inside Nova herself (2026-11-19)
What: the vc95 engine ported into Nova (inside Linux + JVM); the old Termux bridge and terminal panel out; target level 35 → 28.
Attempts: three runs reported; run 3 is the battery of record: **6,356 PASS / 4 FAIL** (the named exception). One record conflict lives here: a library census (`libaaudio.so`) exists on disk both as a raw FAIL and as a PASS after a pre-freeze judgement that the library is OS-provided — it was not a clean re-run, and both forms stand in the records.
Outcome: **DELIVERED**, code 107.

### vc108 / v15.5.21 — the memory build (2026-11-19)
What: memory limits, session search, tool-result pruning, bounded tool loading, a 30-message fold.
Attempts: run 1 **6,643 PASS / 5 FAIL** (one real failure beyond the exception, disposed); battery of record (run 2): **6,648 PASS / 4 FAIL** (the named exception). One internal disagreement: the design derives a 72,000-character tool budget; the shipped constant is 78,000 by a ruling on a re-measured census. Both numbers are in the records.
Outcome: **DELIVERED**, code 108.

### vc109 (build number) / v15.5.24, code 116 — the image door (2026-11-19 → 20)
What: `generate_image`, her 19th tool. Naming trap, stated plainly: the build number is 109 but it froze late in the order, so its shipped code is **116** under the freeze-order rule.
Attempts: five battery runs, all logged — runs 1–4 each went red on different legs (two pins from this build's own chartered changes, disk legs, self-heal legs), each corrected pre-freeze or proven an environment artefact. Freeze run (run 5) is the battery of record; the lane record keeps the run history, and the freeze battery closed with only the named exception outstanding.
Outcome: **DELIVERED** as v15.5.24, code 116. (One records tension: a build report calls the file "only FROZEN" while the line of record counts code 116 as delivered — see the last section. The delivered file itself no longer exists on disk; its record is its fences and the delivery result. That loss matters — see vc128.)

### vc110 — talk/work routing (built 2026-11-20)
What: talk turns answered by ERNIE, work turns routed to the working seats, a sixth reasoning seat, "Nova" opens a chat, and the picker label shows the model actually serving.
Attempts: battery 1 **7,158 PASS / 11 FAIL** (the 4 exception legs + 7 triaged). Battery of record: **7,182 PASS / 4 FAIL** (exception only); the talk-routing suite 70/70. One named residual: the reasoning seat is proven by checks but no shipped setting calls it yet.
Outcome: **PREPARED** — built and checked; it freezes in line order, after vc118-B.

### vc111 — no queue prison (built 2026-11-20)
What: stop acts at once (a pure matcher at the head of send, never stored or queued), steering replaces the queue, parallel work by default with nine named serial exceptions.
Attempts: the first full run was the worst honest complete run of the era — **7,085 PASS / 42 FAIL** — through an uncompilable start and several re-runs. Battery of record: 125 suites, **7,148 PASS / 6 FAIL** — the 4 exception legs plus 2 legs that need a built APK in hand and clear at the freeze build; its own suite 48/48.
Outcome: **PREPARED** — freezes after vc110.

### vc112 / v15.5.23 — steps one at a time + the Linux setup fix — AND the version-code collision (2026-11-20)
What: steps shown one at a time, and the Linux setup fix. On the owner's phone this build proved itself: her Linux setup completed end to end and she wrote a real Kotlin + Compose project (a 3D calculator) into her workspace.
Battery of record: 118 suites, **6,866 PASS / 4 FAIL** (the named exception).
The collision: this build shipped first at code **112** — but vc114 (code 114) had already shipped, and Android refuses to install a lower code over a higher one. The owner hit it himself ("It won't let me install," 2026-11-20 02:37 EST). Ruling that came out of it, now permanent: **codes follow freeze/delivery order, never build number**, and every new code must exceed the highest delivered code, verified from the binary.
Outcome: **DELIVERED** as v15.5.23 — first at code 112 (that file will not install over v15.5.22; do not use it), then **re-stamped 115** and re-delivered. Code-112 file MD5 `13d5fbcb…`; the re-stamped file's MD5 is not in the records sampled.

### vc113 — the relay — REMOVED, never went live (2026-11-20)
What: a relay build. The owner ordered "Remove relay" on 2026-11-20; the build was stopped the same morning, mid-build. Nothing shipped, nothing went live, its activation gates were never met. No battery exists in the records.
Outcome: **REMOVED.** Its design papers stay on disk as a dead record.

### vc114 / v15.5.22 — the helper handles it (2026-11-20)
What: her privileged helper expanded; a contacts root fix.
Attempts: one run read 116 suites, **6,699 PASS / 8 FAIL** (the 4 exception legs + 4 real failures, disposed). Battery of record (run 3): **6,703 PASS / 4 FAIL** (exception only).
Outcome: **FROZEN + DELIVERED** 2026-11-20 as v15.5.22, code **114**, 417,732,668 B, MD5 `bd42304d…`. (vc112's frozen file is recorded at exactly the same byte size with a different MD5 — neither record explains the identical size; see the last section.)

### vc115 — the review stays backstage (built 2026-11-20)
What: the automatic review pass and its "My review — automatic:" text removed from her answers entire; the output check still runs backstage into her journal only.
Battery of record (run 4): **7,099 PASS / 4 FAIL** (exception only); the grudge gate 11/11.
Outcome: **PREPARED** — freezes after vc117.

### vc116 — the cabinet (built 2026-11-20)
What: her memory reorganised as tiered labels (one-line scan / overview / full text), demoted items keeping their one-line label, and session-end self-filing of facts and decisions.
Attempts: the build was killed repeatedly by the environment (a compile kill, two service-restart kills). Battery run #1 (the complete run, kept as the worst honest number): **7,132 PASS / 7 FAIL lines; 122 ok / 5 failed suites of 127** — the failures were the 4 exception legs, a load flake (standalone 134/134 PASS), load-starvation falses, and **one real defect the battery caught**: a branch fixture crashed on a real code fault, fixed at the root. A later merged-results view reads 125 ok / 2 false; both numbers stand in the records.
Outcome: **PREPARED** — proof binary 417,798,281 B, SHA-256 `14af856b…`. Freezes after vc111.

### vc117 — repo links (built 2026-11-20)
What: a repository link sent to Nova means she clones it into her Linux intake and reviews it read-only, without asking, and reports a verdict (use it / take the know / reject it). Nothing from a clone ever runs on its own.
Attempts: run 1 printed **7,137 PASS / 9 FAIL** — the daily summary kept the headline "7,137 passing, only the 4 exception legs failing"; the build's own final report records all 9, the other 5 resolved by standalone green re-runs. Both numbers stand. Its own suite: 60/60.
Outcome: **PREPARED** — freezes after vc116.

### vc118-A / v15.5.25, code 117 — baked key, full mail, creator credit, ERNIE start (2026-11-20)
What: the provider key baked in so she works on first open (injected at build time, never written into the tree; the built file was searched and carries no readable trace of it); every key-entry door in Settings removed — the only choice surface is the provider/model picker; full mail (read/write/draft/send, real server drafts); creator credit "Airon D Thompson"; shipped text stops presuming the user is the owner; she starts on ERNIE at first open.
Attempts: battery run 1 (pre-re-pin tree) **7,088 PASS / 23 FAIL**; battery of record (run 3): 124 suites, **7,110 PASS / 4 FAIL** (exception only) — and the same battery run against the delivered baked binary: **7,110 PASS / 4 FAIL**.
Outcome: **FROZEN + DELIVERED** 2026-11-20 as v15.5.25, code **117**, 417,765,513 B, MD5 `01d883e3…`. Its first download link later rotted and the file was re-sent (see the delivery episodes).

### vc118-B — the connectors (built 2026-11-20)
What: a connector platform plus eight connectors (GitHub, finance via Plaid — read/refresh only, zero money movement — Spotify, Dropbox, Zoom, and the three Meta services by app-driving); her tools grow 25 → 32.
Attempts: four battery runs — the environment killed long runs (one run died at 107 of 131 suites: 6,141 PASS / 14 FAIL as it fell). Final verdict of record: every one of the 131 suites green apart from the 4 named-exception legs; no other reds, no not-run items. Named debts: no real public client IDs are staged for GitHub/Spotify/Dropbox/Zoom (creator-side actions for the owner), so those legs read NOT_CONFIGURED until he does; the Zoom live token exchange is unproven; per-connector device proof is owed.
Outcome: **PREPARED** — freezes after vc109's line position, in the order of record.

### vc119–vc123 — no builds
Not in the records. No build folders, charters, fences, or log entries exist under these numbers. They were simply never used.

### vc124, code 118 on paper — the APK kit in her Linux (frozen 2026-11-20)
What: the Android packaging tools inside her Linux (the 37.0.0 tool set, the android-35 platform, adb/fastboot, kotlinc) so she can build installable APKs for OTHER apps she writes — each with its own per-app key, never her lineage signer. Nova herself is never built on the phone.
Attempts: the freeze battery (one unbroken run on the final tree + proof binary): **zero failed checks in the entire battery**. Four legs are AArch64-execution legs this machine cannot run — they ride as DEVICE PROOF PENDING, not as passes. Incident inside the build: three large files vanished in the rebuild window; the payload was verified 152/152 identical to the pre-loss manifest and re-proven end to end.
Outcome: **FROZEN** 2026-11-20 at paper stamp 118 / v15.5.26, proof binary 576,854,153 B, SHA-256 `1a6fc4a6…`. No deliverable binary exists yet — it bakes and delivers at its turn in the line, re-stamped by delivery order. (Its paper stamp 118 collides with vc128's delivered 118 — see the last section.)

### vc125, code 119 on paper — she carries her source (frozen 2026-11-20)
What: her complete app source inside her (218 entries, ~4.97 MB raw → 1.44 MB zipped), readable/searchable/quotable while she works, wired into her debugging loop so a failure maps to the failing system's real source. Hard exclusions, all gate-enforced: no lineage signer, no baked-key data, no build outputs. Carriage + consultation only — not self-rebuild.
Attempts: build runs 1–2 **died at packaging on the disk quota** (the volume showed 45 GB free; the account quota was the wall). The build team purged ~50.6 GB of regenerable scratch from five closed delivered builds (no tree, record, or artifact touched) and run 3 built green. Battery (worst honest): parity 125 suites / 123 ok; her seven source gates ALL PASS (source suite 52/52; a diagnosis walk produced a verified verbatim citation); the standing reds were the 4 named-exception legs, one suite that ran out of memory in the full run but passed whole standalone, and one fixture fixed by a pre-freeze correction at the pin. Six gate-expectation corrections in total, all pre-freeze, all with reasons.
Outcome: **FROZEN** 2026-11-20 at paper stamp 119 / v15.5.27, proof binary 578,296,013 B, SHA-256 `dcc212d1…`. Deliverable still owed (key bake at its turn; re-stamp by delivery order).

### PC IDE — the FIX line and the whole-app deliveries (2026-11-17 → 2026-11-19)
What: her desktop IDE app for the owner's PC, delivered as a whole app each time (never patches).
- Base freeze (2026-11-17): **300 checks / 0 failures**, delivered — with a headline blocker named in its own record: the tree installer's parameter binding was broken.
- FIX1–FIX3 (2026-11-17): delivered; review panels returned all-ten findings with zero blockers in the packages themselves; FIX3 left a named residual (an old terminal library pin) that became a blocker on the PC.
- FIX4: installed on his PC, then **stopped during dependency setup** (a file-lock error, EPERM). FIX5 (v1.0.5) was delivered as the answer but was never the install of record.
- FIX6 (v1.0.6): built + frozen, **HELD, never delivered**.
- FIX7 (v1.0.7): delivered, superseded before ever being installed.
- FIX8 (v1.0.8): delivered 2026-11-17 — the install of record for his PC.
- FIX9: built, **NOT frozen**; its longest check was killed three times by the environment; the build line then closed on the workshop side. Standing blocker of record (B-APP-1): the PC app is version 0.1.0-s1 in its whole-app delivery of 2026-11-19, not the FIX9 line.
- Whole app (2026-11-19): the vc105 steps-form build delivered as the complete PC app, 950,339 B.

### vc126 — her voice build — built, parked, DELETED (2026-11-20)
What: the five voice manners designed from the Dessa evaluation (barge-in, pause-aware turns, tone as information, voice-stays-voice, she opens the conversation — constrained), on her own voice machinery, ERNIE as the voice by the owner's ruling.
Attempts: construction completed. Build attempt 2 failed at compile on one real error: a constant that does not exist in the android-35 jar (`TYPE_BLE_DEVICE`); the first final report closed the build RED — no APK, battery not run. A fix build landed the one-token root fix; attempts 3–4 were then killed by the environment (a restart drain in the dex step; an out-of-memory kill in the compiler during the post-restart stampede); attempt 5 completed — BUILD OK. Battery (run to completion in parts after the runner was killed twice): **131 gates: 124 PASS / 7 FAIL** (6,360 PASS / 15 FAIL printed check lines). Two of the failing gates needed a ruling (stale pin vs real regression) that was never taken — one of them tripped the grudge gate: FREEZE BLOCKED.
Outcome: **DELETED.** Parked by the owner's order 2026-11-20 22:35 EST ("Hold the voic back park it"), then deleted by his order 22:53 EST ("Delete the voice"). Working material purged permanently (~5.9 GB freed). The charter, design, fence, and reports stay on disk as the record. Out of the line for good unless he re-charters it.

### vc127 — the SDK merge (close-out complete 2026-11-20; freeze in flight)
What: the wider SDK merge — the remaining packaging tools (aidl, dexdump, split-select) and platform pieces folded into the kit's payload, every jar hash-proven against the official archives.
Attempts (close-out): the merged payload file had been **lost from the workspace** before the close-out (cause unestablished — the same loss class as two earlier files). It was reassembled from the recorded sources under per-stage size gates and total content proofs — final file 534,446,639 B, census 19,169, SHA-256 `69331eb3…`, stamped payload v8 (the lost file's pin retired; content proven identical). Gate 4, run in full: parity **6,983 PASS / 8 FAIL** — all 8 dispositioned by proof (4 = the named exception; three legs pass standalone 163/0 — the parity runner never fills the fixture's staged pin; one leg passes standalone 32/0 once /tmp pressure cleared — the 512 MB temp disk under multi-build contention). Host end-to-end 4/0 — the merged script builds a hello-world APK end to end.
Freeze (pulled forward by the owner's order 2026-11-20 22:48 EST): merge onto vc133's frozen tree, stamp **121 / v15.5.29**. The first build and two finish attempts **died at packaging/signing on the disk quota**; the third finish records BUILD OK — proof SHA-256 `178cd4d2…`, safeguard copy on disk. The freeze battery is **still incomplete**: one segment stands at 4,197 PASS / 2 FAIL (two stream-apk legs), a further partial segment at 1,758 PASS / 1 FAIL (a rollback leg) — **none of these three FAILs has a disposition in the records yet**, and no freeze report exists.
Outcome: **IN FLIGHT** — close-out prepared and proven; freeze proof built; freeze battery unfinished. It bakes and delivers right after vc133.

### vc128 / v15.5.26, code 118 — she can change what's inside her chat (2026-11-20)
What: the `edit_chat_message` tool (her 26th) — targeted in-place edits of chat messages on the owner's instruction, each edit recorded on the message itself (previous text whole, diff, who, when), an "Edited" marker that opens the history, and a gate that re-reads the saved file before she may say "edited." New document chat.md (census 37 → 38).
Attempts: the build's first attempt was OOM-killed at compile under multi-build contention; the relaunch built OK. Phase 2 battery of record (the worst honest number, kept): **6,830 PASS / 18 FAIL** — 4 the named exception; 9 environment loss (below); 3 contention flakes, all proven passing standalone; the rest consequent pins corrected pre-freeze and re-run green. (The fence's disposition groups add to 19 against the manifest's 18 FAIL lines — see the last section.) Her own fixture: 86/86.
The freeze STOP: the freeze needed the delivered v15.5.24 file as its reference — and that file **no longer existed anywhere** (see vc109). A rebuild from its frozen tree matched size and stamp exactly but not the hash: the signed-APK pipeline is not byte-deterministic (zip-stage timestamps). Nothing downstream was touched. Under a named, dated sign-off recorded in the build packet, the five affected suites were **re-baselined** against the rebuilt reference: all five ALL PASS (437 PASS / 0 FAIL), zero expectation edits, and a grep proved no check anywhere pinned the old hash. Freeze battery attempt 1 died on a full temp disk; attempt 2 is of record.
The bake refusal: the first key pasted for the bake **failed its live check** — no spending cap, $0 usage, no expiry: not the dedicated key of record. The bake stopped. The second paste verified exactly (cap $100, spent $0.33241195 at that check) and the bake proceeded. No key value is recorded anywhere.
Numbers of record: freeze battery **7,203 PASS / 4 FAIL** (exception only), grudge 11/11, her fixture 86/86 — and the battery on the baked binary identical: **7,203 PASS / 4 FAIL**.
Outcome: **DELIVERED** as v15.5.26, code **118**, baked file 417,798,346 B, MD5 `2a552402…`. Device proof afterwards: the owner confirmed on his phone that chat edits work.

### vc129 / v15.5.27, code 119 — the Book (2026-11-20)
What: her customer book as a fifth tab — pipeline, due-today, searchable customers, one record per customer with a unified timeline; run from chat, its cards pullable into chat; the book's email rides her mail door (sent mail logs itself; known senders file themselves). Her 27th tool. Census 39.
Attempts: five build attempts (a compile catch fixed; one build discarded because its base copy had dropped the 373 MB Linux payload — restored byte-identical and proven the only omission by a full path-manifest diff; one killed in packaging by a machine restart). The battery caught **one real production bug**: the mail/brain layer's third tool form is hand-listed and had missed the new book tool — fixed at the root, rebuilt, and all three forms proven identical per seat. Phase 2 battery (run 3): 125 suites, **7,194 PASS / 5 FAIL** (the 5th an environment artefact, proven standalone 48/0). Freeze run 1 read **7,118 PASS / 5 FAIL — NO-FREEZE** on one leg: a fixture read a pins file from a folder the rebase copy had excluded; the file was restored byte-identical (MD5-verified) and the fixture re-ran 219/0. Freeze battery of record (run 2): **7,322 PASS / 4 FAIL** (exception only), grudge PASS, book suite 110/0.
The bake battery's first attempt was **void** — the check runner's paths pointed at the frozen tree, so it tested nothing ("build classes missing"). The runner was re-pointed at the bake copy and the real battery ran on the baked binary: **7,322 PASS / 4 FAIL**, identical to the freeze.
Outcome: **DELIVERED** as v15.5.27, code **119**, baked file 417,880,405 B, MD5 `486392f9…`. The working copy reached the owner as a chat attachment on 2026-11-20 22:20 EST after the download-service failures (see the delivery episodes) — his reply: "It works." A byte-verified backup also sits in his Drive.

### vc130 — the Settings build + the router law (in flight)
What: the whole Settings in the approved walkthrough look (index with state pills, every walked page in its approved form) plus the router living inside the provider tab — every seat shown with its real model id, every seat (and Images, and the Fallback) editable by the owner in the tab, a master "Use the router" switch, and the three removed providers out entire.
Attempts: the design landed in three parts on a copy of vc133's frozen tree. Proof build 1 compiled clean and **died at packaging on the disk quota** (the same hour as vc134's death, five builds running in parallel); 2.2 GB of stale temp folders that had ridden in with the base copy were freed, and the build was resumed from the packaging stage over its surviving outputs — no source changed, no passed stage re-run. The proof binary is built and verified from the file: 417,872,278 B, lineage signer, all build gates PASS; the documents pass landed (census holds 40).
Outcome: **IN FLIGHT** — battery and the build's closing reports are not in the records yet. No freeze, no delivery.

### vc131 — chat face: her mark in the bar + token usage (in flight)
What: her mark moves from a floating overlay into the chat bar itself (a restructured three-zone bar; the overlay and its clearance maths retired), and a plain "Token usage NN%" readout computed from the one honest seam (the compressor's anchor ÷ the model's window; a fresh chat reads 0%). The design named a trap honestly: her local brain has no stated window in code — the rule is "the stated window where one exists (1,024,000 on the router seats), else the 1,100,000 working ceiling," and on local-only use the readout sits at low single digits; her documents say so.
Attempts: the prepared proof built and verified from the file — **BUILD OK**, all post-build gates PASS, 416,946,588 B, MD5 `8f77092d…`, her mark aboard at exactly 36,531 B, the old overlay asset absent. Its first packaging attempt died on the same disk-quota wall and was resumed verbatim.
Outcome: **IN FLIGHT** — the battery stands at its opening stage in the records; no closing reports yet.

### vc132 — Plan/Build mode (in flight)
What: her + menu gains a fifth row — Plan mode (checklist) flipping to Build mode (hammer). Planning is the starting mode after every relaunch and blocks state-changing work mechanically (building, setting up, installing, sending, buying), while information work stays open (websites on ask, search, reading, research). Plus the owner's display rulings of the same evening: the Thinking display removed entire in both modes; steps show in Build mode only.
Attempts: the gate, the menu row, the display rules, the documents pass, and the check suite all landed on a copy of vc133's frozen tree. **The build then blocked on machine resources across four attempts**: run 1 died at compile on the disk quota; run 2 reached deep into compilation and died silently entering the dex step; runs 3–4 died silently at the link stage (the unsigned file truncated mid-write at ~186 MB; standalone probes with the same tool die the same way — the captured error is the runtime's kill marker, not a tool message; the payload file is byte-identical to the frozen base's).
Outcome: **IN FLIGHT** — no battery in the records yet; no closing reports yet.

### vc133 / code 120 — the auto-update fix + the soul document (frozen 2026-11-20)
What: the automatic day briefing removed from her chat entire (see the defect episode below), and the owner's soul document carried inside her as a document only — no governing effect on her personality, which he ordered unchanged. The PC link, its machinery, and its Settings page all stay, by his reversal. Automatic filing into her Ideas/Goals tabs is untouched — only the chat posting died.
Attempts: the freeze first **stopped**: a runtime safety check flagged the build's verification step, and the build team did not copy, stage, run the battery, or declare the freeze (its final report still reads "FREEZE NOT DECLARED" — it was never updated; see the last section). A ruling under the owner's standing build orders let it proceed; the safeguard copy was made and MD5-verified. Freeze battery run 1: **7,302 PASS / 5 FAIL** — the 4 exception legs plus one real leg: a Book fixture pinned the old document census (39) while this build truthfully carries 40 (the soul document). One gate-expectation correction (39 → 40), pre-freeze, with a named dated sign-off recorded in the freeze report and at the check itself; no behavioural assertion weakened. Run 2 is the battery of record: **7,303 PASS / 4 FAIL** (exception only), grudge 11/11.
The bake: the first bake launch **died silently** — no log, no binary; found only when the owner asked what was going on. Relaunched 2026-11-20 23:49 EST from a fresh copy of the frozen tree; the dedicated key was retrieved per the standing instruction and verified live before launch (check results of record: $100 limit, expires 2027-05-11, usage $0.3984 at that check). At the last record the relaunched bake was at the packaging stage.
Outcome: **FROZEN** at code **120** / v15.5.28, proof 417,864,086 B, MD5 `c018b0e8…`, census 40. Bake in flight; delivery still owes the battery on the baked binary, verification from the file, then delivery as a chat attachment. Device proof owed: the first send of a day posts no briefing.

### vc134 — the feed is all AI news (in flight)
What: her Feeds tab carried **zero** AI news — 17 hard-coded sources, all general news and social. This build swaps the sources only (18 verified AI feeds from 17 publishers; the social kinds removed as dead code; the cache versioned so no old-source item can render after the swap) and keeps the machine. Named honestly in the design: two AI houses publish no feed of their own, so their news reaches her through the AI press; two candidate sources were not shipped because they could not be verified.
Attempts: all 18 sources were verified live (HTTP 200, each parsing to at least 10 real items) and the code and documents landed. **Builds 1–5 all died to the environment, not the code**: build 1 reached the final zip stage and died on the disk quota; build 2 died at compile (same quota class); build 3 never confirmed running; build 4 was killed mid-compile by a **full machine restart**; build 5 was relaunched and its log ends at the compile stage. The code compiled clean in every attempt that reached compilation.
Outcome: **IN FLIGHT** — no proof binary, no battery in the records yet.

### vc135 — whole-message coverage, the "chat leakage" fix (in flight)
What: the fix for the defect in the episode below — a coverage rule in her core (with a mandatory twin in her local brain's scope, which never sees the main prompt), a mechanical pre-send completeness check (one bounded extra round, journal-only record, no text added to her answers), the turn-shape fix, and the door-route swallow fix.
Attempts: the design's load-bearing ruling: a purely mechanical check cannot judge whether an answer covered a message, so the mechanism is mechanical and the judgement rides one bounded continuation round, soft-failing to the standing draft on any error. In the build, a real root cause was found on this base: the wire translators were dropping prose written beside a tool call in two of the three forms (the third always carried it) — fixed. Builds: run 1 **failed at signing on the disk quota** (compile fully green first); run 2 died at packaging (same quota signature). The compiled outputs were complete, so the remaining stages were resumed faithfully from the build script's own steps. Proof: **BUILD OK**, 417,876,374 B, MD5 `51e50c29…`, all censuses PASS, staged for its battery.
Outcome: **IN FLIGHT** — no battery of record exists in the build's records yet (its battery log holds only an early runner refusal from before the proof build landed).

### vc136 — the coding & debugging database (chartered 2026-11-21, in flight)
What: the owner's order of 2026-11-21 00:10 EST — a database about coding and debugging, **for Nova to carry inside her**: error signatures → likely causes → proven fixes, debugging patterns by stack, language/tool references, consulted at her debugging loop's ranked-causes step and labelled as database knowledge.
Design (complete): the first design pass refuted its own starting idea — there is **no sqlite3 program in her Linux box** (only a library and Python's module), and a database file would be a black box she cannot quote as evidence. The form is therefore structured entry files + a generated index, riding the same proven road as her carried source. Seed plan: ~235 entries she can stand behind (Android/Kotlin 60, Python 50, JavaScript/Node 45, bash/Linux/git 45, networking/HTTP 35), every error text verbatim, every entry marked reproduced-in-her-box or documented-against-the-tool's-own-docs. Size budget 4 MB hard cap; the seed lands ~0.45 MB.
Attempts so far: entry authoring in progress in the records — 50 Python + 45 bash/Linux/git entries landed and schema-clean; the remaining stacks not yet in the records. No build, no battery yet.
Outcome: **IN FLIGHT** — it freezes last in the line, after vc135; the full-app final delivery follows it.

---

## The debugging episodes — the pure diagnosis stories

These are not builds. Each one is a symptom that was chased to a root cause, and most of them changed a rule or chartered a build.

1. **The 4 legs that can never pass here (vc102, 2026-11-19).** Symptom: four live-socket checks fail in every battery. Cause: the build machine's permission gate intercepts every network connection from a Java program and answers with a plain-text banner — the same root cause found on 2026-11-12, when Gradle downloads died with fake "SSL errors" and the SDK manager died in tunnelling; it was never an SSL problem. Fix/rule: the checks stay red at the worst honest number, labelled NOT-RUN by environment; the server half was proven by a Python client instead; the owner named it his exception with "Send it." If the gate setting ever flips, the 4 legs re-run on the frozen trees with no code change.

2. **The version-code collision (2026-11-20).** Symptom: the owner could not install v15.5.23. Cause: build numbers had stopped being delivery order — vc114 shipped (code 114) before vc112 (code 112), and Android refuses a lower code over a higher one. Fix/rule: the permanent versionCode rule (codes follow freeze/delivery order; each new code must exceed the highest delivered; verified from the binary). vc112 was re-stamped 115 and re-delivered.

3. **The reference file that could not be brought back (vc128's freeze, 2026-11-20).** Symptom: vc128's freeze stopped at its first step — the delivered v15.5.24 file it needed as a reference existed nowhere (not on disk; the download host refuses guest access to contents). Cause: rebuilding it from its frozen tree matched size and stamp exactly but not the hash — the signed-APK pipeline is not byte-deterministic (zip-stage timestamps; an earlier build had shown the same "same size, new hash"). Fix/rule: under a named, dated sign-off, the five affected suites were re-baselined against the rebuilt reference with contents-equivalence evidence (container/signature-level differences only), zero expectation edits, and a grep proof that nothing pinned the old hash. All five passed (437/0).

4. **"She doesn't read the whole message" — the chat-leakage defect (2026-11-20 → vc135).** Symptom (the owner's words): "She doesn't read the whole message / Or doesn't reply to the whole message." His screenshot: a multi-part message; she answered the greeting part, ran a notifications check, and the real ask was never answered. Cause, proven by a full inspection of the shipped code: **not** a truncation — his message reaches the model whole (appended verbatim, after window trimming, by construction it cannot be the one dropped, and no output cap is set). The real chain: (1) no whole-message coverage rule exists anywhere in her prompt, core, contract, persona, or documents — the only answering instruction is "answer helpfully and plainly," while brevity is instructed at three layers; (2) tools are advertised from the first round on the chat seat, and any prose written beside a tool call is demoted to thinking and never delivered, so the post-tool answer is a fresh generation with no duty to re-cover the earlier parts; (3) the free ERNIE seat is the weakest reader in the map, with no scaffolding. Two narrow real code drops also exist: messages *beginning* with a door shape (`idea:`, `remember:`, `remind me…`) are swallowed whole by the save route, and a second message sent while she is busy overwrote the first in a single queue slot (the queue half is vc111's rework). Fix: chartered as vc135 (above). Checker history, answered to the owner plainly: the backstage review pass was removed entire in vc115 by design; the surviving output check is journal-only and never checked completeness — before vc135, nothing checked a reply for completeness before it sent.

5. **The auto-briefing that would not stop (2026-11-20 → vc133).** Symptom (the owner's screenshots + words): her automatic "Here's your day" briefing kept posting into chat — PC-link failures, goals, ideas, weather — after he had asked her to stop it, and he wanted the PC link, goals, and ideas out of the chat. Cause: the briefing composer had exactly **one** trigger (at the head of her send path, before his message is even appended) and **no toggle, setting, or chat command existed anywhere** — which is why telling her in chat could never work. The PC failures reached chat only as failed actions inside the briefing's attention section. Fix: vc133 removed the trigger and the briefing machinery entire. His narrowing the same evening stands in the build: the PC link and all its machinery stay; her personality is unchanged; automatic ideas/goals keep filing into their own tabs — only the chat posting died.

6. **The download service that cut the files (2026-11-20 evening).** Symptom: the Book's download "doesn't work," then a 502 Bad Gateway, then the real cause in the owner's words: "It show 418mb but its only 400" — downloads arrived **truncated** (~400 of 417,880,405 bytes), and the installer refused the cut files. The safeguard copy on disk was verified intact (MD5 matched the record) and re-uploaded three times; the gateway kept failing. The built-in file host refused the file outright (HTTP 413, too large). A Drive upload completed and byte-verified (its MD5 equals the baked binary) but the owner declined that route. Fix/rule (his order, 2026-11-20 22:11 EST): **that service is out, permanently** — deliveries now go through this chat as attachments from the verified file. Confirmed working the same night ("It works"). The same size wall had bitten before: v12.4's 851 MB (nine parts) and the first v15.5.25 link rotting and being re-sent from the verified safeguard copy.

7. **Play Protect calls the builds harmful (2026-11-20).** Symptom: v15.5.23 and v15.5.24 installs were blocked as "harmful." Cause: the builds are developer-signed sideloads, not Play-signed — the flag is by design, not a defect in the files. Way through, told to the owner: More details → Install anyway, or turn Play Protect scanning off during install. He also never needs the older builds: each build carries everything before it.

8. **The disk that was "not full" but full (all era, worst on 2026-11-20/21).** Symptom: builds and batteries dying at packaging, signing, and temp-file steps while the disk showed ~45 GB free. Cause: the account quota on the home volume is the binding limit, not the volume — writes fail with a quota error while space looks plentiful; the 512 MB temp disk filling to 100% killed two more runs. Deaths of record: vc125's build runs 1–2; vc127's first three freeze builds; vc128's freeze battery attempt 1; vc129's freeze run 1 (a temp-file failure mid-run); vc130 build 1; vc131's packaging; vc132 runs 1–4 (with silent kills at the dex/link stages); vc134 builds 1–2; vc135 builds 1–2; and the bake window of 2026-11-21 00:11 EST, when seven builds running at once filled the quota and blocked all writes. Fix/rule: the lane-close sweep law — when a build closes, its working copies are purged **permanently** (never via trash; trash still counts — 16 GB once sat in trash, 14 GB of it one old toolchain copy). Purges of record: ~50.6 GB of closed-build scratch before vc125's run 3; ~7.3 GB after vc128's bake; ~9.2 GB at vc129's freeze; ~5.9 GB at vc126's deletion; and on 2026-11-21 the build-output scratch of 14 closed/finished builds (disk 104 GB → 85 GB used, 65 GB free). No tree, record, fence, or delivered file was touched by any purge.

9. **The bake that died without a sound (vc133, 2026-11-20).** Symptom: nothing — that was the problem. The first bake launch produced no log and no binary; it was found only when the owner asked what was going on. Cause: not established in the records (the launch died before its own logging began). Fix: relaunched from a fresh copy of the frozen tree at 23:49 EST with the key verified live first; the relaunched bake reached the packaging stage. A sibling lesson from vc129: a bake battery whose runner still pointed at the frozen tree "ran" and tested nothing — bake batteries now get their runner re-pointed at the bake copy, and the result is only believed after that check.

10. **The wrong key, refused (vc128's bake, 2026-11-20).** Symptom: the first key pasted for the bake failed its live check — no spending cap, $0 usage, no expiry — i.e., not the dedicated key of record. Fix/rule: the bake stopped on the spot (the standing rule: verify the key live before every bake — cap, expiry, usage — and stop on any mismatch; the value is never written into any file, memory, or log). The second paste verified exactly and the bake proceeded. The same discipline refused a pasted GitHub token earlier that day (06:09 EST): it was never recorded, never used, never stored, never passed to any build — treated as exposed on sight, and the owner was told to revoke it (revocation still unconfirmed in the records).

11. **The source zip packed too heavy (2026-11-20 late).** Symptom: the first full-source zip (825 MB) would not download for the owner. Cause: a 402 MB parity-dev APK from the tree's build folder had been packed inside it. Fix: re-sent lean — 432,490,802 B, 1,204 files, MD5 `9cd0bb32…` — with the UI design record folder added at the owner's ask. A scan of the zip found zero key-shaped strings.

12. **Money figures, corrected to the cent (2026-11-20).** Early entries treated the dedicated key's $100 cap / $99.67 remaining as the money on the account. Corrected on the record: the account's credit balance is **$19.47** (the owner's screenshot) — that is the fuel; the $100 is only the key's spending cap, and its usage at the checks of record ran $0.33241195 → $0.357569658 → $0.3984 across the evening as his account was used.

13. **Tabs that never render (v9, 2026-11-10).** Covered in the early-era section: a display rule hid every page but Chat for three shipped versions because the proof screenshots only covered Chat. Rule: a proof set proves only the surfaces it shows.

14. **"Open YouTube says not installed" (v10.1, 2026-11-10).** Android's package-visibility filtering plus an opener that collapsed "no answer" into "not installed." The stub test harness could never catch it because it never ran the native path. Rule: a path no test exercises is unproven, however green the battery looks.

15. **The announcement that re-posted at every open (v11.4, 2026-11-11).** A persisted flag has three homes — the store literal, the write path, and the restore list; the "announced" flag was missing from the third, so every open looked like a first open. One-line fix; proven by a 1→1→1 restore round trip. The same audit family found the wipe annotation sitting on the wrong method (the v11.4.1 Blocker) and a duplicate "Welcome back" caused by a staleness line posting after the greeting, defeating the dedupe.

16. **The tab glow stuck on (vc93).** A tab's glow state stuck on across three rounds of attempts before the vc93 audit build root-caused and repaired it, with all 76 audit findings carrying issue / root cause / fix / test in that build's dispositions.

17. **Java programs cannot use the network in the build machine (root-caused 2026-11-12).** Gradle and the SDK manager died with SSL-shaped errors for days. Cause: the machine's permission gate intercepts Java TCP connections and answers with a plain-text banner. Non-Java tools (curl, git, Python) are unaffected. This one root cause sits underneath the named exception (episode 1) and several "live fetch" proofs that had to be done against captured real responses instead.

18. **Files that vanished (recurring).** Three large files vanished in vc124's rebuild window (the payload re-verified 152/152 against its pre-loss manifest); vc127's merged payload was lost before its close-out and reassembled from recorded sources with content proofs; the delivered v15.5.24 APK itself is gone from disk and from the host (episode 3). Cause: unestablished in the records for each loss. Rule that came out of it: safeguard copies of every freeze proof and baked binary are kept in the build's own folder, and hashes are re-verified at the moment of delivery, not at the moment of freeze — a lesson first recorded on the v11.1 night, when a file was sent and superseded minutes later by a different "final" file of the same size.

19. **Batteries that lied because of where they stood (recurring).** vc96's battery-1 (5,070/11) and earlier lanes read failures on green trees because fixtures resolve source paths from the folder the battery is launched in, and a wrong folder falls back to a stale build. Rule: batteries of record run from the tree root; an off-root run is recorded as an artefact, never as a product number. The same family: vc128's Phase 2 runner carried seven suite lines belonging to a later build (a copying artefact — removed with the reason recorded), and vc129's rebase copy silently excluding the `work/` folder, which cost a NO-FREEZE until the missing pins file was restored byte-identical.

20. **The dexer killed by its neighbours (vc77–vc86 era).** Parallel builds kept killing the dex step out of memory (exit 137) on otherwise-green trees — proven to be aggregate machine memory with five-to-eight builds compiling at once, not a code fault and not the write gate. Fix: a compile queue (heavy compiles one at a time, in version order). It is why several builds of that era sat HELD/FREEZE-READY and were finally proven inside the vc87 combined build — and the same contention is behind tonight's slow builds and several of vc126's, vc132's, and vc134's deaths (restart drains and out-of-memory kills, each recorded as infrastructure, never as code failures).

21. **The emergency builder that never turned ready; the warm-build failure; "null" thinking; the queue prison; the dead Stop button; the invisible terminal line; the Bluetooth toggle that failed on device; the permission pop-up that never appeared.** Each of these was a named defect episode in the records, and each ended the same way: root-caused, then fixed inside a chartered build — the queue prison and the dead Stop became vc111; steps stacking as a list became vc112; the terminal line became vc104; the Bluetooth toggle and the direct route became vc103; the permission diagnosis became part of vc102. Their full symptom→cause→fix chains live in the build records named there.

---

## Failed attempts that never shipped anything

- **vc126 (her voice build)** — built, battery 124/131 gates with two unsettled reds and the grudge gate blocking its freeze; parked by the owner's order, then **deleted** by his order the same evening (2026-11-20). Working material purged permanently; the papers remain as the record.
- **vc113 (the relay)** — stopped mid-build by the owner's "Remove relay" order (2026-11-20); nothing ever went live; no battery exists.
- **vc96's first upload** — declined at the approval step on 2026-11-19 and never retried on that route.
- **FIX6 (PC IDE)** — built and frozen, held, never delivered. **FIX9** — built, never frozen; its longest check was killed three times by the environment.
- **v11.4** — frozen and never sent (the re-posting announcement defect); its hotfix v11.4.1 shipped instead. **v11.6** — three build leads stalled; no file exists.
- **Held forever, by the standing record:** vc78 / v15.4.1 (a frozen build that is never to be uploaded — it also carries a second identity in the records, an in-chain v15.4.7; see the last section), vc49 (dead), vc51 (held), vc53 (burned), and the PC FIX1–FIX8 installers (delivered to the workshop in 2026-11-17, never to be installed now).
- **Declined work, stated factually:** Nova recompiling, re-signing, or reconstructing her own binary — by any route, including an outside builder or extracting her signing key — was asked for repeatedly on 2026-11-20 and declined every time; instead, a public signing-identity record was written (a fingerprint identifies; it cannot sign). Her packaging tools (vc124/vc127) are for other apps only, with per-app keys. One quarantined outside SDK zip from that week stays unopened under the owner's stop order.
- **The Manus route** — an outside-built candidate for her binary was pressed and held; no build was chartered from it; her signed line continued unchanged.
- **The video pipeline** — a build sheet was prepared (2026-11-20), the owner tapped "Hold — not now"; nothing was installed or cloned, and it stays held behind the line.

---

## Where things stand at the end of this record (2026-11-21, early EST)

- **Delivered high-water mark: code 119** (v15.5.27, the Book). The owner's stated plan: all uploads finish first, then he reports what's wrong for fixes.
- **vc133 (code 120)** — FROZEN; its bake was relaunched at 23:49 EST after the first launch died silently; at the last record the bake was at the packaging stage and no distinct baked binary is verified in the records yet. Delivery (a chat attachment) follows its bake battery + verification.
- **vc127 (code 121)** — freeze proof built; freeze battery incomplete with three undispositioned FAILs in its partial segments; no freeze report yet. It delivers right after vc133.
- **vc130, vc131, vc132, vc134, vc135** — prepared builds in flight on the vc133 base: vc130 and vc131 have verified proof binaries and owe their batteries and closing reports; vc132's code is landed but its build was blocked four times by machine resources; vc134's code is landed, five builds died to the environment, the fifth was running at last log; vc135's proof is built and staged, its battery not yet run.
- **vc136** — the coding & debugging database: design complete, entry authoring under way (95 of ~235 entries in the records), no build yet. It freezes last; the full app as one download follows it.
- **Still owed in line order between those:** the kit (vc124) and source-carrying (vc125) bakes at their turns, then the freezes of vc118-B, vc110, vc111, vc116, vc117, vc115 — each re-stamped by delivery order, each with its full battery, a cumulative contents check, and verification from the binary before it sends.
- **Device proofs still owed** (his phone is the final gate): v15.5.25's first-open/mail/picker legs, v15.5.24's image door, vc128's remaining edit legs, the Book's legs, vc133's no-briefing leg, and per-build legs as each freeze lands. One standing blocker for notification-shaped proofs: Android is currently not allowing Nova to post notifications at the system level.

---

## Where the records disagree with each other

This report names these instead of silently picking one:

1. **Two builds wear v15.5.26 / code 118.** vc124's fence carries paper stamp 118/15.5.26; vc128 **delivered** at 118/15.5.26. The same collision exists at 119/15.5.27 (vc125's paper freeze vs vc129's delivery). The delivery-order ruling resolves it in principle — paper stamps re-stamp at their own bakes — but the collision is still visible in the files, and one daily extraction flags vc129's reported identity as needing correction.
2. **vc112's frozen file and vc114's delivered file are both recorded at exactly 417,732,668 B** with different MD5s and different trees. Neither build's record explains the identical size.
3. **vc109's delivery.** A build report calls its file "only FROZEN"; the line of record counts codes 87–116 as delivered. Its actual delivery is not in the lane records sampled. (Its file is gone either way — episode 3.)
4. **vc96.** Its build record says FROZEN and its one upload was declined; the line of record's blanket "codes 87–116 delivered" would include it. No delivery link for vc96 exists in the register.
5. **vc128's Phase 2 arithmetic.** The fence's FAIL dispositions (4 exception + 9 environment loss + 3 flakes + 3 corrected pins) sum to 19 against the manifest's 18 FAIL lines (6,830 PASS / 18 FAIL). The manifest number is the one this report carries.
6. **vc116's battery.** The final report's merged view (125 ok / 2 false) vs the fence's run #1 (122 ok / 5 failed). This report carries run #1 as the worst honest number.
7. **vc117's battery.** The daily summary ("7,137 passing, only the 4 exception legs failing") vs the build's final report (run 1: 7,137 PASS / 9 FAIL, the other 5 resolved standalone). Both stand; this report carries the 9.
8. **vc133's freeze state on paper.** Its FINAL-REPORT.md still reads "FREEZE NOT DECLARED — battery outstanding," while its FREEZE-REPORT.md and the later daily entries declare it FROZEN at 120/15.5.28 with the 7,303/4 battery. The FINAL was never updated after the ruling that let the freeze proceed. This report follows the freeze report.
9. **vc126's two final reports.** FINAL-REPORT.md closes the build RED (compile error, no APK, battery not run); FINAL-REPORT-2.md supersedes it (BUILD OK, battery 124/131 gates). Only the second report's header states the supersession.
10. **vc127's freeze-battery logs.** A snapshot attributes the 4,197 PASS / 2 FAIL count to `freeze-battery.log`; on disk that count lives in `freeze-battery-seg1.log`, and `freeze-battery.log` is a different partial segment (1,758 PASS / 1 FAIL counted from the file). No final freeze number exists.
11. **vc133's bake verification gap.** The bake logs end at the packaging stage, and the only APK inside the bake copy carries the freeze proof's MD5 — so no distinct baked binary can be confirmed from the files. The bake cannot be confirmed complete from the records.
12. **vc107's library census** exists in both forms on disk — a raw FAIL on `libaaudio.so` and a PASS after a pre-freeze judgement that the library is OS-provided. Not a clean re-run.
13. **vc108's tool budget** — the design derives 72,000 characters; the shipped constant is 78,000 by a ruling on a re-measured census.
14. **vc86 / vc87 / vc88 share one MD5** (`f503680a…`) — three version identities over substantially one binary (documents-only re-publications). They must not be read as three feature builds.
15. **vc78 carries two version identities** in the records — the held-forever v15.4.1 and an in-chain v15.4.7 — a conflict inherited from that era's paperwork.
16. **vc96's battery totals** differ between its fence (5,097 PASS) and a later rebuild (a 6,998 vs 7,000 total-checks conflict) — two legs' outputs were environment-lost in the later run and restored from archived outputs. This report carries the fence's freeze battery.
17. **vc132's base numbers.** Its Phase 1 design was derived on the vc118-A base (census 37, tools 25); Phase 2 landed on the vc133 base (census 40, tools 27). The fence records the re-derivation; the design's numbers and the fence's numbers disagree on their faces.
18. **vc95's base.** Chartered on the frozen vc93 tree — but that tree had been deleted in the post-vc94 cleanup, so the build actually ran on the v15.5.7 / vc94 source. Both statements stand in the same steering file.
19. **vc102's document census** was recorded as 30 → 31 → 32 in one correction; the vc101 base already carried the router document, so the first step of that arithmetic was stale when written.
20. **vc101's vault census** — the capabilities master said 23 slots; the shipped truth was 13 + 1 new = 14 (stale since vc94), corrected in-build.
21. **vc127's payload lineage** — the rebase brief expected the kit payload at v6 while the kit fence froze at v7, forcing the merged payload to stamp v8; and the kit fence's merged lines attributed one tool set to the vc127 line that its charter excludes. Both capability masters were later corrected with dated notes.
22. **Delivery wording, era-wide.** Build fences say "not uploaded / not delivered" (the build teams never upload), while the daily logs record the same builds as delivered afterwards by the lead. Both are true at their timestamps.
23. **Every battery from vc100 to vc106** carries an inherited results header reading `"build": "vc99"` — named cosmetic in every fence; no check reads it.

24. **Early-era count conflicts (vc61–vc93 records).** vc61's battery is recorded three ways (1,241 baseline PASS lines; 1,209 in a post-expectation-change run; 1,213 in the freeze battery), none reconciled to one number. vc69's T8 landing is recorded at both 2,707 PASS / 0 FAIL and 2,560 PASS / 0 FAIL (−147 attributed to rewrites). vc73's fence counts 2,347 PASS / 0 FAIL under a floor method while its sibling builds' reports use raw PASS-line counting that yields materially larger totals, and the fence flags an inherited "37" claim it does not reconcile. vc94's own fence counts its freeze battery two ways (4,930 vs 4,936 PASS lines — a count-method difference, recorded but not resolved; this report carries 4,936 as the battery of record and 4,910/20 as the worst run). vc93's fence gives no single total PASS count (an all-pass footer only), and vc79/vc84 have no standalone battery or freeze numbers at all — not in the records.
25. **v11.1's several "final" files.** Multiple different files of identical size (771,536 B) were each called final in turn: one was sent as frozen, then superseded minutes later by another; an earlier direct-order send and three more on-disk candidates compound it. Episode 18 carries the rule that came out of it.
26. **v12.4's language registry counts shift between records** — the recomposition reads 8 PREINSTALLED / 88 ON-DEMAND with a PROVIDER class still present; the shipped record abolishes that class and reads 43 CANNOT-INSTALL / 16 BY-NATURE.
27. **vc67 and vc78 are directly opposed on the same base lineage** — vc67 builds the SSH client in and removes the external door; vc78 (a sibling split build, not a descendant) removes the SSH surface and its knowledge entirely.

*End of report. Compiled 2026-11-21 from the build records, fences, freeze reports, and daily logs on disk. Where a figure is not in those records, this report says so rather than estimating it.*
