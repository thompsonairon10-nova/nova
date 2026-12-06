# AppEval — Android/Kotlin partition

**Link:** Paper: arXiv 2608.18588 (submitted 19 Aug 2026) — "AppEval: A Unified Benchmark for LLM-Based Mobile Application Repair in ArkTS, Swift, and Kotlin". **No public repository or dataset release was verified** in this hunt; everything below is grounded in the paper itself, and that gap is part of the verdict's reasoning.

## What it holds

A benchmark for mobile application repair across HarmonyOS/ArkTS, iOS/Swift, and
Android/Kotlin, built around one contract: repairs must survive the real
build–install–launch–test boundary on the platform's native toolchain (Gradle, APKs,
ADB, instrumentation on Android). The **audited Android partition contains 200 accepted
instrumentation tasks from 24 independently buildable repositories**. The iOS and
HarmonyOS partitions had not completed the same audit at publication — all quantitative
findings are Android-specific.

## Pass evidence

The strongest acceptance rule on this shelf, by design: a task is accepted **only when
the same installed-app target reaches an assertion failure on the defective revision
and passes after the fix**, with infrastructure failures recorded as a distinct outcome
(never confused with program failure). Each record separates a hidden test-only patch
from the reference production fix.

## Why / how detail

Per-record schema (from the paper): repository, immutable defective base commit,
natural-language issue description (the why), the set of known defect files, a test-only
patch, the developer/reference production fix (the how), one target fail-to-pass test
method, the available regression-test set, and a fully specified environment — with
platform-specific build, runtime, target-test, and provenance metadata preserved.

## Record shape / indexability

One structured record per task under a common cross-platform schema — index-shaped by
construction, if and when the data is public.

## Size / format / licence / maintenance

200 Android tasks. Format, licence, and public availability: **not verified** — no
repository or dataset link could be confirmed from the paper's arXiv record in this
hunt. Very recent (August 2026 preprint, 9 pages).

## Verdict

**TAKE THE KNOW** — on paper it is the most exactly-on-bar Android source found (real
Kotlin app repairs, fail-on-buggy/pass-on-fixed acceptance on the installed app,
reference fix per record); it stays a mining source — and a watch item — until a public
data release exists to mine.
