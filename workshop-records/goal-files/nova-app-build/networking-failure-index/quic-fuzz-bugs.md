# QUIC-Fuzz bug set

- **Link:** https://github.com/QUICTester/QUIC-Fuzz (opened firsthand 2026-11-21);
  the QUIC-Fuzz paper's Table 1 is the bug record of reference.
- **Verified counts:** 11 bugs (M1–M11) found across four QUIC implementations —
  Picoquic/Picotls, Quicly, Xquic and Ngtcp2. All 11 are marked Fixed in the
  paper's table; 2 carry CVEs: CVE-2024-45402 and CVE-2024-45396. The repo root
  contains `bugs/` and `patches/` directories, and the README links 2 GitHub
  security advisories.
- **Pass evidence:** MODERATE. Each bug is confirmed fixed upstream (the paper
  table's Fixed status and the linked advisories), and the repo carries patches —
  but there are no packaged fail-to-pass test pairs; verification is
  "crash found → upstream fix landed", not a runnable test in the set.
- **WHY:** Per-bug descriptions in the paper table (bug class and location per
  implementation), thinner than the study datasets in this index.
- **HOW:** Present in-repo in the `patches/` directory and in the upstream fixes
  behind the two CVE advisories — the only fuzzing-born entry here whose fixes
  travel with the set.
- **Record shape:** One row per bug in the paper's Table 1 (ID M1–M11, target
  implementation, status, CVE where assigned), backed by the repo's `bugs/` and
  `patches/` folders. (Per the task rule, only the README/metadata level was
  read — no crash inputs were opened.)
- **Size/format:** Small GitHub repo (fuzzer + bug/patch folders).
- **Licence/maintenance:** Research repo from the QUIC-Fuzz authors; licence as
  stated in the repo. Static since the paper's publication cycle.
- **Verdict: TAKE THE KNOW** — small but complete: 11 real QUIC implementation
  bugs with fixes in-repo; worth one mining pass, not a shelf by itself.
