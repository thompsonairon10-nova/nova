# CS Failure Index — 10 sources of real coding/debugging failures across computer science

**Scope:** computer science in the classic breadth — algorithms & data structures,
programming languages & compilers, operating systems & systems code, networks,
databases, and software-engineering fundamentals. Already on the owner's shelf and
**not** re-counted here: BugsInPy, Defects4J, SWE-bench/Verified, CodeNet (RunBugRun
was examined in an earlier hunt and rejected). The phone-side set lives in its own
index (android-failure-index/) and is out of scope here.

## How an agent uses this

Scan this file first. Each line below is one source: what it holds, its verdict, and
the file to open. Open **only** the entry file for the source you need — each entry
carries the full verified detail (counts grounded in the repo/paper itself, pass
evidence, why/how detail, record shape, size, licence, maintenance). Do not load all
ten entries to answer one question.

Verdicts: **USE IT** = drops into an index as-is or nearly · **TAKE THE KNOW** = a
mining source, valuable after extraction/rewriting · **REJECT** = fails the bar (no
pass evidence, no why, or no how), with the grounded reason kept on record so nobody
re-hunts it.

The bar every source was measured against: real failures with (1) pass evidence — a
test that fails on the buggy version and passes on the fixed one, or an equivalently
verified fix; (2) WHY detail — the cause, in words or in a labelled record; (3) HOW
detail — the actual fix (patch/diff/commit/fixed version); (4) per-bug records an
index can point at.

## The 10

- **QuixBugs** — 40 classic algorithm programs in both Python and Java, each with a one-line defect classified into one of 14 defect classes, passing and failing testcases, and the corrected program supplied — **USE IT** → [quixbugs.md](quixbugs.md)
- **ManyBugs** — 185 real defects in nine large open-source C programs (PHP, Python, Wireshark, libtiff, Valgrind, lighttpd, gzip, GMP, FBC), each with at least one developer patch and a developer-written test case, across 5.9M lines of code and 10,000+ tests — **TAKE THE KNOW** → [manybugs.md](manybugs.md)
- **IntroClass** — real novice C defects in student versions of six intro assignments: 998 defects per its paper; the current distribution's own table counts 1,143 submissions carrying 572 unique defects, each with per-test pass/fail metadata — **TAKE THE KNOW** → [introclass.md](introclass.md)
- **Codeflaws** — 3,902 real defects from 7,436 Codeforces C programs, each a rejected→accepted submission pair with dual test suites, automatically classified across 39 defect classes derived from the buggy/fixed diff — **TAKE THE KNOW** → [codeflaws.md](codeflaws.md)
- **CoREBench** — 70 realistically complex regression errors in GNU Make, Grep, Findutils and Coreutils, each pinned by its error-introducing commit, its fixing commit, a bug report, and a validating test that passes before the error was introduced and after it was fixed but fails in between — **TAKE THE KNOW** → [corebench.md](corebench.md)
- **Bugs.jar** — real Java bugs across 8 Apache projects (Accumulo, Camel, Commons-Math, Flink, Jackrabbit-Oak, Log4j2, Maven, Wicket); its paper reports 1,158 bugs (the repo README prints no total), each packaged with its JIRA bug report, the developer patch, and test results — **TAKE THE KNOW** → [bugsjar.md](bugsjar.md)
- **Bears** — 251 reproducible Java bugs from 72 GitHub projects, each admitted only after executing the test suite on both versions: a test fails on the buggy version and none fails on the patched version — **TAKE THE KNOW** → [bears.md](bears.md)
- **GitBug-Java** — 199 Java bugs from the 2023 commit history of 55 repositories, each a fail-to-pass pair packaged in a fully offline-reproducible environment — **TAKE THE KNOW** → [gitbug-java.md](gitbug-java.md)
- **Refactory** — 1,783 real buggy Python submissions (plus 2,442 correct ones) from 361 students over five intro-course assignments, with per-assignment test suites and reference solutions — **TAKE THE KNOW** → [refactory.md](refactory.md)
- **SQLancer** — a database-engine testing tool whose bug harvest is the source: hundreds of real logic bugs in production DBMSs per its README; its OSDI 2020 paper alone reports 123 bugs in SQLite/MySQL/PostgreSQL, 99 fixed or verified, each with a reproducing SQL test case — **TAKE THE KNOW** → [sqlancer.md](sqlancer.md)

## Mine first (ranked shortlist for a general CS slice of her database)

1. **QuixBugs** — drops in now: 40 algorithms × 2 languages of ready-made entries (signature, defect class, failing test, corrected line).
2. **Codeflaws** — the scale mine: 3,902 defects whose 39-class taxonomy can seed her cause labels for small-program C failures.
3. **ManyBugs** — the production-systems mine: real developer patches + tests inside big C systems (compilers/interpreters, a web server, a network analyzer, libraries).
4. **Bugs.jar** — the Java mine with the richest per-bug packaging: bug report + developer patch + test results per bug.
5. **CoREBench (+ DbgBench)** — the deep-why mine: only 70 errors, but each carries its bug report and both boundary commits; the DbgBench companion adds professional engineers' written diagnoses for 27 of them.
6. **GitBug-Java** — the modern Java mine: 2023 bugs, post-LLM-cutoff, offline-reproducible.
7. **IntroClass + Refactory** — the novice-mistakes mine: how beginners actually break small programs, in C and in Python.

Second wave: **Bears** (sound, but its CI-pair shape overlaps Bugs.jar/GitBug-Java) and
**SQLancer** (yields entries only after harvesting the upstream engine trackers).

## Honest gaps

- **Compilers have no indexable corpus here.** Csmith/EMI-style fuzzing has found
  hundreds of real GCC/LLVM bugs, but the records live one-by-one in GCC Bugzilla and
  the LLVM issue tracker — no per-bug, test-paired GitHub dataset was found in this
  hunt. The only language-implementation failures in the ten ride inside ManyBugs
  (the FBC, PHP and CPython subjects).
- **SIR / Siemens suite — examined and killed.** The Software-artifact Infrastructure
  Repository is a controlled-experiment repository: by its own literature's account
  the majority of its faults are seeded, its test suites were built to maximize
  coverage rather than to record real failures, and the "fix" is the unseeded
  original program. REJECT-grade against this bar; named here so nobody re-hunts it.
- **DeepBugs — examined and killed.** Its corpus is manufactured by transforming
  correct JavaScript (swapped arguments, wrong binary operators, wrong operands) to
  train name-based detectors. No failing tests ship, no fixes ship, and the 102 real
  mistakes its detectors later found are not packaged as per-bug records.
  REJECT-grade: synthetic failures, no pass evidence, no how.
- **BugSwarm — examined, kept out of the ten.** 3,091 fail-pass CI pairs (1,827 Java,
  1,264 Python) is the biggest headline number on this shelf, but a published
  critical review found only 112 of the 3,091 pairs (3.6%) suitable for fault
  localization or repair — the rest fail for build/configuration reasons or are
  duplicate commits — and no cause detail ships. Bears and GitBug-Java cover the
  CI-pair shape with per-bug execution verification instead.
- **ITSP / tutoring-system corpora do not exist as GitHub datasets.** Intro-course
  repair data stays inside course platforms; Refactory is the reachable
  intro-programming corpus, and IntroClass covers the C side.
- **OS kernels:** no indexable GitHub corpus found. Kernel failures at scale live in
  syzbot-style dashboards and distro trackers (a reproducer and a fix commit per
  bug) — a harvest candidate for a future pass, not a dataset today.
- **Networks as a standalone slice is thin.** No network-protocol bug corpus cleared
  the bar; the network material in the ten rides inside ManyBugs (Wireshark 8
  defects, lighttpd 9).
- **Counts that could not be verified from the repo itself:** Bugs.jar's total comes
  from its paper (1,158; some secondary tables say 1,159) because its README prints
  no total. SQLancer's "hundreds of bugs" is its README's own wording; the hardest
  tally is its OSDI 2020 paper's 123 reported / 99 fixed-or-verified. IntroClass's
  paper count (998) and its current distribution table (1,143 submissions / 572
  unique defects) disagree — both are stated in its entry rather than smoothed over.
