# Bears

**Link:** https://github.com/bears-bugs/bears-benchmark · Paper: "Bears: An Extensible Java Bug Benchmark for Automatic Program Repair Studies", Madeiral et al., SANER 2019

## What it holds

**251 reproducible Java bugs collected from 72 open-source projects** that use
Travis CI and Maven (version 1.0 of the benchmark). Where older Java benchmarks
mined a handful of mature projects with bug trackers, Bears' collection pipeline
works from CI build history, which let it draw bugs from a much wider spread of
real GitHub projects.

## Pass evidence

Execution-verified by construction — the core of the design. The pipeline finds
candidate buggy/patched version pairs from CI commits, then **runs the project's
test suite on both versions**: a pair is admitted as a bug only if a test failure
is found in the buggy version and no test failure is found in the patched version.
A bug and its patch count as reproduced only when that fail→pass execution has
actually been performed.

## Why / how detail

Why: the weakest of the three Java sets here. Each bug carries JSON metadata
(the paired commits, the failing tests from the reproduction run), but there is
**no bug-report prose and no cause label** — the why must be read out of the patch
and the failing test. How: the human patch, as the diff between the paired buggy
and patched versions.

## Record shape / indexability

Per-bug records identified by bug ID (e.g. `Bears-83`), with metadata in JSON —
indexable by ID, project and failing test. The benchmark was designed to be
extensible: new bugs arrive as automatically created branches/pull requests
against the benchmark repository.

## Size / format

72 Maven projects' worth of paired versions; moderate. Each bug's reproduction is
a checkout-and-test-run of a real project, not a self-contained snippet.

## Licence / maintenance

Public benchmark (2019). Version 1.0's 251 bugs are the set of record; the
collection pipeline remains available for extension. (No licence terms were
verified from the repo in this hunt.)

## Verdict

**TAKE THE KNOW** — 251 Java bugs from 72 projects, each execution-verified (a
test fails on the buggy version and passes on the patched one): a mining source
because it ships versions and metadata, not written causes — the why must be read
out of each patch. Sound, but its CI-pair shape overlaps Bugs.jar and GitBug-Java,
which is why it sits in the shortlist's second wave.
