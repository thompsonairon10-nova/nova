# APOLLO — 10 performance regressions, a toolchain instead of a dataset

- **Link:** https://github.com/sslab-gatech/apollo (paper: "APOLLO: Automatic Detection and Diagnosis of Performance Regressions in Database Systems", PVLDB 13(1), 2019/2020)
- **Verdict: REJECT** — the regressions are real and mostly developer-confirmed, but the repo holds only the toolchain (src/doc/lib, no bug files); the 10 records exist solely as paper prose and upstream reports, so there is nothing to mine in the repo.

## What it holds (verified from the repo)

The repo (created 2019-06-28, 25 commits) contains the APOLLO toolchain — SQLFuzz (feedback-driven
regression fuzzing), SQLMin (query minimisation), SQLDebug (commit bisection + statistical debugging)
— with root files limited to `doc/`, `lib/`, `src/`, install scripts and a TODO. **No bug list, no
regression reports, no per-bug files.**

The verified count comes from the paper and the authors' summary: APOLLO "discovered **10 previously
unknown, unique performance regressions**" in **SQLite and PostgreSQL**, of which **7 were confirmed
by developers**. The regressions are dramatic of their kind (one PostgreSQL query >10,000× slower
after an optimiser change; a SQLite query going from 1 hour to 2 hours across versions), and each
report the tool produced contained the minimised query, the culprit commit, and the suspicious
functions — filed with the upstream projects, not archived in this repo.

## Pass evidence

A regression is an old-version/new-version timing pair: the query is fast before the culprit commit
and slow after it; SQLDebug bisects to that commit. That is genuine pass/fail evidence — produced by
the tool at report time, recorded in the upstream trackers, absent from the repo.

## Why / how detail

- **WHY:** per regression, the diagnosis (culprit commit + implicated branches) is the tool's output — described in the paper for its examples, not enumerated for all 10 anywhere public that I could read.
- **HOW:** upstream optimiser fixes, unlinked.

## Record shape / indexability

Zero records in-repo. Reconstructing the 10 would mean paper-plus-two-trackers archaeology for the
smallest count in this index — the worst effort-to-record ratio on the shelf.

## Size / format

~3,054 lines of Python + 156 lines of C++ (per the paper). A tool, not data.

## Licence / maintenance

No licence stated in the repo metadata I read. Static since the paper era (README still carries
"WIP" items); a research artifact.
