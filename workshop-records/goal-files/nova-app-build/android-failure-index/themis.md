# Themis

**Link:** https://github.com/the-themis-benchmarks/home · Paper: Su, Wang & Su, "Benchmarking Automated GUI Testing for Android against Real-World Bugs", ESEC/FSE 2021

## What it holds

A ground-truth benchmark set of **52 real, reproducible Android crash bugs** (drawn
from 20 categories of apps; two person-months of manual collection and validation),
packaged with a unified, extensible infrastructure and six state-of-the-art GUI
testing tools. Its purpose is to grade automated GUI fuzzers against real bugs: the
headline finding is a considerable tool gap — 18 of the 52 bugs could not be detected
by any tool. A later enhancement (Themis+, FSE 2023) adds trace-analysis "clues" for
tool-missed bugs and works from 47 deterministically reproducible instrumented APKs.

## Pass evidence

Reproduction only: each bug is a real crash that demonstrably happens on the buggy app
version. There is no fixed version and no test that flips fail→pass — the benchmark's
oracle is "did the fuzzer find the crash," not "was the bug fixed."

## Why / how detail

Why: the crash and its triggering conditions, per bug (and, in Themis+, automata-based
clues about the bug-triggering traces). How: **absent** — no patches, no fixed
versions, no fix commits are part of the benchmark.

## Record shape / indexability

Per-bug records with buggy APKs in a GitHub organisation repo — indexable as a crash
list, but every entry would end at the failure, with no fix to point at.

## Size / format / licence / maintenance

52 bugs. GitHub, with the FSE 2023 Themis+ follow-up — the most actively developed of
the three REJECTs, for its own purpose (fuzzer evaluation).

## Verdict

**REJECT** — a well-built ground-truth set of real Android crashes that ships nothing
about their fixes; it grades bug-*finding* tools and fails the bar's HOW clause
entirely, so there is no fix knowledge to mine.
