# Security Failure Index — 10 GitHub sources of real vulnerabilities & security bugs, with fixes

## How an agent uses this

Scan this file — one line per source. Each line gives the source's verified headline count, what kind of evidence it carries, and its verdict. Open only the one entry file you need; each entry states what the source holds (counts verified from the repo or its paper), its pass evidence, its WHY detail, its HOW detail, its record shape, size/format, licence and maintenance. Nothing was downloaded from any candidate for this index — metadata and READMEs only, and no exploit code, PoCs or vulnerable binaries were fetched (ARVO's and PatchEval's triggering inputs stay inside their own repos/images, unopened).

The bar every source was held to: (1) pass evidence — a test or check that fails on the vulnerable version and passes on the fixed one, or an equivalently verified fix; (2) WHY — the weakness class/cause, as CWE labels or prose; (3) HOW — the actual fix (patch/commit/fixed version); (4) per-record entries an index can point at.

## The 10

- Vul4J — 79 reproducible Java vulnerabilities, each with the human patch and a Proof-of-Vulnerability test — USE IT → [vul4j.md](vul4j.md)
- PatchEval — 230 Docker-verified CVE cases in Go/JavaScript/Python whose harness re-checks exploitability after a patch — TAKE THE KNOW → [patcheval.md](patcheval.md)
- ARVO — 5,001 (now 6,100+) reproducible C/C++ memory vulnerabilities from OSS-Fuzz, each with triggering input and located developer patch — TAKE THE KNOW → [arvo.md](arvo.md)
- CVEfixes — 11,873 CVEs mapped to 12,107 fix commits across 272 CWEs and all languages, code before/after at method level — TAKE THE KNOW → [cvefixes.md](cvefixes.md)
- PrimeVul — 6,968 vulnerable C/C++ functions with human-accuracy labels, deduplicated and chronologically split, 140 CWEs — TAKE THE KNOW → [primevul.md](primevul.md)
- SAP Project KB — expert-curated statements mapping Java/Python vulnerabilities to their exact fix commits (2019 snapshot: 624 vulns, 1,282 commits) — TAKE THE KNOW → [sap-project-kb.md](sap-project-kb.md)
- MegaVul — 17,975 vulnerable C/C++ functions (plus 2,433 Java) with before/after functions, line diffs and commit URLs — TAKE THE KNOW → [megavul.md](megavul.md)
- SVEN — 803 expert-verified vulnerable/fixed pairs (1,606 programs), 9 MITRE Top-25 CWEs, C and Python — TAKE THE KNOW → [sven.md](sven.md)
- DiverseVul — 18,945 vulnerable C/C++ functions across 150 CWEs from 7,514 fix commits — TAKE THE KNOW → [diversevul.md](diversevul.md)
- GitHub Advisory Database — ~37.5k reviewed advisory records (Nov 2026 snapshot) with prose, CWE ids and fixed-version strings, but no code, patch or test — REJECT → [github-advisory-database.md](github-advisory-database.md)

## Mine-first shortlist (for a security slice of her database)

1. **Vul4J** — mine it whole: 79 records, executable evidence, entry shape already matches.
2. **PatchEval** — modern (2015–2025) Go/JS/Python records with validation; grows her Python and JS/TS slices.
3. **ARVO** — the bulk memory-safety shelf: patch + crash class per record, reproduction as the built-in check.
4. **PrimeVul** — the clean C/C++ pool when label quality matters more than volume.
5. **SAP Project KB** — the curated CVE→fix-commit provenance layer (Java/Python) behind Vul4J.
6. **MegaVul** — the volume pool (C/C++ + Java) once the cleaner sets are exhausted.
7. **CVEfixes** — the widest net (all languages, 272 CWEs); mine selectively by CWE.
8. **SVEN** — 803 gold pairs: mine whole as calibration examples for entry quality.
9. **DiverseVul** — breadth last: mine only with a commit-level cross-check against CVEfixes/MegaVul.

(GitHub Advisory Database is not on the mining list — it is rejected as a source and kept only as a signpost.)

## Honest gaps

- **No bulk source carries executable pass evidence.** Tests/reproducers exist only at small scale (Vul4J 79, PatchEval 230 verified cases) or for C/C++ crash bugs (ARVO). Everything big is vulnerable/fixed function pairs whose "pass" is the fix commit itself.
- **Big-Vuln — kept out.** The 2020 classic (3,754 vulns, 348 projects) has documented extraction flaws — MegaVul's authors name incomplete and erroneously merged functions and missed commit messages — and a VEM '21 study found roughly four of five of its CVEs come from Chromium alone. It also has no single canonical GitHub repo (it circulates via Drive/Hugging Face mirrors), and it is functionally superseded: PrimeVul rebuilt on top of it and MegaVul replaced it.
- **CrossVul — kept out.** 13,738 vulnerable/patched file pairs across 40+ languages, but file-level granularity is noisy and later users found collection errors in it (files containing only "404: Not Found" placeholders). Its best material was already skimmed and hand-cleaned into SVEN.
- **CVE-Bench — would be REJECT.** 40 critical web CVEs packaged so agents can *exploit* them, reference exploits available on request, no fixes at all: it fails the HOW clause outright and sits outside defensive mining.
- **syzbot — no GitHub dataset face.** Fixed Linux-kernel bugs with reproducers and fix commits exist, but they live on the syzkaller dashboard and mailing lists, not as a per-record GitHub dataset; the GitHub repo is the fuzzer, not the data.
- **Raw OSS-Fuzz / OSV records — feedstock, not a dataset.** ARVO's authors measured a 14.5% error rate across 10,440 OSS-Fuzz records in OSV (mislocated or missing fixes). ARVO is the minable form of that feed.
- **Devign and D2A — kept out.** Devign's function labels (4 projects) have disputed labelling methodology and no per-record CVE/CWE; D2A's labels come from a static analyzer's differential, not from verified fixes.
- **Exploit corpora (Exploit-DB and kin) — out of scope by design.** Exploits without fixes fail the HOW clause; per this index's safety rule they were not read beyond titles.
- **Juliet / SARD — synthetic.** Seeded test cases, not real failures; fine for calibrating scanners, not for a failure knowledge base.
- **Language skew.** Executable-evidence sets cover Java, Go, JavaScript, Python and C/C++. Nothing comparable exists for Kotlin/Android — her home slice — or for Rust; the security slice of her database will have to borrow patterns across languages.
- **WHY prose is thin almost everywhere.** CWE ids are labels, not causes. Real cause prose lives mainly in CVE descriptions (CVEfixes and PatchEval carry them per record) and in SAP KB's expert notes.
