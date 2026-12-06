# Episode 11 — The source zip packed too heavy (2026-11-20 late)

**Symptom:** The first full-source zip (825 MB) would not download for the owner.

**Cause:** A 402 MB parity-dev APK from the tree's build folder had been packed inside it.

**Fix / rule:** Re-sent lean — 432,490,802 B, 1,204 files, MD5 `9cd0bb32…` — with the UI design record folder added at the owner's ask. A scan of the zip found zero key-shaped strings.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
