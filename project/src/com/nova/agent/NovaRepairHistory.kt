package com.nova.agent

import java.io.File
import java.util.Properties
import java.util.concurrent.Executors

/** Store only component names and counts. Never persist utterances or tool arguments. */
internal object NovaRepairHistory {
    private val worker = Executors.newSingleThreadExecutor()
    private fun root() = if (NovaStore.isLoaded()) NovaStore.currentFile()?.parentFile else null
    private fun load(dir: File) = Properties().apply {
        val file = File(dir, "repair-counts.properties")
        if (file.isFile) file.inputStream().use { load(it) }
    }

    private val warnings = mutableMapOf<String,Int>()
    @Synchronized fun observe(where:String) {
        val site = where.substringBefore(':').substringBefore('.')
        if (!site.matches(Regex("Nova[A-Za-z0-9_]{1,70}"))) return
        if (warnings.size >= 512 && site !in warnings) return
        val count = (warnings[site] ?: 0) + 1
        warnings[site] = count
        if (count == 3) record("warning-"+site,false)
    }

    fun toolResult(name: String, output: String) {
        if (NovaReviewGate.failed(output)) toolFailure(name)
    }

    fun toolFailure(name: String) {
        val safe = name.lowercase().replace(Regex("[^a-z0-9_.-]"), "_").take(72)
        if (safe.isNotBlank()) record("tool-$safe", false)
    }

    fun record(component: String, recovered: Boolean) {
        if (!component.matches(Regex("[A-Za-z0-9_.-]{1,96}"))) return
        val dir = root() ?: return
        worker.execute {
            try {
                if (root() != dir) return@execute
                val counts = load(dir)
                val count = counts.getProperty(component)?.toIntOrNull() ?: 0
                if (recovered) counts.remove(component)
                else counts.setProperty(component, (count + 1).toString())
                val tmp = File(dir, "repair-counts.tmp")
                tmp.outputStream().use { counts.store(it, null) }
                check(tmp.renameTo(File(dir, "repair-counts.properties")))
                if (recovered && component == "microphone") {
                    val lesson = "Reopening Android speech recognition with bounded backoff was followed by a nonempty final transcript. Check for calls and mute first."
                    NovaLearn.fileDistillation(dir,"recovery:android-mic","Microphone recovery",
                        "Android speech recognition",lesson,lesson,"Computer Science",false,
                        NovaLearn.Basis.SELF_STUDY,System.currentTimeMillis())
                }
            } catch (e: Exception) { NovaLog.w("NovaRepairHistory",e) }
        }
    }

    fun report(): String = try {
        val counts = root()?.let { load(it) } ?: Properties()
        counts.stringPropertyNames().sorted().take(32).joinToString("") { key ->
            if (key.startsWith("warning-")) return@joinToString "Repeated warnings in ${key.removePrefix("warning-")}. Inspect the local journal. "
            val source = if (key == "microphone") "NovaLiveNovaEngine.kt" else "NovaChat.kt and NovaLoopRecovery.kt"
            "Review $key after ${counts.getProperty(key)} recorded failures. Inspect $source and reproduce before preparing a change. "
        }
    } catch (e: Exception) { "Recovery history unavailable. " }
}
