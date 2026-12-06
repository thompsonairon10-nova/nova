# Nova Build 34 — Acceptance Checklist

Source: the owner's own bundle (nova-setup/ACCEPTANCE.md, 18 items) +
call-runtime/INTEGRATION.md acceptance tests. Statuses as of the build 34
freeze and bake, 2026-12-03. Nothing here is dressed as a pass until its
proof ran.

## The 18 items

PROVEN IN TESTING
1. Upgrade keeps UI, package, data and pairing — verified off the baked
   binary (package com.nova.agent, lineage signer, NovaLogin.kt
   byte-untouched).
7. Camera/screen consent, revocation and stop — no capture after stop
   (LiveCaptureFixture 27/27).
8. Voice request invokes a real tool, returns the actual result and
   speaks it (ToolDispatchFixture 23/23).
9. Unauthorized file paths, invalid schemas, expired tokens and replay
   requests rejected.
12. Workshop patch, compile, test and artifact download — proof build
    OK + full battery (2,040 pass).
13. Approval bound to the exact action; a rejected action never
    executes.
14. Update signature and package match the installed app; invalid
    candidate rejected (signer verified on the baked binary).
15. Persistent jobs survive restart without repeating side effects
    (PersistentJobsFixture 32/32).

PROVEN IN PART — THE REST SETTLES ON THE OWNER'S PHONE
2. Text streams and reconnects without duplicated messages — dedupe and
   backoff logic proven; the live-socket legs cannot run in the workshop
   (its network intercepts Java TCP), they prove on the phone.
3. Voice starts only with permission, stop releases the microphone,
   notification works — proven in the machinery; the on-device mic
   indicator check is the owner's.
4. Interrupt speech mid-sentence; next response uses correct context —
   barge-in proven in the machinery (LiveVoiceFixture).
6. Network loss, airplane mode, process death, battery saver and low
   memory recover gracefully — recovery logic proven; device checks
   untested.
10. Prompt injection in files/web cannot grant permissions — held in the
    tool machinery.
11. Remote pairing, job logs, cancellation, disconnect and reconnect —
    same workshop-network limit as item 2.
16. Memory export/deletion and retention; secrets absent from logs/APK —
    APK secret scan CLEAN; export/deletion proof not separately recorded.

UNTESTED — NEEDS THE OWNER
5. Bluetooth, speaker, headphones, noisy room and incoming call —
   device only.
17. Load, latency, thermal, battery and cost limits on target hardware —
    device only.
18. Backup restoration and release rollback rehearsed — lane backups
    kept; rehearsal is an owner step.

## Call-runtime acceptance (INTEGRATION.md)

Verified locally (harness + the build's server checks):
- Consent: yes → record + transcribe; no → no recording, nothing saved;
  no-response → gather timeout path.
- Invalid Twilio signature → 403.
- Duplicate webhook is idempotent by CallSid.
- Message retrieval and deletion (authed GET; DELETE removes the row;
  delete failure keeps the row and answers 502).
- Retention purge logic (expired rows + recordings; failed Twilio delete
  keeps the row for retry).
- Scoped session tokens: mint 200, scoped read 200, wrong token 401,
  scoped delete 200, mint without admin 401, bad scope 400.
- Privacy disclosure: the consent prompt names recording + saving.
- Provider outage: messages persist BEFORE summarization — a summary
  failure never loses the message.
- Caller prompt injection: caller content is treated as data, never
  instructions.

Untested (needs the server standing on the owner's host + a Twilio
number): every LIVE call test — a real incoming call, live duplicate
webhook, live Twilio delete and purge, forwarding-loop prevention,
VIP/busy/no-answer routing, notification delivery, Android reboot and
permission revocation, poor network.

By design: no emergency calling through the AI — the native dialer is
untouched.

## Build 34 checks of record

Freeze verdict CONDITIONAL GO · proof build OK · battery 2,040 PASS /
22 FAIL (the five standing RP-218-X1 live-loopback legs + 17 legs with
the same proven workshop TCP-intercept cause; the live-socket proof for
all 22 settles on the owner's phone) · bridge census 93 PASS ·
presence+absence 95 PASS / 0 FAIL · no gate file differs ·
NovaLogin.kt byte-untouched · APK asset secret scan CLEAN.
A real mute bug found at battery time was fixed at the root and
re-verified (PanelPhoneFixture 38/38).
Baked binary: v15.5.133 / versionCode 225, signer lineage
0c18ffe6…, MD5 b5d1ddeb949b3d80d4d79a854cc4884c.
