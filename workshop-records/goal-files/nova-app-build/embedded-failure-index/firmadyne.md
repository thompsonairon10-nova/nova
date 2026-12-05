# FIRMADYNE dataset

- **Link:** https://github.com/firmadyne/firmadyne (paper: Chen et al., NDSS 2016)
- **What it holds (verified):** FIRMADYNE is an automated emulation/dynamic-analysis system for Linux-based embedded firmware, and its name is attached to the field's best-known firmware corpus: **23,035 firmware images gathered from 42 vendors**, of which **9,486 were successfully extracted** and 1,971 were network-reachable under emulation. The corpus was sampled against 74 exploits (60 from Metasploit, 14 newly discovered). Its own numbers disagree slightly between sources and are flagged, not smoothed: the paper reports **887** vulnerable images spanning 89 products; the repo README reports **846 of 1,971 (43%)**.
- **Pass evidence:** None at record level. Exploit sampling says "this image falls to this known exploit" — there is no per-bug record, no check tied to a fix, and no fixed image to re-test.
- **WHY:** Absent per record. The dataset carries images and aggregate analysis results, not causes; any cause lives in the CVE record for the sampled exploit, outside the set.
- **HOW:** Absent. Vendor firmware updates are not part of the corpus, and most sampled images were never patched by their vendors at all.
- **Record shape / indexability:** A corpus of firmware binaries in a database (brand/model/image), built for rehosting research. There are no per-failure records for an index to point at — the unit is the whole device image.
- **Size / format:** Tens of thousands of commercial firmware binaries (recorded here as metadata only — nothing was downloaded). The GitHub repo is the tool (MIT-licensed per its licence file; the authors call it a research tool, not production ready), with the dataset historically distributed via the project site.
- **Licence / maintenance:** Tool is MIT; vendor firmware images carry their own terms. NDSS 2016-era; the framework spawned successors (FirmAE and others) but the dataset itself is a frozen snapshot.
- **Verdict: REJECT** — a landmark rehosting corpus, but for this index it is the wrong shape entirely: whole firmware images with sampled exploit hits, no per-bug records, no causes, no fixes.
