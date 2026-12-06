# BUILD REPORT — vc80 / Nova v15.4.3 (SETTINGS & SETUP)

**Status: NOT FROZEN — compile HELD by owner order.**
Owner order 2026-11-18 10:56 EST: heavy compiles run one at a
time in version order; vc80 is queue #5 (after vc76–vc79). The
parent sends a one-word GO; until then no compile runs in this
lane. Everything short of the compile is done and verified.
Fence of record: ~/workspace/nova-vc80/FENCE-RECORD-VC80.md
(§2 census, §3 build state, §4 gate corrections, §8 open items).

## What this build is

On the frozen vc73 base (v15.3.6), the Settings & Setup slice
of the owner's 2026-11-18 08:27 EST order:

- **Settings back in full** — an index of categories, each its
  own page, back returns to the index: Permissions (detailed
  ask/always-ask management over the gate's caps), Wallet
  (Stripe, Link, Shop Pay — all three named), Secure
  credentials (vault-backed website logins, passwords
  encrypted, masked, fail-closed), Notifications (the allow
  switch + the whole-app enforcement of "her notifications
  show ONLY when he is NOT in the app"), Appearance (Light and
  Dark ONLY — no System — per the standard look of record,
  deep teal #0B6E63, the pale tab glow same in both themes),
  API keys & provider choice (Gemini, OpenRouter, OpenAI,
  Muse AI/Anthropic, Local + provider picker; OpenAI and
  Anthropic are first-class brains in this build), Email
  (AgentMail connect door ONLY — tap, key in securely, live
  verification against api.agentmail.to, connected only when
  the response names his inbox).
- **Easy connect everywhere** — tap → the service's own
  sign-in → token into her secure store, never his password;
  where a service offers no token door today (the three
  wallets), the machinery is wired and the working door is
  secure key entry, said plainly on the page.
- **First-run law** — on first run she drives the whole setup
  herself (provider → AgentMail → notifications → appearance)
  from a resumable state machine; only holder-only consents a
  service itself demands are his.
- **Pasted-secrets law** — a secret pasted in chat is burned
  (never used, never stored, transcript keeps only the
  redacted scan, burn note tells him to rotate it) and a
  secure tab rises in the chat for the replacement entry.
  Applies at /key, Secure credentials, and the provider doors.

## State of the work (finisher-verified 2026-11-18)

- Six track landings + coordinator merges censused file-by-
  file against the charter — every seam present (fence §2,
  with line anchors). One landing gap found and closed:
  GRUDGES-VC73.md missing from the lane root (the battery's
  grudge gate reads it there) — the vc73 original linked in.
- Frozen base integrity: vc73 originals byte-identical after
  all work (spot hashes in fence preamble).
- Compile: kotlinc (337 classes) + javac (77 classes) + aapt2
  + R classes all pass. d8 is the contention casualty of the
  day: killed three times (coordinator + two finisher runs,
  exit 137 / OOM) with five+ lanes compiling at once. The
  finisher's split-pass resume (same input set, three passes
  at a 1G heap cap) completed pass 1 — classes.dex
  2,219,036 B — before the owner's stop order landed
  mid-pass-2. Intermediates are intact; snapshot
  step-finisher-hold-queue5-20261118-155807 holds the exact
  resume state; workers/resume-build.sh is the resume script.

## Finish runbook (on the parent's GO)

1. `bash ~/workspace/nova-vc80/workers/resume-build.sh`
   (d8 passes 2–3 → package → zipalign → sign → build.sh's
   built-in post-build gates). If the split-pass output ever
   misbehaves, fall back to a clean `bash build.sh` — the
   tree is untouched by the resume (build-out only).
2. `bash tests/run-fixtures-parity.sh` — full battery incl.
   vc80-settings-check + the grudge gate. Worst honest
   number stands; any red fixed at root or no freeze.
3. Verify from the binary: badging vc=80 / vn=15.4.3 /
   minSdk 26 / targetSdk 35, signer 0c18ffe6…e60e6; stage
   ~/workspace/Nova-v15.4.3.apk (size/MD5/SHA-256).
4. Complete fence §5/§6 + this report's status line; final
   freeze snapshot. Parent uploads (standing full approval).

## Not proven / owed

Device proofs (his handset, one plain sentence): Settings
navigation, Light theme applying, secret-burn + tab on a real
paste, first-run walk on a fresh install, in-app AgentMail
verify with the real key. Wallet sign-in completion waits on
service-side app registration (named in the fence, not
smoothed). OpenAI/Anthropic legs unproven against live APIs.
