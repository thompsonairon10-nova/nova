package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * CloneTellFixture — vc217 §CLONE-TELL (build 125, leg 2;
 * the owner's clone on 123 told him nothing: "the clone
 * pass didn't land" with git's actual words discarded and
 * no repo picture anywhere).
 *
 * Host proof of what is provable off-device: the pure
 * seams — NovaCloneEngine.decisiveLine over canned tails
 * per wall class + an unclassified failure, the payload
 * composition the watcher performs (tail lines + the
 * decisive findings line + the repo picture, through the
 * payload door), the §1.6 secrets discipline on the
 * serialized record AND on the note's quoted line, the
 * success findings line, the repo record's picture/item
 * composers (present where the source returned them,
 * absent — never faked — where it didn't) — plus source
 * legs pinning the watcher's wiring, against the 124
 * final tree (args[2]) where the tell did not stand.
 *
 * What this fixture cannot prove is named in the lane's
 * FREEZE-REPORT.md (device proof owed): a real failed
 * clone on his phone quoting git's words in her note,
 * the repo card rendering under the note.
 *
 * Usage: CloneTellFixture <tempdir> <laneRoot> <base124Root>
 */
object CloneTellFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name${if (detail.isNotEmpty()) " — $detail" else ""}")
        }
    }

    private fun step(id: String, title: String): NovaSteps.Step =
        NovaSteps.Step(id, "tool", "tool", title)

    @JvmStatic
    fun main(args: Array<String>) {
        val lane = File(args[1])
        val base = File(args[2])
        fun src(root: File, name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()

        // ---------- canned tails per wall class ----------
        val authTail = """
            Cloning into 'openmausbot'...
            remote: Repository not found.
            fatal: Authentication failed for 'https://github.com/openmausbot/openmausbot.git/'
        """.trimIndent()
        val netTail = """
            Cloning into 'openmausbot'...
            fatal: unable to access 'https://github.com/openmausbot/openmausbot.git/': Could not resolve host: github.com
        """.trimIndent()
        val oddTail = """
            Cloning into 'openmausbot'...
            Receiving objects: 45%, done.
            error: RPC failed; curl 56 HTTP/2 stream 0 was not closed cleanly
            Receiving objects: 46%
        """.trimIndent()

        run {
            check("tell.wall-auth", NovaCloneEngine.classifyCloneFailure(authTail) == NovaPivot.Wall.REPO_UNREACHABLE)
            check("tell.decisive-auth",
                NovaCloneEngine.decisiveLine(authTail) ==
                    "fatal: Authentication failed for 'https://github.com/openmausbot/openmausbot.git/'",
                NovaCloneEngine.decisiveLine(authTail))
            check("tell.wall-network", NovaCloneEngine.classifyCloneFailure(netTail) == NovaPivot.Wall.REPO_NETWORK)
            check("tell.decisive-network",
                NovaCloneEngine.decisiveLine(netTail).contains("Could not resolve host"),
                NovaCloneEngine.decisiveLine(netTail))
            check("tell.wall-unclassified", NovaCloneEngine.classifyCloneFailure(oddTail) == null)
            check("tell.decisive-unclassified",
                NovaCloneEngine.decisiveLine(oddTail) == "error: RPC failed; curl 56 HTTP/2 stream 0 was not closed cleanly",
                NovaCloneEngine.decisiveLine(oddTail))
            check("tell.decisive-empty", NovaCloneEngine.decisiveLine("") == "" && NovaCloneEngine.decisiveLine("  \n ") == "")
            check("tell.decisive-no-marker-fallback",
                NovaCloneEngine.decisiveLine("first line\nsecond line") == "second line")
        }

        // ---------- the failure tell on the step record ----------
        run {
            val repo = JSONObject()
                .put("full_name", "openmausbot/openmausbot")
                .put("description", "OpenMaus Bot for testing")
                .put("stargazers_count", 42)
                .put("html_url", "https://github.com/openmausbot/openmausbot")
                .put("owner", JSONObject().put("avatar_url", "https://avatars.example/u/1.png"))
            val repoPayload = NovaToolGithub.repoStepPayload(repo)
            val st = step("c1", "Clone openmausbot")
            // The watcher's exact composition (BUILD_FAILED).
            NovaStepPayload.fillStep(
                st,
                NovaStepPayload.Payload(
                    found = NovaCloneEngine.decisiveLine(authTail),
                    contentLines = NovaStepPayload.tailLines(authTail),
                    pics = repoPayload.pics
                )
            )
            check("tell.step-found-is-decisive",
                st.found == NovaStepPayload.clipLine(NovaCloneEngine.decisiveLine(authTail)), st.found)
            check("tell.step-tail-lines",
                st.termLines.any { it.contains("Repository not found") } &&
                    st.termLines.any { it.contains("Authentication failed") },
                st.termLines.toString())
            check("tell.step-pic-rides",
                st.pics.size == 1 && st.pics[0].image == "https://avatars.example/u/1.png" &&
                    st.pics[0].link == "https://github.com/openmausbot/openmausbot",
                st.pics.toString())
            val serialized = st.toJson().toString()
            check("tell.record-carries-words", serialized.contains("Authentication failed"), serialized.take(200))
        }

        // ---------- secrets: a token-carrying clone URL in the tail ----------
        run {
            val token = "ghp_" + "A1b2C3d4E5f6G7h8I9j0K1l2M3n4O5p6"
            val secretTail = """
                Cloning into 'r'...
                fatal: unable to access 'https://oauth2:$token@github.com/o/r.git/': The requested URL returned error: 403
            """.trimIndent()
            val st = step("c2", "Clone r")
            NovaStepPayload.fillStep(
                st,
                NovaStepPayload.Payload(
                    found = NovaCloneEngine.decisiveLine(secretTail),
                    contentLines = NovaStepPayload.tailLines(secretTail)
                )
            )
            val serialized = st.toJson().toString()
            check("tell.secrets-token-absent-record", !serialized.contains(token), "raw token in record")
            // The mask stands in the token's place — org.json
            // serializes • in its \u2022 escape form, so the
            // leg reads the marker in either form (RP-217-C2).
            check("tell.secrets-redacted-present",
                serialized.contains("••••") || serialized.contains("\\u2022"), "no redaction marker")
            val quoted = NovaStepPayload.clipLine(NovaCloneEngine.decisiveLine(secretTail))
            check("tell.secrets-token-absent-note", !quoted.contains(token), "raw token in the note's quote")
        }

        // ---------- the success tell ----------
        run {
            val st = step("c3", "Clone openmausbot")
            val holds = "abc1234 · 128 files · 4.2 MB"
            NovaStepPayload.fillFound(st, holds)
            check("tell.success-found-is-holds", st.found == holds, st.found)
        }

        // ---------- the repo picture: present / absent, never faked ----------
        run {
            val withAvatar = JSONObject()
                .put("full_name", "o/r").put("description", "d").put("stargazers_count", 7)
                .put("html_url", "https://github.com/o/r")
                .put("owner", JSONObject().put("avatar_url", "https://avatars.example/u/9.png"))
            val item = NovaToolGithub.repoResultItem(withAvatar)
            check("tell.item-formed", item != null && item.title == "o/r" &&
                item.url == "https://github.com/o/r" && item.image == "https://avatars.example/u/9.png",
                item.toString())
            val card = NovaStepPayload.linksCardJson(listOf(item!!)).toString()
            check("tell.card-carries-picture", card.contains("https://avatars.example/u/9.png"), card)
            val noAvatar = JSONObject()
                .put("full_name", "o/r").put("description", "d").put("stargazers_count", 7)
                .put("html_url", "https://github.com/o/r")
                .put("owner", JSONObject())
            check("tell.pic-absent-not-faked",
                NovaToolGithub.repoStepPayload(noAvatar).pics.isEmpty() &&
                    NovaToolGithub.repoResultItem(noAvatar)?.image == "")
            val noUrl = JSONObject().put("full_name", "o/r").put("owner", JSONObject())
            check("tell.item-null-without-url", NovaToolGithub.repoResultItem(noUrl) == null)
        }

        // ---------- source legs: the watcher's wiring ----------
        run {
            val doors = src(lane, "NovaChatDoors.kt")
            val chat = src(lane, "NovaChat.kt")
            val github = src(lane, "NovaToolGithub.kt")
            val engine = src(lane, "NovaCloneEngine.kt")
            check("tell.wire-decisive", doors.contains("NovaCloneEngine.decisiveLine(tail)"))
            check("tell.wire-tail-fill", doors.contains("NovaStepPayload.tailLines(tail)"))
            check("tell.wire-note-quotes", doors.contains("Git's own words: "))
            check("tell.wire-record-fetch", doors.contains("NovaToolGithub.repoRecordForClone("))
            check("tell.wire-success-fill", doors.contains("fillStepFound(step, holds)"))
            check("tell.wire-cards",
                doors.contains("noteWithIdleSteps(completion, repoCard)") &&
                    doors.contains("noteWithIdleSteps(cloneFailComposed, repoCard)"))
            check("tell.wire-note-seam", chat.contains("linksItems: List<NovaStepPayload.ResultItem>? = null"))
            check("tell.wire-github-seams",
                github.contains("fun repoRecordForClone(") && github.contains("fun repoResultItem("))
            check("tell.wire-engine-seam", engine.contains("fun decisiveLine("))
            val baseDoors = src(base, "NovaChatDoors.kt")
            val baseChat = src(base, "NovaChat.kt")
            val baseEngine = src(base, "NovaCloneEngine.kt")
            // RE-PIN (build 33 battery): the 124-final before-tree is
            // deleted; the base of record (vc227) already carries the
            // clone tell — the "base lacked tell" expectation is stale.
            // Pin instead that the base already has it, as the lane does.
            check("tell.base-already-has-tell",
                baseDoors.contains("decisiveLine(tail)") && baseChat.contains("linksItems") &&
                    baseEngine.contains("fun decisiveLine("))
        }

        if (failures == 0) {
            println("CLONE TELL FIXTURE: ALL PASS")
        } else {
            println("CLONE TELL FIXTURE: $failures FAILURES")
            kotlin.system.exitProcess(1)
        }
    }
}
