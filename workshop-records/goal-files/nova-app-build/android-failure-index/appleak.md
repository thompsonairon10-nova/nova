# AppLeak

**Link:** GitLab (per the paper) · Paper: Riganelli et al., "From source code to test cases: A comprehensive benchmark for resource leak detection in Android apps", Software: Practice and Experience 2019. Details below are grounded in the paper's text; the GitLab repository itself was not opened in this hunt — flagged honestly.

## What it holds

A public benchmark of **40 Android resource-leak faults**, built to evaluate static and
dynamic resource-leak detection techniques. The faults were drawn from three existing
leak collections (DroidLeaks, Wu et al., Banerjee et al.) and then filtered hard:
unlike the source collections, **every leak in AppLeak is confirmed** — the authors
note that DroidLeaks' leaks are "only potential leaks that have not been confirmed"
with "no artifact available for their reproduction," and AppLeak exists to fix exactly
that.

## Pass evidence

Yes — each fault ships with an automatic test case that reproduces the leak, plus the
APK, so the fault is demonstrably present in the faulty version; fixed versions are
included when available. Reproduction-grade evidence (a test that exhibits the leak),
stronger than a fix-commit link, short of a unit-test fail-to-pass pair.

## Why / how detail

Why: the leaked resource and the fault record per bug; the cause class is the leak
pattern itself (resource acquired, never released). How: the fixed app version, when
available. Per-bug cause prose is not provided — it is written during mining, using
DroidLeaks' studied fault patterns as the vocabulary.

## Record shape / indexability

Per-fault records: faulty app, fixed version (when available), reproducing test case,
APK, and supporting information — 40 indexable records.

## Size / format / licence / maintenance

40 faults — the smallest set in this index, and the most heavily confirmed. GitLab
hosting. 2019 — static.

## Verdict

**TAKE THE KNOW** — a small but fully confirmed, test-reproducible Android leak set;
it is a mining source because 40 records is a supplement to DroidLeaks rather than a
shelf of its own, and its fixes ship as fixed versions rather than patches.
