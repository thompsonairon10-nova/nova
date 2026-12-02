# iOS Failure Index — 9 sources of real iOS/Swift coding and debugging failures

**Scope:** the other phone side — Swift/Objective-C app bugs, Apple-platform
failures, Swift language/compiler bugs, iOS crash and performance failures.
This is the sibling of the Android failure index; the same bar was applied.

## How an agent uses this

Scan this file first. Each line below is one source: what it holds, its verdict,
and the file to open. Open **only** the entry file for the source you need — each
entry carries the full verified detail (counts grounded in the repo/paper
itself, pass evidence, why/how detail, record shape, size, licence,
maintenance). Do not load all nine entries to answer one question.

Verdicts: **USE IT** = drops into an index as-is or nearly · **TAKE THE KNOW** =
a mining source, valuable after extraction/rewriting · **REJECT** = fails the
bar (no pass evidence, no why, or no how), with the grounded reason kept on
record so nobody re-hunts it. **No iOS source earned USE IT, and the genuine
shelf reached 9, not 10** — stated plainly rather than padded. Four sources are
minable; five fail the bar on record.

The bar every source was measured against: real failures with (1) pass
evidence — a test that fails on the buggy version and passes on the fixed one,
or an equivalently verified fix; (2) WHY detail — the cause, in words or in a
labelled record; (3) HOW detail — the actual fix (patch/diff/commit);
(4) per-bug records an index can point at.

## The 9

- **SWE-rebench V2 (Swift slice)** — executable fail-to-pass records mined from real Swift repositories inside a 32,079-task, 20-language set; the Swift count is published nowhere on the repo or dataset card, and the only per-language funnel evidence says it is thin — **TAKE THE KNOW** → [swe-rebench-v2.md](swe-rebench-v2.md)
- **Longtail-SWE (Swift slice)** — 13 execution-verified Swift tasks from 8 repositories in the gold-standard SWE-bench record shape, inside a 202-task, 13-language benchmark — **TAKE THE KNOW** → [longtail-swe.md](longtail-swe.md)
- **Swift Concurrency Repairs** — 29 defect families across 13 real Swift libraries, each with faulty/repair commit pairs and a written root-cause analysis; two families carry executed fail→pass reproductions — **TAKE THE KNOW** → [swift-concurrency-repairs.md](swift-concurrency-repairs.md)
- **perf-bugs-mobile (iOS partition)** — 250 real iOS performance-bug fix commits from GitHub-hosted open-source iOS apps, each a record with the commit URL and a cause-category tag — **TAKE THE KNOW** → [perf-bugs-mobile.md](perf-bugs-mobile.md)
- **Swift Language Bugs (QRS 2023)** — 7,686 resolved Swift compiler/language bugs collected from the apple/swift tracker, with 4,880 reproducer test cases, 2,749 fix revisions and 180 hand-analysed root causes — **REJECT** → [swift-language-bugs-qrs23.md](swift-language-bugs-qrs23.md)
- **AppEval (iOS/Swift partition)** — an installed-app repair benchmark whose iOS/Swift partition exists in its schema but has never been audited or released; the only audited partition is Android's 200 tasks — **REJECT** → [appeval-ios.md](appeval-ios.md)
- **SWE-Bench Mobile** — 50 tasks from a production Swift/Objective-C iOS codebase (XiaoHongShu), scored against 449 test cases, run as a hosted challenge — **REJECT** → [swe-bench-mobile.md](swe-bench-mobile.md)
- **Multi-SWE-bench** — 1,632 verified issue-resolution instances across 7 languages, with Swift Package Manager scaffolding present in its framework — **REJECT** → [multi-swe-bench.md](multi-swe-bench.md)
- **Flaky Tests in Swift** — 91 flaky and 22,349 stable test cases from 15 open-source Swift projects, labelled by re-execution and commit-history mining — **REJECT** → [flaky-tests-swift.md](flaky-tests-swift.md)

## Mine first (ranked shortlist for an iOS/Swift growth pass)

1. **SWE-rebench V2 (Swift slice)** — the only Swift failure records at any
   scale with executable fail-to-pass verification and gold patches. The slice
   must first be enumerated out of the Hugging Face dataset (its size is
   unpublished); expect library/SPM Swift, not iOS apps.
2. **Swift Concurrency Repairs** — the smallest source and the richest per
   record: 29 hand-sized entries with written root causes in libraries Nova's
   ecosystem actually uses (Kingfisher, Nuke, Vapor, GRDB). Rewritable by hand
   in one pass.
3. **Longtail-SWE (Swift slice)** — 13 perfectly shaped records; only about a
   quarter of the parent benchmark is bug fixes (the rest is feature work), so
   the true failure yield is a handful — take them, but count honestly.
4. **perf-bugs-mobile (iOS partition)** — the only native-iOS-app records on
   the shelf: 250 performance failures whose fixes must be harvested commit by
   commit, with cause known only at taxonomy level.

## Honest gaps

- **There is no iOS twin of BugsInPy, and no iOS twin of DroidDefects.** No
  dataset of native iOS app bugs with per-bug tests and fixes exists in any
  form found. The native-iOS-app failure record is the emptiest cell in this
  whole index series: its only entries are 250 test-less performance-bug
  commits.
- **No released iOS crash corpus exists.** Crash-research corpora are
  Android-only (CrashAnalysis's 8,243 traces; CrashTranslator's 75 reports —
  both in the Android index's world). iOS crash data lives inside proprietary
  telemetry (Crashlytics, Sentry, App Store Connect) and is never published
  with fix links.
- **Swift compiler bugs are tracker-bound.** The largest collection ever
  described — 7,686 resolved bugs with reproducers — was never released as
  records; the raw material sits in the apple/swift GitHub issue tracker and
  would have to be re-mined from scratch.
- **No Swift API-misuse set exists.** Misuse corpora are Java (MUBench and its
  kin, in the CS index's world). iOS-side misuse work is prevalence studies
  only — cryptographic misuse in 417 app binaries, performance bad smells
  across 427 projects — with no per-bug fix records.
- **The famous multilingual sets ship zero Swift.** SWE-bench Multilingual
  (300 tasks, 9 languages) excludes Swift entirely, and Multi-SWE-bench's
  released instances do too (see its entry). Agents keep assuming otherwise;
  on record here: do not go to either for Swift.
- **MobileDev-Bench is the biggest near-miss.** The Android index's #1 source
  (407 tasks, 19 production apps) contains zero native iOS tasks — Android
  Native, React Native and Flutter only. Cross-platform coverage is not
  native iOS coverage.
- **The mining substrate exists but is unmined.** dkhamsing's
  open-source-ios-apps list (the same list the perf-bugs study sampled) holds
  thousands of GitHub iOS apps whose issue→fix history has never been turned
  into records. Whoever builds the iOS BugsInPy will build it from there.
- **Objective-C is a complete blank.** Every source found is Swift. No
  Objective-C failure dataset exists in any form; the legacy ObjC app era's
  bug history is entirely unrecorded as data.
- **Swift-Eval (MacPaw)** — 28 hand-crafted Swift problems for code-generation
  scoring; not real failures, not records. Named so nobody re-hunts it.

## The Android comparison, plainly

Android's shelf reached 10 sources with 7 minable; iOS reaches 9 with 4
minable — and the minable four hold 13 + 29 + 250 records plus one uncounted
slice, against Android's 407 + 200 + 292 + 110 + 40 + 33. Android has
native-app fail-to-pass at scale (MobileDev-Bench 407, AppEval 200 audited);
iOS has none — its only native-app records carry no tests at all. Both
shelves' crash corpora fail the bar, but Android at least has crash corpora;
iOS has none public. The asymmetry has a structural cause: Android apps build
and test on Linux CI, so mining pipelines that run in Linux containers can
verify them; native iOS needs Xcode, macOS and code signing, so every
executable Swift set that exists is SPM/Linux Swift — libraries, not apps.
