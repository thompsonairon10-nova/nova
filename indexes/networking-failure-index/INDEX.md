# Networking Failure Index

Real networking coding/debugging failures — protocol implementations, network stacks,
networked systems — hunted and verified firsthand on 2026-11-21. Part of the owner's
index series (BugsInPy, Nova work, Android, CS, Web, Security, AI/ML, iOS, Embedded,
Databases shelves are separate folders).

## How to use this index

Each line below is one source. Open the linked entry file for the full record: link,
verified counts, pass evidence, why/how detail, record shape, size/format,
licence/maintenance, and the verdict. Verdicts:

- **USE IT** — clears the whole bar as-is: real failures, pass evidence (a test that
  fails before and passes after the fix, or an equivalently verified fix), WHY detail,
  HOW detail (the actual fix), per-record entries.
- **TAKE THE KNOW** — real, valuable failure knowledge, but something is missing
  (fixes live upstream, pass evidence is partial, or the records live off-GitHub).
  Mine it; don't treat it as a drop-in shelf.
- **REJECT** — fails the bar. Reason stated on the line.

The bar, applied to every source: (1) pass evidence, (2) WHY, (3) HOW — the actual
fix, (4) per-record entries an index can point at. Fuzzing crash corpora without
fixes fail clause (3) by construction. Numbers are from the repo/paper itself,
checked firsthand; nothing was executed. For fuzzing corpora only READMEs/metadata
were read — no crash PoCs were opened.

## The 10 sources

1. **SWE-Bench 5G** — 210 validated 5G core-network bug instances (free5GC 128 Go /
   Open5GS 58 C / Magma 24 Go-Python) with gold patches and FAIL_TO_PASS /
   PASS_TO_PASS fields. → [swe-bench-5g.md](swe-bench-5g.md)
   **TAKE THE KNOW** — the only true fail-to-pass networking benchmark found, but it
   lives on Hugging Face, not GitHub, and only 68/210 instances are verified by
   runtime tests; the other 142 use diff-based intent checks.

2. **RPIB — Routing Protocol Implementation Bugs** — 1,255 real-world bugs in
   FRRouting, BIRD and Holo, characterized by type, root cause, trigger and security
   impact, with a browsable per-bug gallery. → [rpib-routing-bugs.md](rpib-routing-bugs.md)
   **TAKE THE KNOW** — the best WHY shelf for routing protocols; fixes and tests
   live upstream in the three projects, not packaged with the dataset.

3. **EmNetTest / ENS study (ASE 2023)** — 61 packet-validation vulnerabilities
   characterized across 6 embedded network stacks; 12 of 14 known IP/TCP/UDP
   vulnerabilities replicated, 7 new defects found (6 CVEs). → [emnettest-ens.md](emnettest-ens.md)
   **TAKE THE KNOW** — strong root-cause knowledge for stack packet validation;
   artifact is archived on Zenodo, the GitHub repo of record returns 404, and the
   fixes live upstream in the stacks.

4. **QUIC-Fuzz bug set** — 11 bugs (M1–M11) in Picoquic/Picotls, Quicly, Xquic and
   Ngtcp2, all marked fixed, 2 with CVEs; the repo carries `bugs/` and `patches/`
   directories. → [quic-fuzz-bugs.md](quic-fuzz-bugs.md)
   **TAKE THE KNOW** — small but complete: real QUIC implementation bugs with
   patches in-repo; only 11 records.

5. **syzbot networking slice (syzkaller)** — the Linux kernel fuzzer's live bug
   stream: per-bug crash traces, reproducers, bisection and the fixing commit;
   the networking slice (net/, SCTP, sockets) must be filtered out of the
   whole-kernel corpus. → [syzbot-networking.md](syzbot-networking.md)
   **TAKE THE KNOW** — the richest live per-bug record stream for kernel
   networking, but the records live on the syzbot dashboard, not in the GitHub
   repo, and no verified networking-only count exists.

6. **Ferret / SCALE DNS bug set (NSDI 2022)** — RFC-compliance testing of 8 DNS
   nameserver implementations; 30 unique bugs per the paper. → [ferret-scale-dns.md](ferret-scale-dns.md)
   **REJECT** — both advertised GitHub repos (dnsgroot/Ferret, dnsgroot/FerretDataset)
   return 404 as of 2026-11-21, and the fixes were never in the set; the content
   survives only in the paper.

7. **MLCerts / Frankencerts lineage** — differential TLS certificate-validation
   corpora (MLCerts 1M, Frankencerts 8M, Transcert 30K certificates); 26 distinct
   discrepancies across 5 TLS libraries. → [mlcerts-frankencerts.md](mlcerts-frankencerts.md)
   **REJECT** — discrepancy corpora ship inputs, not fixes; no per-bug HOW.

8. **ProFuzzBench** — benchmark of protocol server subjects (TLS, SSH, SMTP, FTP,
   SIP, RTSP…) with Dockerfiles and seeds for fuzzing tools. → [profuzzbench.md](profuzzbench.md)
   **REJECT** — fuzzing targets, not failures; zero bug records.

9. **AFLNet** — the stateful protocol fuzzer itself; its tutorial anecdote is 4
   Live555 vulnerabilities at a pinned 2018 commit. → [aflnet.md](aflnet.md)
   **REJECT** — a tool, not a dataset; no per-bug records with fixes.

10. **NEZHA** — differential fuzzer; 778 discrepancies reported across TLS
    implementations and parsers. → [nezha.md](nezha.md)
    **REJECT** — discrepancy counts without a public per-bug dataset with fixes
    fail the HOW clause.

## Ranked shortlist (mine in this order)

1. **SWE-Bench 5G** — only fail-to-pass shape; start with the 68 runtime-verified
   instances, treat the 142 pattern-checked ones as leads.
2. **RPIB** — 1,255 routing bugs with root causes; follow each gallery record to
   its upstream fix.
3. **EmNetTest / ENS study** — 61 characterized packet-validation defects; the
   pattern catalogue (missing packet-field validation) transfers directly to
   stack code review.
4. **QUIC-Fuzz** — 11 complete QUIC bug+patch records; small, finish it in one pass.
5. **syzbot networking slice** — ongoing stream; mine by subsystem filter
   (net/, sctp, sockets) and take the fixing commit as the HOW.

## Honest gaps

- **Wireshark dissector bugs** — hundreds of real, fixed dissector failures exist,
  but they live in Wireshark's own tracker/GitLab and CVE advisories; no indexable
  GitHub dataset with per-bug fixes was found.
- **RANsacked (2024)** — 119 LTE/5G RAN/core flaws (93–97 CVEs) across Open5GS,
  Magma, OAI, srsRAN and others: a fuzzing-campaign report (cellularsecurity.org),
  not a per-bug dataset with fixes on GitHub. Near-miss.
- **Forescout BGP findings (2023)** — 3 real FRRouting BGP parsing CVEs with
  upstream fix PRs: a report, not a corpus. RPIB (entry 2) is the routing shelf.
- **TCP conformance / measurement work** — measures divergence between stacks but
  ships no fixes; fails HOW by construction.
- **NCFuzz ConfBugs** — 5 configuration bugs in BIND/Unbound/LightFTP from a tool
  paper; no dataset published. Near-miss.
- **General vulnerability corpora (oss-fuzz-vulns, CVEfixes)** — contain networking
  bugs among everything else; near-misses by the coordination rule (general CVE
  corpora belong to the security shelf, not here).
- **ManyBugs networking slice** — Wireshark (8 bugs) and lighttpd (9 bugs) ride
  inside ManyBugs, already named on the CS shelf as the known partial shelf; not
  duplicated here.

## Final verdict: does a standalone networking shelf exist?

**No — not in BugsInPy shape.** The hunt examined the protocol-fuzzing literature,
the 5G/core-network benchmark work, routing-protocol studies, embedded-stack
studies, kernel fuzzing streams and TLS differential corpora firsthand. What
exists is: one young fail-to-pass benchmark (SWE-Bench 5G — Hugging Face-hosted,
and two-thirds of its checks are source-pattern checks rather than runtime
tests), several strong empirical-study datasets whose WHY is packaged but whose
fixes live upstream (RPIB, ENS), one small complete fuzzing bug set (QUIC-Fuzz,
11 records), and one live stream that must be filtered (syzbot). Everything else
networking-shaped on GitHub is a fuzzer, a target benchmark, or a discrepancy
corpus — crashes and divergences, not fail-to-pass records. The CS index's gap
note stands, narrowed: the shelf is buildable only by mining SWE-Bench 5G plus
the upstream fixes behind RPIB and the ENS study.
