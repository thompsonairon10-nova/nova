# Swift Language Bugs (QRS 2023) — REJECT

**Link:** paper: Wu, Yu, Wang et al., "Toward Understanding Bugs in Swift
Programming Language", QRS 2023, DOI 10.1109/QRS60937.2023.00021 ·
underlying tracker: https://github.com/apple/swift/issues

**What it holds (verified from the paper):** the largest Swift bug
collection ever described. From the apple/swift GitHub tracker through
June 2023 the authors extracted **7,686 closed-and-resolved bug reports**,
linked **2,749 fixing PR revisions**, and collected **4,880 bug-revealing
test cases** (reproducer scripts given in the issue descriptions). Findings:
77.27% of bugs sit in the Compiler component; 85.67% of symptoms are
crashes; 64.77% of fixes are under 100 lines. A random sample of **180 bugs
was manually root-caused** (semantic errors, environment and configuration
causes dominate).

**Why it fails the bar:** the corpus itself was never released. The paper
contains no dataset-availability statement and no repository link — the
only URL in it is the tracker the data was scraped from. There are no
per-bug records to point an index at: no downloadable file pairs an issue
with its reproducer, its fixing PR and its root cause. The 180 root causes
exist only as aggregate statistics in the paper's tables.

**Pass evidence / why / how, as published:** all three exist in the
underlying tracker (an issue's reproducer fails before, the linked PR
fixes it) — but assembling them means re-running the authors' whole
mining pipeline against apple/swift issues and re-doing the linkage and
screening (852 feature/improvement issues filtered, duplicates resolved)
oneself. That is building a new dataset, not mining a released one.

**Record shape / size / licence:** none — nothing was published in any
format, under any licence.

**Maintenance:** the study is a fixed 2023 snapshot (data deadline June
2023); the tracker itself is live and has grown since.

**Verdict: REJECT** — the richest Swift failure material in existence on
paper, and the clearest case of this index's recurring disease: the
records live and die inside the apple/swift issue tracker, and nothing
per-bug was ever released to mine.
