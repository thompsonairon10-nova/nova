# Episode 18 — Files that vanished (recurring)

**Symptom:** Three large files vanished in vc124's rebuild window (the payload re-verified 152/152 against its pre-loss manifest); vc127's merged payload was lost before its close-out and reassembled from recorded sources with content proofs; the delivered v15.5.24 APK itself is gone from disk and from the host (episode 3).

**Cause:** Unestablished in the records for each loss.

**Fix / rule:** Safeguard copies of every freeze proof and baked binary are kept in the build's own folder, and hashes are re-verified at the moment of delivery, not at the moment of freeze — a lesson first recorded on the v11.1 night, when a file was sent and superseded minutes later by a different "final" file of the same size.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
