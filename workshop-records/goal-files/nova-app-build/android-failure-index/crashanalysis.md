# CrashAnalysis (framework-specific exceptions corpus)

**Link:** Listed with DroidDefects at https://tingsu.github.io/ ("DroidDefects/CrashAnalysis: the dataset of framework-specific exception bugs of Android apps") · Paper: Fan et al., "Large-Scale Analysis of Framework-Specific Exceptions in Android Apps", ICSE 2018; extended in Su et al., IEEE TSE 2022

## What it holds

The large-scale corpus behind the DroidDefects work: **8,243 framework-specific
exceptions (crashes) collected from 2,486 open-source Android apps** (the TSE extension
collected 16,245 unique exceptions from open-source apps and 8,760 from 3,230
commercial apps). These are exceptions thrown by the Android framework itself — the
majority of real Android crashes — analysed for their characteristics, manifestation
locations, fault taxonomy, reproducibility, and how developers fix them.

## Pass evidence

None at record level. The corpus is exception traces and study data: no per-bug
fail-to-pass test, no verified fix pairing per record. (Its 33-case offspring,
DroidDefects, is the tier where reproduction and fixed versions exist — a separate
entry in this index.)

## Why / how detail

Why at study level only: a fault taxonomy and manifestation/fix analysis across the
corpus — genuinely useful background knowledge about *why Android apps crash*, but not
attached to individual records as cause text. How: not per record; fixes were studied
in aggregate, not packaged.

## Record shape / indexability

Per-exception trace records (app, exception type, stack trace) — indexable as a trace
corpus, but an index of *failures without fixes* is a detection corpus, not a
debugging-knowledge source.

## Size / format / licence / maintenance

8,243 exceptions (ICSE 2018 version) — the largest Android crash corpus in this index.
Research dataset from the authors' site; no licence verified. Static.

## Verdict

**REJECT** — a valuable empirical corpus of Android crash traces with study-level
cause analysis, but it fails the bar's core pairing: no per-bug pass evidence and no
per-bug fix, so there is nothing to mine into signature→cause→fix entries.
