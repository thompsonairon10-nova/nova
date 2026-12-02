// LinuxRepairFixture — vc207 (the Linux repair): her
// packaging tools keep their executable bits.
//   Defect: the payload zip stores exec bits, extraction
//     applies no mode bits, and the extraction chmod
//     repair covered only bin + libexec — a re-extraction
//     left the opt/ + lib/jvm tools bitless, packaging
//     died with a bare "Permission denied", and the READY
//     probe (bin-only) still read READY.
//   Leg 1 (source): the extraction chmod block now calls
//     chmodTree over opt and lib/jvm beside bin/libexec.
//   Leg 2 (behaviour): NovaSelfHeal's pure seam enumerates
//     exactly the 44 stored-exec tool files (the census,
//     verified against the shipped payload zip below),
//     and restoreExecBits restores a stripped file in
//     place; the device leg journals each restore at
//     stage "linux-exec-bits" (source).
//   Leg 3 (behaviour): the REAL PROBE_SCRIPT, run under
//     bash with a stub aapt2, exits 0 when the tool is
//     whole and fails (126) when it is stripped.
// Run: LinuxRepairFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

/** The 44 stored-exec files of the two uncovered trees,
 *  prefix-relative (the freeze census of record). */
private val CENSUS: List<String> = listOf(
    "opt/android/apk-build.sh",
    "opt/android/bin/aapt",
    "opt/android/bin/aapt2",
    "opt/android/bin/adb",
    "opt/android/bin/aidl",
    "opt/android/bin/dexdump",
    "opt/android/bin/fastboot",
    "opt/android/bin/split-select",
    "opt/android/bin/zipalign",
    "opt/android/kotlin/bin/kapt",
    "opt/android/kotlin/bin/kotlin",
    "opt/android/kotlin/bin/kotlinc",
    "opt/android/kotlin/bin/kotlinc-js",
    "opt/android/kotlin/bin/kotlinc-jvm",
    "lib/jvm/java-17-openjdk/bin/jar",
    "lib/jvm/java-17-openjdk/bin/jarsigner",
    "lib/jvm/java-17-openjdk/bin/java",
    "lib/jvm/java-17-openjdk/bin/javac",
    "lib/jvm/java-17-openjdk/bin/javadoc",
    "lib/jvm/java-17-openjdk/bin/javap",
    "lib/jvm/java-17-openjdk/bin/jcmd",
    "lib/jvm/java-17-openjdk/bin/jconsole",
    "lib/jvm/java-17-openjdk/bin/jdb",
    "lib/jvm/java-17-openjdk/bin/jdeprscan",
    "lib/jvm/java-17-openjdk/bin/jdeps",
    "lib/jvm/java-17-openjdk/bin/jfr",
    "lib/jvm/java-17-openjdk/bin/jhsdb",
    "lib/jvm/java-17-openjdk/bin/jimage",
    "lib/jvm/java-17-openjdk/bin/jinfo",
    "lib/jvm/java-17-openjdk/bin/jlink",
    "lib/jvm/java-17-openjdk/bin/jmap",
    "lib/jvm/java-17-openjdk/bin/jmod",
    "lib/jvm/java-17-openjdk/bin/jpackage",
    "lib/jvm/java-17-openjdk/bin/jps",
    "lib/jvm/java-17-openjdk/bin/jrunscript",
    "lib/jvm/java-17-openjdk/bin/jshell",
    "lib/jvm/java-17-openjdk/bin/jstack",
    "lib/jvm/java-17-openjdk/bin/jstat",
    "lib/jvm/java-17-openjdk/bin/jstatd",
    "lib/jvm/java-17-openjdk/bin/keytool",
    "lib/jvm/java-17-openjdk/bin/rmiregistry",
    "lib/jvm/java-17-openjdk/bin/serialver",
    "lib/jvm/java-17-openjdk/lib/jexec",
    "lib/jvm/java-17-openjdk/lib/jspawnhelper"
)

object LinuxRepairFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        println("== the census against the shipped payload ==")
        // The payload's stored modes live in the zip central
        // directory's external attributes (JDK 17's ZipEntry
        // does not expose them) — walk the directory records.
        val storedExec = sortedSetOf<String>()
        val zipBytes = File(root, "project/assets/linux-payload.zip").readBytes()
        fun u16(off: Int): Int =
            (zipBytes[off].toInt() and 0xFF) or ((zipBytes[off + 1].toInt() and 0xFF) shl 8)
        fun u32(off: Int): Long =
            (u16(off).toLong() and 0xFFFF) or ((u16(off + 2).toLong() and 0xFFFF) shl 16)
        var eocd = zipBytes.size - 22
        while (eocd >= 0 && !(zipBytes[eocd] == 0x50.toByte() && zipBytes[eocd + 1] == 0x4B.toByte() &&
                zipBytes[eocd + 2] == 0x05.toByte() && zipBytes[eocd + 3] == 0x06.toByte())
        ) eocd--
        ok(eocd >= 0, "the payload zip's end-of-directory record is readable")
        var rec = u32(eocd + 16).toInt()
        while (rec + 46 <= zipBytes.size &&
            zipBytes[rec] == 0x50.toByte() && zipBytes[rec + 1] == 0x4B.toByte() &&
            zipBytes[rec + 2] == 0x01.toByte() && zipBytes[rec + 3] == 0x02.toByte()
        ) {
            val nameLen = u16(rec + 28)
            val extraLen = u16(rec + 30)
            val commentLen = u16(rec + 32)
            val extAttrs = u32(rec + 38)
            val name = String(zipBytes, rec + 46, nameLen, Charsets.UTF_8).removePrefix("usr/")
            if (name.startsWith("opt/") || name.startsWith("lib/jvm/")) {
                val mode = ((extAttrs shr 16) and 0xFFFF).toInt()
                if (mode and 0b001001001 != 0) storedExec.add(name)
            }
            rec += 46 + nameLen + extraLen + commentLen
        }
        ok(storedExec.size == 44, "the payload stores exec bits on exactly 44 files under opt/ + lib/jvm/ (found ${storedExec.size})")
        ok(storedExec == CENSUS.toSortedSet(), "the census of record is exactly the payload's stored-exec set")

        println("== leg 1: the extraction repair (source) ==")
        val linux = src("NovaLinux.kt")
        val blockStart = linux.indexOf("// 3. Executable bits")
        val blockEnd = linux.indexOf("// 4. The marker lands last")
        val block = if (blockStart >= 0 && blockEnd > blockStart) linux.substring(blockStart, blockEnd) else ""
        ok(block.contains("chmodTree(File(prefixDir(ctx), \"bin\"))"), "extraction still repairs bin")
        ok(block.contains("chmodTree(File(prefixDir(ctx), \"libexec\"))"), "extraction still repairs libexec")
        ok(block.contains("chmodTree(File(prefixDir(ctx), \"opt\"))"), "extraction now repairs the opt tree (vc207)")
        ok(block.contains("chmodTree(File(prefixDir(ctx), \"lib/jvm\"))"), "extraction now repairs the lib/jvm tree (vc207)")

        println("== leg 2: the heal seam over a stripped tree (behaviour) ==")
        val prefix = File(dir, "prefix")
        for (rel in CENSUS) {
            val f = File(prefix, rel)
            f.parentFile?.mkdirs()
            f.writeText("#!/bin/sh\ntrue\n")
            f.setExecutable(true, false)
        }
        // A .bat twin rides the kotlin bin — never a tool file.
        File(prefix, "opt/android/kotlin/bin/kapt.bat").writeText("@echo off\n")
        ok(NovaSelfHeal.linuxExecBitFaults(prefix).isEmpty(), "a whole tree reads no faults")
        for (rel in CENSUS) File(prefix, rel).setExecutable(false, false)
        val faults = NovaSelfHeal.linuxExecBitFaults(prefix)
        ok(faults.size == 44, "a fully stripped tree faults on all 44 census files (found ${faults.size})")
        ok(faults.map { it.relativeTo(prefix).path }.toSet() == CENSUS.toSet(), "the fault set is exactly the census set — the .bat twin is not a tool")
        val restored = NovaSelfHeal.restoreExecBits(faults)
        ok(restored.size == 44, "restoreExecBits restores all 44 in place (restored ${restored.size})")
        ok(CENSUS.all { File(prefix, it).canExecute() }, "every census file is executable after the restore")
        ok(NovaSelfHeal.linuxExecBitFaults(prefix).isEmpty(), "the restored tree reads no faults")
        val aapt2 = File(prefix, "opt/android/bin/aapt2")
        aapt2.setExecutable(false, false)
        val one = NovaSelfHeal.linuxExecBitFaults(prefix)
        ok(one.size == 1 && one[0].name == "aapt2", "one stripped tool faults alone, named")
        NovaSelfHeal.restoreExecBits(one)
        ok(aapt2.canExecute(), "the one stripped tool is restored")

        println("== leg 2: the device leg is wired + witnessed (source) ==")
        val heal = src("NovaSelfHeal.kt")
        ok(heal.contains("fun checkLinuxExecBits(ctx: Context)"), "the device leg stands in NovaSelfHeal")
        ok(heal.contains("appCtx?.let { checkLinuxExecBits(it) }"), "runDeviceChecks calls the leg")
        ok(heal.contains("\"linux-exec-bits\""), "restores are journalled at stage 'linux-exec-bits'")

        println("== leg 3: the honest probe (behaviour, real shell) ==")
        val probe = NovaLinuxCore.PROBE_SCRIPT
        ok(probe.startsWith("echo nova-probe && python3 --version"), "the probe keeps its echo + python legs")
        ok(probe.contains("APK_TOOLS_HOME/bin/aapt2"), "the probe now exercises an opt/android tool (aapt2)")
        val toolsHome = File(dir, "tools")
        val stub = File(toolsHome, "bin/aapt2")
        stub.parentFile?.mkdirs()
        stub.writeText("#!/bin/sh\necho \"Android Asset Packaging Tool (aapt) 2.19\"\n")
        stub.setExecutable(true, false)
        fun runProbe(): Int {
            val pb = ProcessBuilder("bash", "-c", probe)
            pb.environment()["APK_TOOLS_HOME"] = toolsHome.absolutePath
            pb.redirectErrorStream(true)
            val p = pb.start()
            p.inputStream.readBytes()
            return p.waitFor()
        }
        ok(runProbe() == 0, "the probe PASSES when the opt/ tool is whole")
        stub.setExecutable(false, false)
        ok(runProbe() != 0, "the probe FAILS when the opt/ tool is stripped (no more READY-while-broken)")
        stub.setExecutable(true, false)
        ok(runProbe() == 0, "the probe passes again once the tool is restored")

        println("LinuxRepairFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
