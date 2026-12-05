# AndroR2

**Link:** https://github.com/SageSELab/AndroR2 · Data: https://doi.org/10.5281/zenodo.4646313 · Paper: "ANDROR2: A Dataset of Manually-Reproduced Bug Reports for Android apps", MSR 2021

## What it holds

**90 manually reproduced bug reports** for Android apps listed on Google Play and
hosted on GitHub, systematically collected via in-depth analysis of 459 reports mined
from GitHub issue trackers. 23 reports describe crashes; 67 describe non-crashing
failures. For each reproduced report the dataset includes the original bug report, an
APK of the buggy version, an executable reproduction script, and structured metadata
on the quality of the report's reproduction steps (number of steps-to-reproduce, GUI
actions needed, missing steps, setup constraints). The repo also carries a raw
database of 82,455 mined issues (unvetted).

## Pass evidence

Reproduction only — and that reproduction is genuinely strong: every included bug was
manually verified as fully reproducible by at least two of the paper's authors, with
an automated script that reproduces the failure. But there is no fixed version, no
patch, and no test that passes after a fix, because the dataset's subject is the bug
*report*, not the repair.

## Why / how detail

Why: the original issue text plus the steps-to-reproduce analysis — real symptom and
reproduction knowledge. How: **absent** — no fixes are part of the dataset.

## Record shape / indexability

Per-report folders (`reports/`, `metadata/` as JSON, `apks/`, `scripts/`) with stable
IDs and a summary table in the README that already reads like an index — of failures
only.

## Size / format / licence / maintenance

90 curated reports (+82,455 raw issues). No licence listed in the repo. Static: the
repo holds 2 commits, created 2021-01-30.

## Verdict

**REJECT** — a carefully reproduced Android failure set that stops exactly where this
index's bar begins: it proves each failure happens and documents how to trigger it,
but ships no fix, no fixed version, and no fail-to-pass evidence to mine.
