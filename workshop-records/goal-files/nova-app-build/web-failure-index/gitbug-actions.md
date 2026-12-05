# GitBug-Actions

**Link:** https://github.com/gitbugactions/gitbugactions · Paper: "GitBug-Actions:
Building Reproducible Bug-Fix Benchmarks with GitHub Actions", ICSE Companion
2024 (Saavedra, Silva, Monperrus)

## What it holds

**A tool, not a dataset.** GitBug-Actions mines GitHub repositories and builds
reproducible bug-fix benchmarks by executing each repo's GitHub Actions locally
(via a modified `act`) at consecutive commits: when tests fail at one commit and
pass at the next, it exports the pair as a Docker-packaged, non-flaky bug-fix.
The repo (411 commits, MIT, verified) ships the collector scripts —
`collect_repos.py`, `collect_bugs.py`, `export_bugs.py`, `filter_bugs.py` — and
**no benchmark data at all**.

Its published proof-of-concept benchmark, from the paper, is **21 bug-fixes
from 13 Go repositories** (January 2023 commits). The same pipeline produced
GitBug-Java (199 Java bugs), which already sits in the CS index.

## Pass evidence

The *method* produces genuine fail-to-pass evidence by construction (CI runs on
both commits, flaky pairs filtered out). But evidence about a method is not a
web dataset: **no JavaScript or TypeScript corpus produced by this tool has
been published** — not in the repo, not in the paper, not on Hugging Face at
the time of this hunt.

## Why / how detail

Not applicable to a corpus that doesn't exist for this scope. A future JS run
of the tool would yield fix commits (how) with CI logs, but issue-text whys are
not part of its export shape.

## Record shape / indexability

Nothing to index for web today. The tool is language-agnostic in principle —
GitHub Actions exist for JS/TS repos — so a web corpus is *buildable* with it,
which is a project, not a source.

## Size / format

Small Python tool (Poetry, Python 3.12+); requires the project's modified `act`
fork and a GitHub token; heavy at run time (Docker per candidate pair).

## Licence / maintenance

MIT (repo LICENSE, verified). Actively maintained research tool (created
2023-05-08).

## Verdict

**REJECT** — as a web *source* it holds nothing: its only published benchmark is
21 Go bug-fixes and its Java output is already shelved in the CS index; no
JavaScript corpus exists to index. The tool itself is named in the index gaps
as the mining machine to reach for if a JS fail-to-pass corpus is ever built
in-house — that is a future project, not a tenth source.
