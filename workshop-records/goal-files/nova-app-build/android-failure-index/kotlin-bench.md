# Kotlin-bench (Firebender)

**Link:** https://github.com/firebenders/Kotlin-bench · Dataset: Hugging Face `firebenders/Kotlin-bench`

## What it holds

100 real-world Kotlin and Android software engineering tasks collected from GitHub
repositories — per the repo README, "the first benchmark that evaluates LLMs and AI
agents on 100 real-world Kotlin and Android software engineering tasks." A SWE-bench
spinoff built by the Firebender team: given a codebase and an issue, produce a patch
that resolves it. Two oracle-retrieval variants of the dataset are also published
(full-file-rewrite and patch-diff flavours).

## Pass evidence

Strong — SWE-bench protocol: each task's correctness is decided by running the repo's
tests in isolated Docker environments, with fail-to-pass / pass-to-pass test sets per
instance (the standard SWE-bench instance fields ride along in the Hugging Face
dataset).

## Why / how detail

Why: the real GitHub issue description per task. How: the gold (developer) patch per
task. No root-cause prose beyond the issue text.

## Record shape / indexability

Per-instance records, SWE-bench format, downloadable as a Hugging Face dataset — the
most index-friendly shape on this list after GitBug-Java: one row per task with
instance ID, repo, issue, patch, test patch, and test lists.

## Size / format / licence / maintenance

100 instances — small. MIT licence (repo). Repo created 2025-03-19, actively
maintained: evaluation-result JSONs in the repo run through January 2026, 298 commits,
132 stars. The repo is marked as a fork (of the SWE-bench harness lineage).

## Verdict

**TAKE THE KNOW** — Nova's exact language and platform in the gold-standard record
shape, but only 100 tasks and in benchmark form, so entries still need extraction and
rewriting before they belong in her database.
