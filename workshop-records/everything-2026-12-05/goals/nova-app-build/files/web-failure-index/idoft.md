# IDoFT

**Link:** https://github.com/TestingResearchIllinois/idoft · The International
Dataset of Flaky Tests (University of Illinois, Testing Research group)

## What it holds

The field's standard corpus of **flaky tests** — tests that pass and fail on
the same code without changes — with per-test records and, for a subset, the
fixing pull request and a flakiness category label (order-dependent,
implementation-dependent, non-deterministic, time, and kin). Flakiness is a
real and costly web-development failure family, which is why this lead was run
down firsthand.

**The disqualifying fact, from the repo itself:** IDoFT's data files are Java
(Maven/Gradle project CSVs) and Python (`py-data.csv`) only. **There is no
JavaScript data in the repository at all** — no JS projects, no JS tests, no
JS fixes. Nothing in it is a web record.

## Pass evidence

For its Java/Python records, the evidence shape is honest but unusual: a flaky
test is "fixed" when the fixing PR lands and the flakiness stops reproducing —
there is no clean fail-to-pass pair, because the failure is non-determinism
itself. That nuance would have been priced into a verdict. It never gets there:
the scope fails first.

## Why / how detail

Where fixes exist, the category label (why-family) plus the linked fixing PR
(how) are genuinely useful — for Java and Python. For web development there is
nothing to describe.

## Record shape / indexability

Per-test CSV rows: project, test, category, fixing PR where known. Uniform —
in the wrong languages for this index.

## Size / format

Small CSVs in the GitHub repo, plus per-language sub-collections.

## Licence / maintenance

Public research dataset, maintained by the Illinois testing group as new
flaky-test studies land; growth is Java/Python-shaped.

## Verdict

**REJECT** — for web, the corpus is empty: its own repository holds Java and
Python flaky-test records only, with zero JavaScript coverage, so there is no
web slice to take. Named in the gaps as the honest answer on web flakiness:
the packaged corpora do not exist, and IDoFT is the proof of the hole, not the
filler for it.
