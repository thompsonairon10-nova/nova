# PC IDE — the FIX line and the whole-app deliveries (2026-11-17 → 2026-11-19)

**What:** Her desktop IDE app for the owner's PC, delivered as a whole app each time (never patches).

**Attempts:**
- Base freeze (2026-11-17): 300 checks / 0 failures, delivered — with a headline blocker named in its own record: the tree installer's parameter binding was broken.
- FIX1–FIX3 (2026-11-17): delivered; review panels returned all-ten findings with zero blockers in the packages themselves; FIX3 left a named residual (an old terminal library pin) that became a blocker on the PC.
- FIX4: installed on his PC, then stopped during dependency setup (a file-lock error, EPERM). FIX5 (v1.0.5) was delivered as the answer but was never the install of record.
- FIX6 (v1.0.6): built + frozen, HELD, never delivered.
- FIX7 (v1.0.7): delivered, superseded before ever being installed.
- FIX8 (v1.0.8): delivered 2026-11-17 — the install of record for his PC.
- FIX9: built, NOT frozen; its longest check was killed three times by the environment; the build line then closed on the workshop side.
- Whole app (2026-11-19): the vc105 steps-form build delivered as the complete PC app, 950,339 B.

**Outcome:** FIX8 (v1.0.8) is the install of record for his PC. Standing blocker of record (B-APP-1): the PC app is version 0.1.0-s1 in its whole-app delivery of 2026-11-19, not the FIX9 line.

**Named exceptions / residuals:** FIX3 left a named residual (an old terminal library pin) that became a blocker on the PC; standing blocker B-APP-1 as above.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
