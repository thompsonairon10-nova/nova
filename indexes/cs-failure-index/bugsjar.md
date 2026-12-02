# Bugs.jar

**Link:** https://github.com/bugs-dot-jar/bugs-dot-jar · Paper: "Bugs.jar: A Large-scale, Diverse Dataset of Bugs for Java Program Repair", Saha et al., 2018

## What it holds

Real Java bugs from **8 Apache projects**, carried in the repo as git submodules:
Accumulo, Camel, Commons-Math, Flink, Jackrabbit-Oak, Logging-Log4j2, Maven and
Wicket — data stores, integration frameworks, math libraries, build tooling: the
server-side Java canon.

**Count, stated honestly:** the repo's README prints no headline total. Its paper
reports **1,158 bugs**; some secondary tables say 1,159. The figure used here is
the paper's 1,158, flagged as paper-sourced rather than repo-verified.

## Pass evidence

Each bug's folder carries **`test-results.txt`** — the recorded test outcomes for
the buggy version — and the bug branch is anchored to the fixed version's commit,
so the fail→pass arc is checkable per bug: the tests that fail on the branch's
buggy checkout pass at the fix commit it names.

## Why / how detail

The best WHY/HOW packaging of any Java set in this index, read firsthand from the
README: every bug lives on a branch named
`bugs-dot-jar_[JIRA Issue ID]_[Git commit ID of the fixed version]`, and the branch
contains a `.bugs-dot-jar/` directory with:

- **`bug-report.yml`** — the JIRA bug report (the WHY, in the tracker's own words)
- **`developer-patch.diff`** — the developer's actual patch (the HOW)
- **`test-results.txt`** and **`flaky-test-results.txt`** — the pass evidence,
  flaky tests explicitly separated

## Record shape / indexability

Complete per-bug records — but scattered by design: one *branch* per bug, spread
across eight submodule repositories. Nothing is lost, yet an index cannot be read
off the repo directly; it must be built by enumerating the `bugs-dot-jar_*`
branches in each submodule and slicing each `.bugs-dot-jar/` folder into an entry.

## Size / format

Eight full Apache project histories as submodules — a large recursive clone.
Individual bug records are small (a report, a diff, two result files).

## Licence / maintenance

Repo created 2017, a handful of commits, effectively frozen at the published
dataset. The dataset's disclaimer (Fujitsu, the authors' institution) ships in the
README; no licence terms were verified beyond it in this hunt.

## Verdict

**TAKE THE KNOW** — 1,158 real Java bugs from 8 Apache projects (count from its
paper; the README prints none), each packaged with its JIRA bug report, developer
patch and test results: a mining source because the records live as one branch per
bug across eight submodule repositories, so the index must be built by enumeration
before anything can be sliced.
