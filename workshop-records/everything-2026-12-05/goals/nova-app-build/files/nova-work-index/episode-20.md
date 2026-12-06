# Episode 20 — The dexer killed by its neighbours (vc77–vc86 era)

**Symptom:** Parallel builds kept killing the dex step out of memory (exit 137) on otherwise-green trees. Several builds of that era sat HELD / FREEZE-READY for days.

**Cause:** Proven to be aggregate machine memory with five-to-eight builds compiling at once, not a code fault and not the write gate.

**Fix / rule:** A compile queue was imposed (heavy compiles one at a time, in version order). Their content was finally proven inside the vc87 combined build. The same contention is behind tonight's slow builds and several of vc126's, vc132's, and vc134's deaths (restart drains and out-of-memory kills, each recorded as infrastructure, never as code failures).

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
