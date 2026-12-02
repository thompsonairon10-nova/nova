package com.nova.agent

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * OmegaCoreFixture — host proof for the OMEGA CORE lane
 * (owner order 2026-11-29: "give me all the engines… all
 * of them"): ONE shared state surface every engine reads
 * and writes — an engine registry (register + heartbeat +
 * one-line state), a shared working-state board for the
 * current turn, the step engine's plug, the staleness
 * facts the keeper daemon (Lane E) acts on, and the
 * snapshot shape the consciousness bus (Lane F) carries.
 *
 * Legs:
 *  1. REGISTRY: starts empty (the health line says so);
 *     two engines register and stand in the census with
 *     first-seen set and no beat yet; re-registering keeps
 *     first-seen and the beat, refreshes the name alone.
 *  2. HEARTBEATS + STALENESS: beats land with the engines'
 *     own state lines; under a threshold, exactly the
 *     engine that stopped beating stands stale; the
 *     health line counts fresh vs stale; a beat from an
 *     unregistered id registers it under its own id.
 *  3. BOARD CROSS-READ: a turn opens with its goal;
 *     engine A writes a value; engine B reads it back —
 *     the value AND its author; B overwrites and the read
 *     shows B's value under B's name, while the history
 *     keeps both writes in order.
 *  4. STEP PLUG: the step engine plugs steps in; the
 *     board's current step and its index advance together,
 *     written under the step engine's own id, and a second
 *     engine reads the current step off the same surface.
 *  5. PURE MERGES: mergeEngine — the newer heartbeat wins
 *     whole, first-seen is the earlier of the two;
 *     mergeEntry — the newer write wins, a tie keeps the
 *     local entry; latestPerKey picks the newest per key.
 *  6. BUS SEAM: a snapshot is shaped (v/takenAt/engines/
 *     boards); applying it back is a no-op (ties hold);
 *     a hand-made NEWER snapshot lands its engine beat and
 *     board value; a hand-made OLDER snapshot overwrites
 *     nothing that stands newer here.
 *  7. CAPS: the per-turn write ring caps at BOARD_CAP,
 *     the oldest writes falling off the end.
 *  8. SOURCE NEEDLES: the seams live in NovaOmegaCore;
 *     the system reset names no "omegaCore" (the surface
 *     survives reset by the blocker log's construction);
 *     the core carries no keeper or transport machinery
 *     of its own (no restart, no socket — those are
 *     Lane E's and Lane F's pieces, met only at the seams).
 *
 * Usage: OmegaCoreFixture <tempdir> <tree-root>
 */
object OmegaCoreFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }

        NovaStore.init(dir)
        fun clearCore() {
            NovaStore.store().remove(NovaOmegaCore.STORE_KEY)
            NovaStore.saveNow()
        }
        clearCore()

        val t0 = 1_000_000L

        // ---------- 1. REGISTRY ----------
        check(
            "1.1 the registry starts empty and the health line says so",
            NovaOmegaCore.engines().isEmpty() &&
                NovaOmegaCore.healthLine(t0, 60_000L) == "omega core: no engines registered"
        )
        check(
            "1.2 two engines register and stand in the census, first-seen set, no beat yet",
            NovaOmegaCore.register("step-engine", "Step engine", t0) &&
                NovaOmegaCore.register("build-engine", "Build engine", t0 + 10) &&
                NovaOmegaCore.engines().map { it.id } == listOf("build-engine", "step-engine") &&
                NovaOmegaCore.engine("step-engine")?.firstSeenMs == t0 &&
                NovaOmegaCore.engine("step-engine")?.lastBeatMs == 0L &&
                NovaOmegaCore.engine("build-engine")?.name == "Build engine"
        )
        NovaOmegaCore.heartbeat("step-engine", "stepping", t0 + 100)
        check(
            "1.3 re-registering refreshes the name alone — first-seen and the beat stand",
            NovaOmegaCore.register("step-engine", "Step Engine", t0 + 200) &&
                NovaOmegaCore.engine("step-engine")?.name == "Step Engine" &&
                NovaOmegaCore.engine("step-engine")?.firstSeenMs == t0 &&
                NovaOmegaCore.engine("step-engine")?.lastBeatMs == t0 + 100 &&
                NovaOmegaCore.engine("step-engine")?.state == "stepping"
        )
        check(
            "1.4 an empty id registers nothing",
            !NovaOmegaCore.register("", "nobody", t0) && NovaOmegaCore.engines().size == 2
        )

        // ---------- 2. HEARTBEATS + STALENESS ----------
        check(
            "2.1 heartbeats land with the engines' own state lines",
            NovaOmegaCore.heartbeat("build-engine", "building an app", t0 + 300) &&
                NovaOmegaCore.engine("build-engine")?.lastBeatMs == t0 + 300 &&
                NovaOmegaCore.engine("build-engine")?.state == "building an app"
        )
        val nowStale = t0 + 300 + 120_000L
        NovaOmegaCore.heartbeat("build-engine", "still building", nowStale)
        check(
            "2.2 under a 60 s threshold, exactly the engine that stopped beating stands stale",
            NovaOmegaCore.staleEngines(nowStale, 60_000L).map { it.id } == listOf("step-engine") &&
                NovaOmegaCore.healthLine(nowStale, 60_000L) == "omega core: 2 engines · 1 beating · 1 stale"
        )
        check(
            "2.3 a beat from an unregistered id registers it under its own id",
            NovaOmegaCore.heartbeat("swarm", "verifying", nowStale) &&
                NovaOmegaCore.engine("swarm")?.name == "swarm" &&
                NovaOmegaCore.engine("swarm")?.firstSeenMs == nowStale &&
                NovaOmegaCore.engine("swarm")?.state == "verifying"
        )
        check(
            "2.4 an engine that has never beaten is stale at any threshold (pure seam)",
            NovaOmegaCore.isStale(NovaOmegaCore.EngineRecord("x", "x", t0, 0L, ""), t0, Long.MAX_VALUE)
        )

        // ---------- 3. BOARD CROSS-READ ----------
        val turn = "turn-1"
        check(
            "3.1 a turn opens and its goal stands on the board under the opener's id",
            NovaOmegaCore.beginTurn(turn, "build the weather app", "loop", t0) &&
                NovaOmegaCore.boardRead(turn, NovaOmegaCore.GOAL_KEY)?.value == "build the weather app" &&
                NovaOmegaCore.boardRead(turn, NovaOmegaCore.GOAL_KEY)?.writer == "loop"
        )
        check(
            "3.2 engine A writes; engine B reads the value back WITH its author",
            NovaOmegaCore.boardWrite(turn, "build-engine", "draft.path", "/work/weather", t0 + 10) &&
                NovaOmegaCore.boardRead(turn, "draft.path")?.value == "/work/weather" &&
                NovaOmegaCore.boardRead(turn, "draft.path")?.writer == "build-engine"
        )
        check(
            "3.3 B overwrites: the read shows B's value under B's name; the history keeps both writes in order",
            NovaOmegaCore.boardWrite(turn, "step-engine", "draft.path", "/work/weather-v2", t0 + 20) &&
                NovaOmegaCore.boardRead(turn, "draft.path")?.value == "/work/weather-v2" &&
                NovaOmegaCore.boardRead(turn, "draft.path")?.writer == "step-engine" &&
                NovaOmegaCore.boardHistory(turn).filter { it.key == "draft.path" }.map { it.value } ==
                    listOf("/work/weather", "/work/weather-v2")
        )
        check(
            "3.4 an unwritten key and an unopened turn read as nothing — never a composed value",
            NovaOmegaCore.boardRead(turn, "no.such.key") == null &&
                NovaOmegaCore.boardRead("no-such-turn", "draft.path") == null &&
                NovaOmegaCore.board("no-such-turn").isEmpty()
        )

        // ---------- 4. STEP PLUG ----------
        check(
            "4.1 the step engine plugs a step in: words and index stand on the board under its own id",
            NovaOmegaCore.plugStep(turn, "step-engine", 3, "Writing the code", t0 + 30) &&
                NovaOmegaCore.currentStep(turn)?.value == "Writing the code" &&
                NovaOmegaCore.currentStep(turn)?.writer == "step-engine" &&
                NovaOmegaCore.boardRead(turn, NovaOmegaCore.STEP_INDEX_KEY)?.value == "3"
        )
        check(
            "4.2 the next plug advances both; a second engine reads the current step off the same surface",
            NovaOmegaCore.plugStep(turn, "step-engine", 4, "Running the checks", t0 + 40) &&
                NovaOmegaCore.currentStep(turn)?.value == "Running the checks" &&
                NovaOmegaCore.boardRead(turn, NovaOmegaCore.STEP_INDEX_KEY)?.value == "4" &&
                NovaOmegaCore.board(turn).firstOrNull { it.key == NovaOmegaCore.STEP_KEY }?.value == "Running the checks"
        )

        // ---------- 5. PURE MERGES ----------
        val older = NovaOmegaCore.EngineRecord("e", "Old name", 500L, 1_000L, "old state")
        val newer = NovaOmegaCore.EngineRecord("e", "New name", 900L, 2_000L, "new state")
        check(
            "5.1 mergeEngine: the newer heartbeat wins whole; first-seen is the earlier of the two",
            NovaOmegaCore.mergeEngine(older, newer) ==
                NovaOmegaCore.EngineRecord("e", "New name", 500L, 2_000L, "new state") &&
                NovaOmegaCore.mergeEngine(newer, older) ==
                    NovaOmegaCore.EngineRecord("e", "New name", 500L, 2_000L, "new state")
        )
        val eOld = NovaOmegaCore.BoardEntry("k", "old", "a", 100L)
        val eNew = NovaOmegaCore.BoardEntry("k", "new", "b", 200L)
        val eTie = NovaOmegaCore.BoardEntry("k", "tie-other", "c", 100L)
        check(
            "5.2 mergeEntry: the newer write wins; a tie keeps the local entry",
            NovaOmegaCore.mergeEntry(eOld, eNew) == eNew &&
                NovaOmegaCore.mergeEntry(eNew, eOld) == eNew &&
                NovaOmegaCore.mergeEntry(eOld, eTie) == eOld
        )
        check(
            "5.3 latestPerKey picks the newest write per key, in key order",
            NovaOmegaCore.latestPerKey(listOf(eOld, eNew, NovaOmegaCore.BoardEntry("a", "1", "a", 50L))).map { it.key + "=" + it.value } ==
                listOf("a=1", "k=new")
        )

        // ---------- 6. BUS SEAM ----------
        val snap = NovaOmegaCore.syncSnapshot(nowStale)
        check(
            "6.1 the snapshot is shaped: version, taken-at stamp, the registry, the boards",
            snap.optInt("v") == 1 && snap.optLong("takenAt") == nowStale &&
                snap.optJSONArray("engines")?.length() == 3 &&
                snap.optJSONObject("boards")?.optJSONArray(turn) != null
        )
        val beforeEcho = NovaOmegaCore.engines() to NovaOmegaCore.board(turn)
        check(
            "6.2 applying the surface's own snapshot back changes nothing (ties hold)",
            NovaOmegaCore.applySyncSnapshot(snap) &&
                (NovaOmegaCore.engines() to NovaOmegaCore.board(turn)) == beforeEcho
        )
        val newerSnap = JSONObject()
            .put("v", 1)
            .put("takenAt", nowStale + 10_000L)
            .put(
                "engines",
                JSONArray().put(
                    NovaOmegaCore.engineToJson(
                        NovaOmegaCore.EngineRecord("step-engine", "Step Engine", t0, nowStale + 10_000L, "stepping again")
                    )
                )
            )
            .put(
                "boards",
                JSONObject().put(
                    turn,
                    JSONArray().put(
                        NovaOmegaCore.entryToJson(
                            NovaOmegaCore.BoardEntry("draft.path", "/work/weather-v3", "build-engine", nowStale + 10_000L)
                        )
                    )
                )
            )
        check(
            "6.3 a NEWER snapshot lands: the beat, the state line, and the board value all move",
            NovaOmegaCore.applySyncSnapshot(newerSnap) &&
                NovaOmegaCore.engine("step-engine")?.lastBeatMs == nowStale + 10_000L &&
                NovaOmegaCore.engine("step-engine")?.state == "stepping again" &&
                NovaOmegaCore.boardRead(turn, "draft.path")?.value == "/work/weather-v3"
        )
        val olderSnap = JSONObject()
            .put("v", 1)
            .put("takenAt", nowStale + 5_000L)
            .put(
                "boards",
                JSONObject().put(
                    turn,
                    JSONArray().put(
                        NovaOmegaCore.entryToJson(
                            NovaOmegaCore.BoardEntry("draft.path", "/work/STALE", "build-engine", nowStale + 5_000L)
                        )
                    )
                )
            )
        check(
            "6.4 an OLDER snapshot overwrites nothing that stands newer here",
            NovaOmegaCore.applySyncSnapshot(olderSnap) &&
                NovaOmegaCore.boardRead(turn, "draft.path")?.value == "/work/weather-v3"
        )

        // ---------- 7. CAPS ----------
        val capTurn = "turn-cap"
        NovaOmegaCore.beginTurn(capTurn, "", "loop", t0)
        for (i in 1..(NovaOmegaCore.BOARD_CAP + 5)) {
            NovaOmegaCore.boardWrite(capTurn, "build-engine", "k$i", "v$i", t0 + i)
        }
        val hist = NovaOmegaCore.boardHistory(capTurn)
        check(
            "7.1 the write ring caps at BOARD_CAP and the oldest writes fall off the end",
            hist.size == NovaOmegaCore.BOARD_CAP &&
                hist.first().key == "k6" && hist.last().key == "k${NovaOmegaCore.BOARD_CAP + 5}"
        )

        // ---------- 8. SOURCE NEEDLES ----------
        val coreSrc = src("NovaOmegaCore.kt")
        check(
            "8.1 the seams live in NovaOmegaCore: register, heartbeat, plugStep, staleEngines, syncSnapshot, applySyncSnapshot",
            coreSrc.contains("fun register(") && coreSrc.contains("fun heartbeat(") &&
                coreSrc.contains("fun plugStep(") && coreSrc.contains("fun staleEngines(") &&
                coreSrc.contains("fun syncSnapshot(") && coreSrc.contains("fun applySyncSnapshot(")
        )
        check(
            "8.2 the system reset names no omegaCore — the surface survives reset by construction",
            !src("NovaSystemReset.kt").contains("omegaCore") &&
                !src("NovaSystemResetCore.kt").contains("omegaCore")
        )
        check(
            "8.3 the core carries no keeper or transport machinery of its own — no process spawn, no socket, no thread",
            !coreSrc.contains("ProcessBuilder") && !coreSrc.contains("Runtime.getRuntime") &&
                !coreSrc.contains("Socket(") && !coreSrc.contains("Thread(")
        )

        println("OMEGACORE SUMMARY: $checks checks, $failures failures")
        if (failures == 0) {
            println("OMEGACORE FIXTURE: ALL PASS")
        } else {
            println("OMEGACORE FIXTURE: $failures FAIL")
            kotlin.system.exitProcess(1)
        }
    }
}
