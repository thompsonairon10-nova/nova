# DroidLeaks

**Link:** Project page http://castle.cse.ust.hk/droidleaks/ · Data: Zenodo https://doi.org/10.5281/zenodo.2589909 (not hosted on GitHub — noted honestly; the bugs themselves are mined from GitHub-hosted apps)

## What it holds

**292 fixed resource-leak bugs in 32 open-source Android apps** (mined from 124,215
code revisions of 34 popular F-Droid apps; EMSE 2019 version of the paper). The bugs
cover 33 different resource classes — `android.database.Cursor`,
`SQLiteDatabase`, `java.io.InputStream`, and the like. (The earlier 2016 arXiv version
reported 298 bugs / 37 classes; the journal version's 292 / 33 is the settled count.)
Every bug is Android-specific by construction: resources acquired and never released.

## Pass evidence

Fix-commit grade, not test grade: each bug was located by mining, then manually
validated, and the record links the buggy revision and the fixing revision (the patch).
There are no reproducing tests and no APKs — a later benchmark paper (AppLeak) notes
DroidLeaks ships links to faulty and fixed source, not reproduction artifacts. Only 14
of the 292 bugs (4.8%) were ever documented in the apps' issue trackers.

## Why / how detail

How: the bug-fixing patch, reachable per bug via the fixing-revision link, with the
buggy file and method named in the record. Why: the leaked resource class per bug,
plus the paper's studied cause patterns — developers completely forgot to release the
resource in 191 of 298 initial-version bugs (64.1%), leaks on exceptional paths are the
minority, with five root causes and three common fault patterns (API misuses, losing
references to resource objects) written up in prose. The patterns are exactly the
cause text a KB entry needs; per-bug prose is not provided.

## Record shape / indexability

Already an index: the project page's bug table (and a downloadable spreadsheet with
more detail) has one row per bug — index, app name, resource class, fixing version,
buggy version, source file, buggy method, bug report/PR link.

## Size / format / licence / maintenance

292 records — a complete Android slice for one failure family. Spreadsheet + web
table; Zenodo deposit from 2019-03-11. Page last updated December 26, 2018 — static.

## Verdict

**TAKE THE KNOW** — a ready-indexed, Android-only set of 292 real leak bugs with the
fix and the studied cause patterns attached; it is a mining source because pass
evidence is the merged fix commit rather than a fail-to-pass test, and the cause text
lives at pattern level, not per bug.
