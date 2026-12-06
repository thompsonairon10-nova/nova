# CVEfixes — web/JavaScript slice

**Link:** https://github.com/secureIT-project/CVEfixes · Paper: "CVEfixes:
Automated Collection of Vulnerabilities and Their Fixes from Open-Source
Software", PROMISE 2021 (Bhandari, Naseer, Moonen) · Dataset: Zenodo DOI
10.5281/zenodo.4476563

## What it holds

A comprehensive, automatically collected vulnerability-and-fix dataset built
from the U.S. National Vulnerability Database. Totals from the repo's own
README, **release v1.0.8** (all published CVEs up to 23 July 2024): **11,873
CVEs, 12,107 vulnerability-fixing commits, 4,249 open-source projects, 272 CWE
types**, with source code before and after the change for 51,342 files and
138,974 functions.

The entry covers **the web/JavaScript slice** of that whole. **Count honesty:**
the repo publishes no per-language tally, and the slice's size can only be had
by querying the Zenodo SQL dump — no number is invented here. JavaScript
projects are a substantial population inside 4,249 projects, but "substantial"
is all the repo supports.

## Pass evidence

**None ships.** CVEfixes records the fix commit a CVE points to; it does not
run tests and offers no fail-to-pass evidence. The fix's authority is the CVE
record itself — a maintainer-attributed security fix — which is weaker than the
bar's clause (1) in its executed form. Priced into the verdict.

## Why / how detail

Why: the CVE description and its CWE classification — the vulnerability in
words, with its weakness class, per record. How: the strongest part — the
actual fixing commit with **before/after source at commit, file and method
level**, interlinked in a relational schema (CVE ↔ commit ↔ file ↔ method).

## Record shape / indexability

A relational database (SQL dump via Zenodo), not per-bug files: one CVE row
joins to its fixing commits, changed files and changed methods. Indexable after
a query-and-flatten step; records are uniform once extracted.

## Size / format

The GitHub repo holds the *collection code*, not the data (GitHub storage
limits) — the dataset itself is the Zenodo SQL release. Full-corpus weight;
a miner pulls the dump once and filters by language/project.

## Licence / maintenance

Code MIT, data CC BY 4.0 (repo badges, verified). Maintained through periodic
releases (6 releases; v1.0.8 current at this hunt, covering CVEs to 2024-07-23).

## Verdict

**TAKE THE KNOW** — the biggest why/how mine on the web shelf: 11,873 CVEs with
real fixing commits at method level, its web slice included; a mining source —
last in the shortlist — because it ships zero pass evidence and the slice must
be cut out of a SQL dump before a single entry exists.
