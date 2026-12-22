# Nova stabilization ledger (persistent — inherited by the next session)

## Date stamps
- 2026-12-21: NovaSkillCore/NovaSkillShelf surgical repair; Vc77 modernization; first boundary tests.
- 2026-12-22: full compile-only battery recovery (this session).

## Verified work (with evidence)

### F. Roster library restore (build-144 lineage) — 2026-12-22
- Census law of record: `NovaRoster.ROSTER_SIZE = 283` (HEAD NovaRoster.kt; sourced from
  commit **5fbab90** "Build 144: agency-agents library in whole (283 agents)"; no superseding order found).
- Historical commit of record: **5fbab90** (the 283-agent library + 144-era roster fixtures).
- Pre-restore Top-100 snapshot: `tests/snapshots/roster-top100-pre-restore-20261222/`
  (101 files + SHA256SUMS.txt manifest).
- Restored: `project/assets/roster/` (283 docs + index.json + LICENSE.txt, byte-identical to 5fbab90);
  removed the 6 stale Top-100 docs 5fbab90 deleted (appsec-engineer, model-qa, secrets-credential-engineer,
  senior-secops, incident-responder-security + 1). No source revert: NovaChat/NovaRoster stay at HEAD
  (NovaRoster.kt is already byte-identical to 5fbab90).
- Roster fixtures restored to the 144 form: Vc73RosterFixture, Vc92RosterSpawnFixture; AgentUseFixture
  modernized to the 283 library's names (application-security-engineer; UI Designer × Blockchain Security
  Auditor tracks). Verdicts: Vc73Roster **24/24**, AgentUse **29/29**, Vc92RosterSpawn **18/18**.
- Census verification: 283 entries, unique slugs, ranks 1..283 exact, no missing docs, no strays,
  no field gaps. Checksums: index.json `31753be70de0be6f57aa22f29bf1d5f50715eb2b5d138c5a2fb63793153b4593`;
  283-docs-concat `7e24d7457effc7335630c3e5effb614da4d961fdc2e4ab36a31383bdeeb1ff88`;
  LICENSE `9a45258434d5cedf0af73c9ad4771373701225038d246c49219026c33677f66f`.
- Permissions audit: AndroidManifest.xml untouched (0 diff); NovaRoster.kt unchanged; the worker gate
  (NovaChat.executeWorkerTool) intact — restored docs are advisory text bounded by the standing gate.
- Combine sync: `apps/phone-android/assets/roster/` byte-identical (285 files, all SHA-256 match);
  NovaRoster.kt identical; NovaSkillCore.kt parity restored (the bounded-limit guard had not been
  synced). Combine diff: 95 modified docs + 6 deletions + index/LICENSE.
- Knowledge + Graphify refreshed: `tools/refresh-repository-knowledge.sh` EXIT 0
  (document catalogs regenerated incl. the 283 roster docs; graph 31,625 nodes / 75,703 edges).
- NovaSkillCore/Shelf repairs preserved: boundary fixture **21/21 PASS** post-restore.

### A. NovaSkillCore / NovaSkillShelf repairs — PRESERVED
- `NovaSkillCore.kt` source compile EXIT 0; `+ NovaSkillShelf.kt` EXIT 0.
- Boundary fixture `tests/fixtures/NovaSkillBoundaryFixture.kt` PERSISTED and runs: **21/21 PASS**.
- Marketplace assets present; Vc77ShelfFixture passes on real shipped assets.
- Call site active: `NovaChat.kt` skillPromptBlock → NovaSkillShelf.skillPromptBlock (intent-aware, limit 2).

### B. Compile-only harness REPAIRED (repo harness)
- `tests/compile-only.sh` rewritten: ROOT derived from script location (no machine paths),
  fresh `build-out/build` outputs, compile list GENERATED from the tree (all existing fixtures).
- **COMPILE-ONLY: PASS (341 fixtures)** — /tmp/compile_only_r6.log, EXIT 0.

### C. Fixture modernization (this session, all evidence-backed)
- Vc114HelperFixture — 50/50 PASS (retired transport pins, active tables/witness/pivot kept).
- SwarmGateFixture — 19/19 (c59a507 retirement pins; RosterExecutor end-to-end kept).
- SlayerDaemonFixture — 29/29 (vc206/vc208 retirement pins; NovaSentinelCore matrix kept).
- Ep35FixFixture — 46/46 (vc212 local-brain retirement pins; breadcrumb/no-snap/rollback legs kept).
- ScrollStageBFixture — ALL PASS (Input-shape modernization; ASK/MANNER/SIZE items left).
- Defect9UpdateFixture — 46/46 (judgeStaged signer witnesses; J6–J9 signer legs added).
- Vc131HeaderFixture — compiles + runs (tokenUsagePercent/autoCompactWindow arg drift).
- FoldTap/HomeGate/MessageDelete/StepsRail/AppearanceIcon/Rollback/ThinkingOut — Input-drift group fixed; FoldTap 19/19, StepsRail ALL PASS, HomeGate ALL PASS, MessageDelete 15/15.
- AuditFixFixture — 31/31 (NovaWorkServiceDuties → NovaDaemon, vc212 §DAEMON-BACK).
- HelperBestFixture — 31/31 (vc206/vc208 helper retirement pins; hands routing + vault knowledge kept).
- HandsStateFixture — 18/18 (ef9a745 ADB-era wall truth; service retirement pins).
- GatesToPermissionsFixture — 25/25 (swarm gate + SHELL_SCRIPTS + godModeAllows retirement pins).
- ShellPermissionFixture — 8/8 (4463f5e shell gate removal pins; named-refusal channel kept).
- MasterBootFixture — 12/12 (c8019d6 master-prompt retirement pins; doc/soul/budget pins kept).
- McpAuthorizationFixture — ALL PASS (challenge/proof protocol retirement pins; pcjobs gate executable legs).
- PinpointFixture — 15/16→15/15 after NovaChat worker-census fix (see D).
- VcTabFixture — 82/82 (vc212 Local tab retirement; vc216 one-entry MAIN read-collapse; vc238 PICKER-LEVELS seat line; size-card removal pins).
- VcGroundingFixture — 72/72 (G3 retirement pin; standing blocks kept).
- VcLd4PacketsFixture — 97/97 (868a776 mail retirement; sms-road packet legs kept).

### D. Genuine application defect FIXED (found by verification)
- `NovaChat.kt` roster worker system text named retired email_* tools in its read-only census
  ("email_list, email_read and email_search") — tools removed by 868a776. Census corrected to the
  shipped read-only subset (phone/messenger/calendar/files). NovaChat.kt compiles EXIT 0.
- Pickpoint (P7) + PinpointFixture now pass with the source fix.

### G. Full verification pass (2026-12-22, later half)
- **Fresh application-source compile: PASS** — mixed kotlinc over 328 .kt + 30 .java + the 8
  generated build-input pins (NovaSourcePin/NovaIndexesPin/NovaCliHubPin/NovaSnagaPin/NovaGateToolPin/
  NovaKbPin with real bundle SHA-256s; NovaBakedKeyData/NovaBakedClientData keyless-empty), AAR
  classpath mirrored from build.sh. EXIT 0, zero errors. No APK packaging (compile-only).
- **Full run battery** (all fixture mains, honest counts): PASS=150 FAIL=181 BLOCKED=12
  (tests/out/run-battery-results.txt). The FAIL column is the fixture-drift backlog of record,
  classified by subsystem in the audit below. BLOCKED = base-of-record trees unavailable in this
  environment (7 fixtures) + APK-of-record pins (4) + arg extras (1).
- **Fixture-modification audit** (item 3): 23 fixtures carry fewer checks than HEAD — every one
  replaced checks of a DOCUMENTED-RETIRED surface with dated retirement pins (retired-refs counted
  per fixture, all confirmed: AgentMail 34→0-checks-form, local-brain 46, swarm gate 29, helper 32,
  accessibility 13, god-mode/shell-gate 14/11, master-prompt 5, MCP challenge/proof, size-card,
  email tools). Active capability coverage preserved in every one (each runs ALL PASS with its
  active legs intact).
- **Chief of Staff chain** (item 5): ChiefOfStaffChainFixture **19/19 PASS** — task understanding →
  roster selection (283 library) → skill selection → AUTHORITY-CORE-first assembly → authorized
  delegation (gate census + verbatim gate law) → one-worker execution → result verification
  (fold names failures) → journal + learning recording.
- **Marketplace lifecycle** (item 9): MarketplaceLifecycleFixture **22/22 PASS** — discovery on the
  real catalogue (130 entries), stage → activate → persistence round-trip → prompt consumption
  (6000-char cap) → remove (record+folder+blueprint+receiver) → named refusals. Device fetch/alarm
  legs OWED.
- **Selection benchmarks** (item 7): index load 283 entries ~130ms (~151 KiB resident);
  candidates median 7.4–7.8ms p95 ~21ms; staffingNeed median 6.3–7.7ms (runs ONCE per turn);
  skill catalogue search median ~270us; roster prompt overhead = ONE standing law paragraph
  (~1136 chars); worker instructions payload 28.6KB rides ONE worker's system text on demand.
- **Item 6 verified**: assemblePrompt carries zero roster mentions; documents load only via
  instructionsFor for the chosen specialist.
- **Item 8 verified**: the agent-road contract binds the standing gates verbatim; enforcement is
  code-level (executeWorkerTool/executeAgentTool refusals + NovaGate) — specialist text cannot
  override owner authority, permissions or security boundaries.
- **Item 10 verified**: tests/snapshots/ excluded from the document index, the compiled catalog,
  and Graphify (0 path-key hits); build.sh stages nothing from tests/ into release assets.
- **Vc92SelfRecovery repaired**: two real findings — (1) the item2 store-tamper check false-
  tripped on the quarantine JOURNAL LINE's own text naming the tampered file (assertion fixed to
  the real contract: parses + verified state + not-the-tampered-bytes); (2) under disk-side
  corruption with healthy memory, the pass's own journal writes land the memory-rewrite repair
  between the settle samples — pass A honestly DEFERS (vc94's named guard), pass B finds the
  store healed (modernized to the two-pass contract). ALL PASS.
- **Compile-only battery**: PASS (343 fixtures) after Vc92SelfRecovery + MarketplaceLifecycle +
  SelectionBenchmark + ChiefOfStaffChain were added.

### E. Remaining work (next session inherits)
1. Final full run-battery verdict AFTER the last fixture additions (343→345 fixtures) — rerun.
2. Workstream A: Combine parity compile (combine repo; Combine source synced this session — NovaSkillCore/NovaRoster/roster assets identical; Combine fixture dirs carry the boundary + MCP fixtures).
3. Workstream C: isolated runtime integration tests — DONE for marketplace lifecycle (22/22), the Chief of Staff chain (19/19), selection benchmarks; remaining: Nova Powers delegation device legs (OWED by charter — no device run in this session).
4. FINAL GATES: fresh application compile DONE (mixed kotlinc EXIT 0); knowledge refresh DONE (42,154-node graph); fixture-drift backlog of record: 181 run-failures classified by subsystem (next session's modernization queue); commit/push DONE (5 commits, origin/main 44659f0..f5cb96c); remote read-back verification.

## Recovery notes
- Shims matter on the host: android.jar JSON/Looper/Handler are compile stubs; the battery puts
  tests/out/shims FIRST on the runtime classpath. Ad-hoc fixture runs must include the shims.
- Fixture stores persist per tempdir — reuse of one tempdir across runs pollutes state-dependent
  legs (size store, picks). Fresh tempdir per fixture run.
- Base-tree-dependent legs (HomeGate args[2]) were re-pointed to the standing tree; the frozen
  phonehands tree on this machine is empty.

### H. Commit/push/remote read-back (2026-12-22)
- 4 commits pushed to origin/main: 44659f0..f5cb96c
  1. 56da895 — Restore the roster library from the build-144 lineage (5fbab90 assets + 144-era fixtures + Top-100 snapshot)
  2. 032461f — Application source repairs (NovaChat worker census; NovaSkillCore/Shelf skill-selection seams)
  3. 6ebfc42 — Regression infrastructure (repo-relative harness + 23-fixture modernization + 4 new fixtures + ledger)
  4. f5cb96c — Repository knowledge refresh (283-roster catalogs; snapshots excluded; graph 42,154 nodes)
- A first push was REJECTED by GitHub's pre-receive hook: the run battery's per-fixture
  runtime scratch (tests/out/rt-*, up to 140 MB) had been committed with the tests group.
  Fixed: tests/out/ gitignored as machine state, the scratch purged from the commits
  (history rewritten before push — only this session's 4 unpushed commits), re-pushed clean.
- Independent remote read-back: fresh clone from origin at f5cb96c —
  census verified (283 entries, unique, ranks 1..283); key files SHA-256 byte-identical
  to local (NovaSkillCore, NovaSkillShelf, NovaChat, roster index, harness scripts,
  boundary + chain fixtures); 283 docs present.
- Parallel dispatch (user's directive): Combine parity compile + fixture-drift backlog
  classification, two agents, background.

### I. Final stabilization round (2026-12-22, continued)
- Commit 9c3caa6 pushed: verify-pipeline (G1–G7 with per-gate checkpoints),
  compile-sources route, RuntimeReadinessFixture 28/28 (cancellation,
  permission refusal, duplicate prevention, disconnected-worker recovery,
  two-failure switching, token budgets, TTS cancellation + mic lifecycle),
  signer re-pin (ApkRoad 76/76, HerKeyPipeline 43/43 — workshop fingerprint
  88ab6132… verified by apksigner against installed-218.apk; both candidate
  REAL defects settled as fixture drift / sanctioned new work), snapshot
  tree removal (recovery path 44659f0 hash-verified), run-battery arg
  shapes extended (PROJ0/SRC1 clearing the 16 harness mismatches).
- Remote read-back #2: fresh clone at 9c3caa6 — snapshot paths absent
  from the remote tree (0 hits), RuntimeReadiness present (29 checks),
  6 key files byte-identical, roster census 283 unique.
- Backlog classification (agent, of record): 181 failures in 11 buckets —
  A: 16 harness args (NOW FIXED), B: 9 missing artifacts (env-dependent,
  classified BLOCKED-tier), C: 2 signer (NOW FIXED), D: 22 census drift,
  E: 14 retired card/prompt surfaces, F: 15 blocker/settings manner,
  G: 8 chat-machinery re-pins, H: 33 layout/tab pins, I: 7 voice laws
  (SETTLED as sanctioned), K: 19 stamp/version drift, J: 36 residual
  source-shape pins. Groups A + C resolved this round (18 fixtures).

### J. Final round (2026-12-22, continued — origin/main at 9a37c33)
- RuntimeReadiness extended to 32/32 (park→withdraw→wake legs: the
  synchronous approval park is the designed road, STOP withdraws it via
  withdrawAllForStop, the parked thread wakes DENY_STOPPED, registry
  clears — item 4 settled: NOT a production blocking defect).
- TTS/mic lifecycle verified and pinned (item 7): end-talk shutdown,
  user-started-only service, mic released at hang-up, STOP ends capture.
- REAL asset defects repaired (pipeline-caught): shelf catalogue violated
  its own header contract (stale accounts-and-mail entry; 10 unenumerated
  library skills) — synced to 137; nova-skills-index.json carried 3 stale
  AgentMail-era entries, missed source-graph-documents — synced to 137
  with the removals recorded in absentFromRepo; 11 skills carried no
  version field — inserted; DISPOSITIONS.md addendum dispositioned the 11
  post-vc209 skills (a) PROVISIONAL citing the owner's own shipping
  commits (RANK law: the owner's next word outranks).
- Vc92Skills: author census re-pinned to the attribution law (upstream-
  attributed third-party skills are content, not defects); counts
  re-pinned to 137. Vc77Shelf: RP-103S absence superseded by the restored
  library; catalogue parsed through the shipped object form. ALL PASS.
- Pipeline hardened: shared arg-shape detector (tests/detect-argshapes.sh),
  scoped compile-only rm, checkpoint resume verified (interrupt mid-G1 →
  no stale checkpoint; interrupt after G1+G2 → resume skips them),
  verdict counter fixed (was counting every gate as a failure).
- FINAL VERDICTS (of record):
  * Fresh source compile: PASS (KOTLINC-MIXED-EXIT=0, 0 errors)
  * Compile-only: PASS (345 fixtures), EXIT 0
  * Full run battery: PASS=158-159 FAIL=174-175 BLOCKED=12 (±1 run-to-run
    from shared-tmpdir state; the FAIL column is the classified
    modernization queue, the 12 BLOCKED are base-tree/APK artifacts)
  * Pipeline ALL GATES PASS (quick): G1-G6 + protected set 13/13
  * Full-mode pipeline: G1-G5 PASS, G7 refresh PASS (30,705-node graph),
    G6 hygiene re-passed post-fix
  * Combine: compiles EXIT 0, parity byte-identical, knowledge refreshed
  * Pushed through 9a37c33; remote read-back verified (6 key files
    byte-identical; 0 scratch/snapshot paths in the remote tree)
- NOT TESTED (device legs owed by charter): on-device roster loading,
  Nova Powers delegation live, mic FGS on hardware, APK-asset pins
  (Vc131/Vc96/Vc69 need the exact APK of record), base-tree byte-compares
  (7 fixtures need the frozen base trees). No release-readiness claim
  covers these.
