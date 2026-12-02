package com.nova.agent

import java.io.File
import java.util.zip.ZipFile

// Vc148DexClosureFixture — the referenced-vs-defined class-closure
// gate over the BAKED dex, added at build 56's freeze by the
// launch-defect order (investigation: ~/workspace/nova-launch-defect/
// INVESTIGATION.md). Builds 54+55 flash-closed on launch because
// build 54 vendored RecyclerView 1.3.2 WITHOUT its transitive
// dependency androidx.customview:customview-poolingcontainer:1.0.0:
// the baked dex carried 3 method references to PoolingContainer and
// defined zero poolingcontainer classes, so the first RecyclerView
// construction (renderChat -> ensureChatRecycler) threw
// NoClassDefFoundError before the first frame. D8 dexes dangling
// references silently and no gate ever compared references against
// definitions — this fixture is that comparison, permanently.
//
// REFERENCED (hard references only — the kinds ART resolves when
// code runs or a class loads): the owner type of every method_id
// and field_id, the type of every field_id, the superclass and
// interfaces of every class_def. DEFINED: the class_defs. Scope:
// androidx.* descriptors (the vendored-library surface; framework
// types are android.*/java.* and resolve from the bootclasspath).
// String/signature-only mentions (annotations, generic signatures)
// are NOT references — androidx.annotation, for example, is a
// compile-time-only artifact and is never loaded as code.
//
// BASELINE — six pre-existing undefined references, named, measured
// on build 53's shipped file (Nova-v15.5.53-baked.apk) as well as
// on 54/55/56-bake-1: they entered with earlier vendoring lanes,
// are NOT on the launch path (build 53 launched and ran on the
// owner's phone with exactly this set), and are recorded here as
// named debt for a follow-up vendoring-completeness pass — NOT as
// a wildcard: any undefined androidx reference BEYOND this named
// set fails the gate, and PoolingContainer is not in it, so the
// 54-class defect fails mechanically (proven at this freeze: run
// against 56's first bake, this fixture fails on exactly
// PoolingContainer; run against the re-baked file, it passes).
object Vc148DexClosureFixture {
    private var checks = 0
    private var failures = 0

    private val BASELINE = linkedMapOf(
        "Landroidx/core/viewtree/ViewTree;" to
            "pre-existing since before build 54 (undefined on 53's shipped file, which launched on device); method-owner references from the lifecycle/activity ViewTree owners; not on the launch path",
        "Landroidx/interpolator/view/animation/FastOutLinearInInterpolator;" to
            "pre-existing since before build 54 (undefined on 53's shipped file); androidx.interpolator never vendored; not on the launch path",
        "Landroidx/tracing/Trace;" to
            "pre-existing since before build 54 (undefined on 53's shipped file); androidx.tracing never vendored; not on the launch path",
        "Landroidx/versionedparcelable/CustomVersionedParcelable;" to
            "pre-existing since before build 54 (undefined on 53's shipped file); androidx.versionedparcelable never vendored; not on the launch path",
        "Landroidx/versionedparcelable/VersionedParcel;" to
            "pre-existing since before build 54 (undefined on 53's shipped file); androidx.versionedparcelable never vendored; not on the launch path",
        "Landroidx/versionedparcelable/VersionedParcelable;" to
            "pre-existing since before build 54 (undefined on 53's shipped file); androidx.versionedparcelable never vendored; not on the launch path",
    )

    private fun check(name: String, ok: Boolean, detail: String = "") {
        checks++
        if (ok) println("PASS $name")
        else {
            failures++
            println("FAIL $name${if (detail.isNotEmpty()) " — $detail" else ""}")
        }
    }

    private fun u32(b: ByteArray, off: Int): Int =
        (b[off].toInt() and 0xFF) or ((b[off + 1].toInt() and 0xFF) shl 8) or
            ((b[off + 2].toInt() and 0xFF) shl 16) or ((b[off + 3].toInt() and 0xFF) shl 24)

    private fun u16(b: ByteArray, off: Int): Int =
        (b[off].toInt() and 0xFF) or ((b[off + 1].toInt() and 0xFF) shl 8)

    private fun readString(b: ByteArray, stringIdsOff: Int, idx: Int): String {
        var p = u32(b, stringIdsOff + idx * 4)
        // skip the uleb128 utf16 length
        while (b[p].toInt() and 0x80 != 0) p++
        p++
        val start = p
        while (b[p].toInt() != 0) p++
        return String(b, start, p - start, Charsets.ISO_8859_1)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val apk = File(args[0])
        val defined = HashSet<String>()
        val referenced = HashSet<String>()
        var dexCount = 0
        ZipFile(apk).use { zip ->
            val entries = zip.entries().toList()
                .filter { it.name.startsWith("classes") && it.name.endsWith(".dex") }
            dexCount = entries.size
            for (entry in entries) {
                val b = zip.getInputStream(entry).readBytes()
                val stringIdsOff = u32(b, 60)
                val typeCount = u32(b, 64)
                val typeIdsOff = u32(b, 68)
                val types = Array(typeCount) { readString(b, stringIdsOff, u32(b, typeIdsOff + it * 4)) }
                // field_ids: class_idx (u16 @0), type_idx (u16 @2)
                val fieldCount = u32(b, 80)
                val fieldOff = u32(b, 84)
                for (i in 0 until fieldCount) {
                    referenced.add(types[u16(b, fieldOff + i * 8)])
                    referenced.add(types[u16(b, fieldOff + i * 8 + 2)])
                }
                // method_ids: class_idx (u16 @0)
                val methodCount = u32(b, 88)
                val methodOff = u32(b, 92)
                for (i in 0 until methodCount) {
                    referenced.add(types[u16(b, methodOff + i * 8)])
                }
                // class_defs: class_idx @0, superclass_idx @8, interfaces_off @12
                val defCount = u32(b, 96)
                val defOff = u32(b, 100)
                for (i in 0 until defCount) {
                    val base = defOff + i * 32
                    defined.add(types[u32(b, base)])
                    val sup = u32(b, base + 8)
                    if (sup != -1) referenced.add(types[sup])
                    val interfacesOff = u32(b, base + 12)
                    if (interfacesOff != 0) {
                        val n = u32(b, interfacesOff)
                        for (j in 0 until n) referenced.add(types[u16(b, interfacesOff + 4 + j * 2)])
                    }
                }
            }
        }
        check("dex closure: the baked file carries dex entries", dexCount >= 1, "found $dexCount")
        check("dex closure: definition census is real (>10,000 classes defined)", defined.size > 10_000, "defined=${defined.size}")
        check("dex closure: RecyclerView is defined (the vendored set is present)",
            defined.contains("Landroidx/recyclerview/widget/RecyclerView;"))
        check("dex closure: PoolingContainer is DEFINED (the build-54 launch defect, by name)",
            defined.contains("Landroidx/customview/poolingcontainer/PoolingContainer;"))
        val poolingRefs = referenced.filter { it.startsWith("Landroidx/customview/poolingcontainer/") }
        check("dex closure: every poolingcontainer type referenced is defined",
            poolingRefs.all { defined.contains(it) }, "referenced=$poolingRefs")
        val undefined = referenced.filter {
            it.startsWith("Landroidx/") && !defined.contains(it)
        }.sorted()
        for ((cls, reason) in BASELINE) {
            when {
                defined.contains(cls) ->
                    println("NOTE baseline entry now DEFINED (debt retired): $cls")
                undefined.contains(cls) ->
                    println("NOTE baseline (named, pre-existing): $cls — $reason")
                else ->
                    println("NOTE baseline entry no longer referenced: $cls")
            }
        }
        val beyond = undefined.filter { !BASELINE.containsKey(it) }
        for (cls in beyond) {
            check("dex closure: referenced androidx type is defined: $cls", false,
                "referenced by code/hierarchy in the baked dex but defined nowhere — the NoClassDefFoundError class of fault")
        }
        check("dex closure: no undefined androidx reference beyond the named baseline",
            beyond.isEmpty(), "beyond-baseline=${beyond.size}, undefined-total=${undefined.size}")
        println("VC148-DEX-CLOSURE: defined=${defined.size} referenced=${referenced.size} undefined-androidx=${undefined.size} baseline=${BASELINE.size} beyond-baseline=${beyond.size}")
        if (failures > 0) {
            println("Vc148DexClosureFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc148DexClosureFixture: ALL PASS ($checks checks)")
    }
}
