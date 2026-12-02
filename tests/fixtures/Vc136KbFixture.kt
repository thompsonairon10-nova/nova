package com.nova.agent

import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipFile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc136KbFixture — host proof for vc136: she carries a coding
 * & debugging database inside her, consulted at her debugging
 * loop's cause-ranking step (INSPECTION-AND-DESIGN §§4-9).
 *
 * Sections (design §9 leg groups):
 *  schema    — every line of every JSONL file in kb/entries parses
 *              and validates against the §4 schema: per-kind
 *              required fields (exact field sets), stack ==
 *              file, id unique + well-formed, match_tokens
 *              3-10 lowercase, signatures verbatim-shaped,
 *              verified in {reproduced, documented} with a
 *              note, serialized caps (2,400 / 1,600) for
 *              EVERY entry — no sampling.
 *  index     — the built bundle (build-out/build/nova-kb.zip):
 *              member set exact, stack members byte-identical
 *              to the checked-in entries, the generated token
 *              map keys exactly the union of match_tokens,
 *              every entry in INDEX.md under its stack,
 *              MANIFEST counts == the files, the bundle's
 *              SHA-256 == the generated NovaKbPin.
 *  lookup    — the §7 grep road, mechanically: tokens from a
 *              canned verbatim symptom (drawn from real
 *              entries, named below) grep the stack file and
 *              return the expected entry id — one per stack,
 *              plus a cross-stack token case and a multi-hit
 *              ordering case (hits in authored order).
 *  miss      — a nonsense symptom returns no hit anywhere;
 *              the fail-soft prompt texts pinned verbatim
 *              (NovaContext block, LOCAL_SCOPE twin,
 *              phone-core sentence).
 *  extract   — the extraction leg's pure seams (isSafeKbPath
 *              prefix rule; kbMarkerText / kbMarkerCurrent
 *              grammar: current / stale / sha-mismatch /
 *              absent / corrupt) + the glue's source-shape
 *              pins (verify-before-unpack, raw copyEntry,
 *              marker last, journalled refusal, two call
 *              sites). The glue itself takes an Android
 *              Context — pinned at source shape here, proven
 *              on device, never faked on host (vc125 mould).
 *  budget    — bundle raw <= 4 MB; per-stack counts printed
 *              for the fence (the honest landed seed count).
 *  namescan  — the lane's name-rule scan over kb sources +
 *              the new shipped document + the generated
 *              INDEX: zero hits.
 *
 * Usage: Vc136KbFixture [tmpDir] [treeRoot] [apkPath]
 */
object Vc136KbFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, ok: Boolean, detail: Any? = "") {
        checks++
        if (ok) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private val STACKS = listOf(
        "android-kotlin", "python", "js-ts-node", "bash-linux-git", "network-http"
    )
    private val KINDS = setOf("error", "pattern", "reference")
    private val ID_RE = Regex("^kb-([a-z0-9-]+)-(error|pattern|reference)-(\\d{4})$")

    private fun sha256Hex(bytes: ByteArray): String {
        val d = MessageDigest.getInstance("SHA-256").digest(bytes)
        return d.joinToString("") { "%02x".format(it) }
    }

    private data class Entry(
        val stack: String,
        val lineNo: Int,
        val raw: String,
        val json: JSONObject
    ) {
        val id: String get() = json.getString("id")
        val kind: String get() = json.getString("kind")
        val tokens: List<String> get() =
            (0 until json.getJSONArray("match_tokens").length())
                .map { json.getJSONArray("match_tokens").getString(it) }
    }

    private fun loadEntries(tree: File): List<Entry> {
        val dir = File(tree, "kb/entries")
        val names = dir.listFiles()?.map { it.name }?.sorted() ?: emptyList()
        check(
            "schema.file-set (exactly the five stack files)",
            names == STACKS.map { "$it.jsonl" }.sorted(), names
        )
        val out = ArrayList<Entry>()
        for (stack in STACKS) {
            val f = File(dir, "$stack.jsonl")
            if (!f.isFile) continue
            val lines = f.readText(Charsets.UTF_8).split("\n")
                .let { if (it.last().isEmpty()) it.dropLast(1) else it }
            for ((i, line) in lines.withIndex()) {
                val where = "$stack.jsonl:${i + 1}"
                check("schema.no-blank-line $where", line.isNotBlank())
                val obj = try {
                    JSONObject(line)
                } catch (e: Exception) {
                    check("schema.parses $where", false, e.message)
                    continue
                }
                out.add(Entry(stack, i + 1, line, obj))
                validateEntry(obj, stack, line, where)
            }
        }
        val ids = out.map { it.id }
        check("schema.ids-unique (whole set)", ids.size == ids.toSet().size,
            ids.groupBy { it }.filter { it.value.size > 1 }.keys)
        return out
    }

    private fun keysOf(o: JSONObject): Set<String> =
        (o.names() ?: JSONArray()).let { names ->
            (0 until names.length()).map { names.getString(it) }.toSet()
        }

    private fun nonBlank(o: JSONObject, field: String): Boolean =
        o.optString(field, "").isNotBlank()

    private fun stringList(o: JSONObject, field: String): List<String>? {
        val a = o.optJSONArray(field) ?: return null
        return (0 until a.length()).map {
            a.optString(it, "\u0000BAD")
        }.takeIf { list -> list.none { s -> s == "\u0000BAD" || s.isBlank() } }
    }

    private fun validateEntry(o: JSONObject, stack: String, line: String, where: String) {
        val kind = o.optString("kind", "")
        check("schema.kind $where", kind in KINDS, kind)
        if (kind !in KINDS) return
        val common = setOf(
            "id", "kind", "stack", "title", "match_tokens", "verified", "verified_note"
        )
        val kindFields = when (kind) {
            "error" -> setOf("signatures", "causes", "cheapest_check", "fix", "verify")
            "pattern" -> setOf("presents", "cheapest_checks", "separates", "common_causes")
            else -> setOf("facts", "example")
        }
        val keys = keysOf(o)
        val required = common + (kindFields - "example")
        check(
            "schema.fields $where",
            keys.containsAll(required) && (keys - required).let {
                it.isEmpty() || (kind == "reference" && it == setOf("example"))
            },
            "keys=$keys"
        )
        val m = ID_RE.matchEntire(o.optString("id", ""))
        check(
            "schema.id $where",
            m != null && m.groupValues[1] == stack && m.groupValues[2] == kind &&
                o.optString("stack", "") == stack,
            o.optString("id", "")
        )
        val title = o.optString("title", "")
        check("schema.title $where", title.isNotBlank() && title.length <= 90, title)
        val toks = o.optJSONArray("match_tokens")
        check(
            "schema.match_tokens $where",
            toks != null && toks.length() in 3..10 &&
                (0 until toks.length()).all {
                    val t = toks.optString(it, "")
                    t.isNotEmpty() && t == t.lowercase() && !t.contains(" ")
                }
        )
        check(
            "schema.verified $where",
            o.optString("verified", "") in setOf("reproduced", "documented") &&
                nonBlank(o, "verified_note")
        )
        val cap = if (kind == "reference") 1600 else 2400
        check("schema.cap $where", line.length <= cap, "${line.length} > $cap")
        when (kind) {
            "error" -> {
                val sigs = stringList(o, "signatures")
                check("schema.signatures $where", sigs != null && sigs.isNotEmpty())
                val causes = o.optJSONArray("causes")
                var causesOk = causes != null && causes.length() in 1..4
                if (causesOk && causes != null) {
                    for (i in 0 until causes.length()) {
                        val c = causes.optJSONObject(i)
                        if (c == null ||
                            keysOf(c) != setOf("cause", "likelihood", "predicts") ||
                            !nonBlank(c, "cause") || !nonBlank(c, "predicts") ||
                            c.optString("likelihood", "") !in
                            setOf("high", "medium", "low")
                        ) {
                            causesOk = false
                        }
                    }
                }
                check("schema.causes $where", causesOk)
                val fix = stringList(o, "fix")
                check(
                    "schema.fix+check+verify $where",
                    fix != null && fix.isNotEmpty() &&
                        nonBlank(o, "cheapest_check") && nonBlank(o, "verify")
                )
            }
            "pattern" -> {
                val checksArr = stringList(o, "cheapest_checks")
                val cc = stringList(o, "common_causes")
                check(
                    "schema.pattern-fields $where",
                    nonBlank(o, "presents") && checksArr != null &&
                        checksArr.isNotEmpty() && nonBlank(o, "separates") &&
                        cc != null && cc.isNotEmpty()
                )
            }
            else -> {
                val facts = stringList(o, "facts")
                val ex = o.optString("example", "")
                check(
                    "schema.reference-fields $where",
                    facts != null && facts.size in 2..8 &&
                        (!o.has("example") || ex.length <= 300)
                )
            }
        }
    }

    // ---------- index: the built bundle against the entries ----------

    private fun indexSection(tree: File, entries: List<Entry>) {
        val bundleFile = File(tree, "build-out/build/nova-kb.zip")
        check("index.bundle-built", bundleFile.isFile, bundleFile.path)
        if (!bundleFile.isFile) return
        val bundleBytes = bundleFile.readBytes()
        check(
            "index.bundle-sha==pin (the shipped bundle hashes to NovaKbPin)",
            sha256Hex(bundleBytes) == NovaKbPin.SHA256,
            sha256Hex(bundleBytes)
        )
        check(
            "index.pin-delegation (NovaLinuxCore.KB_SHA256 IS the generated pin)",
            NovaLinuxCore.KB_SHA256 == NovaKbPin.SHA256
        )
        val members = HashMap<String, ByteArray>()
        ZipFile(bundleFile).use { z ->
            for (e in z.entries()) {
                members[e.name] = z.getInputStream(e).readBytes()
            }
        }
        val expectedMembers = STACKS.map { "kb/$it.jsonl" }.toSet() +
            setOf("kb/INDEX.md", "kb/MANIFEST.json")
        check(
            "index.member-set", members.keys == expectedMembers, members.keys
        )
        for (stack in STACKS) {
            val treeBytes = File(tree, "kb/entries/$stack.jsonl")
                .readBytes()
            check(
                "index.member-bytes==entries $stack",
                members["kb/$stack.jsonl"]?.contentEquals(treeBytes) == true
            )
        }
        // MANIFEST: counts + content hash recomputed.
        val manifest = try {
            JSONObject(String(members["kb/MANIFEST.json"]!!, Charsets.UTF_8))
        } catch (e: Exception) {
            check("index.manifest-parses", false, e.message)
            return
        }
        check(
            "index.manifest-total",
            manifest.optInt("entries_total", -1) == entries.size,
            manifest.optInt("entries_total", -1)
        )
        val counts = manifest.optJSONObject("counts")
        var countsOk = counts != null
        if (counts != null) {
            for (stack in STACKS) {
                val sc = counts.optJSONObject(stack)
                for (kind in KINDS) {
                    val want = entries.count { it.stack == stack && it.kind == kind }
                    if (sc == null || sc.optInt(kind, -1) != want) countsOk = false
                }
            }
        }
        check("index.manifest-counts==files", countsOk)
        val contentHash = MessageDigest.getInstance("SHA-256")
        for (stack in STACKS) {
            contentHash.update(
                File(tree, "kb/entries/$stack.jsonl").readBytes()
            )
        }
        contentHash.update(members["kb/INDEX.md"]!!)
        check(
            "index.manifest-content-sha",
            manifest.optString("content_sha256", "") ==
                contentHash.digest().joinToString("") { "%02x".format(it) }
        )
        // INDEX.md: header, per-entry presence, token map exact.
        val indexText = String(members["kb/INDEX.md"]!!, Charsets.UTF_8)
        check(
            "index.header (the bundle names itself as her database)",
            indexText.contains("her coding & debugging database") &&
                indexText.contains("database knowledge"),
            indexText.lineSequence().firstOrNull()
        )
        val missing = entries.filter { e ->
            !indexText.contains(e.id)
        }
        check("index.every-entry-listed", missing.isEmpty(),
            missing.map { it.id })
        val mapStart = indexText.indexOf("## Token map")
        check("index.token-map-present", mapStart >= 0)
        if (mapStart >= 0) {
            val map = HashMap<String, Set<String>>()
            for (line in indexText.substring(mapStart).split("\n")) {
                val parts = line.split(" | ")
                if (parts.size == 2 && parts[1].contains("kb-")) {
                    map[parts[0]] = parts[1].split(", ").map { it.trim() }.toSet()
                }
            }
            val want = HashMap<String, MutableSet<String>>()
            for (e in entries) {
                for (t in e.tokens) want.getOrPut(t) { HashSet() }.add(e.id)
            }
            check(
                "index.token-map-exact (keys = union of match_tokens; ids exact)",
                map == want.mapValues { it.value.toSet() },
                "map tokens ${map.size}, want ${want.size}"
            )
        }
        // The pin's versionCode is the build's code.
        val manifestXml = File(tree, "project/AndroidManifest.xml")
            .readText(Charsets.UTF_8)
        val vcInManifest = Regex("versionCode=\"(\\d+)\"")
            .find(manifestXml)?.groupValues?.get(1)?.toIntOrNull()
        check(
            "index.pin-version==manifest",
            vcInManifest != null && vcInManifest == NovaKbPin.VERSION_CODE,
            "manifest=$vcInManifest pin=${NovaKbPin.VERSION_CODE}"
        )
    }

    // ---------- lookup: the grep road, mechanically ----------

    /** The §7 lookup, as the shell road performs it. §7's
     *  rule is "take 2-4 tokens from the exact error text and
     *  grep the stack file" — the tokens that do the work are
     *  the DISTINCTIVE ones (a grep for "error" or "line"
     *  returns the whole file and proves nothing), so the
     *  mechanic here drops a small generic stoplist, ranks
     *  the rest by document frequency in the stack file
     *  (rarest first, longer token winning ties), takes the
     *  top 3, and greps: an entry hits when any chosen token
     *  appears in its serialized line (grep is a substring
     *  scan over the line). Hits in file order. */
    private val STOP_TOKENS = setOf(
        "error", "errors", "line", "file", "object", "type",
        "value", "code", "failed", "failure", "exception"
    )

    private fun lookup(lines: List<String>, symptom: String): List<JSONObject> {
        val candidates = symptom.lowercase()
            .split(Regex("[^a-z0-9_]+"))
            .filter { it.length >= 3 && it !in STOP_TOKENS }
            .distinct()
        val lowered = lines.map { it.lowercase() }
        val tokens = candidates
            .map { t -> t to lowered.count { it.contains(t) } }
            .sortedWith(compareBy({ it.second }, { -it.first.length }))
            .take(3).map { it.first }
        return lines.filter { line ->
            val low = line.lowercase()
            tokens.any { low.contains(it) }
        }.map { JSONObject(it) }
    }

    /** A plain token grep across lines (the INDEX road's
     *  second beat, when the stack is unclear). */
    private fun grepAny(lines: List<String>, vararg tokens: String): List<JSONObject> =
        lines.filter { line ->
            val low = line.lowercase()
            tokens.any { low.contains(it) }
        }.map { JSONObject(it) }

    private fun stackLines(tree: File, stack: String): List<String> =
        File(tree, "kb/entries/$stack.jsonl")
            .readText(Charsets.UTF_8).split("\n")
            .filter { it.isNotBlank() }

    private fun lookupSection(tree: File) {
        // One canned verbatim symptom per stack, drawn from
        // real entries (the symptom IS the entry's signature
        // text as a user would paste it).
        val cases = listOf(
            Triple(
                "android-kotlin",
                "java.lang.ClassCastException: class java.lang.String cannot be cast to class java.lang.Integer",
                "kb-android-kotlin-error-0021"
            ),
            Triple(
                "python",
                "json.decoder.JSONDecodeError: Expecting value: line 1 column 1 (char 0)",
                "kb-python-error-0023"
            ),
            Triple(
                "bash-linux-git",
                "bash: nosuchcmdxyz: command not found",
                "kb-bash-linux-git-error-0001"
            ),
            Triple(
                "js-ts-node",
                "TypeError: Cannot read properties of undefined (reading 'x')",
                "kb-js-ts-node-error-0003"
            ),
            Triple(
                "network-http",
                "curl: (7) Failed to connect to 127.0.0.1 port 59999 after 0 ms: Couldn't connect to server",
                "kb-network-http-error-0001"
            )
        )
        for ((stack, symptom, wantId) in cases) {
            val hits = lookup(stackLines(tree, stack), symptom)
            check(
                "lookup.hit $stack -> $wantId",
                hits.any { it.getString("id") == wantId },
                hits.map { it.getString("id") }
            )
        }
        // Cross-stack: the stack unclear, INDEX road — the
        // symptom's tokens are grepped across every stack
        // file; the named entries from two stacks must both
        // surface.
        val allHits = STACKS.flatMap { stack ->
            grepAny(stackLines(tree, stack), "permission", "denied")
        }.map { it.getString("id") }
        check(
            "lookup.cross-stack (permission denied surfaces in python + bash)",
            allHits.contains("kb-python-error-0022") &&
                allHits.contains("kb-bash-linux-git-error-0002"),
            allHits
        )
        // Multi-hit ordering: a broad TypeError symptom hits
        // several python entries; hits ride in authored
        // (file) order and the exact-signature entry is among
        // them.
        val multi = lookup(
            stackLines(tree, "python"),
            "TypeError: unsupported operand type(s) for +: 'int' and 'str'"
        ).map { it.getString("id") }
        check(
            "lookup.multi-hit-ordered (authored order, exact entry present)",
            multi.size >= 2 && multi == multi.sorted() &&
                multi.first() == "kb-python-error-0006" &&
                multi.contains("kb-python-error-0006"),
            multi
        )
    }

    // ---------- miss + wiring pins ----------

    private fun missSection(tree: File) {
        val nonsense = "zzzqqq blorp nonexistentfailure 9876"
        val anyHit = STACKS.any { stack ->
            lookup(stackLines(tree, stack), nonsense).isNotEmpty()
        }
        check("miss.nonsense-no-hit (fail-soft: no entry, no citation)", !anyHit)

        val src = File(tree, "project/src/com/nova/agent")
        val ctx = File(src, "NovaContext.kt").readText(Charsets.UTF_8)
        check(
            "miss.context-block (the standing lookup rule rides assemblePrompt)",
            ctx.contains("Your coding & debugging database (standing, when you debug)") &&
                ctx.contains("../kb/<stack>.jsonl") &&
                ctx.contains("my coding & debugging database lists"),
            ""
        )
        check(
            "miss.context-placement (the block stands after the answering line)",
            ctx.indexOf("Your coding & debugging database (standing") >
                ctx.indexOf("Answer the user's latest message helpfully and plainly."),
            ""
        )
        // vc212 (RP-212-9): the miss.local-twin leg retires with the
        // local seat — LOCAL_SCOPE is deleted whole; the rule's
        // standing form is the context placement pinned above.
        val core = File(tree, "project/assets/phone-core.txt")
            .readText(Charsets.UTF_8)
        check(
            "miss.phone-core-sentence (Area 7 names the database + the labelling rule)",
            core.contains("files/linux/kb") &&
                core.contains("names as database knowledge"),
            ""
        )
        val docs = File(tree, "project/assets/docs")
        // RE-PIN (build 65 freeze registration, 2026-11-23): the merged set
        // carries no flat debugging.md/coding-loop.md — the loop material
        // lives in quality/unified-loop.md, which names the lookup at its
        // cause-ranking step; the phrase check is unchanged.
        // RP-103S-11 (vc195 strip, owner's order 2026-11-29): the
        // loop document no longer ships — the cross-reference
        // leg retires with its subject. The database itself
        // (the kb bundle) and its phone-core sentence leg above
        // stand untouched; the absence is pinned so the
        // document cannot silently return.
        check(
            "miss.loop-cross-refs (RP-103S: the merged loop document no longer ships — the cross-reference retires with it)",
            !File(docs, "quality/unified-loop.md").exists(),
            ""
        )
    }

    // ---------- extraction: pure seams + the glue's shape ----------

    private fun extractSection(tree: File) {
        val accept = listOf(
            "kb/INDEX.md", "kb/MANIFEST.json", "kb/python.jsonl",
            "kb/android-kotlin.jsonl"
        )
        for (p in accept) {
            check("extract.accept $p", NovaLinuxCore.isSafeKbPath(p))
        }
        val refuse = listOf(
            "" to "empty",
            "kb" to "the bare prefix",
            "kb/" to "the bare prefix with slash",
            "kb/../usr/bin/bash" to "climbs out with ..",
            "kb/./python.jsonl" to "a . segment",
            "kb//python.jsonl" to "an empty segment",
            "/kb/python.jsonl" to "absolute",
            "kb\\python.jsonl" to "backslash separators",
            "usr/bin/bash" to "the payload's prefix, not the kb prefix",
            "source/INDEX.md" to "the source library's prefix, not the kb prefix",
            "KB/python.jsonl" to "the prefix is case-exact",
            "home/notes.txt" to "her home, not the kb prefix"
        )
        for ((p, why) in refuse) {
            check("extract.refuse ($why) $p", !NovaLinuxCore.isSafeKbPath(p))
        }

        val vc = 120
        val sha = sha256Hex("vc136 fixture bundle".toByteArray(Charsets.UTF_8))
        val otherSha = sha256Hex("some other bundle".toByteArray(Charsets.UTF_8))
        val text = NovaLinuxCore.kbMarkerText(vc, sha)
        check("extract.marker-grammar (<versionCode>:<sha256>:)",
            text == "$vc:$sha:", text)
        check(
            "extract.marker-round-trip",
            NovaLinuxCore.kbMarkerCurrent(text, vc, sha) &&
                NovaLinuxCore.kbMarkerCurrent(text + "\n", vc, sha)
        )
        check(
            "extract.marker-stale+future-refused",
            !NovaLinuxCore.kbMarkerCurrent(
                NovaLinuxCore.kbMarkerText(vc - 1, sha), vc, sha
            ) && !NovaLinuxCore.kbMarkerCurrent(
                NovaLinuxCore.kbMarkerText(vc + 1, sha), vc, sha
            )
        )
        check(
            "extract.marker-sha-mismatch-refused",
            !NovaLinuxCore.kbMarkerCurrent(
                NovaLinuxCore.kbMarkerText(vc, otherSha), vc, sha
            )
        )
        check(
            "extract.marker-absent-garbage-refused",
            !NovaLinuxCore.kbMarkerCurrent(null, vc, sha) &&
                !NovaLinuxCore.kbMarkerCurrent("", vc, sha) &&
                !NovaLinuxCore.kbMarkerCurrent("not a marker", vc, sha) &&
                !NovaLinuxCore.kbMarkerCurrent("$vc:$sha", vc, sha)
        )
        check(
            "extract.payload-grammar-not-kb-currency",
            !NovaLinuxCore.kbMarkerCurrent(
                "${NovaLinuxCore.PAYLOAD_VERSION}:${NovaLinuxCore.PAYLOAD_SHA256}:0:0:0",
                vc, sha
            )
        )

        check(
            "extract.pin-shape (the generated pin carries a full SHA-256)",
            NovaKbPin.SHA256.matches(Regex("[0-9a-f]{64}")), NovaKbPin.SHA256
        )
        check(
            "extract.names (design §3)",
            NovaLinuxCore.KB_ASSET == "nova-kb.zip" &&
                NovaLinuxCore.KB_MARKER_NAME == ".kb-marker" &&
                NovaLinuxCore.KB_NAME == "kb",
            "${NovaLinuxCore.KB_ASSET} / ${NovaLinuxCore.KB_MARKER_NAME}"
        )

        val linuxSrc = File(tree, "project/src/com/nova/agent/NovaLinux.kt")
            .readText(Charsets.UTF_8)
        val legStart = linuxSrc.indexOf("fun ensureKbInstalled")
        check("extract.leg-exists (NovaLinux.ensureKbInstalled)", legStart >= 0)
        if (legStart >= 0) {
            val legEnd = linuxSrc.indexOf("\n    private fun chmodTree", legStart)
                .let { if (it < 0) linuxSrc.length else it }
            val leg = linuxSrc.substring(legStart, legEnd)
            check(
                "extract.leg-verifies-before-unpacking",
                leg.indexOf("KB_SHA256") >= 0 &&
                    leg.indexOf("KB_SHA256") < leg.indexOf("copyEntry"),
                "sha check must precede extraction"
            )
            check(
                "extract.leg-writes-raw (entries ride copyEntry, never the adapting writeEntry)",
                leg.contains("copyEntry") && !leg.contains("writeEntry"),
                ""
            )
            check(
                "extract.leg-prefix-rule",
                leg.contains("isSafeKbPath"), ""
            )
            check(
                "extract.leg-marker-last",
                leg.indexOf("KB_MARKER_NAME") > leg.indexOf("copyEntry"),
                "marker write must follow extraction"
            )
            check(
                "extract.leg-witnessed-not-fatal (a failed leg journals; setup is never thrown away)",
                leg.contains("NovaJournal") && leg.contains("lastKbError"),
                ""
            )
            val callSites = Regex("ensureKbInstalled\\(ctx\\)")
                .findAll(linuxSrc).count()
            check(
                "extract.call-sites (the leg rides the job submit + the setup flow)",
                callSites == 2, callSites
            )
        }
    }

    // ---------- budget + name scan ----------

    private fun budgetSection(tree: File, entries: List<Entry>) {
        val bundleFile = File(tree, "build-out/build/nova-kb.zip")
        if (!bundleFile.isFile) {
            check("budget.bundle-built", false, bundleFile.path)
            return
        }
        var rawTotal = 0L
        ZipFile(bundleFile).use { z ->
            for (e in z.entries()) rawTotal += e.size
        }
        check(
            "budget.raw<=4MB (design §6)",
            rawTotal <= 4L * 1024 * 1024, "$rawTotal B"
        )
        for (stack in STACKS) {
            val es = entries.filter { it.stack == stack }
            val er = es.count { it.kind == "error" }
            val pa = es.count { it.kind == "pattern" }
            val re = es.count { it.kind == "reference" }
            println("KB-CENSUS $stack: $er error / $pa pattern / $re reference = ${es.size}")
        }
        println(
            "KB-CENSUS total: ${entries.size} entries, bundle raw $rawTotal B"
        )
    }

    private fun nameSection(tree: File) {
        val re = Regex("Muse", RegexOption.IGNORE_CASE)
        val targets = ArrayList<File>()
        targets.addAll(File(tree, "kb/entries").listFiles() ?: emptyArray())
        targets.add(File(tree, "project/assets/docs/coding-database.md"))
        val hits = targets.filter { it.isFile && re.containsMatchIn(it.readText(Charsets.UTF_8)) }
            .map { it.name }
        val bundleFile = File(tree, "build-out/build/nova-kb.zip")
        var indexHit = false
        if (bundleFile.isFile) {
            ZipFile(bundleFile).use { z ->
                val e = z.getEntry("kb/INDEX.md")
                if (e != null) {
                    indexHit = re.containsMatchIn(
                        String(z.getInputStream(e).readBytes(), Charsets.UTF_8)
                    )
                }
            }
        }
        check(
            "namescan.zero (kb sources + the new document + the generated INDEX)",
            hits.isEmpty() && !indexHit, hits
        )
    }

    // ---------- apk: the shipped bundle in the staged APK ----------

    private fun apkSection(apkPath: String?) {
        if (apkPath == null) {
            println("SKIP apk.bundle-sha (no apk argument)")
            return
        }
        val apk = File(apkPath)
        check("apk.staged", apk.isFile, apkPath)
        if (!apk.isFile) return
        ZipFile(apk).use { z ->
            val e = z.getEntry("assets/nova-kb.zip")
            check("apk.bundle-present", e != null)
            if (e != null) {
                check(
                    "apk.bundle-sha==pin",
                    sha256Hex(z.getInputStream(e).readBytes()) == NovaKbPin.SHA256
                )
            }
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = args.getOrNull(1)?.let { File(it) }
            ?.takeIf { File(it, "kb/entries/python.jsonl").isFile }
        if (tree == null) {
            println("Vc136KbFixture: FAIL — tree root not resolved (arg 2)")
            kotlin.system.exitProcess(1)
        }
        val entries = loadEntries(tree)
        indexSection(tree, entries)
        lookupSection(tree)
        missSection(tree)
        extractSection(tree)
        budgetSection(tree, entries)
        nameSection(tree)
        apkSection(args.getOrNull(2))

        if (failures > 0) {
            println("Vc136KbFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc136KbFixture: ALL PASS ($checks checks)")
    }
}
