package com.nova.agent

import java.io.File
import java.io.RandomAccessFile
import java.util.zip.ZipFile
import kotlin.system.exitProcess

/**
 * vc96 Change F (owner-adopted 2026-11-19): the manifest
 * sets android:extractNativeLibs="false", so Android loads
 * her native libraries directly from the APK. That only
 * works when every shipped .so is STORED (uncompressed)
 * and its data starts on a page boundary — the shape
 * build.sh has always produced (zip -0 + zipalign -P 16).
 * This fixture proves the shape against the SHIPPED file:
 *
 *  - the source manifest carries the attribute, "false";
 *  - the APK ships exactly the three libraries of record
 *    (libconscrypt_jni.so — the web path; libnova_llama.so
 *    and liblitertlm_jni.so — the local-model paths);
 *
 * THIRD-EAR LANE RE-PIN, 2026-11-27: the shipped set grows
 * 3 → 5 by the lane's own change — the two new libraries
 * above are the built-in ear's engine (sherpa-onnx's JNI
 * bridge and the ONNX Runtime it needs). Parent sign-off
 * rides the freeze packet. Every other pin in this fixture
 * (STORED, 4096-aligned, extractNativeLibs=false) stands
 * exactly as it was.
 *
 * BUILD 93 VOICE-STRIP RE-PIN, 2026-11-27: the shipped set
 * re-pins 5 → 3 — libsherpa-onnx-jni.so and libonnxruntime.so
 * leave with the built-in ear, which the voice strip cuts
 * entire (build 93 / the voice strip is the authority for
 * this re-pin; freeze sign-off item, same form as the
 * third-ear re-pin above). The set is again the three of
 * record. Every other pin in this fixture (STORED,
 * 4096-aligned, extractNativeLibs=false) stands exactly
 * as it was.
 *  - every .so entry's compression method is STORED;
 *  - every .so entry's data offset is 4096-aligned,
 *    read from the local file headers themselves.
 *
 * An UnsatisfiedLinkError shape (a deflated or unaligned
 * .so under extractNativeLibs=false) turns this red; the
 * chartered fallback is to revert the attribute and record
 * why in the fence.
 *
 * Usage: Vc96NativeLibsFixture <tempdir> <treeRoot> <apk>
 */
object Vc96NativeLibsFixture {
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
        val tree = File(args[1])
        val apk = File(args[2])

        // ---------- the attribute ----------
        val manifest = File(tree, "project/AndroidManifest.xml").readText(Charsets.UTF_8)
        check(
            "F: the manifest sets android:extractNativeLibs=\"false\"",
            manifest.contains("android:extractNativeLibs=\"false\"")
        )
        check(
            "F: the old extractNativeLibs=\"true\" form is gone",
            !manifest.contains("android:extractNativeLibs=\"true\"")
        )

        // ---------- the shipped libraries ----------
        check("F: the APK under test exists", apk.isFile && apk.length() > 0)
        val expected = listOf(
            "lib/arm64-v8a/libconscrypt_jni.so",
            "lib/arm64-v8a/libnova_llama.so",
            "lib/arm64-v8a/liblitertlm_jni.so"
        )
        val zf = ZipFile(apk)
        val soEntries = zf.entries().toList().filter { it.name.endsWith(".so") }
        check(
            "F: the APK ships exactly the three libraries of record (conscrypt web path + both local-model paths; the built-in ear's sherpa-onnx JNI + ONNX Runtime left with it in build 93)",
            soEntries.map { it.name }.sorted() == expected.sorted()
        )
        check(
            "F: every shipped .so is STORED (uncompressed) — loadable in place under extractNativeLibs=false",
            soEntries.all { it.method == java.util.zip.ZipEntry.STORED }
        )
        zf.close()

        // ---------- page alignment from the local headers ----------
        // Walk the local file headers: signature PK\3\4,
        // 30-byte fixed part, then name + extra, then data.
        // A stored entry's data offset must sit on a 4096
        // boundary for the loader to mmap it from the APK.
        val raf = RandomAccessFile(apk, "r")
        val bytes = ByteArray(apk.length().toInt())
        raf.readFully(bytes)
        raf.close()
        fun u16(o: Int) = (bytes[o].toInt() and 0xFF) or ((bytes[o + 1].toInt() and 0xFF) shl 8)
        fun u32(o: Int) =
            (bytes[o].toLong() and 0xFF) or ((bytes[o + 1].toLong() and 0xFF) shl 8) or
                ((bytes[o + 2].toLong() and 0xFF) shl 16) or ((bytes[o + 3].toLong() and 0xFF) shl 24)
        var off = 0
        var aligned = 0
        var seen = 0
        while (off + 30 <= bytes.size &&
            bytes[off] == 0x50.toByte() && bytes[off + 1] == 0x4B.toByte() &&
            bytes[off + 2] == 3.toByte() && bytes[off + 3] == 4.toByte()
        ) {
            val method = u16(off + 8)
            val csize = u32(off + 18)
            val nlen = u16(off + 26)
            val elen = u16(off + 28)
            val name = String(bytes, off + 30, nlen, Charsets.UTF_8)
            val dataOff = off + 30 + nlen + elen
            if (name.endsWith(".so")) {
                seen++
                if (method == 0 && dataOff % 4096 == 0) aligned++
            }
            // STORED and DEFLATED both advance by compressed
            // size; a data descriptor (flag bit 3) would break
            // this walk, and build.sh never writes one.
            off = (dataOff + csize).toInt()
        }
        check(
            "F: every shipped .so's data offset is 4096-aligned in the APK (walked $seen, aligned $aligned)",
            seen == expected.size && aligned == expected.size
        )

        if (failures == 0) {
            println("VC96-NATIVELIBS: ALL PASS")
        } else {
            println("VC96-NATIVELIBS: $failures FAILURES")
            exitProcess(1)
        }
    }
}
