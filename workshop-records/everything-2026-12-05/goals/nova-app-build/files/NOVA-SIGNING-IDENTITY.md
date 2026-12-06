# Nova — Signing Identity Record

The public record of the key that signs every Nova build.
Kept for Airon Thompson, owner. Written 2026-11-20.

## The identity

- App: Nova — package `com.nova.agent`
- Signing certificate SHA-256 fingerprint:
  `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6`
- This fingerprint is verified from the shipped APK binary at every
  freeze and printed in every build's fence record. It has been the
  same across every delivered version.

## What this proves

Any APK carrying this certificate is a genuine Nova build from the
workshop. Any APK with a different certificate is not her update —
Android will refuse to install it over an existing Nova, and it can
never touch her data.

To check any Nova file: read its signing certificate and compare the
SHA-256 fingerprint above. Match = genuine. Anything else = not her.

## Custody

The public certificate above is inside every APK — it is public by
design and safe to hold, share, and record.

The private key that produces these signatures is held only in the
build environment. It is never written into source trees, documents,
archives, or chat, and it is never transferred. This is permanent by
design: an Android app's signer can never be changed or rotated for
installed copies, so the private key's custody is the app's identity
itself. If it were ever copied out, that protection could not be
restored.

## What the owner holds

- Every delivered build, signed with this key, verified before upload.
- The complete source code of every build (delivered as archives).
- This record: the fingerprint and the verification trail.

## What stays in the workshop

- The private signing key. It signs builds on the owner's order and
  does not leave.
