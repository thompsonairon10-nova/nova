# BUILD 34 — CALL-RUNTIME STAND-UP (deploy notes)

## What was done in prep (2026-12-03, this workshop)

1. Bundle unpacked to `~/workspace/nova-vc231-prep/` (reference kept
   verbatim in `call-runtime/`).
2. Reference syntax-checked: `python -m py_compile app.py purge.py`
   → OK. Deps installed from `requirements.txt` into a throwaway
   venv `/tmp/callrt-venv` (fastapi, uvicorn, python-multipart,
   twilio, openai (OpenAI-compatible client for OpenRouter)) → OK.
3. Reference booted locally with TEST-ONLY dummy env (passed via
   environment, never written to any file): `/health` →
   `{"status":"ok"}`; `/messages` no-auth → 401, wrong token → 401,
   test token → `[]`; unsigned `/voice` → 403. Server stopped
   afterwards; port 8080 confirmed closed.
4. Deploy copy written to `call-runtime-deploy/` — reference verbatim
   EXCEPT the owner's both-ways delta (see `app.py` header):
   consent prompt names recording; message step is
   `<Record transcribe="true">` with `/transcribed` callback
   persisting ONE record with transcript + recording_url +
   recording_sid; `GET /messages/{id}/recording` proxies audio;
   DELETE + `purge.py` delete recording + transcript together
   (Twilio-side delete best effort; failure keeps the row and
   reports 502 — never a silent orphan).
5. Deploy copy verified with a local harness using a computed
   Twilio signature (`/tmp/callrt-sigtest.py`, kept out of the
   deploy dir): signed `/voice` 200, consent-yes →
   `<Record transcribe="true">`, consent-no → no Record,
   `/transcribed` stores transcript + recording_sid, DELETE-failure
   path keeps the record and reports it. Syntax OK.

## Host-environment quirk found (record for the deploy host)

The OpenRouter-compatible client (openai package) is constructed at import time and reads proxy env
vars through httpx. On this workshop VM the `NO_PROXY` value
contains IPv6 bracket entries (`[::1]`, `[fd8b:...]`) that httpx
fails to parse (`InvalidURL: Invalid port: ':1]'`), so the app
refused to boot until ALL proxy vars (`http_proxy`, `https_proxy`,
`HTTP_PROXY`, `HTTPS_PROXY`, `ALL_PROXY`, `all_proxy`, `NO_PROXY`,
`no_proxy`) were unset for the server process. The deploy host
must run the server with a clean proxy environment (or proxy vars
that httpx accepts) or the same import-time failure will occur.
This is an environment quirk, not a bundle defect — the reference
code was not changed for it.

## What remains for the real stand-up (owner's host + credentials)

Docker is NOT installed on this workshop VM (`docker: command not
found`), so `docker compose up --build -d` cannot run here. The
real stand-up runs on the owner's host, in the bundle's order:

1. Owner supplies credentials (CREDENTIAL-CHECKLIST.md A1–A8):
   Twilio voice number, Account SID, Auth Token, OpenRouter key, public
   HTTPS hostname, ADMIN_TOKEN (≥32 chars), carrier forwarding.
2. On the host: copy `call-runtime-deploy/` to the host, copy
   `.env.example` → `.env`, fill in the values, keep `.env` private.
3. `docker compose up --build -d` from that directory.
4. TLS reverse proxy forwarding HTTPS → `127.0.0.1:8080`.
5. Twilio incoming voice webhook → `POST https://YOUR-HOST/voice`
   (exact public URL — signature check requires exact matching).
6. Test with a real call from a second phone. Verify: consent
   prompt names recording; a "yes" records audio AND saves the
   transcript; a "no" records nothing; the record shows BOTH the
   playable audio and the full transcript in one place; DELETE
   removes both.
7. Carrier conditional forwarding to the Twilio number (busy / no
   answer / unreachable). Test forwarding with a second phone.
   Never forward the Twilio number back to a number that forwards
   to it.
8. Daily purge: `docker compose exec -T app python purge.py`
   (RETENTION_DAYS from .env; default 7).
9. Retrieval: `curl -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
   https://YOUR-HOST/messages`. Deletion: `DELETE /messages/ID`.

## Reference vs deploy copy (diff summary)

- `app.py`: + recording columns (`recording_url`,
  `recording_sid`, `recording_deleted`) with in-place upgrade;
  consent prompt names recording; message step `<Record
  transcribe="true">` + `/recorded` + `/transcribed`; new
  `GET /messages/{id}/recording`; DELETE deletes both (keeps row
  + 502 on Twilio-delete failure); `/message` kept as the legacy
  speech-result receiver. Everything else verbatim.
- `purge.py`: deletes expired rows AND their Twilio recordings;
  keeps rows whose recording delete failed, for retry.
- `.env.example`: + `TWILIO_ACCOUNT_SID`, `TWILIO_PHONE_NUMBER`.
- `Dockerfile`, `compose.yaml`, `requirements.txt`: verbatim.

## Not live-tested

No Twilio account, number, OpenRouter key, public hostname or TLS
proxy exists in this workshop. Real-call tests, provider outage,
live retention purge, forwarding loop prevention, VIP routing,
transfer and notification delivery remain UNTESTED until the
owner's credentials + host are in place (see ACCEPTANCE-PLAN.md).
