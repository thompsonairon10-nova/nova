# BUILD 34 — CREDENTIAL CHECKLIST (owner-supplied, nothing invented)

Everything below is needed before the live/call legs can be proven
against real providers. Nothing here has been filled in, guessed, or
pasted from anywhere — each item names exactly what it is, where the
owner gets it, and what stays blocked without it. Prepared
2026-12-03; the server stand-up and the APK legs are prepared up to
each credential step.

## A. Call runtime (Twilio + OpenRouter) — needed for the server to answer real calls

| # | Needed | Where the owner gets it | Blocks |
|---|---|---|---|
| A1 | Twilio voice-capable phone number | Twilio console → Phone Numbers → Buy a number (voice-capable) | Any real incoming call; carrier conditional forwarding target |
| A2 | Twilio Account SID | Twilio console → Account Info | Recording fetch/delete (REST API) + /transcribed correlation |
| A3 | Twilio Auth Token | Twilio console → Account Info (reveal/copy once) | Webhook signature verification — the server will not accept ANY call without it |
| A4 | OpenRouter API key | openrouter.ai → Keys → Create (the owner's own OpenRouter account — he already uses OpenRouter) | Caller-message summaries on the call runtime (and, per the provider rule, the realtime voice model for the live leg — no live voice or summaries at all without it). NOTE: this runtime key is a SEPARATE purpose from the bake key in §C1 (the APK's baked router key) — the owner may use one key for both or two keys; the docs do not conflate them. |
| A5 | Public HTTPS hostname for the server | Owner's domain/host of choice (e.g. a subdomain pointed at the host) | Twilio webhook URL, TLS reverse proxy, PUBLIC_BASE_URL — must match EXACTLY (signature check requires exact public URL matching) |
| A6 | ADMIN_TOKEN (strong, ≥32 chars) | Owner generates (e.g. `openssl rand -hex 32`); stored ONLY in the server .env | Owner-side retrieval/deletion of call records (`GET/DELETE /messages`) |
| A7 | Carrier conditional call forwarding to the Twilio number | Owner's carrier (ask the carrier for exact instructions); test with a second phone | Calls reaching Nova when busy / no answer / unreachable. NEVER forward the Twilio number back to a number that forwards to it (loop) |
| A8 | Retention choice | Owner's pick (reference default 7 days; config RETENTION_DAYS) | Daily purge schedule |

## B. Live voice backend (provider session credentials) — needed for WebRTC live chat

| # | Needed | Where the owner gets it | Blocks |
|---|---|---|---|
| B1 | Provider realtime model + API key enabled on the owner's account | OpenRouter — the owner's standing chain (meta/muse-ember → z-ai/glm-5.3-flash → minimax/minimax-m3.1-flash → openai/gpt-6-sol → baidu/ernie-5.5-flash-preview:free), on the owner's OpenRouter account | `/v1/session` issuing short-lived voice credentials; any live voice at all |
| B2 | Private backend host + TLS (same host as A5, or a second one) | Owner's host of choice | `/v1/session`, `/v1/chat`, `/v1/jobs`, `/v1/events` endpoints |
| B3 | Per-device authentication for the backend | Owner's pick (existing Nova Powers pairing is inspected + retained — no replacement pairing generated automatically) | Any authenticated backend call from the phone |

## C. Bake (unchanged standing road — verified live at bake time, never written to a file)

| # | Needed | Status |
|---|---|---|
| C1 | OpenRouter bake key | Verified live first, passed via stdin/environment only (bake-launcher.py reads stdin). Never written to any file. |
| C2 | ElevenLabs key | Read by bake-launcher.py from ~/workspace/elevenlabs-project/.env.local at bake time only. |

## What is NOT needed / NOT to be supplied

- The server ADMIN_TOKEN must NEVER be put in the APK (scoped
  session tokens only — INTEGRATION.md).
- No Twilio/OpenRouter provider key goes in APK assets (backend holds
  them server-side).
- No signing key is needed from the owner — release signing stays
  external and separate (workshop-held lineage keystore, unchanged).
- No new pairing secret — existing Nova Powers pairing is retained.

## Standing test-only note

The local smoke tests in this prep used TEST-ONLY dummy values
(passed via environment, never written to any file, no real account
behind them). They prove the server boots, enforces auth, rejects
unsigned webhooks, and runs the both-ways recording flow — they are
NOT credentials and must never be reused as any.
