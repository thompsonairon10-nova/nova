package com.nova.agent

import java.io.File

/**
 * SlashCommandsFixture — host proof for the slash-commands
 * layer (PINNED-SLASH-COMMANDS; lane nova-slashcommands,
 * DESIGN.md dispatch contract), prepared against the 148 /
 * 15.5.56 base and RECONCILED to the frozen 157 / 15.5.65
 * base at the build-66 lane (2026-11-23).
 *
 * The grammar of record is the lane's Python battery
 * (nova-slashcommands/tests/test_slash.py): this fixture
 * mirrors its matcher/picker cases 1:1 against the REAL
 * Kotlin sources (no mirror), and re-pins its registry
 * counts to this base's truth — ALL_TOOL_NAMES carries 43
 * tools on 157 (eight appended since the 148 prep base:
 * self_view, cli_hub, snaga_bridge, rewrite_doc, self_drive,
 * build_project, self_maintain, nova_update), so the live
 * list is 43 entries with no connector connected (36 tool
 * commands + 7 doors/pages) and 50 with all seven
 * connectors connected. The nine uncurated tools
 * (phone_hands + the eight additions) are the growth rule's
 * live proof on this base: uncurated, "More" group.
 * BUILD 68 (vc160) RE-PIN (2026-11-24, this freeze's
 * registration): browser_job (Slot 65) appends after
 * nova_update — ALL_TOOL_NAMES carries 44; the live list
 * is 44 entries with no connector connected (37 tool
 * commands + 7 doors/pages) and 51 with all seven
 * connectors connected; the uncurated tools are ten
 * (phone_hands + the nine additions).
 * vc206 (Section G) RE-PIN (RP-206-G1…G7, 2026-11-30):
 * ALL_TOOL_NAMES carries 67 and CONNECTOR_TOOLS fifteen;
 * Section G3 curated every tool, generated a PAGE command
 * per Settings category + the screens, and added /sister,
 * /group, /newchat; Section G2 made every listing
 * alphabetical by shown name. The live list is 93 with
 * nothing connected (52 tools + 41 others) and 100 with
 * the old seven connected. SlashCommandsGFixture carries
 * the Section G legs proper.
 *
 * Two halves, in the house idiom (Vc104ChatTerminalFixture):
 *  1. PURE legs against the production NovaSlashTrigger /
 *     NovaSlashRegistry / NovaSlashDispatch, with the
 *     connector list driven through NovaConnectorTools'
 *     fixture seam (connectedOverrideForTests — the
 *     Vc108/Vc118B idiom; production code never sets it).
 *  2. SOURCE-SHAPE legs reading the production files: the
 *     send seat sits after the existing slash doors and
 *     before the transcript append; TOOL turns re-enter the
 *     send path as ordinary turns (no NovaGate in the seat —
 *     the gates live in the turn path the turn re-enters);
 *     no pending-command state exists anywhere; the
 *     composer picker card is built above the composer strip
 *     and follows the pure picker grammar.
 *
 * Usage: SlashCommandsFixture [args…] — any arg may be the
 * tree root, the source root or the agent source dir; the
 * production sources are located from the first arg that
 * resolves. With no resolvable root the source legs are
 * SKIPPED and said so (the Vc66InsetsFixture idiom).
 *
 * Compile with the production classes (the freeze battery
 * form) — NovaSlashTrigger/Registry/Dispatch ride the
 * shipped build's classes-kotlin like every other fixture
 * subject.
 */
object SlashCommandsFixture {
    private var failures = 0
    private var passes = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        if (cond) {
            passes++
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun finish() {
        println("SLASH-COMMANDS: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        // The connector seam starts from a known state: no
        // connector connected (the host has no doors at all).
        NovaConnectorTools.connectedOverrideForTests = { emptySet() }
        try {
            registrySection()
            matcherSection()
            pickerSection()
            dispatchSection()
            sourceSection(args)
        } finally {
            NovaConnectorTools.connectedOverrideForTests = null
        }
        finish()
    }

    // ---------- 1. the live registry ----------

    private fun registrySection() {
        val all = NovaSlashRegistry.all()
        val tools = all.filter { it.route == NovaSlashRegistry.Route.TOOL }
        check(
            "registry: one TOOL command per real tool minus the 15 disconnected connectors (52 on this base) [RP-206-G1: was 37 of 7 — vc206's census is 67 tools / 15 connectors]",
            tools.size == 52, "tools=${tools.size}"
        )
        check(
            "registry: the full live list is 93 with nothing connected (52 tools + 41 doors/pages/screens/settings) [RP-206-G2: was 44 — Section G3 completed the census]",
            all.size == 93, "all=${all.size}"
        )
        check(
            "registry: the live list stands ALPHABETICAL by shown name and its TOOL set is ALL_TOOL_NAMES minus the disconnected connectors [RP-206-G3: G2's alphabetical order supersedes the build order]",
            all.map { it.slash } == all.map { it.slash }.sortedBy { x -> x.lowercase() } &&
                tools.map { it.tool }.toSet() == (NovaBrains.ALL_TOOL_NAMES - NovaConnectorTools.CONNECTOR_TOOLS).toSet(),
            tools.map { it.tool }.toString()
        )
        check(
            "registry: no removed tool offered (sendToPC/write_file/google_workspace/consult_self)",
            tools.none { it.tool in listOf("sendToPC", "write_file", "google_workspace", "consult_self") }
        )
        check(
            "registry: /key is NOT offered (removed vc118-A)",
            NovaSlashRegistry.bySlash("key") == null
        )
        check(
            "registry: every existing door offered (model/compress/term/systems/skills) plus settings + help",
            listOf("model", "compress", "term", "systems", "skills", "settings", "help")
                .all { NovaSlashRegistry.bySlash(it) != null }
        )
        check(
            "registry: aliases resolve (rules -> systems, commands -> help, tabs -> fileit)",
            NovaSlashRegistry.bySlash("rules")?.slash == "systems" &&
                NovaSlashRegistry.bySlash("commands")?.slash == "help" &&
                NovaSlashRegistry.bySlash("tabs")?.slash == "fileit"
        )
        check(
            "registry: aliases unique across the live list",
            all.flatMap { listOf(it.slash) + it.aliases }.let { it.size == it.toSet().size }
        )
        check(
            "registry: a disconnected connector's command is absent — /github does not resolve",
            NovaSlashRegistry.bySlash("github") == null
        )
        check(
            "registry: phone_hands is CURATED since vc206 (Section G3) — /hands in Phone & apps [RP-206-G4: the growth-rule raw form is retired; every standing tool is curated]",
            NovaSlashRegistry.bySlash("hands").let {
                it != null && it.tool == "phone_hands" && it.curated && it.group == "Phone & apps"
            }
        )
        check(
            "registry: nova_update is CURATED since vc206 (Section G3) — /update [RP-206-G4]",
            NovaSlashRegistry.bySlash("update").let {
                it != null && it.tool == "nova_update" && it.curated
            }
        )
        check(
            "registry: curation covers EVERY listed tool (52 of 52) since vc206 (Section G3) [RP-206-G5: was 27]",
            tools.count { it.curated } == 52,
            "curated-tools=${tools.count { it.curated }}"
        )
        // All seven connectors connected: the list grows by
        // exactly the connector block, in shipped order.
        NovaConnectorTools.connectedOverrideForTests = {
            setOf("github", "plaid", "spotify", "dropbox", "zoom", "instagram", "facebook")
        }
        try {
            val full = NovaSlashRegistry.all()
            val fullTools = full.filter { it.route == NovaSlashRegistry.Route.TOOL }
            check(
                "registry: with the seven connected the list is 100 (59 tools + 41 doors/pages/screens/settings) [RP-206-G6: was 51]",
                full.size == 100 && fullTools.size == 59, "all=${full.size} tools=${fullTools.size}"
            )
            check(
                "registry: the seven-connected list is alphabetical and its TOOL set is ALL_TOOL_NAMES minus the eight still-disconnected connectors [RP-206-G3]",
                full.map { it.slash } == full.map { it.slash }.sortedBy { x -> x.lowercase() } &&
                    fullTools.map { it.tool }.toSet() ==
                        (NovaBrains.ALL_TOOL_NAMES - (NovaConnectorTools.CONNECTOR_TOOLS - setOf("github", "plaid", "spotify", "dropbox", "zoom", "instagram", "facebook"))).toSet()
            )
            check(
                "registry: the 7 connector commands are flagged connector-gated",
                fullTools.count { it.connectorGated } == 7
            )
            check(
                "registry: /finance resolves to the plaid tool while connected",
                NovaSlashRegistry.bySlash("finance")?.tool == "plaid"
            )
        } finally {
            NovaConnectorTools.connectedOverrideForTests = { emptySet() }
        }
    }

    // ---------- 2. the send matcher (Python battery cases, 1:1) ----------

    private fun expectMatch(name: String, raw: String, kind: NovaSlashTrigger.Kind, slash: String?, args: String) {
        val m = NovaSlashTrigger.match(raw)
        check(
            name,
            m.kind == kind && (slash == null || m.command?.slash == slash) && m.args == args,
            "kind=${m.kind} slash=${m.command?.slash} args=<${m.args}>"
        )
    }

    private fun matcherSection() {
        expectMatch("matcher '/search cats' runs search with 'cats'", "/search cats", NovaSlashTrigger.Kind.RUN, "search", "cats")
        expectMatch("matcher '/SEARCH cats' (case-insensitive name)", "/SEARCH cats", NovaSlashTrigger.Kind.RUN, "search", "cats")
        expectMatch("matcher '/' alone shows the list", "/", NovaSlashTrigger.Kind.SHOW_LIST, null, "")
        expectMatch("matcher '/zzz foo' is not a command (unknown falls through)", "/zzz foo", NovaSlashTrigger.Kind.NOT_A_COMMAND, null, "")
        expectMatch("matcher 'hello /search cats' is not a command (mid-sentence slash)", "hello /search cats", NovaSlashTrigger.Kind.NOT_A_COMMAND, null, "")
        expectMatch("matcher 'check example.com/a/b' is not a command (a path)", "check example.com/a/b", NovaSlashTrigger.Kind.NOT_A_COMMAND, null, "")
        expectMatch("matcher '/rules' resolves the systems door by alias", "/rules", NovaSlashTrigger.Kind.RUN, "systems", "")
        expectMatch("matcher '/tabs note this' resolves fileit by alias, args verbatim", "/tabs note this", NovaSlashTrigger.Kind.RUN, "fileit", "note this")
        expectMatch("matcher '/term ls' resolves in the registry (dispatch stays with NovaTermTrigger's earlier seat)", "/term ls", NovaSlashTrigger.Kind.RUN, "term", "ls")
        expectMatch("matcher '/search' with blank args still RUNs (AskArgs at dispatch, never a blank run)", "/search", NovaSlashTrigger.Kind.RUN, "search", "")
        expectMatch("matcher '/image a  red\\nfox' keeps args verbatim (internal spacing + newline)", "/image a  red\nfox", NovaSlashTrigger.Kind.RUN, "image", "a  red\nfox")
        expectMatch("matcher '/github x' while disconnected is not a command (never offers what she cannot run)", "/github x", NovaSlashTrigger.Kind.NOT_A_COMMAND, null, "")
        expectMatch("matcher '' is not a command", "", NovaSlashTrigger.Kind.NOT_A_COMMAND, null, "")
    }

    // ---------- 3. the picker grammar (Python battery cases, 1:1) ----------

    private fun pickerSection() {
        check("picker opens on '/' (fragment is empty)", NovaSlashTrigger.pickerFragment("/") == "")
        check("picker opens on '/se' (fragment 'se')", NovaSlashTrigger.pickerFragment("/se") == "se")
        check("picker fragment is lowercased ('/Se' -> 'se')", NovaSlashTrigger.pickerFragment("/Se") == "se")
        check("picker stays shut mid-sentence ('hi /')", NovaSlashTrigger.pickerFragment("hi /") == null)
        check("picker stays shut after a space ('/se arch')", NovaSlashTrigger.pickerFragment("/se arch") == null)
        check("picker stays shut after a newline", NovaSlashTrigger.pickerFragment("/se\narch") == null)
        check(
            "filter: empty fragment returns the whole live list",
            NovaSlashRegistry.filter("") == NovaSlashRegistry.all()
        )
        check(
            "filter: prefix matches rank first ('se' leads with a slash that starts with it)",
            NovaSlashRegistry.filter("se").firstOrNull()?.slash?.startsWith("se") == true,
            NovaSlashRegistry.filter("se").map { it.slash }.toString()
        )
        check(
            "filter: plain-words search reaches labels/groups ('mail' finds the inbox command)",
            NovaSlashRegistry.filter("mail").any { it.slash == "inbox" }
        )
    }

    // ---------- 4. dispatch ----------

    private fun dispatchSection() {
        val turn = NovaSlashDispatch.dispatch(NovaSlashTrigger.match("/search cats"))
        check(
            "dispatch: TOOL + args expands the template into one ordinary turn",
            turn is NovaSlashDispatch.Outcome.Turn && turn.text == "Search the web for: cats",
            turn.toString()
        )
        val verbatim = NovaSlashDispatch.dispatch(NovaSlashTrigger.match("/image a  red\nfox"))
        check(
            "dispatch: {args} is replaced verbatim (spacing + newline ride)",
            verbatim is NovaSlashDispatch.Outcome.Turn && verbatim.text == "Make a picture: a  red\nfox",
            verbatim.toString()
        )
        val ask = NovaSlashDispatch.dispatch(NovaSlashTrigger.match("/search"))
        check(
            "dispatch: TOOL without args asks for arguments (nothing fires blank)",
            ask is NovaSlashDispatch.Outcome.AskArgs && ask.command.slash == "search"
        )
        check(
            "dispatch: the argument ask names the command and its hint, and holds no state",
            NovaSlashDispatch.askArgsText(NovaSlashRegistry.bySlash("search")!!)
                .let { it.contains("/search") && it.contains("what to search for") }
        )
        val door = NovaSlashDispatch.dispatch(NovaSlashTrigger.match("/model"))
        check(
            "dispatch: DOOR routes back to the door's own surface (model-picker)",
            door is NovaSlashDispatch.Outcome.Door && door.target == "model-picker"
        )
        val page = NovaSlashDispatch.dispatch(NovaSlashTrigger.match("/settings"))
        check(
            "dispatch: PAGE routes to its surface (settings)",
            page is NovaSlashDispatch.Outcome.Page && page.target == "settings"
        )
        val self = NovaSlashDispatch.dispatch(NovaSlashTrigger.match("/help"))
        check(
            "dispatch: SELF (/help) shows the list",
            self is NovaSlashDispatch.Outcome.ShowList
        )
        val bare = NovaSlashDispatch.dispatch(NovaSlashTrigger.match("/"))
        check(
            "dispatch: a bare '/' match shows the list",
            bare is NovaSlashDispatch.Outcome.ShowList
        )
        check(
            "dispatch: list text is grouped and names the commands",
            NovaSlashDispatch.listText(NovaSlashRegistry.all()).let {
                it.startsWith("My commands:") && it.contains("/search — Search the web") && it.contains("Web")
            }
        )
    }

    // ---------- 5. source-shape legs ----------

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
        for (c in candidates) {
            if (File(c, "NovaChat.kt").isFile) return c
        }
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
        val chatSrc = src("NovaChat.kt")
        val actSrc = src("NovaMainActivity.kt")
        val triggerSrc = src("NovaSlashTrigger.kt")
        val registrySrc = src("NovaSlashRegistry.kt")
        val dispatchSrc = src("NovaSlashDispatch.kt")
        check(
            "source: the three slash files stand in the agent source dir",
            triggerSrc.isNotEmpty() && registrySrc.isNotEmpty() && dispatchSrc.isNotEmpty()
        )
        check(
            "source: the slash layer is Android-free (no android import in any of the three)",
            !triggerSrc.contains("import android") && !registrySrc.contains("import android") &&
                !dispatchSrc.contains("import android")
        )
        check(
            "source: the registry builds from the real registry (iterates ALL_TOOL_NAMES, reads the connector seam)",
            registrySrc.contains("for (name in NovaBrains.ALL_TOOL_NAMES)") &&
                registrySrc.contains("NovaConnectorTools.connectedToolNames()")
        )

        // The send seat: after the existing slash doors,
        // before the transcript append.
        val idxCompress = chatSrc.indexOf("== \"/compress\"")
        val idxTerm = chatSrc.indexOf("NovaTermTrigger.match(text)")
        val idxSystems = chatSrc.indexOf("NovaSystemsDoor.isDoor")
        val idxSlash = chatSrc.indexOf("NovaSlashTrigger.match(text)")
        val idxAppend = chatSrc.indexOf("appendMessage(\"user\", intake.textToStore")
        check(
            "source: the slash seat stands after the existing doors (/compress, /term, /systems) and before the transcript append",
            idxCompress >= 0 && idxTerm > idxCompress && idxSystems > idxTerm &&
                idxSlash > idxSystems && idxAppend > idxSlash,
            "compress=$idxCompress term=$idxTerm systems=$idxSystems slash=$idxSlash append=$idxAppend"
        )
        val seat = if (idxSlash >= 0 && idxAppend > idxSlash) chatSrc.substring(idxSlash, idxAppend) else ""
        check(
            "source: the seat is owner-only (machine sends skip it — a job's text is not a command)",
            idxSlash >= 0 && chatSrc.substring(maxOf(0, idxSlash - 200), idxSlash).contains("if (!machine)")
        )
        check(
            "source: a TOOL turn re-enters the send path with the expanded text (stored as typed; the raw command line is never stored)",
            seat.contains("sendInternal(outcome.text, attachment, machine, cronOrigin)")
        )
        check(
            "source: NO NovaGate in the seat (approvals live in the ordinary turn path the turn re-enters — same gates as plain words, by construction)",
            seat.isNotEmpty() && !seat.contains("NovaGate") && !seat.contains("awaitApproval") && !seat.contains("gateAsk")
        )
        check(
            "source: AskArgs answers through the one-line ask (askArgsText via surfaceNote)",
            seat.contains("NovaSlashDispatch.askArgsText(outcome.command)") && seat.contains("surfaceNote(")
        )
        check(
            "source: NO pending-command state anywhere (no pendingSlash field, no consumed flow answer)",
            !chatSrc.contains("pendingSlash") && !actSrc.contains("pendingSlash")
        )
        check(
            "source: SHOW_LIST / bare '/' answers with the grouped list text",
            seat.contains("NovaSlashDispatch.listText(NovaSlashRegistry.all())")
        )
        check(
            "source: a DOOR outcome falls through to the door's own interceptor after the seat's own two vc206 legs (group-sheet + new-chat carry returns; the tail after them falls through with none) [RP-206-G7]",
            seat.substringAfter("is NovaSlashDispatch.Outcome.Door").substringBefore("NovaSlashTrigger.Kind.NOT_A_COMMAND")
                .let { arm ->
                    arm.contains("\"group-sheet\"") && arm.contains("\"new-chat\"") &&
                        arm.substringAfter("\"new-chat\"").contains("fall through") &&
                        !arm.substringAfter("shipped handling — fall through").contains("return")
                }
        )

        // The composer picker card.
        check(
            "source: the picker card field + build stand in NovaMainActivity (slashPickerCard)",
            actSrc.contains("private var slashPickerCard: LinearLayout? = null") &&
                actSrc.contains("slashPickerCard = LinearLayout(this)")
        )
        val idxCard = actSrc.indexOf("column.addView(slashPickerCard, slashPickerLp)")
        val idxModelBar = actSrc.indexOf("column.addView(modelBar, modelBarLp)")
        check(
            "source: the card joins the face column directly above the model bar / composer bar",
            idxCard >= 0 && idxModelBar > idxCard, "card=$idxCard modelBar=$idxModelBar"
        )
        check(
            "source: the composer watcher refreshes the picker on every change (refreshSlashPicker in afterTextChanged)",
            actSrc.substringAfter("override fun afterTextChanged").substringBefore("override fun beforeTextChanged")
                .contains("refreshSlashPicker()")
        )
        check(
            "source: refreshSlashPicker is driven by the pure grammar + the registry filter",
            actSrc.contains("NovaSlashTrigger.pickerFragment(composerInput.text?.toString() ?: \"\")") &&
                actSrc.contains("NovaSlashRegistry.filter(fragment)")
        )
        check(
            "source: the card is capped (six rows + a keep-typing line) so it never grows over the thread",
            actSrc.contains("matches.take(6)") && actSrc.contains("keep typing to narrow the list")
        )
        check(
            "source: a tapped argument command fills '/name ' into the composer; a no-argument door sends through sendUser",
            actSrc.contains("val fill = \"/\" + cmd.slash + \" \"") &&
                actSrc.contains("NovaChat.sendUser(\"/\" + cmd.slash)")
        )
    }
}
