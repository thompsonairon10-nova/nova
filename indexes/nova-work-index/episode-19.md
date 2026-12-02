# Episode 19 — Batteries that lied because of where they stood (recurring)

**Symptom:** vc96's battery-1 (5,070 PASS / 11 FAIL) and earlier lanes read failures on green trees. The same family: vc128's Phase 2 runner carried seven suite lines belonging to a later build, and vc129's rebase copy silently excluding the `work/` folder cost a NO-FREEZE until the missing pins file was restored.

**Cause:** Fixtures resolve source paths from the folder the battery is launched in, and a wrong folder falls back to a stale build. vc128's extra lines were a copying artefact; vc129's copy had excluded `work/`.

**Fix / rule:** Batteries of record run from the tree root; an off-root run is recorded as an artefact, never as a product number. vc128's seven suite lines were removed with the reason recorded; vc129's missing pins file was restored byte-identical (MD5-verified) and the fixture re-ran 219/0.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
