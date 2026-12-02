package com.nova.agent

import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import org.json.JSONObject

/**
 * VcCliHubFixture — host proof for the CLI-Anything lane
 * (PREPARED build on nova1's frozen tree, 135/15.5.43;
 * INSPECTION-AND-DESIGN.md §7 in the lane record).
 *
 * Legs:
 *  pin     — the built bundle (build-out/build/
 *            nova-clihub.zip) hashes to the generated
 *            NovaCliHubPin, and the pin's versionCode ==
 *            the proof APK's badging versionCode.
 *  apk     — the proof APK carries assets/nova-clihub.zip
 *            STORED, byte-identical to the built bundle.
 *  core    — the leg's pure core: the marker grammar
 *            round-trips and refuses drift; the path rule
 *            accepts real member shapes and refuses every
 *            escape shape.
 *  manifest— the bundle manifest names exactly the first
 *            set {mermaid, live2d, intelwatch}, and every
 *            named module + launcher resolves in the cargo.
 *  host    — the HOST round-trip: the built bundle is
 *            unpacked to scratch, the leg's own launcher
 *            scripts + hub seed are written the way the leg
 *            writes them, and each harness answers its
 *            manifest probe + `cli-hub list` answers from
 *            the seeded cache. A code proof on the build
 *            host's Python — the on-device run is DEVICE
 *            PROOF PENDING, named in the lane's reports.
 *  door    — the door's pure core: the installed seed
 *            parses to exactly the first set; the command
 *            builder quotes a metacharacter argument as ONE
 *            argument; the list text names the first set.
 *  wiring  — cli_hub is the last name in ALL_TOOL_NAMES
 *            (appended last; the 35th on the lane's 135
 *            base, the 37th as shipped at the build 61
 *            freeze on the 36-name 152 base), its OA + G
 *            schemas build, it rides PLANNING + WORKING and
 *            no other seat, and every seat's measured
 *            tool-array size is printed and held against
 *            TOOLS_BUDGET_CHARS.
 *
 * Args: [0] scratch dir, [1] tree root, [2] proof APK,
 * [3] aapt2 (for the badging leg).
 */
object VcCliHubFixture {
    private var failures = 0
    private var checks = 0
    private fun check(name: String, ok: Boolean, detail: String = "") {
        checks++
        if (ok) println("PASS $name")
        else { failures++; println("FAIL $name :: $detail") }
    }

    private fun sha256(f: File): String {
        val d = MessageDigest.getInstance("SHA-256")
        f.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                d.update(buf, 0, n)
            }
        }
        return d.digest().joinToString("") { "%02x".format(it) }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args.getOrNull(0) ?: "/tmp").apply { mkdirs() }
        val tree = File(args.getOrNull(1) ?: "")
        val apk = File(args.getOrNull(2) ?: "")
        val aapt2 = args.getOrNull(3) ?: ""

        // ---------- pin + apk ----------
        val bundle = File(tree, "build-out/build/nova-clihub.zip")
        check("pin.bundle.exists", bundle.isFile, "build-out/build/nova-clihub.zip missing — run build.sh first")
        if (bundle.isFile) {
            val sha = sha256(bundle)
            check("pin.bundle.sha == NovaCliHubPin", sha == NovaCliHubPin.SHA256,
                "bundle $sha vs pin ${NovaCliHubPin.SHA256}")
            if (aapt2.isNotEmpty() && apk.isFile) {
                val badging = ProcessBuilder(aapt2, "dump", "badging", apk.absolutePath)
                    .redirectErrorStream(true).start().inputStream.bufferedReader().readText()
                val vc = Regex("""versionCode='(\d+)'""").find(badging)?.groupValues?.get(1)?.toIntOrNull()
                check("pin.versionCode == badging", vc != null && vc == NovaCliHubPin.VERSION_CODE,
                    "badging $vc vs pin ${NovaCliHubPin.VERSION_CODE}")
            }
            check("apk.exists", apk.isFile, "proof APK missing")
            if (apk.isFile) {
                ZipFile(apk).use { z ->
                    val e = z.getEntry("assets/nova-clihub.zip")
                    check("apk.asset.present", e != null)
                    if (e != null) {
                        check("apk.asset.stored", e.method == java.util.zip.ZipEntry.STORED,
                            "method ${e.method}")
                        val bytes = z.getInputStream(e).readBytes()
                        val d = MessageDigest.getInstance("SHA-256").digest(bytes)
                            .joinToString("") { "%02x".format(it) }
                        check("apk.asset.sha == pin", d == NovaCliHubPin.SHA256, "apk asset $d")
                    }
                }
            }
        }

        // ---------- core ----------
        val marker = NovaLinuxCore.clihubMarkerText(135, "abc123")
        check("core.marker.roundtrip", NovaLinuxCore.clihubMarkerCurrent(marker, 135, "abc123"))
        // The cache envelope the hub serves (build-61 freeze
        // root fix): the seed carries the stamp and the raw
        // registry verbatim under "data".
        val cacheSeed = NovaLinuxCore.clihubCacheSeed("{\"clis\": []}", 1_700_000_000L)
        val cacheObj = JSONObject(cacheSeed)
        check("core.cacheSeed.envelope",
            cacheObj.getLong("_cached_at") == 1_700_000_000L &&
                cacheObj.getJSONObject("data").getJSONArray("clis").length() == 0)
        check("core.marker.wrongSha", !NovaLinuxCore.clihubMarkerCurrent(marker, 135, "zzz"))
        check("core.marker.wrongVc", !NovaLinuxCore.clihubMarkerCurrent(marker, 136, "abc123"))
        check("core.marker.null", !NovaLinuxCore.clihubMarkerCurrent(null, 135, "abc123"))
        check("core.path.accepts", NovaLinuxCore.isSafeCliHubPath("clihub/site/cli_hub/cli.py"))
        for (bad in listOf("../x", "clihub/../x", "/clihub/x", "clihub\\x", "other/x", "clihub/", "clihub//x", "")) {
            check("core.path.refuses[$bad]", !NovaLinuxCore.isSafeCliHubPath(bad))
        }

        // ---------- manifest ----------
        val manifestFile = File(tree, "clihub/harnesses.json")
        check("manifest.exists", manifestFile.isFile)
        val harnesses = if (manifestFile.isFile) {
            NovaCliHubCore.parseManifest(manifestFile.readText(Charsets.UTF_8))
        } else emptyList()
        check("manifest.firstSet",
            harnesses.map { it.name }.toSet() == setOf("mermaid", "live2d", "intelwatch"),
            "names ${harnesses.map { it.name }}")
        for (h in harnesses) {
            val mod = File(tree, "clihub/site/" + h.module.replace('.', '/') + ".py")
            check("manifest.module[${h.name}]", mod.isFile, "missing $mod")
            check("manifest.launcher[${h.name}]", h.launcher.isNotEmpty() && h.probe.isNotEmpty())
        }

        // ---------- host round-trip ----------
        if (bundle.isFile) {
            val root = File(scratch, "linux").apply { deleteRecursively(); mkdirs() }
            ZipFile(bundle).use { z ->
                val entries = z.entries()
                while (entries.hasMoreElements()) {
                    val e = entries.nextElement()
                    val out = File(root, e.name)
                    if (e.isDirectory) out.mkdirs()
                    else {
                        out.parentFile?.mkdirs()
                        z.getInputStream(e).use { input -> out.outputStream().use { input.copyTo(it) } }
                    }
                }
            }
            val clihubDir = File(root, "clihub")
            val bin = File(scratch, "bin").apply { mkdirs() }
            val manifest = NovaCliHubCore.parseManifest(File(clihubDir, "harnesses.json").readText(Charsets.UTF_8))
            val hubObj = JSONObject(File(clihubDir, "harnesses.json").readText(Charsets.UTF_8)).getJSONObject("hub")
            val launchers = listOf(hubObj.getString("launcher") to hubObj.getString("module")) +
                manifest.map { it.launcher to it.module }
            for ((launcher, module) in launchers) {
                val f = File(bin, launcher)
                f.writeText(NovaLinuxCore.clihubLauncherScript(module, clihubDir.absolutePath))
                f.setExecutable(true)
            }
            val home = File(scratch, "home").apply { mkdirs() }
            val hubState = File(home, ".cli-hub").apply { mkdirs() }
            // Build-61 freeze root fix: the caches are seeded
            // in the hub's envelope form (the device leg's own
            // form) — a raw copy is read by the hub as no
            // cache, and list then dies on its fetch.
            val nowSec = System.currentTimeMillis() / 1000
            File(hubState, "registry_cache.json").writeText(
                NovaLinuxCore.clihubCacheSeed(File(clihubDir, "registry.json").readText(Charsets.UTF_8), nowSec)
            )
            File(hubState, "public_registry_cache.json").writeText(
                NovaLinuxCore.clihubCacheSeed(File(clihubDir, "public_registry.json").readText(Charsets.UTF_8), nowSec)
            )
            File(hubState, "installed.json").writeText(
                NovaLinuxCore.clihubInstalledSeed(manifest.map { it.name to it.version })
            )
            fun probe(cmd: List<String>): Pair<Int, String> {
                val pb = ProcessBuilder(cmd)
                pb.environment().clear()
                pb.environment()["HOME"] = home.absolutePath
                pb.environment()["PATH"] = bin.absolutePath + ":/usr/bin:/bin"
                pb.redirectErrorStream(true)
                val p = pb.start()
                val out = p.inputStream.bufferedReader().readText()
                return p.waitFor() to out
            }
            for (h in manifest) {
                val (code, out) = probe(listOf(File(bin, h.launcher).absolutePath) + h.probe)
                check("host.probe[${h.name}]", code == 0 && out.isNotBlank(), "exit $code")
            }
            val (hubCode, hubOut) = probe(listOf(File(bin, "cli-hub").absolutePath, "list"))
            check("host.hub.list", hubCode == 0 && hubOut.contains("mermaid"), "exit $hubCode")
        }

        // ---------- door core ----------
        val seed = NovaLinuxCore.clihubInstalledSeed(
            listOf("mermaid" to "1.0.0", "live2d" to "0.3.0", "intelwatch" to "1.0.0")
        )
        check("door.seed.parses",
            NovaCliHubCore.parseInstalled(seed) == setOf("mermaid", "live2d", "intelwatch"))
        check("door.installed.empty", NovaCliHubCore.parseInstalled(null).isEmpty() &&
            NovaCliHubCore.parseInstalled("not json").isEmpty())
        val line = NovaCliHubCore.commandLine("cli-anything-mermaid", listOf("new", "a; rm -rf /"))
        check("door.quote.metachar", line == "'cli-anything-mermaid' 'new' 'a; rm -rf /'", line)
        val listText = NovaCliHubCore.listText(harnesses, setOf("mermaid", "live2d", "intelwatch"), setOf("mermaid", "x"))
        check("door.list.names", listText.contains("mermaid") && listText.contains("live2d") &&
            listText.contains("intelwatch") && listText.contains("installed"))

        // ---------- wiring ----------
        // FREEZE re-pin (build 61, 2026-11-23, the freeze
        // charter's sign-off): the counts are measured on
        // THIS base — 36 names shipped at build 60 (self_view
        // last), cli_hub appended last makes 37. The lane's
        // prepared 35 was its 135 base's measure (34 + 1).
        // BUILD 63 re-pin (2026-11-23, pre-freeze): the
        // chartered Snaga build appends snaga_bridge last
        // after cli_hub — the census is 38 on this base;
        // cli_hub's own seat wiring below is unchanged.
        // BUILD 65 FREEZE RE-PIN Q3 (2026-11-23; gate-expectation fence, parent sign-off of record in
        // FREEZE-REPORT.md): the census is 43 on the merged tree — the five build-65 merge tools append
        // after snaga_bridge in merged landing order (S24), nova_update last; cli_hub's own seat wiring
        // below is unchanged.
        // BUILD 68 (vc160) FREEZE RE-PIN (2026-11-24; this freeze's
        // registration): the census is 44 — browser_job (Slot 65)
        // appends after nova_update; cli_hub's own seat wiring
        // below is unchanged.
        check("wiring.count", NovaBrains.ALL_TOOL_NAMES.size == 44,
            "size ${NovaBrains.ALL_TOOL_NAMES.size}")
        check("wiring.last", NovaBrains.ALL_TOOL_NAMES.last() == "browser_job")
        check("wiring.allOa", NovaBrains.allOaTools().length() == 44)
        check("wiring.allG", NovaBrains.allGTools().length() == 44)
        for (seat in NovaBrains.ToolSeat.values()) {
            val names = NovaBrains.toolNamesForSeat(seat, false)
            val shouldRide = seat == NovaBrains.ToolSeat.PLANNING || seat == NovaBrains.ToolSeat.WORKING
            check("wiring.seat[$seat]", (("cli_hub" in names) == shouldRide),
                "cli_hub in $seat = ${"cli_hub" in names}, expected $shouldRide")
            val size = NovaBrains.oaToolsForSeat(seat, false).toString().length
            println("MEASURE seat $seat tools chars = $size")
            check("wiring.budget[$seat]", size <= NovaBrains.TOOLS_BUDGET_CHARS,
                "$seat $size > budget ${NovaBrains.TOOLS_BUDGET_CHARS}")
        }
        val full = NovaBrains.oaToolsForSeat(NovaBrains.ToolSeat.PLANNING, true).toString().length
        println("MEASURE full-set tools chars = $full (budget ${NovaBrains.TOOLS_BUDGET_CHARS})")

        println("VcCliHubFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("CLIHUB FIXTURE: ALL PASS")
    }
}
