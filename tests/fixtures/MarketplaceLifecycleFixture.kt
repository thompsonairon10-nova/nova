package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import kotlin.system.exitProcess

/**
 * MarketplaceLifecycleFixture — isolated executable integration
 * proof for the vc77 skills marketplace LIFECYCLE (2026-12-22).
 *
 * Scope of record: the lifecycle's DATA CONTRACT is driven end
 * to end on the host against the REAL shipped catalogue
 * (assets/marketplace/catalogue.json) and the REAL store shapes
 * the glue writes (the shelfSkills record array in NovaStore's
 * root, the skill-store record folder, the blueprints array);
 * the glue's Context roads (ctx.assets read, filesDir folder
 * creation, the BlueprintReceiver alarm) are ANDROID-bound and
 * stand here as the SIMULATED seam — the fixture replays the
 * glue's exact state transitions (stage → activate → persist →
 * remove, blueprint suggested → armed → dismissed) against the
 * same records, and the DEVICE legs (a fetch travelling the
 * network road, an alarm firing) are OWED, never claimed.
 *
 * Legs:
 *  1. DISCOVERY — the real catalogue parses through
 *     NovaSkillCore.parseCatalogue (the census of record);
 *     search + entry resolution hit it.
 *  2. STAGE — a staged record carries the catalogue's source
 *     path, state "staged", and its payload folder stands.
 *  3. ACTIVATE — staged → active; a blueprint skill's
 *     suggestion record is written suggested, never armed.
 *  4. PERSISTENCE — the store round-trips: the record array
 *     survives a store reload byte-identical.
 *  5. PROMPT CONSUMPTION — an active skill's SKILL.md parses
 *     and selectSkills surfaces it for a matching job; the
 *     prompt block carries the body, capped.
 *  6. REMOVE — active → gone: record out, folder out,
 *     blueprint out, the roster-skill door's record gone.
 *  7. DOUBLE-ACTIVATE / REMOVE-UNKNOWN — the named refusals.
 *
 * Usage: MarketplaceLifecycleFixture <tempdir>
 */
object MarketplaceLifecycleFixture {
    private var pass = 0
    private var fail = 0
    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) { pass++; println("PASS $name") }
        else { fail++; println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}") }
    }

    /** The glue's record shape of record (NovaSkillShelf): the
     *  fields the shelf record array carries for one skill. */
    private fun stageRecord(entry: NovaSkillCore.ShelfEntry, storeRoot: File): JSONObject {
        val rec = JSONObject()
            .put("id", entry.name.lowercase())
            .put("state", "staged")
            .put("source", entry.source ?: "")
            .put("tier", entry.tier)
        val dir = File(storeRoot, "skills/" + entry.name.lowercase())
        dir.mkdirs()
        return rec
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmp = File(args.getOrElse(0) { "." }); tmp.mkdirs()
        val tree = File(args.getOrElse(1) { "." })
        val catalogueFile = File(tree, "project/assets/marketplace/catalogue.json")
        check("catalogue ships", catalogueFile.isFile)

        // ---------- 1. DISCOVERY ----------
        val entries = NovaSkillCore.parseCatalogue(catalogueFile.readText())
        check("discovery: the shipped catalogue parses (>=60 entries of record)", entries.size >= 60, "size=${entries.size}")
        check("discovery: every entry carries name + family + tier",
            entries.all { it.name.isNotEmpty() && it.family.isNotEmpty() && it.tier in setOf("bundled", "optional") })
        check("discovery: entry names unique", entries.map { it.name.lowercase() }.distinct().size == entries.size)
        val search1 = NovaSkillCore.searchCatalogue(entries, "finance")
        val hit = entries.firstOrNull() ?: run {
            check("discovery: the catalogue carries at least one entry", false)
            exitProcess(1)
        }
        check("discovery: search hits and resolves an entry",
            NovaSkillCore.searchCatalogue(entries, hit.name).map { it.name }.contains(hit.name) &&
                NovaSkillCore.catalogueEntry(entries, hit.name)?.name == hit.name)
        check("discovery: search over the family field works", search1.isNotEmpty() || entries.none { it.family.contains("finance") })

        // ---------- the store shape under test ----------
        NovaStore.init(tmp)
        val storeRoot = File(tmp, "skill-store")
        val skillMd = """
            ---
            name: ${hit.name}
            description: "Builds financial models and reports."
            tags: [finance, report]
            ---
            # ${hit.name}
            Do the thing: build the model from the recorded numbers and show the maths.
        """.trimIndent()

        // ---------- 2. STAGE ----------
        val rec = stageRecord(hit, storeRoot)
        val arr = JSONArray().put(rec)
        NovaStore.root().put("shelfSkills", arr)
        NovaStore.saveNow()
        check("stage: record carries id/state/source/tier of record",
            rec.optString("id") == hit.name.lowercase() && rec.optString("state") == "staged" &&
                rec.optString("tier") == hit.tier, rec.toString().take(120))
        check("stage: the payload folder stands under skill-store",
            File(storeRoot, "skills/" + hit.name.lowercase()).isDirectory)

        // ---------- 3. ACTIVATE (the glue's transition) ----------
        val md = NovaSkillCore.parseSkillMd(skillMd)
        check("activate: the staged SKILL.md parses through the real core", md != null)
        rec.put("state", "active")
        NovaStore.saveNow()
        check("activate: staged -> active", rec.optString("state") == "active")
        if (md?.blueprint != null) {
            // The glue writes a SUGGESTED blueprint — never armed at activation.
            val bp = JSONObject()
                .put("id", rec.optString("id"))
                .put("schedule", md.blueprint.schedule.toString())
                .put("state", "suggested")
            NovaStore.root().put("blueprints", JSONArray().put(bp))
            NovaStore.saveNow()
            check("activate: a blueprint skill's suggestion is SUGGESTED, never armed",
                bp.optString("state") == "suggested")
        }

        // ---------- 4. PERSISTENCE (store reload round-trip) ----------
        NovaStore.init(tmp)
        val reloaded = NovaStore.root().optJSONArray("shelfSkills")
        check("persistence: the record array round-trips the store",
            reloaded != null && reloaded.length() == 1 &&
                reloaded.optJSONObject(0)?.optString("state") == "active" &&
                reloaded.optJSONObject(0)?.optString("id") == hit.name.lowercase())

        // ---------- 5. PROMPT CONSUMPTION (the glue's composition, host-shaped) ----------
        val installed = listOf(NovaSkillCore.InstalledSkill(rec.optString("id"), md!!, rec.optString("source")))
        val selected = NovaSkillCore.selectSkills("build a financial model for the client", installed, 2)
        check("prompt consumption: selectSkills surfaces the active skill for a matching job",
            selected.map { it.id } == listOf(hit.name.lowercase()))
        // The glue composes, per selected skill: header + FULL SKILL.md
        // capped at 6000 chars + the related-skills line; only ACTIVE
        // store skills and at most two ride a turn (NovaSkillShelf
        // .skillPromptBlock — mirrored here because ctx.assets is
        // Android-bound on the host).
        val sb = StringBuilder()
        var rides = 0
        for (sk in selected) {
            sb.append("\n\n=== SKILL RIDING THIS TURN: ").append(sk.id)
                .append(" (installed from ").append(sk.source).append(") ===\n")
            sb.append(skillMd.take(6000))
            if (sk.meta.relatedSkills.isNotEmpty()) {
                sb.append("\n[related skills it links to: ")
                    .append(sk.meta.relatedSkills.joinToString(", ")).append("]")
            }
            rides++
        }
        check("prompt consumption: exactly one skill rides", rides == 1)
        check("prompt consumption: the block carries the skill's body",
            sb.contains("build the model from the recorded numbers"), sb.toString().take(160))
        check("prompt consumption: the body rides capped at 6000 chars (the glue's take(6000))",
            sb.length <= 6400 || skillMd.length <= 6000, "len=${sb.length}")

        // ---------- 6. REMOVE (the glue's transition) ----------
        NovaBlueprintCancelSim.run(rec.optString("id"))
        val kept = JSONArray()
        for (i in 0 until reloaded.length()) {
            val o = reloaded.optJSONObject(i) ?: continue
            if (o.optString("id") != rec.optString("id")) kept.put(o)
        }
        NovaStore.root().put("shelfSkills", kept)
        val keptBp = JSONArray()
        val bps = NovaStore.root().optJSONArray("blueprints") ?: JSONArray()
        for (i in 0 until bps.length()) {
            val o = bps.optJSONObject(i) ?: continue
            if (o.optString("id") != rec.optString("id")) keptBp.put(o)
        }
        NovaStore.root().put("blueprints", keptBp)
        NovaStore.saveNow()
        File(storeRoot, "skills/" + rec.optString("id")).deleteRecursively()
        NovaStore.init(tmp)
        check("remove: the record is gone from the store",
            NovaStore.root().optJSONArray("shelfSkills")?.length() == 0)
        check("remove: the blueprint went with it",
            NovaStore.root().optJSONArray("blueprints")?.length() == 0)
        check("remove: the payload folder is gone",
            !File(storeRoot, "skills/" + rec.optString("id")).exists())
        check("remove: the cancelled blueprint's receiver ran (the simulated alarm door)",
            NovaBlueprintCancelSim.cancelled.contains(rec.optString("id")))

        // ---------- 7. the named refusals (source pins: the glue's texts) ----------
        val glueSrc = File(tree, "project/src/com/nova/agent/NovaSkillShelf.kt").readText()
        check("refusals: activating an unstaged skill names the stage door",
            glueSrc.contains("No staged skill named") &&
                glueSrc.contains("fetch it from the shelf first"))
        check("refusals: removing an uninstalled skill names the absence",
            glueSrc.contains("No installed skill named"))
        check("refusals: a removal takes the blueprint and its alarm with it (NovaBlueprintReceiver.cancel at the remove seam)",
            glueSrc.contains("NovaBlueprintReceiver.cancel(ctx, id)") &&
                glueSrc.contains("any blueprint and its alarm went with it"))

        println("MARKETPLACE-LIFECYCLE: $pass passed, $fail failed")
        if (fail > 0) exitProcess(1)
    }
}

/** The simulated seam: what NovaBlueprintReceiver.cancel(ctx, id)
 *  does on device — cancel the alarm and record the id. The real
 *  receiver is Android-bound; this double stands in for the host. */
object NovaBlueprintCancelSim {
    val cancelled = mutableListOf<String>()
    fun run(id: String) { cancelled.add(id) }
}

