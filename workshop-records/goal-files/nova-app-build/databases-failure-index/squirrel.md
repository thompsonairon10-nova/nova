# Squirrel — 63 memory-error bugs, anchored by CVEs, recorded in the paper

- **Link:** https://github.com/s3team/Squirrel (paper: "SQUIRREL: Testing Database Management Systems with Language Validity and Coverage Feedback", CCS 2020)
- **Verdict: TAKE THE KNOW** — the weakest mining source on this shelf: the bugs are real, fixed and CVE-anchored, but the repo is the fuzzer and the per-bug records live in the paper's appendix table, so every entry must be reconstructed from the table plus CVE/tracker archaeology.

## What it holds (verified from the repo and its paper)

The repo is the fuzzer itself (MIT licence; AFLplusplus as a submodule; `data/`, `srcs/`, `tests/`;
78 commits, 2 releases, created 2020-06-03). Its README says only: "The bugs found by Squirrel can be
found here" — linking out to the authors' page and paper. The repo contains **no per-bug records**.

The paper (hosted by the authors, linked from the repo) supplies the verified counts: in 40 days of
fuzzing, Squirrel found **63 memory-error issues — 51 in SQLite, 7 in MySQL, 5 in MariaDB**
(PostgreSQL was tested; none found). **52 of the bugs were fixed** at paper time, and **12 were
assigned CVE numbers** for their security severity. The paper's appendix (Table 5) lists the bugs'
details, and the fixes are quotable from upstream commit messages (the paper quotes one directly).

## Pass evidence

Each bug was caught by a sanitizer-instrumented build (crash / memory error on a generated query),
reported to the developers, and — for 52 of 63 — fixed upstream; 12 carry CVEs, which makes them
enumerable per-bug records in the CVE databases with references back to the fixes. There is no
fail/pass test pair in the repo; the crashing queries are not shipped as a corpus.

## Why / how detail

- **WHY:** thin — a memory-error class (the paper's table gives the bug type per entry). No root-cause prose per bug in the repo or paper.
- **HOW:** the upstream fix commits, reachable via the CVE records and the SQLite/MySQL/MariaDB trackers — archaeology per bug.

## Record shape / indexability

An index can point at (DBMS, CVE/bug) pairs only after someone rebuilds the list from the paper's
appendix table. Nothing in the repo is directly sliceable.

## Size / format

The fuzzer is ~44k lines of C++ (per the paper); irrelevant as data. The "dataset" is one appendix
table in a PDF.

## Licence / maintenance

Tool: MIT. The repo is maintained as a tool (current AFLplusplus base, DBMS support for SQLite,
PostgreSQL, MySQL, MariaDB) — but the bug list is frozen at the 2020 paper.
