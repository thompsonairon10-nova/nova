# Refactory

**Link:** https://github.com/githubhuyang/refactory · Paper: "Re-Factoring Based Program Repair Applied to Programming Assignments", Hu, Ahmed, Mechtaev & Roychoudhury, ASE 2019

## What it holds

Real student failures in Python: **1,783 buggy submissions and 2,442 correct
submissions from 361 students**, across **five programming assignments** in a
first-year introductory programming course at the National University of
Singapore. The repository carries the dataset together with the Refactory repair
tool built on it. Where IntroClass records novice failure in C, this is the Python
counterpart — genuine incorrect programs written by real beginners, not seeded or
synthesized faults.

## Pass evidence

Each assignment ships with its **test cases and one or more reference solutions**:
a submission is in the buggy set because it fails the assignment's tests that the
correct submissions pass (studies using this dataset report an average of ~9 tests
per problem). Correctness is judged by executing the tests, not by inspection.

## Why / how detail

Why: **none recorded** — no error labels, no student explanations, no tutor
annotations. How: also not recorded as a student artifact — no buggy submission is
paired with its author's own later fix. The repair side must be *derived*: the
Refactory approach matches each incorrect program to the closest correct solution
by control-flow/AST structure and computes the modification that turns one into
the other. A mined entry's "fix" is therefore a diff against a matched correct
submission — real, checkable against the tests, but constructed by the miner.

## Record shape / indexability

Per-assignment folders of submissions, split into correct and buggy — indexable by
assignment + submission. There is no per-bug metadata file of the IntroClass kind;
the failing tests per submission must be established by running the assignment's
suite (cheap: these are small programs).

## Size / format

Small: five assignments' worth of short Python programs plus tests, directly in
the GitHub repo. The lightest mining job on this shelf after QuixBugs.

## Licence / maintenance

Public research repo (2019); the dataset is a fixed course snapshot and does not
grow. (No licence terms were verified from the repo in this hunt.)

## Verdict

**TAKE THE KNOW** — 1,783 real buggy Python submissions from 361 intro students,
with per-assignment test suites and 2,442 correct submissions to diff against: a
mining source because no student's own fix or cause is recorded — the fix must be
derived from the closest correct program, and the cause written by the miner from
the failing tests.
