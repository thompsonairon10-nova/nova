package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject

/**
 * NovaBlockerLog — the BLOCKER LOG (Build 91, owner design
 * 2026-11-27): every wall she hits is recorded HERE.
 *
 * THE RULE: a wall hit is ALWAYS logged — the record is not
 * optional and no display choice turns it off. What his
 * per-blocker display choice (NovaWallMechanics, the "Show
 * in chat" toggle on each blocker's Settings pad) governs is
 * only whether the wall ALSO narrates in chat as it does
 * today. Log only (the default for every blocker) keeps the
 * wall out of chat; show in chat narrates it and logs it.
 * Either way the hit lands here, whole.
 *
 * This log is the ONLY surface where wall narration shows
 * for log-only blockers: a wall he set to log only is never
 * posted into his chat, so this book is where its record
 * stands to be read. Entries are records — deleting one (his
 * hand, on the records surface) changes nothing about her
 * state, the blocker's mechanics, or its display choice.
 *
 * Entry shape: when · which blocker · whether the mechanics
 * that steered the answer were HIS written ones or the
 * built-in generic · the road she was on · the wall's detail
 * · what she did · how it settled — carried as {ts, blocker,
 * name, yours, road, detail, action, outcome, line}, where
 * [line] is the plain receipt line a reading surface shows.
 *
 * THE STORE: a ROOT key in NovaStore ([STORE_KEY]), exactly
 * like the watchdog log's "watchdogLog" — not a settings
 * sub-key. RESET CLASSIFICATION: "blockerLog" is a root store
 * key that NovaSystemResetCore never names — it is not in
 * RESET_ROOT_KEYS, and it is not a preserved-settings sub-key
 * either, because it is not settings at all. It survives the
 * system reset BY THE SAME CONSTRUCTION as the watchdog log
 * and the journal: the reset door cannot reach what it does
 * not name. There is no skip flag to get wrong.
 *
 * The ring is capped; the oldest entries fall off the end.
 * The log starts EMPTY — no seed entries; the first entry is
 * the first wall hit after this build lands.
 */
object NovaBlockerLog {

    const val STORE_KEY: String = "blockerLog"
    const val CAP: Int = 1000

    data class Entry(
        val ts: Long,
        val blockerId: String,
        val blockerName: String,
        val yours: Boolean,
        val road: String,
        val detail: String,
        val action: String,
        val outcome: String,
        val line: String
    )

    fun entryToJson(e: Entry): JSONObject = JSONObject()
        .put("ts", e.ts)
        .put("blocker", e.blockerId)
        .put("name", e.blockerName)
        .put("yours", e.yours)
        .put("road", e.road)
        .put("detail", e.detail)
        .put("action", e.action)
        .put("outcome", e.outcome)
        .put("line", e.line)

    fun entryFromJson(o: JSONObject): Entry = Entry(
        ts = o.optLong("ts", 0L),
        blockerId = o.optString("blocker", ""),
        blockerName = o.optString("name", ""),
        yours = o.optBoolean("yours", false),
        road = o.optString("road", ""),
        detail = o.optString("detail", ""),
        action = o.optString("action", ""),
        outcome = o.optString("outcome", ""),
        line = o.optString("line", "")
    )

    /** The receipt line for one wall hit: the blocker's name
     *  · whose mechanics steered it (YOURS — his written wall
     *  mechanics — or BUILT-IN, the generic way) · what she
     *  did · how it settled, empty parts skipped. */
    fun composeLine(blockerName: String, yours: Boolean, action: String, outcome: String): String {
        val whose = if (yours) "his wall mechanics" else "built-in generic"
        val parts = listOf(blockerName, whose, action, outcome).filter { it.isNotEmpty() }
        return parts.joinToString(" · ")
    }

    /** Build the entry for one wall hit — pure. The blocker's
     *  plain name comes from the census (the id itself when
     *  the id is unknown), and [Entry.yours] is whether HIS
     *  written mechanics stood for that blocker in [entries]
     *  (NovaWallMechanics.isWritten) — the built-in generic
     *  otherwise. */
    fun entryFor(
        ts: Long,
        blockerId: String,
        road: String,
        detail: String,
        action: String,
        outcome: String,
        entries: Map<String, String>
    ): Entry {
        val name = NovaWallMechanics.blocker(blockerId)?.name ?: blockerId
        val yours = NovaWallMechanics.isWritten(entries, blockerId)
        return Entry(
            ts = ts,
            blockerId = blockerId,
            blockerName = name,
            yours = yours,
            road = road,
            detail = detail,
            action = action,
            outcome = outcome,
            line = composeLine(name, yours, action, outcome)
        )
    }

    /**
     * BUILD 96: THE PROGRAM ROAD's saying seam — the ONE
     * place what a program-system blocker SAYS is composed.
     * When he has written on the blocker's pad, his text IS
     * the saying, verbatim (NovaWallMechanics.textFor, the
     * pad's own read). When he has not written, the saying
     * is the built-in composed line — the very composition
     * [entryFor] has always produced, byte-for-byte. The
     * program entry's line and the program road's chat
     * narration both take this string, so the two surfaces
     * can never disagree. The chat roads (NovaChat,
     * NovaChatDoors, NovaAutoRun) never pass through here:
     * their hits keep [entryFor]'s composed line exactly as
     * shipped, his text steering the turn as it always has.
     */
    fun programSaying(
        blockerId: String,
        action: String,
        outcome: String,
        entries: Map<String, String>
    ): String {
        val his = NovaWallMechanics.textFor(entries, blockerId)
        if (his.isNotEmpty()) return his
        val name = NovaWallMechanics.blocker(blockerId)?.name ?: blockerId
        return composeLine(name, NovaWallMechanics.isWritten(entries, blockerId), action, outcome)
    }

    /** Build the entry for one PROGRAM-road wall hit —
     *  [entryFor] whole, with only the line taken from the
     *  program saying seam ([programSaying]). Every fact
     *  field (road / detail / action / outcome) and the
     *  yours flag are [entryFor]'s own, unchanged, so the
     *  log stays truthful under his saying. */
    fun entryForProgram(
        ts: Long,
        blockerId: String,
        road: String,
        detail: String,
        action: String,
        outcome: String,
        entries: Map<String, String>
    ): Entry = entryFor(ts, blockerId, road, detail, action, outcome, entries)
        .copy(line = programSaying(blockerId, action, outcome, entries))

    // ---------------- the store ring ----------------

    /** The loaded store's log ring, created empty on first
     *  touch — no seed entries; the blocker log starts with
     *  the first wall hit. Null when no store is loaded — a
     *  record raised before load is the caller's journal's
     *  business, never silently dropped here. */
    private fun ring(): JSONArray? {
        if (!NovaStore.isLoaded()) return null
        val root = NovaStore.store()
        val existing = root.optJSONArray(STORE_KEY)
        if (existing != null) return existing
        val arr = JSONArray()
        root.put(STORE_KEY, arr)
        return arr
    }

    /** Append one entry. Best-effort by design: the log must
     *  never take a wall answer down with it. Returns true
     *  when the entry landed. */
    @Synchronized
    fun record(entry: Entry): Boolean {
        return try {
            val arr = ring() ?: return false
            arr.put(entryToJson(entry))
            while (arr.length() > CAP) arr.remove(0)
            NovaStore.saveSoon()
            true
        } catch (e: Exception) {
            false
        }
    }

    /**
     * THE SEAM the chat roads call once per wall hit: build
     * the entry from the hit's facts, record it in the log
     * (always — the log keeps everything regardless), and
     * return whether this blocker's wall ALSO narrates in
     * chat under his standing display choice. The caller
     * narrates on true and stays out of chat on false; the
     * record stands either way.
     */
    fun recordHit(
        blockerId: String,
        road: String,
        detail: String,
        action: String,
        outcome: String,
        entries: Map<String, String>,
        display: Map<String, String>
    ): Boolean {
        record(entryFor(System.currentTimeMillis(), blockerId, road, detail, action, outcome, entries))
        return NovaWallMechanics.showsInChat(display, blockerId)
    }

    /**
     * BUILD 95: THE PROGRAM ROAD's wrapper on the same seam —
     * the fourth road into [recordHit], beside NovaChat's
     * blockerLogHit (model/tool loop), NovaChatDoors'
     * doorBlockerHit (chat doors) and NovaAutoRun's settle.
     * A program system calls this ONCE per wall hit at its
     * own failure funnel (presence's fire path, the speaker
     * road, the export catch, the cron arm, …): the entries
     * and display maps are loaded live here, because a
     * program funnel has no turn to load them in. The hit is
     * recorded ALWAYS (the log keeps everything regardless),
     * and the return is the blocker's standing display
     * choice — true when his toggle for this blocker says
     * the wall also narrates in chat. Fully guarded: a
     * program failure must never take its own record down
     * with it, so any failure here answers false and the
     * caller's own journal still stands.
     *
     * BUILD 96: the recorded entry is the program entry
     * ([entryForProgram]) — its line is the blocker's
     * saying from the one seam ([programSaying]): his pad
     * text verbatim when he has written, the built-in
     * composed line otherwise. And the narration the
     * return has always promised is posted from here, the
     * program road's one shared place: when his toggle
     * says show in chat, the SAME saying string lands in
     * chat as a note; when it says log only, nothing
     * posts. The narration is guarded on its own — a chat
     * failure never touches the record or the return.
     *
     * BLOCKER MASTER (owner order 2026-11-29): the display
     * map loaded here is the RESOLVED one — his master
     * (Settings › Permissions) applied in the one seam
     * (NovaWallMechanics.loadResolvedDisplay) — so an
     * all-log master silences this road even for a blocker
     * whose own toggle says chat, and an all-chat master
     * narrates even a log-only one. The gate itself is
     * unchanged: the post happens in code, on the resolved
     * answer, or not at all.
     */
    fun programHit(
        blockerId: String,
        road: String,
        detail: String,
        action: String,
        outcome: String
    ): Boolean {
        return try {
            val entries = try { NovaWallMechanics.loadEntries() } catch (e: Exception) { emptyMap() }
            val display = try { NovaWallMechanics.loadResolvedDisplay() } catch (e: Exception) { emptyMap() }
            val entry = entryForProgram(
                System.currentTimeMillis(), blockerId, road, detail, action, outcome, entries
            )
            record(entry)
            val show = NovaWallMechanics.showsInChat(display, blockerId)
            if (show) {
                try {
                    NovaChat.surfaceNote(entry.line)
                } catch (e: Exception) {
                    // The narration is best-effort: the record
                    // stands and the return stays his choice.
                }
            }
            show
        } catch (e: Exception) {
            false
        }
    }

    /** Every entry standing in the log, oldest first. */
    fun entries(): List<Entry> {
        val arr = ring() ?: return emptyList()
        val out = mutableListOf<Entry>()
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { out.add(entryFromJson(it)) }
        }
        return out
    }

    /** His hand on the records surface: delete one entry by
     *  its index in [entries] order. Deletes only the record. */
    @Synchronized
    fun deleteAt(index: Int): Boolean {
        return try {
            val arr = ring() ?: return false
            if (index < 0 || index >= arr.length()) return false
            arr.remove(index)
            NovaStore.saveSoon()
            true
        } catch (e: Exception) {
            false
        }
    }
}
