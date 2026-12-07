# Nova-Powers MCP link

## Droid phone control from Nova-Powers

Nova-Powers mirrors Nova-phone's existing direct MCP client. It calls the Droid app's HTTP MCP endpoint, negotiates MCP, discovers the tools Droid advertises, and calls those tools. It does not install the Android app on the PC, launch the Droid CLI, or create a second pairing system.

### Set it up

On the phone, open Droid → **Connect a computer**, enable **Agents (MCP)**, and set **Other agents' and Editors' address** to the phone's Tailscale IP address. This makes the Droid MCP listener reachable from the PC over the tailnet. The endpoint should use that address and Droid's MCP port, with `/mcp` at the end; do not use `127.0.0.1` from the PC because that points back to the PC itself.

In Nova-Powers, run `droid setup`. Enter the phone's Tailscale MCP address and paste the MCP key from Droid at the hidden prompt. Nova-Powers stores the address and key under `%USERPROFILE%\.nova-cli\droid-mcp-connection.json`; it never prints the key or puts it in model input. Then use `droid status` and `droid tools` to confirm the connection and inspect the advertised tools.

### Use it

Ask Nova-Powers to do a phone task. It uses `droid_phone` with the advertised tool name and schema. Droid and Android confirmation prompts remain in force; the connector does not bypass them. Phone-screen content is treated as untrusted data.

This path is separate from `nova-powers-mcp.mjs`, which exposes the PC to Nova on the phone. The Droid MCP connector gives Nova-Powers access to the phone; it does not reuse the `NOVA1` PC-presence link.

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
