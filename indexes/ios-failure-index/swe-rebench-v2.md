# SWE-rebench V2 (Swift slice) — TAKE THE KNOW

**Link:** dataset https://huggingface.co/datasets/nebius/SWE-rebench-V2 ·
builder/tools https://github.com/SWE-rebench/SWE-rebench-V2 ·
paper arXiv:2602.23866 (ICML 2026, PMLR 306)

**What it holds (verified):** 32,079 executable tasks mined from real GitHub
pull requests across 20 languages and 3,617 repositories, each with a
pre-built Docker image; plus a further 120,000+ PR-derived tasks with
fail-to-pass tests and generated statements. A re-verified successor,
SWE-rebench V2.1 (21,272 tasks), is linked from the repo README. Swift is one
of the 20 languages (listed in the paper and the dataset's `language` field).

**The Swift count could not be verified — stated plainly:** neither the
GitHub repo nor the Hugging Face dataset card publishes a per-language
breakdown. The only per-language evidence in print is the funnel comparison
in the Longtail-SWE paper (Table A6): run through strict execution
validation on a shared 13-language candidate pool, SWE-rebench V2's pipeline
passed just **9 Swift tasks** (against 54 for Longtail's own wider funnel).
Treat the Swift slice as real but thin, and enumerate it from the dataset
before promising any number.

**Pass evidence:** yes — the strongest on this shelf. Every record carries
`FAIL_TO_PASS` and `PASS_TO_PASS` test lists, a `test_patch`, and an
executable container; tasks were filtered by actually running the tests on
the buggy and fixed states, then screened by an LLM-judge ensemble validated
against human-verified SWE-bench annotations.

**Why / how detail:** the HOW is complete — each record carries the gold
`patch` (the real merged fix). The WHY is the issue/PR text (`problem_statement`,
`pr_description`); there is no per-bug root-cause writing. Instance metadata
flags confounders (overly restrictive tests, underspecified descriptions)
and an LLM difficulty label.

**Record shape / indexability:** one row per task in SWE-bench schema
(`instance_id`, `repo`, `base_commit`, `language`, `license`, `patch`,
`test_patch`, `FAIL_TO_PASS`, `PASS_TO_PASS`, `install_config`, `meta`).
The index slice is a single filter: `language = swift`. Records are
Swift Package Manager / Linux Swift repositories — libraries and tools,
**not iOS apps** (the pipeline verifies in Linux containers, which native
iOS cannot do).

**Size / format:** 32,079 rows total (Parquet on Hugging Face); the Swift
slice is an uncounted subset. Builder repo is small (prompts + scripts).

**Licence / maintenance:** dataset CC-BY-4.0 with a per-instance `license`
field carrying each source repo's own licence; builder repo MIT. Active —
repo created 2026-02-24, V2.1 already supersedes parts of V2.

**Verdict: TAKE THE KNOW** — the only source of executable, fail-to-pass
verified Swift failure records at any scale, with the real fix in every
record; it is a mining source because the Swift slice is uncounted, thin,
and library-side Swift that must be filtered out of a 32k-row multilingual
set and rewritten — nothing here is an iOS app.
