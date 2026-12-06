# Episode 15 — The announcement that re-posted at every open (v11.4, 2026-11-11)

**Symptom:** The "New in v11.4" post re-appeared at EVERY app open. v11.4 was frozen, never sent; the owner chose HOLD.

**Cause:** A persisted flag has three homes — the store literal, the write path, and the restore list; the "announced" flag was written in two of its three homes and never restored — missing from the third, so every open looked like a first open.

**Fix / rule:** One-line fix; proven by a 1→1→1 restore round trip. The fix shipped as v11.4.1 (941/942 checks). The same audit family found the wipe annotation sitting on the wrong method (the v11.4.1 Blocker: "Forget everything" silently deleted only the main store) and a duplicate "Welcome back" caused by a staleness line posting after the greeting, defeating the dedupe.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
