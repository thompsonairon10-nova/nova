# BUILD 34 — ACCEPTANCE PLAN

Source: nova-setup/ACCEPTANCE.md (18 items, all untested in the
bundle) + call-runtime/INTEGRATION.md acceptance tests. Each item
names its proof: host fixture, local server test, or owner-phone /
owner-credential device test. NOTHING is dressed as a pass until its
proof ran. Items needing the owner's phone or credentials are named
as such.

## A. ACCEPTANCE.md items (nova-setup)

| # | Item | Proof | Status at prep |
|---|---|---|---|
| 1 | Existing UI, package, data and pairing unchanged after upgrade | Presence+absence checks at freeze; package `com.nova.agent` + signer cert verified from the baked binary; `NovaLogin.kt` byte-untouched | Pending lane cut |
| 2 | Text streams and reconnects without duplicated messages | Host fixture (stream + reconnect + dedupe by event id) + device check | Pending lane cut |
| 3 | Voice starts only with permission, stop releases microphone, notification works | Host fixture (permission-gated start, stop releases) + device check (mic indicator, notification + stop action) | Pending lane cut |
| 4 | Interrupt speech mid-sentence; next response uses correct context | Host fixture (barge-in seam) + device check | Pending lane cut |
| 5 | Bluetooth, speaker, headphones, noisy room and incoming call tested | DEVICE ONLY — owner phone | Untested; needs owner phone |
| 6 | Network loss, airplane mode, process death, battery saver and low memory recover gracefully | Host fixture (reconnect/backoff/reconcile) + device checks | Pending lane cut |
| 7 | Camera/screen consent, revocation and stop tested; no capture after stop | Host fixture (consent gate) + device check | Pending lane cut |
| 8 | Voice request invokes real tool, returns actual result and speaks it | Host fixture (registry dispatch with real exit status) + device check | Pending lane cut |
| 9 | Unauthorized file paths, invalid schemas, expired tokens and replay requests rejected | Host fixtures (path canonicalization, schema validation, token expiry, replay protection) | Pending lane cut |
| 10 | Prompt injection in files/web cannot grant permissions | Host fixture (untrusted-content-as-data) | Pending lane cut |
| 11 | Remote Windows/Linux pairing, job logs, cancellation, disconnect and reconnect verified | Host fixture (bridge seams) + device/PC check | Pending lane cut |
| 12 | Workshop patch, compile, test, failure and artifact download verified | Host fixture + bake proof build | Pending lane cut |
| 13 | Approval bound to exact action; rejected action never executes | Host fixture (approval binding) | Pending lane cut |
| 14 | Update signature and package match installed app; invalid candidate rejected | Signer MUST read lineage cert 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6 from the baked binary; package check | Pending bake |
| 15 | Persistent jobs survive restart without repeating side effects | Host fixture (durable states + idempotency keys + reconcile) | Pending lane cut |
| 16 | Memory export/deletion and retention work; secrets absent from logs/APK | Host fixture (export/delete/retention) + APK asset scan for secrets at freeze | Pending lane cut |
| 17 | Load, latency, thermal, battery and cost limits measured on target hardware | DEVICE ONLY — owner phone | Untested; needs owner phone |
| 18 | Backup restoration and release rollback rehearsed | Lane backups kept (rollback source + data); restore rehearsal is a device/owner step | Pending bake; rehearsal needs owner |

## B. Call-runtime acceptance (INTEGRATION.md)

| Test | Proof | Status at prep |
|---|---|---|
| Real incoming call | DEVICE + owner credentials (A1–A7) | Untested; needs owner |
| Yes / no / no-response consent | Local harness VERIFIED: yes → `<Record transcribe="true">`; no → no Record, nothing saved; no-response → Gather timeout path (reference) | Partially verified (local); live call untested |
| Duplicate webhook | Local harness: `INSERT OR IGNORE` on sid + UPDATE — idempotent by CallSid | Verified in code; live duplicate untested |
| Invalid signature | Local harness VERIFIED: unsigned /voice → 403 | Verified |
| Expired credentials | Local harness: short-lived session credential expiry is an APK-leg fixture | Pending lane cut |
| Provider outage | Local harness: message persisted BEFORE summarization (persist-first), summary failure swallowed — message not lost | Verified in code; live outage untested |
| Message retrieval and deletion | Local harness VERIFIED: authed GET returns records; DELETE removes row; delete-failure keeps row + 502 | Verified (local); live Twilio delete untested |
| Retention purge | Local harness: purge.py deletes expired rows + Twilio recordings; failed Twilio delete keeps row for retry | Verified in code; live purge untested |
| Forwarding loop prevention | Owner carrier setup (A7) — never forward Twilio number back | Untested; owner step |
| VIP routing / busy/no-answer forwarding / transfer timeout | Owner carrier + provider rules; transfer is a design requirement, NOT implemented in the reference | Untested; design only |
| Caller prompt injection | Summarizer system prompt treats caller content as data, never instructions; server-side | Verified in code; live test untested |
| Interruption and playback cancellation | APK leg (barge-in seam) | Pending lane cut |
| Poor network | Device check | Untested; needs owner phone |
| Android reboot and permission revocation | Device check (no mic on boot; revocation stops capture) | Untested; needs owner phone |
| Notification delivery | Device check (new-message push) | Untested; needs owner phone |
| Privacy disclosure | Consent prompt names recording + saving (local harness VERIFIED in TwiML) | Verified (local); live call untested |
| Emergency native dialing | No emergency calling through AI — native dialer untouched | By design; device check |

## C. Owner's-word fixtures (host, at lane cut)

- `PanelPhoneFixture.kt` — tap opens the pill with EXACTLY hang-up +
  mute; both act on a real live session (no fake state); a full live
  exchange renders inside the original chat thread (every spoken
  line from both sides present as a chat message); interface
  otherwise byte-for-byte the settled one; every other panel row +
  destination unchanged.
- `CallBothWaysFixture.kt` — a handled phone call produces BOTH the
  audio recording AND the matching full transcript on ONE call
  record; deleting the call deletes both (row + recording).
- `LiveVoiceFixture.kt` — states IDLE→CONNECTING→LISTENING→
  RESPONDING→INTERRUPTED→RECONNECTING→ERROR; barge-in stops
  playback + truncates; hang-up releases mic + peer connection;
  mute toggles owner mic.
- `ToolDispatchFixture.kt` — registry dispatch, schema validation,
  approval binding, real exit status + evidence, no success from
  model text alone.
- `PersistentJobsFixture.kt` — durable states, idempotency, restart
  reconcile without repeated side effects.
- `CallSettingsFixture.kt` — modes Off/Unknown/Busy/All/VIP/manual;
  no mode displays active until verified.

## D. Reporting rule

The freeze report carries the ACCEPTANCE.md checklist item by item
with real outcomes. Untested items are named as UNTESTED — never
dressed as passes. Device-only items stay open until the owner's
phone proves them.
