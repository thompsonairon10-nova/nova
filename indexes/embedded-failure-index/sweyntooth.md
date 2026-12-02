# SweynTooth — BLE vulnerability family (ASSET Research Group)

- **Link:** Disclosure home https://asset-group.github.io/disclosures/sweyntooth/disclosure.html — per-flaw trigger scripts live in the GitHub repo `asset-group/sweyntooth_bluetooth_low_energy_attacks` (recorded here as metadata only; nothing was downloaded).
- **What it holds (verified):** A family of **18 Bluetooth Low Energy vulnerabilities (17 CVEs)** in the BLE SDKs of major SoC vendors — batch 1 (Feb 2020): 12 flaws across TI, NXP, Cypress, Dialog, Microchip, STMicroelectronics and Telink; batch 2 (Jul 2020): 5 more, adding Espressif, ON Semiconductor and the Zephyr Bluetooth stack, plus a KNOB-variant check. Effects: crashes, deadlocks, buffer overflows and secure-pairing bypasses, triggerable over the air.
- **Pass evidence:** Each flaw ships a script that demonstrates the crash/deadlock/bypass on the affected SDK. That is trigger evidence, not fix evidence — no script or record verifies a patched stack.
- **WHY:** Genuinely good: the disclosure report classifies each flaw by type and walks through the protocol-level cause (malformed or ill-timed Link Layer / L2CAP / SMP packets) per vulnerability.
- **HOW:** Absent from the set. Fixes are the SoC vendors' own SDK patches, tracked as status notes on the disclosure site; no patch, fixed version or diff is in the repo.
- **Record shape / indexability:** One script per flaw with a CVE mapping table — cleanly indexable by flaw, CVE and vendor, but every pointer lands on a trigger.
- **Size / format:** Python/Scapy trigger scripts driven through a Nordic nRF52840 dongle; requires physical BLE hardware to run at all.
- **Licence / maintenance:** Disclosure complete (2020); a finished responsible-disclosure artefact, not a maintained dataset.
- **Verdict: REJECT** — real firmware-stack failures with strong written causes, but the repo is a set of triggers: it proves each failure happens and ships no fix, no fixed version and no fail-to-pass evidence to mine.
