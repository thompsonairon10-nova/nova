package com.nova.agent

/**
 * NovaMausRoomWork — the group room's WORK TALK with Maus
 * (Maus charter §3 + §4 Build B; lane vc220, dissolved into
 * the ONE build vc218 by the owner's merge order 2026-12-02
 * 07:33 EST).
 *
 * The room is the road (his settlement, 2026-12-02 06:19 EST:
 * "Put maus in the group and message pc"). Build A seats Maus
 * in NovaGroupChat; 127 builds the room whole. This file is
 * the work road's voice in that room — PURE COMPOSERS plus the
 * sink contract, so the room file itself is joined once, at
 * the combine, and not cut by three lanes at once.
 *
 * THE HONESTY RULE, carried from the room's own construction:
 * every line composed here is a NOVA line — her report of her
 * own work-road acts (a deploy, a refusal, a lifecycle verb, a
 * stop). A "maus" line can only ever arrive from the host
 * through Build A's seat receive path; nothing in this file
 * authors one, and the sink below has no seat but hers.
 *
 * What the room hears about the work road, and only that:
 *  - a deployment's receipt — what was sent, and what stands
 *    as HIS to set in the host app (named, never hidden);
 *  - a deployment's failure, with its reason;
 *  - a lifecycle act that landed, or its honest refusal
 *    (pause/resume have no verb — the room hears that plainly);
 *  - a STOP over a deployed bot, fired and failed named;
 *  - a Bot API key stored or refused — the bot and the policy
 *    named, the key itself NEVER in the room.
 */
object NovaMausRoomWork {

    /** The sink the room provides at the combine: her line,
     *  posted as speaker "nova" in NovaGroupChat. There is
     *  deliberately no second method — this road cannot post
     *  as any other speaker. */
    interface RoomWorkSink {
        fun postNovaLine(text: String)
    }

    fun deployReceiptLine(r: NovaMausWork.DeployReceipt): String {
        val base = "Deployed '${r.botName}' to Maus — it stands on the PC (bot ${r.botId}), " +
            "verified: ${r.verifyNote}. Sent: ${r.sentFields.joinToString(", ")}."
        if (r.hostAppOnly.isEmpty()) return base
        return base + " His to set in the host app: " +
            r.hostAppOnly.joinToString("; ") { "${it.field} — ${it.reason}" } + "."
    }

    fun deployFailureLine(botName: String, why: String): String =
        "The deploy of '$botName' to Maus did not land: $why"

    fun lifecycleLine(intent: NovaMausWork.LifecycleIntent, botName: String, outcome: NovaMausWork.LifecycleOutcome): String =
        when (outcome) {
            is NovaMausWork.LifecycleOutcome.Landed ->
                "Maus bot '$botName': $intent — ${outcome.lands}."
            is NovaMausWork.LifecycleOutcome.Refused ->
                "Maus bot '$botName': $intent did not land: ${outcome.why}"
        }

    fun stopLine(botName: String, outcome: NovaMausWork.StopOutcome): String {
        val fired = if (outcome.fired.isEmpty()) "nothing stood to fire"
            else "fired: ${outcome.fired.joinToString(", ")}"
        val failed = if (outcome.failed.isEmpty()) ""
            else " Failed: ${outcome.failed.joinToString(", ")}."
        return "STOP for Maus bot '$botName' — $fired.$failed"
    }

    fun botKeyStoredLine(botName: String): String =
        "A confined-only Bot API key for Maus bot '$botName' is in my vault — the key itself is shown nowhere, and this road takes no 'Acts as me' keys."

    fun botKeyRefusedLine(botName: String, why: String): String =
        "I refused the Bot API key handed over for '$botName': $why"

    fun threadLine(botName: String, outcome: NovaMausWork.ThreadOutcome): String =
        when (outcome) {
            is NovaMausWork.ThreadOutcome.Replied ->
                "Maus bot '$botName' answered through its Bot API door: ${outcome.reply}"
            is NovaMausWork.ThreadOutcome.Pending ->
                if (outcome.status == "needs_approval")
                    "Maus bot '$botName' is waiting on an approval — that answer is yours, in the host app or the room; I never answer it for you."
                else
                    "Maus bot '$botName' is working on it through its Bot API door."
            is NovaMausWork.ThreadOutcome.Refused ->
                "The Bot API call to '$botName' did not land: ${outcome.why}"
        }
}
