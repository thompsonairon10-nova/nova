# ProFuzzBench

- **Link:** https://github.com/profuzzbench/profuzzbench (opened firsthand
  2026-11-21; Apache-2.0; ISSTA 2021 benchmark).
- **What it is:** A benchmark harness of stateful protocol SERVER subjects —
  implementations spanning TLS, SSH, SMTP, FTP, SIP, RTSP and similar — each
  packaged with Dockerfiles, build scripts and seed inputs so fuzzing tools
  can be compared on equal footing.
- **Verified counts:** Bug records in the repo: **zero**. It catalogues target
  programs and fuzzing setups, not failures.
- **Pass evidence:** NONE — no failing tests, no fixed bugs, no per-bug records
  of any kind.
- **WHY / HOW:** Not applicable — there are no bug entries to attach them to.
  (Bugs that fuzzers later find *using* ProFuzzBench are reported in those
  tools' own papers, not collected here.)
- **Record shape:** Per-subject folders (Dockerfile, build/run scripts, seeds)
  — records of targets, not of failures.
- **Size/format:** GitHub repo of Docker-based subject packaging.
- **Licence/maintenance:** Apache-2.0; maintained as a fuzzing benchmark.
- **Verdict: REJECT** — a shelf of things to break, not a shelf of breakages:
  targets, not failures.
