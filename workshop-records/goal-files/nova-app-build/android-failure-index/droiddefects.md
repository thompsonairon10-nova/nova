# DroidDefects

**Link:** https://github.com/tingsu/droiddefects · Paper: Su et al., "Why My App Crashes?", IEEE TSE 2022

## What it holds

A database of crash (exception) bugs for Android apps, in two tiers per the paper:
**33 reproducible exceptions** — with test cases, stack traces, faulty and fixed app
versions, and bug types — and **3,696 ground-truth exceptions** (real faults surfaced
by automated testing tools). The reproducible cases are real framework-specific
exceptions from real apps (Nextcloud, WordPress-Android, Anki-Android, NewPipe,
transistor, opentasks, Tickmate, …).

## Pass evidence

For the 33 reproducible cases: reproduction is the evidence — each case ships the APK,
the exception trace, and written reproduction steps, with buggy and fixed version links
in the README table. This is reproduction-grade rather than unit-test fail-to-pass; the
3,696 ground-truth cases are traces only, with no fix pairing.

## Why / how detail

The best WHY detail of any Android source in this index. The README's case table
labels every case with a category and a **root cause** (e.g. Lifecycle Error —
"IllegalStateException: Can not perform this action after onSaveInstanceState";
Parameter Error; XML Error; UI Update Error) plus the exact exception type, and each
reproducible case folder carries a `rootcause.txt` alongside `exception.txt` and the
reproduction steps. How: fixed-version links per case, though not a packaged patch file.

## Record shape / indexability

Per-case folders under `reproducible-cases/` (`.apk`, `exception.txt`, `README.md`
reproduction steps, `rootcause.txt`, `src`), plus a summary table in the README that
already reads like an index. Ground-truth cases are CSV + trace collections.

## Size / format / licence / maintenance

Small but deep: 33 full cases. No licence listed in the repo. **Unmaintained by the
authors' own statement** — the README header says "We are not actively maintaining this
repository anymore" and points to their newer dataset, Themis (a GUI-fuzzing
ground-truth benchmark — crashes without fix pairing, so not a substitute for this
one's why/how content).

## Verdict

**TAKE THE KNOW** — the richest cause detail available for Android crashes (a written
root cause and stack trace per case), worth mining entry-by-entry; it cannot be a bulk
source because only 33 cases carry the full treatment and the repo is frozen.
