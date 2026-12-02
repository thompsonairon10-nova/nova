package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * NovaGroupChat — vc206 (Section E): the group chat's
 * logic. The thread rides the SAME vault-note machinery
 * as the Sister thread (NovaBus.writeVaultNote /
 * scanVault, NovaMemoryVault.parseNote), in its OWN
 * folder ("group") with its own speaker set — not an
 * invented message bus.
 *
 * Participants: Harlem ("you"), Nova ("nova"), the PC
 * seat ("pc"), her agents (defined shapes from
 * NovaSubAgents, by slug), and — vc218 (build 126, Maus
 * Build A) — the Maus seat ("maus"): the OpenMausBot host
 * as ONE member of the room, per his settlement "put maus
 * in the group and message pc" — a line to the room IS
 * the message to the PC; there is no second surface.
 * EVERY speaker renders with an icon label — a coloured
 * initial avatar + the name in a fixed per-participant
 * colour (colorFor) — on THIS surface only; the main chat
 * and the Sister panel keep their standing forms
 * untouched.
 *
 * THE PC SEAT IS HONEST: it is connected exactly while
 * NovaBus.roadOpen(stateRoot) — a PC paired and the bus
 * switch on. Until then it renders present-but-not-
 * connected and posts NOTHING: no code path in this file
 * or its callers authors a "pc" line locally. A pc line
 * can only arrive as a vault note written by the PC side
 * and carried across the bus — which is all the tree's
 * bus road carries today: Markdown notes crossing
 * between the phone vault and a paired PC (NovaBus
 * scanVault/writeVaultNote/runSync). The PC seat does
 * not remote-control anything and runs no jobs; it is a
 * voice in this thread when a paired PC writes one.
 *
 * THE MAUS SEAT IS HONEST THE SAME WAY: append() refuses
 * a "maus" line exactly as it refuses "pc" — no code path
 * composes Maus's words locally. A maus line lands ONLY
 * through appendMausArrival, whose caller (NovaMausSeat's
 * receive road) passes the host's own words verbatim,
 * carried across the companion link (NovaMausLink). The
 * seat is live exactly while NovaMausLink.seatLive — a
 * pairing by his hand and his seat switch on.
 *
 * Fan-out (NovaChat.postGroupMessage): his line appends,
 * then one swarm run launches through the standing
 * sub-agent road — Nova's seat is a defined shape
 * carrying her own standing text (see NovaChat), each
 * live agent shape is its own seat — and as the run
 * settles, each worker's answer appends here as that
 * speaker's line (absorbRun). Agent lines can answer his
 * line and each other's: every seat's task carries the
 * thread's latest lines.
 */
object NovaGroupChat {

    const val FOLDER = "group"
    const val SPEAKER_YOU = "you"
    const val SPEAKER_NOVA = "nova"
    const val SPEAKER_PC = "pc"

    /** vc218: the OpenMausBot host's seat — one member of
     *  the room, its Chief/team behind it (NovaMausLink). */
    const val SPEAKER_MAUS = "maus"

    /** The group seat shape's name — Nova's own seat in
     *  the swarm, defined from her standing text on first
     *  group use (NovaChat.ensureGroupNovaSeat). */
    const val NOVA_SEAT_NAME = "Nova (group seat)"

    data class Msg(val speaker: String, val ts: Long, val text: String, val noteId: String)

    /** Bumped whenever a line lands in the group thread
     *  from this side (his posts, absorbed answers) — the
     *  sheet's chrome tick reads this counter only to
     *  decide whether an open sheet needs a rebuild (the
     *  NovaSister.threadVersion idiom). */
    @Volatile
    var threadVersion: Long = 0L
        private set

    data class Participant(val id: String, val name: String, val color: Int)

    /** Fixed per-participant colours (RGB ints): the same
     *  speaker wears the same colour on every line, in
     *  every session. Agents hash into the palette by
     *  slug — stable because the slug is stable. */
    private val AGENT_PALETTE: List<Int> = listOf(
        0x8E6CC8, 0x4C9F70, 0xC86A4C, 0x4C7EC8, 0xC84C8A,
        0x7A9A3D, 0xB03A5B, 0x3D8A8A, 0x9A7B2D, 0x5B6ABF
    )

    fun colorFor(speaker: String): Int = when (speaker) {
        SPEAKER_YOU -> 0x9AA5B1
        SPEAKER_NOVA -> 0x4C8DFF
        SPEAKER_PC -> 0x3FA7A0
        SPEAKER_MAUS -> 0xD98E2B
        else -> {
            var h = 0
            for (c in speaker) h = (h * 31 + c.code) and 0x7fffffff
            AGENT_PALETTE[h % AGENT_PALETTE.size]
        }
    }

    /** A host bot's speaker id in the room: "bot-" + the
     *  bot id in slug form. (Build 127 / vc219, leg 3 —
     *  carried at the build-28 combine.) */
    fun botSpeaker(botId: String): String = "bot-" + speakerSlug(botId)

    fun nameFor(speaker: String, shapes: List<NovaSubAgents.Shape>): String =
        nameFor(speaker, shapes, emptyMap())

    // COMBINE JOIN (build 28): bot-name resolution needs
    // the botNames map the old signature lacks; the old
    // 2-arg nameFor delegates with emptyMap() and keeps
    // its exact old behaviour (incl. vc218's Maus branch).
    fun nameFor(speaker: String, shapes: List<NovaSubAgents.Shape>, botNames: Map<String, String>): String = when (speaker) {
        SPEAKER_YOU -> "You"
        SPEAKER_NOVA -> "Nova"
        SPEAKER_PC -> "PC"
        SPEAKER_MAUS -> "Maus"
        else -> if (speaker.startsWith("bot-")) {
            val botId = speaker.removePrefix("bot-")
            botNames[botId]
                ?: botNames.entries.firstOrNull { speakerSlug(it.key) == botId }?.value
                ?: speaker
        } else {
            shapes.firstOrNull { it.slug == speaker || it.slug.endsWith(speaker) }?.name ?: speaker
        }
    }

    /** The roster as it stands: him, Nova, the PC seat,
     *  every defined agent shape — and, while his seat
     *  switch stands on for a paired host, the Maus seat
     *  (vc218; [mausSeat] is the caller's live read of
     *  NovaMausLink.seatLive, so an unpaired or switched-
     *  off host takes no seat at the table). */
    fun participants(shapes: List<NovaSubAgents.Shape>, mausSeat: Boolean = false): List<Participant> {
        val out = mutableListOf(
            Participant(SPEAKER_YOU, "You", colorFor(SPEAKER_YOU)),
            Participant(SPEAKER_NOVA, "Nova", colorFor(SPEAKER_NOVA)),
            Participant(SPEAKER_PC, "PC", colorFor(SPEAKER_PC))
        )
        if (mausSeat) {
            out.add(Participant(SPEAKER_MAUS, "Maus", colorFor(SPEAKER_MAUS)))
        }
        for (s in shapes) {
            if (s.name == NOVA_SEAT_NAME) continue
            out.add(Participant(s.slug, s.name, colorFor(s.slug)))
        }
        return out
    }

    // COMBINE JOIN (build 28; build 127 / vc219, leg 3):
    // the roster WITH the Maus seat standing and one seat
    // per host bot. The vc218 participants above keeps its
    // own live-seat discipline (the caller's seatLive
    // read); this overload is the registry-side roster the
    // room's bot seats render from.
    fun participants(shapes: List<NovaSubAgents.Shape>, botNames: Map<String, String>): List<Participant> {
        val out = mutableListOf(
            Participant(SPEAKER_YOU, "You", colorFor(SPEAKER_YOU)),
            Participant(SPEAKER_NOVA, "Nova", colorFor(SPEAKER_NOVA)),
            Participant(SPEAKER_PC, "PC", colorFor(SPEAKER_PC)),
            Participant(SPEAKER_MAUS, "Maus", colorFor(SPEAKER_MAUS))
        )
        for ((botId, botName) in botNames) {
            val speaker = botSpeaker(botId)
            out.add(Participant(speaker, botName, colorFor(speaker)))
        }
        for (s in shapes) {
            if (s.name == NOVA_SEAT_NAME) continue
            out.add(Participant(s.slug, s.name, colorFor(s.slug)))
        }
        return out
    }

    /** The PC seat's truth: the bus road open (paired +
     *  switch on) — the same read NovaSister.isLive makes. */
    fun pcConnected(settings: JSONObject): Boolean =
        NovaBus.roadOpen(NovaBus.stateRoot(settings))

    fun pcStateLine(settings: JSONObject): String =
        if (pcConnected(settings)) "PC — connected over the bus"
        else "PC — not connected (no PC paired, or the bus switch is off) — it posts nothing until then"

    /** The Maus seat's truth (vc218): the seat live (paired
     *  + his seat switch on) and the link's last check
     *  standing — the same honesty grade as the PC seat's
     *  line: it posts nothing until then. */
    fun mausConnected(settings: JSONObject): Boolean {
        val root = NovaMausLink.stateRoot(settings)
        return NovaMausLink.seatLive(root) && root.optBoolean("verified", false)
    }

    fun mausStateLine(settings: JSONObject): String {
        val root = NovaMausLink.stateRoot(settings)
        return when {
            !NovaMausLink.isPaired(root) ->
                "Maus — not in the room (no OpenMausBot host paired — pair it in Settings › Link)"
            !NovaMausLink.seatOn(root) ->
                "Maus — paired, but its seat switch is off — it hears nothing and posts nothing until you switch the seat on"
            root.optBoolean("verified", false) -> {
                val bot = root.optString("botName", "").ifEmpty { "its Chief" }
                "Maus — in the room, connected over ${root.optString("transport", "")} (the room's lines go to $bot)"
            }
            else ->
                "Maus — its seat is on, but the link is not proven right now — lines to Maus are attempted and their failures named, never faked"
        }
    }

    // ---------- the thread (vault notes, group/ folder) ----------

    private val NAME_RE = Regex("""^m-(\d+)-([a-z0-9-]+)\.md$""")

    /** A speaker id as it rides a note filename: lowercase
     *  slug form; anything else is folded to '-'. */
    fun speakerSlug(speaker: String): String =
        speaker.lowercase().replace(Regex("[^a-z0-9-]+"), "-").trim('-').ifEmpty { "agent" }

    fun noteFor(speaker: String, ts: Long, text: String): NovaBus.BusNote {
        val slug = speakerSlug(speaker)
        val id = "group-m-$ts-$slug"
        val rel = "$FOLDER/m-$ts-$slug.md"
        val stamp = java.time.Instant.ofEpochMilli(ts).toString()
        val body = "---\nid: $id\nupdated: $stamp\n---\n" + text.trim() + "\n"
        return NovaBus.BusNote(id, rel, body)
    }

    /** Append one line to the group thread. The PC seat is
     *  refused here by construction: a "pc" line may only
     *  ARRIVE over the bus, never be authored on the phone.
     *  The Maus seat is refused the same way (vc218): a
     *  "maus" line may only ARRIVE over the link, through
     *  [appendMausArrival], in the host's own words. */
    fun append(storeDir: File, speaker: String, text: String, ts: Long): Boolean {
        if (speaker == SPEAKER_PC) return false
        if (speaker == SPEAKER_MAUS) return false
        if (text.isBlank()) return false
        val ok = NovaBus.writeVaultNote(storeDir, noteFor(speaker, ts, text))
        if (ok) threadVersion++
        return ok
    }

    /** A Maus line ARRIVES (vc218): the host's own words,
     *  carried across the link by NovaMausSeat's receive
     *  road and written here verbatim — the one door a
     *  "maus" note ever comes through. [text] is the host's
     *  text, untrimmed by composition (only the note's own
     *  standing trim applies); nothing is added, softened,
     *  or summarised on the way in. */
    fun appendMausArrival(storeDir: File, text: String, ts: Long): Boolean {
        if (text.isBlank()) return false
        val ok = NovaBus.writeVaultNote(storeDir, noteFor(SPEAKER_MAUS, ts, text))
        if (ok) threadVersion++
        return ok
    }

    // COMBINE JOIN (build 28; build 127 / vc219, leg 3):
    // the room-side contract's name for the same one door
    // (NovaMausSeat.onHostLine calls this). It delegates
    // to appendMausArrival so a "maus" note still ever
    // comes through ONE write path, in the host's own
    // words — never authored locally.
    fun appendArrivedMaus(storeDir: File, text: String, ts: Long): Boolean =
        appendMausArrival(storeDir, text, ts)

    /** The Maus seat's truth, in the pcStateLine idiom
     *  (build 127 / vc219, leg 3 — the room-side read over
     *  a plain connected flag; the settings-root form
     *  above is vc218's fuller read and stands beside it). */
    fun mausStateLine(connected: Boolean): String =
        if (connected) "Maus — connected over the link"
        else "Maus — not connected (no host paired, or the link switch is off) — it posts nothing until then"

    // COMBINE JOIN (build 28; build 127 / vc219, leg 3):
    // parallels' stand-down. Parallels ride the agent
    // seats by slug (NovaSubAgents shapes, spawned on the
    // fly, stood down at job end) — the room side needs
    // no second machinery, and this function is the
    // room's half of the stand-down: Nova authors this
    // line herself through the normal append as
    // SPEAKER_NOVA — her reporting her crew; no new
    // write path.
    fun standDownText(parallelName: String): String =
        "$parallelName stood down — its job is done."

    fun threadFromNotes(notes: List<NovaBus.BusNote>): List<Msg> {
        val out = ArrayList<Msg>()
        for (n in notes) {
            if (!n.relPath.startsWith("$FOLDER/")) continue
            val fileName = n.relPath.substringAfterLast('/')
            val m = NAME_RE.matchEntire(fileName) ?: continue
            val ts = m.groupValues[1].toLongOrNull() ?: continue
            val speaker = m.groupValues[2]
            val body = NovaMemoryVault.parseNote(n.text)?.body ?: n.text
            out.add(Msg(speaker, ts, body.trim(), n.id))
        }
        return out.sortedWith(compareBy({ it.ts }, { it.noteId }))
    }

    fun thread(storeDir: File): List<Msg> =
        threadFromNotes(NovaBus.scanVault(storeDir).notes)

    /** The fan-out task a seat receives: the ask, with the
     *  thread's latest lines so seats can answer him AND
     *  each other. Pure. */
    fun fanOutTask(text: String, recent: List<Msg>, shapes: List<NovaSubAgents.Shape>): String {
        val sb = StringBuilder()
        sb.append("You are a seat in Harlem's group chat. Answer briefly, in your own voice, as a participant — not as a report. ")
        if (recent.isNotEmpty()) {
            sb.append("The latest lines:\n")
            for (m in recent.takeLast(6)) {
                sb.append(nameFor(m.speaker, shapes)).append(": ").append(m.text.take(300)).append("\n")
            }
        }
        sb.append("Harlem just said: ").append(text.take(1200))
        return sb.toString()
    }
}
