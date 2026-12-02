package com.nova.agent

import java.io.File

/**
 * LocalBrainAbsenceFixture — vc212 (owner order 2026-12-01
 * 05:07 EST: "take out the whole local brain and all models
 * for it and make sure i have no demon"): host proof that
 * the local brain is ABSENT from the shipped tree, in every
 * shape it could hide in:
 *  - its source files do not exist (the six named files,
 *    NovaFallback.kt — proven entirely local-brain and
 *    deleted with nothing re-homed — and NovaLitertBrain
 *    .java, the native engines' only Java face);
 *  - no declaration of any of its type names stands
 *    anywhere in project/src (removal NOTES may name the
 *    dead in prose — the tree's standing idiom — but no
 *    class, object or interface of theirs is declared);
 *  - its bridge doors are gone from NovaBridge.java (no
 *    localBrainStart/localBrainPoll method shapes);
 *  - its seat machinery is gone from NovaBrains.kt (no
 *    ToolSeat.LOCAL, no localToolDeclarations) and no
 *    provider dispatch on "local" stands in NovaChat.kt;
 *  - no local-model assets ride: nothing under
 *    project/assets names an LFM3/Qwen/LiteRT model, the
 *    tree-root PINNED manifests are gone, and the native
 *    engines (libnova_llama.so, liblitertlm_jni.so, the
 *    litertlm AAR) are out of the tree.
 *
 * Usage: LocalBrainAbsenceFixture <tempdir> <laneRoot>
 */
object LocalBrainAbsenceFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])
        val srcDir = File(lane, "project/src/com/nova/agent")

        // ---------- 1. the files do not exist ----------
        for (f in listOf(
            "NovaLocalBrain.java", "NovaLocalModels.java",
            "NovaLocalPersonality.kt", "NovaLfm3Router.kt",
            "NovaLfm3Runner.kt", "NovaLfm3ToolcallGate.kt",
            "NovaFallback.kt", "NovaLitertBrain.java"
        )) {
            check("absent.file.$f", !File(srcDir, f).exists())
        }

        // ---------- 2. no declaration of the dead types ----------
        val decl = Regex(
            """(class|object|interface)\s+(NovaFallback|NovaLocalBrain|NovaLocalModels|NovaLocalPersonality|NovaLfm3Router|NovaLfm3Runner|NovaLfm3ToolcallGate|NovaLitertBrain)\b"""
        )
        var declHits = 0
        var filesScanned = 0
        srcDir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
            filesScanned++
            if (decl.containsMatchIn(f.readText(Charsets.UTF_8))) declHits++
        }
        check("absent.no-declarations (scanned $filesScanned sources)", declHits == 0)

        // ---------- 3. the bridge doors are gone ----------
        val bridgeSrc = File(srcDir, "NovaBridge.java").readText(Charsets.UTF_8)
        check(
            "absent.bridge-doors",
            !bridgeSrc.contains("localBrainStart(") && !bridgeSrc.contains("localBrainPoll(")
        )

        // ---------- 4. the seat machinery is gone ----------
        // Code-only text for the seat/dispatch legs: the tree's
        // removal NOTES name the departed machinery in comments
        // (that idiom is deliberate), so these two legs read the
        // source with comments stripped — they pin that no CODE
        // carries the seat or the dispatch, not that history is
        // unmentionable.
        fun codeOnly(text: String): String =
            text.replace(Regex("/\\*[\\s\\S]*?\\*/"), " ")
                .lines().joinToString("\n") { it.substringBefore("//") }
        val brainsSrc = codeOnly(File(srcDir, "NovaBrains.kt").readText(Charsets.UTF_8))
        check(
            "absent.seat",
            !brainsSrc.contains("ToolSeat.LOCAL") && !brainsSrc.contains("localToolDeclarations")
        )
        val chatSrc = codeOnly(File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8))
        check("absent.no-local-dispatch", !chatSrc.contains("provider == \"local\""))

        // ---------- 5. no local-model assets or engines ride ----------
        val assetsDir = File(lane, "project/assets")
        var assetHits = 0
        if (assetsDir.exists()) {
            assetsDir.walkTopDown().filter { it.isFile }.forEach { f ->
                val n = f.name.lowercase()
                if (n.contains("lfm3") || n.contains("qwen") || n.contains("litertlm")) assetHits++
            }
        }
        check("absent.no-model-assets", assetHits == 0)
        check(
            "absent.pinned-manifests",
            !File(lane, "PINNED-LFM3-MANIFEST.json").exists() &&
                !File(lane, "PINNED-QWEN-SPECIALISTS-MANIFEST.json").exists()
        )
        check(
            "absent.native-engines",
            !File(lane, "project/jniLibs/arm64-v8a/libnova_llama.so").exists() &&
                !File(lane, "project/jniLibs/arm64-v8a/liblitertlm_jni.so").exists() &&
                !File(lane, "project/libs/litertlm-android-0.19.1.aar").exists()
        )

        if (failures == 0) {
            println("LOCALBRAINABSENCE FIXTURE: ALL PASS")
        } else {
            println("LOCALBRAINABSENCE FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
