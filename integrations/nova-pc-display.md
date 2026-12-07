# Nova PC screen viewer

`nova-terminal/nova-pc-display.mjs` serves a view-only browser page for the paired Nova phone. Nova-Powers starts it with the PC worker. It binds to the Tailscale address in `%USERPROFILE%\.nova-cli\pairing.json`, listens on port 17659, and accepts only the SHA-256 pairing proof already used by Nova's PC link. The original pairing secret is not put in the URL or sent by this viewer.

The phone's Connection page builds the viewer URL from its existing paired host and vault secret. The page removes the access query from browser history and requests JPEG frames only while viewing is enabled. Stop viewing pauses capture. This is a viewer; it does not provide remote input or takeover.

Requirements on the PC: Nova-Powers, its existing authenticated Nova link, FFmpeg with Windows desktop-capture support, and the Tailscale interface. Set `NOVA_FFMPEG_PATH` if FFmpeg is installed outside the packaged Windows path. Keep `pairing.json` private; never add its contents or the derived access hash to the repository.
