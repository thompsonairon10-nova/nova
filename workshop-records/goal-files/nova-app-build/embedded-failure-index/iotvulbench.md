# IoTVulBench (IoTBenchSL)

- **Link:** https://github.com/a101e-lab/IoTVulBench (paper: IoTBenchSL, Electronics 2025)
- **What it holds (verified):** A benchmark of real, disclosed vulnerabilities in commercial IoT firmware — TP-Link, D-Link and Tenda routers. Each record is a folder named by CVE id containing a `detail.yml` and a payload seed (proof-of-concept), with tooling (`FirmEmu.py`, `PayloadSender.py`) to emulate the vulnerable firmware in Docker and fire the payload at it. Counted from the repo's own `vulnerabilities_list.md`: **96 CVE/CNVD entries** (TP-Link 17, D-Link 49, Tenda 30). The paper's rounder claim is 100 firmware benchmarks and 100 vulnerability benchmarks; the repo list is the ground truth and says 96.
- **Pass evidence:** Verification runs one way only: the payload is confirmed to trigger the vulnerability in the emulated firmware. There is no fixed firmware, no patch and no after-state to check — nothing in the set can pass after a fix, because no fix is in it.
- **WHY:** `detail.yml` per CVE plus the public CVE record — real cause information exists, at advisory depth.
- **HOW:** Absent. The vendor fix lives in updated router firmware outside the repo; the set ships the vulnerable environment only.
- **Record shape / indexability:** Good shape — one folder per CVE, standardised detail file — which is exactly what makes the missing half visible: the record terminates at reproduction.
- **Size / format:** Small repo (10 commits, created 2024-12-05); firmware emulation images come via a submodule and Docker, not the repo itself.
- **Licence / maintenance:** Apache-2.0. Quiet since publication.
- **Verdict: REJECT** — real device CVEs with verified reproduction, but the set stops exactly where the bar begins: no patch, no fixed version, no fail-to-pass evidence to mine.
