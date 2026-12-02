package com.nova.agent

import java.io.File

/**
 * SlashCommandsGFixture — vc206 SECTION G (owner order
 * 2026-11-30 07:51 EST: "Fix the / commands it's not
 * letting my use touch them and it's not organized
 * alphabetical order i want everything on the app to be a
 * command even talking to sister").
 *
 * Legs:
 *  G1 (touch): the picker row construction in
 *      NovaMainActivity — a full-width clickable CONTAINER
 *      at a real row height, the click listener on the
 *      container; the bare WRAP_CONTENT TextView row (whose
 *      live target was only its glyphs) is gone.
 *  G2 (alphabetical): the live list stands alphabetical by
 *      shown name; filter tiers stand alphabetical inside;
 *      listText's groups and entries stand alphabetical.
 *  G3 (everything is a command): with every connector
 *      connected, EVERY ALL_TOOL_NAMES tool has a command;
 *      every NovaSettings.CATEGORIES page has a PAGE
 *      command driving setpage:<key>; the screens stand;
 *      no slash is duplicated; the two renamed settings
 *      slashes resolve (notifsettings / support); the Book
 *      screen (booktab) never shadows the book tool.
 *  G4 (/sister): the command resolves; the matcher carries
 *      his words as args; the seat intercepts to
 *      sisterSlashDoor; the door appends via
 *      NovaSister.append(SPEAKER_NOVA) and opens her panel
 *      bare through the face door; /group + /newchat ride
 *      the seat's door legs.
 *
 * Pure legs run against production classes with the
 * connector seam driven through connectedOverrideForTests
 * (the house idiom); source legs read the production
 * files from the tree root argument.
 */
object SlashCommandsGFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        if (cond) { passes++; println("PASS $name") }
        else { failures++; println("FAIL $name $detail") }
    }

    private fun finish() {
        println("SLASH-COMMANDS-G: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        NovaConnectorTools.connectedOverrideForTests = { emptySet() }
        try {
            orderSection()
            censusSection()
            sisterSection()
            sourceSection(args)
        } finally {
            NovaConnectorTools.connectedOverrideForTests = null
        }
        finish()
    }

    // ---------- G2: alphabetical everywhere ----------

    private fun orderSection() {
        val all = NovaSlashRegistry.all()
        check("G2: the live list is alphabetical by shown name (slash)",
            all.map { it.slash } == all.map { it.slash }.sortedBy { it.lowercase() },
            all.map { it.slash }.take(8).toString())
        check("G2: no slash is duplicated across the whole census",
            all.map { it.slash }.let { it.size == it.toSet().size },
            all.groupBy { it.slash }.filter { it.value.size > 1 }.keys.toString())
        val f = NovaSlashRegistry.filter("se")
        val fPrefix = f.filter { it.slash.startsWith("se") }
        val fRest = f.drop(fPrefix.size)
        check("G2: filter('se') — prefix tier first, alphabetical inside each tier",
            f.isNotEmpty() && fPrefix.isNotEmpty() && fRest.none { it.slash.startsWith("se") } &&
                fPrefix.map { it.slash } == fPrefix.map { it.slash }.sortedBy { it.lowercase() } &&
                fRest.map { it.slash } == fRest.map { it.slash }.sortedBy { it.lowercase() },
            f.map { it.slash }.toString())
        val lt = NovaSlashDispatch.listText(all)
        val entryLines = lt.lines().filter { it.startsWith("/") }
        check("G2: listText entries inside each group stand alphabetical (whole-text scan: group blocks sorted)",
            run {
                var ok = true
                var lastGroup = ""
                var lastInGroup = ""
                for (line in lt.lines()) {
                    when {
                        line.startsWith("/") -> {
                            val name = line.removePrefix("/").substringBefore(" ")
                            if (name < lastInGroup) ok = false
                            lastInGroup = name
                        }
                        line.isNotEmpty() && !line.startsWith("My commands") -> {
                            if (line < lastGroup) ok = false
                            lastGroup = line; lastInGroup = ""
                        }
                    }
                }
                ok
            })
        check("G2: listText names every listed command",
            entryLines.size == all.size, "lines=${entryLines.size} all=${all.size}")
    }

    // ---------- G3: the census ----------

    private fun censusSection() {
        val all = NovaSlashRegistry.all()
        // vc210 §C RE-PIN (RP-210-3, 2026-11-30): the
        // "blockers" Settings category is removed, so its
        // generated PAGE command leaves the census with it —
        // 93 -> 92 (20 settings pages), and the all-connected
        // census below 108 -> 107 (40 non-tool).
        // vc210 AMENDMENT (RP-210G-3, 2026-11-30, owner's
        // order — Google doors out): the disconnected census
        // is UNCHANGED at 92 — the three removed tools were
        // connector-gated, invisible with nothing connected
        // (tools shown 52 both before and after: 67-15 =
        // 64-12); only the all-connected census below moves.
        // vc211 §F RE-PIN (RP-211-6, 2026-11-30): the diff
        // tool joins the roster (65 tools) and is curated
        // above — it is not connector-gated, so both
        // censuses move +1: disconnected 92 -> 93 (53 tools
        // shown), all-connected 104 -> 105 (65 tools).
        check("G3: census with nothing connected is 92 (52 tools + 10 extras + 10 screens + 20 settings pages) [vc218 §ENGINE-WIRING: 91 -> 92, the engines door joins the roster, not connector-gated, curated in NovaSlashRegistry]",
            all.size == 92, "all=${all.size}")
        val pages = all.filter { it.route == NovaSlashRegistry.Route.PAGE }
        check("G3: every Settings category has its PAGE command (20, generated from CATEGORIES)",
            NovaSettings.CATEGORIES.all { cat ->
                pages.any { p ->
                    p.target == "setpage:${cat.key}" &&
                        p.slash == when (cat.key) {
                            "notifications" -> "notifsettings"
                            "help" -> "support"
                            else -> cat.key
                        }
                }
            })
        check("G3: the renamed settings slashes resolve to their pages",
            NovaSlashRegistry.bySlash("notifsettings")?.target == "setpage:notifications" &&
                NovaSlashRegistry.bySlash("support")?.target == "setpage:help")
        check("G3: the screens stand as PAGE commands (chat/ideas/goals/feeds/booktab/video/people/today/catalogue/cabinet)",
            listOf("chat", "ideas", "goals", "feeds", "booktab", "video", "people", "today", "catalogue", "cabinet")
                .all { NovaSlashRegistry.bySlash(it)?.route == NovaSlashRegistry.Route.PAGE })
        check("G3: the Book screen (booktab) never shadows the book TOOL command",
            NovaSlashRegistry.bySlash("book")?.route == NovaSlashRegistry.Route.TOOL &&
                NovaSlashRegistry.bySlash("booktab")?.target == "book")
        check("G3: the Cabinet rides its standing setpage door",
            NovaSlashRegistry.bySlash("cabinet")?.target == "setpage:cabinet")
        // All fifteen connectors connected: every tool has
        // a command, and the eight new ones resolve.
        NovaConnectorTools.connectedOverrideForTests = { NovaConnectorTools.CONNECTOR_TOOLS.toSet() }
        try {
            val full = NovaSlashRegistry.all()
            val tools = full.filter { it.route == NovaSlashRegistry.Route.TOOL }
            check("G3: all-connected census is 104 (64 tools + 40 non-tool) [vc218 §ENGINE-WIRING: 103 -> 104, the engines door joins]",
                full.size == 104 && tools.size == 64, "all=${full.size} tools=${tools.size}")
            check("G3: EVERY tool in ALL_TOOL_NAMES has a command while connected",
                tools.map { it.tool }.toSet() == NovaBrains.ALL_TOOL_NAMES.toSet())
            check("G3: the five standing new connector commands resolve while connected",
                listOf("youtube", "x", "linkedin", "slack", "notion")
                    .all { NovaSlashRegistry.bySlash(it)?.connectorGated == true })
            check("G3: the three Google commands do NOT resolve even while connected [RP-210G-3]",
                listOf("gmail", "gcal", "gdrive")
                    .all { NovaSlashRegistry.bySlash(it) == null })
            check("G3: every listed tool command is curated (none stands raw in More)",
                tools.all { it.curated } && tools.none { it.group == "More" },
                tools.filter { !it.curated }.map { it.tool }.toString())
        } finally {
            NovaConnectorTools.connectedOverrideForTests = { emptySet() }
        }
        check("G3: a disconnected connector's command is absent (/youtube does not resolve)",
            NovaSlashRegistry.bySlash("youtube") == null)
    }

    // ---------- G4: /sister ----------

    private fun sisterSection() {
        check("G4: /sister resolves as a command",
            NovaSlashRegistry.bySlash("sister")?.target == "sister")
        val m = NovaSlashTrigger.match("/sister tell her the build froze")
        check("G4: '/sister <words>' matches with his words as args, verbatim",
            m.kind == NovaSlashTrigger.Kind.RUN && m.command?.slash == "sister" &&
                m.args == "tell her the build froze",
            "kind=${m.kind} args=<${m.args}>")
        val bare = NovaSlashTrigger.match("/sister")
        check("G4: bare '/sister' matches with empty args (the panel form)",
            bare.kind == NovaSlashTrigger.Kind.RUN && bare.args.isEmpty())
        check("G3: /group and /newchat resolve as doors",
            NovaSlashRegistry.bySlash("group")?.target == "group-sheet" &&
                NovaSlashRegistry.bySlash("newchat")?.target == "new-chat")
    }

    // ---------- source legs ----------

    private fun agentDir(args: Array<String>): File? {
        val candidates = ArrayList<File>()
        for (a in args) {
            candidates.add(File(a, "project/src/com/nova/agent"))
            candidates.add(File(a, "src/com/nova/agent"))
            candidates.add(File(a, "com/nova/agent"))
            candidates.add(File(a))
        }
        candidates.add(File("project/src/com/nova/agent"))
        candidates.add(File("tree/project/src/com/nova/agent"))
        for (c in candidates) if (File(c, "NovaChat.kt").isFile) return c
        return null
    }

    private fun sourceSection(args: Array<String>) {
        val dir = agentDir(args)
        if (dir == null) {
            println("SKIP source pins: production source tree not readable from the harness host")
            return
        }
        fun src(name: String): String {
            val f = File(dir, name)
            return if (f.isFile) f.readText() else ""
        }
        val act = src("NovaMainActivity.kt")
        val chat = src("NovaChat.kt")
        val reg = src("NovaSlashRegistry.kt")
        // G1: the row is a full-width clickable container.
        val picker = act.substringAfter("private fun refreshSlashPicker()").substringBefore("private fun onSlashPick")
        check("G1: the picker row is a full-width container at a real row height (MATCH_PARENT x 46dp)",
            picker.contains("ViewGroup.LayoutParams.MATCH_PARENT, NovaUi.dp(this, 46)"),
            picker.take(200))
        check("G1: the row container itself is clickable and carries the pick listener",
            picker.contains("row.isClickable = true") && picker.contains("row.setOnClickListener { onSlashPick(cmd) }"))
        check("G1: the bare-TextView row construction is gone (the glyphs-only target with it)",
            !picker.contains("val row = NovaUi.text(this, \"/\${cmd.slash}"))
        check("G1: the text rides INSIDE the row container",
            picker.contains("row.addView(rowText)"))
        // G4: the seat intercept + the door + the face doors.
        check("G4: the slash seat intercepts /sister before dispatch (its words ride the match)",
            chat.contains("if (slashMatch.command?.slash == \"sister\")") &&
                chat.contains("sisterSlashDoor(slashMatch.args)"))
        val door = chat.substringAfter("private fun sisterSlashDoor").substringBefore("private fun runBusSyncTool")
        check("G4: the door appends his words via the thread's own road (NovaSister.append, SPEAKER_NOVA, verbatim words)",
            door.contains("NovaSister.append(dir, NovaSister.SPEAKER_NOVA, words, System.currentTimeMillis())"))
        check("G4: the door crosses at once when the road stands open, on the bus's own sync calls",
            door.contains("NovaBus.roadOpen(root)") && door.contains("NovaBus.runSync(") &&
                door.contains("surfaceSisterArrivals()"))
        check("G4: the door names the closed road plainly instead of faking a send",
            door.contains("the bus road is closed"))
        check("G4: bare /sister opens her panel through the face door; the face doors stand",
            door.contains("act.openSisterPanelDoor()") &&
                act.contains("fun openSisterPanelDoor()") && act.contains("fun openGroupPanelDoor()"))
        check("G3: the seat splits setpage: targets into show's two arguments",
            chat.contains("outcome.target.startsWith(\"setpage:\")") && chat.contains("act.show(\"setpage\", key)"))
        check("G3: the seat's door legs open the group sheet and start a new chat",
            chat.contains("\"group-sheet\"") && chat.contains("act.openGroupPanelDoor()") &&
                chat.contains("\"new-chat\""))
        check("G4: a picker tap on /sister fills it for his words",
            act.contains("if (cmd.slash == \"sister\")") && act.contains("val fill = \"/sister \""))
        check("G3: the registry generates the settings pages from CATEGORIES (no hand list to drift)",
            reg.contains("NovaSettings.CATEGORIES.map"))
        check("G2: the registry sorts the live list by shown name",
            reg.contains("sortedBy { it.slash.lowercase() }"))
    }
}
