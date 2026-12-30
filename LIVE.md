# NovaPhone 351 • Live conversation

Open a normal phone conversation and select Live in the side menu. Grant microphone permission. Speak one sentence and pause. After the reply finishes, wait for listening to resume and say the next sentence. The microphone is released during thinking and playback. Mute suspends new input. Hang up to end capture and stop the spoken reply. Closing the floating controls alone does not end a session.

The service uses Android on-device recognition on compatible phones and Whisper when that local service is unavailable and the Whisper setup has passed. No new cloud transcription service is used. The selected Nova chat model and ElevenLabs still need their existing service access. The conversation runs in alternating turns. The app does not listen for interruptions during playback.

## Verification on the phone

1. Keep the loopback self-test off. In a fresh chat, ask Nova to say a short phrase. Confirm one user row, one answer and one spoken rendition.
2. Ask for the identical answer again without tapping Live. Verify a new reply even when the text repeats. Repeat with automatic talk-back enabled and check for duplicate audio.
3. Mute while talking. Confirm no partial text appears. Unmute and ask a new question. Hang up during playback. Confirm the microphone indicator clears and no new recording starts.
4. Test silence, a short tap, revoked microphone permission, airplane mode and unavailable speech language. Check the actual Android speech pack and Whisper readiness if startup fails.
5. Confirm that changing conversations cannot send an old transcript into the new chat.

Local checks in tests/LiveTurnCheck.kt exercise the state transitions and PCM segmenter. They do not simulate the external model or verify audio hardware.
