# FIRMBENCH (FirmReBugger)

- **Link:** https://github.com/FirmReBugger/FirmReBugger (USENIX Security '26 artifact)
- **What it holds (verified):** A benchmark framework for fuzzers of *monolithic* firmware — the RTOS/bare-metal kind with no Linux userland. Its FIRMBENCH suite is **61 real-world monolithic firmware binaries** (plus FirmBenchX and FirmBenchDMA extensions) whose known bugs are encoded as "Ravens": C-based bug oracles (`bug_descriptor.c` per binary) that watch execution and report each bug as not-reached / reached / triggered / detected. Counts disagree between its own sources and are flagged, not smoothed: the USENIX artifact appendix says **280 documented bugs**; the paper's abstract says **313 bug oracles**.
- **Pass evidence:** The oracle is a detection check, not a fix check — it grades whether a fuzzer *finds* the bug in the buggy binary. There is no fixed binary and no patched version, so no record can pass after a fix.
- **WHY:** The strongest WHY among the rejects: each oracle is a hand-written C expression of the bug's condition at a named introspection point, built from the authors' roadblock analysis of real firmware. Per-bug cause detail genuinely exists — as detector code.
- **HOW:** Absent entirely. The set ships the buggy ELF binaries; no patches, no fixed builds, no fix commits.
- **Record shape / indexability:** One folder per binary containing the ELF and its `bug_descriptor.c`; bug ids are registered per binary. Indexable by binary + bug id, but every pointer lands on a binary and a detector, never on a fix.
- **Size / format:** Firmware ELF binaries plus framework code (Docker-based fuzzing/triaging service). This index recorded metadata only — no binary was downloaded.
- **Licence / maintenance:** No licence stated on the repo page as fetched. Created 2025-12-17, active around its USENIX '26 evaluation.
- **Verdict: REJECT** — real firmware bugs with unusually deep per-bug cause encoding, but it is a fuzzer scoreboard: no fix or fixed version exists anywhere in the set, so the HOW clause fails entirely.
