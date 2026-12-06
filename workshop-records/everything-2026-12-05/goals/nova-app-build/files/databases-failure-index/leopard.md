# Leopard — 23 isolation-related bugs with per-bug reproducers (in PDF)

- **Link:** https://github.com/DBHammer/Leopard (bug list: `Bug-List.pdf` in repo; technical report in repo)
- **Verdict: TAKE THE KNOW** — genuine per-bug records with triggering interleavings and fixed/confirmed status, but they are locked in a PDF and a reproducer folder, so mining means extraction work per bug.

## What it holds (verified from the repo)

The repo root holds `Bug-List.pdf` ("the bug list we found"), `IL-Description.pdf` (definitions and
implementations of isolation levels in popular DBMSs), `Technical-Report.pdf`, an online-service
folder, and a **`Bug Reproducer` directory** containing "the detailed reproduce step for several bugs."

The bug list's own abstract (from the PDF) states: **23 bugs discovered** in real-world production
DBMSs — **TiDB 12, MySQL 5, PostgreSQL 2, OpenGauss 2, OceanBase 2** — reported as **13 fixed,
15 confirmed and 8 open-reported** (the categories overlap; the paper notes 8 bugs could not be
reproduced because of nondeterministic interleavings among operations, and were left open-reported).

Each bug in the list gets a write-up in the style of: Bug#1 "Dirty write in pessimistic transaction
mode", Bug#2 "Read inconsistency in snapshot isolation", Bug#13 "Select under repeatable read returns
stale version of data" — i.e. the anomaly named, the interleaving that triggers it, and the DBMS's
response.

## Pass evidence

Per bug: fixed / confirmed / open status against the upstream tracker, plus a reproducer (full steps
in the PDF; standalone reproduce steps for several in the repo folder). The reproducers are manual
schedules, not automated fail/pass tests — and the set honestly includes 8 bugs whose reproduction
is nondeterministic.

## Why / how detail

- **WHY:** strong for its family — each bug is explained as an isolation-semantics violation, and the companion IL-Description.pdf documents what each DBMS's isolation levels actually do.
- **HOW:** the fixes are upstream (TiDB/MySQL/PostgreSQL issue trackers); the PDF references them rather than carrying diffs.

## Record shape / indexability

Per-bug numbered records exist (Bug#1…Bug#23) and an index can point at them — but the records are
PDF prose plus a partial reproducer folder, so every entry costs an extraction pass.

## Size / format

Three PDFs + a folder of reproduce steps. Small; the cost is format, not size.

## Licence / maintenance

No licence visible in the repo. Created 2022-11-11, 45 commits — a static research artifact.
