# SQLancer impact dataset — the project's own bug records, published as data

- **Link:** https://github.com/sqlancer/sqlancer.github.io (records in `_data/impact/`; tool: https://github.com/sqlancer/sqlancer)
- **Verdict: TAKE THE KNOW** — the largest verified DBMS bug shelf in existence and the only one maintained as structured data, but each record's fix lives one hop away in an upstream tracker, so entries must be assembled, not dropped in.

## What it holds (verified from the repo)

The SQLancer project's website repo carries its impact records as data, not prose: JSON files under
`_data/impact/`, one file per kind of claim, each validated against a schema in `schemas/impact/`,
and — per the repo README — "every record carries the primary source that justifies it." A weekly
automated pipeline proposes record updates by pull request; corrections are handled in public.

The site computed from those records (sqlancer.github.io) states:

- **2,000+ bugs found** in total; **21 DBMSs supported** by the tool; bugs found in **41 systems** counting forks and tools built on it.
- SQLite slice (its own page, computed from `_data/impact/`): **222 bugs credited** to SQLancer from **241 reports** (19 rejected reports are kept in the dataset for transparency and excluded from counts). Status: **210 fixed, 11 fixed in documentation, 1 confirmed**. By symptom: 90 logic bugs, 44 unexpected errors, 42 crashes, 2 hangs, 44 unclassified. By reporter: Manuel Rigger 178, bajinsheng 22, Zhaokun Xiang 12, Chi Zhang 6, Axel Teo 4.

The underlying oracles are the literature's main line: PQS (121 bugs in SQLite/MySQL/PostgreSQL, 96 fixed or verified), NoREC (159 bugs across PostgreSQL/MariaDB/SQLite/CockroachDB, 141 fixed), TLP, and later CODDTest (45 bugs, 33 fixed) — all integrated in the one tool, all feeding this dataset.

## Pass evidence

Per record: the upstream report link, its status (fixed / confirmed / fixed-in-documentation), and the
reproducer — the generated schema + query that demonstrates the wrong result, crash, or error.
A "fixed" status is developer-verified pass evidence: the reproducer stops failing on the patched build.
It is recorded evidence, not a runnable fail/pass pair shipped in the repo.

## Why / how detail

- **WHY:** at record level, a symptom class (logic / crash / unexpected error / hang) plus the technique (oracle) that exposed it. Root-cause prose lives in the linked upstream report and discussion.
- **HOW:** the fix itself is the upstream commit referenced from the report — one hop away, not in this repo.

## Record shape / indexability

Excellent shape, wrong completeness: one JSON record per claim, schema-checked, with the primary
source attached. An index can point at records directly (by DBMS, by symptom, by status) — but a
finished entry for her database still needs the upstream hop for cause and fix.

## Size / format

A Jekyll site repo; the dataset is the `_data/impact/` JSON tree plus generated `stats.json`.
Small — kilobytes-to-megabytes of JSON, no binaries.

## Licence / maintenance

No licence stated in the repo metadata I read. Maintenance is the best on this shelf: repo created
2023-05-27, an automated impact pipeline runs weekly and opens PRs, and the project invites
corrections via issues ("The dataset is meant to be corrected in public").
