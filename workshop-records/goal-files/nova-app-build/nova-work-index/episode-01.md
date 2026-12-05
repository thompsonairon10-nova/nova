# Episode 1 — The 4 legs that can never pass here (vc102, 2026-11-19)

**Symptom:** Four live-socket checks fail in every battery. In vc102's battery of record (6,118 PASS / 4 FAIL) all 4 FAILs are in `vc102-link-check` (18/22 in that suite) — live-socket legs: health probe, name resolution, WebSocket connect, hello frame.

**Cause:** The build machine's permission gate intercepts every network connection from a Java program and answers with a plain-text banner instead of the destination — the same root cause found on 2026-11-12, when Gradle downloads died with fake "SSL errors" and the SDK manager died in tunnelling; it was never an SSL problem.

**Fix / rule:** The checks stay red at the worst honest number, labelled NOT-RUN by environment; the server half was proven by a Python client instead (health 200; right key → connected + hello; wrong key → 403). The owner was offered "flip the gate and re-run" vs "deliver with the gap" and said "Send it" — the owner's named exception. If the gate setting ever flips, the 4 legs re-run on the frozen trees with no code change.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
