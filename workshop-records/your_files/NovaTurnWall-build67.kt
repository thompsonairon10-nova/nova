package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * NovaFailureTell — vc92 Fix 10 (owner order 2026-11-19
 * 00:18 EST): EXACT FAILURE TELLING. Whenever anything fails
 * in a turn — tool error, blocked call, wall, exception,
 * timeout, round-cap — her chat reply names the failure
 * exactly: what failed, which step/tool, and the concrete
 * reason the system returned (the actual error text/state).
 * No generic cover lines. These pure composers are the seams
 * NovaChat's failure exits speak through, so the fixture
 * drives the exact shipped words:
 *  - [brainFailureLine] — the deciding brain's own error,
 *    carried into every fallback reply (before vc92
 *    fallbackPath received cloudErr and never used it: the
 *    actual failure was dropped and only canned fallback
 *    text spoke).
 *  - [capLine] — the round-cap stop: names HER looping
 *    (behaviour-failure naming, Fix 10 part 2) AND the last
 *    tool that ran with its result's own words.
 *  - [timeoutLine] — the deadline stop: the last step and
 *    what it actually returned.
 *  - [exceptionLine] — the catch-all, extended from the
 *    shipped e.message pattern: exception class + message,
 *    never a bare "null".
 * [clip] keeps a carried reason to one readable line: words
 * verbatim, whitespace collapsed, capped with an ellipsis
 * mark when cut — a cap is shown, never silent.
 *
 * BUILD 67 AMENDMENT (owner order 2026-11-23 23:43 EST):
 * the ANSWER surface no longer carries raw returned text —
 * [brainFailureLine], [capLine] and [timeoutLine] name the
 * failure by its class in her words, and the payload stays
 * in the journal / tool record. [exceptionLine] stands as
 * shipped: a crash tell is not a probe result, and its
 * class+message is the one exactness the owner has never
 * faulted. [clip] stands for the record surfaces that
 * still use it.
 */
object NovaFailureTell {

    fun clip(text: String, max: Int = 400): String {
        val t = text.trim().replace(Regex("\\s+"), " ")
        return if (t.length <= max) t else t.substring(0, max).trimEnd() + "…"
    }

    /** The deciding brain's failure, in her own words.
     *  BUILD 67 (owner order 2026-11-23 23:43 EST — "it has
     *  to stop showing code and doing this"): the raw error
     *  text the brain returned is NO LONGER carried into the
     *  chat answer. The failure is named by its class, in her
     *  words; the payload stays in the journal and the tool
     *  record, where it belongs. This supersedes the vc92
     *  Fix 10 carry for the ANSWER surface — exactness now
     *  lives in the records, plainness in the chat. */
    fun brainFailureLine(cloudErr: String): String {
        return if (cloudErr.isBlank()) {
            "My full brain failed on that one — it didn't answer, and no reason was returned."
        } else {
            "My full brain failed on that one — it answered with an error instead of a reply, so I worked with what I have here."
        }
    }

    /**
     * The round-cap stop (Fix 10 part 2 — behaviour-failure
     * naming): the looping is named as HERS, and the last
     * failure that burned the rounds is named by its class.
     * BUILD 67: the last tool's raw result text is no longer
     * quoted into the answer, and the tool is named by what
     * it was doing, never by its id (the steps item) — the
     * result's own words stay in the tool record.
     */
    fun capLine(rounds: Int, lastTool: String, lastResult: String): String {
        val last = if (lastResult.isBlank()) {
            "The last step I ran returned nothing I could use."
        } else {
            "The last step I ran hit the same wall instead of an answer."
        }
        return "I looped on that one — I went back and forth $rounds times instead of stopping sooner, and that's on me. $last What's done is in the steps above."
    }

    /** The deadline stop: the last step named by its doing,
     *  its outcome class in her words (BUILD 67: no raw
     *  returned text quoted). */
    fun timeoutLine(lastTool: String, lastResult: String): String {
        val last = if (lastResult.isBlank()) {
            "The last step returned nothing before the time ran out."
        } else {
            "The last step was still against its wall when the time ran out."
        }
        return "That ran past the time I give one job — I stopped there. $last What's done is in the steps above; ask me to continue and I will."
    }

    /** The catch-all exception line: class + message, exact. */
    fun exceptionLine(e: Throwable): String {
        val msg = e.message?.takeIf { it.isNotBlank() }
        val named = if (msg != null) "${e.javaClass.simpleName}: $msg" else e.javaClass.simpleName
        return "Something on this phone went wrong while I was answering: $named. Nothing was hidden — that's the whole of it."
    }
}

/**
 * NovaTurnWall — vc92 (owner device report 2026-11-19, from
 * v15.5.2 screenshots): she looped her tools against a
 * capability wall ("I went back and forth with my tools too
 * many times"). A capability wall is not an ordinary failure
 * a retry can fix — the permission is not granted, the
 * approval was refused, accessibility is off, her Linux is
 * not set up — so when a tool result IS one, the turn
 * stops: the wall is reported ONCE in plain words and no
 * further tool runs against it in that turn.
 *
 * This file is the pure seam (no Android, no store): the
 * classifier ([kindFor]) reads a tool result's own words, the
 * report ([reportFor]) is the one plain-words line the turn
 * ends with, and [Registry] is the per-turn record the chat
 * loop (NovaChat.runTurn) consults — the first note of a wall
 * returns true (report it), every later note of the same wall
 * in the same turn returns false (stay silent; the loop has
 * already ended the turn on the first).
 *
 * The classifier is deliberately narrow: it matches the
 * shipped result wordings of the walls themselves (the gate's
 * refusal texts, her Linux's state lines, the
 * accessibility-off lines), never a bare word like
 * "permission" in ordinary output — a successful result that
 * merely mentions a permission is not a wall.
 *
 * vc106 (v15.5.19) — two changes, both at this seam:
 *  - THE F2 CORRECTION, at root: the wall report carries
 *    the diagnosis itself — where the wall result already
 *    carries the diagnosed line, the report's wall part IS
 *    that line, verbatim, never a canned sentence that
 *    could contradict it.
 *  - THE PIVOT-CLASS SET: [isPivotClass] names the wall
 *    kinds the vc106 pivot applies to (design §4), and
 *    [pivotWallFor] / [pivotDirective] map a classified
 *    result to its NovaPivot reality-table row and compose
 *    the code-attached directive the chat loop hands the
 *    brain on the seam's one opening. Excluded, with reasons
 *    in the design: APPROVAL_REFUSED (his own refusal is
 *    never pivoted around), the deadline / round-cap /
 *    brain-error exits (not walls — they never reach this
 *    classifier), and BUILD_FAILED / BUILD_EMPTY (failures
 *    with their own chartered discipline, not walls).
 * vc107 (v15.5.20) — the outside builder's three wall
 * kinds retire with its bridge, and the inside engine's
 * own three take their place: LINUX_NOT_SET_UP and
 * LINUX_SETUP_FAILED (the engine ladder's readiness
 * walls), and LINUX_ENGINE_KILLED — the engine dying
 * mid-job (a build or command whose witnesses go stale
 * and silent: her process was stopped under the job).
 * The F2 correction carries over to all three: the
 * carried diagnosis is now the engine ladder's own line
 * (NovaLinuxCore.userText, embedded verbatim in the
 * doors' not-run / settled results), read by
 * [carriedLinuxLine].
 */
object NovaTurnWall {

    // Wall kinds (stable strings; the registry keys on them).
    const val ACCESSIBILITY_OFF: String = "accessibility-off"
    // Sharpening freeze (2026-11-22, defects (a)+(b)): the
    // hands are switched ON in the system but the service is
    // not connected (an update can leave it unbound) — a
    // distinct wall from OFF, with its own truthful report.
    const val HANDS_UNBOUND: String = "hands-unbound"
    // vc107: the outside builder's three walls (permission /
    // setting / missing app) collapse into her Linux's own
    // readiness walls — the Linux is inside the app, so the
    // only readiness walls are "not set up yet" and "its
    // self-test failed" — plus the engine-killed wall: her
    // process stopped mid-job, so the job died with it.
    const val LINUX_NOT_SET_UP: String = "linux-not-set-up"
    const val LINUX_SETUP_FAILED: String = "linux-setup-failed"
    // APP-BUILD lane (owner phone report 2026-11-23): the
    // ladder's two remaining readiness states join the wall
    // set. Before this, a shell/build result carrying
    // SETTING_UP or NO_ANSWER matched NO kindFor leg, so the
    // seam never fired and the brain retried against the wall
    // until the loop guard or the round cap burned the turn
    // — the on-phone "spinning on her tools" behind the
    // app-build defect. Both kinds are deliberately NOT
    // pivot-class (see PIVOT_CLASS): a setting-up Linux
    // finishes on its own and a silent probe re-probes when
    // due, so there is no owner road to offer — the first
    // hit settles canned, which is the anti-spin behaviour.
    const val LINUX_SETTING_UP: String = "linux-setting-up"
    const val LINUX_NO_ANSWER: String = "linux-no-answer"
    const val LINUX_ENGINE_KILLED: String = "linux-engine-killed"
    const val PERMISSION_DENIED: String = "permission-denied"
    const val PERMISSION_NOT_GRANTED: String = "permission-not-granted"
    const val APPROVAL_REFUSED: String = "approval-refused"
    const val BLOCKED: String = "blocked"
    // vc109: the picture door's no-key wall — the router's
    // own no-key line, returned by the generate_image tool
    // when no router key is saved.
    const val IMAGE_NO_ROUTE: String = "image-no-route"

    /**
     * Classify a tool result's text: the wall kind it hit, or
     * null when the result is not a capability wall (an
     * ordinary success or an ordinary, retryable failure).
     * Order matters: her Linux's specific wordings are read
     * before the generic permission wordings they also match.
     */
    fun kindFor(resultText: String): String? {
        if (resultText.isBlank()) return null
        val t = resultText.lowercase()
        // The router's no-key line (vc109): the distinctive
        // substring is produced only by the router's sync
        // leg as a brain error and, from vc109, as the
        // generate_image tool's no-key result — no other
        // tool result carries it. Read FIRST, before the
        // Linux, permission, approval and generic BLOCKED
        // legs below, so no broader wording can shadow it.
        if (t.contains("the router needs its openrouter key first")) {
            return IMAGE_NO_ROUTE
        }
        // Hands unbound (sharpening freeze, 2026-11-22,
        // defects (a)+(b)): the switch is ON but the service
        // is not connected — read BEFORE the off leg, because
        // the unbound lines speak of accessibility and of the
        // switch being on, and must never be read as OFF.
        if (t.contains("not connected") &&
            (t.contains("hands") || t.contains("accessibility"))
        ) return HANDS_UNBOUND
        // Accessibility: her hands are off — named with the
        // off/not-enabled truth, not a bare mention.
        // Sharpening freeze: her OWN shipped hands-off wordings
        // join the pattern set — "isn't turned on" (the
        // phone_hands HANDS_OFF_LINE and the bridge's needHands
        // line both use it) matched NO leg before this freeze,
        // so the wall never registered at the first hit and the
        // turn kept calling into it (his phone, 49: "I kept
        // going into a wall"). "hands are off" is the bridge
        // line's own opening.
        if (t.contains("accessibility") &&
            (t.contains("accessibility is off") || t.contains("accessibility off") ||
                t.contains("not enabled") || t.contains("isn't on") ||
                t.contains("is not on") || t.contains("turn on accessibility") ||
                t.contains("enable accessibility") || t.contains("isn't turned on") ||
                t.contains("is not turned on") || t.contains("hands are off"))
        ) return ACCESSIBILITY_OFF
        // Her Linux's own state lines (NovaLinuxCore
        // .userText, carried verbatim in shell/build results).
        if (t.contains("linux isn't set up") || t.contains("linux is not set up")) {
            return LINUX_NOT_SET_UP
        }
        if (t.contains("didn't pass its self-test") || t.contains("did not pass its self-test")) {
            return LINUX_SETUP_FAILED
        }
        // APP-BUILD lane: the ladder's two transient states,
        // in the ladder's own words (NovaLinuxCore.userText,
        // carried verbatim in the doors' not-run results —
        // "Not run: her Linux is setting up…", "Not run: her
        // Linux hasn't answered yet"). Read after the two
        // standing Linux legs above and before the engine-
        // killed leg: none of these wordings contains an
        // earlier leg's pattern, so no shipped classification
        // moves.
        if (t.contains("linux is setting up")) {
            return LINUX_SETTING_UP
        }
        if (t.contains("linux hasn't answered") || t.contains("linux has not answered") ||
            t.contains("linux hasn't answered yet") || t.contains("linux has not answered yet")
        ) {
            return LINUX_NO_ANSWER
        }

        // The engine killed mid-job: the job classifiers'
        // own words (NovaLinuxCore.classifyJob /
        // classifyTerm KILLED details, the BUILD_KILLED
        // state line, and the shell result's killed leg).
        if (t.contains("build was stopped by the phone") ||
            t.contains("was killed before it finished") ||
            (t.contains("most likely stopped") &&
                (t.contains("mid-build") || t.contains("mid-command") || t.contains("mid-job")))
        ) return LINUX_ENGINE_KILLED
        // Generic permission walls.
        if (t.contains("permission denied") || t.contains("permission was denied")) {
            return PERMISSION_DENIED
        }
        if (t.contains("not granted") || t.contains("not been granted")) {
            return PERMISSION_NOT_GRANTED
        }
        // The approvals gate (NovaGate): the owner declined,
        // or the cap stands at Never — retrying the same act
        // in the same turn only asks again / fails again.
        if (t.contains("not approved") || t.contains("wasn't approved") ||
            t.contains("was not approved") || t.contains("set to never on this phone")
        ) return APPROVAL_REFUSED
        // An outright block, in the result's own words — the
        // block must be the result's verdict ("was blocked",
        // "is blocked", a leading "Blocked"), never a bare
        // mention inside ordinary output.
        if (t.contains("was blocked") || t.contains("is blocked") ||
            t.startsWith("blocked") || t.contains("blocked —") || t.contains("blocked:")
        ) return BLOCKED
        return null
    }

    /** The ONE plain-words report for a wall kind — the line
     *  the turn ends with. It names the wall and the one next
     *  step, and says she stopped (never a silent halt, never
     *  a retry promise).
     *  vc92 Fix 10 carried the tool result's own words into
     *  the report ("What the system said: …"). BUILD 67
     *  (owner order 2026-11-23 23:43 EST, pasting exactly
     *  that sentence from his phone: "it has to stop showing
     *  code and doing this") SUPERSEDES the carry for the
     *  answer surface: a turn's answer never carries raw
     *  system/tool output — not quoted, not as code. The
     *  report is the wall in ONE plain line in her own words
     *  (reportBase — her canonical lines, incl. the ladder's
     *  own userText line woven in as her sentence, never
     *  quoted as system speech) plus the pivot/next-step the
     *  base already names. [detail] still feeds the F2
     *  carried-diagnosis read inside reportBase; it is never
     *  quoted. [workedInto] is Fix 10's behaviour-failure
     *  naming: when she had already spent rounds/calls
     *  working into this wall, the report names that as
     *  hers. */
    fun reportFor(kind: String, detail: String = "", workedInto: Boolean = false): String {
        val base = reportBase(kind, detail)
        return if (workedInto) {
            "I kept going into a wall on that one — that's on me, I should have stopped sooner. $base"
        } else {
            base
        }
    }

    /**
     * vc106 F2, vc107 form: the engine ladder's own line a
     * wall result already carries, if any — the shell-tool
     * and door roads embed NovaLinuxCore.userText(state) in
     * their not-run results, so the diagnosis is IN the
     * result's own words; the seam only has to stop
     * discarding it. Matched on whitespace-collapsed text
     * against the ladder's wall-state lines (NOT_SET_UP /
     * SETUP_FAILED / BUILD_KILLED — the states these wall
     * kinds are made of). Null when the result carries no
     * diagnosis.
     */
    fun carriedLinuxLine(detail: String): String? {
        if (detail.isBlank()) return null
        val collapsed = detail.replace(Regex("\\s+"), " ")
        val folded = collapsed.lowercase()
        for (state in listOf(
            NovaLinuxCore.BuilderState.NOT_SET_UP,
            NovaLinuxCore.BuilderState.SETUP_FAILED,
            NovaLinuxCore.BuilderState.BUILD_KILLED,
            // APP-BUILD lane: the two transient states carry
            // their ladder lines the same way, so the new
            // kinds' reports speak the diagnosis verbatim.
            NovaLinuxCore.BuilderState.SETTING_UP,
            NovaLinuxCore.BuilderState.NO_ANSWER
        )) {
            val line = NovaLinuxCore.userText(state)
            // Case-folded: the doors embed the ladder line
            // mid-sentence with its first letter lowered
            // ("Not run: her Linux isn't set up yet…"), so an
            // exact-case match would miss the very results
            // this seam exists for. The CANONICAL line is
            // what returns — the report speaks it verbatim.
            if (folded.contains(line.lowercase())) return line
        }
        return null
    }

    /** The ladder state a wall result carries, if any —
     *  [carriedLinuxLine] read back as its BuilderState. */
    fun carriedLinuxState(detail: String): NovaLinuxCore.BuilderState? {
        val line = carriedLinuxLine(detail) ?: return null
        return NovaLinuxCore.BuilderState.values().firstOrNull { NovaLinuxCore.userText(it) == line }
    }

    private fun reportBase(kind: String, detail: String = ""): String = when (kind) {
        ACCESSIBILITY_OFF ->
            "I stopped on that one: accessibility is off on this phone, so my hands can't tap or type. Say the word and I'll open the Accessibility Settings page for you — the switch tap itself is yours, because Android keeps that tap for you. Ask me again once it's on — I won't keep retrying against that wall."
        HANDS_UNBOUND ->
            "I stopped on that one: your switch for my hands is on, but Android hasn't connected them — an update can leave them that way, and retrying won't change it. Say the word and I'll open the Accessibility page for you; one off-and-on of the switch reconnects me. I won't keep retrying against that wall."
        LINUX_NOT_SET_UP -> {
            // vc107 F2 carry-over (see the file header):
            // where the result carries the ladder's own
            // line, the report's wall part IS that line,
            // verbatim. Where none is carried, the base
            // names the wall and the one next step — the
            // setup is hers to run, inside this app.
            val carried = carriedLinuxLine(detail)
            if (carried != null) {
                "I stopped on that one: $carried — so nothing can run in the builder. Ask me \u201cphone builder status\u201d and I'll drive the setup from here — the whole setup lives inside this app and is mine to run. I won't keep retrying against that wall."
            } else {
                "I stopped on that one: my Linux isn't set up yet, so nothing can run in the builder. Ask me \u201cphone builder status\u201d and I'll drive the setup from here — the whole setup lives inside this app and is mine to run. I won't keep retrying against that wall."
            }
        }
        LINUX_SETUP_FAILED -> {
            val carried = carriedLinuxLine(detail)
            if (carried != null) {
                "I stopped on that one: $carried — so the builder can't run yet. Ask me \u201cphone builder status\u201d and I'll set it up again from here and name the step that failed. I won't keep retrying against that wall."
            } else {
                "I stopped on that one: my Linux didn't pass its self-test, so the builder can't run yet. Ask me \u201cphone builder status\u201d and I'll set it up again from here and name the step that failed. I won't keep retrying against that wall."
            }
        }
        LINUX_ENGINE_KILLED -> {
            val carried = carriedLinuxLine(detail)
            if (carried != null) {
                "I stopped on that one: $carried — the engine died under that job, so the run is gone. Its log is in my Linux's jobs folder; ask me \u201cphone builder status\u201d and I'll read where things stand, and we can run it again from there. I won't keep retrying against that wall."
            } else {
                "I stopped on that one: the phone stopped my engine mid-job, so that run is gone. Its log is in my Linux's jobs folder; ask me \u201cphone builder status\u201d and I'll read where things stand, and we can run it again from there. I won't keep retrying against that wall."
            }
        }
        PERMISSION_DENIED ->
            "I stopped on that one: a permission was denied, so that action can't run on this phone as things stand. I won't keep retrying against that wall — grant the permission and ask me again."
        PERMISSION_NOT_GRANTED ->
            "I stopped on that one: a permission that action needs isn't granted on this phone. I won't keep retrying against that wall — grant it and ask me again."
        APPROVAL_REFUSED ->
            "I stopped on that one: that action wasn't approved, so nothing ran. I won't ask again or retry it in this turn — say the word when you want me to run it."
        IMAGE_NO_ROUTE ->
            "The router still can't run — its built-in key isn't being accepted right now, so I still can't make that picture. A new build carrying a working key is the fix; there's no key for you to add."
        LINUX_SETTING_UP -> {
            // APP-BUILD lane: setup is already running and
            // finishes on its own — the report names the
            // state and the one next step (ask again once it
            // lands), and she stops instead of retrying into
            // a state that only time clears.
            val carried = carriedLinuxLine(detail)
            if (carried != null) {
                "I stopped on that one: $carried — the setup is already running and it finishes on its own, so nothing can run in the builder until it lands. Ask me again in a little while and I'll read its state here. I won't keep retrying against that wall."
            } else {
                "I stopped on that one: my Linux is setting up right now — the setup is already running and it finishes on its own, so nothing can run in the builder until it lands. Ask me again in a little while and I'll read its state here. I won't keep retrying against that wall."
            }
        }
        LINUX_NO_ANSWER -> {
            val carried = carriedLinuxLine(detail)
            if (carried != null) {
                "I stopped on that one: $carried — my Linux didn't answer my probe, so I can't say the builder can run, and I won't guess. Ask me “phone builder status” in a moment and I'll probe again and read its answer here. I won't keep retrying against that wall."
            } else {
                "I stopped on that one: my Linux hasn't answered my probe yet, so I can't say the builder can run, and I won't guess. Ask me “phone builder status” in a moment and I'll probe again and read its answer here. I won't keep retrying against that wall."
            }
        }

        else ->
            "I stopped on that one: that action is blocked on this phone as things stand, and retrying won't change it. I stopped rather than loop against that wall — ask me again once it's cleared."
    }

    // ------------------------------------------------------------
    // vc106: the pivot-class set and the seam's one opening
    // ------------------------------------------------------------

    /** The wall kinds the vc106 pivot applies to (design §4):
     *  every owner-facing blocked outcome where he gave her
     *  something or a documented road exists. APPROVAL_REFUSED
     *  is deliberately absent — his own refusal via NovaGate
     *  is never pivoted around. LINUX_SETTING_UP and
     *  LINUX_NO_ANSWER (APP-BUILD lane) are deliberately
     *  absent too — both clear with time and a re-probe, not
     *  with any road she could offer him, so their first hit
     *  settles canned and the turn stops instead of spinning. Whether a hit of a pivot-class
     *  kind actually pivots is decided by [pivotWallFor]: a
     *  kind pivots only when the result maps to a reality-
     *  table row (a Linux result pivots on its kind — the
     *  engine ladder is the diagnosis; a BLOCKED result
     *  pivots on the documented rows its own words name). */
    private val PIVOT_CLASS: Set<String> = setOf(
        ACCESSIBILITY_OFF, HANDS_UNBOUND, LINUX_NOT_SET_UP, LINUX_SETUP_FAILED,
        LINUX_ENGINE_KILLED, PERMISSION_DENIED, PERMISSION_NOT_GRANTED, BLOCKED,
        IMAGE_NO_ROUTE
    )

    /** Whether [kind] is pivot-class (design §4's named set). */
    fun isPivotClass(kind: String): Boolean = kind in PIVOT_CLASS

    /**
     * The NovaPivot reality-table row a classified wall result
     * maps to, or null when this hit does not pivot:
     *  - The three Linux kinds map to their own inside-
     *    engine rows (vc107): not-set-up, setup-failed, and
     *    engine-killed. The ladder state IS the diagnosis —
     *    no carried-diagnosis gate stands in front of them.
     *  - The permission-denied family maps to the one family
     *    row; accessibility-off is the hands-off row, and
     *    hands-unbound (switch on, service not connected —
     *    sharpening freeze) maps to the same row: the hands
     *    can't run either way, and the alternative offered is
     *    the same settings page.
     *  - BLOCKED maps on the result's own words: the
     *    flashlight / dictation / screenshot absences name
     *    their rows; the terminal toggle BLOCKED names the
     *    helper-down row ONLY when its own evidence carries
     *    no "Direct route:" append (the direct route was
     *    never attempted — the evidence gate of fixture F3),
     *    and the any-kind row when it does. Any other BLOCKED
     *    text names no documented row and does not pivot here.
     */
    fun pivotWallFor(kind: String, resultText: String): NovaPivot.Wall? {
        if (!isPivotClass(kind)) return null
        return when (kind) {
            IMAGE_NO_ROUTE -> NovaPivot.Wall.IMAGE_NO_ROUTE
            LINUX_NOT_SET_UP -> NovaPivot.Wall.LINUX_NOT_SET_UP
            LINUX_SETUP_FAILED -> NovaPivot.Wall.LINUX_SETUP_FAILED
            LINUX_ENGINE_KILLED -> NovaPivot.Wall.LINUX_ENGINE_KILLED
            ACCESSIBILITY_OFF -> NovaPivot.Wall.HANDS_OFF
            HANDS_UNBOUND -> NovaPivot.Wall.HANDS_OFF
            PERMISSION_DENIED, PERMISSION_NOT_GRANTED -> NovaPivot.Wall.PERMISSION_DENIED
            BLOCKED -> {
                val t = resultText.lowercase()
                when {
                    t.contains("no flashlight") -> NovaPivot.Wall.FLASHLIGHT_ABSENT
                    t.contains("speech-recognition") || t.contains("dictation is not possible") ->
                        NovaPivot.Wall.DICTATION_ABSENT
                    t.contains("screenshots through accessibility need android 11") ->
                        NovaPivot.Wall.SCREENSHOT_UNSUPPORTED
                    t.contains("i tried every tile attempt") ->
                        if (t.contains("direct route:")) NovaPivot.Wall.TOGGLE_BLOCKED
                        else NovaPivot.Wall.TOGGLE_BLOCKED_HELPER_DOWN
                    else -> null
                }
            }
            else -> null
        }
    }

    /**
     * The pivot directive the chat loop attaches to a wall
     * result when the seam opens (design §3.3): the wall kind,
     * the wall's reality-table entries VERBATIM from
     * NovaPivot, and the duty in one line. The brain composes
     * the pivot in her voice from this — the genuine read is
     * hers to do with her tools; code attaches only what the
     * table documents, so an unlisted cure is never invented.
     * Where the table's goal-oriented form adds entries,
     * those ride
     * too, each marked with its condition, so the brain offers
     * them only when the condition holds. Null when this hit
     * does not pivot (see [pivotWallFor]).
     */
    fun pivotDirective(kind: String, resultText: String): String? {
        val wall = pivotWallFor(kind, resultText) ?: return null
        val base = NovaPivot.alternativesFor(wall)
        val goalOnly = NovaPivot.alternativesFor(wall, goalOriented = true)
            .filter { it !in base }
        val sb = StringBuilder()
        sb.append("[PIVOT — attached by code, not written by the owner] ")
        sb.append("That result hit a wall (wall kind: $kind). ")
        if (base.isEmpty() && goalOnly.isEmpty()) {
            sb.append("My pivot table documents NO alternative for this wall. ")
        } else {
            sb.append("The alternatives my own documents back for this wall, verbatim from my pivot table: ")
            val named = base.map { "“$it”" } +
                goalOnly.map { "“$it” (only when his goal is to build or run something)" }
            sb.append(named.joinToString("; ")).append(". ")
        }
        val nearest = NovaPivot.nearestTrueThingFor(wall)
        if (nearest != null) {
            sb.append("The nearest true thing, to state plainly if I name it: “$nearest” ")
        }
        if (base.isEmpty() && goalOnly.isEmpty() && nearest != null) {
            // Genuine NONE walls (design §3.1 / fixture F5's
            // shape): the duty must NOT tell her to offer
            // alternatives as a question — there are none, and
            // a faked question would invent a choice. She says
            // so plainly and names the nearest true thing as a
            // statement.
            sb.append(
                "Pivot duty: name the wall in one line; read or search what he gave me with my tools before suggesting anything; " +
                    "then say plainly that my documents name no other road for this wall and name the nearest true thing above as a statement" +
                    " — do not dress a choice up as a question where there is none, never invent a cure, and never re-promise what the wall ruled out."
            )
        } else if (base.isEmpty() && goalOnly.isEmpty()) {
            // The table adds nothing, but this wall is not a
            // NONE row: its road already rides in the wall
            // result's own narration. The duty closes on that road
            // rather than denying one exists.
            sb.append(
                "Pivot duty: name the wall in one line; read or search what he gave me with my tools before suggesting anything; " +
                    "then close on the next step the wall result itself already names — my pivot table adds no alternative for this wall, so never invent another cure, and never re-promise what the wall ruled out."
            )
        } else {
            sb.append(
                "Pivot duty: name the wall in one line; read or search what he gave me with my tools before suggesting anything; " +
                    "then offer only the attached alternatives, as a question in my own voice — never invent another cure, and never re-promise what the wall ruled out."
            )
        }
        return sb.toString()
    }

    /**
     * The per-turn wall registry: which walls this turn has
     * already reported. [note] returns true exactly once per
     * wall kind (the caller reports and ends the turn then);
     * a repeat note returns false. Cleared at turn start.
     */
    class Registry {
        private val seen = mutableSetOf<String>()

        fun note(kind: String): Boolean = seen.add(kind)

        fun has(kind: String): Boolean = kind in seen

        fun count(): Int = seen.size

        fun clear() {
            seen.clear()
        }
    }

    // ------------------------------------------------------------
    // BUILD 67: ONE-AND-STOP — the cross-turn park
    // ------------------------------------------------------------

    /**
     * The park (owner order 2026-11-23 23:43 EST; charter
     * DEFECT-raw-system-text-wall-loop item 1): after a probe
     * fails ONCE in a job, the probe PARKS. A later turn that
     * would hit the same probe (same wall kind + same tool)
     * does not re-probe and does not re-narrate the wall: the
     * turn renders the ONE park line — the named missing
     * thing plus "ask me again and I'll probe" — and stops.
     * The park clears only on his word: a message that names
     * the probe's subject again (for her Linux, the standing
     * re-ask "phone builder status"; for a permission, the
     * permission itself), or any plain retry word ("try
     * again", "probe again", "retry", "check again").
     *
     * Pure over the chat record's `wallPark` array — entries
     * {probe, kind, ts} — so the fixture drives the exact
     * shipped decisions. The array rides the chat object,
     * beside the rest of the chat's standing state.
     */
    object WallPark {

        /** The probe identity: wall kind + the tool that hit it. */
        fun probeKey(kind: String, tool: String): String =
            kind + "|" + tool.trim().lowercase()

        /** The subject words that name a kind's probe in his
         *  own messages — his naming the subject again is his
         *  word to re-probe. */
        fun subjectWordsFor(kind: String): List<String> = when (kind) {
            LINUX_NOT_SET_UP, LINUX_SETUP_FAILED, LINUX_ENGINE_KILLED,
            LINUX_SETTING_UP, LINUX_NO_ANSWER ->
                listOf("linux", "builder", "phone builder status")
            ACCESSIBILITY_OFF, HANDS_UNBOUND ->
                listOf("accessibility", "hands")
            PERMISSION_DENIED, PERMISSION_NOT_GRANTED ->
                listOf("permission")
            APPROVAL_REFUSED ->
                listOf("approve", "approval")
            IMAGE_NO_ROUTE ->
                listOf("picture", "image", "router")
            else -> listOf("wall", "blocked")
        }

        /** His plain retry words — any of them clears every park. */
        private val RETRY_WORDS: List<String> = listOf(
            "try again", "probe again", "retry", "check again", "run it again", "go again"
        )

        /** True when [probe] already stands parked in [park]. */
        fun isParked(park: JSONArray, kind: String, tool: String): Boolean {
            val key = probeKey(kind, tool)
            for (i in 0 until park.length()) {
                if (park.optJSONObject(i)?.optString("probe") == key) return true
            }
            return false
        }

        /** Park [probe]: returns the updated array (a probe
         *  already parked is not duplicated). */
        fun note(park: JSONArray, kind: String, tool: String, nowMs: Long): JSONArray {
            if (isParked(park, kind, tool)) return park
            val out = JSONArray()
            for (i in 0 until park.length()) park.optJSONObject(i)?.let { out.put(it) }
            out.put(
                org.json.JSONObject()
                    .put("probe", probeKey(kind, tool))
                    .put("kind", kind)
                    .put("ts", nowMs)
            )
            return out
        }

        /** His word clears parks: a retry word clears all; a
         *  subject word clears that kind's parks. Returns the
         *  surviving array. */
        fun clearedBy(park: JSONArray, userText: String): JSONArray {
            val t = userText.lowercase()
            if (RETRY_WORDS.any { t.contains(it) }) return JSONArray()
            val out = JSONArray()
            for (i in 0 until park.length()) {
                val e = park.optJSONObject(i) ?: continue
                val kind = e.optString("kind")
                val named = subjectWordsFor(kind).any { t.contains(it) }
                if (!named) out.put(e)
            }
            return out
        }

        /** The named missing thing for a kind, in her words —
         *  the park line names it, never the raw result. */
        fun missingThingFor(kind: String): String = when (kind) {
            LINUX_NOT_SET_UP -> "my Linux set up"
            LINUX_SETUP_FAILED -> "my Linux passing its self-test"
            LINUX_ENGINE_KILLED -> "my Linux running"
            LINUX_SETTING_UP -> "my Linux finished setting up"
            LINUX_NO_ANSWER -> "an answer from my Linux"
            ACCESSIBILITY_OFF, HANDS_UNBOUND -> "my hands connected"
            PERMISSION_DENIED, PERMISSION_NOT_GRANTED -> "that permission granted"
            APPROVAL_REFUSED -> "your go-ahead"
            IMAGE_NO_ROUTE -> "the router's key working"
            else -> "that block cleared"
        }

        /** THE PARK LINE — the whole of what a parked probe
         *  renders: one line, the named missing thing, the
         *  re-ask. No wall narration, no system text. */
        fun parkLineFor(kind: String): String =
            "Still parked on that one — what's missing is ${missingThingFor(kind)}, and retrying won't change it. Ask me again and I'll probe."

        /** The parked kind standing against [tool], if any —
         *  the funnel's pre-execution read: a tool with a
         *  parked probe never runs again until his word
         *  clears the park. */
        fun parkedKindForTool(park: JSONArray, tool: String): String? {
            val t = tool.trim().lowercase()
            for (i in 0 until park.length()) {
                val e = park.optJSONObject(i) ?: continue
                val probe = e.optString("probe")
                if (probe.substringAfter('|', "") == t) return e.optString("kind").ifEmpty { null }
            }
            return null
        }

        /** The funnel refusal text for a parked probe: a
         *  not-run result whose own words classify back to
         *  [kind] at NovaTurnWall.kindFor, so the standing
         *  wall seam settles the turn with the park line —
         *  the refusal rides the shipped road, no new exit. */
        fun refusalTextFor(kind: String): String = when (kind) {
            LINUX_NOT_SET_UP -> "Not run: her Linux isn't set up yet — this probe is parked until he asks again."
            LINUX_SETUP_FAILED -> "Not run: her Linux didn't pass its self-test — this probe is parked until he asks again."
            LINUX_ENGINE_KILLED -> "Not run: the build was stopped by the phone — this probe is parked until he asks again."
            LINUX_SETTING_UP -> "Not run: her Linux is setting up — this probe is parked until he asks again."
            LINUX_NO_ANSWER -> "Not run: her Linux hasn't answered yet — this probe is parked until he asks again."
            ACCESSIBILITY_OFF -> "Not run: accessibility is off on this phone — this probe is parked until he asks again."
            HANDS_UNBOUND -> "Not run: my hands are not connected — this probe is parked until he asks again."
            PERMISSION_DENIED -> "Not run: permission denied — this probe is parked until he asks again."
            PERMISSION_NOT_GRANTED -> "Not run: that permission has not been granted — this probe is parked until he asks again."
            APPROVAL_REFUSED -> "Not run: that action was not approved — this probe is parked until he asks again."
            IMAGE_NO_ROUTE -> "Not run: the router needs its openrouter key first — this probe is parked until he asks again."
            else -> "Blocked: this probe is parked until he asks again."
        }
    }
}
