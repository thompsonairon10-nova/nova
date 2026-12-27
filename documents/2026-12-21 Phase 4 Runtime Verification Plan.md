# Phase 4 — Runtime Verification Plan (after build + install is authorized)

Secret-free. Nothing here changes pairing, ADB, model selection or group chat.
Run after `./build-apk --install` (owner authorization required; build hold active).

## 0. Benchmarks (automated)
`bash tests/device-benchmarks.sh [serial]` — cold start ×3 (force-stop → `am start -W`),
warm start ×3 (HOME → `am start -W`), PSS/RSS, battery, FATAL count.
Targets: cold < 1500 ms, warm < 500 ms, no new FATAL lines.
Record before/after in the release report; compare with Phase-3 baseline
(cold 2.26 s, PSS 142 MB, battery 92 % charging).

## 1. Startup, memory, battery, long chat
- Cold + warm from the script; re-run after the app has sat idle 10 min for battery drop.
- Long chat: open the chat with the most messages, scroll top↔bottom, confirm no jank/ANR
  (`adb logcat -d | grep -c "ANR in com.nova.agent"` stays 0) and `dumpsys meminfo` stays flat.
- Memory: cycle 5 chats + open/close Work Board 3×; PSS should return near baseline.

## 2. STOP, task replacement, recovery, delegated workers
- STOP mid-task: ask Nova for a long multi-step phone/Linux task; press the composer Stop.
  Expect: stopped line, no further tool steps, no later reply from that task.
- STOP delegated worker: in group chat send `@Codex <long task>` (or `@Antigravity`); press
  Stop right after sending. Expect: no late reply appended; run settles stopped.
- Task replacement: while a task is running, send a new ORDER in the same chat. Expect the
  switch note, the old turn parked (never auto-resumed), and the new order runs.
- Recovery: force-stop the app while a durable job is RUNNING; relaunch.
  Expect the job to read INTERRUPTED (never auto-replayed) in History/Jobs.
- Work Board pause/resume: open Work Board → Pause before next tool while a turn runs →
  verify it waits; Resume → it continues; closing the board resumes paused turns.

## 3. Offline AI / voice interruption / desktop streaming
- Offline AI: run a local OpenAI-compatible model on the phone at `127.0.0.1:8080`
  (owner step), Work Board → Local conversation → model ID → Ask local → answer appears;
  with server off expect "Local model unavailable · check the server and model ID".
- Spoken answers + interruption: enable Spoken answers, ask local, while it speaks start
  talking — expect "Voice interrupted · repeat your command" and TTS stops.
- Hands-free: say `pause work`, `resume work`, `stop listening`, `stop` — each acts once.
- Desktop streaming: Work Board → Mac screen and voice shortcuts → frames + "ready · N ms";
  shortcut phrases scroll/next tab/find; `stop sharing` ends; opening `/desktop <task>` takes
  the Mac path (desktopAllowed only for `/desktop` from the owner).

## 4. Group chat & cross-assistant handoff
- `@Nova @Codex @OpenCode <task>` in group chat: each answers with its own name/colour,
  no duplicate rows on reconnect, failures show as a note naming the seat.
- Muted seat: mute one, mention it → "seat is muted" note, no call.
- Handoff: use `reach handoff` / `collective handoff`; verify reply lands in the chat that
  originated the request and the reviewer is not the submitter.

## 5. Release configuration checks (no secrets printed)
- `./build-apk` gates: signer preflight, value scans, source scan G1–G4, badging == manifest.
- Signer: `apksigner verify --print-certs build/Nova-parity-dev.apk` SHA-256 prefix
  `88ab6132…` must equal the installed lineage; `install -r` over the installed app succeeds.
- Pairing untouched: 17655 health shows `clients:1` after launch; no pairing files in diffs.

## Pass criteria
All script steps complete, no FATAL/ANR, STOP/switch/recovery behave as above, no duplicate
group rows, signer matches, pairing health unchanged.
