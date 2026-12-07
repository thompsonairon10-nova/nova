# Nova-Powers MCP link

## Droid phone control from Nova-Powers

Nova-Powers can use Droid's phone MCP through the official `@withaster/droid` stdio bridge. The runtime adapter is `nova-powers-droid-mcp.mjs`; the Nova-Powers action is `droid_phone` with `status`, `tools`, and `call` modes. It discovers tools from the connected Droid instance and calls only tools Droid advertises. Pairing credentials remain in Droid CLI's protected credential store; Nova-Powers does not copy them into its own config, shell arguments, chat, or logs.

### Pair once

On the phone, open Droid → **Connect a computer** and turn on **Agents (MCP)**. For a phone reachable through Tailscale, set Droid's **Other agents' and Editors' address** to the phone's Tailscale address. Then, on the PC, run:

```powershell
npx -y @withaster/droid pair --lan <phone-tailscale-ip>
```

Approve the pairing on the phone if requested. The official CLI stores its credentials under `~/.config/aster-droid/credentials.json` with restrictive permissions. Node 20 or later is required.

### Use it

In Nova-Powers, type `droid pair <phone Tailscale IP>` for the interactive one-time pairing, `droid status` to check the connection, or `droid tools` to list phone actions. The pairing prompt runs in the Nova-Powers terminal so the MCP key is entered locally and never sent to chat. For USB, use `droid pair --adb`.

For normal requests, ask Nova-Powers to check the Droid phone connection, list phone tools, or perform a specific phone task. Internally it uses `droid_phone` with `status`, then `tools`, then `call` with the advertised tool name and schema. The official bridge is launched as `npx -y @withaster/droid mcp`. On Windows, the current local Nova-Powers source is wired to the same adapter.

If pairing has not been completed, the connection check reports the official pairing command. Droid and Android confirmation prompts remain in force; the adapter does not bypass them.

This path is separate from `nova-powers-mcp.mjs`, which exposes the PC to Nova on the phone. Droid MCP gives Nova-Powers access to the phone. Together, the directions are distinct and do not reuse the `NOVA1` PC-presence link.

The adapter does not run a fake handshake or use the hardcoded `127.0.0.1:7071` URL from the removed placeholder handler.

This integration lets Nova on the phone call Nova-Powers on the paired Windows PC through Nova's existing Streamable HTTP MCP client.

## Transport

- The MCP service listens only on `127.0.0.1:17658` on the PC.
- Tailscale Serve publishes it privately over the tailnet at `https://desktop-tsl2l30.tail90a916.ts.net/mcp`.
- The phone client authenticates with a random bearer token kept under `%USERPROFILE%\.nova-cli`.
- The server exposes one task tool, `nova_powers_task`. It delegates the task to Nova-Powers with the local model only.
- It does not expose direct shell, tap, type, screenshot, or credential tools through MCP.

## Install on the PC

Place `nova-powers-mcp.mjs` beside `nova-powers.mjs` in the Nova-Powers terminal folder. Start it with Node. The first start creates a private token file and a connection-details file in `%USERPROFILE%\.nova-cli`.

In an elevated or normal Tailscale session, publish the local endpoint with `tailscale serve --bg 17658`. Serve must remain private to the tailnet; do not enable Funnel.

## Add to Nova on the phone

Open **Settings → Connectors → MCP servers** and add the displayed name and HTTPS URL from `nova-powers-mcp-connection.json`. Copy the bearer token from the separate token file into the token field. Keep the token out of chat and screenshots.

## Scope and limits

The server accepts Nova MCP's protocol version `2025-03-26`, is stateless, and supports `initialize`, `notifications/initialized`, `tools/list`, and `tools/call`. A single task runs at a time. Nova-Powers uses the local model and its normal PC tool routes. The link is usable only while the PC MCP process and Tailscale Serve are available.
