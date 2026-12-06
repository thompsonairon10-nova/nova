# BugsInPy — Everything On It

*Gathered firsthand 2026-11-21 from the repository (github.com/soarsmu/BugsInPy), its paper (Widyasari et al., FSE 2020), and the EMSE 2022 fault-localization study's dataset table. Prepared for Airon at his ask: "Give me everything on this now."*

## What it is

BugsInPy is a hand-curated database of **real bugs in real Python programs**, built to enable controlled testing and debugging studies. It is the Python counterpart of Defects4J (the Java benchmark), built by the same idea: instead of synthetic or contest bugs, every entry is a genuine bug that real users hit in a real project, recorded in that project's own version-control history.

- **493 real bugs** across **17 real-world Python projects**
- Every project has **more than 10,000 GitHub stars** and is published on PyPI
- Curated by hand — an estimated **831 man-hours** of curation work
- Published 2020 (FSE 2020), from the SoarsMu lab; the repository is public, still maintained (193 commits), with a framework of command-line tools and a Docker route

## The 17 projects

From the repository itself: **pandas, keras, scrapy, luigi, thefuck, matplotlib, ansible, fastapi, black, spaCy, sanic, httpie, cookiecutter, PySnooper, tornado, tqdm, youtube-dl.**

The spread is deliberate — machine learning (keras), scientific computing (pandas, matplotlib), web frameworks (fastapi, sanic, tornado), developer tools (black, thefuck, cookiecutter, PySnooper), automation and scraping (ansible, luigi, scrapy, youtube-dl), and utilities (httpie, tqdm, spaCy).

## Bug counts per project

From the EMSE 2022 study's table of the dataset (as of 19 June 2021):

| Project | Bugs |
|---|---|
| pandas | 169 |
| keras | 45 |
| scrapy | 40 |
| luigi | 33 |
| thefuck | 32 |
| matplotlib | 30 |
| ansible | 18 |
| fastapi | 16 |
| black | 15 |
| spaCy | 10 |
| sanic | 5 |
| httpie | 5 |
| cookiecutter | 4 |
| PySnooper | 3 |
| tornado, tqdm, youtube-dl | the remaining 68 across the three |

Total: **493**.

## What makes a bug qualify — the curation rules

A bug enters BugsInPy only if all of these hold:

1. **It is real** — taken from the project's actual commit history, not invented or mutated.
2. **It is reproducible** — at least one test in the project fails on the buggy version and passes on the fixed version. That test is recorded with the bug.
3. **It is isolated** — the fix commit changes only what the bug requires: no unrelated refactoring, no new features tangled into the same commit. (This is the expensive rule — it is most of the 831 man-hours.)

## What each bug carries

For every bug, the database records:

- The **buggy revision** and the **fixed revision** (git hashes in the project's own repository), reachable by a unique bug id per project
- The **fix itself** (the diff between those revisions)
- The **triggering test(s)** — the tests that expose the bug (fail before, pass after)
- Project metadata and a build abstraction, so the framework can check out, compile, and test any bug without the user knowing each project's build system

## The framework — how you use it

Setup: clone the repo and put `framework/bin` on the PATH, or use the provided Docker image. Commands:

| Command | What it does |
|---|---|
| `info` | Show information about a project or a specific bug |
| `checkout` | Check out the buggy or the fixed version of a project for a given bug id |
| `compile` | Compile the checked-out sources |
| `test` | Run the bug's relevant test, a single chosen test, or the project's whole suite |
| `coverage` | Run coverage analysis for the bug's tests |
| `mutation` | Run mutation analysis |
| `fuzz` | Generate test inputs for a specific bug |

Worked example from the README: `bugsinpy-checkout -p youtube-dl -v 0 -i 2 -w /temp/projects` checks out youtube-dl's bug #2 in its buggy version, ready to compile and test.

## How it compares to the other sources on the shelf

| Source | What it holds | Shape |
|---|---|---|
| **BugsInPy** | 493 real Python bugs, 17 projects | Buggy/fixed revisions + fix + triggering test, hand-verified reproducible and isolated |
| **Defects4J** | 835 real Java bugs, 17 projects | The same design, for Java — BugsInPy was explicitly inspired by it |
| **SWE-bench** | 2,294 real GitHub issues (500 in the expert-verified Verified cut) | Issue text + real fix patch + FAIL_TO_PASS / PASS_TO_PASS test lists; bigger, less hand-polished per bug |
| **CodeNet** | ~13.9M judged submissions | Attempt sequences — the same person's failed tries evolving into a pass; verdicts, not curated bugs |
| **RunBugRun** | 700k+ contest buggy/fixed pairs | REJECTED for Nova's database (2026-11-21): contest shape, multi-GB SQLite dump, no signature/cause structure |

BugsInPy is the smallest of the serious sources — and the most polished per bug. Quality over count is its whole design.

## What it means for Nova's database

Her coding & debugging database (built tonight as vc136: 233 authored entries — 50 of them Python) uses this entry shape: an error signature, the ranked likely causes, the checks that separate them, and the fix — each entry marked *reproduced* or *documented*.

BugsInPy cannot be dropped into her as-is:

- It is a **framework for running experiments on a computer** — checking out whole projects and running their test suites. Her phone box has Python, but not these projects' dependency stacks, and full project checkouts are not entry-shaped records she can grep.
- The value is **mined, not carried**: each of the 493 bugs can be read on this side (the failing test's error output = the signature; the fix diff = the cause and the fix) and rewritten into her entry shape, marked *documented* — or *reproduced* where the failing test was actually run during the mining.

Where it lands in the plan: BugsInPy is the mining source for growing the **Python** slice of her database — the same role Defects4J plays for Java and SWE-bench Verified for mixed real issues, with CodeNet supplying attempt-frequency evidence. The growth pass that would do this mining is offered and un-ordered; her shipped 233 entries stand on their own without it.

## Verdict

**TAKE THE KNOW** (given 2026-11-21, stands after the full read): the best Python mining source for her database's growth; not a drop-in, not phone-runnable, and not needed for her database to be what it already is.
