package com.nova.agent

import java.io.File
import java.nio.file.Files

internal object NovaRuntimeRecovery {
    private fun matches(file: File, hash: String) = file.isFile &&
        file.absoluteFile == file.canonicalFile && NovaSourceRepair.digest(file.inputStream()) == hash

    // Keep one current snapshot inside the skill directory so Forget moves it too.
    @Synchronized fun check(root: File, file: File, hash: String) {
        if (!hash.matches(Regex("[0-9a-f]{64}")) || file.name != "SKILL.md") return
        val dir = file.parentFile ?: return
        if (!dir.isDirectory || dir.absoluteFile != dir.canonicalFile ||
            !dir.toPath().startsWith(root.canonicalFile.toPath()) || dir == root) return
        val backup = File(dir,".verified-skill")
        if (Files.isSymbolicLink(backup.toPath()) || Files.isSymbolicLink(file.toPath())) return
        val restoring = !file.exists()
        if (!restoring && matches(backup,hash)) return
        val src = if (restoring) backup else file
        if (!matches(src,hash) || src.length() > 4194304L) return
        if (!NovaSourceRepair.safeText(root,file.relativeTo(root).invariantSeparatorsPath,src.readText())) return
        val tmp = File.createTempFile(".skill-", ".tmp", dir)
        try {
            src.copyTo(tmp,overwrite=true)
            require(matches(tmp,hash))
            if (restoring) {
                Files.createLink(file.toPath(),tmp.toPath())
                try { require(matches(file,hash)) } catch(e:Exception) {
                    if (Files.isSameFile(file.toPath(),tmp.toPath())) file.delete()
                    throw e
                }
            } else {
                Files.move(tmp.toPath(),backup.toPath(),java.nio.file.StandardCopyOption.ATOMIC_MOVE)
            }
        } finally { tmp.delete() }
    }

    fun verifyInputs(lib:File,work:File,files:List<String>,edits:Set<String>):Boolean = runCatching {
        files.isNotEmpty() && edits.isNotEmpty() && files.containsAll(edits) && files.all { path ->
            val base = if(path in edits) work else lib
            val original = File(base,path)
            val staged = File(File(work,"src"),path)
            path.split('/').none { it in listOf("",".","..") } &&
                original.canonicalFile == original.absoluteFile && original.isFile &&
                matches(staged,NovaSourceRepair.digest(original.inputStream()))
        }
    }.getOrDefault(false)
}
