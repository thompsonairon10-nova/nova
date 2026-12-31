package com.nova.agent
import java.io.File
import java.nio.file.Files
import java.util.zip.*
fun main(){
 val dir=Files.createTempDirectory("nova-check").toFile().canonicalFile
 try {
 val root=File(dir,"source").apply {mkdir()}
 val zip=File(dir,"archive.zip")
 ZipOutputStream(zip.outputStream()).use { z ->
    for(name in listOf("com/nova/agent/LiveInputMeter.kt","engine/Test.kt","NovaLink.kt","settings.xml","skills/help.md")){
        z.putNextEntry(ZipEntry("source/"+name))
        z.write((if(name=="settings.xml") "ElevenLabs" else "original").toByteArray())
        z.closeEntry()
    }
 }
 val pin=NovaSourceRepair.digest(zip.inputStream())
 check(runCatching{NovaSourceRepair.audit(root,zip,"bad")}.isFailure)
 check(root.listFiles()!!.isEmpty())
 File(root,"engine").mkdir()
 File(root,"engine/Test.kt").writeText("edited")
 Files.createSymbolicLink(File(root,"skills").toPath(),dir.toPath())
 NovaSourceRepair.audit(root,zip,pin)
 check(File(root,"com/nova/agent/LiveInputMeter.kt").readText()=="original")
 check(File(root,"engine/Test.kt").readText()=="edited")
 check(!File(root,"NovaLink.kt").exists() && !File(root,"settings.xml").exists())
 check(!File(dir,"help.md").exists())
 check(!NovaSourceRepair.allowed(root,"engine/Test.kt","plain"))
 check(NovaSourceRepair.allowed(root,"com/nova/agent/LiveInputMeter.kt","updated"))
 for(word in listOf("adb","pairing","MCP","NovaLink","Tailscale","signing","api_key","ElevenLabs","keystore"))
    check(!NovaSourceRepair.allowed(root,"com/nova/agent/LiveInputMeter.kt",word))
 check(!NovaSourceRepair.allowed(root,"../unsafe.kt",""))
 NovaSourceRepair.audit(root,zip,pin)
 check("restored 0" in NovaSourceRepair.summary)
 check("engine/Test.kt" in NovaSourceRepair.summary)
 check("unsafe link" in NovaSourceRepair.summary)
 check("NovaLink" !in NovaSourceRepair.summary)
 check("Verified restores" !in NovaSourceRepair.summary)
 File(root,"com/nova/agent/LiveInputMeter.kt").delete()
 File(root,"com").deleteRecursively()
 File(root,"com").writeText("preserve me")
 File(root,"engine/Test.kt").delete()
 NovaSourceRepair.audit(root,zip,pin)
 check(File(root,"com").readText()=="preserve me")
 check(File(root,"engine/Test.kt").readText()=="original")
 check("com/nova/agent/LiveInputMeter.kt (file access" in NovaSourceRepair.summary)
 check("Verified restores include engine/Test.kt" in NovaSourceRepair.summary)
 File(root,"com").deleteRecursively()
 NovaSourceRepair.audit(root,zip,pin)
 val work=File(dir,"work").apply {mkdir()}
 val output=File(dir,"candidate.zip")
 File(work,"extra.txt").writeText("unreviewed")
 val edit=File(work,"com/nova/agent/LiveInputMeter.kt")
 requireNotNull(edit.parentFile).mkdirs()
 edit.writeText("updated")
 val edits=listOf("com/nova/agent/LiveInputMeter.kt" to NovaSourceRepair.digest(edit.inputStream()))
 check(NovaSourceRepair.packageChanges(root,work,output,edits))
 ZipFile(output).use { check(it.size()==1 && it.getEntry("com/nova/agent/LiveInputMeter.kt")!=null) }
 val prior=output.readBytes()
 check(!NovaSourceRepair.packageChanges(root,work,output,edits+edits))
 edit.writeText("later edit")
 check(!NovaSourceRepair.packageChanges(root,work,output,edits))
 edit.writeText("ElevenLabs")
 check(!NovaSourceRepair.packageChanges(root,work,output,listOf("com/nova/agent/LiveInputMeter.kt" to NovaSourceRepair.digest(edit.inputStream()))))
 check(prior.contentEquals(output.readBytes()))
 println("Source repair and package checks passed")
 } finally {File(dir,"source/skills").delete();dir.deleteRecursively()}
}
