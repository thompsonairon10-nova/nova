package com.nova.agent

import java.io.File

/**
 * LocationFixture — host proof for vc66 F10 (NovaLocation):
 * Nova's own location read + ambient grounding (owner orders
 * 2026-11-17 03:33 / 03:35 EST).
 *
 * Pins, against the EXACT pure core NovaLocation runs:
 *  1. Classification boundaries — the fresh/stale age threshold
 *     (STALE_MS, both sides of the line), the coarse accuracy
 *     threshold (COARSE_ACCURACY_M, both sides), precedence
 *     (STALE > COARSE > FRESH), absent accuracy = COARSE, a fix
 *     with no timestamp = STALE/age-unknown, clock skew clamped,
 *     and NO_PERMISSION swallowing any passed fix whole.
 *  2. The direct answer — a live fix answered straight, with
 *     accuracy + age in the sentence; coarse/stale labelled in
 *     the sentence itself.
 *  3. The DOWN lines for NO_FIX / NO_PERMISSION — exact wording
 *     discipline: state stated, next step offered, and NO place
 *     name and NO coordinate anywhere in the line.
 *  4. Ambient grounding (the 03:35 expansion) — a near-me
 *     question grounded from the held fix with NO place supplied
 *     by the owner; the same grounding refused (ask/DOWN, no
 *     place, no coordinates) with no permission and with no
 *     fix; a STALE fix NOT silently grounding (handling carries
 *     no coordinates); a COARSE fix grounding at area level,
 *     labelled coarse.
 *  5. The profile — a held fix serialises with its fields; a
 *     NO_FIX / NO_PERMISSION profile serialises state ALONE
 *     (never a fix it doesn't have).
 *  6. Wiring — manifest carries both foreground permissions and
 *     NO background location; MainActivity's ask-once set already
 *     carries location; the device profile joins the location
 *     state; the chat door routes through NovaLocation.
 *
 * What this does NOT prove: on-device LocationManager behaviour
 * (last-known / current-fix on the A16) — the Android reader is
 * compile-checked only; the device read is the acceptance gate
 * and remains OWED (see work/track-VC66-LOCATION.md).
 *
 * Usage: LocationFixture <trackLocationProjectRoot>
 */
object LocationFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private val COORD_RE = Regex("""-?\d{1,3}\.\d+\s*,\s*-?\d{1,3}\.\d+""")

    @JvmStatic
    fun main(args: Array<String>) {
        val project = File(args[0])
        val now = 1_700_000_000_000L
        val gpsFix = NovaLocation.Fix(37.4215, -122.0840, 12f, now - 30_000L, "gps")

        // ---------- 1. classification boundaries ----------
        check(
            "classify: fresh fix (30s old, 12m) is FRESH",
            NovaLocation.classify(true, gpsFix, now).state == NovaLocation.State.FRESH
        )
        check(
            "classify: age exactly STALE_MS is NOT stale",
            NovaLocation.classify(true, gpsFix.copy(fixTimeMs = now - NovaLocation.STALE_MS), now).state ==
                NovaLocation.State.FRESH
        )
        check(
            "classify: age STALE_MS+1 is STALE",
            NovaLocation.classify(true, gpsFix.copy(fixTimeMs = now - NovaLocation.STALE_MS - 1L), now).state ==
                NovaLocation.State.STALE
        )
        check(
            "classify: accuracy exactly COARSE_ACCURACY_M is NOT coarse",
            NovaLocation.classify(true, gpsFix.copy(accuracyM = NovaLocation.COARSE_ACCURACY_M), now).state ==
                NovaLocation.State.FRESH
        )
        check(
            "classify: accuracy just past the coarse threshold is COARSE",
            NovaLocation.classify(true, gpsFix.copy(accuracyM = NovaLocation.COARSE_ACCURACY_M + 0.1f), now).state ==
                NovaLocation.State.COARSE
        )
        check(
            "classify: absent accuracy is COARSE (precision never claimed)",
            NovaLocation.classify(true, gpsFix.copy(accuracyM = null), now).state == NovaLocation.State.COARSE
        )
        check(
            "classify: zero accuracy is COARSE",
            NovaLocation.classify(true, gpsFix.copy(accuracyM = 0f), now).state == NovaLocation.State.COARSE
        )
        check(
            "classify: stale outranks coarse (old + coarse = STALE)",
            NovaLocation.classify(
                true,
                gpsFix.copy(accuracyM = 900f, fixTimeMs = now - NovaLocation.STALE_MS - 60_000L),
                now
            ).state == NovaLocation.State.STALE
        )
        check(
            "classify: fix with no timestamp is STALE with age unknown (-1)",
            NovaLocation.classify(true, gpsFix.copy(fixTimeMs = 0L), now).let {
                it.state == NovaLocation.State.STALE && it.ageMs == -1L
            }
        )
        check(
            "classify: future timestamp clamps to age 0 (FRESH, never negative age)",
            NovaLocation.classify(true, gpsFix.copy(fixTimeMs = now + 60_000L), now).let {
                it.state == NovaLocation.State.FRESH && it.ageMs == 0L
            }
        )
        check(
            "classify: permission + no fix is NO_FIX",
            NovaLocation.classify(true, null, now).state == NovaLocation.State.NO_FIX
        )
        check(
            "classify: NO_PERMISSION carries NO fix even when one is passed in",
            NovaLocation.classify(false, gpsFix, now).let {
                it.state == NovaLocation.State.NO_PERMISSION && it.fix == null
            }
        )

        // ---------- 2. the direct answer ----------
        val fresh = NovaLocation.classify(true, gpsFix, now)
        val freshLine = NovaLocation.answerLine(fresh)
        check(
            "answer FRESH: straight answer carrying the coordinates",
            freshLine.contains("37.421500") && freshLine.contains("-122.084000")
        )
        check(
            "answer FRESH: carries accuracy + age (12 m, just now)",
            freshLine.contains("accurate to about 12 m") && freshLine.contains("just now")
        )
        val coarse = NovaLocation.classify(true, gpsFix.copy(accuracyM = 850f, provider = "network"), now)
        val coarseLine = NovaLocation.answerLine(coarse)
        check(
            "answer COARSE: labelled coarse in the sentence, accuracy + age stated",
            coarseLine.contains("coarse") && coarseLine.contains("accurate to about 850 m") &&
                coarseLine.contains("general area")
        )
        val stale = NovaLocation.classify(
            true, gpsFix.copy(fixTimeMs = now - 42L * 60 * 1000), now
        )
        val staleLine = NovaLocation.answerLine(stale)
        check(
            "answer STALE: labelled stale in the sentence, age stated (42 minutes ago)",
            staleLine.contains("stale") && staleLine.contains("42 minutes ago") &&
                staleLine.contains("accurate to about 12 m")
        )

        // ---------- 3. DOWN-line wording discipline ----------
        val noFixLine = NovaLocation.answerLine(NovaLocation.classify(true, null, now))
        val noPermLine = NovaLocation.answerLine(NovaLocation.classify(false, null, now))
        for ((label, line) in listOf("NO_FIX" to noFixLine, "NO_PERMISSION" to noPermLine)) {
            check("DOWN $label: states the DOWN plainly, in her voice", line.contains("I can't read"))
            check("DOWN $label: offers the next step (ask me again)", line.contains("ask me again"))
            check(
                "DOWN $label: contains NO coordinate",
                !COORD_RE.containsMatchIn(line) && !line.contains("latitude") && !line.contains("longitude")
            )
        }
        check(
            "DOWN NO_PERMISSION: names the missing permission + the grant path",
            noPermLine.contains("I don't have location permission") && noPermLine.contains("Grant Nova location permission")
        )
        check(
            "DOWN NO_FIX: names the missing fix + the lock-on step",
            noFixLine.contains("hasn't reported a position fix") && noFixLine.contains("Turn on Location")
        )

        // ---------- 4. ambient grounding (03:35 expansion) ----------
        // (b) positive: the owner asks a near-me question and
        // supplies NO place; the held live fix grounds it.
        val question = "what are the best restaurants near me"
        check(
            "ambient: the near-me question itself supplies no place (fixture premise)",
            !COORD_RE.containsMatchIn(question) && NovaLocation.touchesLocation(question)
        )
        val grounded = NovaLocation.ambientGrounding(fresh)
        check(
            "ambient FRESH: grounding is usable from the held fix alone, at AREA precision (exact fix never rides a prompt)",
            grounded.usable && grounded.line.contains("37.42") &&
                !grounded.line.contains("37.421500") &&
                grounded.line.contains("the user did not supply it")
        )
        check(
            "ambient FRESH: grounding instructs resolving near-me against it",
            grounded.line.contains("Resolve near-me, weather, directions and local-time requests against this location")
        )
        // (c) coarse grounds at area level, labelled.
        val groundedCoarse = NovaLocation.ambientGrounding(coarse)
        check(
            "ambient COARSE: usable for area-level grounding, labelled COARSE, exact spot forbidden",
            groundedCoarse.usable && groundedCoarse.line.contains("COARSE") &&
                groundedCoarse.line.contains("never state an exact spot")
        )
        // (c) stale does NOT silently ground.
        val groundedStale = NovaLocation.ambientGrounding(stale)
        check(
            "ambient STALE: NOT usable — honest handling, not silent grounding",
            !groundedStale.usable && groundedStale.line.contains("DOWN") &&
                groundedStale.line.contains("stale")
        )
        check(
            "ambient STALE: handling carries NO coordinates (the stale fix cannot leak in as live)",
            !COORD_RE.containsMatchIn(groundedStale.line) && !groundedStale.line.contains("latitude")
        )
        // (b) negative: no permission / no fix — ask/DOWN, no place.
        val groundedNoPerm = NovaLocation.ambientGrounding(NovaLocation.classify(false, null, now))
        val groundedNoFix = NovaLocation.ambientGrounding(NovaLocation.classify(true, null, now))
        for ((label, amb) in listOf("NO_PERMISSION" to groundedNoPerm, "NO_FIX" to groundedNoFix)) {
            check(
                "ambient $label: NOT usable, handling is ask/DOWN with NO place and NO coordinate",
                !amb.usable && amb.line.contains("DOWN") &&
                    amb.line.contains("never assume a default place") &&
                    !COORD_RE.containsMatchIn(amb.line) && !amb.line.contains("latitude")
            )
        }
        check(
            "ambient NO_PERMISSION: handling asks for the grant in plain words",
            groundedNoPerm.line.contains("Ask for the grant in plain words")
        )
        check(
            "context line: the standing-context form IS the ambient grounding (one definition)",
            NovaLocation.contextLine(fresh) == grounded.line &&
                NovaLocation.contextLine(stale) == groundedStale.line
        )
        check(
            "ambient usability predicate: FRESH+COARSE usable, STALE/NO_FIX/NO_PERMISSION not",
            NovaLocation.isAmbientUsable(fresh) && NovaLocation.isAmbientUsable(coarse) &&
                !NovaLocation.isAmbientUsable(stale) &&
                !NovaLocation.isAmbientUsable(NovaLocation.classify(true, null, now)) &&
                !NovaLocation.isAmbientUsable(NovaLocation.classify(false, null, now))
        )

        // ---------- 5. profile serialisation ----------
        val profFresh = NovaLocation.profileJson(fresh)
        check(
            "profile FRESH: serialises state + fix + accuracy + age + provider",
            profFresh.optString("state") == "FRESH" &&
                profFresh.optDouble("lat") == 37.4215 &&
                profFresh.optDouble("lng") == -122.0840 &&
                profFresh.optDouble("accuracyM") == 12.0 &&
                profFresh.optLong("ageMs") == 30_000L &&
                profFresh.optString("provider") == "gps"
        )
        val profStale = NovaLocation.profileJson(stale)
        check(
            "profile STALE: the held fix serialises WITH its STALE state (never relabelled fresh)",
            profStale.optString("state") == "STALE" && profStale.has("lat")
        )
        for ((label, reading) in listOf(
            "NO_FIX" to NovaLocation.classify(true, null, now),
            "NO_PERMISSION" to NovaLocation.classify(false, gpsFix, now)
        )) {
            val p = NovaLocation.profileJson(reading)
            check(
                "profile $label: serialises state ALONE — no fix it doesn't have",
                p.length() == 1 && p.optString("state") == label &&
                    !p.has("lat") && !p.has("lng") && !p.has("accuracyM")
            )
        }

        // ---------- 6. question set + age phrasing ----------
        check(
            "door set: 'where are you' and the shipped 'where am i' both match",
            NovaLocation.isLocationQuestion("where are you") &&
                NovaLocation.isLocationQuestion("where am i") &&
                NovaLocation.isLocationQuestion("my location")
        )
        check(
            "door set: unrelated questions do not match",
            !NovaLocation.isLocationQuestion("where is the store") &&
                !NovaLocation.isLocationQuestion("what time is it")
        )
        check(
            "age phrases: just now / minutes / hours / unknown",
            NovaLocation.agePhrase(30_000L) == "just now" &&
                NovaLocation.agePhrase(5L * 60 * 1000) == "5 minutes ago" &&
                NovaLocation.agePhrase(2L * 3600 * 1000) == "2 hours ago" &&
                NovaLocation.agePhrase(-1L) == "age unknown"
        )

        // ---------- 7. wiring (source checks over the scratch tree) ----------
        val manifest = File(project, "AndroidManifest.xml").readText()
        check(
            "wiring: manifest declares FINE + COARSE location",
            manifest.contains("android.permission.ACCESS_FINE_LOCATION") &&
                manifest.contains("android.permission.ACCESS_COARSE_LOCATION")
        )
        check(
            "wiring: manifest declares NO background location",
            !manifest.contains("ACCESS_BACKGROUND_LOCATION")
        )
        val mainActivity = File(project, "src/com/nova/agent/MainActivity.java").readText()
        check(
            "wiring: ask-once ALL_PERMISSIONS already carries both location permissions",
            mainActivity.contains("Manifest.permission.ACCESS_FINE_LOCATION") &&
                mainActivity.contains("Manifest.permission.ACCESS_COARSE_LOCATION")
        )
        val profile = File(project, "src/com/nova/agent/NovaDeviceProfile.java").readText()
        check(
            "wiring: device profile joins the location state (NovaLocation.profileJson)",
            profile.contains("NovaLocation.INSTANCE.profileJson(context)") &&
                profile.contains("\"location\"")
        )
        val doors = File(project, "src/com/nova/agent/NovaChatDoors.kt").readText()
        check(
            "wiring: chat door routes through NovaLocation (question set + answer line + permission ask)",
            doors.contains("NovaLocation.isLocationQuestion(low)") &&
                doors.contains("NovaLocation.answerLine(reading)") &&
                doors.contains("NovaLocation.requestPermission(it)")
        )

        println("LOCATION FIXTURE: $passes PASS, $failures FAIL")
        if (failures > 0) {
            println("LOCATION FIXTURE: FAILURES PRESENT")
            kotlin.system.exitProcess(1)
        }
        println("LOCATION FIXTURE: ALL PASS")
    }
}
