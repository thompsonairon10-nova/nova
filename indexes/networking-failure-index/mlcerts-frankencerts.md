# MLCerts / Frankencerts lineage (TLS certificate-validation corpora)

- **Link:** https://github.com/rub-softsec/MLCerts (opened firsthand 2026-11-21;
  ICSE 2026 artifact, CC-BY-4.0). Datasets on Zenodo: 12 synthetic certificate
  datasets, MLCerts (1M certificates), Frankencerts (8M), Transcert (30K).
  Frankencerts is the lineage's origin (mutated real-world certificates used
  for differential testing of TLS stacks).
- **Verified counts:** 26 distinct discrepancies across 5 TLS libraries in the
  MLCerts evaluation — Transcert accounting for 20 and Frankencerts for 2 of
  the per-library maxima (of 30 possible) in the repo's results table.
- **Pass evidence:** NONE in fix form. A "discrepancy" means two TLS libraries
  disagree on a certificate's validity — it does not by itself establish which
  library is wrong, and no failing-test/passing-test pair is shipped.
- **WHY:** Only at the class level (certificate-validation divergence between
  implementations). No per-bug root-cause records.
- **HOW:** ABSENT — the corpora ship certificate inputs, not fixes. This is the
  clause the whole lineage fails.
- **Record shape:** Bulk certificate files (millions of generated/mutated
  certs) plus aggregate discrepancy tables — no per-bug entries an index can
  point at.
- **Size/format:** Very large (1M–8M certificates per corpus, Zenodo-hosted);
  the GitHub repo is the generator/evaluation artifact.
- **Licence/maintenance:** CC-BY-4.0 (RUB-SysSec); actively published research
  lineage (Frankencerts 2014 → MLCerts, ICSE 2026).
- **Verdict: REJECT** — differential discrepancy corpora: inputs without fixes
  or per-bug records; they fail HOW and the per-record clause outright.
