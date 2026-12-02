package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * NovaSister — the Nova⇄Sister conversation (Level 5, Lane F;
 * panel + speaker-mark spec settled by the owner
 * 2026-11-29 09:20–09:22 EST, build order item 14, riding
 * the Shared Consciousness Bus).
 *
 * THE SHAPE: the conversation is not a new store. Each
 * message is ONE vault note under `sister/` — write-once,
 * named `m-<ts>-<speaker>.md`, frontmatter id
 * `sister-m-<ts>-<speaker>` — so the bus (NovaBus) carries
 * the whole conversation both ways as ordinary
 * memory/knowledge cargo under its standing law, and a
 * message can never be edited or conflict in transit: a
 * note either crossed or it did not. The panel
 * (NovaMainActivity) renders this thread; the chat renders
 * Sister's messages with the one name the face ever shows.
 *
 * SPEAKER MARK (owner's law): Nova's own messages carry NO
 * name tag, ever — here, in the panel, or in the chat. The
 * ONLY name shown anywhere is [SISTER_NAME], on messages
 * that are Sister's. This file holds the one spelling.
 *
 * LIVE: Sister is live while the bus road stands open —
 * paired by his hand and his switch ON (NovaBus.roadOpen).
 * The panel icon's green dot and the chip by the step pill
 * read exactly this, nothing else.
 *
 * Pure seams (threadFromNotes / surface) are
 * fixture-drivable without a device; the vault seams ride
 * NovaBus.scanVault / NovaBus.writeVaultNote so the path
 * law is the bus's own.
 */
object NovaSister {

    const val SISTER_NAME = "Sister"
    const val SPEAKER_NOVA = "nova"
    const val SPEAKER_SISTER = "sister"
    const val FOLDER = "sister"

    /** One message of the conversation. [noteId] is the
     *  carrying vault note's frontmatter id — the stable
     *  identity a crossing and the surfacing ledger use. */
    data class Msg(val speaker: String, val ts: Long, val text: String, val noteId: String)

    /** Bumped whenever the locally-known thread changes
     *  (a surfacing pass found new notes). The face's chrome
     *  tick reads this counter only — never the disk — to
     *  decide whether an open panel needs a rebuild. */
    @Volatile var threadVersion: Long = 0L
        private set

    private val NAME_RE = Regex("""^m-(\d+)-(nova|sister)\.md$""")

    /** The note a new message rides: write-once identity
     *  from its own timestamp and speaker, the message text
     *  as the note body under a frontmatter carrying the
     *  id and the updated stamp the bus's crossing law
     *  reads. */
    fun noteFor(speaker: String, ts: Long, text: String): NovaBus.BusNote {
        val id = "sister-m-$ts-$speaker"
        val rel = "$FOLDER/m-$ts-$speaker.md"
        val stamp = java.time.Instant.ofEpochMilli(ts).toString()
        val body = "---\nid: $id\nupdated: $stamp\n---\n" + text.trim() + "\n"
        return NovaBus.BusNote(id, rel, body)
    }

    /** Append one message to the conversation on this
     *  side: the note lands in the vault, ready to cross
     *  on the next bus crossing. False when the vault
     *  refused the write. */
    fun append(storeDir: File, speaker: String, text: String, ts: Long): Boolean {
        if (speaker != SPEAKER_NOVA && speaker != SPEAKER_SISTER) return false
        if (text.isBlank()) return false
        val ok = NovaBus.writeVaultNote(storeDir, noteFor(speaker, ts, text))
        if (ok) threadVersion++
        return ok
    }

    /** The whole conversation from a set of bus notes:
     *  the sister-folder notes whose names parse, oldest
     *  first (timestamp, then note id for a stable order
     *  inside one millisecond). Any other note — and any
     *  sister-folder file whose name does not parse — is
     *  not a message and never renders as one. The body
     *  is the note's text with its frontmatter stripped
     *  (NovaMemoryVault's own parse). */
    fun threadFromNotes(notes: List<NovaBus.BusNote>): List<Msg> {
        val out = ArrayList<Msg>()
        for (n in notes) {
            val fileName = n.relPath.substringAfterLast('/')
            if (!n.relPath.startsWith("$FOLDER/")) continue
            val m = NAME_RE.matchEntire(fileName) ?: continue
            val ts = m.groupValues[1].toLongOrNull() ?: continue
            val speaker = m.groupValues[2]
            val body = NovaMemoryVault.parseNote(n.text)?.body ?: n.text
            out.add(Msg(speaker, ts, body.trim(), n.id))
        }
        return out.sortedWith(compareBy({ it.ts }, { it.noteId }))
    }

    /** The conversation as it stands in this side's vault. */
    fun thread(storeDir: File): List<Msg> =
        threadFromNotes(NovaBus.scanVault(storeDir).notes)

    /** Sister is live exactly while the bus road is open:
     *  paired by his hand, his switch ON. */
    fun isLive(busRoot: JSONObject): Boolean = NovaBus.roadOpen(busRoot)

    /**
     * One surfacing pass after a crossing (or at face
     * open): Sister's messages this chat has not yet been
     * shown are handed to [append] in thread order — the
     * chat door stores them as kind "sister", the one kind
     * the renderer tags with her name — and the returned
     * set is the caller's new shown-ledger (the note ids
     * of every Sister message surfaced, old and new). A
     * message already in the ledger never surfaces twice.
     * Nova's own messages never surface into the chat from
     * here: her words reach the chat by her own speaking,
     * not by a sync echo.
     */
    fun surface(
        storeDir: File,
        shown: Set<String>,
        append: (Msg) -> Unit
    ): Set<String> {
        val now = shown.toMutableSet()
        var changed = false
        for (msg in thread(storeDir)) {
            if (msg.speaker != SPEAKER_SISTER) continue
            if (msg.noteId in now) continue
            append(msg)
            now.add(msg.noteId)
            changed = true
        }
        if (changed) threadVersion++
        return now
    }
}
