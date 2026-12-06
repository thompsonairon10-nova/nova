# BUILD REPORT — vc97 / Nova v15.5.10 — her records home: logs, snapshots, memory-first

Built and frozen 2026-11-19. Base: the vc96 frozen tree (v15.5.9). Charter: ~/workspace/nova-vc97/STEERING.md (owner orders 2026-11-19 12:07 / 12:09 / 12:11 EST).
Full record: ~/workspace/nova-vc97/FENCE-RECORD-VC97.md.

## The file

- ~/workspace/Nova-v15.5.10.apk — 44,029,089 B
- MD5 e751ef10df5504891058e8397c1e6766 · SHA-256 3606b700c4171412bb19b47ce25a8fbd7ac0d338da86dbc78aa919abb921b08d
- com.nova.agent · versionCode 97 · versionName 15.5.10 · minSdk 26 · targetSdk 35
- Lineage signer (SHA-256 0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6) — installs over v15.5.9, data preserved.
- Battery of record: **97 suites, ALL PASS / 0 FAIL** (5,275 PASS check lines), grudge gate green, bridge + NEEDED censuses PASS.
- Not uploaded by the coordinator lane — the parent verifies from the binary and delivers.

**Nothing in this build is claimed proven on a device. His phone is the only proof; device proof is pending for every item.**

## Why this build exists — his words

He watched the on-device agent search through the phone storage when asked to build something — "it didn't search memory first". And: logs saved inside her app, exportable to phone storage when full "so it can still find them"; real snapshots, saved; the same process for the error logs; she summarizes every log so it won't eat up space; and the same for her chats after 5 days.

## What shipped

**One home for her records.** Everything below lives under `<storeDir>/archive/` (per account): the error journal, the snapshot store, and the export index — one lifecycle for both stores: capped, she says so as a cap approaches (80% trip, journalled, banner on the page), pruning oldest-first and journalled, the newest never pruned.

**1 — Error journal she can read.** NovaLog (vc96) wrote only to Android's system log, which she cannot read back. Every call now also lands in her own journal (raw.log), and her self-heal report can say "this failed N times today" from it (NovaErrorJournal read path). Caps: 256 KB raw segments, 2 rolled archives kept, 300 failure types in the summary.

**5 — She summarizes every log.** Repeated identical failures collapse into one entry — what failed, count, first seen, last seen; the failure type's FIRST full line is kept verbatim forever in the summary, the newest is tracked, and raw detail rolls up and ages out only after the summary covers it. If the summary itself fills, folded entries keep their counts and earliest sample in one aggregate — totals never silently vanish.

**2 — Real snapshots.** Named, timestamped snapshots of her store plus a job's working files, each with a manifest and a one-line entry in the snapshot log. Taken on demand and automatically at the start of every multi-step run (store-only at run start — a run names no working files yet). Restores follow vc96's law through the same shared predicate — plus the owner's own tap on the snapshot counts as a warrant and is reported, never silent; a restore that can't first secure a safety snapshot of the current state doesn't land.

**3 — The export door.** From the new Settings page "Logs & snapshots": export the journal or any snapshot to Download/Nova-Exports on the phone's storage, and she records an index entry — where it went, what it holds — so she can still find them (Item 4's search consults that index). The page also lists snapshots with Restore/Export, shows the journal summary, and carries the near-cap banner.

**4 — Memory first, as law.** A staged resolver: (1) her memory, (2) her in-app logs/snapshots — summaries read first — plus the export index, (3) phone storage last. The survey found the device_files tool had no search at all (finding anything meant listing folders over and over — the rummage he watched); it gains a `search` action routed through the resolver, with the storage walk bounded and last. Proven by fixture: a memory answer resolves with the storage stage never touched; an answer living only in an exported snapshot resolves through the index.

**6 — Her chats get the same treatment.** A chat settled for more than 5 days (from last activity) with NOTHING live in it — no open task, no pending card, no unanswered question, no work mid-flow; any doubt means live — is converted: she writes its summary (topic, decisions, facts worth keeping — the facts also land in her memory), and the summary replaces the full transcript in the chat store. The chat stays listed and searchable. Every conversion is journalled. A failing summary call blocks conversion with the transcript intact — never a degraded summary.
**One partial, stated plainly:** conversion CAN export the full transcript through the same door before replacing it, and a failed export blocks conversion — that seam ships and is fixture-proven. But the automatic pass as shipped runs without a publisher and no Settings surface offers export-first yet, so automatic conversion does not export first. Wiring that door is the named follow-up.

## Records

- Lane reports: ~/workspace/nova-vc97/workers/ (DESIGN-VC97.md + W1–W6).
- Gate-expectation corrections: three, all pre-freeze, each with its reason in the fence (device_files "search" enum; the self-heal census admitting NovaSnapshots' chartered predicate calls; the docs set gaining snapshots-and-exports.md).
- Documents discharged in-build: logging.md extended; snapshots-and-exports.md created + indexed; memory-and-documents.md gained the retrieval-order and chat-summary sections; updates.md vc97 section; capabilities master +6 rows, all DEVICE PROOF PENDING.
