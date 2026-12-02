# EmNetTest / ENS packet-validation study (ASE 2023)

- **Link:** Paper: "Systematically Detecting Packet Validation Vulnerabilities in
  Embedded Network Stacks", ASE 2023 (arXiv 2308.10965; IEEE DOI
  10.1109/ASE56229.2023.00095). Artifact archived on Zenodo: DOI
  10.5281/zenodo.8247917 (CC BY), under the name
  PurdueDualityLab/ICSE-23-EmNetTest-Artifact. **Availability caveat, verified
  2026-11-21: the GitHub repo of that name returns 404; the surviving artifact
  home is the Zenodo record.**
- **Verified counts (from the paper):** 61 vulnerabilities analyzed across 6
  open-source embedded network stacks (the OSes Zephyr, FreeRTOS, Contiki-ng and
  the libraries PicoTCP, lwIP, FNet). EmNetTest was evaluated on 4 of the stacks
  (FreeRTOS, Contiki-ng, lwIP, PicoTCP), replicated 12 of the 14 reported
  IP/TCP/UDP vulnerabilities it targeted, and discovered 7 novel defects, 6 of
  them assigned CVEs.
- **Pass evidence:** PARTIAL. Replication of a known vulnerability (12/14) is a
  verified fail-side signal — the generated packet triggers the defect on the
  vulnerable version. There is no packaged fail-to-pass pair: the pass side is
  the upstream fix in each stack, not a test in the artifact.
- **WHY:** Strong. The paper is the first systematic characterization of this
  defect class: most ENS defects are packet-validation failures — incoming
  packet fields trusted without validation, producing out-of-bounds access,
  overflows and integer wraps. Root-cause patterns are catalogued per
  vulnerability, with code snippets (e.g. the FreeRTOS TCP-options parsing of
  CVE-2018-16523/16524).
- **HOW:** Upstream only — the CVE fixes in Zephyr/FreeRTOS/Contiki-ng/lwIP/
  PicoTCP/FNet. The artifact carries the tester and study materials, not the
  fixes.
- **Record shape:** Per-vulnerability characterization in the paper (stack,
  protocol layer, defect pattern, CVE) plus the artifact's replication setup;
  the benchmark form re-introduces known vulnerabilities into recent stack
  versions so detectors can be scored against them.
- **Size/format:** Paper + Zenodo artifact (CC BY, published 2023-08-14).
- **Licence/maintenance:** Artifact CC BY via Zenodo; research artifact, not
  maintained as a living dataset.
- **Verdict: TAKE THE KNOW** — the definitive root-cause catalogue for embedded
  stack packet validation (61 defects), but the GitHub home is gone, the
  artifact is a frozen Zenodo deposit, and every HOW must be fetched from the
  stacks' own CVE fixes.
