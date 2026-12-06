# BUILD REPORT — vc72 / Nova v15.3.5

**File:** `Nova-v15.3.5.apk` — 52,648,122 B · MD5
`7780fc7798f085608563a2bdba2591da` · SHA-256
`0bcb5b23cb16379c34ce0a957a9a303963b3b339c5c5a65179310d0bf00484c4` ·
signer SHA-256 `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
(the lineage certificate — a debug cert, unchanged, so it
updates over v15.3.4 in place). versionCode 72, versionName
15.3.5, targetSdk 37.

**Battery:** FIXTURES: ALL PASS — **4,148 raw PASS / 0 FAIL**,
grudges **10/10 CHECKED-PASS**. Composition, stated with the
headline (vc69 panel item 8): floor 3,637 (re-verified on the
copy before any edit) + 476 stale-text growth (the roll's new
banned string + Track 2's three banned strings and four named
checks over the scanned assets; the fixture's own count
846 → 1,322) + 35 new Vc72EbFixture checks. Host simulation
of the warm build: **21/21** (below). Floor method and every
gate-expectation correction are in
`~/workspace/nova-vc72/FENCE-RECORD-VC72.md`.

**Verdict:** the emergency builder gets its lawful route at
last — and EB still stands **DOWN**, pending the owner's A16
warm build (gate G-1). This build is ready to prove; his run
is the proof. Nothing in this report claims the on-device
build has passed.

---

## Track 1 — The builder vs Android's W^X law

The device verdict this build answers (the v15.3.4 EB page's
own headline): *"Emergency builder is DOWN — it stopped at
the warm sample build: execve refused (Android's W^X policy:
an app targeting 29+ may not execute files in its own
writable storage)."* Each earlier build peeled one layer —
vc70 made proot loadable, vc71 made the guest path resolve —
and the exec itself was still refused: SELinux removed
`execute_no_trans` on `app_data_file` for targetSdk ≥ 29, and
proot cannot launder the label of the file the kernel is
asked to execute.

The workaround search (web/GitHub/YouTube, per standing law)
weighed the known doors; the route taken is the one the
policy itself leaves open and vc59 specified:

**The JNI route, built.** A small native launcher —
`libnova_eb_jvm.so`, 10,008 B, NDK-built from the lane's
`native/nova_eb_jvm.c` — ships in the APK's native library
directory, the one place an app may execve its own files
(the shipped proot's own shape). The kernel execs the
launcher lawfully; the launcher **dlopens the downloaded
JDK's `libjvm.so`** — dlopen() on app-data files is allowed
for every `untrusted_app` domain (AOSP policy, via the
termux-exec technical docs) — and runs each Java stage
in-process via `JNI_CreateJavaVM`. **No execve of an
app-data file occurs anywhere in the stage chain.** HotSpot
derives java.home from libjvm's own path, so the
/proc/self/exe deception that breaks the bare linker route
never arises.

- The other doors, weighed and closed with evidence
  (NovaEbExec header §9–§11): the **linker route** is lawful
  for downloaded ELFs (the Termux Play build proves it) but
  structurally unsound for a JVM toolchain — anything that
  forks or popen()s dies at the next execve (independent
  field report concurs); **Termux's targetSdk-28 answer** is
  real and unavailable — Nova's targetSdk is her own stance
  and no same-APK trick changes it.
- Argument translation is pure and honest
  (`NovaEbExec.translateJavaArgs`): the probe, javac's `-m`
  module form, D8's / Gradle's `-cp` forms, and apksigner's
  `-jar` (the one jar whose main class this build names
  itself) translate; anything else is a named refusal, never
  a guess. The AddDex source-file stage becomes a
  compile-then-run pair on this route.
- Route order (JVM): direct → **jnijvm** → linker →
  termuxexec → proot (fallbacks still tried and journalled).
  The probe's cached mode is generation-stamped, so a mode
  cached under the old route set — one presided over the
  v15.3.4 failure — re-probes once under the new order.
- **Host simulation** (the freeze gate): the same C source,
  host-compiled, runs the entire warm-build pipeline with
  the launcher as the only "java" — probe, javac, D8, the
  AddDex pair, apksigner sign + verify — producing a signed,
  verified sample APK: **21/21**. Its stated limit: the host
  JDK is glibc OpenJDK 17 standing in for the Termux Bionic
  build of the same line; the on-device dlopen leg is G-1.
- **The W^X exec census** (Vc72EbFixture §4, a freeze gate):
  every file the warm build executes, where it lives, and
  why executing it there is lawful — no stage claims a
  direct execve of an app-data file. Distinct from the
  load-closure censuses (Track 2c), by name and by purpose.
- **Named residue:** the Gradle engine's launch translates,
  but Gradle forks its build JVM through the JDK's spawn
  helper — an app-data execve the same policy refuses — so
  Gradle-engine builds still fail honestly at that layer
  until a later build answers it. The pipeline engine (the
  warm build's engine) has no such spawn. APK growth for the
  whole build: +12,365 B over v15.3.4.

## Track 2 — vc69 Goldfish panel fold-in (PWF 10/10)

The synthesis landed mid-build; the fold-in was chartered by
follow-up. Item by item:

- **(a) Credential-entry contradiction (panel item 3) —
  LANDED.** The code already implements the owner's
  2026-11-15 law in scoped form: plain setText refuses
  password/verification/payment fields; the scoped door
  (NovaBridge.typeTextCredential → setTextScoped) enters
  them herself when the value's scope is his job envelope,
  his vault, or his own chat. phone-core Area 3 already
  stated the law's side; the vc69-rewritten contract named
  only the refusal half. The contract now states the scope
  rule (current-state paragraph + both worked examples),
  naming the distinction the panel found missing. Gated:
  the blanket phrases are banned strings in the stale-text
  census, and its check set 6 pins the reconciled wording
  and the contract/phone-core agreement — the refusal
  wording cannot return silently. (The frozen index.html
  carries the old wording as the byte-pinned migration
  page's record — allowlisted history, not a live text.)
- **(b) Feed in the shipped rulebook (panel item 4) —
  LANDED.** nova-systems.md's Tabs-and-memory rule listed
  "(Feed, Ideas, Goals, Library)"; it now reads "(Ideas,
  Goals, Library)". The self-bundle copy is generated from
  sources at build time — verified in the shipped APK: the
  old enumeration occurs **0 times in both shipped copies**.
  Gated: banned string + check set 7 pins the corrected
  line.
- **(c) Needed-census scope (panel item 6) — LANDED;
  the personas' divergence is resolved with evidence.**
  The gate proved lib/ only while reports worded it "any
  shipped .so". On the shipped vc69 file itself: the 53
  .so-named asset files carry **253 DT_NEEDED edges, all
  resolving** (codebase_details' count, reproduced); all 55
  asset ELFs carry **268 edges, all resolving**; the files
  structural named (aapt2, libc++_shared.so, libprotobuf.so)
  are Bionic builds — **no glibc soname exists anywhere in
  the asset payload**, so the unresolved-glibc claim is not
  reproducible from the file. The census is extended to the
  asset payload as its own named scope
  (**eb-asset-needed-census-check**, PASS on this file:
  55 ELFs, 268 edges), the lib/ census keeps its name and
  exact meaning, and P9's gate text now scopes both
  precisely. Claim and proof match; EB re-admission (G-1)
  may rely on either census by its named scope.
- **(d) EB carriage figure (panel item 7) — CORRECTED IN
  THE FENCE; the frozen vc69 report is not edited.** Its
  headline claimed 371,540,875 B; its own components
  (360,842,977 + 10,697,927) sum to **371,540,904 B** — the
  claim was 29 B low. "EB carriage" is now defined of
  record (fence): the bytes the APK carries for the
  emergency builder beyond the base app — the
  assets/emergency-build/ seed payload plus the lib/
  carriers — composed from named, individually verifiable
  components.
- **(e) Cold-start gate (panel item 5) — NAMED: G-12**
  (G-11 was already taken — AppFlow ordering, vc70
  register). See the gate register below. Open, unproven.
- **(f) G-9's vc69-era blocker (panel item 2, in part) —
  ANSWERED BY LATER BUILDS; nothing to fold.** The PC
  endpoint UNPLACED at vc69's freeze shipped in IDE FIX3;
  the phone half (D1/D2) in vc70; the ritual completed in
  FIX4. G-9 itself remains a device gate (live handshake).

## Track 3 — Residue

AD-16 and H-5 untouched (the owner's calls). F-2 untouched
(the chat-bar invariant outranks it). No layout, theme,
glass, tunnel, or link changes ride this build.

## Gate register (open device gates)

- **G-1 — EB warm build (the owner's A16): OPEN.** Failed
  on v15.3.3 (guest path) and v15.3.4 (W^X execve refusal).
  v15.3.5's JNI route is the next attempt. **Re-test steps:**
  1. Install Nova-v15.3.5.apk over v15.3.4 (same signer —
     updates in place; the build re-probes its exec route
     once under the new order on first use).
  2. Open Nova → Settings → Emergency builder.
  3. If the page asks to prepare the toolchain, tap Prepare
     and let it finish (the JDK is already downloaded; this
     build adds no new download for the builder).
  4. Tap **Build the sample app**.
  5. **PASS =** the Warm build and Sample app lines flip to
     "ready" and the page reports the sample built. Any
     failure: the page's one-line headline names the step
     and cause, and the details disclosure carries the
     launcher's own words — send a screenshot of both.
- **G-2 — Google sign-in end-to-end: OPEN** (unchanged).
- **G-9 — Tunnel handshake (FIX4 PC + this phone): OPEN**
  (unchanged; fully tooled since FIX4/vc70).
- **G-10 — Assistant-invocation check: OPEN** (unchanged).
- **G-11 — AppFlow ordering (AD-13): OPEN** (vc70 register).
- **G-12 — Cold start: NEW, OPEN, unproven** (vc69 panel
  item 5). Fresh install: first launch → live device read →
  automatic offline-model provisioning → first pairing;
  plus the upgrade migration v15.3.4 → v15.3.5 on the A16
  (this build's probe-cache generation change rides it).
  Nothing in this build claims either leg.
- Carried eyeball gates (unchanged): glass finish in both
  themes, sign-in gate theme, theme/System flip, weather
  smoke, live SSH (needs the PC sshd finish).

## Grudges

GRUDGES-VC72.md: P1–P9 carried, P3's device state updated to
the v15.3.4 verdict, P8's gate on the successor fixture,
P9's scope precision, **P10 added** — the W^X exec layer,
mapped to vc72-eb-check. All 10 CHECKED-PASS at freeze.
CHECKED-PASS means the past failure was checked against a
passing gate; it never claims the feature works on a
device. EB's device state remains DOWN until G-1 passes.
