package com.nova.agent

import java.io.File

/**
 * VcPresenceFixture — host proof for the PRESENCE build (her
 * quiet check-in), in the lane's fixture style. Pure logic
 * only: NovaPresence's evaluation core, phrase tables and
 * composer — the Android glue (alarm, receiver, shade post)
 * is exercised on-device, never here.
 *
 * Pins:
 *  1. evaluate — the truth table of record (design §4):
 *     disabled / stood-down SKIP; quiet-not-long-enough
 *     DEFERs at exactly lastInteractionTs + quietMs;
 *     outside the 06:30–21:30 initiative window DEFERs at
 *     the next window start (same day before the window,
 *     next day past its end); otherwise FIRE — and a NEW
 *     stretch fires again. SO-161-2 (parent sign-off,
 *     pre-freeze, 2026-11-24): the already-checked-in legs
 *     are RE-PINNED under the check-in charter — taps
 *     REPEAT at the interval while a silence lasts (a
 *     checked-in stretch DEFERS to lastCheckInTs + quietMs
 *     and FIRES again there; the window still gates the
 *     landing), replacing the once-per-stretch SKIP.
 *  2. nextArmMs — agrees with evaluate's DEFER instants and
 *     returns 0 on the SKIP cases.
 *  3. phrases — the stand-down / disable / enable families
 *     (design §3.5), positive forms and near-miss negatives:
 *     a disable or enable phrase is never a stand-down.
 *  4. composeCheckIn + quietLabel — with items: both lines
 *     carried, sources named, the options card standing,
 *     items capped at 3; with none: the honest empty branch.
 *  5. source pins — the receiver registered in the manifest,
 *     the NovaChat wiring seats, the Settings "Check-ins"
 *     section, the receiver file, and the proactive doc
 *     stating the surface (the "no proactive pass" sentence
 *     is gone — removed-and-replaced, design §6).
 *
 * Args: [0] scratch dir (unused beyond signature parity),
 * [1] tree root.
 */
object VcPresenceFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        if (ok) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name $detail") }
    }

    private fun finish() {
        println("VC-PRESENCE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    private fun readOrEmpty(f: File): String =
        if (f.isFile) f.readText() else ""

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val hourMs = 60L * 60L * 1000L
        val dayMs = 24L * hourMs
        val dayStart = 1_763_769_600_000L // an arbitrary midnight epoch
        val quietMs = 4L * hourMs
        val lastInteraction = dayStart + 8L * hourMs
        val prefs = NovaPresence.Prefs(true, quietMs, 390, 1290)
        val base = NovaPresence.State(
            lastInteractionTs = lastInteraction,
            stretchStartTs = lastInteraction,
            lastCheckInTs = 0L,
            lastCheckInStretch = 0L,
            stoodDown = false,
            stoodDownTs = 0L
        )

        // ---- 1. evaluate truth table ----
        val fire = NovaPresence.evaluate(prefs, base, lastInteraction + quietMs, dayStart, 600)
        check("eval-fire", fire.verdict == NovaPresence.Verdict.FIRE, fire)
        val quietShort = NovaPresence.evaluate(prefs, base, lastInteraction + hourMs, dayStart, 600)
        check("eval-quiet-short-defers", quietShort.verdict == NovaPresence.Verdict.DEFER, quietShort)
        check("eval-quiet-short-instant", quietShort.atMs == lastInteraction + quietMs, quietShort)
        val beforeWindow = NovaPresence.evaluate(prefs, base, lastInteraction + quietMs, dayStart, 300)
        check("eval-before-window-defers", beforeWindow.verdict == NovaPresence.Verdict.DEFER, beforeWindow)
        check("eval-before-window-instant", beforeWindow.atMs == dayStart + 390L * 60000L, beforeWindow)
        val afterWindow = NovaPresence.evaluate(prefs, base, lastInteraction + quietMs, dayStart, 1300)
        check("eval-after-window-defers", afterWindow.verdict == NovaPresence.Verdict.DEFER, afterWindow)
        check("eval-after-window-instant", afterWindow.atMs == dayStart + dayMs + 390L * 60000L, afterWindow)
        val disabled = NovaPresence.evaluate(prefs.copy(enabled = false), base, lastInteraction + quietMs, dayStart, 600)
        check("eval-disabled-skips", disabled.verdict == NovaPresence.Verdict.SKIP, disabled)
        val stoodDown = NovaPresence.evaluate(prefs, base.copy(stoodDown = true, stoodDownTs = lastInteraction), lastInteraction + quietMs, dayStart, 600)
        check("eval-stood-down-skips", stoodDown.verdict == NovaPresence.Verdict.SKIP, stoodDown)
        // SO-161-2 (parent sign-off, pre-freeze, 2026-11-24):
        // RE-PIN under the check-in charter — taps REPEAT at
        // the interval while the silence lasts (5/10/15
        // minutes, default 10); the once-per-quiet-stretch
        // SKIP this leg pinned is replaced. The 06:30–21:30
        // window still gates every landing.
        val alreadyState = base.copy(lastCheckInTs = lastInteraction + quietMs, lastCheckInStretch = lastInteraction)
        val already = NovaPresence.evaluate(prefs, alreadyState, lastInteraction + quietMs, dayStart, 600)
        check("eval-already-checked-in-defers-to-next-tap", already.verdict == NovaPresence.Verdict.DEFER && already.atMs == lastInteraction + 2L * quietMs, already)
        val alreadyDue = NovaPresence.evaluate(prefs, alreadyState, lastInteraction + 2L * quietMs, dayStart, 600)
        check("eval-already-checked-in-fires-again-at-the-interval", alreadyDue.verdict == NovaPresence.Verdict.FIRE, alreadyDue)
        val alreadyNight = NovaPresence.evaluate(prefs, alreadyState, lastInteraction + 2L * quietMs, dayStart, 1300)
        check("eval-repeat-tap-still-gated-by-window", alreadyNight.verdict == NovaPresence.Verdict.DEFER && alreadyNight.reason == "outside-window", alreadyNight)
        val newStretchStart = lastInteraction + 5L * hourMs
        val newStretch = NovaPresence.State(
            lastInteractionTs = newStretchStart,
            stretchStartTs = newStretchStart,
            lastCheckInTs = lastInteraction + quietMs,
            lastCheckInStretch = lastInteraction,
            stoodDown = false,
            stoodDownTs = 0L
        )
        val refire = NovaPresence.evaluate(prefs, newStretch, newStretchStart + quietMs, dayStart, 600)
        check("eval-new-stretch-fires", refire.verdict == NovaPresence.Verdict.FIRE, refire)

        // ---- 2. nextArmMs agrees with evaluate ----
        check("arm-quiet-short", NovaPresence.nextArmMs(prefs, base, lastInteraction + hourMs, dayStart, 600) == lastInteraction + quietMs)
        check("arm-before-window", NovaPresence.nextArmMs(prefs, base, lastInteraction + quietMs, dayStart, 300) == dayStart + 390L * 60000L)
        check("arm-after-window", NovaPresence.nextArmMs(prefs, base, lastInteraction + quietMs, dayStart, 1300) == dayStart + dayMs + 390L * 60000L)
        check("arm-disabled-none", NovaPresence.nextArmMs(prefs.copy(enabled = false), base, lastInteraction + quietMs, dayStart, 600) == 0L)
        check("arm-stood-down-none", NovaPresence.nextArmMs(prefs, base.copy(stoodDown = true, stoodDownTs = lastInteraction), lastInteraction + quietMs, dayStart, 600) == 0L)
        // SO-161-2: the arm for an already-checked-in stretch
        // is the next tap, not none.
        check("arm-already-checked-in-next-tap", NovaPresence.nextArmMs(prefs, base.copy(lastCheckInTs = lastInteraction + quietMs, lastCheckInStretch = lastInteraction), lastInteraction + quietMs, dayStart, 600) == lastInteraction + 2L * quietMs)

        // ---- 3. phrase tables ----
        check("phrase-standdown-leave-me-alone", NovaPresence.isStandDownPhrase("leave me alone"))
        check("phrase-standdown-stop-checking", NovaPresence.isStandDownPhrase("please stop checking on me"))
        check("phrase-standdown-dont-check", NovaPresence.isStandDownPhrase("don't check on me"))
        check("phrase-standdown-leave-me-be", NovaPresence.isStandDownPhrase("leave me be"))
        check("phrase-disable-turn-off", NovaPresence.isDisablePhrase("turn check-ins off"))
        check("phrase-disable-stop", NovaPresence.isDisablePhrase("stop check-ins"))
        check("phrase-disable-no-more", NovaPresence.isDisablePhrase("no more check-ins"))
        check("phrase-enable-again", NovaPresence.isEnablePhrase("check on me again"))
        check("phrase-enable-turn-on", NovaPresence.isEnablePhrase("turn check-ins on"))
        check("phrase-negative-note", !NovaPresence.isStandDownPhrase("leave me a note") &&
            !NovaPresence.isDisablePhrase("leave me a note") && !NovaPresence.isEnablePhrase("leave me a note"))
        check("phrase-negative-build", !NovaPresence.isStandDownPhrase("check on the build for me") &&
            !NovaPresence.isEnablePhrase("check on the build for me"))
        check("phrase-disable-is-not-standdown", !NovaPresence.isStandDownPhrase("turn check-ins off"))
        check("phrase-enable-is-not-standdown", !NovaPresence.isStandDownPhrase("check on me again"))

        // ---- 4. composeCheckIn + quietLabel ----
        val now = lastInteraction + quietMs
        // Production-shaped items (collectFollowUps' own
        // shapes: a job line that does not self-name, a goal
        // line that opens with its label). CORRECTION at this
        // pin (PRESENCE lane, prepared run 1, 2026-11-22): the
        // leg as first written asserted the raw lowercase
        // source strings ("cron"/"goal") as substrings of
        // sentence-case prose — a string-case artifact, not
        // the contract. The contract (design §3.4) is that
        // every item NAMES its source in the composed text:
        // the composer prefixes a line that does not open
        // with its label, and a self-naming line stands.
        val items = listOf(
            NovaPresence.FollowUp("job", "“Email check” is still waiting on your OK."),
            NovaPresence.FollowUp("goal", "Goal due tomorrow: Ship the app")
        )
        val composed = NovaPresence.composeCheckIn(lastInteraction, items, now)
        check("compose-carries-line-1", composed.contains(items[0].line), composed)
        check("compose-carries-line-2", composed.contains(items[1].line), composed)
        check("compose-names-sources", composed.contains("Job:") && composed.contains("Goal due"), composed)
        check("compose-options-card", composed.contains("[[options: I'm OK | Leave me alone | Turn check-ins off]]"), composed)
        val five = (1..5).map { NovaPresence.FollowUp("goal", "Open thread number $it.") }
        val capped = NovaPresence.composeCheckIn(lastInteraction, five, now)
        check("compose-caps-at-3", capped.count { it == '•' } == 3, capped)
        val empty = NovaPresence.composeCheckIn(lastInteraction, emptyList(), now)
        check("compose-empty-honest", empty.contains("Nothing's open on my side"), empty)
        check("label-minutes", NovaPresence.quietLabel(now - 40L * 60000L, now).lowercase().contains("minute"),
            NovaPresence.quietLabel(now - 40L * 60000L, now))
        check("label-hours", NovaPresence.quietLabel(now - 5L * hourMs, now).lowercase().contains("hour"),
            NovaPresence.quietLabel(now - 5L * hourMs, now))
        check("label-days", NovaPresence.quietLabel(now - 2L * dayMs, now).lowercase().contains("day"),
            NovaPresence.quietLabel(now - 2L * dayMs, now))

        // ---- 5. source pins ----
        val manifest = readOrEmpty(File(tree, "project/AndroidManifest.xml"))
        check("pin-manifest-receiver", manifest.contains("NovaPresenceReceiver"), "AndroidManifest.xml")
        check("pin-manifest-action", manifest.contains("PRESENCE_CHECK"), "AndroidManifest.xml")
        val chat = readOrEmpty(File(tree, "project/src/com/nova/agent/NovaChat.kt"))
        check("pin-chat-touch", chat.contains("NovaPresence.touchInteraction"), "NovaChat.kt")
        check("pin-chat-deliver", chat.contains("NovaPresence.deliverPending"), "NovaChat.kt")
        val settings = readOrEmpty(File(tree, "project/src/com/nova/agent/NovaSettingsMemory.kt"))
        check("pin-settings-checkins", settings.contains("Check-ins"), "NovaSettingsMemory.kt")
        check("pin-receiver-exists", File(tree, "project/src/com/nova/agent/NovaPresenceReceiver.java").isFile)
        // RP-103S-2 (vc195 strip, owner's order 2026-11-29):
        // the pin-doc-checkin / pin-doc-no-stale-pass legs
        // RETIRE with their subject — the shipped documents
        // (operations/routines-and-proactive.md among them) no
        // longer ship; only the Soul rides in docs/. The
        // check-in behaviour itself stays pinned by the
        // production-code legs above and the presence suites.

        finish()
    }
}
