package com.nova.agent

import java.io.File

/**
 * TalkBackFixture — vc212 §TALK (owner order 2026-12-01
 * 05:12 EST: "the talk back needs to stay on until I stop
 * it"): host proof of the talk-back mode's contract, on
 * the parts the harness can honestly reach (the pure seams
 * + the wiring's source shapes; the live playback itself
 * is device-only):
 *  - DEFAULT OFF: the mode from no stored value is off
 *    (talkBackOf(null) == false) — the shipped behaviour is
 *    unchanged until he turns it on; a stored value rules.
 *  - THE FLAG: the mode's settings key is "talkBackMode",
 *    read and written through NovaStore.settings (the
 *    persisted settings store — across chats, sessions and
 *    restarts), and NovaMessageRead carries the live
 *    accessors talkBackOn/setTalkBack.
 *  - AUTO-SPEAK FIRES: NovaChat's one terminal-append seam
 *    (appendNovaWithSteps) calls NovaMessageRead
 *    .onReplyLanded with the settled reply text, and
 *    onReplyLanded speaks through the standing reading
 *    road (readAll over NovaVoiceStack) only while the
 *    mode stands on.
 *  - HIS STOP CLEARS BOTH: the speaker row's tap while the
 *    mode is on is STOP_MODE (modeTap) — NovaMessageRead
 *    .toggle runs the stop pair AND setTalkBack(false);
 *    the talk-back row's door (toggleTalkBack) does the
 *    same. Nothing else in the file writes the flag off.
 *  - THE SURFACE: the Open menu carries the talk-back row
 *    beside the speaker row (NovaChatExport), labelled by
 *    talkBackLabel; no new settings page exists for it.
 *  - OUTSIDE THE MODE UNTOUCHED: the build-94 tap decision
 *    stands (silent → START, speaking → STOP).
 *
 * Usage: TalkBackFixture <tempdir> <laneRoot>
 */
object TalkBackFixture {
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
        val lane = File(args[1])
        val srcDir = File(lane, "project/src/com/nova/agent")
        val readSrc = File(srcDir, "NovaMessageRead.kt").readText(Charsets.UTF_8)
        val chatSrc = File(srcDir, "NovaChat.kt").readText(Charsets.UTF_8)
        val exportSrc = File(srcDir, "NovaChatExport.kt").readText(Charsets.UTF_8)

        // ---------- 1. default off; a stored value rules ----------
        check(
            "talkback.default-off",
            NovaMessageRead.talkBackOf(null) == false &&
                NovaMessageRead.talkBackOf(true) == true &&
                NovaMessageRead.talkBackOf(false) == false
        )

        // ---------- 2. the flag lives in the persisted settings ----------
        check(
            "talkback.flag-key",
            NovaMessageRead.TALKBACK_KEY == "talkBackMode" &&
                readSrc.contains("NovaStore.settings()") &&
                readSrc.contains("NovaStore.saveNow()")
        )

        // ---------- 3. auto-speak fires on reply landing ----------
        check(
            "talkback.append-seam-calls",
            chatSrc.contains("NovaMessageRead.onReplyLanded(appCtx, shipText)")
        )
        check(
            "talkback.landing-gated-by-mode",
            readSrc.contains("fun onReplyLanded") &&
                readSrc.contains("if (!talkBackOn()) return") &&
                readSrc.contains("readAll(ctx, listOf(t), gen)")
        )

        // ---------- 4. his stop clears playback AND the flag ----------
        check(
            "talkback.modetap-decision",
            NovaMessageRead.modeTap(true) == NovaMessageRead.ModeTap.STOP_MODE &&
                NovaMessageRead.modeTap(false) == NovaMessageRead.ModeTap.PASS
        )
        check(
            "talkback.stop-clears-flag",
            readSrc.contains("fun toggleTalkBack") &&
                // both doors run the stop pair and write the flag off
                Regex("""setTalkBack\(false\)""").findAll(readSrc).count() >= 2 &&
                readSrc.contains("fun stop()")
        )

        // ---------- 5. the surface: the row rides the speaker's menu ----------
        check(
            "talkback.menu-row",
            exportSrc.contains("NovaMessageRead.talkBackLabel(NovaMessageRead.talkBackOn())") &&
                exportSrc.contains("NovaMessageRead.toggleTalkBack(act)") &&
                NovaMessageRead.talkBackLabel(false) == NovaMessageRead.TALKBACK_LABEL_OFF &&
                NovaMessageRead.talkBackLabel(true) == NovaMessageRead.TALKBACK_LABEL_ON
        )

        // ---------- 6. outside the mode, the shipped tap stands ----------
        check(
            "talkback.shipped-tap-untouched",
            NovaMessageRead.tapAction(false) == NovaMessageRead.TapAction.START &&
                NovaMessageRead.tapAction(true) == NovaMessageRead.TapAction.STOP
        )

        if (failures == 0) {
            println("TALKBACK FIXTURE: ALL PASS")
        } else {
            println("TALKBACK FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
