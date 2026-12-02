# BugsJS

**Link:** https://github.com/BugsJS/bug-dataset · Site/paper: "BugsJS: A Benchmark
of JavaScript Bugs", ICST 2019 (Gyimesi et al.); expanded journal version "BugsJS: a
benchmark and taxonomy of JavaScript bugs", STVR 2020, DOI 10.1002/stvr.1751 ·
https://bugsjs.github.io/

## What it holds

**453 real, manually validated JavaScript bugs from 10 popular Node.js server-side
projects, 444k lines of code in total** (paper, verified against the repo's own
project list). Per-project counts from the paper's subject table: ESLint 333,
Express 27, Mongoose 29, Karma 22, Hexo 12, Hessian.js 9, node-redis 7, Pencilblue
7, Shield 4, Bower 3. All ten projects use the Mocha test framework. Bugs were
mined from the projects' GitHub issue trackers (issues carrying a bug label) and
then manually and dynamically validated — candidates that could not be reproduced
with a failing test were dropped.

This is the JavaScript twin of BugsInPy: same construction, same record shape,
same verdict logic as the Python set already on the owner's shelf.

## Pass evidence

The strongest on this shelf. Every bug ships with the test cases that expose it:
the framework checks out three revisions per bug — **buggy** (the parent of the
fix commit), **fixed-only-test-change** (the fix commit's test changes applied to
the buggy revision, where the exposing tests fail), and **fixed** (the cleaned fix
plus the new tests, where they pass). The fail→pass transition is executable via
the framework's `test` / `per-test` commands inside its pre-built Docker
environment.

## Why / how detail

Why: each bug carries its **full textual bug report** from the project's issue
tracker, with metadata (the repo stores them as `[project]_issues.bin`, Protocol
Buffers format per `project.proto`). How: the developer's real fix — the framework
splits each fix commit into the test modifications and the production-code patch,
and the `checkout` command materialises either side. The journal version adds a
bug taxonomy over the 453.

## Record shape / indexability

One bug = one record, addressed by project + sequential bug id, with
pre-calculated per-bug test information in `[project]_bugs.csv` and the test
runner commands in `[project]_commands.csv` (both verified in the repo's README).
An index entry needs nothing invented: project, bug id, report text, exposing
tests, fix patch.

## Size / format

Small framework repo (data files + Python utility framework, CLI:
info/checkout/test/per-test). Subject projects live as git forks under the BugsJS
organisation with full history. One size warning from the repo README itself: the
ESLint per-test coverage data (3 GB) is stored off-repo.

## Licence / maintenance

MIT (repo LICENSE, verified). Repo created 2018-10-15, 17 commits — a finished,
frozen 2019-era benchmark; it does not grow. The Docker-era packaging is the
friction: records are complete, but extraction means driving its framework or
reading its CSV/protobuf files, not copying plain per-bug folders.

## Verdict

**TAKE THE KNOW** — 453 real Node.js bugs with the full bar met per bug (report =
why, exposing Mocha tests = pass evidence, developer patch = how), the richest
records in this index and the first mine for her js-ts-node slice; held back from
USE IT only by its frozen 2019 Docker/CSV/protobuf packaging — the same reason its
Python twin BugsInPy sits at TAKE THE KNOW.
