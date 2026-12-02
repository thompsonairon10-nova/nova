package com.nova.agent

import org.json.JSONObject

/**
 * Vc102ScopeCFixture — host proof for vc102 Scope C (owner
 * order 2026-11-19 16:26 EST: "if the app close and I open
 * back up it should be a review sitting on top of the chat
 * bar for me to pull up the card").
 *
 * The store seam is NovaPending (one stored pending item on
 * a settings-shaped JSONObject: set / replace / clear /
 * read); the card seam is NovaPendingCard.cardModel (the
 * pull-up card that sits ON TOP OF the chat bar — the chat
 * bar never moves). Pinned here:
 *
 *  - a fresh store reads null, and no pending item renders
 *    no card;
 *  - applySet stores the item and read() returns it whole
 *    (kind, title, body, sinceMs);
 *  - a second applySet REPLACES — still one item, the new
 *    kind/title — it never duplicates;
 *  - applyClear clears it, and read() is null again;
 *  - the standing tenant (kind "direct-pairing", vc103)
 *    renders a visible card whose action is "Open".
 *
 * vc107 ONE-LEG SURGERY (pre-freeze, design §6): the
 * Scope B tenant leg (kind "termux-permission", action
 * "Sort it now") is RETIRED with its subject — vc107
 * deletes NovaPermDoor and the Termux tenant entire
 * (W3a §5); NovaPendingCard now renders "Open" for every
 * kind. The leg is re-pointed at the standing tenant,
 * NovaChatDoors' direct-pairing item; the store legs
 * (set/replace/clear/read) stand verbatim.
 *
 * Usage: Vc102ScopeCFixture
 */
object Vc102ScopeCFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) println("PASS $name") else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val json = JSONObject()
        check("vc102 scopeC: a fresh store reads null", NovaPending.read(json) == null)
        check(
            "vc102 scopeC: no pending item renders no card",
            !NovaPendingCard.cardModel(null).visible
        )

        NovaPending.applySet(
            json, "direct-pairing", "Desktop pairing",
            "A desktop is waiting to pair — open the connection page to finish.",
            1700000000000L
        )
        val first = NovaPending.read(json)
        check(
            "vc102 scopeC: applySet then read returns the item whole",
            first != null && first.kind == "direct-pairing" &&
                first.title == "Desktop pairing" &&
                first.body == "A desktop is waiting to pair — open the connection page to finish." &&
                first.sinceMs == 1700000000000L
        )

        NovaPending.applySet(
            json, "direct-pairing", "Desktop pairing — still waiting",
            "Updated body.", 1700000001000L
        )
        val second = NovaPending.read(json)
        check(
            "vc102 scopeC: a second applySet replaces — still one item, the new title",
            second != null && second.kind == "direct-pairing" &&
                second.title == "Desktop pairing — still waiting" &&
                second.body == "Updated body." && second.sinceMs == 1700000001000L
        )

        val model = NovaPendingCard.cardModel(second)
        check("vc102 scopeC: the direct-pairing pending item renders a visible card", model.visible)
        check("vc102 scopeC: the card's action is \"Open\" (vc107: every kind renders Open — the Termux tenant's \"Sort it now\" label retired with the tenant)", model.actionLabel == "Open")

        NovaPending.applyClear(json)
        check("vc102 scopeC: applyClear then read is null again", NovaPending.read(json) == null)
        check(
            "vc102 scopeC: after the clear, no card renders",
            !NovaPendingCard.cardModel(NovaPending.read(json)).visible
        )

        if (failures > 0) {
            println("VC102-SCOPEC: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
        println("VC102-SCOPEC: ALL PASS")
    }
}
