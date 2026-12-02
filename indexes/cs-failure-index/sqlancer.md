# SQLancer (the DBMS bug harvest)

**Link:** https://github.com/sqlancer/sqlancer · Paper: "Testing Database Engines via Pivoted Query Synthesis", Rigger & Su, OSDI 2020 (plus the NoREC, TLP, DQE, QPG and CERT papers listed in the repo)

## What it holds

Read this entry differently from the other nine: **SQLancer is not a dataset — it
is a database-engine testing tool, and the source here is its bug harvest.** In its
README's own words, "SQLancer has found hundreds of bugs in mature and
widely-known DBMSs." The hardest verified tally is from its OSDI 2020 paper:
**123 bugs reported in SQLite, MySQL and PostgreSQL, 99 of which were fixed or
verified** (the paper's breakdown: 65 SQLite, 25 MySQL, 9 PostgreSQL). The bugs
are predominantly **logic bugs** — the engine silently returning a wrong result
set — plus crash and internal-error bugs, found by test oracles (Pivoted Query
Synthesis, NoREC, Ternary Logic Partitioning, and successors) that manufacture
queries whose correct result is known in advance. As of January 2025 the tool
supports 21 database systems, from SQLite, MySQL, PostgreSQL and DuckDB to TiDB,
CockroachDB and ClickHouse.

This is the only door in the index to **production database-engine failures** — a
CS area (query optimization, index handling, ternary logic) that no bug benchmark
covers, because engines' failures are found by fuzzing-style oracles, not mined
from commits.

## Pass evidence

Every found bug comes with a **reduced, reproducing SQL test case**: the tool logs
the exact statements that trigger the wrong result (it even ships a reducer to
minimize them). The pass side is the fixed upstream release — after the engine's
developers fix the bug, the same statements return the correct result. For the
OSDI tally, that arc is confirmed by the "fixed or verified" status of 99 of the
123 reports.

## Why / how detail

Both live **upstream, per bug**: the engine's own tracker — SQLite's ticket
system, bugs.mysql.com, the PostgreSQL mailing lists — carries the report
discussion, the developers' diagnosis and the fix commit. The SQLancer repo itself
keeps **no per-bug records**; its papers and talks cite individual tickets as
examples. An index entry therefore has to be harvested ticket by ticket, pairing
each tracker record with its reproducing query.

## Record shape / indexability

None in-repo — this is the weakest record shape in the ten, stated plainly. What
exists: a maintained tool (MIT licence; ~2,800 commits; active), its papers with
per-engine tallies, and hundreds of upstream tickets that follow the engines' own
per-bug formats. Indexable only after a harvesting pass builds the records.

## Size / format

The harvest is scattered across at least three tracker systems and a decade of
reports. Each individual record, once harvested, is small and rich: a minimal
wrong-result query, the expected vs actual result, and the fix.

## Licence / maintenance

The tool is MIT-licensed and actively maintained on GitHub. The bug records belong
to the upstream engines' trackers and their respective processes.

## Verdict

**TAKE THE KNOW** — hundreds of real logic bugs in production database engines
(its OSDI paper alone: 123 reported in SQLite/MySQL/PostgreSQL, 99 fixed or
verified), each with a minimal reproducing query: a mining source because the
records live in upstream bug trackers, not in the repo — the repo is the tool, not
the dataset, and the harvest must be assembled ticket by ticket. It earns its slot
as the sole source of wrong-result engine failures, a family nothing else here
covers.
