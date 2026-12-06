# BrakTooth — Bluetooth Classic vulnerability family (ASSET Research Group)

- **Link:** Disclosure home https://asset-group.github.io/disclosures/braktooth/disclosure.html — the proof-of-concept is hosted on GitHub (the lead author's repository, linked from the disclosure page; recorded here as metadata only, nothing downloaded).
- **What it holds (verified):** A family of **16 Bluetooth Classic (BR/EDR) vulnerabilities, tracked as 25 CVEs**, in commercial BT stacks — found by evaluating **13 Bluetooth devices from 11 vendors** (Espressif ESP32, Intel AX200, Qualcomm, Cypress, TI, Silicon Labs, MediaTek, Samsung, Airoha and others). The disclosure estimates 1,400+ affected product listings. Impacts run from firmware crashes and deadlocks to arbitrary code execution on the ESP32 (CVE-2021-28139).
- **Pass evidence:** Proof-of-concept attacks executed from an ESP32 dev kit against real hardware demonstrate each failure. Demonstration is not fix verification: no record checks a patched stack, and patch status is tracked as prose updates on the disclosure page (e.g. MediaTek firmware patches for V10–V12, Nov 2021).
- **WHY:** The disclosure report documents each flaw's mechanism at the Link Manager Protocol level (malformed, oversized or flooded LMP packets; the resource-freeing omission behind V15 is described step by step). Cause writing is thorough.
- **HOW:** Absent from the set. The affected stacks are closed commercial firmware; fixes exist only as vendor firmware updates outside the repo, several still pending at the last disclosure update.
- **Record shape / indexability:** 16 numbered records (V1–V16) with CVE mapping and affected-SoC tables — indexable by flaw and chip, but every pointer lands on an attack description.
- **Size / format:** Disclosure report + PoC tooling that runs on an ESP-WROVER-KIT against physical targets.
- **Licence / maintenance:** Disclosure closed out in November 2021 with the PoC release; not a maintained dataset.
- **Verdict: REJECT** — real SoC firmware failures with detailed causes, but the set ships attacks and patch-status notes, not fixes: no patch, no fixed version, no fail-to-pass evidence.
