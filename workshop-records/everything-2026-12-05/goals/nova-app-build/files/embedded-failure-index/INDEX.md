# Embedded / IoT Failure Index

## How an agent uses this

Scan this file — one line per source. Each line names what the source holds, its verified headline count, and its verdict. Open only the one entry file you need; the entry carries the full detail (what it holds, pass evidence, why/how, record shape, size/format, licence/maintenance, verdict + reason). Nothing in this index was downloaded or executed: firmware binaries and trigger scripts were recorded as metadata only.

Verdicts: **USE IT** = drops into an index nearly as-is · **TAKE THE KNOW** = a mining source, valuable after extraction/rewriting · **REJECT** = fails the bar (no pass evidence, no fix, wrong shape, or not a dataset).

The bar: real failures with (1) pass evidence — a test/check that fails before and passes after the fix, or an equivalently verified fix; (2) WHY — cause in words or labelled records; (3) HOW — the actual fix; (4) per-record entries an index can point at.

## The 10

1. **IoTPwnBench** — 716 synthetic vulnerable IoT firmware targets plus 716 corrected twins (86 scenarios, 28 CWE classes, 11 device profiles) — **TAKE THE KNOW** → [iotpwnbench.md](iotpwnbench.md)
2. **EMBOSS CodeQL artifact** — 709 real defects found by CodeQL across 258 open-source embedded projects; 376 developer-confirmed, 2 CVEs issued — **TAKE THE KNOW** → [emboss-codeql.md](emboss-codeql.md)
3. **ROBUST** — 221 real Robot Operating System bugs across 7 systems, each packaged with a Docker recreation, a test script and the developer `fix.patch` — **TAKE THE KNOW** → [robust-ros.md](robust-ros.md)
4. **Juliet Test Suite (C/C++)** — 64,295 synthetic CWE test cases over 118 weakness classes, each with a bad and a good variant and a manifest flaw annotation — **TAKE THE KNOW** → [juliet-test-suite.md](juliet-test-suite.md)
5. **IoTVulBench** — 96 real router/IoT CVE environments counted in the repo's own list (its paper claims 100), each with a detail file and a reproduction payload — **REJECT** → [iotvulbench.md](iotvulbench.md)
6. **FIRMBENCH (FirmReBugger)** — 61 real-world monolithic firmware binaries carrying 280 documented bugs, encoded as 313 C bug oracles — **REJECT** → [firmrebugger-firmbench.md](firmrebugger-firmbench.md)
7. **IoTBench (SmartThings)** — 19 hand-crafted SmartThings apps holding 27 data leaks, ground truth written as comment blocks in the source — **REJECT** → [iotbench-smartthings.md](iotbench-smartthings.md)
8. **SweynTooth** — 18 Bluetooth Low Energy vulnerabilities (17 CVEs) across the BLE SDKs of 7+ SoC vendors, one trigger script per flaw — **REJECT** → [sweyntooth.md](sweyntooth.md)
9. **BrakTooth** — 16 Bluetooth Classic vulnerabilities (25 CVEs) across 13 SoCs from 11 vendors, proof-of-concept released on GitHub — **REJECT** → [braktooth.md](braktooth.md)
10. **FIRMADYNE dataset** — 23,035 commercial firmware images from 42 vendors (9,486 extracted), sampled against 74 exploits — **REJECT** → [firmadyne.md](firmadyne.md)

## Mine first (ranked shortlist)

1. **ROBUST** — the only set whose records are genuine historical failures with the developer patch attached per bug and a forensic cause/fix categorisation behind them; mine it first for real embedded/CPS failure entries.
2. **EMBOSS** — the largest pool of real, developer-confirmed embedded defects (376 with accepted patch PRs); mine second, because the records must be assembled from the Zenodo SARIF dump and the disclosure sheet rather than read off the repo.
3. **IoTPwnBench** — synthetic, so mine it for entry *shape* and device-class CWE coverage (router, camera, PLC, lock, health monitor), not for real-world cause text.
4. **Juliet** — mine selectively, only the memory-safety CWE classes embedded C actually hits; it is the labelled-pair mechanics set, not a source of real failures.

## Honest gaps

- **No USE IT, and no embedded twin of BugsInPy or Defects4J exists.** Nothing on GitHub ships per-bug embedded records with fail-to-pass tests *and* the developer fix in one place. The two real-failure sets that come closest (ROBUST, EMBOSS) both need assembly before a single entry can be sliced.
- **PhantomRun is the big watch item.** Two 2026 papers (EASE '26, MSR '26) announce a publicly reusable dataset of 4,248 reproduced embedded CI compilation failures across OpenIPC, STM32, RTEMS and Zephyr, with historical fixes — potentially the largest real embedded failure set of all. Neither paper names a repository or archive for it, and none could be confirmed on GitHub at hunt time. There is currently nothing to index.
- **The best CPS cause taxonomy is not on GitHub.** The cyber-physical-systems bug set — 1,151 issues from 14 drone/automotive/robotics/Arduino projects, labelled with 22 root causes — lives on Zenodo only. The companion UAV safety-issue dataset (PX4, ArduPilot, dDronin) is also Zenodo-only.
- **Heap of Chaos** — a static audit catalog of 56 RTOS heap defects (14 each in FreeRTOS heap_4, Zephyr sys_heap, ThreadX byte pool, RIOT TLSF) with 20 verified exploit chains — is on IEEE DataPort, not GitHub, and the defects are unpatched in current code, so there are no fixes to mine.
- **RTOS-native fail-to-pass sets do not exist.** No Zephyr/FreeRTOS issue-mined dataset with tests and fixes could be found. NCC Group's Zephyr/MCUboot audit (25 + 1 vulnerabilities, 15 fixed at disclosure) is a report, not a dataset; its fixes live as individual upstream commits.
- **FixMe/EmBug-style embedded repair corpora could not be found.** No public dataset under those names or shapes exists on GitHub; embedded program-repair data effectively has no shelf item.
- **General CVE code sets were excluded by scope.** CVEfixes-style collections are general-purpose vulnerability corpora and belong to the security shelf. The IoT-vulnerability-code sets that *are* device-shaped are entries 5–9 above — and every one of them stops at the trigger: the fix lives in vendor advisories and firmware updates outside the repo.
- **Safety note.** Several examined sets are firmware binaries or per-flaw trigger scripts. This index records their metadata only; nothing was downloaded, unpacked or run.
