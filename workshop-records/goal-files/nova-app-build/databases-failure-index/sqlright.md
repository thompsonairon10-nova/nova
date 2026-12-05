# SQLRight — 18 confirmed logic bugs, no published per-bug records

- **Link:** https://github.com/psu-security-universe/sqlright (artifact: https://github.com/psu-security-universe/sqlright-artifact; paper: "Detecting Logical Bugs of DBMS with Coverage-based Guidance", USENIX Security 2022)
- **Verdict: REJECT** — real, confirmed, mostly fixed bugs, but neither repo publishes a single per-bug record; the count lives in the paper's prose, so there is nothing an index can point at.

## What it holds (verified from the paper and artifact appendix)

The paper states the result precisely: SQLRight "detects **18 logical bugs** from two well-tested
DBMSs, **SQLite and MySQL**. **All bugs have been confirmed and 14 of them have been fixed**"
(evaluation also ran against PostgreSQL). Its one fully-worked example is a genuine logic bug,
explained in a listing: SQLite's improper optimisation of `DISTINCT` over a unique partial index
returns a duplicated row (`SELECT DISTINCT pid … WHERE pid = 10` yields `10, 10` instead of `10`).

The two GitHub repos hold the fuzzer source and the USENIX artifact (whose appendix describes
reproducing the paper's figures and tables — coverage, validity rates, bug counts in aggregate).
Neither contains a bug list, per-bug reproducers, or links to the 18 reports.

## Pass evidence

Aggregate only: "all confirmed, 14 fixed" is developer-verified pass evidence for the set, but it is
not attached to individual, enumerable records a miner can open.

## Why / how detail

- **WHY:** one worked example in the paper (above); the other 17 bugs get no individual cause discussion in any repo artifact I could read.
- **HOW:** the fixes exist upstream (SQLite forum / MySQL tracker), unlinked from the repos.

## Record shape / indexability

None. Contrast Squirrel (squirrel.md): its bugs are enumerable via a paper appendix table plus 12
CVE records. SQLRight has no equivalent enumeration — that, not the bug quality, is why it fails the bar.

## Size / format

Tool source + artifact; no data component.

## Licence / maintenance

MIT (per the artifact appendix). Repos are static 2022 research artifacts.
