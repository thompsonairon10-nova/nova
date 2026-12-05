# Multi-SWE-bench — JavaScript/TypeScript slice

**Link:** https://github.com/multi-swe-bench/multi-swe-bench · Paper: "Multi-SWE-bench:
A Multilingual Benchmark for Issue Resolving", 2025

## What it holds

The entry covers **the JavaScript + TypeScript slice only**: **580 instances** of
the benchmark's 1,632 total across 7 languages. The per-language counts are the
paper's Table 2 difficulty distribution summed (Easy+Medium+Hard): **JavaScript
356** (10/105/241), **TypeScript 224** (72/88/64); the seven language sums
reproduce the published 1,632 total exactly. (The paper's Table 2 also prints a
500-instance Python block that belongs to the companion RL corpus, not to this
benchmark — it is not counted here.)

JavaScript repos include axios, express and svelte; TypeScript repos include
vuejs/core, mui/material-ui and darkreader. These are real GitHub issues from
actively maintained web projects, filtered and expert-annotated.

## Pass evidence

SWE-bench-grade: every instance was validated by executing its tests — the
instance ships a test patch whose **FAIL_TO_PASS** tests fail on the pre-fix code
and pass after the reference fix, alongside PASS_TO_PASS tests that must keep
passing. Instances that could not be validated this way were excluded.

## Why / how detail

Why: the real GitHub **issue text** for each instance — the symptom as a user or
maintainer reported it. How: the **fix patch** (the human pull request's non-test
changes) ships separately from the **test patch**, so the why and the how are
cleanly separable per record.

## Record shape / indexability

One JSON-style instance per issue: repo, issue text, fix patch, test patch,
FAIL_TO_PASS / PASS_TO_PASS lists. Directly indexable; the web slice is a
language-field filter away from the full release.

## Size / format

Dataset release alongside the repo (Hugging Face distribution); instance records
are text — the heavy part is the per-instance Docker evaluation environments,
which an index miner does not need to pull.

## Licence / maintenance

Apache-2.0 (repo, verified). 2025 benchmark, actively maintained at the time of
this hunt; the dataset is a fixed release even as the repo moves.

## Verdict

**TAKE THE KNOW** — the modern-framework mine: 580 validated fail-to-pass web
instances from Vue, Material UI, Svelte, axios and express, each with issue text
(why) and the human fix patch (how); a mining source rather than a drop-in
because records are benchmark instances that must be rewritten into her entry
shape, and the slice must first be cut out of the 7-language release.
