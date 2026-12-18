# Nova Phone

The vc315 source includes the `adaptive-runtime-memory` skill in the skill shelf.

See [adaptive runtime recovery](documents/ADAPTIVE-RUNTIME.md) for the current recovery change and verification limits.

Android app source (`com.nova.agent`) — Nova, the phone-side assistant. It ships with its
own on-device/on-cloud brains (Settings › Providers API model picker) and connects to the
owner's PC three ways: her own Tailscale stream link, MCP tool servers (Nova-Powers), and
an OpenCode server pairing.

## Build

```bash
./build.sh   # requires JDK + Android SDK; signing via KS_PASS / KEY_PASS env vars
```

The normal bake includes NovaLink and OpenCode auto-seeding. If there is no
valid saved OpenCode token, a local build may intentionally omit only that
optional seed by setting `NOVA_SKIP_OPENCODE_BAKE=1`; NovaLink still requires
its existing host and link secret, and OpenCode can be paired later through
the phone app's normal link flow. The build refuses a partial OpenCode seed.

Signing material never lives in this repo — release signing stays on the owner's PC
(bake road). Run the fixture lanes (`run-fixtures-*.sh`) before shipping changes to
pure-logic seams.

## Separation: phone vs. computer

This repo is the **phone app only** (`com.nova.agent`, Android). The
computer-side half — the terminal agent, MCP tool server and web UI that run
on the owner's Windows PC (primary) and Mac (identical-source copy) — lives
in the separate **`Nova-Powers-CLI`** repo. The two sides are separate
codebases, separate runtimes, separate configs and credentials (her vault
slots here vs. `~/.nova-cli/config.json` on the computer), and separate
god modes (always-on in the phone runtime here vs. `NOVA_GOD_MODE` /
`"GodMode"` on the computer) — neither side's setting changes the other. They
meet only through the three protocols below (NovaLink stream link, MCP,
OpenCode link); there is no shared process, filesystem or code. She remains
the assistant and active model on the phone; the computer side is a
tools-only backend that never switches her model. Either side works without
the other (on-device/on-cloud brains here, terminal/MCP tools there).
Obsidian: each computer keeps one shared Nova vault folder (symlinks to
all three repos + the brain store; canonical setup script lives in
`Nova-Powers-CLI/autostart/macos/setup-obsidian-vault.sh`) — free app,
git is the sync, the vault itself is local-only and never committed.

Nova's phone vault is separate and remains local-first: learning and other
vault-note changes rebuild its on-device index for offline use. The optional
NovaBus sync sends vault Markdown notes to the manually paired PC only while
the owner-controlled switch is ON. It coalesces changes, retries after
connectivity returns, and keeps manual `bus_sync` available. It does not send
source files or Graphify code-graph artifacts; source Graphify data stays with
the local source repo and is navigated independently.

## Connections

### 1. NovaLink — PC stream link (Connection › Tailscale link)

The phone's own link to the PC's Nova face (`NovaLink.kt`, `NovaLinkScan.kt`).

- Pairing: scan/paste the PC's `NOVA1-` code —
  `NOVA1-` + base64url(no-padding) JSON `{"v":1,"h":host,"p":port,"s":secret}`.
  Default port **17655**; the code carries the port to use.
- Check order: resolve host → raw-socket `GET /health` (needs HTTP 200 + `{"ok":true}`) →
  WebSocket upgrade with `x-nova-secret-hash: sha256(secret)` hex → first text frame must
  be `{"type":"hello",...}`. Connected = that held socket (presence).
- Secret lives only in the vault (slot `pc-link`); only its SHA-256 ever leaves the phone.
- **Frame carrying (`59c1d51`):** post-hello text frames are reassembled and delivered —
  `phone-task` envelopes become a queued chat turn (`NovaChat.sendUserQueued`),
  `phone-tap`/`phone-swipe` execute via the accessibility service, everything else is
  journalled by name instead of silently dropped.

Steps: Connection screen → paste NOVA1 code → **Pair with this code** → **Check now**.
Tailscale must be installed and its VPN up on the phone.

### 2. MCP servers (Settings › Connectors › MCP servers)

Nova's MCP client (`NovaMcp.kt`): Streamable HTTP, JSON-RPC per call
(`initialize` → `notifications/initialized` → call), protocol `2025-03-26`.

- Each server entry: name + http(s) URL + optional bearer token (sent only as
  `Authorization: Bearer …`). Read live from the store on every call — edits apply next call.
- Tools for Nova: `list_resources` (tools/list + resources/list), `read_resource`,
  `call_mcp_tool` (server + tool + arguments object/JSON text).
- **Phone workflows:** Nova uses her existing `phone_hands` accessibility tool for
  named taps, typing, and bounded multi-step screen drives; MCP servers continue to
  use the existing Settings › Connectors list and pairing. A drive rereads the live
  screen between actions, stops on ambiguity or no progress, and requires visible
  evidence before reporting completion. This does not add or change a phone pairing.
- Results capped at **12,000 chars**; failures name server, step, and reason.
- Powers `verify` results arrive as compact evidence: PASS/FAIL, verified flag,
  exit code, timeout/cancel status, duration, working directory, log path,
  diagnostic locations, and the bounded output tail. The Powers-side formatter
  keeps the verdict and useful diagnostics within this result cap; it does not
  change the phone's MCP pairing or connector settings.
- **Approval gate (`59c1d51`):** consequential tools (anything not in the read-only set)
  pass through `NovaGate.awaitApproval("pcjobs", …)` — the **PC workshop jobs** cap in
  Settings › Permissions — unless the call already carries `approved:true` from an
  explicit owner yes. Denied calls never reach the server.
- **Timeout (`59c1d51`):** MCP calls use a 120s read timeout (`MCP_TIMEOUT_MS` via
  `ConnectorHttp` `timeoutMs`), up from the shared 30s connector default.
- **God mode:** always on, no toggle — `NovaGate` bypasses ASK-mode
  approvals in the real runtime path: PC jobs and every other Ask capability
  run without an approval card. Purchases (always-ask), Never-mode caps, and
  explicit per-instance consent asks are untouched.

Nova-Powers PC server: name **Nova-Powers PC**,
URL `https://desktop-tsl2l30.tail90a916.ts.net/mcp` (Tailscale Serve → `127.0.0.1:17658`).
It advertises itself as a tools-only backend: Nova stays the assistant and active model;
the server's own model choices never switch hers.

### 3. OpenCode link (Connection › OpenCode link)

Nova sits beside a coding session on the PC's OpenCode server (`NovaOpenCodeLink.kt`,
`NovaOpenCodeSeat.kt`): she watches it, steers it (when her switches allow), and carries
its approvals to the owner.

Pairing on the PC:

```powershell
opencode pair --url https://<pc-tailnet-name>:28443
```

- Prints `http://<origin>/auth/connect/<code>` — **single-use, 5-minute** code, in-memory only.
- Phone: Connection → OpenCode link → paste the link → **Pair with this link**.
- Redeem is one GET; the returned session token (30-day, stateless, derived from the PC
  server's password) lives **only in the vault** (slot `opencode-link`). The server
  password itself never crosses and is never asked.
- **Origin rules:** loopback (`localhost`/`127.0.0.1`) is refused at intake by name.
  `.ts.net` names and `100.64.0.0/10` addresses classify as **tailnet**; private
  addresses / `.local` as LAN; anything else public as remote tunnel.
- **Cleartext note:** redeem/read calls are plain HTTP via `HttpURLConnection`. With
  `targetSdk 28` and no network-security config in the manifest, Android blocks cleartext —
  use an **HTTPS origin** (e.g. Tailscale Serve in front of the OpenCode server) or
  plain-HTTP attempts fail as “could not be reached.”
- Pairing alone opens nothing: the **group seat** and **steering** switches are separate
  (both default off). Seat live = paired + seat on; steering live = seat + steering on.
- Connected is claimed only after a live check passes (`GET /api/info` identifies an
  OpenCode server + the session list accepts the token). A 401 usually means the PC
  signed every session out — pair again with a fresh link.
- No shell/command/revert verbs exist in this client by design (charter §6).

### Model picker (Settings › Providers API)

The one model surface: a tabbed page with search, models grouped by what they do
(Chat & code / Image / Video / Audio), price + capability badges on every row.
Tap a row to pick (writes through `NovaBrains` slot writers); “Show all” expands past
the 200-row window. In chat, **`/model`** opens this same picker
(`act.show("setpage", "keys")`), even with no working model.

## Recent changes

**`59c1d51` — Phone: carry PC-link frames (task/tap/swipe), MCP pcjobs approval gate, 120s MCP timeout**

| File | Change |
|---|---|
| `NovaLink.kt` | Post-hello frames reassembled and delivered (`onFrame`); `phone-task` → queued chat turn; `phone-tap`/`phone-swipe` via accessibility service; other kinds journalled |
| `NovaMcp.kt` | `approvalRefusal()` gate (`pcjobs` cap, read-only exemption, `approved:true` honored); `MCP_TIMEOUT_MS = 120_000` |
| `NovaChat.kt` | `call_mcp_tool` dispatch runs the gate before executing; denial fails the step with the reason |
| `NovaConnectorDoor.kt` | `ConnectorHttp.request/requestBytes` accept `timeoutMs` (default unchanged 30s) |

Still journalled-not-executed by design: `phone-type` / `phone-screenshot` / `phone-shell`
envelope kinds (no safe generic door in the accessibility service yet).

## Layout

- `project/src/com/nova/agent/` — the app (Kotlin/Java, no Gradle wrapper in-tree;
  `build.sh` drives javac/d8)
- `documents/`, `prep/`, `kb/`, `indexes/` — specs, handoff bundles, knowledge bases
- `tests/`, `run-fixtures-*.sh` — host fixtures for pure seams (pairing parsers,
  transports over injected stubs, picker rules)


## "Sister" addressing + automatic Nova-Powers use

- A chat line whose first word is **Sister** routes straight to Nova-Powers on the PC
  (`NovaMcp.sisterRest` + the door in `NovaChat`): the prefix is stripped, the rest runs
  as `nova_powers_task` (workshop when it carries a task verb, else chat) with
  `approved:true` (the owner's line is the instruction), and the answer lands as a
  Sister-attributed message. Bare `Sister` names the door. Everything else stays
  Nova's own road — she remains the assistant the owner talks to.
- Nova uses Nova-Powers **automatically**: the `call_mcp_tool` description instructs her
  to reach for the Nova-Powers PC workshop (full tool set, find-before-launch,
  `install_repo`, `auto_learn`, `set_model`, `gather_phone_source` before touching her
  own source) whenever she needs something beyond the phone — owners never name tools,
  and she never claims inability where a Powers tool can install/learn/build it.
  Consequential calls still pass the `pcjobs` approval gate unless already approved.


## Automatic reconnect (internet drop → back)

Every MCP call goes through `NovaMcp.withReconnect`: on failure it retries the
whole handshake+call with 2s/4s/8s/16s backoff (honest named failure after the
last try). Internet drops, VPN re-keys, and PC sleep/wake recover on their own —
when the road returns, the next attempt succeeds with no re-pairing or restarts.


## Authorized work guidance

The agent guidance prioritizes direct execution of authorized tasks, clear reporting of genuine blockers, and existing security and approval gates. See the Nova phone prompt and the Powers AUTHORITY.md for the full guidance.

## Build delivery records

See [BUILD-DELIVERY-LOG.md](BUILD-DELIVERY-LOG.md) for verified results, failures and recovery steps. Signed builds are delivered to the phone after verification. Installation requires a separate request.

## Powers Terminal step details

See [the step details guide](documents/POWERS-TERMINAL-STEPS.md) for the source, display behavior, limits and tests.

See the [generic wording audit](documents/GENERIC-WORDING-AUDIT.md) for findings and review locations.

See the [Graphify source guide](GRAPHIFY-SOURCE-GUIDE.md) for the source graph and refresh instructions.

See [Nova chat message rendering](documents/NOVA-CHAT-MESSAGE-RENDERING.md) for message links, code visibility, and action-card motion.

See [main chat group routing](documents/GROUP-CHAT-ROUTING.md) for mention-only routing to Powers, OpenCode, Antigravity, Hermes, and Codex.

See [compiled documents and text fallback](documents/COMPILED-DOCUMENTS.md) for the index and refresh instructions.

### Powers conversation

The Powers phone conversation shows your messages, agent replies, and short updates about what is happening and why. The banner bubble remains unchanged. Raw tool output stays out of the conversation. See the Powers Terminal step guide for details.

### YouTube Powerful 10

See [Power-10 source notes](documents/YOUTUBE-POWERFUL-10.md) for Nova’s bundled discipline practices.

### Repository knowledge refresh

After every source update or build, run `bash tools/refresh-repository-knowledge.sh` from the repository root. It regenerates the searchable document index, generated code catalogs, original-text fallback bundle and Graphify document/source references. Edit the original Markdown or text files. Protected documents are excluded from generated text and graph content. Review Graphify's partial-extraction warnings and verify the relevant tests.

### Desktop control and recovery

See [desktop control, recovery and knowledge maintenance](documents/DESKTOP-RECOVERY-KNOWLEDGE.md) for setup, privacy, limits and verification.

### Latest build verification

See [vc324 verification and recovery notes](documents/BUILD-VERIFICATION.md) for passed checks, corrected failures and remaining device checks.


[Mobile ADB recovery](documents/MOBILE-ADB-RECOVERY.md) — verified mobile-data connection and recovery precautions.


## Phone and Mac control

See [Phone and Mac routing](PHONE-MAC-ROUTING.md) for ADB selection, accessibility shutdown and verification.

## Shared Powers Terminal model

The model picker from any phone terminal tab targets the canonical Mac Powers
session using its existing `/openrouter` or `/local` command. The Mac terminal
service records the selection for the main Powers REPL and spawned Powers
tabs, which apply it before the next request. Shell commands and Nova's main
chat model remain separate. A reply already in progress keeps its model.

The phone shows each sent message locally once. Matching `Phone ›` mirror
echoes are suppressed per session for 30 seconds, including repeated frames;
clearing that session clears its suppression state.

On the Mac Powers CLI, `/models [filter]` runs the picker in the current
Terminal and supports arrow/PageUp/PageDown plus Enter or mouse selection.
`/commands [search]` lists and filters the full Powers slash-command catalog.

## Recovery and temporary previews

Powers can check standalone JavaScript in a temporary workspace using
`sandbox_test`. On macOS, a supplied functional test runs under the OS
sandbox with network access denied and file writes restricted to the temporary
directory. `self_heal preview` checks a proposed module edit without changing
the live file. An approved repair runs the preview first and keeps a rollback
snapshot. A syntax-only pass does not establish functional correctness.

Nova's phone `sandbox_test` stages text in app cache and checks read-back,
optional JSON parsing and required strings. It does not execute code. Use the
authorized Linux or source workshop tools for functional tests. Nova allows
three recovery pivots per turn. Genuine failures are reported in plain language
and detailed evidence remains in the journal. Existing approval gates remain.

## Nova Snaga Python runner

Dynamic Python tools run only under an operating-system sandbox. macOS uses
`sandbox-exec`. Linux requires `bwrap`. Missing or unsupported sandboxes fail
closed, and AST or pattern scans are diagnostics rather than the security
boundary. Home-directory reads, workspace writes, network access, subprocesses,
timeouts, and captured output are constrained by the runner. See
`documents/Nova-Snaga-Python-Sandbox.md` and run
`python3 tests/test_snaga_runtime_sandbox.py` on macOS to verify the boundary.

## Search in the phone Powers terminal

The Commands picker uses a phone asset generated from Powers' canonical CLI
shortcut and tool catalog. Search matches command names and descriptions.
Choosing a command places it in the terminal input. The Model picker loads the
available OpenRouter model ids from the paired Mac and filters them as you
type, including a single letter. Search results are case-insensitive.

Regenerate the command asset before a phone build with
`node tools/export-terminal-catalog.mjs <nova-phone-assets> <combine-phone-assets>`
from either the Powers CLI or Combine repo.

## Android build toolchain

The phone APK build uses D8/R8 9.1.57 with Kotlin 2.4.21 so Kotlin metadata is
read and preserved by a compatible compiler. The build script verifies the
tool version and pinned SHA-256. Keep the downloaded R8 jar in the local APK
toolchain as `r8-9.1.57.jar`; see Google's [Kotlin/D8/R8 compatibility table](https://developer.android.com/build/kotlin-support?hl=en).

The latest verified APK is vc339 (15.5.247). See `BUILD-DELIVERY-LOG.md` for
the exact build, signer, and phone transfer checks. Compiler warnings remain
listed with the build receipt.

## December 16 source audit

The phone source requires `project/src/com/nova/agent/NovaSandbox.kt` for the
`sandbox_test` tool and `project/assets/powers-terminal-commands.json` for
the searchable Powers command list. Include both in source snapshots and
builds. The canonical manifest is vc339 (15.5.247); Combine mirrors that
version. The existing MCP, NovaLink and Tailscale pairings were unchanged.

### Chat ADB controls

“Turn ADB on” and “Turn ADB off” address both USB and wireless debugging through the existing chat automation approval gate. Nova requires its existing Android WRITE_SECURE_SETTINGS grant, reads each setting back, and reports partial failures. No permission is granted automatically; Android protected prompts remain intact. Saved pairing records and PC-link configuration are not edited. Settings readback does not prove transport connectivity. Live device toggling remains unverified.
