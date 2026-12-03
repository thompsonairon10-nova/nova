# Nova Call Runtime — reference implementation and production integration
This bundle includes the previous live-chat blueprint and a separate runnable Python telephone receptionist reference. It is not a modified Nova APK. The reference uses Twilio speech recognition and text-to-speech in turns, not full-duplex audio. No live carrier, API account or Android device has been tested.

## Setup
1. Obtain a Twilio voice-capable number, an OpenAI API key, and a public HTTPS hostname. Configure your carrier's conditional call forwarding to the Twilio number (ask the carrier for exact instructions). Test forwarding with a second phone. Never forward the Twilio number back to a number that forwards to it.
2. Copy `.env.example` to `.env`, populate secrets and set PUBLIC_BASE_URL to the exact externally visible HTTPS origin, without trailing slash. Set a strong ADMIN_TOKEN. Keep the file private.
3. Run `docker compose up --build -d` from this directory. Configure a TLS reverse proxy to forward HTTPS to 127.0.0.1:8080. Set Twilio incoming voice webhook to POST https://YOUR-HOST/voice. The signature check requires exact public URL matching.
4. Test with a real call. Nova announces that it is an AI assistant and asks permission to save a message. Caller can decline by saying no. This implementation does not record audio; speech recognition and AI providers still process speech/text. Review provider retention, local law and disclosure requirements before enabling.
5. Retrieve messages using `curl -H "Authorization: Bearer YOUR_ADMIN_TOKEN" https://YOUR-HOST/messages`. Delete a message using DELETE /messages/ID. Set retention and schedule daily `docker compose exec -T app python purge.py`.
6. For Nova Android integration, follow INTEGRATION.md. Existing pairing and UI are not changed by this server.

## Operations
Disable forwarding to stop answering personal calls; change the provider webhook to a human-controlled fallback during outages. Rotate credentials if exposed. Restrict administrative endpoints through your private network or authenticated gateway. Back up the encrypted host volume and test restoration. Do not enable recording by default. Configure provider spending limits, fraud controls, monitoring and webhook rate limits before public launch. Emergency calls must go through the normal phone service, not this assistant.
