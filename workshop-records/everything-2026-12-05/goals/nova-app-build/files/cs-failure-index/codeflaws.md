# Codeflaws

**Link:** https://github.com/codeflaws/codeflaws · Site: https://codeflaws.github.io/ · Paper: "Codeflaws: A Programming Competition Benchmark for Evaluating Automated Program Repair Tools", Tan et al., ICSE Companion 2017

## What it holds

**3,902 defects from 7,436 C programs** crawled from the Codeforces competition
platform: 548 contests, 1,284 distinct problems. Each defect is represented by a
**rejected submission paired with an accepted submission** for the same problem —
a real failure and its real, judge-verified correction. The programs are small
(1–322 source lines, average 36), single-file algorithmic C.

This is the same raw family as the CodeNet pairs behind RunBugRun (rejected in an
earlier hunt for carrying no signature, cause, checks or fix). Codeflaws is what
that family looks like after curation — the differences are exactly the four things
RunBugRun lacked, itemized below.

## Pass evidence

A **dual test-suite design**: a small repair test suite (2–8 tests) used while
repairing, and a large **held-out test suite (5–350 tests, average 40)** used only
to validate that a patch is genuinely correct and not overfitted. The rejected
program fails; the accepted program passes the judge's tests. During construction,
924 candidate defects were excluded for inadequate held-out tests and 677 for
non-reproducibility — the pass evidence was a filter, not an assumption.

## Why / how detail

Why: every defect is automatically classified into one of **39 defect classes**
derived from the syntactic differences between the buggy and patched programs (the
paper's class codes run DCCA, DCCR, DRVA, HBRN, OAAN, OEDE, OFFN, OICD, OMOP, SDFN,
SMOV, STYP, …). That is a real taxonomy an index can point at — but it is a
*syntactic* label, not a written cause; turning a class code into her
signature/cause wording is the mining work. How: the accepted submission — the
whole corrected program rather than a minimal patch, so the fix must be distilled
by diffing the pair.

## Record shape / indexability

Natively index-shaped: one self-contained folder per defect, named
`<contestid>-<problem>-bug-<buggyid>-<acceptedid>`, holding the buggy `.c`, the
accepted `.c` and the tests — plus a master metadata file
(`codeflaws-defect-detail-info.txt`) with one record per defect.

## Size / format

Distributed as a single archive (`codeflaws.tar.gz`) from the project server; the
GitHub repo carries the framework scripts and the defect metadata. Individual
records are tiny; the full set is a workstation-scale download.

## Licence / maintenance

Research benchmark (NUS, 2017); static since publication. The repo and site remain
available.

## Verdict

**TAKE THE KNOW** — 3,902 real Codeforces C defects, each a rejected→accepted pair
with dual test suites and one of 39 diff-derived defect classes: a mining source
because the classes are syntactic labels, not written causes, and the programs are
contest-sized — but unlike raw contest pairs, the checks, the fix and the taxonomy
are all actually here.
