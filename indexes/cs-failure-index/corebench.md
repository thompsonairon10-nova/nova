# CoREBench

**Link:** https://github.com/mboehme/corebench · Project page: https://www.comp.nus.edu.sg/~release/corebench/ · Paper: "CoREBench: Studying Complexity of Regression Errors", Böhme & Roychoudhury, ISSTA 2014

## What it holds

**70 realistically complex regression errors** systematically extracted from the
repositories and bug reports of four GNU projects: **Make, Grep, Findutils and
Coreutils** — the core utilities of an operating system. The errors were harvested
by analysing 4×1,000 recent commits per project; they were introduced by 57
different commits, include six segmentation faults, and some stayed undetected for
up to 8.5 years. Eleven were initially *fixed incorrectly*, sprouting up to three
new errors each — the set records that too. The four projects' test suites provide
about 8,000 test cases.

## Pass evidence

The strongest pass evidence on this shelf, by construction: for each regression
error the authors determined the commit that introduced it, the commit that fixed
it, and **a validating test case that passes on the version before the error was
introduced and on the version after it was fixed, but fails in between**. A
regression error is defined by that pass–fail–pass arc, not merely by a failing
build.

## Why / how detail

Why: each error links its **GNU bug report** (bugs.gnu.org / Savannah / mailing
list), and the project publishes an **error-complexity score** (Cyclomatic Change
Complexity) per error — a measured statement of how substantial the least complex
correct fix is. How: the **fixing commit** itself, named per error alongside the
introducing commit.

The companion **DbgBench** (ESEC/FSE 2017, github.com/irisma00/dbgbench.github.io)
re-publishes 27 of these errors with data from an experiment in which 12
professional engineers spent a month localizing, explaining and fixing them: it
adds **human-generated explanations of the runtime actions leading to each error**,
fault locations, and examples of correct *and incorrect* fixes — the richest
written WHY attached to any source in this index.

## Record shape / indexability

One row per error in the project's error tables: Error-ID (e.g. `core.5ee7d8f5`,
`find.dbcb10e9`), introducing commit, fixing commit, complexity, bug-report link.
Indexable by error ID; the underlying code lives in the four upstream GNU
repositories at those commits.

## Size / format

Small as an index (70 records), heavy as code (four full GNU projects' histories).
The GitHub repo carries the benchmark scripts/tables; the canonical download is on
the NUS project page.

## Licence / maintenance

GPL-2.0 (GitHub repo). Last updated December 2015 — frozen, complete, and still
referenced as the regression-error benchmark of record.

## Verdict

**TAKE THE KNOW** — 70 real regression errors in GNU core utilities, each pinned
by its introducing commit, fixing commit, bug report and a test that passes before
and after but fails between: a mining source because there are only 70 and the
records point into four upstream repositories — but per record, this is the
deepest failure documentation on the shelf.
