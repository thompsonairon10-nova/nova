# SQLite official mirror — a whole engine's fail→pass history, unindexed

- **Link:** https://github.com/sqlite/sqlite (official Git mirror; the urtext is the Fossil repo at sqlite.org)
- **Verdict: TAKE THE KNOW** — the deepest single-engine archive of bugs paired with their fixes and regression tests, but there is no bug index at all: entries exist only as (fix check-in, test check-in) pairs that a miner must discover in 33k commits of history.

## What it holds (verified from the repo)

The mirror carries the **complete SQLite source tree back to 2000-05-29**: **33,302 commits, 392 tags**,
the engine source in `src/`, and the public test suite in `test/` — TCL scripts (`.test` files) run by
an augmented interpreter (`testfixture`), per the README's source-tree map. The README also states the
limit honestly: "The tree includes many tests and some documentation, though **additional tests and
most documentation are managed separately**" — the project's large proprietary TH3 test harness is
not here.

SQLite's development practice is what makes this a failure source at all: bug fixes land as check-ins
whose comments name the ticket, and regression tests are added to `test/` alongside fixes. The bug
tracker itself (and the canonical check-in names) lives in Fossil on sqlite.org; the mirror's README
warns that Git names differ from the official names, which appear in a footer on each check-in comment.

## Pass evidence

The strongest form on this shelf, when you can find the pair: a regression test that fails on the
pre-fix check-in and passes on the fix check-in, both in the same history. But nothing enumerates
the pairs — no file lists "bugs and their tests." Finding them is commit archaeology (search
check-in comments for ticket references, walk the test files added in the same window).

## Why / how detail

- **WHY:** the check-in comment and the linked Fossil ticket discussion (off-GitHub) — often terse, sometimes a full analysis.
- **HOW:** the fix diff itself, in the history — the only source in this index where the actual patch is inside the same repository as the record. The catch is purely that you must mine to pair them.

## Record shape / indexability

No records, only raw material: `test/*.test` files and a linear history. An index must be *built*
(by DBMS-version, ticket hash, test file) before anything can be sliced — the largest upfront cost
of any source here, against the largest payoff.

## Size / format

A full engine source tree with 25 years of history — hundreds of megabytes as a working clone.
The data of interest (test files, check-in comments) is a small fraction of it.

## Licence / maintenance

SQLite is public domain (LICENSE.md in repo; GitHub's detector reports "Other / NOASSERTION").
The mirror is continuously updated from the Fossil urtext — maintenance is upstream's, and total.
