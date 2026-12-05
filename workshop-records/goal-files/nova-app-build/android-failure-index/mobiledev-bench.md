# MobileDev-Bench

**Link:** https://mobiledev-bench.github.io/ (project page; paper: arXiv 2603.24946)

## What it holds

407 verified issue-resolution tasks from 19 production mobile applications — Android
Native (Java/Kotlin), React Native (TypeScript), and Flutter (Dart). (An earlier version
of the paper said 384 tasks / 18 apps; the current project page and paper say 407 / 19.)
Each task pairs a verified developer-reported issue with its merged pull request. Fixes
are heavy by library-benchmark standards: 12.9 files and 334.6 lines on average, and 41%
of instances require coordinated changes across multiple artifact types (source, build
configuration, resource/manifest files). Tasks are difficulty-stratified (easy/medium/
hard). The exact Android-only subset count is **not stated separately** by the project —
unverified.

## Pass evidence

Strong. Every task ships an executable test patch, and validation runs three
configurations — base commit, test patch only, full fix — capturing Fail-to-Pass,
None-to-Pass (tests that only compile once the fix introduces the symbols they
reference), Pass-to-Pass, and Pass-to-Fail transitions inside containerized mobile build
environments.

## Why / how detail

Why: the real GitHub issue text, human-verified. How: the actual merged fix patch per
task. No separate root-cause prose — the cause must be read out of issue + patch, which
is the standard mining rewrite.

## Record shape / indexability

Per-task records in SWE-bench shape (base commit, issue statement, fix patch, test
patch, container environment). One JSON-style record per task — an index can point at
task IDs directly. Not per-*bug* sliced: tasks are whole app issues, often multi-file,
so KB entries must be cut from them during mining.

## Size / format / licence / maintenance

Dataset + evaluation harness + containerized environments, released for download from
the project page. Licence not stated on the project page — check before reuse. Active:
2026 preprint, leaderboard live, models still being evaluated (frontier models resolve
only ~3–6% end-to-end, which is itself a difficulty signal).

## Verdict

**TAKE THE KNOW** — the only source of real Android-app issue→fix pairs with executable
fail-to-pass tests at scale; it is a mining source because its tasks are large multi-file
app fixes that must be sliced and rewritten into per-bug entries, not an index that drops
in as-is.
