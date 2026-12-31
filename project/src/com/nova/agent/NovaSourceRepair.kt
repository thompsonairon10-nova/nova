package com.nova.agent

import java.io.File
import java.io.InputStream
import java.nio.file.Files
import java.security.MessageDigest
import java.util.zip.ZipFile

internal object NovaSourceRepair {
    private val protected = Regex("""adb|pairing|paircode|mcp|novalink|tailscale|signing|keystore|apikey|elevenlabs|credential|vaultkey|linksecret|apksigner|keypass|storepass|novasourcerepair""")
    private fun sensitive(s:String) = protected.containsMatchIn(s.lowercase().replace(Regex("[^a-z0-9]"), ""))
    // Only reviewed modules may enter an executable candidate. Restoration
    // of an exact signed bundle entry is a separate operation.
    private val modules = setOf("LiveInputMeter", "LiveMicHealth", "LiveTurnGate",
        "MicRetry", "NovaAvatarMode", "NovaUnderLogo", "NovaComposerLock", "NovaInsets")
        .map { "com/nova/agent/$it.kt" }.toSet()
    @Volatile private var baseline = emptyMap<String,String>()

    fun allowed(root:File, path:String, text:String):Boolean {
        val expected = baseline[path] ?: return false
        if (!safeText(root,path,text)) return false
        val file = File(root,path)
        return file.isFile && digest(file.inputStream()) == expected
    }

    fun safeText(root:File, path:String, text:String):Boolean {
        if (!path.matches(Regex("[A-Za-z0-9_./-]+")) || path.split('/').any { it in listOf("",".","..") }) return false
        val f=File(root,path)
        if (f.canonicalFile != f.absoluteFile || sensitive(path) || sensitive(text)) return false
        return !f.exists() || (f.isFile && !sensitive(f.readText()))
    }

    // Include only declared edits. Verify the same bytes that enter the archive.
    fun packageChanges(root: File, work: File, output: File, changes: List<Pair<String,String>>): Boolean {
        if (changes.isEmpty() || changes.distinctBy { it.first }.size != changes.size) return false
        val temp = File.createTempFile("candidate-", ".zip", output.parentFile)
        return try {
            java.util.zip.ZipOutputStream(temp.outputStream().buffered()).use { out ->
                for ((path, hash) in changes) {
                    require(allowed(root,path,""))
                    val file = File(work,path)
                    require(file.isFile && file.canonicalFile == file.absoluteFile)
                    val data = file.readBytes()
                    require(digest(data.inputStream()) == hash && allowed(root,path,data.toString(Charsets.UTF_8)))
                    out.putNextEntry(java.util.zip.ZipEntry(path))
                    out.write(data)
                    out.closeEntry()
                }
            }
            Files.move(temp.toPath(),output.toPath(),java.nio.file.StandardCopyOption.ATOMIC_MOVE)
            true
        } catch (_: Exception) {
            false
        } finally { temp.delete() }
    }

    fun digest(input:InputStream):String {
        val md=MessageDigest.getInstance("SHA-256")
        input.use { stream ->
            val buf=ByteArray(32768)
            while(true) {
                val n=stream.read(buf)
                if(n<0) break
                md.update(buf,0,n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    @Volatile var summary = "Source audit pending. "
        private set

    @Synchronized fun audit(root:File, zip:File, pin:String) {
        baseline = emptyMap()
        val pins = mutableMapOf<String,String>()
        summary="Source audit incomplete. "
        require(root.isDirectory && root.absoluteFile==root.canonicalFile && digest(zip.inputStream())==pin)
        var checked=0
        var restored=0
        var review=0
        val issues = mutableListOf<String>()
        val fixed = mutableListOf<String>()
        fun flag(path:String, reason:String) {
            review++
            if (issues.size < 16) {
                val label = if (sensitive(path)) "[protected]" else path.take(160)
                issues.add("$label ($reason)")
            }
        }
        ZipFile(zip).use { z ->
            for(entry in z.entries().asSequence()) {
                if(entry.isDirectory) continue
                val path=entry.name.removePrefix("source/")
                require(path.split('/').none { it.isEmpty() || it=="." || it==".." })
                checked++
                try {
                    val file=File(root,path)
                    if(file.canonicalFile!=file.absoluteFile || Files.isSymbolicLink(file.toPath())) { flag(path,"unsafe link"); continue }
                    val expected=digest(z.getInputStream(entry))
                    if (path in modules) pins[path] = expected

                    if(file.exists()) {
                        if(!file.isFile || digest(file.inputStream())!=expected) flag(path,"local change or type mismatch")
                        continue
                    }
                    if(file.extension !in setOf("kt","java","xml","js","py","md") || entry.size !in 1L..4194304L ||
                        !safeText(root,path,z.getInputStream(entry).bufferedReader().use { it.readText() })) {
                        flag(path,"manual review required")
                        continue
                    }
                    file.parentFile?.mkdirs()
                    require(file.canonicalFile==file.absoluteFile)
                    val tmp=File.createTempFile(".restore-", ".tmp", file.parentFile)
                    try {
                        z.getInputStream(entry).use { src -> tmp.outputStream().use { src.copyTo(it) } }
                        check(digest(tmp.inputStream())==expected)
                        Files.createLink(file.toPath(),tmp.toPath())
                        try { check(digest(file.inputStream())==expected) }
                        catch(e:Exception) {
                            if(Files.isSameFile(file.toPath(),tmp.toPath())) file.delete()
                            throw e
                        }
                        restored++
                        if (fixed.size < 8) fixed.add(path.take(160))
                    } finally { tmp.delete() }
                } catch (_: java.io.IOException) {
                    flag(path,"file access or restore failed")
                } catch (_: UnsupportedOperationException) {
                    flag(path,"filesystem operation unavailable")
                } catch (_: SecurityException) {
                    flag(path,"access denied")
                } catch (_: IllegalStateException) {
                    flag(path,"verification failed")
                }
            }
        }
        baseline = pins.toMap()
        summary="Source audit checked $checked files, restored $restored missing files, and left $review for review. " +
            (if (fixed.isEmpty()) "" else "Verified restores include ${fixed.joinToString()}. ") +
            (if (issues.isEmpty()) "" else "Review findings include ${issues.joinToString()}. ")
    }
}
