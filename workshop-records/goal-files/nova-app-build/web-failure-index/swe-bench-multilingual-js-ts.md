# SWE-bench Multilingual — JavaScript/TypeScript slice

**Link:** https://github.com/SWE-bench/SWE-bench · Dataset: SWE-bench Multilingual
(Hugging Face dataset card), built on the SWE-bench harness

## What it holds

The entry covers **the JavaScript + TypeScript slice only**: **43 tasks** of the
300-task multilingual set (9 languages, 42 repositories per the paper text; the
dataset card says 41 — the card's own per-repo table is what the slice counts
below are summed from). **JavaScript 26 tasks across 3 repos, TypeScript 17
across 4.** Per repo: preact 17, axios 6, babel 5, vuejs/core 5, docusaurus 5,
three.js 3, immutable-js 2, faker 2.

Distinct from Multi-SWE-bench (a different team, a different corpus) — the two
slices overlap in spirit, not in records; both are shelved because their repo
coverage differs (this one is front-end heavy: preact, three.js, docusaurus).

## Pass evidence

Full SWE-bench validation: each task carries **FAIL_TO_PASS** tests (fail on the
buggy code, pass on the fixed) and **PASS_TO_PASS** tests (must not regress),
executed in a per-task environment before the task was admitted.

## Why / how detail

Why: the real GitHub issue text. How: the gold fix patch from the resolving pull
request, shipped separately from the test patch.

## Record shape / indexability

One record per task in the standard SWE-bench schema (repo, issue, gold patch,
test patch, FAIL_TO_PASS, PASS_TO_PASS). The most uniform record shape in this
index — nothing needs inventing to index it.

## Size / format

The slice is 43 records of text; the full 300-task dataset is a Hugging Face
download. Evaluation containers exist per task but are not needed for mining.

## Licence / maintenance

MIT (SWE-bench). The multilingual set is a fixed 2025 release from the SWE-bench
team; the harness is actively maintained.

## Verdict

**TAKE THE KNOW** — only 43 web tasks, but every one is gold-standard validated
with fail-to-pass and pass-to-pass evidence, and its front-end weight (preact,
vuejs/core, three.js) covers ground the server-side sources miss; a mining source
because 43 records still need rewriting into her entries, not a drop-in.
