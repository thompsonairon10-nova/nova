# Ferret / SCALE DNS bug set (NSDI 2022)

- **Link:** Paper: "SCALE: Automatically Finding RFC Compliance Bugs in DNS
  Nameservers", NSDI 2022 (Kakarla et al.); slides at usenix.org and the UCLA
  project page. The paper and slides advertise the tool at
  https://github.com/dnsgroot/Ferret and the test cases at
  https://github.com/dnsgroot/FerretDataset.
- **Availability — the decisive fact, verified firsthand 2026-11-21:** BOTH
  advertised GitHub repos return HTTP 404 today. Search results still quote the
  links from the paper/slides, but the repos themselves are gone (deleted,
  renamed or made private — indistinguishable from outside). The dataset cannot
  be fetched from its home of record.
- **Verified counts (from the paper, via the slides/project page):** FERRET
  generated RFC-compliance tests for 8 open-source DNS nameserver
  implementations and found 30 unique bugs, 20 of them fixed at paper time;
  one became CVE-2021-25215.
- **Pass evidence:** Would have been the generated test cases themselves (an
  RFC-compliance test that a nameserver fails is a fail-side record) — but the
  test set is exactly what the dead FerretDataset repo held.
- **WHY:** In the paper: RFC ambiguity/underspecification vs implementation
  divergence, characterized per bug.
- **HOW:** Never in the set — fixes were made upstream in the 8 nameservers.
- **Record shape:** Paper tables + (formerly) the generated-test dataset repo.
- **Size/format:** Unrecoverable from GitHub as of the check date.
- **Licence/maintenance:** Unmaintained/unreachable; the paper (USENIX NSDI
  2022) is the surviving record.
- **Verdict: REJECT** — as a GitHub source it is dead (both repos 404, verified),
  and the fixes were never packaged; the knowledge survives only as paper
  reading, already covered by the verdict line in the index.
