# Hermitage — what isolation levels actually do, tested by hand

- **Link:** https://github.com/ept/hermitage (Martin Kleppmann; background research for *Designing Data-Intensive Applications*)
- **Verdict: TAKE THE KNOW** — the canonical WHY for concurrency anomalies (every anomaly defined, demonstrated, and tabulated per database), but it deliberately carries no fixes: the failures are specification-vs-claim mismatches, so it teaches causes, never HOW.

## What it holds (verified from the repo)

Per the README: "a suite of tests that simulates various concurrency issues — some common, some more
obscure — and documents how different databases handle those situations." The repo contains tests for
**8 DBMSs: PostgreSQL, MySQL with InnoDB, Oracle, SQL Server, FoundationDB, CockroachDB, YugabyteDB,
and Memgraph** (ports to other systems live in their own repos, linked from the README).

The tests probe **10 anomaly families** from Adya's formalism: **G0** (write cycles / dirty writes),
**G1a** (aborted reads), **G1b** (intermediate reads), **G1c** (circular information flow),
**OTV** (observed transaction vanishes), **PMP** (predicate-many-preceders), **P4** (lost update),
**G-single**, **G2-item** and **G2** (anti-dependency cycles).

The README's summary table records, per DBMS and claimed isolation level, the *actual* level and which
anomalies are prevented (✓) or allowed (—). The recurring finding: nearly every vendor's "read
committed" is in fact monotonic atomic view, and several "repeatable read" offerings still allow
G2-item, G-single or lost update. Per-database .md files hold the full session transcripts —
two or three concurrent sessions, statements in order, with the observed results.

## Pass evidence

Evidence is observational, and the repo says so itself: "This is a test suite. It obviously cannot
prove that a database always behaves in a certain way, it can only probe certain examples and observe
what happens." Tests are **executed by hand** (open two or three connections, run the queries in
order). An allowed anomaly is a demonstrated failure of the vendor's claim — there is no fixed
version in which the same test passes, because most of these behaviours are documented semantics,
not patched bugs.

## Why / how detail

- **WHY:** the best in this index for its family — precise anomaly definitions from the literature, per-test explanations, and the claims-vs-reality analysis per database.
- **HOW:** none, by design. There are no patches; the remedy is a corrected claim or an application-side workaround, neither of which is a record in this repo.

## Record shape / indexability

Cleanly indexable by (DBMS, isolation level, anomaly): one markdown file per database plus the
summary matrix. Entries for her database would be anomaly lessons with a demonstrated transcript —
a different entry species from bug→fix records, and the entry must say so.

## Size / format

Markdown files and test scripts only. Small.

## Licence / maintenance

No licence stated on the repo page I read. Created 2014-11-06; still the reference repo (~2.7k stars),
last pushed 2024-10-14 — slow-moving because the subject (vendor semantics) moves slowly.
