# Nova Live — production integration blueprint
Target: existing com.nova.agent v15.5.119. This is a specification and integration handoff, not a compiled app or verified patch. The original source archive was not available. Preserve existing UI, pairing, package identity and signing process. Do not overwrite existing files blindly.

## Deployment order
1. Back up source, database and installed release. Inspect Gradle, manifest, existing chat, workshop, pairing and permission implementations. Map the proposed modules in RUNTIME.md to actual classes; reuse existing services.
2. Configure a private backend with TLS, per-device authentication, server-side provider credentials and quotas. Never ship provider or signing secrets in APK assets. Set model IDs to models actually enabled on your account.
3. Implement text streaming first, then WebRTC voice, then tool dispatch, then persistent jobs, then camera/screen and remote adapters. Keep existing text chat usable during failures.
4. Run the acceptance tests in ACCEPTANCE.md on the target phone and both remote OSes. Build using existing Gradle wrapper, run lint and tests, verify APK signing certificate matches installed release. Install only after owner authorization. Keep rollback source and data backups; Android may reject downgrades.

## Configuration
See config.example.json for proposed settings, not existing Nova configuration. Store device tokens in Android Keystore-backed storage; backend secrets in a secret manager. Existing Nova Powers pairing protocol must be inspected and retained. Do not generate replacement pairing automatically.

## Deliverable status
All files here are design and integration instructions. No source modification, provider connection, Android build, remote execution or device testing has occurred. No APK or signing keys are included.
