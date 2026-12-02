# TXBug — 140 transaction bugs with root causes and fixing information

- **Link:** https://github.com/tcse-iscas/TXBug (paper: "Understanding Transaction Bugs in Database Systems", ICSE 2024; archived copy: Zenodo DOI 10.5281/zenodo.10460740)
- **Verdict: TAKE THE KNOW** — the richest WHY/HOW per record on this shelf (manifestation, root cause, impact and fixing information per bug), but it ships as one spreadsheet with prose test cases, so entries must be sliced out row by row.

## What it holds (verified from the repo)

The repo contains exactly two things: `README.md` and `TXBug Set.xlsx`. The README states the dataset
holds **140 transaction bugs (TXBugs)** collected from six widely-used DBMSs — **MySQL, PostgreSQL,
SQLite, MariaDB, CockroachDB, TiDB** — restricted to issues **confirmed by DBMS developers** from
January 2018 to December 2022.

Per the README's detailed description, the spreadsheet carries **in total 150 classification labels
and around 1,400 lines of clear and concise bug descriptions**, including for each bug:

- Database, Bug ID (the upstream issue number, e.g. MySQL bug 103672), Bug URL
- Bug report description (a group of 8 columns)
- Triggering description — the steps to trigger the bug
- Isolation level; transaction mode; number of initial tables and rows
- Transaction structure (11 columns: counts/types of transactions and statements), SQL statement types (24 columns), extra triggering conditions (5), data properties (7)
- Deterministic (whether the bug triggers deterministically)
- Manifestation (failure symptom type); transaction semantic violation type; priority
- **Fixed** (whether fixed, and why not if unfixed); **Fixing Information** (a group of 8 columns)
- Confirmed duration for unfixed bugs; whether existing detection approaches can catch it (3 columns)

The transaction test cases themselves — initial database building statements, transaction statements,
and the statement execution order — are included in the descriptions.

## Pass evidence

Fix evidence is recorded, not executed: the Fixed flag plus the 8-column fixing information and the
linked upstream issue/patch. The bugs were all developer-confirmed, and the studied set is fixed-status
annotated. There is no runnable fail-on-buggy/pass-on-fixed harness — the test cases are text inside
spreadsheet cells.

## Why / how detail

- **WHY:** the strongest on this shelf. The parent study analyses each bug's manifestation, root cause, impact and fixing; per record you get the semantic-violation type and manifestation labels, and the paper's root-cause taxonomy behind them.
- **HOW:** the Fixing Information columns plus the upstream issue/patch link per bug. The diff itself is one hop away.

## Record shape / indexability

One row per bug in a single .xlsx — an index can point at (DBMS, Bug ID) pairs immediately, but
turning a row into an entry means unpacking ~150 columns of grouped labels and prose. No per-bug files.

## Size / format

One spreadsheet; the Zenodo archive of the same artifact is a 237.1 kB zip. Trivially small.

## Licence / maintenance

No licence visible in the repo. The repo is a single commit (created 2024-01-11) — a frozen artifact,
with the Zenodo deposit as its archival twin. Frozen is fine here: the collection window closed in 2022 by design.
