package com.nova.agent

import java.io.File

/**
 * SelfViewFixture — host proof for the self-view lane
 * (2026-11-23; owner order 2026-11-23 07:39 EST). The piece
 * wires her existing eyes (the accessibility screenshot + the
 * structured screen reads) at HER OWN window: a chat tool
 * (self_view), the look-first turn discipline, and the
 * look -> write -> look self-service set chain.
 *
 * Pure logic + source census only — the Android glue (the
 * service's window scan, the bridge, the executor's store
 * writes) is exercised on-device, never here; every pin below
 * drives NovaSelfViewCore's pure API over looks written in the
 * exact NODE format the service emits (pinned on both sides),
 * plus census legs over the wiring in the tree's sources.
 *
 * Pins:
 *  A. Look parsing + landmarks — a synthetic chat-screen look
 *     in the pinned format: the header reads, the chat list /
 *     chat bar / header nodes stand as rendered, with sizes
 *     read live from bounds; escaping round-trips.
 *  B. Control state read from looks — a real Switch form
 *     (checkable/checked), HER drawn switch form (the
 *     NovaScreens.switchRow track + knob, state in the knob's
 *     rendered position), the Appearance rows ("On now"), the
 *     Permissions pills (FREE / ASK FIRST / NEVER / LOCKED).
 *  C. seenReport — the three honest forms, verbatim.
 *  D. The open/set tables + validateSet's accept/refuse
 *     matrix; the Appearance row-label mapping.
 *  E. isSelfUiQuestion — fires on asks about HER face; never
 *     on his things, general questions, or the "your
 *     facebook" prefix trap; the apostrophe fold.
 *  F. isJpeg — the shot gate's accept/refuse.
 *  G. Source census — the registry (36th tool, last, core),
 *     both schema forms, the dispatch arm + the published-
 *     record consumption, the unknown-tool text, the
 *     discipline block's placement after the evidence order,
 *     the bridge door, the service's own-window read in the
 *     pinned format, the executor's reuse of the shipped
 *     writers + publish/screenshot seams, the docs section.
 */
object SelfViewFixture {

    private var pass = 0
    private var fail = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            pass++
            println("PASS: $name")
        } else {
            fail++
            println("FAIL: $name")
        }
    }

    private fun node(depth: Int, cls: String, text: String = "", desc: String = "",
                     bounds: String = "0,0,0,0", flags: String = ""): String =
        "NODE d=$depth class=$cls text=\"$text\" desc=\"$desc\" bounds=$bounds" +
            (if (flags.isEmpty()) "" else " $flags")

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        fun src(rel: String): String = File(tree, rel).readText()
        val agentDir = "project/src/com/nova/agent"

        // ---------- A. look parsing + landmarks ----------
        val chatLook = listOf(
            "OK: my own window — title=\"Nova\" package=com.nova.agent size=1080x2400 nodes=6",
            node(0, "FrameLayout", bounds = "0,0,1080,2400"),
            node(1, "ImageView", desc = "Nova", bounds = "24,60,120,156"),
            node(1, "RecyclerView", bounds = "0,180,1080,2100"),
            node(2, "TextView", text = "hello", bounds = "40,220,600,300"),
            node(1, "EditText", desc = "Message", bounds = "40,2160,880,2280", flags = "editable=1 clickable=1"),
            node(1, "ImageButton", desc = "Send", bounds = "900,2160,1040,2280", flags = "clickable=1")
        ).joinToString("\n")
        check("A1 a look reads as a look", NovaSelfViewCore.isLook(chatLook))
        check("A2 a BLOCKED text is not a look", !NovaSelfViewCore.isLook("BLOCKED: My own window is not on screen right now"))
        check("A3 the window size reads from the header", NovaSelfViewCore.windowSize(chatLook) == (1080 to 2400))
        check("A4 every NODE line parses", NovaSelfViewCore.parseLook(chatLook).size == 6)
        val bar = NovaSelfViewCore.parseLook(chatLook).firstOrNull { it.editable }
        check("A5 the composer parses editable with its rendered size",
            bar != null && bar.cls == "EditText" && bar.width == 840 && bar.height == 120)
        val marks = NovaSelfViewCore.landmarks(chatLook)
        check("A6 the chat list landmark names the container and its live size",
            marks.any { it.startsWith("chat list: RecyclerView") && it.contains("(1080x1920 px)") })
        check("A7 the chat bar landmark names the composer and its live size",
            marks.any { it.startsWith("chat bar: EditText") && it.contains("(840x120 px)") })
        check("A8 the top landmark names the header content as rendered",
            marks.any { it.startsWith("top of the window:") && it.contains("\"Nova\"") })
        val escLook = "OK: my own window — title=\"Nova\" package=com.nova.agent size=100x100 nodes=1\n" +
            "NODE d=0 class=TextView text=\"say \\\"hi\\\"\\nnow\" desc=\"\" bounds=0,0,10,10"
        check("A9 escaped text round-trips through the parser",
            NovaSelfViewCore.parseLook(escLook).singleOrNull()?.text == "say \"hi\"\nnow")

        // ---------- B. control state from looks ----------
        val switchOn = listOf(
            "OK: my own window — title=\"Nova\" package=com.nova.agent size=1080x2400 nodes=1",
            node(2, "Switch", text = "Live", bounds = "0,0,200,80", flags = "checkable=1 checked=1 clickable=1")
        ).joinToString("\n")
        val switchOff = switchOn.replace(" checked=1", "")
        check("B1 a real Switch reads checked", NovaSelfViewCore.switchChecked(switchOn, "Live") == true)
        check("B2 a real Switch reads unchecked", NovaSelfViewCore.switchChecked(switchOff, "Live") == false)
        check("B3 switchState takes the checkable form", NovaSelfViewCore.switchState(switchOn, "Live") == true)
        // Her drawn switch (NovaScreens.switchRow): title + sub,
        // then the track (FrameLayout) and the knob (plain View,
        // 21dp square). ON: knob gravity END — right half.
        fun drawnSwitch(knobBounds: String): String = listOf(
            "OK: my own window — title=\"Nova\" package=com.nova.agent size=1080x2400 nodes=4",
            node(2, "TextView", text = "Live", bounds = "40,300,300,360"),
            node(2, "TextView", text = "On — Live: she performs the work on the real screen", bounds = "40,360,800,430"),
            node(1, "FrameLayout", bounds = "880,300,1010,371"),
            node(2, "View", bounds = knobBounds)
        ).joinToString("\n")
        check("B4 her drawn switch reads ON from the knob's rendered position",
            NovaSelfViewCore.switchState(drawnSwitch("955,308,1010,363"), "Live") == true)
        check("B5 her drawn switch reads OFF from the knob's rendered position",
            NovaSelfViewCore.switchState(drawnSwitch("888,308,943,363"), "Live") == false)
        check("B6 no switch in the look reads as no state, not a guess",
            NovaSelfViewCore.switchState(chatLook, "Live") == null)
        val appearLook = listOf(
            "OK: my own window — title=\"Nova\" package=com.nova.agent size=1080x2400 nodes=7",
            node(2, "TextView", text = "Dark", bounds = "40,200,300,260"),
            node(2, "TextView", text = "On now", bounds = "40,260,300,300"),
            node(2, "TextView", text = "ON", bounds = "900,220,1000,280"),
            node(2, "TextView", text = "Light", bounds = "40,340,300,400"),
            node(2, "TextView", text = "", bounds = "40,400,300,440"),
            node(2, "TextView", text = "System", bounds = "40,480,300,540"),
            node(2, "TextView", text = "", bounds = "40,540,300,580")
        ).joinToString("\n")
        check("B7 the Appearance pick reads from the On now row",
            NovaSelfViewCore.selectedRow(appearLook, NovaSelfViewCore.rowLabelsFor("theme")) == "Dark")
        check("B8 an unpicked row does not read as picked",
            NovaSelfViewCore.rowSelected(appearLook, "Light") == false)
        val sizeLook = appearLook
            .replace("\"Dark\"", "\"Small\"").replace("\"Light\"", "\"Standard\"").replace("\"System\"", "\"Large\"")
            .replace("\"On now\"", "\"On now · 44\"")
        // Move the On now onto Standard's row for the size card:
        val sizeLook2 = listOf(
            "OK: my own window — title=\"Nova\" package=com.nova.agent size=1080x2400 nodes=5",
            node(2, "TextView", text = "Small", bounds = "40,200,300,260"),
            node(2, "TextView", text = "", bounds = "40,260,300,300"),
            node(2, "TextView", text = "Standard", bounds = "40,340,300,400"),
            node(2, "TextView", text = "On now · 44", bounds = "40,400,300,440"),
            node(2, "TextView", text = "Large", bounds = "40,480,300,540")
        ).joinToString("\n")
        check("B9 the size pick reads from its On now row (the · dp sub form)",
            NovaSelfViewCore.selectedRow(sizeLook2, NovaSelfViewCore.rowLabelsFor("avatarSize")) == "Standard")
        check("B10 the unused sizeLook variant still parses (parser robustness)",
            NovaSelfViewCore.parseLook(sizeLook).size == 7)
        val permLook = listOf(
            "OK: my own window — title=\"Nova\" package=com.nova.agent size=1080x2400 nodes=4",
            node(2, "TextView", text = "Calls & texts", bounds = "40,200,600,260"),
            node(2, "TextView", text = "ASK FIRST", bounds = "800,200,1010,260"),
            node(2, "TextView", text = "Purchases", bounds = "40,400,600,460"),
            node(2, "TextView", text = "LOCKED", bounds = "800,400,1010,460")
        ).joinToString("\n")
        check("B11 a Permissions pill reads beside its card label",
            NovaSelfViewCore.pillFor(permLook, "Calls & texts") == "ASK FIRST")
        check("B12 the locked pill reads as LOCKED",
            NovaSelfViewCore.pillFor(permLook, "Purchases") == "LOCKED")
        check("B13 an absent card reads as no state",
            NovaSelfViewCore.pillFor(permLook, "Banking") == null)

        // ---------- C. seenReport ----------
        check("C1 both looks standing: the change is reported as seen, states named",
            NovaSelfViewCore.seenReport("my theme pick", "Dark", "Light") ==
                "Seen in my own window: my theme pick read \"Dark\" before and \"Light\" after.")
        check("C2 only the after-look standing: reported as seen now, honestly framed",
            NovaSelfViewCore.seenReport("my theme pick", null, "Light") ==
                "Seen in my own window: my theme pick reads \"Light\" now (it did not stand in the look before).")
        check("C3 no after state: the report refuses the sighting claim",
            NovaSelfViewCore.seenReport("my theme pick", "Dark", null) ==
                "I could not see my theme pick in my own window after the change, so I am not claiming I saw it move.")

        // ---------- D. tables + validation ----------
        check("D1 the open table maps friendly names onto her show() seam",
            NovaSelfViewCore.OPEN_SCREENS["permissions"] == ("setpage" to "permissions") &&
                NovaSelfViewCore.OPEN_SCREENS["chat"] == ("chat" to ""))
        // RE-PIN (live-switches build, 2026-11-26; dated for
        // the freeze's sign-off trail): the set table gains
        // "driveManner" — the self-drive road's manner is a
        // settable of its own under the owner's two-switch
        // design (his correction of record, 2026-11-26 20:01
        // EST), so the table is five, not four; and the
        // manner spec's control label follows the switch's
        // new name, "Show her work live".
        check("D2 the set table is exactly her own five (live-switches re-pin, 2026-11-26)",
            NovaSelfViewCore.SET_SPECS.keys == setOf("manner", "driveManner", "theme", "avatarSize", "approvals"))
        check("D3 the manner spec is the Permissions page's Show her work live switch (live-switches re-pin, 2026-11-26)",
            NovaSelfViewCore.SET_SPECS["manner"]?.let {
                it.page == "permissions" && it.kind == NovaSelfViewCore.ControlKind.SWITCH && it.controlLabel == "Show her work live"
            } == true)
        check("D4 a valid set passes validation",
            NovaSelfViewCore.validateSet("theme", "dark") == null &&
                NovaSelfViewCore.validateSet("manner", "live") == null &&
                NovaSelfViewCore.validateSet("approvals", "never") == null)
        check("D5 an off-table value is refused with the choices named",
            NovaSelfViewCore.validateSet("theme", "blue")?.contains("dark, light, system") == true)
        check("D6 an off-table key is refused with the settable keys named (live-switches re-pin, 2026-11-26: driveManner joins the named keys)",
            NovaSelfViewCore.validateSet("wifi", "on")?.contains("manner, driveManner, theme, avatarSize, approvals") == true)
        check("D7 the Appearance row labels map from the values",
            NovaSelfViewCore.rowLabelsFor("theme") == listOf("Dark", "Light", "System") &&
                NovaSelfViewCore.rowLabelsFor("avatarSize") == listOf("Small", "Standard", "Large") &&
                NovaSelfViewCore.rowLabelFor("avatarSize", "56") == "Large")

        // ---------- E. the trigger's shape ----------
        check("E1 a layout ask fires", NovaSelfViewCore.isSelfUiQuestion("what does your screen look like?"))
        check("E2 a show-me fires", NovaSelfViewCore.isSelfUiQuestion("show me your screen"))
        check("E3 the apostrophe form fires", NovaSelfViewCore.isSelfUiQuestion("what's on your screen right now"))
        check("E4 a chat-look ask fires", NovaSelfViewCore.isSelfUiQuestion("how does your chat look on my phone"))
        check("E5 his screen does not fire", !NovaSelfViewCore.isSelfUiQuestion("what's on my screen"))
        check("E6 a general question does not fire", !NovaSelfViewCore.isSelfUiQuestion("what does the weather look like today"))
        check("E7 the facebook prefix trap does not fire", !NovaSelfViewCore.isSelfUiQuestion("show me your facebook page"))
        check("E8 his settings do not fire", !NovaSelfViewCore.isSelfUiQuestion("open his settings page for me"))

        // ---------- F. the shot gate ----------
        val jpeg = ByteArray(400).also { it[0] = 0xFF.toByte(); it[1] = 0xD8.toByte(); it[398] = 0xFF.toByte(); it[399] = 0xD9.toByte() }
        val png = ByteArray(400).also { it[0] = 0x89.toByte(); it[1] = 0x50.toByte() }
        val noEoi = ByteArray(400).also { it[0] = 0xFF.toByte(); it[1] = 0xD8.toByte() }
        check("F1 a framed JPEG passes", NovaSelfViewCore.isJpeg(jpeg))
        check("F2 a PNG header is refused", !NovaSelfViewCore.isJpeg(png))
        check("F3 a header without the closing frame is refused", !NovaSelfViewCore.isJpeg(noEoi))
        check("F4 a stub is refused", !NovaSelfViewCore.isJpeg(ByteArray(12)))

        // ---------- G. source census ----------
        val brains = src("$agentDir/NovaBrains.kt")
        check("G1 self_view stands in the tool registry, after phone_hands",
            brains.indexOf("\"phone_hands\"") >= 0 &&
                brains.indexOf("\"self_view\"") > brains.indexOf("\"phone_hands\""))
        check("G2 self_view is in the core set every seat carries",
            brains.contains("\"self_view\")") || brains.lines().any { it.contains("TOOL_CORE") && it.contains("self_view") } ||
                brains.contains("edit_chat_message\", \"book\", \"self_view\""))
        check("G3 both schema forms route to the tool's builders",
            brains.contains("\"self_view\" -> NovaSelfView.toolOaSelfView()") &&
                brains.contains("\"self_view\" -> NovaSelfView.toolGSelfView()"))
        check("G4 both full arrays append the tool",
            brains.contains(".put(NovaSelfView.toolOaSelfView())") &&
                brains.contains(".put(NovaSelfView.toolGSelfView())"))
        val chat = src("$agentDir/NovaChat.kt")
        check("G5 the dispatch arm runs the executor",
            chat.contains("\"self_view\" ->") && chat.contains("NovaSelfView.runSelfViewTool(args)"))
        check("G6 the dispatch consumes the published shot into the turn context",
            chat.contains("NovaSelfView.consumePublishedRecord()") && chat.contains("ctx.pendingAttachRecord = rec"))
        check("G7 the unknown-tool text names self_view",
            chat.contains("self_view to look at her own screen"))
        val answer = src("$agentDir/NovaAnswerStraight.kt")
        check("G8 the discipline block stands with its look-first rule",
            answer.contains("SELF_VIEW_BLOCK") && answer.contains("LOOK FIRST") &&
                answer.contains("the look supersedes the source and the docs"))
        val context = src("$agentDir/NovaContext.kt")
        check("G9 the prompt appends the self-view block directly after the evidence order",
            context.indexOf("EVIDENCE_ORDER_BLOCK") >= 0 &&
                context.indexOf("SELF_VIEW_BLOCK") > context.indexOf("EVIDENCE_ORDER_BLOCK"))
        val bridge = src("$agentDir/NovaBridge.java")
        check("G10 the bridge door reads her own window through the service",
            bridge.contains("public String readOwnWindow()") && bridge.contains("readOwnWindowStructured()"))
        val service = src("$agentDir/NovaAccessibilityService.java")
        check("G11 the service reads her own window: window scan + own package + the pinned format",
            service.contains("readOwnWindowStructured") && service.contains("getWindows()") &&
                service.contains("getPackageName()") && service.contains("OK: my own window") &&
                service.contains("NODE d=") && service.contains("checkable=1") && service.contains("checked=1"))
        val tool = src("$agentDir/NovaSelfView.kt")
        check("G12 the shot rides the shipped seams: requestScreenshot + publishPicture",
            tool.contains("NovaBridgeHost.requestScreenshot()") && tool.contains("NovaImage.publishPicture"))
        check("G13 the set chain writes through the pages' own writers",
            tool.contains("NovaPhoneHands.setSavedLive") && tool.contains("NovaGate.setMode") &&
                tool.contains("NovaSelfViewCore.seenReport"))
        check("G14 the look leg surfaces landmarks + the tree",
            tool.contains("NovaSelfViewCore.landmarks") && tool.contains("readOwnWindow()"))
        val chatDoc = src("project/assets/docs/product/chat.md")
        check("G15 the document set carries the self-view section",
            chatDoc.contains("Looking at herself"))

        println("SelfViewFixture: $pass PASS, $fail FAIL")
        if (fail > 0) kotlin.system.exitProcess(1)
    }
}
