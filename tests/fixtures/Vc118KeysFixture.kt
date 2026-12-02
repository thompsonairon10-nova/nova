package com.nova.agent

import java.io.File

/**
 * Vc118KeysFixture — host proof for vc118-A / Nova v15.5.25,
 * Track K (baked keys core): the baked read path, the
 * persisted dead-key record, the no-key-entry source census
 * and the build gate (Track A §3/§4/§6 + fixture sketch
 * F1/F4/F7/F10).
 *
 * The baked manifest is driven through NovaBakedKeys'
 * fixture seam — [NovaBakedKeys.bakedOverrideForTests], the
 * test-visible hook named and pinned here: when set, keyFor
 * answers from the hook (slot -> value, null = not baked)
 * instead of the generated NovaBakedKeyData, which exists
 * only under build-out/ and is never on a host classpath.
 * Production code never assigns the hook (pinned in F7).
 * The manifest installed for F1/F4 is {openrouter} — the
 * Track A minimum bake: one OpenRouter value backing both
 * the "nova-router" and "openrouter" slots.
 *
 * The fixture key value below is a FIXTURE value, in tests
 * only — it is not a real key, and F10 pins that it (and any
 * key-shaped value) appears nowhere under project/src.
 *
 *  - F1 baked read path: vault empty -> plainKey(
 *    "nova-router") and plainKey("openrouter") return the
 *    baked fixture value; an unbaked provider (google)
 *    reads ""; a kept service slot (agentmail) is vault-only
 *    and unaffected; the baked value appears NOWHERE in
 *    settingsDefaults(), the loaded store JSON, or any
 *    settings field; storeKey("google") refuses;
 *    storedKey("google") reads "" with a legacy value
 *    planted under its old backing field, and the planted
 *    value itself is NOT wiped (vc94 rule); KEY_SLOTS is
 *    exactly the six kept slots. vc118-B correction,
 *    pre-freeze (charter part 5): KEY_SLOTS grows by exactly
 *    the five connector slots (github, plaid, spotify,
 *    dropbox, zoom) on NEW backing fields — eleven in all;
 *    the provider slots stay removed and fail closed.
 *  - F4 dead key: recordKeyFailure(401) -> keyDead true,
 *    keyUsable false, plainKey still returns the value
 *    (dead gates usability, not the read); 429 records
 *    nothing; a slot with no baked key records nothing;
 *    the persisted record carries status|epochMs and never
 *    the key value; clearKeyFailure restores usability;
 *    402 and 403 record too.
 *  - F7 source census (Track K's surfaces): the "/key"
 *    dispatch arm is absent from NovaChat.kt; provider arms
 *    are absent from NovaChatDoors.keySlotForArg while the
 *    kept arms stand; provider slots are absent from
 *    NovaVault.KEY_SLOTS source; "API keys & provider" is
 *    absent from project/src (stands at freeze with Track
 *    P's Settings rename landed).
 *  - F10 build gate: build.sh fails when
 *    NOVA_BAKED_KEY_OPENROUTER is absent (the FATAL line),
 *    generates NovaBakedKeyData under build-out/gen and
 *    adds it to the kotlinc inputs, scans project/src +
 *    project/assets for the injected values; the generated
 *    file is absent from the tree; NovaBakedKeys' API
 *    contract shape stands as specified.
 *
 * Usage: Vc118KeysFixture <tempdir> <treeRoot>
 */
object Vc118KeysFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    /** The fixture key value — tests only, never a real key. */
    private const val FIXTURE_KEY = "sk-or-fixture-vc118a-not-a-real-key"

    /** The {openrouter} minimum-bake manifest, through the seam. */
    private fun installMinimumBake() {
        NovaBakedKeys.bakedOverrideForTests = { slot ->
            when (slot) {
                "nova-router", "openrouter" -> FIXTURE_KEY
                else -> null
            }
        }
    }

    // ---------- F1: the baked read path ----------

    private fun f1BakedReadPath() {
        check(
            "vc118 F1: with the vault empty, plainKey(\"nova-router\") returns the baked fixture value (the router slot reads the build's OpenRouter key)",
            NovaVault.plainKey("nova-router") == FIXTURE_KEY,
            "got=${NovaVault.plainKey("nova-router")}"
        )
        check(
            "vc118 F1: plainKey(\"openrouter\") returns the same baked value (one key backs both slots, Track A §2.1)",
            NovaVault.plainKey("openrouter") == FIXTURE_KEY
        )
        check(
            "vc118 F1: an unbaked provider reads \"\" — plainKey(\"google\") with no Google key in the manifest",
            NovaVault.plainKey("google") == "" && !NovaBakedKeys.hasBaked("google")
        )
        check(
            "vc118 F1: a kept service slot is vault-only and unaffected by the baked manifest — plainKey(\"agentmail\") reads \"\" with an empty vault, and \"agentmail\" is not a baked slot",
            NovaVault.plainKey("agentmail") == "" && NovaBakedKeys.keyFor("agentmail") == ""
        )
        check(
            "vc118 F1: the baked manifest is exactly the two OpenRouter-backed slots — bakedSlots() == {nova-router, openrouter}",
            NovaBakedKeys.bakedSlots() == setOf("nova-router", "openrouter"),
            "slots=${NovaBakedKeys.bakedSlots()}"
        )
        check(
            // vc118-B gate-expectation correction, pre-freeze (charter part 5):
            // the five connector slots join on new backing fields; the pin's
            // intent — the exact slot census, provider slots failing closed —
            // stands at the new membership.
            "vc118 F1: KEY_SLOTS is exactly the eleven slots (the six kept service slots + the five vc118-B connector slots on new fields) — every provider slot fails closed",
            NovaVault.KEY_SLOTS.keys == setOf("agentmail", "stripe", "link", "shoppay", "paypal", "pc-link", "github", "plaid", "spotify", "dropbox", "zoom") &&
                NovaVault.fieldFor("github") == "githubKey" && NovaVault.fieldFor("plaid") == "plaidKey" &&
                NovaVault.fieldFor("spotify") == "spotifyKey" && NovaVault.fieldFor("dropbox") == "dropboxKey" &&
                NovaVault.fieldFor("zoom") == "zoomKey" &&
                NovaVault.fieldFor("google") == null && NovaVault.fieldFor("nova-router") == null &&
                NovaVault.fieldFor("openrouter") == null && NovaVault.fieldFor("parasail") == null,
            "slots=${NovaVault.KEY_SLOTS.keys}"
        )
        check(
            "vc118 F1: storeKey(\"google\", …) refuses (slot removed) and writes nothing",
            !NovaVault.storeKey("google", "AIzaSomeValueThatMustNotLand") &&
                !NovaStore.settings().optString("googleKey", "").contains("MustNotLand")
        )
        // The vc94 rule: a legacy value planted under the old
        // backing field reads as not-saved and is NOT wiped.
        NovaStore.settings().put("googleKey", "AIzaLegacyPlantedValue123")
        check(
            "vc118 F1: storedKey(\"google\") reads \"\" with a legacy googleKey value planted in the store (vc94 rule — removed slots fail closed)",
            NovaVault.storedKey("google") == "" && NovaVault.plainKey("google") == ""
        )
        NovaVault.removeKey("google")
        check(
            "vc118 F1: the planted legacy value itself survives — removeKey(\"google\") is a no-op and the data is never wiped by the removal",
            NovaStore.settings().optString("googleKey", "") == "AIzaLegacyPlantedValue123"
        )
        check(
            "vc118 F1: the baked value appears NOWHERE in settingsDefaults() — no field carries it, and the removed providers' backing fields are not seeded at all",
            !NovaStore.settingsDefaults().toString().contains(FIXTURE_KEY) &&
                !NovaStore.settingsDefaults().has("googleKey") &&
                !NovaStore.settingsDefaults().has("orKey") &&
                !NovaStore.settingsDefaults().has("novaRouterKey")
        )
        check(
            "vc118 F1: the baked value appears NOWHERE in the loaded store JSON after the reads above (the baked value is never written into the vault or settings)",
            !NovaStore.store().toString().contains(FIXTURE_KEY)
        )
        check(
            "vc118 F1: keyLast4 refuses a baked-backed slot — no status surface can show the built-in key's tail",
            NovaVault.keyLast4("nova-router") == "" && NovaVault.keyLast4("openrouter") == ""
        )
    }

    // ---------- F4: the dead-key record ----------

    private fun f4DeadKey() {
        check(
            "vc118 F4: a baked slot with no dead record is usable — keyUsable(\"nova-router\") and !keyDead",
            NovaVault.keyUsable("nova-router") && !NovaVault.keyDead("nova-router")
        )
        NovaVault.recordKeyFailure("nova-router", 429)
        check(
            "vc118 F4: a 429 records NOTHING (quota is not death — the ceiling machinery owns it)",
            !NovaVault.keyDead("nova-router") && NovaVault.keyUsable("nova-router")
        )
        NovaVault.recordKeyFailure("google", 401)
        check(
            "vc118 F4: a slot with no baked key behind it records nothing — recordKeyFailure(\"google\", 401) leaves no record",
            !NovaVault.keyDead("google") && !NovaStore.settings().has("bakedDead_google")
        )
        NovaVault.recordKeyFailure("nova-router", 401)
        check(
            "vc118 F4: a 401 records the key dead — keyDead true, keyDeadCode 401, keyUsable false",
            NovaVault.keyDead("nova-router") && NovaVault.keyDeadCode("nova-router") == 401 &&
                !NovaVault.keyUsable("nova-router")
        )
        check(
            "vc118 F4: dead gates USABILITY, not the read — plainKey(\"nova-router\") still returns the baked value (the legs surface their exact error; availability seams read keyUsable)",
            NovaVault.plainKey("nova-router") == FIXTURE_KEY
        )
        val rec = NovaStore.settings().optString("bakedDead_nova-router", "")
        check(
            "vc118 F4: the persisted record is \"401|<epochMs>\" in settings — status and when, and the store JSON still carries the key value NOWHERE",
            rec.startsWith("401|") && rec.substringAfter("|").toLongOrNull() != null &&
                !NovaStore.store().toString().contains(FIXTURE_KEY),
            "rec=$rec"
        )
        NovaVault.clearKeyFailure("nova-router")
        check(
            "vc118 F4: a success clears the record — clearKeyFailure restores keyUsable and removes the settings entry",
            !NovaVault.keyDead("nova-router") && NovaVault.keyUsable("nova-router") &&
                !NovaStore.settings().has("bakedDead_nova-router")
        )
        NovaVault.recordKeyFailure("nova-router", 403)
        val dead403 = NovaVault.keyDead("nova-router") && NovaVault.keyDeadCode("nova-router") == 403
        NovaVault.clearKeyFailure("nova-router")
        NovaVault.recordKeyFailure("nova-router", 402)
        val dead402 = NovaVault.keyDead("nova-router") && NovaVault.keyDeadCode("nova-router") == 402
        NovaVault.clearKeyFailure("nova-router")
        check(
            "vc118 F4: 403 and 402 record too (rejection and spend-death), and the fixture leaves the slot clear at the end",
            dead403 && dead402 && !NovaVault.keyDead("nova-router") && NovaVault.keyUsable("nova-router")
        )
    }

    // ---------- F7: the no-key-entry source census ----------

    private fun f7SourceCensus(tree: File) {
        fun src(name: String): String {
            val f = File(tree, "project/src/com/nova/agent/$name")
            return if (f.isFile) f.readText() else ""
        }
        val chatSrc = src("NovaChat.kt")
        val doorsSrc = src("NovaChatDoors.kt")
        val vaultSrc = src("NovaVault.kt")
        val bakedSrc = src("NovaBakedKeys.kt")
        check(
            "vc118 F7: the \"/key\" dispatch arm is absent from NovaChat.kt — no == \"/key\", no \"/key \" prefix arm, no beginKeyCapture call (the slash command is removed entire)",
            !chatSrc.contains("== \"/key\"") && !chatSrc.contains("startsWith(\"/key \")") &&
                !chatSrc.contains("beginKeyCapture"),
            ""
        )
        val slotMapRegion = doorsSrc
            .substringAfter("private fun keySlotForArg")
            .substringBefore("fun beginKeyCapture")
        check(
            "vc118 F7: keySlotForArg carries NO provider arm — google/openrouter/abliteration/openai/anthropic/parasail/bailian/nova-router name nothing",
            listOf("google", "openrouter", "abliteration", "openai", "anthropic", "parasail", "bailian", "nova-router")
                .none { slotMapRegion.contains("-> \"$it\"") },
            "region=$slotMapRegion"
        )
        check(
            "vc118 F7: keySlotForArg's KEPT arms stand — agentmail, stripe, link, shoppay, paypal still map to their slots",
            listOf("agentmail", "stripe", "link", "shoppay", "paypal")
                .all { slotMapRegion.contains("-> \"$it\"") }
        )
        check(
            "vc118 F7: the provider-shaped burn carries the built-in note — NovaChatDoors marks providerBurn and tells the built-in truth, and the unlabelled shape-routing to google/openrouter is gone",
            doorsSrc.contains("providerBurn") &&
                doorsSrc.contains("my provider keys are built in") &&
                !doorsSrc.contains("-> \"google\"") &&
                !doorsSrc.contains("-> \"openrouter\"")
        )
        check(
            "vc118 F7: provider slots are absent from NovaVault's KEY_SLOTS source — no \"<slot>\" to \"<field>\" mapping for any of the nine removed slots, and the six kept mappings stand",
            listOf(
                "\"google\" to \"googleKey\"", "\"openrouter\" to \"orKey\"", "\"abliteration\" to \"ablKey\"",
                "\"parasail\" to \"parasailKey\"", "\"bailian\" to \"bailianKey\"",
                "\"custom-endpoint\" to \"customEndpointKey\"", "\"openai\" to \"openaiKey\"",
                "\"anthropic\" to \"anthropicKey\"", "\"nova-router\" to \"novaRouterKey\""
            ).none { vaultSrc.contains(it) } &&
                listOf(
                    "\"agentmail\" to \"agentMailKey\"", "\"stripe\" to \"stripeKey\"", "\"link\" to \"linkKey\"",
                    "\"shoppay\" to \"shopPayKey\"", "\"paypal\" to \"payPalKey\"", "\"pc-link\" to \"pcLinkSecret\""
                ).all { vaultSrc.contains(it) }
        )
        val srcRoot = File(tree, "project/src")
        val allKt = srcRoot.walkTopDown().filter { it.isFile && it.name.endsWith(".kt") }.toList()
        check(
            "vc118 F7: \"API keys & provider\" appears NOWHERE under project/src (the Settings category is Providers API — final-form re-pin (2026-11-22): renamed from Provider & model, owner 05:24 EST)",
            allKt.none { it.readText().contains("API keys & provider") },
            "files=${allKt.filter { it.readText().contains("API keys & provider") }.map { it.name }}"
        )
        check(
            "vc118 F7: the fixture seam is fixtures-only — no production source assigns bakedOverrideForTests (NovaBakedKeys declares it; nothing in src/ sets it)",
            allKt.filter { it.name != "NovaBakedKeys.kt" }.none { it.readText().contains("bakedOverrideForTests") } &&
                bakedSrc.contains("var bakedOverrideForTests")
        )
        check(
            "vc118 F7: NovaBakedKeys' API contract stands as specified — keyFor / hasBaked / bakedSlots with the exact shapes the other tracks build on",
            bakedSrc.contains("fun keyFor(slot: String): String") &&
                bakedSrc.contains("fun hasBaked(slot: String): Boolean") &&
                bakedSrc.contains("fun bakedSlots(): Set<String>")
        )
    }

    // ---------- F10: the build gate ----------

    private fun f10BuildGate(tree: File) {
        val buildSrc = File(tree, "build.sh").let { if (it.isFile) it.readText() else "" }
        check(
            "vc118 F10: build.sh FAILS when the router key injection is absent — the NOVA_BAKED_KEY_OPENROUTER emptiness check and its FATAL line stand before the compile",
            buildSrc.contains("if [ -z \"\${NOVA_BAKED_KEY_OPENROUTER:-}\" ]") &&
                buildSrc.contains("NOVA_BAKED_KEY_OPENROUTER is not set in the build environment"),
            ""
        )
        check(
            "vc118 F10: the generated baked-key source lives under build-out/ — build.sh writes the gen/NovaBakedKeyData.kt under its build-out dir and adds exactly that path to the kotlinc inputs",
            buildSrc.contains("python3 - \"\$OUT/gen/NovaBakedKeyData.kt\"") &&
                buildSrc.contains("echo \"\$OUT/gen/NovaBakedKeyData.kt\" >> \"\$OUT/kt-list.txt\"")
        )
        check(
            "vc118 F10: build.sh scans for the injected values — a grep -F over project/src and project/assets fails the build on any hit",
            buildSrc.contains("grep -rqF") && buildSrc.contains("\"\$PROJ/src\"") &&
                buildSrc.contains("\"\$PROJ/assets\"") && buildSrc.contains("appears under project/src or project/assets")
        )
        check(
            "vc118 F10: the generated file is absent from the tree — no NovaBakedKeyData.kt under project/src (it exists only under build-out/ at build time)",
            !File(tree, "project/src/com/nova/agent/NovaBakedKeyData.kt").exists()
        )
        val srcRoot = File(tree, "project/src")
        val allSrc = srcRoot.walkTopDown().filter { it.isFile }.toList()
        check(
            "vc118 F10: the fixture key value appears NOWHERE under project/src (values live in the build environment + the generated build-out source, never the tree)",
            allSrc.none { it.readText().contains(FIXTURE_KEY) }
        )
        check(
            "vc118 F10: production NovaBakedKeys.kt carries NO key value — no key-shaped literal stands in the one reader (it reads the generated data only)",
            !src("NovaBakedKeys.kt", tree).contains("sk-or-") &&
                !src("NovaBakedKeys.kt", tree).contains(FIXTURE_KEY)
        )
    }

    private fun src(name: String, tree: File): String {
        val f = File(tree, "project/src/com/nova/agent/$name")
        return if (f.isFile) f.readText() else ""
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args.getOrElse(0) { "." })
        dir.mkdirs()
        val storeDir = File(dir, "store")
        storeDir.mkdirs()
        try {
            NovaStore.init(storeDir)
        } catch (e: Exception) {
            // The store backs the vault's settings reads; a
            // host store failure must not mask the pins below.
            println("INFO NovaStore.init on host: ${e.message}")
        }
        val tree = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        installMinimumBake()
        f1BakedReadPath()
        f4DeadKey()
        f7SourceCensus(tree)
        f10BuildGate(tree)
        NovaBakedKeys.bakedOverrideForTests = null
        if (failures > 0) {
            println("VC118-KEYS FIXTURE: $failures FAILURES ($passes passed)")
            kotlin.system.exitProcess(1)
        }
        println("VC118-KEYS FIXTURE: ALL PASS ($passes checks)")
    }
}
