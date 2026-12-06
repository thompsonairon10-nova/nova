# Nova live phone display — implementation handoff

## Owner's request

Add a native live display inside Nova so the owner can watch the phone surface Nova is working on, take control when she reaches a wall, and hand control back so Nova can continue from a fresh read. Nova remains the agent and uses her existing on-device controls.

## What is already in Nova

- `NovaAccessibilityService` reads the active screen, exposes structured controls, and performs authorized taps, typing, swipes, and navigation.
- `phone_batch` and `NovaPhoneHands` drive visible phone tasks.
- Screenshot capture exists as a one-shot action, but it is not a live mirror the owner can interact with.
- `NovaLiveCapture` explicitly refuses `screen` capture because no `MediaProjection` consent flow is wired.
- Nova already has an MCP client, a skill library, memory/vault, scheduled work, and stop controls. This task is the missing live display and human-takeover path, not a second agent or a replacement for those systems.

## Build the feature in Nova's native UI

Add a dedicated, compact live-work display in Nova's app, reachable from a running phone task and from its live-work card. It must show the actual current screen Nova is operating on, with a clear connection/capture state and a visible `Take over` control. Do not print HTML, source, tool payloads, diffs, or internal reasoning in chat.

The flow must be real end to end:

1. Nova starts a phone task through the existing `phone_batch` / accessibility path.
2. Starting screen sharing launches Android's own MediaProjection consent dialog from a visible activity. No background or hidden capture is allowed.
3. After the owner grants it, a user-visible foreground service owns the projection session. The display updates with real frames from the active device screen; it must not simulate a browser or show a static screenshot as live.
4. `Take over` immediately pauses Nova's automation queue and prevents new accessibility actions. The block sits **at the dispatch point** itself: while the owner holds control, any action Nova tries to send is refused right there, not just held in the queue. The owner can then operate the actual app on the device. Clearly show that Nova is paused.
5. `Return to Nova` ends human control and re-reads the active screen and control tree. The hand-back path cannot dispatch anything until that fresh read completes; resume only from that fresh state. Do not replay an old blind action sequence.
6. `Stop sharing` ends the projection, releases its display/resources, removes the ongoing notification, and clears pending frames. Android's stop/revoke callback must also stop the session and update the UI.
7. If permission is denied, the app is backgrounded, capture is revoked, or the device/API cannot provide the display, report the exact state and keep normal accessibility-based work available where possible.

## Android and privacy requirements

- Add only the MediaProjection foreground-service declarations and permissions that the chosen target SDK requires; keep the service non-exported and start it only after the visible owner action and system grant.
- Register a `MediaProjection.Callback`; stop cleanly on revocation, service shutdown, task cancellation, and Nova's Stop action.
- Do not persist or upload screen frames by default. Keep frame memory bounded and discard frames when the view closes. If a later feature sends frames to a model or a paired computer, make that a separate, explicit, inspectable route with its own consent and authentication.
- Preserve Android's secure-window behavior: protected content may be blank. Never bypass it.
- Do not use an accessibility overlay or request overlay permission just to fake an in-app mirror. If true cross-app takeover requires a platform permission or a separate system surface, name that requirement and keep it user-granted.
- Keep screenshot and control access gated by Nova's existing permissions and account scope. STOP must cancel pending as well as active work.

## Acceptance checks for the coder

- Compile the production Android source with the repository's supported build road.
- Verify the app asks Android for capture only after the owner taps the live-display start control.
- Verify a granted session shows changing real frames and the state reads `Live`.
- Verify `Take over` halts the automation before the owner can act; `Return to Nova` causes a new screen read before any action resumes.
- Pin both takeover rules in build checks at the action dispatch seam: actions attempted while the owner holds control are refused at dispatch, and no action can dispatch during hand-back until the fresh screen and control-tree read completes.
- Verify Stop, permission denial, Android revoke, activity recreation, and service failure all leave no running capture and no stuck automation.
- Verify no screen content or raw code is emitted into chat as a side effect.
- Report build and device-check results separately; do not claim a device check unless it ran on a phone.

## Keep the scope honest

Do not claim full Droid parity from the display alone. Nova's phone actions, memory, skills, scheduling, and MCP client already exist. A phone-side MCP/ACP server and a remote browser console are separate capabilities; do not imply this UI card creates them.
