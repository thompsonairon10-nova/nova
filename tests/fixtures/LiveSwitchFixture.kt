package com.nova.agent

import java.io.File

/**
 * LiveSwitchFixture — host proof for the LIVE-SWITCHES build
 * (2026-11-26, corrected build v2 under the owner's correction
 * of record, 2026-11-26 20:01 EST).
 *
 * The design under proof is the OWNER'S two-switch design:
 * the live/headless manner stands as TWO switches, one per
 * road — her hands' work on his phone (NovaPhoneHands,
 * "showWorkLive", default OFF) and her driving her own app
 * (NovaSelfDrive, "selfDriveLive", default ON) — because the
 * one-behaviour form wasn't working. The manner MERGE is out,
 * permanently; his stated words govern over any card tap.
 * This build gives the two switches plain distinct names and
 * honest per-road descriptions, moves the self-drive switch
 * off the Voice page onto the Permissions page, stands the
 * accessibility grant door on Permissions as its own thing
 * ("Her hands (accessibility)"), and makes her self-view
 * answer and set the two manners separately. The six
 * guardrails of 2026-11-26, adapted to the two-switch shape,
 * are the legs:
 *
 *  A  G6 defaults locked as built (fresh store: hands OFF,
 *     self-drive ON, neither key written by a read).
 *  B  G2 no switch moves another (staged flips: each manner
 *     setter writes only its own key in its own store; the
 *     other road's resolution never moves).
 *  C  G3 words flip one run only (both roads' resolveManner
 *     read the rider words and never write: store snapshots
 *     byte-identical around flipped resolutions; the
 *     resolvers' bodies carry no write).
 *  D  G5 her self-report reads the real state (the self-view
 *     set table carries BOTH manner specs, each routing its
 *     own road's writer; per-road value words are not
 *     interchangeable; the grant's state seam reads the
 *     system, never the store — Episode 31 class).
 *  E  G1 + G2 (grant half): the grant door never fakes a
 *     grant (source pins over the handsGrantCard region:
 *     live system read, her name + description verbatim,
 *     Android's page on tap, and NO store write of any kind;
 *     the door stands on the Permissions page only).
 *  F  placement census (the self-drive manner stands off
 *     the Voice page; both manner switches + the grant door
 *     stand on Permissions; the hands manner stands on the
 *     Assistant page; the superseded Appearance seat stays
 *     out).
 *  G  names + descriptions (the three shipped texts stand
 *     verbatim in NovaSettings.kt; the old "master" claim
 *     and the old switch texts are gone).
 *  H  G4 wording census ("watch her drive" at zero across
 *     src + assets; the three descriptions carry no
 *     cross-road vocabulary).
 *  I  the keys are unchanged (no migration: LIVE_KEY /
 *     MANNER_KEY stand as built).
 *
 * Everything here is a pure seam, a staged store, or a
 * source pin: the live legs (the switches rendering on the
 * pages, a drive honouring his OFF on the device, the grant
 * door's pill against the real system state) are DEVICE
 * PROOF PENDING and are named as such in the lane's
 * BUILD-REPORT — nothing here pretends to have run them.
 */
object LiveSwitchFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private lateinit var tree: File
    private lateinit var srcDir: File

    private fun src(name: String): String = File(srcDir, name).readText()

    // The three shipped texts, of record for this build.
    private const val HANDS_DESC =
        "On — Live: she performs the work on the real screen, step by step, where you can watch — even when a quieter road exists. Off — Quiet: the shortest honest road, and one line in chat says it's done. This switch rules this road only — her work on your phone; flip it any time, the next job follows it."
    // The pin compares SOURCE TEXT (the fixture reads the
    // .kt file raw), so the quote escapes stand exactly as
    // written in NovaSettings.kt — \\u201c in this constant
    // is the six-character escape the source file carries.
    private const val DRIVE_DESC =
        "On — Live: when she drives her own app, you watch every tap on screen. Off — Headless: she drives without showing it and reports what she did. This switch rules this road only. Saying \\u201cshow me\\u201d or \\u201cjust do it\\u201d in an ask changes that drive only — this switch stays where you left it."
    private const val GRANT_DESC =
        "Lets Nova tap, type, swipe and read screens on this phone through Android's accessibility service. Android's own page opens from here; the grant is your tap."

    /** The self-drive setter, reached reflectively so this
     *  fixture compiles against the base tree too: on the
     *  base the setter does not stand and the leg fails as a
     *  FAIL line (the honest red), never as a compile error. */
    private fun driveSet(on: Boolean): Boolean = try {
        val m = NovaSelfDrive::class.java.getMethod(
            "setSavedLive", Boolean::class.javaPrimitiveType
        )
        m.invoke(NovaSelfDrive, on)
        true
    } catch (e: Exception) {
        false
    }

    private fun driveSetterStands(): Boolean = try {
        NovaSelfDrive::class.java.getMethod(
            "setSavedLive", Boolean::class.javaPrimitiveType
        )
        true
    } catch (e: Exception) {
        false
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        tree = File(args[1])
        srcDir = File(tree, "project/src/com/nova/agent")
        NovaStore.init(dir)

        legA()
        legB()
        legC()
        legD()
        legE()
        legF()
        legG()
        legH()
        legI()

        println("LIVESWITCH SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    // ---------- A: G6 defaults, as built ----------

    private fun legA() {
        check("A1 fresh store: the hands manner reads OFF (its built default)",
            !NovaPhoneHands.savedLive())
        check("A2 fresh store: the self-drive manner reads ON (its built default)",
            NovaSelfDrive.savedLive())
        check("A3 a read writes nothing: neither manner key stands in its store",
            !NovaStore.root().has(NovaPhoneHands.LIVE_KEY) &&
                !NovaStore.settings().has(NovaSelfDrive.MANNER_KEY))
    }

    // ---------- B: G2 no switch moves another ----------

    private fun legB() {
        check("B0 the self-drive manner has its own writer (NovaSelfDrive.setSavedLive)",
            driveSetterStands())
        check("B1 the self-drive write lands", driveSet(false))
        check("B2 self-drive OFF reads back; the hands road never moved (still OFF)",
            !NovaSelfDrive.savedLive() && !NovaPhoneHands.savedLive())
        NovaPhoneHands.setSavedLive(true)
        check("B3 the hands write lands; the self-drive road never moved (still OFF)",
            NovaPhoneHands.savedLive() && !NovaSelfDrive.savedLive())
        check("B4 the self-drive write lands again", driveSet(true))
        check("B5 self-drive ON reads back; the hands road never moved (still ON)",
            NovaSelfDrive.savedLive() && NovaPhoneHands.savedLive())
        check("B6 each key lives in its own store only",
            NovaStore.root().optBoolean(NovaPhoneHands.LIVE_KEY, false) &&
                NovaStore.settings().optBoolean(NovaSelfDrive.MANNER_KEY, false) &&
                !NovaStore.root().has(NovaSelfDrive.MANNER_KEY) &&
                !NovaStore.settings().has(NovaPhoneHands.LIVE_KEY))
        // Each road's resolution follows its OWN setting:
        // hands saved ON -> LIVE; drive saved ON -> LIVE;
        // flip ONLY the drive off and the hands resolution
        // must not move (the staged values are read fresh by
        // each road's own savedLive at resolution time).
        check("B7 the drive write lands for the resolution leg", driveSet(false))
        check("B8 resolutions stay per-road: hands LIVE on its own ON, drive HEADLESS on its own OFF",
            NovaPhoneHands.resolveManner(NovaPhoneHands.savedLive(), null) == NovaPhoneHands.Manner.LIVE &&
                NovaSelfDrive.resolveManner(NovaSelfDrive.savedLive(), "") == NovaSelfDrive.Manner.HEADLESS)
    }

    // ---------- C: G3 words flip one run only ----------

    private fun legC() {
        val rootBefore = NovaStore.root().toString()
        val settingsBefore = NovaStore.settings().toString()
        check("C1 the hands rider flips one run each way",
            NovaPhoneHands.resolveManner(false, "show me") == NovaPhoneHands.Manner.LIVE &&
                NovaPhoneHands.resolveManner(true, "just do it") == NovaPhoneHands.Manner.QUIET &&
                NovaPhoneHands.resolveManner(false, null) == NovaPhoneHands.Manner.QUIET &&
                NovaPhoneHands.resolveManner(true, null) == NovaPhoneHands.Manner.LIVE)
        check("C2 the self-drive rider flips one run each way",
            NovaSelfDrive.resolveManner(false, "show me") == NovaSelfDrive.Manner.LIVE &&
                NovaSelfDrive.resolveManner(true, "just do it") == NovaSelfDrive.Manner.HEADLESS &&
                NovaSelfDrive.resolveManner(false, "") == NovaSelfDrive.Manner.HEADLESS &&
                NovaSelfDrive.resolveManner(true, "") == NovaSelfDrive.Manner.LIVE)
        check("C3 flipped resolutions write nothing: both stores byte-identical",
            NovaStore.root().toString() == rootBefore &&
                NovaStore.settings().toString() == settingsBefore)
        val handsResolver = src("NovaPhoneHands.kt")
            .substringAfter("fun resolveManner").substringBefore("fun wordsFlipManner")
        val driveResolver = src("NovaSelfDrive.kt")
            .substringAfter("fun resolveManner").substringBefore("fun savedLive")
        check("C4 neither resolver's body carries a write",
            !handsResolver.contains(".put(") && !handsResolver.contains("setSavedLive") &&
                !driveResolver.contains(".put(") && !driveResolver.contains("setSavedLive"))
    }

    // ---------- D: G5 her self-report reads the real state ----------

    private fun legD() {
        val manner = NovaSelfViewCore.SET_SPECS["manner"]
        check("D1 the self-view manner spec is the hands road's switch, under its new name",
            manner != null && manner.page == "permissions" &&
                manner.kind == NovaSelfViewCore.ControlKind.SWITCH &&
                manner.controlLabel == "Show her work live" &&
                manner.values == listOf("quiet", "live"))
        val drive = NovaSelfViewCore.SET_SPECS["driveManner"]
        check("D2 the self-view driveManner spec is the self-drive road's own switch",
            drive != null && drive.page == "permissions" &&
                drive.kind == NovaSelfViewCore.ControlKind.SWITCH &&
                drive.controlLabel == "Drive her app live" &&
                drive.values == listOf("live", "headless"))
        check("D3 the set table carries both manners, separately",
            NovaSelfViewCore.SET_SPECS.keys ==
                setOf("manner", "driveManner", "theme", "avatarSize", "approvals"))
        check("D4 per-road value words are not interchangeable",
            NovaSelfViewCore.validateSet("driveManner", "headless") == null &&
                NovaSelfViewCore.validateSet("driveManner", "quiet") != null &&
                NovaSelfViewCore.validateSet("manner", "quiet") == null &&
                NovaSelfViewCore.validateSet("manner", "headless") != null)
        val selfView = src("NovaSelfView.kt")
        val storeRegion = selfView.substringAfter("fun stateFromStore")
            .substringBefore("fun writeState")
        val writeRegion = selfView.substringAfter("fun writeState")
            .substringBefore("fun legSet")
        check("D5 her manner answers read each road's own setting",
            storeRegion.contains("\"manner\" -> if (NovaPhoneHands.savedLive())") &&
                storeRegion.contains("\"driveManner\" -> if (NovaSelfDrive.savedLive())"))
        check("D6 her manner writes go through each road's own writer",
            writeRegion.contains("\"manner\" -> NovaPhoneHands.setSavedLive(value == \"live\")") &&
                writeRegion.contains("\"driveManner\" -> NovaSelfDrive.setSavedLive(value == \"live\")"))
        check("D7 her set reports name the two switches separately",
            selfView.contains("\"my hands manner switch (Show her work live)\"") &&
                selfView.contains("\"my drive manner switch (Drive her app live)\""))
        // The grant half (Episode 31 class): the hands-state
        // seam reads the service + the system flag, never the
        // store — no stored flag can pose as the grant.
        val handsStateBody = src("NovaPhoneHands.kt")
            .substringAfter("fun handsState()").substringBefore("fun handsWallLine")
        check("D8 the grant's state seam reads the system, never the store",
            handsStateBody.contains("svc()") &&
                handsStateBody.contains("systemEnabled") &&
                !handsStateBody.contains("NovaStore"))
    }

    // ---------- E: G1 + G2 (grant half) — the grant door ----------

    private fun grantRegion(settings: String): String =
        settings.substringAfter("fun handsGrantCard").substringBefore("fun handsSection")

    private fun legE() {
        val settings = src("NovaSettings.kt")
        val region = grantRegion(settings)
        check("E1 the grant door carries her name", region.contains("\"Her hands (accessibility)\""))
        check("E2 the grant door carries her description verbatim", region.contains(GRANT_DESC))
        check("E3 the grant door reads the live system state at render",
            region.contains("NovaPhoneHands.handsState()"))
        check("E4 the grant door's tap opens Android's own accessibility page",
            region.contains("ACTION_ACCESSIBILITY_SETTINGS"))
        check("E5 the grant door writes NOTHING (no store, no put, no manner writer, no switch)",
            !region.contains("NovaStore") && !region.contains(".put(") &&
                !region.contains("setSavedLive") && !region.contains("switchRow"))
        val permissionsRegion = settings.substringAfter("fun permissionsPage")
        check("E6 the grant door stands on the Permissions page",
            permissionsRegion.contains("handsGrantCard(act, inner)"))
        val handsSectionRegion = settings.substringAfter("private fun handsSection")
            .substringBefore("fun permissionsPage")
        check("E7 the grant door stands ONLY there (not on the Assistant page)",
            !handsSectionRegion.contains("handsGrantCard(act, inner)"))
    }

    // ---------- F: placement census ----------

    private fun legF() {
        val voice = src("NovaSettingsVoice.kt")
        check("F1 the Voice page carries no manner switch any more",
            !voice.contains("\"Watch her drive") &&
                !voice.contains("setTalkSwitch(NovaSelfDrive.MANNER_KEY") &&
                !voice.contains("NovaScreens.section(act, inner, \"Driving her own app\")"))
        // BUILD 93 RE-PIN (2026-11-27): the voice strip cuts
        // the live call's Settings › Voice rows entire — the
        // barge-in ("Interrupt her while she talks") switch
        // and the wake-word switch leave the page with
        // NovaBargeIn / NovaWakeWord, and the platform
        // "Speaking voice" list leaves with NovaSpeech. The
        // placement census re-pins to the stripped page: the
        // ONLY switch the Voice page still writes is the
        // read-aloud gate (NovaMessageRead.GATE_KEY through
        // setTalkSwitch); no call/voice-machinery switch row
        // stands there. (Prose mentions of the removed keys
        // in the page's removal comments are the record of
        // the cut, not rows — the pins below are on switch
        // WRITES and row LABELS, the VoiceStripFixture
        // scoping discipline.) Build 93 / the voice strip is
        // the authority for this re-pin.
        check("F1b (build 93 form) the Voice page's only switch write is the read-aloud gate — no barge-in / wake-word / manner switch is written there",
            voice.contains("setTalkSwitch(NovaMessageRead.GATE_KEY") &&
                !voice.contains("setTalkSwitch(NovaBargeIn") &&
                !voice.contains("setTalkSwitch(NovaWakeWord") &&
                !voice.contains("setTalkSwitch(\"bargeInOn\"") &&
                !voice.contains("setTalkSwitch(\"wakeWordOn\""))
        check("F1c (build 93 form) the Voice page carries no interrupt row, no wake-word row and no platform voice list",
            !voice.contains("\"Interrupt her while she talks\"") &&
                !voice.contains("\"Wake word") &&
                !voice.contains("section(act, inner, \"Speaking voice\")") &&
                !voice.contains("setVoicePick"))
        val settings = src("NovaSettings.kt")
        val permissionsRegion = settings.substringAfter("fun permissionsPage")
        check("F2 the Permissions page carries the hands manner switch",
            permissionsRegion.contains("\"Show her work live\""))
        check("F3 the Permissions page carries the self-drive manner switch, moved here",
            permissionsRegion.contains("\"Drive her app live\"") &&
                permissionsRegion.contains("\"Driving her own app\"") &&
                permissionsRegion.contains("NovaSelfDrive.setSavedLive(on)"))
        val handsSectionRegion = settings.substringAfter("private fun handsSection")
            .substringBefore("fun permissionsPage")
        check("F4 the Assistant page carries the hands manner switch, as it did",
            handsSectionRegion.contains("\"Show her work live\"") &&
                handsSectionRegion.contains("NovaPhoneHands.setSavedLive(on)"))
        val look = src("NovaSettingsLook.kt")
        check("F5 the superseded Appearance seat stays out (no manner switch there)",
            !look.contains("Show her work live") && !look.contains("Drive her app live"))
    }

    // ---------- G: names + descriptions ----------

    private fun legG() {
        val settings = src("NovaSettings.kt")
        check("G1 the hands description stands verbatim on both its surfaces",
            settings.split(HANDS_DESC).size - 1 == 2)
        check("G2 the self-drive description stands verbatim",
            settings.contains(DRIVE_DESC))
        check("G3 the grant description stands verbatim",
            settings.contains(GRANT_DESC))
        check("G4 the old master claim is dead",
            !settings.contains("This switch is the master") &&
                !settings.contains("is the MASTER of the one manner setting"))
        check("G5 the old switch texts are gone",
            !settings.contains("Flip it any time; the next drive follows it, no restart and no re-ask.") &&
                !settings.contains("\"Watch her drive (live)\""))
    }

    // ---------- H: G4 wording census ----------

    private fun legH() {
        var hits = 0
        val roots = listOf(
            File(tree, "project/src"),
            File(tree, "project/assets")
        )
        for (root in roots) {
            root.walkTopDown().filter { it.isFile }.forEach { f ->
                // Byte scan with a size cap: the assets tree
                // carries large binaries (payload zips) that
                // no wording can hide in and no heap should
                // swallow; the phrase itself is plain ASCII.
                if (f.length() in 1..2_000_000) {
                    val text = try {
                        String(f.readBytes(), Charsets.ISO_8859_1)
                    } catch (e: Exception) {
                        ""
                    }
                    if (text.contains("watch her drive", ignoreCase = true)) hits++
                }
            }
        }
        check("H1 the dead phrase stands at zero across src + assets", hits == 0, "hits=$hits")
        check("H2 the hands description borrows no other road's words",
            !HANDS_DESC.contains("accessibility", ignoreCase = true) &&
                !HANDS_DESC.contains("grant", ignoreCase = true) &&
                !HANDS_DESC.contains("headless", ignoreCase = true) &&
                !HANDS_DESC.contains("her own app", ignoreCase = true))
        check("H3 the self-drive description borrows no other road's words",
            !DRIVE_DESC.contains("accessibility", ignoreCase = true) &&
                !DRIVE_DESC.contains("grant", ignoreCase = true) &&
                !DRIVE_DESC.contains("quiet", ignoreCase = true))
        check("H4 the grant description carries no manner words",
            !GRANT_DESC.contains("live", ignoreCase = true) &&
                !GRANT_DESC.contains("quiet", ignoreCase = true) &&
                !GRANT_DESC.contains("headless", ignoreCase = true) &&
                !GRANT_DESC.contains("manner", ignoreCase = true))
    }

    // ---------- I: the keys are unchanged (no migration) ----------

    private fun legI() {
        check("I1 the hands manner key stands as built",
            NovaPhoneHands.LIVE_KEY == "showWorkLive")
        check("I2 the self-drive manner key stands as built",
            NovaSelfDrive.MANNER_KEY == "selfDriveLive")
    }
}
