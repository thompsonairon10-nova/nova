# Databases Failure Index — real DBMS & data-layer failures, mined from GitHub

## How an agent uses this

Scan this file first. Each line is one source: what it holds, the verified headline count, and a verdict.
Open only the entry file for a source you intend to mine. Each entry states what the records are,
what pass evidence and why/how detail they carry, and what assembly work stands between the source
and a finished database entry. Verdicts: **USE IT** (drops into her database nearly as-is),
**TAKE THE KNOW** (a mining source — valuable after extraction/rewriting), **REJECT** (fails the bar:
no per-bug records, no pass evidence, or no fix detail to mine).

The bar every source was held to: real failures with (1) pass evidence — a test that fails before the
fix and passes after, or an equivalently verified fix; (2) WHY detail; (3) HOW detail — the actual fix;
(4) per-record entries an index can point at. Counts are taken from the repos themselves (README,
data files, or the paper the repo hosts) and each entry says which.

## The 10

1. **SQLancer impact dataset** — 2,000+ verified DBMS bugs across 21 supported systems, published as schema-validated JSON records → TAKE THE KNOW → [sqlancer-impact.md](sqlancer-impact.md)
2. **TXBug** — 140 developer-confirmed transaction bugs from 6 DBMSs, ~150 labels per bug incl. root cause and fixing info → TAKE THE KNOW → [txbug.md](txbug.md)
3. **WriteCheck** — 35 studied critical transaction bugs (xlsx) + 22 newly detected violations, 11 confirmed → TAKE THE KNOW → [writecheck.md](writecheck.md)
4. **Leopard** — 23 isolation-related bugs (TiDB 12, MySQL 5, PostgreSQL 2, OpenGauss 2, OceanBase 2) with per-bug reproducers → TAKE THE KNOW → [leopard.md](leopard.md)
5. **Hermitage** — 10 concurrency-anomaly families hand-tested against 8 DBMSs, with per-database transcripts → TAKE THE KNOW → [hermitage.md](hermitage.md)
6. **Squirrel** — 63 memory-error bugs in SQLite/MySQL/MariaDB, 52 fixed, 12 with CVEs → TAKE THE KNOW → [squirrel.md](squirrel.md)
7. **SQLite official mirror** — full engine history since 2000 with the public TCL regression-test tree; fixes land with tests → TAKE THE KNOW → [sqlite-mirror.md](sqlite-mirror.md)
8. **SQLRight** — 18 confirmed logic bugs in SQLite/MySQL, 14 fixed — but no per-bug records published in either repo → REJECT → [sqlright.md](sqlright.md)
9. **APOLLO** — 10 performance regressions in SQLite/PostgreSQL, 7 confirmed — repo holds the toolchain, zero bug records → REJECT → [apollo.md](apollo.md)
10. **Jepsen** — narrative consistency analyses of production databases — analyses, not a dataset; no per-bug fix pairing → REJECT → [jepsen.md](jepsen.md)

## Mine first (ranked shortlist)

1. **SQLancer impact dataset** — the only large, structured, still-maintained bug record set in the field; start with the SQLite slice (222 credited bugs, 210 fixed).
2. **TXBug** — the deepest WHY/HOW per record anywhere on this shelf (root causes + fixing information per bug); the transaction slice of her database should come from here.
3. **WriteCheck** — small and in-repo; complements TXBug with the write-specific-serializability angle (note: its 35 studied bugs are drawn from the TXBug collection — same research group; the artifacts are separate).
4. **Hermitage** — the canonical WHY for isolation anomalies; mine alongside TXBug/WriteCheck so transaction entries carry the anomaly definitions, not just instances.
5. **Leopard** — isolation bugs outside the TXBug set (TiDB-heavy); costs PDF extraction.
6. **SQLite mirror** — the deepest single-engine fail→pass archive, but the index must be built by commit/test archaeology; a project, not a pass.
7. **Squirrel** — CVE-anchored memory bugs; highest reconstruction effort per record, so last of the mining sources.

## Honest gaps

- **No source earned USE IT.** Unlike QuixBugs on the CS shelf, nothing in databases ships self-contained per-bug records with the fix diff in the same repo. Every mining source here needs assembly: the fix almost always lives one hop away, in an upstream tracker.
- **ORM / application data-layer bugs: no public per-bug dataset exists that I could verify.** The ORM literature studies usage and evolution, not bug corpora. Hibernate/Django/ActiveRecord trackers hold the raw material, unmined.
- **Migration failures: no corpus found.** Schema-evolution datasets exist for study; failure records with fixes do not, as a published set.
- **The NoSQL ODC dataset is not public data.** A literature dataset of 4,096 ODC-classified defects across MongoDB, Cassandra and HBase exists (JSS study), but no GitHub data release could be verified, so it is not counted among the 10.
- **Kangaroo** (50 new bugs across SQLite/PostgreSQL/MySQL via multi-plan execution) — its paper said the code would be released; no verified public repo or bug dataset, so it is excluded rather than padded in.
- **CODDTest** (45 bugs across SQLite/MySQL/CockroachDB/DuckDB/TiDB, 33 fixed) is real but folded into SQLancer — no standalone per-bug dataset verified, so it takes no separate entry.
- **SQLLogicTest** (the SQLite-derived logic-test corpus, ported in several GitHub repos) records tests with expected results, not bugs — a near-miss, not a source.
- **The real HOW for many entries sits off-GitHub**: bugs.mysql.com, the PostgreSQL mailing lists, MariaDB's JIRA and sqlite.org's Fossil timeline hold the fix discussions. This index points at them; it cannot absorb them.
