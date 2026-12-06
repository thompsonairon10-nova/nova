# Jepsen — consistency analyses of production databases (not a dataset)

- **Link:** https://github.com/jepsen-io/jepsen (checker: https://github.com/jepsen-io/elle; analyses: https://jepsen.io/analyses)
- **Verdict: REJECT** — the task's own named case: these are analyses, not datasets. Each report is a narrative essay about one system version; there are no per-bug records, and fixes (when any) are vendor-side and never paired back — nothing here an index can slice.

## What it holds (verified from the repos and published analyses)

Jepsen is a testing framework plus a long-running series of per-system consistency analyses
(e.g. MySQL 8.0.34; MariaDB Galera Cluster 12.1.2). The analyses are published as essays on
jepsen.io; the code lives in the jepsen-io GitHub org as the framework repo, per-system test repos,
and **Elle**, the black-box transactional checker ("Elle has found unexpected anomalies in every
database we've checked, ranging from internal consistency violations to anti-dependency cycles to
dirty read to lost updates to realtime violations").

The findings are real failures of real claims. Two verified examples:

- **MySQL 8.0.34**: Repeatable Read confirmed to allow G2-item, G-single and lost update; shown with Elle to also violate internal consistency and Monotonic Atomic View; AWS RDS MySQL clusters "routinely violate Serializability."
- **MariaDB Galera Cluster 12.1.2**: committed transactions lost in two crash scenarios; P4 (lost update) allowed even without faults, against a claimed level "between Serializable and Repeatable Read"; stale reads exhibited regularly.

## Pass evidence

Each analysis demonstrates anomalies with concrete, reproducible histories (Elle emits the minimal
witnessing transaction sets). But there is no fail→pass pairing: many findings are "the system
behaves as designed and the documentation overclaims," which vendors answer by editing docs or not
at all — not by shipping a fix a test can pass against.

## Why / how detail

- **WHY:** superb — arguably the best explanatory writing on consistency failures anywhere in this index's orbit (histories, cycle graphs, formalism per finding).
- **HOW:** absent as data. Remediation belongs to each vendor, on their own timeline, unlinked from the analyses.

## Record shape / indexability

The unit of record is the essay (one per system-version), not the bug. A single analysis may contain
a dozen distinct anomalies with no IDs, no statuses, and no fix links. Slicing essays into entries
would be authorship, not mining.

## Size / format

Dozens of analyses as web essays + PDF; code repos are Clojure test harnesses. Large, unstructured
for this purpose.

## Licence / maintenance

The framework and Elle are open source and actively developed (Elle's README notes it is "still
under active development"); analyses continue to appear (a 2025 Galera analysis is among the latest).
Active — and still not a dataset.
