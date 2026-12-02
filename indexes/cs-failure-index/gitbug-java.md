# GitBug-Java

**Link:** https://github.com/gitbugactions/gitbug-java · Paper: "GitBug-Java: A Reproducible Benchmark of Recent Java Bugs", Silva, Saavedra & Monperrus, MSR 2024 · Full artifacts also on Zenodo

## What it holds

**199 Java bugs extracted from the 2023 commit history of 55 notable open-source
repositories.** Its defining choice is recency: every bug is from 2023, *after*
the training-data cutoff of the major LLMs — a deliberate answer to benchmark
leakage, and the only set in this index whose failures are guaranteed contemporary
rather than historical.

## Pass evidence

Definitional and executed: a bug-fix in GitBug-Java is a pair of consecutive
program versions plus a test suite such that the suite has **at least one failing
test on the earlier version and no failing tests on the later one**. The
GitBug-Actions framework finds candidates by replaying the projects' own GitHub
Actions pipelines locally, and each selected bug-fix is packaged with **all
necessary files, including all software dependencies**, so the fail→pass pair can
be re-executed offline, durably.

## Why / how detail

Why: no cause text and no labels — the failing tests and the fix commit carry the
story, as with Bears. How: the human **fix commit** itself, preserved inside the
reproducible environment. What this set adds over its Java siblings is not richer
annotation but *trust*: the fix is a real 2023 developer commit, replayed and
verified in the project's own CI configuration.

## Record shape / indexability

Per-bug packaged environments with metadata identifying the repository and the
buggy/fixed commit pair — indexable by repository + commit pair + failing test.

## Size / format

199 packaged project snapshots with dependencies vendored for offline use —
heavier per bug than a diff-and-report record, by design (reproducibility is the
product).

## Licence / maintenance

2024, current-generation tooling; the underlying GitBug-Actions framework is
maintained for collecting further benchmarks. The dataset itself is a 2023
snapshot. (No licence terms were verified from the repo in this hunt.)

## Verdict

**TAKE THE KNOW** — 199 Java bugs from 2023 across 55 repositories, each a
verified fail-to-pass pair in a fully offline-reproducible environment: a mining
source because it is small and ships commits, not cause text — but it is the only
shelf source whose bugs postdate the LLM era, which makes its entries the most
trustworthy modern Java slice available.
