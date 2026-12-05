# perf-bugs-mobile (iOS partition) — TAKE THE KNOW

**Link:** https://github.com/amazuerar/perf-bugs-mobile ·
paper: Mazuera-Rozo et al., "Investigating Types and Survivability of
Performance Bugs in Mobile Apps", Empirical Software Engineering 25
(2020), DOI 10.1007/s10664-019-09795-6

**What it holds (verified from the repo):** the study's online appendix.
`raw-data-rq1-taxonomy.csv` contains **500 performance-bug-fixing commits —
250 Android and 250 iOS** — each record carrying the commit URL and a
high-level descriptive tag from the authors' manual classification. The iOS
apps were sampled from the open-source-ios-apps collection hosted on
GitHub (100 iOS apps sampled; the repo's CSVs list the apps that
contributed analysed commits). Companion files list bug-fixing commits
(performance and non-performance) for which the SZZ algorithm identified
a bug-inducing commit — i.e., each fix is also paired with where the bug
was introduced.

**Pass evidence:** none in test form. The evidence standard is the merged
fix commit itself, manually verified by the authors as performance-bug
repairs. There are no failing/passing tests and no executable states.

**Why detail:** a per-iOS-app taxonomy of performance-bug types (GUI
lagging, energy leak, memory bloat and the additional categories the study
identified), but attached to each record only as its high-level tag —
cause lives at pattern level, not as per-bug written analysis. The paper
adds survivability data (performance bugs survive ~90+ days on average)
per category.

**How detail:** the fix is one hop away — each record's commit URL resolves
to the real diff in the app's own repository. The diff is not in the
dataset; it must be harvested record by record.

**Record shape / indexability:** CSV rows (commit URL + tag, per platform).
The iOS slice is a platform filter away — 250 pointable records, the only
native-iOS-app records in this entire index.

**Size / format:** a handful of CSV/XLSX files plus an R analysis script;
kilobytes-to-megabytes.

**Licence / maintenance:** no licence stated in the repo. Frozen — a
single-commit replication package from 2019-10-11, unmaintained since;
the underlying app repos have moved on, so some commit URLs' context has
drifted even though the commits themselves persist.

**Verdict: TAKE THE KNOW** — the only ready-indexed set of real native iOS
app failures with the fix attached (by URL) and studied cause patterns;
it is a mining source because pass evidence is the merged fix commit
rather than a fail-to-pass test, the family is performance bugs only, and
the cause text lives at pattern level, not per bug.
