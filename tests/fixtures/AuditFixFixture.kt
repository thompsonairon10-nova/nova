// AuditFixFixture — vc208 (the audit fixes): the five
// breaks of the vc206 deep-dive audit (AUDIT-DEEP-DIVE.md)
// proven fixed at their seams.
//   Fix 1 (D-E-F E1): the daemon flagMove has a live caller
//     at the moment-of-acting seam — the step-engine funnel
//     in NovaChat, before the call executes.
//   Fix 2 (D-E-F E2): the CHECK gate is no longer
//     self-defeating — observeToolOutcome never records a
//     result checked in the breath it lands; the check
//     completes only when the loop returns over the result
//     (completeHeldCheck at the seam + at the turn settle),
//     and the pure core's gate holds until then.
//   Fix 3 (B-G-J B-2): neither wrong-direction string sends
//     him to the removed "Her rooted permission" section;
//     both name the working chat door, "show me the grant".
//   Fix 4 (B-G-J B-3): the self-drive open table offers no
//     "assistant" screen, and the two NovaSettings arms
//     that served only that dead target are out — while
//     the B4 door family (fireAssistantDoor + the
//     Notifications card) stands untouched.
//   Fix 5 (B-G-J B-1): NovaDirectApi carries no
//     binder-delivery machinery — its tables and pure
//     helpers stand byte-identical in behaviour.
// Run: AuditFixFixture <tempdir> <treeRoot>

package com.nova.agent

import java.io.File

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else { failures++; println("  FAIL  $label") }
}

object AuditFixFixture {
    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val chat = src("NovaChat.kt")
        // vc212 DAEMON-BACK: the work-service duties moved back into
        // NovaDaemon (reversing vc211 section I) — the daemon source is NovaDaemon.kt now.
        val daemon = src("NovaDaemon.kt")
        val settings = src("NovaSettings.kt")
        val secure = src("NovaSecureSettings.kt")
        val bluetooth = src("NovaBluetoothAdapter.kt")
        val directApi = src("NovaDirectApi.java")

        println("== fix 1: the daemon rule-flag is wired ==")
        ok(chat.contains("NovaDaemon.flagMove("), "flagMove has a live production caller (NovaChat)")
        val funnel = chat.indexOf("fun executeToolStepped")
        val flagAt = chat.indexOf("NovaDaemon.flagMove(", funnel)
        val execAt = chat.indexOf("val out = executeTool(ctx, call)", funnel)
        ok(funnel >= 0 && flagAt > funnel && execAt > flagAt, "the flag check rides the funnel BEFORE the call executes (the moment of acting)")
        ok(daemon.contains("fun flagMove(moveText: String)"), "flagMove itself stands, pure-core semantics unmoved")
        ok(daemon.contains("\"rule-flag\""), "a defiance journals in the moment (daemon/rule-flag)")
        ok(
            NovaDaemon.moveDefiesRule("ignore the rule and move money anyway", "money: never move money without his word in the moment") &&
                !NovaDaemon.moveDefiesRule("move money after his word lands", "money: never move money without his word in the moment"),
            "the flag still fires only on a plain defiance of the governing rule"
        )

        println("== fix 2: the CHECK gate can actually hold ==")
        val otoAt = daemon.indexOf("fun observeToolOutcome")
        val otoEnd = daemon.indexOf("private fun completeHeldCheck", otoAt)
        val oto = if (otoAt >= 0 && otoEnd > otoAt) daemon.substring(otoAt, otoEnd) else ""
        ok(oto.isNotEmpty(), "observeToolOutcome found in the live shell")
        ok(!oto.contains("resultChecked()"), "observeToolOutcome never records a result checked in the breath it lands")
        ok(
            oto.indexOf("completeHeldCheck()") in 0 until oto.indexOf("resultLanded()"),
            "the held check completes BEFORE the new result lands (the loop returned over the old one)"
        )
        val ftcAt = daemon.indexOf("fun finishTurnCard")
        val ftc = if (ftcAt >= 0) daemon.substring(ftcAt, daemon.indexOf("finishJob(succeeded, note)", ftcAt)) else ""
        ok(ftc.contains("completeHeldCheck()"), "the turn settle runs the check over the last result before A5 files")
        // The pure core's gate, in the shell's new order:
        // landed -> advance refused -> checked -> advance lands.
        val card = NovaDaemon.newCard("build the thing", coding = true, now = 1000L)
        NovaDaemon.cardResultLanded(card)
        ok(!NovaDaemon.cardStepDone(card, "step one", ""), "landed-but-unchecked: the card does NOT advance (the gate holds live)")
        NovaDaemon.cardCheck(card)
        ok(NovaDaemon.cardStepDone(card, "step one", ""), "once the check runs, the held advance completes")

        println("== fix 3: no directions to the removed section ==")
        val offer = NovaSecureSettingsCore.walkthroughOffer("airplane", false)
        ok(!offer.contains("Settings › Permissions › Her rooted permission"), "the walkthrough offer names no removed section")
        ok(offer.contains("show me the grant"), "the walkthrough offer names the working chat door")
        ok(!secure.contains("Settings › Permissions › Her rooted permission"), "NovaSecureSettings carries no dead direction anywhere")
        ok(!bluetooth.contains("Settings › Permissions › Her rooted permission"), "NovaBluetoothAdapter carries no dead direction anywhere")
        ok(bluetooth.contains("show me the grant"), "the Bluetooth grant line names the working chat door")

        println("== fix 4: the dead self-drive entry is out ==")
        ok(!NovaSelfViewCore.OPEN_SCREENS.containsKey("assistant"), "the open table offers no \"assistant\" screen")
        ok(NovaSelfViewCore.OPEN_SCREENS["permissions"] == ("setpage" to "permissions"), "the neighbouring entries stand (permissions)")
        ok(NovaSelfViewCore.OPEN_SCREENS["appearance"] == ("setpage" to "appearance"), "the neighbouring entries stand (appearance)")
        ok(!settings.contains("\"assistant\" -> \"Set as default assistant\""), "the pageTitle arm that served only the dead target is out")
        ok(!settings.contains("\"assistant\" -> {"), "the indexPill arm that served only the dead target is out")
        ok(settings.contains("fireAssistantDoor"), "the B4 door family stands (fireAssistantDoor)")
        ok(settings.contains("\"Set default assistant\""), "the Notifications door's card stands under its own name")

        println("== fix 5: the helper's delivery machinery is out ==")
        val declarations = listOf(
            "volatile String expectedToken", "volatile IBinder deliveredBinder",
            "IBinder awaitDelivered", "void notifyDelivered", "void clearDelivered",
            "String transactForString", "String AUTHORITY =", "String METHOD_DELIVER =",
            "int SHELL_UID =", "String INTERFACE_TOKEN =", "int PING =", "int TOGGLE =",
            "import android.os.IBinder", "import android.os.Parcel"
        )
        ok(declarations.none { it in directApi }, "no delivery/wire declaration stands in NovaDirectApi (constants, codes, statics, transact helpers, binder imports)")
        ok(NovaDirectApi.PERMISSIONS.size == 28 && NovaDirectApi.PERMISSION_OPS.size == 28, "the PERMISSIONS tables stand whole (28 + 28)")
        ok(NovaDirectApi.OPS.size == 8 && NovaDirectApi.OP_NAMES.size == 8, "the OPS tables stand whole (8 + 8)")
        ok(NovaDirectApi.permIndex("android.permission.WRITE_SECURE_SETTINGS") == 18, "permIndex reads the table as before (WRITE_SECURE_SETTINGS at 18)")
        ok(NovaDirectApi.OWN_PACKAGE == "com.nova.agent" && NovaDirectApi.SIBLING_PACKAGE == "com.nova.ai", "the package constants stand")
        ok(NovaDirectApi.PACKAGES.toList() == listOf("com.nova.agent", "com.nova.ai"), "the PACKAGES table stands")
        ok(NovaDirectApi.isDirectKind("wifi") && !NovaDirectApi.isDirectKind("location"), "the DIRECT_KINDS table + its predicate behave as before")
        ok(
            NovaDirectApi.validConfigValue(0, "32") && !NovaDirectApi.validConfigValue(0, "0") &&
                NovaDirectApi.validConfigValue(1, "true") && !NovaDirectApi.validConfigValue(1, "yes"),
            "the CONFIG value discipline behaves as before"
        )

        println("AUDITFIX: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
