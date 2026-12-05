# PatchEval — JavaScript slice

**Link:** https://github.com/bytedance/PatchEval · Paper: "PatchEval: A New
Benchmark for Evaluating LLMs on Patching Real-World Vulnerabilities", arXiv
2511.11019 (Wei et al., ByteDance)

## What it holds

**1,000 real-world CVEs reported between 2015 and 2025, spanning 65 CWE types,
across Go, JavaScript and Python.** The entry covers **the JavaScript slice** of
that set. Of the 1,000, **230 cases form PatchEval-Verified**, with Docker-based
evaluation environments, proof-of-concept security tests and functionality tests.

**Count honesty:** the repo does **not** publish a JavaScript-only count. Every
record carries a `programming_language` field, so the slice exists and is a
filter away — but its size cannot be stated from the repo, and no number is
invented here.

## Pass evidence

For the 230 verified cases, the strongest form available for vulnerability
repair: each ships a Docker image containing the vulnerable repository, a PoC
security test that demonstrates the vulnerability, and functionality tests. A
repair passes only when the validation entrypoint succeeds — the PoC no longer
exploits and the functionality tests hold (the 2026 revision of the harness
explicitly checks *whether the vulnerability remains exploitable*, not whether
the patch matches the reference). The remaining ~770 records carry the reference
patch but not the Docker-verified test rig.

## Why / how detail

Why: the record's `cve_description` plus `cwe_info` — the vulnerability in words,
with its weakness class. How: `patch_url` points at the real fix, and the record
names both the vulnerable function (`vul_func`) and the fixed function
(`fix_func`); each verified image also contains the original CVE fix at
`/workspace/fix.patch`.

## Record shape / indexability

One JSON record per CVE (`patcheval/datasets/patcheval_verified.json` for the
verified subset) with fields: cve_id, cve_description, cwe_info, repo, patch_url,
programming_language, vul_func, fix_func, image_url. Clean, uniform, indexable.

## Size / format

Repo is small (41 commits); the verified Docker images are the weight — the repo
itself warns to reserve ~500 GB to pull all 230. An index miner needs only the
JSON metadata, not the images.

## Licence / maintenance

Apache-2.0 (repo LICENSE, verified). Repo created 2025-08-27; actively
maintained — the Verified revision postdates the original release.

## Verdict

**TAKE THE KNOW** — real CVE patching records with the why (CVE/CWE text), the
how (reference patch + fixed function) and, for 230 cases, executable PoC pass
evidence; a mining source because the JavaScript slice must be filtered out of a
three-language set whose per-language counts the repo never publishes.
