# BUILD REPORT — vc104 / Nova v15.5.17

**Status: FROZEN, not uploaded** (the parent verifies from the binary and delivers). DEVICE PROOF PENDING over all three scopes.

## The file

- `~/workspace/Nova-v15.5.17.apk` — 44,636,074 B, MD5 `7d5f2e1dd11fea3cd583a3dac754eef7`, SHA-256 `d57ee076aba912c478a332b2b13604aa3bf0de12370f3b0018ab20b54646766e`
- com.nova.agent, vc=104 / vn=15.5.17, minSdk 26, targetSdk 35, lineage signer `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`; 35 documents inside the shipped APK; shipped-docs name scan = 0. Installs over v15.5.16.
- Full record: `~/workspace/nova-vc104/FENCE-RECORD-VC104.md`; design: `~/workspace/nova-vc104/INSPECTION-AND-DESIGN.md`.

## Battery of record (battery-2, final frozen tree)

110 recorded suites; **6,233 PASS / 4 FAIL** — the 4 are `vc102-link-check`'s live-socket legs, environment-blocked by this VM's Java-TCP gate (`other_tcp=Deny`), on code byte-identical to the vc102/vc103 freezes, carried under the owner's vc102 named exception with its standing cross-evidence. Everything else is green, including the new `vc104-chat-terminal-check` (64 checks), LayoutFixture with vc104's new pins, and both vc98 docs-gate modes; bridge + NEEDED censuses PASS in build.sh. Battery-1's 3 extra failures were disposed pre-freeze (one root comment fix; two gate-expectation corrections re-pinning chartered behaviour, each named in the fence with the owner's orders as sign-off).

## What shipped

- **Scope A — the terminal's command line is back.** Root cause: in landscape (which summoning the terminal forces), `fit()` capped the dock at ~64–97dp while the panel's fixed rows total ~151dp — the input row was clipped below the dock's edge and the output rendered into a 0-height viewport; `BOTTOM_MIN` 120dp was itself below the rows' total. Fix at the cause: `BOTTOM_USABLE_MIN_DP = 200` in NovaLayout.kt; `fit()` floors an open bottom dock at the usable minimum (the chat reserve yields to the summoned panel); `BOTTOM_MIN` raised to the floor (persisted small sizes heal via decode's re-clamp). Two inspection-forced decisions, both fixture-pinned: the dock no longer hides under the IME while the terminal's own input holds focus, and the vc102 pending card stands down while the dock is open (it overlays the input row's band in exactly the owner's photographed state).
- **Scope B — commands from chat.** `/term <command>` in chat runs in her terminal: intercepted at the head of `sendUser` (never stored, never reaches the brain; unmarked lines fall through byte-identical — fixtures pin both directions), executed through the panel's own session door (`runExternalCommand` — same tracked cwd, same one-at-a-time slot, same persisted history, settle shared with `pollTermJob` through one `settleTermJob`), gated by NovaPermDoor exactly as the panel is (no NovaGate — his marker is the instruction; `runShellTool` untouched), refused-not-queued while she is mid-turn, and shown in chat in the steps LAW form (the shipped terminal-step mould, output in the step, honest summary in her note; the full record lands in the panel). `/term` alone answers with a how-to. The panel's help text was corrected where it falsely said a second command "waits" (it is refused; nothing queues).
- **Scope C — the left panel comes out regular.** The adjustable handle was already removed in vc94 Order 10 (verified by grep; nothing re-removed). The residue — a stored pre-vc94 dragged width surviving forever — is finished: `decode` normalizes the LEFT size to `LEFT_DEFAULT` (272), self-rewriting on next persist. Bottom panel (grip, drag, sizes) untouched.
- **Documents in full:** `terminal.md` CREATED (shipped set 34 → 35, the chartered growth); updates.md v15.5.17; index; capabilities master (terminal row + left-panel/slash-door amendments); IDE record NOTE only (phone-body, no port, no status upgraded); in-app ide.md untouched.

## Device proof owed

His screenshot: the command line visible with the control bar whole and a command run from the panel (permission still pending, so the card stand-down is exercised); a `/term` command run from chat and its record found in the panel; an unmarked command-like line NOT running; the left panel opening at its regular size with no handle.
