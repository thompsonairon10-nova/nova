package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * StepsInfoFixture — vc216 FINAL CUT 2, §STEPS-INFORMATION
 * (DESIGN of record: ~/workspace/nova-vc216-info/DESIGN.md
 * §4.3; register RP-216-I1…I9).
 *
 * Host proof over the cut's pure seams and the fill door:
 * per-family canned fills (terminal tail, search, fetch,
 * GitHub, device_files composers, edit, hands), the engine
 * net (generic derivation + blanks-only), the §1.5 caps,
 * the §1.6 secrets discipline on the serialized record,
 * and the regression leg — a payload-less record forms the
 * 123 rail outputs exactly, a payload record gains the
 * substance line + the TERMINAL family.
 *
 * Usage: StepsInfoFixture <tempdir> <laneRoot> <baseRoot>
 */
object StepsInfoFixture {
    private var passes = 0
    private var failures = 0

    private fun check(name: String, cond: Boolean, detail: String = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name ${if (detail.isNotEmpty()) "— $detail" else ""}")
        }
    }

    private fun step(id: String, icon: String, title: String): NovaSteps.Step =
        NovaSteps.Step(id, "tool", icon, title)

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name").readText()

        // ---------- Terminal ----------
        run {
            val tail = (1..500).joinToString("\n") { "line-$it" }
            val lines = NovaStepPayload.tailLines(tail)
            check("terminal.tail-capped-40", lines.size == 40, "size=${lines.size}")
            check("terminal.tail-kept", lines.last() == "line-500", "last=${lines.last()}")
            check("terminal.cut-marker", lines.first() == NovaStepPayload.CUT_MARKER, "first=${lines.first()}")
            val st = step("t1", "terminal", "Run in her Linux")
            val command = "git clone https://example.com/x.git && ls -la"
            st.detail = NovaStepPayload.clipLine(command, NovaStepPayload.DETAIL_CAP)
            val lastLine = tail.split("\n").last { it.isNotBlank() }.trim()
            NovaStepPayload.fillStep(
                st,
                NovaStepPayload.Payload(
                    found = "exit 0 — $lastLine",
                    contentLines = lines
                )
            )
            check("terminal.found-exit-line", st.found == "exit 0 — line-500", st.found)
            check("terminal.detail-full-command", st.detail == command, st.detail)
            check("terminal.termlines-on-step", st.termLines.size == 40 && st.termLines.last() == "line-500")
            // The shell-diff delta folds into the step.
            val d = NovaChatEdit.lineDiff("a\nb\nc", "a\nB\nc\nd")
            NovaStepPayload.fillStep(
                st,
                NovaStepPayload.Payload(diffLines = NovaStepPayload.capDiff(d.lines), adds = d.adds, dels = d.dels)
            )
            check("terminal.diff-delta", st.adds == d.adds && st.dels == d.dels && st.diffLines.isNotEmpty(),
                "adds=${st.adds} dels=${st.dels}")
            val doors = src("NovaChatDoors.kt")
            check("terminal.door-wiring", doors.contains("shellDiffDelta") && doors.contains("NovaStepPayload.tailLines(tail)"))
        }

        // ---------- Web search ----------
        run {
            val html = """
                <html><body>
                <a class="result__a" href="//duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.com%2Falpha&amp;rut=1">Alpha Page</a>
                <span class="result__snippet">Alpha snippet here.</span>
                <a class="result__a" href="//duckduckgo.com/l/?uddg=https%3A%2F%2Fexample.org%2Fbeta&amp;rut=2">Beta Page</a>
                <span class="result__snippet">Beta snippet here.</span>
                </body></html>
            """.trimIndent()
            val fetcher = NovaWeb.Fetcher { url -> NovaWeb.Fetched(200, html, url, "text/html") }
            val (text, payload) = NovaWeb.searchTextDetailed(fetcher, "alpha beta")
            check("search.text-formed", text.contains("Alpha Page"), text.take(80))
            check("search.sites-order", payload.sites == listOf("https://example.com/alpha", "https://example.org/beta"),
                payload.sites.toString())
            check("search.docs-order", payload.docs == listOf("Alpha Page", "Beta Page"), payload.docs.toString())
            check("search.found", payload.found == "2 results — Alpha Page", payload.found)
            check("search.pics-empty", payload.pics.isEmpty(), "the source returns no picture")
            val results = NovaStepPayload.consumeResults()
            check("search.results-stash", results != null && results.size == 2 && results.all { it.image.isEmpty() },
                results.toString())
            val st = step("s1", "search", "Search the web")
            NovaStepPayload.fillStep(st, payload)
            check("search.step-filled", st.sites.size == 2 && st.found == "2 results — Alpha Page")
        }

        // ---------- Web fetch ----------
        run {
            val bodyText = (1..20).joinToString(" ") { "word$it" } +
                "\nSecond paragraph carries the rest of the readable page text for the excerpt."
            val html = "<html><head><title>Page T</title>" +
                "<meta property=\"og:image\" content=\"/img/p.png\"></head>" +
                "<body><p>$bodyText</p></body></html>"
            check("fetch.og-absolute", NovaWeb.ogImageOf(html, "https://ex.com/dir/page") == "https://ex.com/img/p.png",
                NovaWeb.ogImageOf(html, "https://ex.com/dir/page"))
            val twHtml = "<html><head><meta name=\"twitter:image\" content=\"https://ex.com/tw.png\"></head></html>"
            check("fetch.og-twitter-fallback", NovaWeb.ogImageOf(twHtml, "https://ex.com/") == "https://ex.com/tw.png")
            check("fetch.og-none", NovaWeb.ogImageOf("<html><head></head></html>", "https://ex.com/").isEmpty())
            val fetcher = NovaWeb.Fetcher { _ -> NovaWeb.Fetched(200, html, "https://ex.com/dir/page", "text/html") }
            val (_, payload) = NovaWeb.fetchTextDetailed(fetcher, "https://ex.com/dir/page")
            check("fetch.found-title", payload.found == "Page T", payload.found)
            check("fetch.sites-final-url", payload.sites == listOf("https://ex.com/dir/page"), payload.sites.toString())
            check("fetch.excerpt-capped", payload.contentLines.size in 1..12, "n=${payload.contentLines.size}")
            check("fetch.pics-og", payload.pics.size == 1 && payload.pics[0].image == "https://ex.com/img/p.png" &&
                payload.pics[0].link == "https://ex.com/dir/page", payload.pics.toString())
            val results = NovaStepPayload.consumeResults()
            check("fetch.results-stash-image", results != null && results.size == 1 &&
                results[0].image == "https://ex.com/img/p.png", results.toString())
        }

        // ---------- GitHub ----------
        run {
            val repo = JSONObject()
                .put("full_name", "openmausbot/openmausbot")
                .put("description", "OpenMaus Bot for testing")
                .put("stargazers_count", 42)
                .put("html_url", "https://github.com/openmausbot/openmausbot")
                .put("owner", JSONObject().put("avatar_url", "https://avatars.example/u/1.png"))
            val p = NovaToolGithub.repoStepPayload(repo)
            check("github.repo-found", p.found.contains("openmausbot/openmausbot") && p.found.contains("★42") &&
                p.found.contains("OpenMaus Bot"), p.found)
            check("github.repo-sites", p.sites == listOf("https://github.com/openmausbot/openmausbot"))
            check("github.repo-pic-avatar", p.pics.size == 1 && p.pics[0].image == "https://avatars.example/u/1.png" &&
                p.pics[0].link == "https://github.com/openmausbot/openmausbot", p.pics.toString())
            fun repoItem(name: String, stars: Int, avatar: String) = JSONObject()
                .put("full_name", name).put("stargazers_count", stars)
                .put("html_url", "https://github.com/$name")
                .put("description", "desc of $name")
                .put("owner", JSONObject().put("avatar_url", avatar))
            val searchRoot = JSONObject().put("total_count", 7).put(
                "items",
                JSONArray().put(repoItem("a/one", 5, "https://avatars.example/u/a.png"))
                    .put(repoItem("b/two", 3, "https://avatars.example/u/b.png"))
                    .put(repoItem("c/three", 1, "https://avatars.example/u/c.png"))
            )
            val sp = NovaToolGithub.searchReposStepPayload(searchRoot)
            check("github.search-found", sp.found.startsWith("7 total — a/one"), sp.found)
            check("github.search-sites-docs", sp.sites.size == 3 && sp.docs.size == 3 && sp.sites.size <= 5,
                "${sp.sites.size}/${sp.docs.size}")
            check("github.search-pic-first-avatar", sp.pics.size == 1 && sp.pics[0].image == "https://avatars.example/u/a.png")
            val usersRoot = JSONObject().put("total_count", 2).put(
                "items",
                JSONArray().put(JSONObject().put("login", "harlem").put("avatar_url", "https://avatars.example/u/h.png")
                    .put("html_url", "https://github.com/harlem"))
            )
            val up = NovaToolGithub.searchUsersStepPayload(usersRoot)
            check("github.users-pic", up.pics.size == 1 && up.pics[0].image == "https://avatars.example/u/h.png")
            val gh = src("NovaToolGithub.kt")
            val chat = src("NovaChat.kt")
            check("github.stash-wiring", gh.contains("consumeStepPayload") && chat.contains("NovaToolGithub.consumeStepPayload()"))
        }

        // ---------- device_files composers ----------
        run {
            val readText = "— /x/y.txt (25 bytes) —\nfirst substance line\nsecond line\nthird line"
            val rp = NovaStepPayload.readPayload(readText, "y.txt")
            check("read.found", rp.found == "first substance line", rp.found)
            check("read.excerpt", rp.contentLines.first() == "first substance line" && rp.contentLines.size <= 12)
            check("read.docs", rp.docs == listOf("y.txt"))
            val listing = NovaPhoneTools.formatDirListing(
                "/sdcard",
                listOf(Triple("a.txt", false, 2048L), Triple("sub", true, 0L)),
                false
            )
            val lp = NovaStepPayload.listPayload(listing)
            check("list.found", lp.found.startsWith("2 entries — ") && lp.found.contains("a.txt"), lp.found)
            val photosText = "2 most recent photo(s):\n1. IMG_1.jpg — Jan 1, 2026 — 100 KB\n2. IMG_2.jpg — Dec 31, 2025 — 90 KB"
            val pp = NovaStepPayload.photosPayload(photosText)
            check("photos.found", pp.found == "2 photos — newest IMG_1.jpg (Jan 1, 2026)", pp.found)
            val searchText = "Found on the phone (storage, checked last): report.pdf (/x/report.pdf (12 KB))\nAlso found in memory."
            val sp2 = NovaStepPayload.searchPayload(searchText, "/x/report.pdf")
            check("filesearch.found", sp2.found.startsWith("Found on the phone"), sp2.found)
            check("filesearch.target", sp2.target == "/x/report.pdf", sp2.target)
            check("filesearch.also-docs", sp2.docs.any { it.contains("Also found") }, sp2.docs.toString())
            val tools = src("NovaPhoneTools.kt")
            check("photos.id-column", tools.contains("MediaStore.Images.Media._ID"))
        }

        // ---------- Edit ----------
        run {
            val st = step("e1", "edit", "Edit a message in this chat")
            NovaStepPayload.fillFound(st, "+3 −2 in Her message above")
            check("edit.found", st.found == "+3 −2 in Her message above", st.found)
            val bigDiff = (1..200).map { "+ line $it" }
            check("edit.diff-cap", NovaStepPayload.capDiff(bigDiff).size == 60,
                "n=${NovaStepPayload.capDiff(bigDiff).size}")
        }

        // ---------- Hands ----------
        run {
            val found = NovaStepPayload.foundOf("Tapped \"OK\" on the screen in front of you.")
            check("hands.found", found == "Tapped \"OK\" on the screen in front of you.", found)
            check("hands.found-cap", NovaStepPayload.foundOf("x".repeat(300)).length <= 120)
        }

        // ---------- Engine net ----------
        run {
            val out = "Cloned the repository.\nhttps://github.com/a/b is the home.\nMore detail follows here."
            val g = NovaStepPayload.deriveGeneric(out)
            check("net.found", g.found == "Cloned the repository.", g.found)
            check("net.sites", g.sites == listOf("https://github.com/a/b"), g.sites.toString())
            check("net.refusal-empty", NovaStepPayload.deriveGeneric("Not run — the gate refused.").isEmpty())
            check("net.failure-empty", NovaStepPayload.deriveGeneric("GitHub operation failed — HTTP 500.").isEmpty())
            // Blanks-only: a branch-filled found WINS.
            val adopted = step("a1", "search", "Search the web")
            adopted.found = "branch-filled findings"
            NovaStepPayload.fillStep(adopted, g, blanksOnly = true)
            check("net.blanks-only-wins", adopted.found == "branch-filled findings", adopted.found)
            val blank = step("a2", "search", "Search the web")
            NovaStepPayload.fillStep(blank, g, blanksOnly = true)
            check("net.blanks-filled", blank.found == "Cloned the repository.", blank.found)
            val engine = src("NovaStepEngine.kt")
            val chat = src("NovaChat.kt")
            check("net.funnel-wiring", engine.contains("out: String") && chat.contains("closeCall(ctx, call, threw, callOut)"))
        }

        // ---------- Caps ----------
        run {
            val st = step("c1", "search", "Search the web")
            NovaStepPayload.fillStep(
                st,
                NovaStepPayload.Payload(
                    found = "f".repeat(300),
                    sites = (1..20).map { "https://ex.com/$it" },
                    docs = (1..20).map { "doc $it" },
                    pics = (1..9).map { NovaSteps.Pic("https://ex.com/$it.png") },
                    contentLines = (1..40).map { "y".repeat(200) }
                )
            )
            check("caps.found", st.found.length <= NovaStepPayload.FOUND_CAP, "n=${st.found.length}")
            check("caps.sites", st.sites.size <= 10, "n=${st.sites.size}")
            check("caps.docs", st.docs.size <= 10, "n=${st.docs.size}")
            check("caps.pics", st.pics.size <= 4, "n=${st.pics.size}")
            val total = st.found.length + st.sites.sumOf { it.length } + st.docs.sumOf { it.length } +
                st.termLines.sumOf { it.length } + st.pics.sumOf { it.image.length }
            check("caps.payload-total", total <= NovaStepPayload.STEP_PAYLOAD_CAP, "total=$total")
            check("caps.content-cut-first", st.found.isNotEmpty() && st.termLines.sumOf { it.length } < 8000,
                "contentChars=${st.termLines.sumOf { it.length }}")
        }

        // ---------- Secrets ----------
        run {
            val rawKey = "sk-or-abcdefghijklmnopqrstuvwx1234"
            val rawToken = "ghp_ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
            val tail = "cloning https://$rawToken@github.com/a/b.git\nkey in log: $rawKey\ndone"
            val st = step("k1", "terminal", "Run in her Linux")
            NovaStepPayload.fillStep(
                st,
                NovaStepPayload.Payload(
                    found = "exit 0 — done",
                    contentLines = NovaStepPayload.tailLines(tail)
                )
            )
            val serialized = st.toJson().toString()
            check("secrets.key-absent", !serialized.contains(rawKey), "raw key in record")
            check("secrets.token-absent", !serialized.contains(rawToken), "raw token in record")
            check("secrets.redacted-present", serialized.contains("••••") || serialized.contains("\\u2022"), "no redaction marker")
        }

        // ---------- Regression: payload-less = the 123 form ----------
        run {
            val plain = JSONObject()
                .put("kind", "step").put("id", "r1").put("type", "tool").put("icon", "read")
                .put("title", "Read foo").put("detail", "").put("target", "/x/foo.txt")
                .put("state", "done").put("ts", 1000L).put("settledTs", 2000L)
            check("regression.text", NovaStepsView.railStepText(plain) == "Read foo.txt",
                NovaStepsView.railStepText(plain))
            check("regression.breakdown", NovaStepsView.railStepBreakdown(plain) == listOf("Read from:", "/x/foo.txt"),
                NovaStepsView.railStepBreakdown(plain).toString())
            val lines = NovaStepsView.railLines(JSONArray().put(plain))
            // vc223 §CODEX-STEPS re-form: the line's text is the
            // record's own title form now (the Codex title), and
            // the line carries its sheet title + status footer;
            // the breakdown is byte-the-same.
            check("regression.line", lines.size == 1 && lines[0].text == "Read foo" &&
                lines[0].sheetTitle == "Read foo" && lines[0].footer == "Completed \u00b7 1s" &&
                lines[0].substance.isEmpty() && lines[0].pics.isEmpty() &&
                lines[0].breakdown == listOf("Read from:", "/x/foo.txt"), lines.toString())
            // Serialization: a payload-less Step record carries
            // no found/pics keys (byte-identical shape to today).
            val bare = NovaSteps.Step("r2", "tool", "read", "Read foo")
            val bj = bare.toJson()
            check("regression.no-new-keys", !bj.has("found") && !bj.has("pics"), bj.toString())
            val filled = NovaSteps.Step("r3", "tool", "read", "Read foo")
            filled.found = "found things"
            filled.pics.add(NovaSteps.Pic("https://ex.com/p.png", "https://ex.com/", "P"))
            val fj = filled.toJson()
            check("regression.riders-when-nonempty", fj.optString("found") == "found things" &&
                fj.optJSONArray("pics")?.length() == 1, fj.toString())
            // Payload record: substance + payload under its head.
            val payloadRec = JSONObject(plain.toString())
                .put("found", "10 results — the repo")
                .put("pics", JSONArray().put(JSONObject().put("image", "https://ex.com/p.png")
                    .put("link", "https://ex.com/").put("label", "P")))
            val plines = NovaStepsView.railLines(JSONArray().put(payloadRec))
            check("regression.payload-substance", plines.size == 1 && plines[0].substance == "10 results — the repo",
                plines.toString())
            check("regression.payload-pics", plines.size == 1 && plines[0].pics.size == 1)
            // TERMINAL family forms for a shell record.
            val shell = JSONObject()
                .put("kind", "step").put("id", "r4").put("type", "tool").put("icon", "terminal")
                .put("title", "Run in her Linux").put("detail", "git clone https://ex.com/x.git")
                .put("state", "done").put("ts", 1000L).put("settledTs", 2000L)
            check("regression.terminal-family", NovaStepsView.railFamilyOf(shell) == "TERMINAL",
                NovaStepsView.railFamilyOf(shell))
            check("regression.terminal-text", NovaStepsView.railStepText(shell) == "Ran git clone https://ex.com/x.git",
                NovaStepsView.railStepText(shell))
            check("regression.terminal-head", NovaStepsView.railStepBreakdown(shell).firstOrNull() == "Ran:",
                NovaStepsView.railStepBreakdown(shell).toString())
            // The engine Row carries found.
            val rowSrc = src("NovaStepEngine.kt")
            check("regression.row-found", rowSrc.contains("val found: String"))
        }

        println("StepsInfoFixture: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
