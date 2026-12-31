package com.nova.agent
import java.io.File
import java.nio.file.Files

fun main(){
    val root = Files.createTempDirectory("runtime-check").toFile().canonicalFile
    try {
        val dir = File(root,"learned").apply { mkdir() }
        val file = File(dir,"SKILL.md").apply { writeText("known good") }
        val hash = NovaSourceRepair.digest(file.inputStream())
        fun probe() = NovaRuntimeRecovery.check(root,file,hash)
        probe()
        file.delete()
        probe()
        check(file.readText()=="known good")
        file.writeText("edited")
        probe()
        check(file.readText()=="edited")
        file.delete()
        File(dir,".verified-skill").writeText("wrong")
        probe()
        check(!file.exists())
        val lib = File(root,"lib").apply { mkdir() }
        val work = File(root,"work").apply { mkdir() }
        val stage = File(work,"src").apply { mkdir() }
        File(lib,"Base.kt").writeText("base")
        File(work,"Edit.kt").writeText("updated")
        File(stage,"Base.kt").writeText("base")
        File(stage,"Edit.kt").writeText("updated")
        val paths=listOf("Base.kt","Edit.kt")
        fun verify(files:List<String>) = NovaRuntimeRecovery.verifyInputs(lib,work,files,setOf("Edit.kt"))
        check(verify(paths))
        check(!verify(paths.take(1)))
        File(stage,"Base.kt").writeText("altered")
        check(!verify(paths))
        check(!verify(listOf("Edit.kt","../Edit.kt")))
        println("Skill recovery and compile input checks passed")
    } finally {root.deleteRecursively()}
}
