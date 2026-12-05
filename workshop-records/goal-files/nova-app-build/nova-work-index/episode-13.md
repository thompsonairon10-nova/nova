# Episode 13 — Tabs that never render (v9, 2026-11-10)

**Symptom:** In v6–v8 the Feed, Ideas, Goals and Library pages never actually appeared.

**Cause:** A display rule hid every page except Chat, and the proof screenshots only covered Chat, so it shipped unnoticed three times. Found by a full click-through; fixed; 161 checks PASS.

**Fix / rule:** A proof set that covers only some screens proves only those screens — a proof set proves only the surfaces it shows.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
