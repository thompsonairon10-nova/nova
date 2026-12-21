package com.nova.agent

import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The Book's chat cards.
 *
 * NovaBookLines is the ONE line-shaping seam for the
 * book: the Book tab page and the chat card both consume
 * these lines and neither shapes a line privately, so a
 * card in chat and the tab can never disagree (the parity
 * gate pins exactly that). The seam is pure — org.json and
 * java.* only, no Android types — and deterministic: the
 * same store state shapes the same strings, every time.
 * All record reads go through NovaBook's seams over the
 * one store; there is no second copy of any record here.
 *
 * NovaBookCard is the renderer: it builds the card View at
 * render time from the LIVE store through the seam. The
 * rider on the message is a reference only —
 * {card: "customer"|"record"|"pipeline"|"due",
 *  customerId: String?} — never a snapshot, so a book
 * mutation re-renders an old card in the thread with the
 * record as it now stands.
 */

/**
 * The card renderer (the connect / calendar card family
 * chrome: a flatCard surface, NovaUi.text rows). The card
 * is shaped AT RENDER TIME from the live store through
 * NovaBookLines — the rider carries only the reference
 * ({card, customerId?}), so the card can never disagree
 * with the tab. A rider naming a customer that no longer
 * exists renders one honest line — never a crash.
 */
object NovaBookCard {

    fun cardView(act: NovaMainActivity, rider: JSONObject): View {
        val t = act.theme
        val wrap = LinearLayout(act)
        wrap.orientation = LinearLayout.VERTICAL
        wrap.setPadding(NovaUi.dp(act, 12), NovaUi.dp(act, 10), NovaUi.dp(act, 12), NovaUi.dp(act, 12))
        val lp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        lp.topMargin = NovaUi.dp(act, 6)
        wrap.layoutParams = lp

        val card = rider.optString("card", "")
        val title = when (card) {
            "customer" -> "Book — Customer"
            "record" -> "Book — Record"
            "pipeline" -> "Book — Pipeline"
            "due" -> "Book — Due today"
            "duplicate" -> "Book — Possible duplicate"
            else -> "Book"
        }
        wrap.addView(NovaUi.text(act, title, 14f, NovaTheme.chatInk(), bold = true))

        val lines: List<String> = when (card) {
            "customer", "record", "duplicate" -> {
                val id = rider.optString("customerId", "")
                val record = if (id.isEmpty()) null else try {
                    NovaBook.customerById(id)
                } catch (e: Exception) {
                    null
                }
                if (record == null) {
                    listOf("That record is no longer in the book")
                } else if (card == "customer") {
                    NovaBookLines.customerLines(record)
                } else if (card == "duplicate") {
                    NovaBookLines.duplicateLines(record)
                } else {
                    NovaBookLines.recordLines(record, full = false)
                }
            }
            "pipeline" -> NovaBookLines.pipelineLines()
            "due" -> NovaBookLines.dueLines(System.currentTimeMillis())
            else -> listOf("That book card is no longer available")
        }
        for ((i, line) in lines.withIndex()) {
            val v = NovaUi.text(act, line, 12.5f, if (i == 0 && (card == "customer" || card == "record")) t.text else t.muted)
            v.setPadding(0, NovaUi.dp(act, 3), 0, 0)
            wrap.addView(v)
        }
        if (card == "duplicate") {
            // The decision buttons (design §3.3): Merge
            // folds the other record into this one through
            // NovaBook.mergeCustomers — his word, on the
            // card; Keep both leaves both records standing
            // and says so in the thread.
            val id = rider.optString("customerId", "")
            val pair = try {
                NovaBook.duplicatePairs().firstOrNull {
                    it.first.optString("id", "") == id || it.second.optString("id", "") == id
                }
            } catch (e: Exception) {
                null
            }
            if (pair != null) {
                val other = if (pair.first.optString("id", "") == id) pair.second else pair.first
                val otherId = other.optString("id", "")
                NovaScreens.actionButton(act, wrap, "Merge into this record") {
                    val ok = try {
                        NovaBook.mergeCustomers(id, otherId)
                    } catch (e: Exception) {
                        false
                    }
                    NovaChat.appendMessage(
                        "note",
                        if (ok) "Merged — that record was folded into this one, and the merge is named on its timeline."
                        else "That merge did not go through — both records stand as they were."
                    )
                }
                NovaScreens.secondaryButton(act, wrap, "Keep both") {
                    NovaChat.appendMessage("note", "Kept both — nothing was merged.")
                }
            }
        }
        return wrap
    }
}
