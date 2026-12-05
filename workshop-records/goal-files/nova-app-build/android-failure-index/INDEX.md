# Android Failure Index — 10 phone-side sources of real coding/debugging failures

**Phone-side rule (owner, 2026-11-21):** every source in the ten is phone-side — Android
apps, the Android framework/OS, mobile Kotlin/Java as it runs in phone apps, phone
crashes, misuses and performance failures. General desktop/server Java datasets do not
count toward the ten, however good they are; the ones examined are named in the gaps
section as near-misses excluded by this rule.

## How an agent uses this

Scan this file first. Each line below is one source: what it holds, its verdict, and the
file to open. Open **only** the entry file for the source you need — each entry carries
the full verified detail (counts grounded in the repo/paper itself, pass evidence,
why/how detail, record shape, size, licence, maintenance). Do not load all ten entries
to answer one question.

Verdicts: **USE IT** = drops into an index as-is or nearly · **TAKE THE KNOW** = a mining
source, valuable after extraction/rewriting · **REJECT** = fails the bar (no pass
evidence, no why, or no how), with the grounded reason kept on record so nobody
re-hunts it. No phone-side source earned USE IT — stated plainly rather than padded.

The bar every source was measured against: real failures with (1) pass evidence — a
test that fails on the buggy version and passes on the fixed one, or an equivalently
verified fix; (2) WHY detail — the cause, in words or in a labelled record; (3) HOW
detail — the actual fix (patch/diff/commit); (4) per-bug records an index can point at.

## The 10

- **MobileDev-Bench** — 407 verified issue-resolution tasks from 19 production mobile apps (Android Native Java/Kotlin + React Native + Flutter), each with issue, fix patch and executable test patch — **TAKE THE KNOW** → [mobiledev-bench.md](mobiledev-bench.md)
- **Kotlin-bench** — 100 real-world Kotlin & Android issue-resolution tasks in SWE-bench format, with gold patches and fail-to-pass tests — **TAKE THE KNOW** → [kotlin-bench.md](kotlin-bench.md)
- **AppEval (Android partition)** — 200 audited Android/Kotlin installed-app repair tasks from 24 repositories, each accepted only when its target test fails on the defective revision and passes after the reference fix — **TAKE THE KNOW** → [appeval.md](appeval.md)
- **DroidDefects** — 33 fully reproducible Android crash cases with stack traces, reproduction steps and a written root cause per case, plus 3,696 ground-truth exception traces — **TAKE THE KNOW** → [droiddefects.md](droiddefects.md)
- **DroidLeaks** — 292 fixed Android resource-leak bugs from 32 F-Droid apps, per-bug records with leaked resource class, buggy/fixed revisions and patch links — **TAKE THE KNOW** → [droidleaks.md](droidleaks.md)
- **DataLoss Benchmark** — 110 reproducible data-loss faults in 48 Android apps (state lost across stop/start events), with GUI tests that fail on the faulty app and pass on the fixed app — **TAKE THE KNOW** → [dataloss-benchmark.md](dataloss-benchmark.md)
- **AppLeak** — 40 confirmed Android resource-leak faults with APKs and automatic reproducing tests, faulty and fixed versions — **TAKE THE KNOW** → [appleak.md](appleak.md)
- **CrashAnalysis** — 8,243 framework-specific exceptions collected from 2,486 open-source Android apps, with a fault taxonomy and fix study — **REJECT** → [crashanalysis.md](crashanalysis.md)
- **Themis** — 52 real, reproducible Android crash bugs from 20 categories of apps, packaged as ground truth for evaluating GUI testing tools — **REJECT** → [themis.md](themis.md)
- **AndroR2** — 90 manually reproduced Android bug reports with buggy APKs and reproduction scripts — **REJECT** → [andror2.md](andror2.md)

## Mine first (ranked shortlist for the Android growth pass)

1. **MobileDev-Bench** — the only source of real Android-*app* issue→fix pairs with executable tests at any scale; where Android-shaped failures (lifecycle, manifest, resources, multi-file fixes) come from.
2. **Kotlin-bench** — Nova's exact language and platform in the gold-standard record shape; only 100 records, so mine all of it.
3. **AppEval** — 200 fresh Android/Kotlin tasks whose acceptance rule *is* fail-on-buggy/pass-on-fixed on the installed app; mine it as soon as its public data release is confirmed (see its entry — paper verified, release not yet).
4. **DroidDefects** — the richest WHY detail of any Android set (a written root cause per case); small (33 full cases) but directly feeds the crash/exception entries.
5. **DroidLeaks** — 292 Android resource-leak records with studied cause patterns (forgot-to-release, exceptional paths); feeds the lifecycle/resource slice.
6. **DataLoss Benchmark** — 110 faults in the most Android-specific failure family there is (state loss across rotation/stop-start), each with a fail→pass GUI test.
7. **AppLeak** — 40 more leak faults, every one confirmed and test-reproducible; small, mine after DroidLeaks.

## Honest gaps

- **There is no Android twin of BugsInPy.** No large, hand-curated, per-bug Android dataset exists where every bug carries a named triggering test, an isolated fix, and the cause in words. The closest substitutes are MobileDev-Bench (app-level tasks, big multi-file patches rather than isolated bugs), AppEval (right acceptance rule, release unverified), DroidDefects (complete why/how, but only 33 full cases), and Kotlin-bench (gold shape, only 100 tasks).
- **No phone-side source earned USE IT.** Everything on this shelf needs extraction and rewriting into per-bug entries; the three REJECTs fail on missing fixes (Themis, AndroR2) or missing per-bug fix pairing (CrashAnalysis).
- **The phone-side shelf skews old and Java-era.** DroidLeaks was last updated 2018, the DataLoss benchmark and AppLeak are 2019, DroidDefects is explicitly unmaintained, AndroR2 and Themis are 2021. Modern Kotlin Android coverage rests on just three sources: MobileDev-Bench (whose exact Android-only count the project does not state separately — unverified), Kotlin-bench (100), and AppEval (200, release unverified).
- **Near-misses excluded by the phone-side rule** (examined firsthand, all real datasets, all desktop/server-side): GitBug-Java (199 recent Java bugs, fail-to-pass by construction — the strongest Java set found, but server/library Java); Bugs.jar (1,158 Apache-project bugs, each with bug report + developer patch + test results in its own folder); Bears (251 CI-mined Java bugs, 118 still reproducing per its own README); Multi-SWE-bench's Java slice (128 verified instances) and SWE-bench Multilingual's Java slice (43 instances) — library Java, not phone apps; DefextsKotlin (225 Kotlin bugs with patches — Kotlin, but JVM projects generally, not phone apps); BugSwarm (3,091 CI fail-pass pairs — uncurated, many pairs are build/test failures rather than bug fixes); MUBench (API-misuse detector benchmark for desktop Java; no separate MuBench-Android repo exists). GitBug-Actions is the mining framework behind GitBug-Java — a tool, not a dataset.
- **No AOSP-issue-mined Android bug set was found** — nobody appears to have published an indexable dataset mined from the Android platform's own issue tracker with fix pairing. Two on-bar Android benchmarks (DataLoss, AppLeak) live on GitLab rather than GitHub, which is why they are easy to miss in a GitHub-only hunt.
