# NEZHA

- **Link:** NEZHA differential fuzzer (paper: "NEZHA: Efficient Domain-Independent
  Differential Testing", IEEE S&P 2017; authors' publication pages). No public
  per-bug dataset with fixes could be located or verified on GitHub as of
  2026-11-21.
- **Verified counts (from the paper):** 778 discrepancies found across its
  evaluation targets — TLS implementations, file parsers and other
  differentially-tested programs. The paper reports that the vulnerabilities
  among them were confirmed and fixed by the respective vendors.
- **Pass evidence:** NONE packaged. "Confirmed and fixed" is asserted at the
  paper level; no per-bug failing/passing test pairs are published with the
  tool.
- **WHY:** At the class level only — semantic discrepancies between
  implementations of the same specification. A discrepancy does not identify
  which side is wrong without separate analysis, and no per-bug root-cause
  records are published.
- **HOW:** ABSENT from any public artifact — the fixes were made inside the
  vendors' projects and are not collected, linked per-bug, or shipped.
- **Record shape:** Aggregate discrepancy counts in the paper; no per-record
  entries an index can point at.
- **Size/format:** Tool + paper; no dataset release verified.
- **Licence/maintenance:** Research tool (2017); no maintained bug corpus.
- **Verdict: REJECT** — discrepancy counts without a public per-bug dataset
  with fixes fail the HOW and per-record clauses; the networking (TLS) slice
  cannot be separated from the aggregate numbers at all.
