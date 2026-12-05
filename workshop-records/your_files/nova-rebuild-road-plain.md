# Nova's Rebuild Road — in plain words

Written for Airon D Thompson (Harlem), 2026-11-24.
The full workshop report lives in the rebuild lane
(BUILD-REPORT.md). This is the same thing in plain words.

## What this is

A road that lets Nova prepare her own upgrades — build them,
test them, get them ready — while the signing of a real Nova
stays exactly where it has always been: with your key, in the
workshop, on your order.

She never holds a key. She never signs herself. The road
checks her work the way a careful shop checks a car before it
leaves: everything verified, every step written down, and the
final stamp only from the one stamp that counts.

## The road in five steps

1. **Nova prepares.** Inside her app, her rebuild door takes
   her upgrade candidate and its build record. If the record
   doesn't add up, she won't even send it.
2. **The Worker builds.** In the workshop, the worker compiles
   her candidate and runs all its checks. It hands over an
   UNSIGNED build. The worker cannot sign — there is no
   signing path inside it, on purpose.
3. **The Signing Service checks.** By itself, in order:
   the hashes match · the record is rebuilt from scratch and
   compared · the version code comes from its own registry
   (always higher than the last delivered Nova, and a code
   spent on a failed try is burned, never reused) · the
   build's checks must be green — a red build is refused ·
   your standing authorization is checked again, right
   before the signature · her fingerprint is checked before
   signing and again after.
4. **It signs.** With your key, in the workshop, only if every
   check passed. If the signed result's fingerprint isn't
   hers, the output is destroyed instead of delivered.
5. **The receipt is filed.** Every signing writes a receipt
   into a record that only ever grows. Nothing is erased from
   it. What was signed, when, and on what — it's all there to
   read back.

## The two keys

- **Your key (the lineage key).** The one original. It signs
  Nova and nothing else can. It lives in the workshop's build
  environment, never travels, never sits in her app or in the
  road, and is never handed to her. Its fingerprint is her
  identity — every real Nova ever delivered carries it.
- **The test key.** A throwaway, made in the workshop to prove
  the road. It signed a test package (a beside-her package,
  not Nova) and that is the most it can ever do. Anything it
  signs fails her update road, because its fingerprint is not
  hers.

New keys can be created anytime — that's a normal tool act.
But a new key is a stranger's signature. Your key cannot be
re-created; there is exactly one, and it is already where it
belongs.

## What "testing it for a while" means

Right now the road is built, proven, and OFF for real work:

- The production signing side is deliberately unconfigured.
  It cannot sign a real Nova today, no matter what asks it to.
- Everything proven so far ran on the test key, in a sandbox,
  on a test package.
- While it tests, you watch how she uses it: what she
  prepares, what the road refuses, what the receipts say.
  That is the observation stage, same as the rest of her —
  baby steps, your eyes on it, your reading final.

## What your sign-off does

Signing off "for real" is your act, in your words, when
you're ready — not a switch that flips itself. On your order:

- the workshop configures the signing side for real work,
- her submission token is issued,
- and her first real candidate walks the same checklist the
  test package walked. Same refusals, same receipts — now
  with your key at the end of it.

Your standing authorization is already written into the road
in your own words (your 2026-11-23 statement of the goal).
And your hand stays on it after sign-off: pause it, and
nothing signs until you resume it; revoke it, and it stays
off until a new authorization from you replaces it. If the
road ever sees a missing or wrong key, it locks itself down
and waits for you to clear it — it does not push through.

## What it can never do

- It cannot give Nova a key, or teach her to sign herself.
- It cannot sign a build whose checks failed.
- It cannot reuse a version code, or erase a receipt.
- It cannot sign while paused, revoked, or locked down.
- It cannot start itself. The first real signing waits for
  your order, every time you choose to give it.
