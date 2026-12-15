# Adaptive runtime recovery

The Android recovery tracker retains a failure streak when a new error
message arrives without a measured state change. A measured state change
can still establish progress. The existing one-pivot budget remains in use.

The focused changed-error fixture passed when compiled against the local
host classes. The broader fixture had four failures in this setup. The
same four failures appeared with the original tracker and fixture. See
the Combine adaptive runtime record for the synchronized source and the
Powers engineering record for PC-side changes.

Run the canonical `LoopRecoveryFixture` with the Nova host toolchain
and recompile the Kotlin project before building an APK. Device behavior
and live connectivity remain untested. No signing, installation or
connection changes were made for this work.

To roll back, preserve local edits and revert the specific recovery
commit. Re-run the focused fixture and compile the source.

## Follow-up verification

The production Kotlin sources compiled with the current toolchain.
The refreshed host recovery fixture passed all 58 checks against the
freshly compiled classes. The previous test setup had stale compiled
classes and a source assertion referring to a retired symbol.

The follow-up fixes shell working-directory path duplication and treats
a killed shell as a wall without advancing the failure streak. The
fixture now checks the current round-cap call site. The live device
and APK remain untested.

## Context compressor and reusable skill

Powers compacts older tool receipts before context fitting while keeping
recent output and the original conversation intact. The Nova skill
`adaptive-runtime-memory` and the Powers skill of the same name describe
relevant memory retrieval, bounded recovery and verified experience records.
Private memory records and credentials are excluded from the source sync.

## vc315 signed build

The vc315 APK was built from the phone source and signed through the Powers
workshop signing configuration using the existing lineage identity. Android
signature verification passed for v2 and v3. The signer matches the saved
installed-218.apk reference. The actual phone installation was not inspected
or changed. The APK was delivered separately and is not stored in Git.

SHA-256: `7f0feb1055588c92bb0d5e3dec48989d87fd614782577d4599417f2d3d3123a4`

Signing requires the matching lineage keystore and a securely configured
password on the workshop computer. Keep both outside the repositories.
