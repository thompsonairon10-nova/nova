# Episode 3 — The reference file that could not be brought back (vc128's freeze, 2026-11-20)

**Symptom:** vc128's freeze stopped at its first step — the delivered v15.5.24 file it needed as a reference existed nowhere (not on disk; the download host refuses guest access to contents).

**Cause:** Rebuilding it from its frozen tree matched size and stamp exactly but not the hash — the signed-APK pipeline is not byte-deterministic (zip-stage timestamps; an earlier build had shown the same "same size, new hash").

**Fix / rule:** Under a named, dated sign-off recorded in the build packet, the five affected suites were re-baselined against the rebuilt reference with contents-equivalence evidence (container/signature-level differences only), zero expectation edits, and a grep proof that no check anywhere pinned the old hash. All five passed (437 PASS / 0 FAIL).

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
