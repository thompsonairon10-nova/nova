# BUILD REPORT — vc86 / Nova v15.4.9 (FULL PHONE ACCESS & TOOLS)

**Status: LANE FREEZE-READY — COMPILE HELD.** Owner compile-queue
order (2026-11-18 10:56 EST): heavy compiles run one at a time in
version order; vc86 is turn **#11**, after vc76–vc85. Everything
non-compile is landed: census, all tool code, central wiring,
fixtures (as source), fence + this report. On the parent's GO the
remaining steps are mechanical: `build.sh` → full fixture battery →
fill the fence's HELD sections (§6 battery, §7 binary truth) from
the shipped file → stage `~/workspace/Nova-v15.4.9.apk`. No APK
exists yet and no battery number is claimed in this report.

## Why this build exists

Owner order 2026-11-18 10:07 EST, separate build: Nova told him on
his A16 that she has no Messenger tools; his order — access to
everything on the phone, all the tools she needs, phone credentials
used automatically.

## What the census found (workers/W1-census.md)

The brain was offered exactly 4 work tools (phone_batch,
google_workspace, consult_self, download_file) while a 144-method
bridge sat mostly unreachable: calls/texts only as exact-phrasing
chat regexes; 7 of the 19 batch tools fake (validated, never
executed); the SMS tile checking a permission the manifest never
declared; Messenger — nothing; the credential vault keyed to 16
fixed service slots with the auto-fill door dead-locked by the
credential watch itself.

## What landed

- **9 new first-class tools**, wired into all four provider tool
  arrays (OpenAI + Google, chat + streaming) and dispatched in
  NovaChat.executeTool: `messenger` (conversations/read_thread/
  send/unread — accessibility hands on his signed-in Messenger app,
  no API exists; send gated callsTexts), `sms` (store read + gated
  send), `call_phone`, `contacts`, `device_calendar` (bridge CRUD),
  `notifications` (inbox read + reply/dismiss, reply gated
  messages), `phone_settings` (phoneState() verbatim + 7 toggles +
  DND, gated automation), `apps` (list/open/info; destructive legs
  gated installs), `device_files` (MediaStore + scoped files).
  Plus **gmail_send** inside google_workspace (Gmail API, gated
  messages) — census G11.
- **The 7 fake batch tools wired for real** in NovaAutoRun
  (flashlight, getLocation, setVolume, setBrightness, vibrate,
  listContacts, findContact) — BATCH_DESC stops overclaiming.
- **Credentials automatically**: new scope-keyed NovaCredStore
  (enc1: via NovaVault machinery); the INV-344 watch now FILLS from
  an exactly-scoped entry during owner-set runs (origins model/
  chat) instead of always stopping — payment only into card-number
  fields, OTP only from a code that arrived in her own inbox during
  the run; journal/step name the scope, never the value. No match →
  the existing checkpoint, now saying why.
- **Permissions**: READ_SMS / RECEIVE_SMS / READ_MEDIA_IMAGES /
  READ_MEDIA_VISUAL_USER_SELECTED / READ_EXTERNAL_STORAGE(≤32)
  declared; the ask-once list (MainActivity.ALL_PERMISSIONS)
  extended; the SMS connector tile made honest. READ_CALL_LOG
  deliberately not re-declared (v11.5 removal stands).
- **Fixtures (source)**: Vc86MessengerFixture, Vc86PhoneToolsFixture,
  Vc86CredFixture, Vc86OfferedFixture — registered as the vc86-*
  suites in the parity battery. Zero NovaBridge.java additions
  (bridge census gate untouched).

## Honest DOWN / PARTIAL (from the fence, §3–§5)

- **Save-on-checkpoint is DOWN**: the accessibility collector masks
  reserved-field text in every read surface, so what he types at a
  checkpoint cannot be captured on this base; the only credential
  population door that ships is the Google pair (live). Non-Google
  entries await an approved capture door (later build, his word).
- **Messenger extraction PARTIAL** until proven on his A16;
  **unread PARTIAL** (bounded by the captured notification record);
  **username fill PARTIAL** (combined forms); **RECEIVE_SMS
  PARTIAL** (declared, no receiver ships); device_files and apps
  list are platform-scoped by design and say so in their results.
- Live legs (real Messenger/SMS/calls/toggles on the handset) are
  device proofs owed from his A16 — the fence §9 lists them as one
  plain sentence for the parent.

## Freeze checklist (on GO)

1. `cd ~/workspace/nova-vc86/tree && bash build.sh` (gates incl.
   bridge census + needed census must pass as shipped).
2. `bash tests/run-fixtures-parity.sh` — full battery incl. the
   four vc86 suites + BatchFixture regression on the watch edits.
   Any red is fixed at the root or the build does not freeze.
3. Verify from the binary: badging vc=86/vn=15.4.9, targetSdk 35,
   signer 0c18ffe6…e60e6; size/MD5/SHA-256 into fence §7; battery
   worst number into fence §6.
4. Stage `~/workspace/Nova-v15.4.9.apk`; snapshot the freeze.
5. Parent verifies + uploads (standing full approval).
