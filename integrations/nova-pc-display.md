# Nova PC screen viewer and phone worker

`nova-terminal/nova-pc-display.mjs` serves a view-only browser page for the paired Nova phone. The phone's Connection page builds its URL from the existing PC-link host and vault secret. The viewer binds to the Tailscale address in `%USERPROFILE%\.nova-cli\pairing.json`, listens on port 17659, and accepts only the SHA-256 pairing proof already used by Nova's PC link. The original pairing secret is not put in the URL or sent by the viewer.

`integrations/nova-sister-worker.mjs` consumes authenticated phone messages from the existing PC link, prints each phone request and Nova-Powers reply in the PC terminal, writes live work steps to the shared outbox, and returns the completed answer to Nova on the phone. It imports the PC's existing `nova-terminal/nova-powers.mjs` and local model; it does not package API keys, pairing secrets, or credentials.

The worker can run from this checkout when the PC NovaCLI folder is at `%USERPROFILE%\NovaCLI`. Set `NOVA_CLI_ROOT`, `NOVA_POWERS_ENTRY`, or `NOVA_PC_DISPLAY_ENTRY` when those files live elsewhere. Keep Nova's existing authenticated link server and its worker intake/outbox running. Set `NOVA_FFMPEG_PATH` if FFmpeg is outside the packaged Windows path.

The viewer removes the access query from browser history and requests JPEG frames only while viewing is enabled. Stop viewing pauses capture. This is a viewer; it does not provide remote input or takeover. Keep `pairing.json` private; never add its contents or the derived access hash to the repository.
