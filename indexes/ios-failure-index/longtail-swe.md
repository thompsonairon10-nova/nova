# Longtail-SWE (Swift slice) — TAKE THE KNOW

**Link:** https://github.com/SWE-rebench/Longtail-SWE ·
dataset also on Hugging Face as nebius/Longtail-SWE ·
paper arXiv:2611.10304

**What it holds (verified):** a benchmark of 202 issue-resolution tasks from
129 repositories across 13 underrepresented languages, built with a
solver–judge–repairer pipeline that repairs defective tests and underspecified
descriptions instead of discarding scarce tasks. Per the paper's final
distribution table (A9): **Swift = 13 tasks from 8 repositories** (difficulty
labels: 1 easy, 2 medium, 10 hard — LLM annotations, not measurements). A
companion "easy" set adds 269 tasks across the same 13 languages.

**Pass evidence:** yes — gold-standard shape. Each task is solved only if
every FAIL_TO_PASS and PASS_TO_PASS test from the merged fixing PR passes;
F2P tests were identified by running the test patch at the base commit
(fail) and after the reference patch (pass), then re-validated end-to-end
in a clean per-task container.

**Why / how detail:** the HOW is the unchanged reference patch from the real
PR. The WHY is the original GitHub issue text, in some tasks extended by a
"contract addendum" the pipeline appended during repair — clearer than raw
issue text, but still a specification, not a root-cause analysis.

**The honest discount:** the benchmark is feature-heavy. Its own task-type
annotation counts 67.3% core feature development, 27.2% major bug fixes,
12.4% integration features across the 202. The Swift 13 inherit that mix —
expect only a handful of true failure records among them.

**Record shape / indexability:** one JSON file (`data/longtail_tasks.json`)
of SWE-bench-schema records (`instance_id`, `repo`, `base_commit`,
`language`, `license`, `pr_url`, `problem_statement`, `patch`, `test_patch`,
`FAIL_TO_PASS`, `PASS_TO_PASS`, `install_config`). Filter on
`language = swift` — 13 rows. The Swift repositories are SPM packages
(the repo's own changelog names a task from Cocoanetics' SwiftMCP) —
libraries and tools, not iOS apps.

**Size / format:** two JSON files (202 hard + 269 easy tasks) plus base
images and tooling; small.

**Licence / maintenance:** code MIT; original dataset contributions
CC BY 4.0; issue text, patches and tests remain under each source repo's
licence, recorded per task. Active — created 2026-10-14, at v1.2 with
robustness fixes to task test commands.

**Verdict: TAKE THE KNOW** — Nova's exact language in the gold-standard
record shape, execution-verified end to end; it is a mining source because
the Swift yield is 13 tasks, most of the parent set is feature work rather
than failures, and the tasks are library-side Swift, not iOS apps.
