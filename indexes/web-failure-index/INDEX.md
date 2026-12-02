# Web Failure Index — 10 sources of real web-development coding/debugging failures

**Scope:** web development — JavaScript/TypeScript, Node.js, front-end frameworks
and browser-facing code, web back-ends and APIs, web tooling and the npm ecosystem.
Already on the owner's shelf and **not** re-counted here: BugsInPy, Defects4J,
SWE-bench/Verified, CodeNet, the phone-side set (android-failure-index/), and the
general CS set (cs-failure-index/ — the general multi-language Java sets live there;
where a multi-language set has a genuine web slice, the entry below covers **the
slice** and says so).

## How an agent uses this

Scan this file first. Each line below is one source: what it holds, its verdict, and
the file to open. Open **only** the entry file for the source you need — each entry
carries the full verified detail (counts grounded in the repo/paper itself, pass
evidence, why/how detail, record shape, size, licence, maintenance). Do not load all
ten entries to answer one question.

Verdicts: **USE IT** = drops into an index as-is or nearly · **TAKE THE KNOW** = a
mining source, valuable after extraction/rewriting · **REJECT** = fails the bar (no
pass evidence, no why, or no how), with the grounded reason kept on record so nobody
re-hunts it.

The bar every source was measured against: real failures with (1) pass evidence — a
test that fails on the buggy version and passes on the fixed one, or an equivalently
verified fix; (2) WHY detail — the cause, in words or in a labelled record; (3) HOW
detail — the actual fix (patch/diff/commit/fixed version); (4) per-bug records an
index can point at.

**Plain statement up front: no web source earned USE IT.** The strongest source
(BugsJS) is held at TAKE THE KNOW by its 2019-era Docker packaging — the same reason
BugsInPy, its exact Python twin, sits at TAKE THE KNOW on the owner's shelf.

## The 10

- **BugsJS** — 453 real, manually validated JavaScript bugs from 10 Node.js server-side projects (ESLint 333, Express 27, Mongoose 29, Karma 22, Hexo 12, Hessian.js 9, node-redis 7, Pencilblue 7, Bower 3, Shield 4; 444k LOC), each with its full bug report, the Mocha tests that expose it, and the developer patch — **TAKE THE KNOW** → [bugsjs.md](bugsjs.md)
- **Multi-SWE-bench (JavaScript/TypeScript slice)** — 580 web instances of the 1,632-instance multi-language benchmark (JavaScript 356, TypeScript 224), real GitHub issues in axios, express, svelte, vuejs/core, mui/material-ui, darkreader and more, each with the issue text, the fix patch and a FAIL_TO_PASS-validated test patch — **TAKE THE KNOW** → [multi-swe-bench-js-ts.md](multi-swe-bench-js-ts.md)
- **SWE-bench Multilingual (JavaScript/TypeScript slice)** — 43 web tasks of the 300-task multilingual set (JavaScript 26 across 3 repos, TypeScript 17 across 4), from preact, axios, babel, vuejs/core, docusaurus, three.js, immutable-js and faker, each with FAIL_TO_PASS and PASS_TO_PASS test sets — **TAKE THE KNOW** → [swe-bench-multilingual-js-ts.md](swe-bench-multilingual-js-ts.md)
- **SecBench.js** — 600 publicly reported npm vulnerabilities in five classes (prototype pollution 192, path traversal 169, command injection 101, ReDoS 98 per the root README, arbitrary code injection 40), each shipped as an executable jest exploit with an oracle and both vulnerable and fixed package versions — **TAKE THE KNOW** → [secbench-js.md](secbench-js.md)
- **PatchEval (JavaScript slice)** — a slice of 1,000 real CVEs (2015–2025, 65 CWE types) across Go, JavaScript and Python, with 230 cases carrying Docker sandboxes, proof-of-concept security tests and functionality tests; per-CVE records carry the CVE description (why), the vulnerable function and the reference patch (how) — the repo does not publish the JavaScript-only count — **TAKE THE KNOW** → [patcheval-js.md](patcheval-js.md)
- **TSBugs** — 633 labelled TypeScript bugs from 16 TypeScript repositories, classified into 11 fault categories (Tooling/Config 27.8%, API Misuse 14.5%, Type Errors 12.4% the largest), each record a bug-fix commit linked to its pull-request/issue discussion — but no fail/pass test evidence ships — **TAKE THE KNOW** → [tsbugs.md](tsbugs.md)
- **CVEfixes (web/JavaScript slice)** — a slice of 11,873 CVEs with 12,107 fixing commits across 4,249 projects and 272 CWE types (v1.0.8, CVEs to 2024-07-23), with before/after code at commit, file and method level and the CVE/CWE text as the why — no tests ship, and the JavaScript slice's size is not published in the repo — **TAKE THE KNOW** → [cvefixes-web.md](cvefixes-web.md)
- **GitBug-Actions** — a mining **tool**, not a dataset: it builds reproducible bug-fix benchmarks out of GitHub Actions runs, but its only published proof-of-concept benchmark is 21 Go bug-fixes from 13 repositories and no JavaScript/web corpus from it exists — **REJECT** → [gitbug-actions.md](gitbug-actions.md)
- **FixJS** — 300k+ function-level before/after samples distilled from 2,129,715 mined JavaScript bug-fixing commits, with the why only in commit messages and **no tests and no pass evidence at all** — **REJECT** → [fixjs.md](fixjs.md)
- **IDoFT** — the standard flaky-test corpus, but its own repository holds Java (Maven/Gradle) and Python records only: **zero JavaScript coverage**, so it cannot be a web source at all — **REJECT** → [idoft.md](idoft.md)

## Mine first (ranked shortlist — growing her js-ts-node slice, 44 entries today)

1. **BugsJS** — the Node mine, and the richest per-bug records on this shelf: full
   bug report (why) + exposing Mocha tests (pass evidence) + developer patch (how)
   per bug. ESLint alone contributes 333 of the 453 — lint/tooling failures her
   js-ts-node slice barely has. Mine this first.
2. **Multi-SWE-bench JS/TS slice** — the modern-framework mine: 580 validated
   fail-to-pass instances from the repos web developers actually break (Vue core,
   Material UI, Svelte, axios, express, darkreader). Grows both the framework and
   the library corners of the slice.
3. **SWE-bench Multilingual JS/TS slice** — only 43 tasks, but gold-standard
   validation (FAIL_TO_PASS + PASS_TO_PASS) and front-end weight (preact, vuejs/core,
   three.js, docusaurus) that BugsJS's server-side set lacks.
4. **SecBench.js** — the web-security mine: 600 npm vulnerabilities with executable
   exploits as oracles. Her slice has almost no security failures; this is the only
   source that fills that corner with pass evidence.
5. **TSBugs** — the TypeScript taxonomy mine: mine it for its 11 fault categories as
   cause labels for her TS entries, and for the commit-linked cases whose linked
   discussions supply the why. Weakest pass evidence of the five — mine it fifth,
   for labels and cases, not for test pairs.
6. **PatchEval (JS slice)** — CVE patching with Docker-verified proof-of-concept
   tests; the JavaScript share is unpublished, so mining starts with a filter over
   its `programming_language` field.
7. **CVEfixes (web slice)** — the biggest CVE mine and the last: why/how pairs at
   scale, but no tests, so entries mined here carry no pass evidence of their own.

## Honest gaps

- **No USE IT on this shelf.** Nothing in web reaches the drop-in shape QuixBugs
  reached for CS. BugsJS comes closest and is stopped by packaging (2019 Docker
  framework, per-project CSV/protobuf data files), not by record quality.
- **Browser-engine bug sets are tracker-bound.** V8, SpiderMonkey and
  JavaScriptCore failures live one-by-one in the Chromium issue tracker, Bugzilla
  and WebKit's tracker — no per-bug, test-paired GitHub dataset was found. The one
  packaged form (SEC-bench Pro's V8 slice) is browser-engine internals for security
  agents, not web-development failures, and its counts could not be settled from
  the repo in this hunt; it is named here so nobody re-hunts it as a web source.
- **CSS/layout bug sets do not exist as datasets.** No corpus of real CSS, layout
  or rendering failures with fixes and tests was found on GitHub at any size.
  Visual-regression tooling exists; failure records do not.
- **Web flaky-test corpora do not exist.** IDoFT, the field's standard corpus, is
  Java + Python only (see its entry). Flakiness in JS/TS projects is discussed in
  issue trackers but packaged nowhere with fixes.
- **No tsc / TypeScript-compiler bug corpus.** TypeScript compiler failures live in
  the microsoft/TypeScript issue tracker, one issue at a time. TSBugs covers
  TypeScript *code* bugs (including a Tooling/Config category), not compiler bugs.
- **Near-misses examined and kept out of the ten:** DesignBench (900 webpage
  samples for generation/edit/repair tasks — benchmark tasks, not real per-bug
  fail/pass records); VueBench (17 hand-authored Vue 3 tasks with hidden tests —
  authored, not mined from real failures); SWE-PolyBench (AWS multi-language set
  including JS/TS — its per-language counts could not be verified from the repo in
  this hunt); CVE-Bench (40 critical web-application CVEs in Docker — an
  *exploitation* benchmark: the pass evidence is a successful exploit, and no fixes
  ship, so it fails the HOW clause); GitBugs (150k bug *reports* including Firefox
  and VS Code — reports without fixes or tests); SWE-Lancer (1,400+ JS/TS freelance
  tasks priced by payout — work orders, not failure records). DeepBugs' manufactured
  JavaScript faults were already killed in the CS index and are not re-hunted here.
- **Counts that could not be verified from the repo itself:** PatchEval's
  JavaScript-only count (the repo publishes 1,000 total across three languages and
  a 230-case verified subset; records carry a language field but no published
  per-language tally); CVEfixes' JavaScript slice size (requires querying the
  Zenodo SQL dump; the repo publishes only the 11,873-CVE total); SecBench.js's
  ReDoS count disagrees with itself — 98 in the root README's class table, 93 with
  proof-of-concept in the redos/ README — both numbers are stated in its entry
  rather than smoothed over.
