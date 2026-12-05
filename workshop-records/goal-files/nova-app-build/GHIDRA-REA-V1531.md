# GHIDRA + REA ANALYSIS — Nova v15.3.1 (phone)

**Subject:** `~/workspace/Nova-v15.3.1.apk` — 49,072,034 B, SHA-256 `d3f9dc72dcd6edec28c6ea95bc127dba8356be820413ef1921eff7fef2733717` (matches the vc68 build report exactly).
**Order:** owner, 2026-11-17 12:18 EST ("Ghidra and REA use them now on ide and nova phone") — reinstates both tools; the earlier exclusion is superseded. This report is the PHONE half.
**Method:** the established invocations, recovered from prior art (`~/workspace/tools/rea/NOTES.md`, `~/workspace/tmp-v122-ghidra/`, `~/workspace/tmp-v123-ghidra/`, `~/workspace/nova-apk/tests/audit-v123.md`) — REA 6.9.0 static-only ops, Ghidra 12.2 headless + `DumpSummary.java`, both under `JAVA_HOME=~/workspace/tools/jdk25`. REA stayed inside its static-only rule (no runtime/debugger/device ops).
**Where the findings go:** vc69 has **not** frozen (its tracks were actively compiling during this session; no BUILD-REPORT-VC69 exists) — **every finding below feeds the vc69 fix queue.**

---

## PROBLEMS FIRST

### F1 — No WireGuard tunnel exists anywhere in the shipped app (corroborates Goldfish Blocker 1, now triple-proven)
- REA classes census: **0** wireguard/VPN classes in 4,384 (coverage: complete).
- Ghidra dex: **0** VPN/WireGuard functions in 81,741 across both dex files (the single "VPN" hit is a Kotlin lambda hash string in NovaCall — not a VPN).
- REA package: no `VpnService` component among the 12 declared components; no `BIND_VPN_SERVICE` permission among the 34.
- What ships is the `ws://` socket client (NovaWsClient / NovaLinkOne) — the fallback, exactly as the Goldfish panel said. → vc69 track T1 owns this.

### F2 — The "removed completely" island is a complete compiled feature (corroborates Goldfish Blocker 2, at function level)
- REA census: `IslandStore` and `PillIsland` are present as classes, alongside NovaPillCenter, PillGeometry, PillMath, PillMotion, PillWords.
- Ghidra dex: **429 functions** in classes2.dex reference Island/Pill, including a full IslandStore data model (`IslandStore$Activity`, `$Scene`, copy/component accessors). This is not a leftover stub — it is the whole machinery, compiled in, with no island UI in the manifest. → vc69 track T2 owns this.

### F3 — NEW: libproot.so cannot load at all — its two runtime dependencies are absent from the APK
- `readelf -d libproot.so` → NEEDED: **`libtalloc.so.2`, `libandroid-shmem.so`**, libc.so.
- Full-APK listing search: **neither library exists anywhere in the APK** (not in `lib/`, not among the 61 `assets/emergency-build/` files).
- Consequence: beneath the EB's pin/eligibility gate there is a harder blocker — even if a route were pinned and the gate opened, the dynamic linker would refuse libproot.so. The static source audit could not see this; it is a dynamic-linking fact of the shipped binary, visible only to binary inspection. → New vc69 queue item (alongside T6's carrier decision): ship the two deps or strike the proot route.

### F4 — NEW: liblandlock-apply.so is shipped but referenced by nothing — dead native code
- It is a small, well-built, fail-closed confinement helper (Ghidra: 35 functions; strings: `landlock-apply <sandbox-root> [extra-ro-dir ...] -- <cmd> [args...]`, `PR_SET_NO_NEW_PRIVS`, **"refusing to run unconfined"**, then `execvp` of the target).
- But: **zero** occurrences of "landlock" in the string tables of either dex file — while the EB code names its other carriers literally (`/libproot.so`, `/libproot-loader.so`, `/libtermux-exec-ld-preload.so` all appear as dex strings). No app code can invoke it by name.
- 8,400 bytes of executable shipped dead. → vc69 queue: wire it to the EB/sandbox path it was built for, or remove it. Shipping an unreferenced confinement helper is exactly the kind of residue the removal law targets.

### F5 — EB carriers: reachable surface is one gated class, and the gate is closed — risk is dormant, not live
- Dex side: all EB references live in classes2.dex. The entry class is **`NovaEbExec`** (REA: 24 methods, 22 fields, an `Eligibility` inner type) with gate methods `artEligible`, `cachedRouteUsable`, `isKnownRoute`, `routesFor`, and argv/env builders `prootArgv`, `prootEnv`, `termuxExecEnv`, `execArgv`. Total EB dex surface (NovaEbExec + NovaEmergency + NovaBuilderKit): **307 functions** (Ghidra).
- The code's own verdict strings ship in the file: *"the proot route is unavailable in this build"*, *"the proot guest route stays ineligible until one is pinned; nothing was fetched and nothing was faked"*, *"the termux-exec route rewrites launches through the linker, which is unavailable."*
- Native side: none of the three carriers exports any JNI (0 `Java_*` symbols each) and no exported component fronts them — libproot.so (619 functions; full ptrace / execve / process_vm_readv+writev / socket surface, i.e. a complete proot) and libproot-loader.so (1 function — the static fixed-address loader stub, exactly as designed) are executables only the app itself can spawn; libtermux-exec-ld-preload.so (211 functions) exports precisely the 8 exec-family interposers (execl…fexecve) and can act only if a process is launched with it in `LD_PRELOAD`, which the gate currently never does.
- Verdict: the Goldfish panel's "shipped-but-DOWN" is accurate, and the dormancy is real — but it rests on one eligibility class and, per F3, one route is not merely gated but broken.

### F6 — libnova_llama.so exports its entire C++ surface (hardening note)
- 8,659 defined dynamic exports — the whole llama.cpp + mtmd API — with no symbol-visibility restriction. The app's actual JNI door is exactly **7 functions**, all `Java_com_nova_agent_NovaLocalBrain_*` (nativeGenerate, nativeGenerateImage, nativeGenerateAudio, nativeGenerateSpeech, nativeDecide, nativeMultimodalInfo, nativeSystemInfo).
- It also imports `fork` and `execlp` (llama.cpp common/server code paths) inside an in-process inference library.
- Not a vulnerability by itself (dynamic symbols are only callable from within the app's own process), but the queue should record it: if the local-brain surface ever loads untrusted model files, the in-process blast radius is the entire C++ API. Contrast liblitertlm_jni.so: 96,264 functions inside, only **48 exports**, all versioned LiteRT-LM JNI — the tightest surface of the three big libraries. libconscrypt_jni.so is stock-shaped: 5,433 functions, 2,999 exports (BoringSSL), JNI via `JNI_OnLoad`/RegisterNatives (0 static `Java_*` exports).

### F7 — Two exported activities (attack-surface note)
- REA package: `.NovaMainActivity` (exported, MAIN/LAUNCHER) **and** `.MainActivity` (exported). Every older audit (v9–v12.3) recorded exactly one activity. The legacy MainActivity's continued exported presence should be confirmed intentional in vc69 or removed — two exported entry activities is one more than the product needs.

### Confirmations (no problem found)
- **Signature (REA):** v1+v2+v3 present, v3.1 absent; single signer `C=US/O=Android/CN=Android Debug`, cert SHA-256 `0c18ffe635bbfdb6cf69f14d942b742070c37047e20fcc697225b884c9de60e6` (the lineage of record), serial `38AE09D2817B30A4`; **v2 and v3 content digests `matches_apk: true`**. Agrees with the vc68 report in full.
- **Package (REA):** `com.nova.agent`, versionCode 68, versionName 15.3.1, minSdk 26, targetSdk 35 — agrees with badging of record. **34 permissions** (incl. REQUEST_INSTALL_PACKAGES and 9 Health Connect reads — the product's stated scope; nothing unexpected). **12 components:** 2 activities (F7), 6 services (accessibility, notification listener, NovaWorkService, and the voice trio — voice interaction/session/recognition are exported but system-bound by design), 2 receivers, 2 providers (NovaFileProvider, and ShizukuProvider — exported per Shizuku's design, permission-guarded).
- **vc67/vc68 shipped claims check out in the file:** NovaSsh + the full `com.nova.agent.ssh.*` package (vc67 SSH), NovaFirebase + NovaFirebaseLogic (vc68 F), NovaDueDate (vc68 B), NovaLegacyOfficeExtract (vc68 E), NovaWeather, NovaWsClient — all present in the REA census. NovaBridge inventory (REA): **250 methods, 22 fields, 23 inner classes**.
- **EB asset payload:** 61 files under `assets/emergency-build/` (53 `.so` — the absl family, protobuf, libc++_shared, expat, fmt, png, z — the toolchain runtime the EB would extract). Counted and identified; not individually Ghidra-analyzed (stock third-party runtime libraries, inert as assets; see limits).

---

## WHAT RAN

### REA 6.9.0 (JADX headless bridge 0.7.1, jar SHA-256 verified `6e5eacf5…3ff75`)
Outputs in `~/workspace/nova-apk/tests/`, same shapes as the v114/v122/v123 runs:
| Output | Result |
|---|---|
| `rea-v1531-signature.json` | PASS — see Confirmations |
| `rea-v1531-package.json` | PASS — package/permissions/components above |
| `rea-v1531-classes.json` | 4,384 classes, coverage complete, 157 `com.nova.agent` |
| `rea-v1531-bridge.json` | NovaBridge: 250 methods / 22 fields / 23 inner |
| `rea-v1531-ebexec.json` | NovaEbExec: 24 methods, Eligibility gate (F5) |

### Ghidra 12.2 headless + DumpSummary.java (established method)
Projects in `/root/v1531-ghidra/` (see environment journal for why not the workspace lane); run logs + extracted dumps in `~/workspace/tmp-v1531-ghidra/`.
| Program | Result |
|---|---|
| classes.dex (APK import) | Analysis succeeded — **47,669 functions** |
| classes2.dex (second pass, `-process`) | Analysis succeeded — **34,072 functions** |
| libproot.so | Analysis succeeded — **619 functions** (v12.3's proot: 482 — a newer/larger proot build) |
| libproot-loader.so | Analysis succeeded — **1 function** (static loader stub) |
| libtermux-exec-ld-preload.so | Analysis succeeded — **211 functions** |
| liblandlock-apply.so | Analysis succeeded — **35 functions** |
| libconscrypt_jni.so | Analysis succeeded — **5,433 functions** |
| libnova_llama.so | Analysis succeeded — **15,042 functions** |
| liblitertlm_jni.so | Analysis succeeded — **96,264 functions** |

Method note: the APK import auto-analyzes only the first dex program; classes2.dex reported 0 functions until re-processed with analysis. Caught and fixed in-run — without the second pass, the entire EB/bridge dex (classes2) would have been silently unanalyzed.
Second method note: DumpSummary's ClassCount reads 0 for both dex programs — Ghidra 12.2's DEX loader does not emit CLASS-type symbols here. **REA is the class authority (4,384); Ghidra is the function authority (81,741).** Do not read the 0 as an empty dex.

---

## WHAT COULD NOT BE REACHED, AND WHY

- **The 53 EB asset `.so` files were not individually Ghidra-analyzed** — they are stock third-party runtime libraries (absl/protobuf/libc++ etc.) carried as inert assets for a toolchain that is itself DOWN; the problem-finding value per hour was in the carriers and the dex. They were inventoried and hash-listed via the APK listing instead.
- **No decompiler deep-dives** (call-graph tracing inside NovaEbExec, proot internals) were run — DumpSummary-level census + dynsym/string evidence answers the chartered questions (entry points, reachable surface, dead code). Anything deeper is a follow-up, not a gap in these verdicts.
- **Nothing was executed.** Both tools ran static-only, per REA's standing rule and the task's scope. Runtime reachability claims are therefore stated as static evidence (gates, strings, symbol tables), not observed behaviour.

## ENVIRONMENT JOURNAL (workaround-search law — attempts, in order)
1. **Workspace quota (EDQUOT):** at start, *all* writes under `/home/hatch` failed despite 46 GB free on the volume. Freed ~935 MB of regenerable package-manager caches (`~/.cache/uv`, `pnpm`, `pip`) → writes restored. Noted for the parent: ~40 GB of `.tmp-v12*` scratch dirs from old lanes still sit in the workspace — flagged, **not** deleted (not this task's call).
2. **REA package run #1 — ENOSPC:** the JADX bridge spools temp into `/tmp` (512 MB tmpfs, nearly full). Fixed by redirecting `TMPDIR` to the workspace lane; package then succeeded.
3. **REA classes attempts #1–#2 — contention, not breakage:** the vc69 build was compiling in parallel (load average peaked ~13 on 1.5 shared CPUs). Attempt 1 died on a bridge-source stability race; attempt 2 on the bridge-startup handshake timeout — its own diagnostics show the bridge JVM started and registered all tools, just too slowly. Once the build's compile burst passed, the identical command completed in **26 seconds**. No SSL/daemon-dispatch symptoms appeared anywhere: the Java-TCP gate (`other_tcp=Deny`) did **not** bite — Ghidra headless and the JADX stdio bridge are local file work, and both ran.
4. **Ghidra big-library imports — ENOSPC even with projects in /root:** root cause found in the stack trace — Ghidra spools an unsaved program's DB buffer files into `java.io.tmpdir`, i.e. `/tmp`, which the vc69 build's own `/tmp` usage had filled to 64 KB free. Fixed with `JAVA_TOOL_OPTIONS=-Djava.io.tmpdir=/root/v1531-ghidra/tmp`. After the fix, every remaining analysis succeeded first try. Ghidra projects therefore live in `/root/v1531-ghidra/`; all logs/dumps are in the workspace lane (`~/workspace/tmp-v1531-ghidra/`).
