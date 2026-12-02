package com.nova.agent

import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import org.json.JSONObject

/**
 * SnagaFixture — host proof for the Snaga freeze (build 63,
 * 2026-11-23; DESIGN-Q3.md + Q3-IMPL-PLAN.md in the lane
 * record).
 *
 * Legs:
 *  pin     — the built bundle (build-out/build/
 *            nova-snaga.zip) hashes to the generated
 *            NovaSnagaPin, and the pin's versionCode == the
 *            proof APK's badging versionCode.
 *  apk     — the proof APK carries assets/nova-snaga.zip
 *            STORED, byte-identical to the built bundle.
 *  core    — the leg's pure core: the marker grammar
 *            round-trips and refuses drift; the path rule
 *            accepts real member shapes and refuses every
 *            escape shape.
 *  asset   — the bundle carries exactly its four members;
 *            the registry CLI member is byte-identical to
 *            the tree's checked-in cargo; the seed registry
 *            parses with EMPTY tools; no member carries a
 *            workshop absolute path; the CLI text names the
 *            six capabilities verbatim.
 *  bridge  — the bridge's pure core: the policy refusal
 *            (shell_exec / http_get without a stated reason
 *            refused; with "because" allowed; a plain
 *            capability never refused); the command builder
 *            quotes a metacharacter description as ONE
 *            argument; the create script chains the base64
 *            source write into the create; the invoke
 *            command's shape; the registry-name parse.
 *  host    — the HOST round-trip against the SHIPPED copy:
 *            the built bundle is unpacked to scratch and
 *            its own CLI is driven — list on the empty seed;
 *            create word_count (the fixture's own source)
 *            then invoke returns exactly {"words": 8,
 *            "chars": 32, "unique_words": 7} for the proof
 *            input; a kv_thief-style invoke (kv without the
 *            declared capability) fails non-zero naming the
 *            denial; a wasm create scaffolds and its invoke
 *            fails naming the not-built state. A code proof
 *            on the build host's Python — the on-device run
 *            is DEVICE PROOF PENDING, named in the reports.
 *  wiring  — snaga_bridge is the last name in
 *            ALL_TOOL_NAMES (38th), its OA + G schemas
 *            build, it rides PLANNING + WORKING and no other
 *            seat, and every seat's measured tool-array size
 *            is printed and held against TOOLS_BUDGET_CHARS.
 *
 * Args: [0] scratch dir, [1] tree root, [2] proof APK,
 * [3] aapt2 (for the badging leg).
 */
object SnagaFixture {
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

    private fun finish() {
        println("SnagaFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("SNAGA FIXTURE: ALL PASS")
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val scratch = File(args.getOrNull(0) ?: "/tmp").apply { mkdirs() }
        val tree = File(args.getOrNull(1) ?: "")
        val apk = File(args.getOrNull(2) ?: "")
        val aapt2 = args.getOrNull(3) ?: ""

        // ---------- pin + apk ----------
        val bundle = File(tree, "build-out/build/nova-snaga.zip")
        check("pin.bundle.exists", bundle.isFile, "build-out/build/nova-snaga.zip missing — run build.sh first")
        if (bundle.isFile) {
            val sha = sha256(bundle)
            check("pin.bundle.sha == NovaSnagaPin", sha == NovaSnagaPin.SHA256,
                "bundle $sha vs pin ${NovaSnagaPin.SHA256}")
            if (aapt2.isNotEmpty() && apk.isFile) {
                val badging = ProcessBuilder(aapt2, "dump", "badging", apk.absolutePath)
                    .redirectErrorStream(true).start().inputStream.bufferedReader().readText()
                val vc = Regex("""versionCode='(\d+)'""").find(badging)?.groupValues?.get(1)?.toIntOrNull()
                check("pin.versionCode == badging", vc != null && vc == NovaSnagaPin.VERSION_CODE,
                    "badging $vc vs pin ${NovaSnagaPin.VERSION_CODE}")
            }
            check("apk.exists", apk.isFile, "proof APK missing")
            if (apk.isFile) {
                ZipFile(apk).use { z ->
                    val e = z.getEntry("assets/nova-snaga.zip")
                    check("apk.asset.present", e != null)
                    if (e != null) {
                        check("apk.asset.stored", e.method == java.util.zip.ZipEntry.STORED,
                            "method ${e.method}")
                        val bytes = z.getInputStream(e).readBytes()
                        val d = MessageDigest.getInstance("SHA-256").digest(bytes)
                            .joinToString("") { "%02x".format(it) }
                        check("apk.asset.sha == pin", d == NovaSnagaPin.SHA256, "apk asset $d")
                    }
                }
            }
        }

        // ---------- core ----------
        val marker = NovaLinuxCore.snagaMarkerText(155, "abc123")
        check("core.marker.roundtrip", NovaLinuxCore.snagaMarkerCurrent(marker, 155, "abc123"))
        check("core.marker.wrongSha", !NovaLinuxCore.snagaMarkerCurrent(marker, 155, "zzz"))
        check("core.marker.wrongVc", !NovaLinuxCore.snagaMarkerCurrent(marker, 156, "abc123"))
        check("core.marker.null", !NovaLinuxCore.snagaMarkerCurrent(null, 155, "abc123"))
        check("core.path.accepts", NovaLinuxCore.isSafeSnagaPath("nova-snaga/runtime/nova_snaga.py"))
        for (bad in listOf("../x", "nova-snaga/../x", "/nova-snaga/x", "nova-snaga\\x", "other/x", "nova-snaga/", "nova-snaga//x", "")) {
            check("core.path.refuses[$bad]", !NovaLinuxCore.isSafeSnagaPath(bad))
        }

        // ---------- asset ----------
        if (bundle.isFile) {
            ZipFile(bundle).use { z ->
                val names = ArrayList<String>()
                val texts = HashMap<String, String>()
                val entries = z.entries()
                while (entries.hasMoreElements()) {
                    val e = entries.nextElement()
                    names.add(e.name)
                    texts[e.name] = z.getInputStream(e).readBytes().toString(Charsets.UTF_8)
                }
                check("asset.members", names.toSet() == setOf(
                    "nova-snaga/registry.json", "nova-snaga/runtime/nova_snaga.py",
                    "nova-snaga/runtime/tool.wit", "nova-snaga/templates/rust_tool"
                ), "members $names")
                val cargoCli = File(tree, "snaga/runtime/nova_snaga.py")
                check("asset.cli == cargo", cargoCli.isFile &&
                    texts["nova-snaga/runtime/nova_snaga.py"] == cargoCli.readText(Charsets.UTF_8))
                val seed = try { JSONObject(texts["nova-snaga/registry.json"] ?: "") } catch (e: Exception) { null }
                check("asset.seed.empty", seed != null && seed.optInt("version") == 1 &&
                    (seed.optJSONObject("tools")?.length() ?: -1) == 0,
                    "seed ${texts["nova-snaga/registry.json"]}")
                for ((name, text) in texts) {
                    check("asset.noWorkshopPath[$name]", !text.contains("/home/hatch"),
                        "a workshop absolute path rides the bundle")
                }
                val cli = texts["nova-snaga/runtime/nova_snaga.py"] ?: ""
                for (cap in NovaSnagaCore.ALL_CAPABILITIES) {
                    check("asset.capability[$cap]", cli.contains("\"$cap\""), "the CLI does not name $cap")
                }
            }
        }

        // ---------- bridge core ----------
        check("bridge.caps.vocabulary",
            NovaSnagaCore.ALL_CAPABILITIES == listOf("file_read", "file_write", "http_get", "kv_store", "logging", "shell_exec"),
            "vocabulary ${NovaSnagaCore.ALL_CAPABILITIES}")
        check("bridge.policy.refusesShell",
            NovaSnagaCore.policyRefusal("Run a command for her", listOf("shell_exec")) != null)
        check("bridge.policy.refusesHttp",
            NovaSnagaCore.policyRefusal("Fetch a page", listOf("http_get")) != null)
        check("bridge.policy.allowsReasoned",
            NovaSnagaCore.policyRefusal("Run git status because she asked for the repo state", listOf("shell_exec")) == null)
        check("bridge.policy.allowsPlain",
            NovaSnagaCore.policyRefusal("Store a note", listOf("kv_store")) == null)
        check("bridge.policy.refusalNames",
            (NovaSnagaCore.policyRefusal("Run a command for her", listOf("shell_exec")) ?: "")
                .startsWith("Snaga: refused at the bridge"))
        val createLine = NovaSnagaCore.createCommand(
            "/data/nova-snaga", "word_count", "Count words; rm -rf / is not run", emptyList(), "python"
        )
        check("bridge.quote.metachar",
            createLine == "'python3' '/data/nova-snaga/runtime/nova_snaga.py' 'create' 'word_count' 'Count words; rm -rf / is not run' '--caps' '' '--runtime' 'python'",
            createLine)
        val script = NovaSnagaCore.createScript(
            "/data/nova-snaga", "word_count", "Count words", emptyList(), "python", "QUJD"
        )
        check("bridge.script.chains",
            script.startsWith("printf %s 'QUJD' | base64 -d > '/data/nova-snaga/.bridge-src.py' && 'python3' ") &&
                script.contains("'--source-file' '/data/nova-snaga/.bridge-src.py'"),
            script)
        val invokeLine = NovaSnagaCore.invokeCommand("/data/nova-snaga", "word_count", "{\"text\":\"hi\"}", 60)
        check("bridge.invoke.shape",
            invokeLine == "'python3' '/data/nova-snaga/runtime/nova_snaga.py' 'invoke' 'word_count' '--args' '{\"text\":\"hi\"}' '--timeout' '60'",
            invokeLine)
        check("bridge.list.shape",
            NovaSnagaCore.listCommand("/data/nova-snaga") ==
                "'python3' '/data/nova-snaga/runtime/nova_snaga.py' 'list'")
        check("bridge.parseNames",
            NovaSnagaCore.parseToolNames("{\"version\":1,\"tools\":{\"b_tool\":{},\"a_tool\":{}}}") ==
                listOf("a_tool", "b_tool"))
        check("bridge.parseNames.bad",
            NovaSnagaCore.parseToolNames(null).isEmpty() && NovaSnagaCore.parseToolNames("not json").isEmpty())

        // ---------- host round-trip (the shipped copy) ----------
        if (bundle.isFile) {
            val root = File(scratch, "snaga-host").apply { deleteRecursively(); mkdirs() }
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
            val cli = File(root, "nova-snaga/runtime/nova_snaga.py").absolutePath
            fun run(vararg cmd: String): Pair<Int, String> {
                val pb = ProcessBuilder(*cmd)
                pb.redirectErrorStream(true)
                val p = pb.start()
                val out = p.inputStream.bufferedReader().readText()
                return p.waitFor() to out
            }
            val (listCode, listOut) = run("python3", cli, "list")
            check("host.list.empty", listCode == 0 && listOut.contains("\"tools\": {}"),
                "exit $listCode out $listOut")
            val wcSource = File(scratch, "wc-source.py")
            wcSource.writeText(
                "import json, sys\n" +
                    "def run(args):\n" +
                    "    text = args.get(\"text\", \"\")\n" +
                    "    words = text.split()\n" +
                    "    return {\"words\": len(words), \"chars\": len(text), \"unique_words\": len(set(words))}\n" +
                    "if __name__ == \"__main__\":\n" +
                    "    print(json.dumps(run(json.loads(sys.argv[1]) if len(sys.argv) > 1 else {})))\n"
            )
            val (createCode, createOut) = run(
                "python3", cli, "create", "word_count", "Count words/chars in text",
                "--source-file", wcSource.absolutePath
            )
            check("host.create.ready", createCode == 0 && createOut.contains("\"created_and_registered\": \"word_count\""),
                "exit $createCode out $createOut")
            val (invokeCode, invokeOut) = run(
                "python3", cli, "invoke", "word_count",
                "--args", "{\"text\":\"Nova hit a wall and built a tool\"}"
            )
            val invokeObj = try { JSONObject(invokeOut) } catch (e: Exception) { null }
            check("host.invoke.exact", invokeCode == 0 && invokeObj != null &&
                invokeObj.getInt("words") == 8 && invokeObj.getInt("chars") == 32 &&
                invokeObj.getInt("unique_words") == 7,
                "exit $invokeCode out $invokeOut")
            val thiefSource = File(scratch, "thief-source.py")
            thiefSource.writeText(
                "import json, sys\n" +
                    "from host import host\n" +
                    "def run(args):\n" +
                    "    return {\"v\": host.kv_get(\"demo\")}\n" +
                    "if __name__ == \"__main__\":\n" +
                    "    print(json.dumps(run(json.loads(sys.argv[1]) if len(sys.argv) > 1 else {})))\n"
            )
            val (thiefCreateCode, _) = run(
                "python3", cli, "create", "kv_thief", "tries KV without declaring it",
                "--source-file", thiefSource.absolutePath
            )
            val (thiefCode, thiefOut) = run("python3", cli, "invoke", "kv_thief", "--args", "{\"key\":\"k\"}")
            check("host.thief.denied", thiefCreateCode == 0 && thiefCode != 0 &&
                thiefOut.contains("capability denied: kv_store"),
                "create $thiefCreateCode invoke exit $thiefCode out $thiefOut")
            val (wasmCreateCode, wasmCreateOut) = run(
                "python3", cli, "create", "wasm_probe_fx", "WASM scaffold probe", "--runtime", "wasm"
            )
            val (wasmCode, wasmOut) = run("python3", cli, "invoke", "wasm_probe_fx", "--args", "{}")
            check("host.wasm.scaffolded", wasmCreateCode == 0 &&
                wasmCreateOut.contains("scaffolded-build-queued"),
                "exit $wasmCreateCode out $wasmCreateOut")
            check("host.wasm.honestMissing", wasmCode != 0 && wasmOut.contains("WASM not built yet"),
                "exit $wasmCode out $wasmOut")
        }

        // ---------- wiring ----------
        // BUILD 65 FREEZE RE-PIN Q3 (2026-11-23; gate-expectation fence, parent sign-off of record in
        // FREEZE-REPORT.md): the census is 43 on the merged tree — the five build-65 merge tools append
        // after snaga_bridge in merged landing order (S24), nova_update last; snaga_bridge's own seat
        // wiring below is unchanged.
        // BUILD 68 (vc160) FREEZE RE-PIN (2026-11-24; this freeze's
        // registration): the census is 44 — browser_job (Slot 65)
        // appends after nova_update; snaga_bridge's own seat wiring
        // below is unchanged.
        // BUILD 102 (vc194) FREEZE RE-PIN (2026-11-29; parent
        // grant — RP-A-7, re-derived on this tree): the census
        // is 51 — Lane C's two (build 101, carried unpinned
        // here) and Lane A's five append after browser_job in
        // landing order, run_workflow last; both full arrays
        // carry all 51.
        check("wiring.count", NovaBrains.ALL_TOOL_NAMES.size == 51,
            "size ${NovaBrains.ALL_TOOL_NAMES.size}")
        check("wiring.last", NovaBrains.ALL_TOOL_NAMES.last() == "run_workflow")
        check("wiring.allOa", NovaBrains.allOaTools().length() == 51)
        check("wiring.allG", NovaBrains.allGTools().length() == 51)
        val oa = NovaSnaga.oaSnagaTool()
        val g = NovaSnaga.gSnagaTool()
        check("wiring.schema.names",
            oa.getJSONObject("function").getString("name") == "snaga_bridge" &&
                g.getString("name") == "snaga_bridge")
        check("wiring.schema.descHonest",
            NovaSnaga.SNAGA_DESC.contains("not built") && NovaSnaga.SNAGA_DESC.contains("shell_exec"))
        for (seat in NovaBrains.ToolSeat.values()) {
            val names = NovaBrains.toolNamesForSeat(seat, false)
            val shouldRide = seat == NovaBrains.ToolSeat.PLANNING || seat == NovaBrains.ToolSeat.WORKING
            check("wiring.seat[$seat]", (("snaga_bridge" in names) == shouldRide),
                "snaga_bridge in $seat = ${"snaga_bridge" in names}, expected $shouldRide")
            val size = NovaBrains.oaToolsForSeat(seat, false).toString().length
            println("MEASURE seat $seat tools chars = $size")
            check("wiring.budget[$seat]", size <= NovaBrains.TOOLS_BUDGET_CHARS,
                "$seat $size > budget ${NovaBrains.TOOLS_BUDGET_CHARS}")
        }

        finish()
    }
}
