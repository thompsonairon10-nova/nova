# BUILD REPORT — Nova IDE for PC

Separate build, owner order 2026-11-17 04:05 EST: "Make this a
separate build — Windows version — make Nova IDE for the PC. Make
sure she gets everything plus more for the computer."
Lane: `~/workspace/nova-ide-pc/`. Runs parallel to the phone vc66
build; delivery is staged after the phone build lands (owner's
order) and is the parent's job. Per-capability verdicts live in the
lane's CAPABILITY-MAP.md; this report is the staged record.

## Stage 0 — Plan + capability map (2026-11-17)

DONE. Read first-hand: the CLI goal's GOAL.md and the keeper source
`NOVA-PC-SOURCE-2026-11-16.zip` (PC Nova v1.12.2 console-drive tree,
extracted read-only in the lane's `src/`).

Engine facts of record: Nova.ps1 (12,936 lines, 392 functions —
brain/router, local-model provisioning and serving, fallback brain,
keys, journal); nova-stream-server.mjs (link/stream, port 17655);
nova-browser-server.mjs; 252-tool and 149-language registries;
provider catalogues (OpenRouter/Gemini/OpenAI/Abliteration);
NOVA-SYSTEMS.md master rulebook; the ai-caller server already
staged; program home `%USERPROFILE%\NovaCLI`, store
`%USERPROFILE%\.nova-cli`; the v1122 local-models patch (built,
never sent) is the newest local-models engine and this build's
Stage-7 baseline.

Decisions recorded in BUILD-PLAN.md: Electron shell (Monaco +
xterm.js/node-pty ConPTY); ONE store serving CLI and IDE alike;
engine processes supervised by the IDE with a mock-engine mode for
host-side gating; the PC line's batch-installer pattern; Windows-
only proofs stay named PARTIAL until the owner's PC sitting.

Named deltas vs the keeper source: the charter's road set (her own
WireGuard tunnel + NOVA1- pairing first, Tailscale fallback) goes
beyond the v1.12.2 link doc — Stage 6 builds it and names what it
inherits; installed v1.12.2's local models are DOWN until the
never-sent patch — Stage 7 folds the patch in; the one connection
is PARTIAL in the book (never run live phone↔PC) and the IDE
inherits that truth.

Open fork (owner's card, not this build's call): IDE replaces the
CLI vs ships alongside. The build serves both faces from one engine
and one store until he rules.

Stage 1 (workbench shell), the engine-bridge groundwork, and a
capability evidence pass over the keeper source are running in
parallel lanes from here.

### Stage 0 addendum — evidence pass results (2026-11-17)

The evidence pass (lane report S0-EVIDENCE.md) checked every
ENG/PATCH claim in the capability map against the source, code
evidence distinguished from doc-only throughout. Findings folded
into BUILD-PLAN.md ("Evidence-pass corrections") and the map:

- **F4/F5 NOT FOUND** — no Monitor screen-streaming and no
  takeover/yield exist anywhere in the v1.12.2 PC source. Both
  were reclassed ENG → NEW; Stage 6 carries them as new builds.
- **C1 THIN to absence** — the PC engine's only "router" is a
  provider-health fallback switch; the phone-line router (Qwen
  incumbent, LFM3 challengers, auditions) must be PORTED (S2/S7).
- **C4 recovered** — the keeper zip holds only the pre-patch base
  (hash = the patch's BASE_SHA). The verified patched engine was
  extracted from the shipped patch .bat's payload (SHA-256
  `fac733c5…` = PATCHED_SHA) and now sits in the lane at
  `engine/Nova-patched-v1122.ps1`, beside the base — Stage 7's
  baseline is in hand and hash-proven.
- **G8/G9 NOT FOUND** (expected — J7 and the blueprint postdate
  the source): new placements in S8, as planned.
- **G3 THIN** (no daily briefing; "weather" has zero hits),
  **C9 THIN** (key store is plain JSON at rest — encryption at
  rest added as NEW work), **C5/C6 THIN** (manifest tops out at
  Qwen3.5-9B; no 12B-class file is pinned anywhere — named gap),
  **G6 NOT FOUND** (no update machinery; helper-line path is NEW),
  **D1** count drift (253 JSON rows vs 252 in the .md).
- Confirmed in code: C2, C8, C11, D2, D4, D6, D7, E1, E2, F1, F3,
  F8, G4. No source files were modified by the pass.

## Stages 1–9

(Recorded as they land. Verdicts per capability: CAPABILITY-MAP.md.)

### S2 groundwork — engine bridge (2026-11-17, ahead of the S1 shell)

DONE at groundwork level (lane report S2-BRIDGE-GROUNDWORK.md).
Launch evidence, first-hand: icons/no-args run NovaRun.ps1 under
-NoExit; switch launches run Nova.ps1 directly; startup failure →
nova-startup-error.log + on screen, never swallowed. The engine's
interactive input is a console REPL with NO structured stdio
protocol — so the bridge's real-turn default is the engine's own
headless-per-turn pattern (exit codes 0/2/3). Servers: stream
17655 (0.0.0.0, /health), browser 17654 (127.0.0.1); the engine
starts both lazily itself with adopt-by-health + token discipline.

Delivered in `bridge/`: EngineSupervisor (launcher rules in code;
startup failure = structured event + DOWN, no restart loop; crash
after ready = journalled restart with backoff; servers adopt-or-
spawn — one named divergence: the bridge never kills a squatter it
didn't start), a mock engine behind the same interface, the
protocol validator (brain-card key ban at any depth, 2 MB link
cap), a redacting JSONL journal, and PROTOCOL.md (brain cards in
the engine's exact shape). Tests run in this VM: **22/22 pass**
(node --test, zero deps) — including spawning/adopting the REAL
shipped nova-stream-server.mjs with its token/health/presence
contract verified.

Verdicts: protocol, supervision, journal redaction, stream-server
adopt/spawn = BUILT + gated here. PARTIAL until a Windows machine:
real PowerShell turns and exit-code behaviour, tool-event
granularity against the real engine (its stdout is plain text —
surfaces as step/line text for now), browser-server live run.
Capability verdicts stay PLANNED — this is groundwork, not the S2
landing.

### S1 — workbench shell (2026-11-17)

BUILT and gated (lane report S1-SHELL.md). Electron scaffold
(electron pinned 39.8.10; secure defaults — contextIsolation, no
nodeIntegration, sandbox; narrow preload bridge) carrying the
approved workbench face: left panel with labelled rows (Main chat
/ Ideas / Goals / Library — no Feed), chat centre, right
preview/source panel (switch at top, editable source re-renders
the preview per keystroke, save), bottom terminal region
(placeholder body — S4), her page (Monitor + Identity, SOUL/MEMORY
"ACCESS WITH CARE" cards, session library).

Face law proven, not just written: proofs in app/proofs/ —
layout-dark.png, layout-light.png, her-page-dark.png, and a
capture of the REAL Electron window under Xvfb. An in-page
self-test drove the actual pointer-drag path (left +120px, right
+100px, terminal +80px) and the composer rect was identical after
every drag ({x:0, y:836, width:1440, height:64}) — the chat bar
never moves. Check suite 7/7 PASS. No dependency problems.

Verdicts: A1–A4, A12 BUILT. A5 PARTIAL (Monitor stream is S6;
SOUL/MEMORY text placeholder until S2). A6 PARTIAL (auto-open is
the S3 half; the Electron save click wasn't driven end-to-end in
the Xvfb capture). Named stubs: mock replies (S2), terminal body
(S4), Monitor frame (S6), Ideas/Goals/Library panes (S2).

**Stage-1 state: all three parallel lanes complete** — shell
(this section), engine bridge groundwork (above), capability
evidence pass (Stage 0 addendum). Next: the S2 landing (shell ×
bridge integration against the mock, then the real engine on a
Windows machine), S3 code workbench, S4 terminal — scoped in the
plan, staged after the phone vc66 build per the owner's order.

## Stages S2–S9 — FREEZE (2026-11-17)

DONE. The owner approved the Antigravity design and released S2–S9
(2026-11-17 07:22 EST, with all four charter proposals approved).
Seven parallel tracks + coordinator integration + a serial S9
landed the whole build on the Antigravity face: engine bridge +
store (memory/vault/router/workers), code workbench + Git, her
terminal (node-pty) + phone-termhost, link host (NOVA1- pairing,
Monitor, takeover, sessions), local models (patched engine folded
in, hash-verified; Qwen3.5-9B stands as PC tier — no 12B pin
exists), proactive/briefing/caller/Firebase/Windows integration,
and the installer (self-install + terminal registration with a
fresh-shell probe, U8.4).

**Battery: 300 passing / 0 failing / no NOT-RUN — FREEZE.** P4
learning gates (write-back + grudge) PASS as named freeze gates.
P1 travel door BUILT · P2 smart-home intake DONE (TAKE THE KNOW) ·
P3 due-dates BUILT · P4 PASSING. Final report of record:
`~/workspace/nova-ide-pc/BUILD-REPORT-IDE-S2-S9.md` (per-stage
reports, fence, placement manifest, UNPLACED list, and the exact
owner-PC gates in its §5/§6). Delivery package:
`~/workspace/Nova-IDE-Installer.zip` (963,583 B, sha256
110024f5…) — staged for the parent's delivery; the owner's PC
sitting is live acceptance for every PARTIAL named there.
