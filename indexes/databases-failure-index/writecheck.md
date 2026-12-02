# WriteCheck — 35 studied critical transaction bugs + its own detected set

- **Link:** https://github.com/tcse-iscas/WriteCheck (paper: "Simple Testing Can Expose Most Critical Transaction Bugs", PVLDB 18(8), 2025)
- **Verdict: TAKE THE KNOW** — small, in-repo, per-bug records for the write-specific-serializability family; a mining source because the set is only 35 + 22 records and the fix side is by reference to upstream issues.

## What it holds (verified from the repo)

The repo root contains `studied-bugs.xlsx`, `detected-bugs.md`, the `writecheck/` tool source, a
README and an MIT licence. The README describes the package plainly:

- **studied-bugs**: "a bug set of our studied **35 real-world transaction bugs**"
- **detected-bugs**: "a bug list of the transaction bugs found by WriteCheck"
- **writecheck/**: the tool's source code (implemented by extending SQLancer)

The paper supplies the verified numbers behind those files: the 35 studied bugs are the *critical*
transaction bugs drawn from six production DBMSs (MySQL, PostgreSQL, SQLite, MariaDB, CockroachDB,
TiDB); evaluating the tool on the latest versions of the same six systems **found 22 write-specific
serializability violations, 11 of which were confirmed as new critical transaction bugs**.

Honest overlap note: the 35 studied bugs come from the same research group's TXBug collection
(see txbug.md) — this is a focused re-slice of that shelf plus a new detected set, not 35 unrelated bugs.

## Pass evidence

Each studied bug is a real, developer-confirmed transaction bug (the parent collection's criterion).
Each detected violation is a concrete concurrent schedule whose final state violates write-specific
serializability; the 11 confirmations are developer-verified. The schedules are the reproducers —
deterministic statement interleavings recorded in the bug list, not an automated test suite.

## Why / how detail

- **WHY:** the paper's central finding is the why: most critical transaction bugs violate one checkable property (write-specific serializability), and the studied set is labelled accordingly. Per-bug cause detail rides in the spreadsheet's study fields.
- **HOW:** by reference — bug IDs link to the upstream issues where the fixes landed. No patches in-repo.

## Record shape / indexability

Good small shape: one spreadsheet (35 rows) + one markdown bug list. An index can point at every
record today; entries still need the upstream hop for the fix.

## Size / format

One .xlsx + one .md + tool source. Small.

## Licence / maintenance

MIT licence (in repo). Repo created 2025-05-22, 3 commits — a fresh, static artifact repo.
