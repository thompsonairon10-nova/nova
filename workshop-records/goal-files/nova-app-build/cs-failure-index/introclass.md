# IntroClass

**Link:** http://repairbenchmarks.cs.umass.edu/ (Autorepair Benchmark Suite, CMU / UMass Amherst) · Paper: "The ManyBugs and IntroClass Benchmarks for Automated Repair of C Programs", Le Goues et al., IEEE TSE 2015

## What it holds

Real defects in **student-written C versions of six small introductory
assignments**: checksum, digits, grade, median, smallest, syllables. Every
submission a student made is a directory; students could resubmit freely, so the
set records genuine novice failure as it actually occurred, at natural frequency.

The counts disagree between the paper and the current distribution, and both are
stated rather than smoothed over: the paper reports **998 defects**; the
distribution's own README table counts **259 submission repositories, 1,143 defect
instances and 572 unique defects** (checksum 47 unique, digits 144, grade 136,
median 98, smallest 84, syllables 63). Duplicates — identical defects submitted
repeatedly — were deliberately **not** removed, because the benchmark is meant to
represent the type *and frequency* of novice bugs; the duplicates are identified in
each assignment's `program-metadata.json`, which lists the unique defects.

## Pass evidence

Each assignment carries blackbox and whitebox test suites. Every submission
directory's metadata records the program's output on each test and **which tests it
passes and fails** (plus a nondeterminism flag and the original git revision) — so
pass/fail evidence exists per submission, per test, in machine-readable form.

## Why / how detail

Why: no cause labels and no student explanations — the why must be read out of the
failing tests and the code. How: no student-authored fix is packaged as the fix;
the repair side is the assignment's reference behaviour (correct submissions /
specification tests). A mined entry derives its fix by diffing against a correct
submission to the same assignment.

## Record shape / indexability

One directory per submission containing the C source and its metadata JSON —
directly indexable by assignment + submission, with the unique-defect catalogue per
assignment as a ready-made deduplication layer.

## Size / format

Small single-file C programs, no build dependencies outside the C standard library.
The lightest infrastructure on this shelf after QuixBugs.

## Licence / maintenance

Academic benchmark distribution (Autorepair Benchmark Suite); static. Canonical
home is the UMass benchmark server, not GitHub.

## Verdict

**TAKE THE KNOW** — roughly a thousand real novice C defects (998 per the paper;
572 unique in the current distribution) with per-test pass/fail metadata: a mining
source because the fix side is a reference solution rather than the student's own
repair, and duplicates are kept by design.
