package com.nova.agent

import java.io.File

/**
 * Vc140BuilderSetupFixture — host proof for vc140
 * (automatic builder setup; INSPECTION-AND-DESIGN §§6–9,
 * §12): the builder kit joins the umbrella install pass
 * as its own leg, the pass order becomes source →
 * payload → builder kit → [KB seat] → indexes →
 * blueprints (§12.3, owner order 2026-11-21 09:33 EST),
 * and the door-level tool valve opens mechanically for
 * setup/build orders in chat.
 *
 * Legs (§9, with §12's 9–11):
 *  1 proof    — the pure pair (setupProofStands /
 *               setupRunInFlight) over fabricated status
 *               records + mtimes: proof stands / stale
 *               marker retires it / running never proves /
 *               exit!=0 never proves / missing never
 *               proves; the failure twin does not cross
 *               (a DONE exit=0 is not a standing failure;
 *               a DONE exit=1 is not a standing proof);
 *               in-flight: fresh RUNNING is in flight,
 *               stale RUNNING and settled DONE are not.
 *  2 pass     — source shape over NovaSelfHeal.kt: the
 *               §12.3 order inside runUmbrellaInstallPass;
 *               the kit leg submits only through
 *               ensureBuilderSetup (the pass never names
 *               submitSetup); the kit call sits inside
 *               the pass's never-throws envelope; the
 *               payload failure-witness branch stands.
 *  3 gate     — source shape over NovaLinux.kt: inside
 *               ensureBuilderSetup the proof check and
 *               the in-flight guard both precede any
 *               submit; the leg holds its own lock + flag.
 *  4 witness  — the shipped self-test script's shape:
 *               each of the three gates writes
 *               DONE exit=1 naming its leg on failure;
 *               success writes DONE exit=0 exactly once.
 *  5 grammar  — builderOrderKind driven directly: every
 *               §7 positive fires its arm; every named
 *               guard case does not.
 *  6 arm      — the registry arm lifecycle through the
 *               public surface (arm → create consumes →
 *               latched; double-create consumes once;
 *               per-chat isolation) + the send-path fence
 *               at source shape in NovaChat.kt (the head
 *               clear stands before the STOP door).
 *  7 seam     — builderOrderGateAllows(): wired at
 *               vc140's freeze to vc132's mode state, then
 *               RE-PINNED at the mode's removal (owner
 *               rider 2026-11-21 19:59 EST, in seamLeg):
 *               the mode is gone, the seam stands open as
 *               a constant and uncalled, and neither arm
 *               consults it (source shape).
 *  8 valve    — the shipped blind-call valve untouched:
 *               the KNOWN_UNSENT branch and
 *               fireToolValve(name) stand as they were;
 *               the doors never call fireToolValve.
 *  9 seats    — the seat census at source shape over
 *               NovaMainActivity.kt: every onCreate gate
 *               branch reaches proceedSignedIn; the
 *               umbrella thread call stands after
 *               preUpdateGuard inside it; NovaSelfHeal
 *               .start is called inside proceedSignedIn.
 * 10 orderdoc — the §12.3 order in linux.md agrees with
 *               the code order (source library first).
 * 11 marker   — the one-leg-every-path pure seam: the
 *               source marker this build's generated pin
 *               produces is accepted by sourceMarkerCurrent
 *               for this build, and retired by a version
 *               move or a different bundle hash.
 * 12 a1       — freeze addition A1 (owner order
 *               2026-11-21): the compressor's fold at 30%
 *               on every window, preparation at 20%, and
 *               the preparation line posted in the chat
 *               when a draft lands (values + source shape
 *               + the shipped document's agreement).
 * 13 a3       — freeze addition A3 (MIC-INSPECTION):
 *               the dictation recorder guard, the real-
 *               service resolution skipping her stub,
 *               error 5 named, and request code 42's
 *               result consumed (source shape).
 * 14 a6       — freeze addition A6 (owner order
 *               2026-11-21 12:21 EST): her message body
 *               wears bubbleNova exactly once, her steps
 *               render above it unwrapped (source shape).
 * 15 a4       — freeze addition A4 (owner order
 *               2026-11-21): the relay tail is the plain
 *               form and the banned phrase is absent from
 *               the composer; NovaVoice.ruleFrom driven
 *               functionally (speech rules hit, goals /
 *               remember / one-off instructions fall
 *               through); the localRoute rule door and
 *               nova_tabs add_memory write memories[].
 * 16 a5       — freeze addition A5 (owner defect report
 *               2026-11-21 12:19 EST): the Book's
 *               proactive chat voice is one owner setting,
 *               default off, read at the suggestion-card
 *               door, the planner's Book leg, the
 *               follow-up drain and the mail Book line;
 *               his tap bypasses; the flow machinery
 *               (vc138's) carries no gate (source shape).
 *
 * Host pins glue at source shape, never faked; the
 * pass + the self-test on a real upgrade remain
 * DEVICE PROOF PENDING.
 *
 * Usage: Vc140BuilderSetupFixture [tmpDir] [treeRoot] [apkPath]
 */
object Vc140BuilderSetupFixture {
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

    private fun src(tree: File, name: String): String =
        File(tree, "project/src/com/nova/agent/$name").readText(Charsets.UTF_8)

    // ---------- leg 1: the proof predicates ----------

    private fun proofLeg() {
        fun done(exit: Int) = NovaLinuxCore.StatusFile(
            running = false, startedAtMs = null, exitCode = exit,
            apkName = "", raw = "DONE exit=$exit apk="
        )
        val running = NovaLinuxCore.StatusFile(
            running = true, startedAtMs = 1_000L, exitCode = null,
            apkName = "", raw = "RUNNING"
        )
        // Proof stands: settled DONE exit=0 written at or
        // after the payload marker.
        check("proof.stands", NovaLinuxCore.setupProofStands(done(0), 2_000L, 1_500L))
        check("proof.stands-same-write", NovaLinuxCore.setupProofStands(done(0), 1_500L, 1_500L))
        // A payload re-extraction (newer marker) retires it.
        check("proof.stale-marker-retires", !NovaLinuxCore.setupProofStands(done(0), 1_000L, 1_500L))
        // Running / failed / missing never prove.
        check("proof.running-never", !NovaLinuxCore.setupProofStands(running, 2_000L, 1_500L))
        check("proof.exit1-never", !NovaLinuxCore.setupProofStands(done(1), 2_000L, 1_500L))
        check("proof.missing-never", !NovaLinuxCore.setupProofStands(null, 2_000L, 1_500L))
        // The twins do not cross: exit=0 is no standing
        // failure; exit=1 (already shown) is no proof.
        check(
            "proof.failure-twin-no-cross",
            !NovaLinuxCore.setupFailureStands(done(0), 2_000L, 1_500L, 0L) &&
                NovaLinuxCore.setupFailureStands(done(1), 2_000L, 1_500L, 0L)
        )
        // The parsed forms the predicates read: DONE and
        // RUNNING round-trip through parseStatusFile.
        val parsedDone = NovaLinuxCore.parseStatusFile("DONE exit=0 apk=")
        val parsedRun = NovaLinuxCore.parseStatusFile("RUNNING 1700000000")
        check(
            "proof.parse-shapes",
            parsedDone != null && !parsedDone.running && parsedDone.exitCode == 0 &&
                parsedRun != null && parsedRun.running &&
                parsedRun.startedAtMs == 1_700_000_000_000L
        )
        // In-flight: a fresh RUNNING is proving; a stale
        // RUNNING and a settled DONE are not.
        val now = 10_000_000L
        val fresh = NovaLinuxCore.StatusFile(
            running = true, startedAtMs = now - 60_000L, exitCode = null,
            apkName = "", raw = "RUNNING"
        )
        check(
            "proof.inflight-fresh",
            NovaLinuxCore.setupRunInFlight(fresh, now - 30_000L, now - 30_000L, now)
        )
        check(
            "proof.inflight-stale",
            !NovaLinuxCore.setupRunInFlight(fresh, 0L, 0L, now + NovaLinuxCore.STALE_AFTER_MS + 1L)
        )
        check(
            "proof.inflight-settled",
            !NovaLinuxCore.setupRunInFlight(done(0), now, now, now)
        )
        check(
            "proof.inflight-missing",
            !NovaLinuxCore.setupRunInFlight(null, now, now, now)
        )
    }

    // ---------- leg 2: the pass, source shape ----------

    private fun passLeg(tree: File) {
        val heal = src(tree, "NovaSelfHeal.kt")
        val uStart = heal.indexOf("fun runUmbrellaInstallPass")
        check("pass.exists", uStart >= 0)
        if (uStart < 0) return
        val u = heal.substring(uStart, minOf(uStart + 7000, heal.length))
        val iSource = u.indexOf("NovaLinux.ensureSourceInstalled(ctx)")
        val iPayload = u.indexOf("NovaLinux.ensureInstalled(ctx)")
        val iKit = u.indexOf("NovaLinux.ensureBuilderSetup(ctx)")
        // BUILD 65 FREEZE RE-PIN Q6 (2026-11-23; gate-expectation fence, parent sign-off of record in
        // FREEZE-REPORT.md): the probe is re-pinned from vc136's comment string to the shipped leg call
        // itself — NovaSelfHeal.runUmbrellaInstallPass carries the KB leg as NovaLinux.ensureKbInstalled
        // at the exact seat (measured order on the merged tree: source < payload < builder kit < KB <
        // indexes < blueprints, intact). The order asserted is unchanged.
        val iSlot = u.indexOf("NovaLinux.ensureKbInstalled(ctx)")
        val iIndexes = u.indexOf("NovaLinux.ensureIndexesInstalled(ctx)")
        val iBlueprint = u.indexOf("NovaBlueprintReceiver.reregisterAll(ctx)")
        check(
            "pass.order-12.3 (source -> payload -> builder kit -> [KB seat] -> indexes -> blueprints)",
            iSource >= 0 && iPayload > iSource && iKit > iPayload && iSlot > iKit &&
                iIndexes > iSlot && iBlueprint > iIndexes,
            "s=$iSource p=$iPayload kit=$iKit slot=$iSlot i=$iIndexes b=$iBlueprint"
        )
        // The kit leg submits only through the leg itself:
        // the pass never names the setup submit.
        check("pass.kit-only-through-leg", !heal.contains("submitSetup"))
        // The kit call sits inside the pass's never-throws
        // envelope (a try with a Throwable catch around it).
        val kitRegion = if (iKit >= 0) u.substring(maxOf(0, iKit - 200), minOf(u.length, iKit + 200)) else ""
        check(
            "pass.kit-in-envelope",
            kitRegion.contains("try {") && u.indexOf("catch (t: Throwable)", iKit) > iKit,
            kitRegion.take(120)
        )
        // The payload failure-witness branch stands on the
        // payload leg: the DONE exit=1 witness write rides
        // the pass.
        check(
            "pass.payload-witness-branch",
            u.contains("SETUP_STATUS_FILE") && u.contains("DONE exit=1 apk=")
        )
        // The kit leg runs only on a standing payload.
        check(
            "pass.kit-gated-on-payload",
            iKit >= 0 && u.substring(0, iKit).contains("if (payloadOk)")
        )
    }

    // ---------- leg 3: the leg's gate, source shape ----------

    private fun gateLeg(tree: File) {
        val linux = src(tree, "NovaLinux.kt")
        val start = linux.indexOf("fun ensureBuilderSetup")
        check("gate.leg-exists", start >= 0)
        if (start < 0) return
        val body = linux.substring(start, minOf(start + 6000, linux.length))
        val iProof = body.indexOf("setupProofStands")
        val iFlight = body.indexOf("setupRunInFlight")
        val iSubmit = body.indexOf("submitSetup(ctx)")
        check(
            "gate.proof-and-flight-before-submit",
            iProof >= 0 && iFlight > iProof && iSubmit > iFlight,
            "proof=$iProof flight=$iFlight submit=$iSubmit"
        )
        check(
            "gate.own-lock-and-flag",
            linux.contains("private val builderSetupLock") &&
                linux.contains("private val builderSetupChecking") &&
                body.contains("synchronized(builderSetupLock)")
        )
        // Not installed reads as the leg's answer, before
        // any gate evaluation.
        check(
            "gate.not-installed-first",
            body.indexOf("isInstalled(ctx)") in 0 until iProof
        )
    }

    // ---------- leg 4: the self-test witness shape ----------

    private fun witnessLeg() {
        val paths = NovaLinuxCore.LinuxPaths(
            prefix = "/p", home = "/p/home", jobs = "/p/home/jobs",
            tmp = "/p/tmp", exports = "/p/exports"
        )
        val script = NovaLinuxCore.selfTestScript(paths)
        check(
            "witness.python-gate-writes-done-exit1",
            script.contains("Python did not run") && script.contains("DONE exit=1 apk=")
        )
        check(
            "witness.jvm-gate-names-leg",
            script.contains("JVM leg FAILED")
        )
        check(
            "witness.apk-gate-names-leg",
            script.contains("APK leg: FAILED")
        )
        check(
            "witness.success-writes-done-exit0-once",
            script.split("DONE exit=0").size - 1 == 1,
            "count=${script.split("DONE exit=0").size - 1}"
        )
        // Every failure write names its leg BEFORE the
        // write: the gate's diagnosis precedes its DONE.
        val pyDiag = script.indexOf("Python did not run")
        val pyWrite = script.indexOf("DONE exit=1 apk=", pyDiag)
        check(
            "witness.diagnosis-before-done",
            pyDiag >= 0 && pyWrite > pyDiag
        )
    }

    // ---------- leg 5: the grammar truth table ----------

    private fun kind(text: String): NovaChatDoors.BuilderOrder? =
        NovaChatDoors.builderOrderKind(text, text.lowercase())

    private fun grammarLeg() {
        val setup = NovaChatDoors.BuilderOrder.SETUP
        val build = NovaChatDoors.BuilderOrder.BUILD
        // Arm S positives (§7).
        check("grammar.s-setup-linux", kind("set up linux") == setup)
        check("grammar.s-setup-linux-please", kind("setup linux please") == setup)
        check("grammar.s-run-builder-setup", kind("run the builder setup") == setup)
        check("grammar.s-setup-her-linux", kind("set up her linux") == setup)
        check("grammar.s-install-linux", kind("install linux") == setup)
        check("grammar.s-rerun-kit", kind("rerun the builder kit setup") == setup)
        check("grammar.s-polite", kind("please set up linux") == setup)
        // Arm S non-fires (§7 guards).
        check("grammar.s-no-referent", kind("set up my email") == null)
        check("grammar.s-install-app-not-setup", kind("install the app") != setup)
        check("grammar.s-question-opener", kind("how do i set up linux") == null)
        check("grammar.s-question-mark", kind("set up linux?") == null)
        check("grammar.s-negation", kind("don't set up linux") == null)
        check("grammar.s-report-not-order", kind("the builder setup is done") == null)
        check("grammar.s-overlong", kind("set up linux and then also do a great many other things for me today please") == null)
        check("grammar.s-multiline", kind("set up linux\nand hurry") == null)
        // Arm B positives (§7).
        check("grammar.b-build-app", kind("build me an app") == build)
        check("grammar.b-write-script", kind("write me a script") == build)
        check("grammar.b-please-build", kind("please build a calculator") == build)
        check("grammar.b-can-you-build", kind("can you build me an app?") == build)
        check("grammar.b-lets-build", kind("let's build a game") == build)
        check("grammar.b-make-tool", kind("make a tool for sorting photos") == build)
        // Arm B non-fires (§7 guards).
        check("grammar.b-write-email", kind("write an email") == null)
        check("grammar.b-why-build-failed", kind("why did the build fail") == null)
        check("grammar.b-build-failed-report", kind("the build failed again") == null)
        check("grammar.b-negation", kind("never build that app") == null)
        check("grammar.b-stop", kind("stop the build") == null)
        check(
            "grammar.b-pasted-code",
            kind("build an app\nfun main() { println(\"x\") }") == null
        )
        check("grammar.b-no-referent", kind("build it again") == null)
        check("grammar.b-plain-chat", kind("hello, how is the weather") == null)
    }

    // ---------- leg 6: the arm lifecycle ----------

    private fun armLeg(tree: File) {
        val chatA = "vc140-fixture-chat-a"
        val chatB = "vc140-fixture-chat-b"
        NovaTurnRegistry.clearToolValveArm(chatA)
        NovaTurnRegistry.clearToolValveArm(chatB)
        // No arm: a created context starts unlatched.
        val plain = NovaTurnRegistry.create(chatA, 1, "scope", TurnOrigin.OWNER, "hello", false, null)
        check("arm.unarmed-create-unlatched", !plain.toolValveOpen)
        // Arm → create consumes → latched; the arm is gone.
        NovaTurnRegistry.armToolValve(chatA)
        check("arm.armed-reads", NovaTurnRegistry.toolValveArmed(chatA))
        val latched = NovaTurnRegistry.create(chatA, 1, "scope", TurnOrigin.OWNER, "build me an app", false, null)
        check("arm.consumed-create-latched", latched.toolValveOpen)
        check("arm.consumed-arm-clears", !NovaTurnRegistry.toolValveArmed(chatA))
        // Double-create consumes once: the second context
        // for the same chat starts unlatched.
        val second = NovaTurnRegistry.create(chatA, 1, "scope", TurnOrigin.OWNER, "and another", false, null)
        check("arm.double-create-once", !second.toolValveOpen)
        // Per-chat isolation: an arm for A never latches B.
        NovaTurnRegistry.armToolValve(chatA)
        val other = NovaTurnRegistry.create(chatB, 1, "scope", TurnOrigin.OWNER, "unrelated", false, null)
        check("arm.per-chat-isolation", !other.toolValveOpen && NovaTurnRegistry.toolValveArmed(chatA))
        NovaTurnRegistry.clearToolValveArm(chatA)
        // The send-path fence at source shape: the head
        // clear stands inside sendInternal BEFORE the STOP
        // door matcher.
        val chat = src(tree, "NovaChat.kt")
        val sendIdx = chat.indexOf("private fun sendInternal")
        val clearIdx = chat.indexOf("NovaTurnRegistry.clearToolValveArm", sendIdx)
        val stopIdx = chat.indexOf("NovaStopTrigger.match(text)", sendIdx)
        check(
            "arm.head-clear-before-stop-door",
            sendIdx >= 0 && clearIdx > sendIdx && stopIdx > clearIdx,
            "send=$sendIdx clear=$clearIdx stop=$stopIdx"
        )
        // Consumption lives in create() itself.
        val turnCtx = src(tree, "NovaTurnContext.kt")
        check(
            "arm.consume-in-create",
            turnCtx.contains("toolValveArms.remove(chatId)") &&
                turnCtx.contains("ctx.toolValveOpen = true")
        )
        // A machine send never sets the arm: the doors'
        // latch call is guarded on !machine.
        val doors = src(tree, "NovaChatDoors.kt")
        check(
            // RE-PIN (owner rider 2026-11-21 19:59 EST —
            // the Plan/Build mode REMOVED, unified-loop
            // build): the BUILD arm no longer consults the
            // seam — it arms on the bare !machine guard, so
            // a machine send still never sets the arm.
            "arm.machine-never-sets",
            doors.contains("BuilderOrder.BUILD -> {\n                if (!machine) {")
        )
    }

    // ---------- leg 7: the composition seam ----------

    private fun seamLeg(tree: File) {
        // RE-PIN (vc140 freeze, 2026-11-21): the prepared
        // check "seam.open-in-this-build" called the seam
        // and expected true — the seam stood open because
        // no mode state existed on the prepared base.
        // vc132 has since frozen WITH its mode state, and
        // design §8 names this freeze as the wiring point:
        // the seam now reads NovaWorkMode.isBuild(), whose
        // value is device state (store + session arm), not
        // a host constant. The pin moves to source shape:
        // the seam's body names the mode state, and the
        // door-consultation order below stands unchanged.
        // RE-PIN (owner rider 2026-11-21 19:59 EST — the
        // Plan/Build mode REMOVED entire, folded into the
        // unified-loop build): there is no mode state for
        // the seam to read. The seam stands open as a
        // constant (`= true`, its original vc140 prepared
        // form) and is UNCALLED — neither arm consults it:
        // the SETUP arm proceeds straight to the setup, the
        // BUILD arm arms the valve on `!machine` alone. The
        // pins below move to that shape.
        val doorsSrc = src(tree, "NovaChatDoors.kt")
        check(
            "seam.open-in-one-mode",
            doorsSrc.contains("internal fun builderOrderGateAllows(): Boolean = true") &&
                !doorsSrc.contains("NovaWorkMode")
        )
        val doors = src(tree, "NovaChatDoors.kt")
        val doorIdx = doors.indexOf("when (builderOrderKind(t, low))")
        check("seam.door-exists", doorIdx >= 0)
        if (doorIdx < 0) return
        val region = doors.substring(doorIdx, minOf(doorIdx + 4000, doors.length))
        val iGateCall = region.indexOf("builderOrderGateAllows()")
        val iSubmit = region.indexOf("sendBuilderSetup(ctx, st, narration, orderShows)")
        val iArm = region.indexOf("NovaTurnRegistry.armToolValve(chatId)")
        check(
            "seam.arms-ungated-in-one-mode",
            iGateCall < 0 && iSubmit >= 0 && iArm > iSubmit,
            "gateCall=$iGateCall submit=$iSubmit arm=$iArm"
        )
        // The umbrella pass is start machinery: NovaSelfHeal
        // never consults the seam.
        val heal = src(tree, "NovaSelfHeal.kt")
        check("seam.pass-not-gated", !heal.contains("builderOrderGateAllows"))
    }

    // ---------- leg 8: the shipped valve, untouched ----------

    private fun valveLeg(tree: File) {
        val chat = src(tree, "NovaChat.kt")
        check(
            "valve.known-unsent-branch-stands",
            chat.contains("NovaBrains.ToolCallClass.KNOWN_UNSENT") &&
                chat.contains("ctx.fireToolValve(NovaBrains.resolveToolName(call.name))")
        )
        val turnCtx = src(tree, "NovaTurnContext.kt")
        check(
            "valve.named-fire-stands",
            turnCtx.contains("fun fireToolValve(name: String)") &&
                turnCtx.contains("NovaBrains.valveResultText(name)")
        )
        // The door journals its own line; it never reuses
        // the named valve (the doors never call fireToolValve).
        val doors = src(tree, "NovaChatDoors.kt")
        check(
            "valve.door-does-not-fire-named-valve",
            !doors.contains("fireToolValve") && doors.contains("\"tool-valve\"")
        )
    }

    // ---------- leg 9: the seat census, source shape ----------

    private fun seatLeg(tree: File) {
        val activity = src(tree, "NovaMainActivity.kt")
        val onCreateIdx = activity.indexOf("override fun onCreate")
        val proceedIdx = activity.indexOf("private fun proceedSignedIn()")
        check("seats.functions-found", onCreateIdx >= 0 && proceedIdx > onCreateIdx)
        if (onCreateIdx < 0 || proceedIdx < 0) return
        val onCreate = activity.substring(onCreateIdx, proceedIdx)
        // Both gate branches hand their completion to
        // proceedSignedIn, and the fall-through calls it:
        // no branch returns without reaching it. (The span
        // runs to proceedSignedIn's declaration, so it also
        // covers the small gate-theme helpers between the
        // two functions — the return test is therefore the
        // substantive one: every "return" in the span is a
        // gate branch whose login surface was just shown
        // with proceedSignedIn as its completion, and
        // onCreate's own body ends with the bare
        // fall-through call.)
        val showCallbacks = onCreate.split("NovaLoginUi.show(this) { proceedSignedIn() }").size - 1
        // Every bare return statement at onCreate's own
        // indent in the span must be a gate branch whose
        // login surface was just shown with proceedSignedIn
        // as its completion. (Statement-shaped needle: the
        // span's comments name returnToAccountGate(), which
        // is not an exit.)
        var returnsGated = true
        var scan = onCreate.indexOf("\n            return")
        while (scan >= 0) {
            val before = onCreate.substring(maxOf(0, scan - 400), scan)
            if (!before.contains("NovaLoginUi.show(this) { proceedSignedIn() }")) {
                returnsGated = false
            }
            scan = onCreate.indexOf("\n            return", scan + 1)
        }
        check(
            "seats.every-branch-reaches-proceed",
            showCallbacks == 2 && returnsGated &&
                onCreate.contains("proceedSignedIn()\n    }"),
            "callbacks=$showCallbacks returnsGated=$returnsGated"
        )
        // Inside proceedSignedIn: the umbrella thread call
        // stands after the pre-update guard, and the
        // device-checks pass starts inside the same body.
        val bodyEnd = activity.indexOf("\n    private fun ", proceedIdx + 10)
        val body = activity.substring(proceedIdx, if (bodyEnd > proceedIdx) bodyEnd else minOf(proceedIdx + 12000, activity.length))
        val iGuard = body.indexOf("preUpdateGuard")
        val iUmbrella = body.indexOf("runUmbrellaInstallPass")
        val iStart = body.indexOf("NovaSelfHeal.start(applicationContext)")
        check(
            "seats.umbrella-after-guard-inside-proceed",
            iGuard >= 0 && iUmbrella > iGuard,
            "guard=$iGuard umbrella=$iUmbrella"
        )
        check("seats.selfheal-start-inside-proceed", iStart >= 0, "start=$iStart")
    }

    // ---------- leg 10: the order, docs agree with code ----------

    private fun orderDocLeg(tree: File) {
        // vc140 freeze rebase (2026-11-21): linux.md's home
        // in vc139's layered docs tree is architecture/.
        val linuxMd = File(tree, "project/assets/docs/architecture/linux.md").readText(Charsets.UTF_8)
        val orderLine = linuxMd.lines().firstOrNull { it.contains("her source library first") } ?: ""
        val iSource = orderLine.indexOf("source library first")
        val iPayload = orderLine.indexOf("then the payload")
        val iKit = orderLine.indexOf("then the builder kit")
        val iIndexes = orderLine.indexOf("then her reference indexes")
        val iBlueprints = orderLine.indexOf("then her blueprint alarms")
        check(
            "orderdoc.linux-md-12.3",
            iSource >= 0 && iPayload > iSource && iKit > iPayload &&
                iIndexes > iKit && iBlueprints > iIndexes,
            "s=$iSource p=$iPayload kit=$iKit i=$iIndexes b=$iBlueprints"
        )
        // The old order sentence is gone entire.
        check(
            "orderdoc.old-order-sentence-removed",
            !linuxMd.contains("the payload, then her source library")
        )
        // The NOT_SET_UP road names the pass as the
        // standing road.
        check(
            "orderdoc.not-set-up-names-pass",
            linuxMd.contains("her start pass sends it on its own")
        )
    }

    // ---------- leg 11: the source-marker seam ----------

    private fun markerLeg() {
        val vc = NovaSourcePin.VERSION_CODE
        val sha = NovaSourcePin.SHA256
        val marker = NovaLinuxCore.sourceMarkerText(vc, sha)
        check(
            "marker.this-build-accepted",
            NovaLinuxCore.sourceMarkerCurrent(marker, vc, sha),
            marker
        )
        check(
            "marker.version-move-retires",
            !NovaLinuxCore.sourceMarkerCurrent(marker, vc + 1, sha)
        )
        check(
            "marker.other-bundle-retires",
            !NovaLinuxCore.sourceMarkerCurrent(marker, vc, "0".repeat(64))
        )
    }

    // ---------- leg 12: freeze addition A1 (the compressor) ----------

    private fun compressorLeg(tree: File) {
        // Owner order 2026-11-21 12:16 EST, confirmed
        // 12:17: fold at 30% on every window, preparation
        // at 20%, and preparation VISIBLE in the chat.
        check(
            "a1.fold-30-every-window",
            NovaChat.compactThresholdFraction(2_000) == 0.30 &&
                NovaChat.compactThresholdFraction(600_000) == 0.30 &&
                NovaChat.compactThresholdFraction(2_000_000) == 0.30
        )
        check(
            "a1.prepare-20",
            NovaChat.compactPrepareThreshold(2_000) == 400L &&
                NovaChat.compactPrepareThreshold(600_000) == 120_000L
        )
        val chat = src(tree, "NovaChat.kt")
        check(
            "a1.preparation-line-exists-and-is-plain",
            chat.contains("fun compactPreparingLine(fillPct: Int): String") &&
                chat.contains("Getting a fold ready")
        )
        // The line posts where a draft LANDS (after the
        // draft is stored), inside maybePrepareCompactDraft
        // — once per draft, fenced by the basis check above
        // it in the same function.
        val prepIdx = chat.indexOf("fun maybePrepareCompactDraft")
        val region = if (prepIdx >= 0) chat.substring(prepIdx, minOf(prepIdx + 3200, chat.length)) else ""
        check(
            "a1.preparation-line-posted-on-draft-landing",
            region.contains("appendMessage(\"note\", compactPreparingLine(fillPct), null, chatId)")
        )
        // The shipped document tells the same numbers.
        val memDoc = File(tree, "project/assets/docs/architecture/memory-and-documents.md").readText()
        check(
            "a1.doc-agrees",
            memDoc.contains("reaches 20% of the active model's") &&
                memDoc.contains("the fold itself fires at 30% of the window")
        )
    }

    // ---------- leg 13: freeze addition A3 (the microphone) ----------

    private fun micLeg(tree: File) {
        // MIC-INSPECTION fix set (owner report 2026-11-21
        // 11:51 EST), pinned at source shape — the roads
        // are Android glue; device proof stays pending.
        val bridge = src(tree, "NovaBridge.java")
        val sdIdx = bridge.indexOf("public String startDictation()")
        val sdRegion = if (sdIdx >= 0) bridge.substring(sdIdx, minOf(sdIdx + 2600, bridge.length)) else ""
        check(
            "a3.recorder-guard-before-recognizer",
            sdRegion.contains("if (recorder != null) return \"BLOCKED: A voice note is recording"),
            "guard in startDictation's head"
        )
        // SO-93-4 REWRITE (parent, 2026-11-27, build 93 / the voice strip): the two legs that
        // pinned the platform-recognizer road (resolve-real-service-skipping-her-stub and the
        // ERROR_CLIENT naming) pin machinery the owner's word removed entire — dictation now
        // rides Whisper only, through the surviving WAV capture road. The legs below pin the
        // new shape: the re-route stands, and no recognizer road remains in the bridge at all.
        check(
            "a3.dictation-rides-whisper-only",
            sdRegion.contains("return startHearRecording();") &&
                !bridge.contains("resolveRecognitionService") &&
                !bridge.contains("createSpeechRecognizer") &&
                !bridge.contains("SpeechRecognizer")
        )
        check(
            "a3.no-recognizer-error-road-left",
            !bridge.contains("ERROR_CLIENT") &&
                bridge.contains("BLOCKED: Already listening.")
        )
        val act = src(tree, "NovaMainActivity.kt")
        check(
            "a3.permission-result-42-consumed",
            act.contains("if (requestCode == 42)") &&
                act.contains("consumeDictationPermPending()") &&
                act.contains("Android won't show the prompt again")
        )
        check(
            "a3.bridge-flags-dictation-asks",
            bridge.contains("dictationPermPending = true;") &&
                bridge.contains("public boolean consumeDictationPermPending()")
        )
    }

    // ---------- leg 14: freeze addition A6 (her bubble) ----------

    private fun bubbleLeg(tree: File) {
        // Owner order 2026-11-21 12:21 EST: a bubble
        // around Nova's messages and code in chat, NO
        // bubble around her steps. Source shape (the
        // render is Android glue; device proof pending).
        val act = src(tree, "NovaMainActivity.kt")
        check(
            // MESSAGE-COLOURS RE-PIN, pre-freeze (owner orders
            // 2026-11-26 06:43–06:44 EST): her assignment is
            // now the fill-wearing form — bubbleNova(this,
            // herFill), herFill the message-colours resolution
            // (his pick for her side, else the theme's
            // herBubble); the leg's intent (her body wears
            // bubbleNova) is unchanged, only the assignment's
            // shape moved.
            "a6.her-body-wears-bubbleNova",
            act.contains("herBody.background = NovaUi.bubbleNova(this, herFill)")
        )
        check(
            // vc170 FREEZE RE-PIN, pre-freeze (the appearance
            // set, item 2): HIS bubble assignment is now the
            // colour-wearing form — bubbleMe(this, hisFill)
            // when his stored colour stands, the plain
            // bubbleMe(this) otherwise; his body still wears
            // bubbleMe (the leg's intent), only the
            // assignment's shape moved.
            "a6.his-body-unchanged",
            act.contains("hisBody.background = if (hisFill != null) NovaUi.bubbleMe(this, hisFill) else NovaUi.bubbleMe(this)")
        )
        // The bubble ground is assigned at exactly the
        // chat-render sites (CHAT-RENDER FREEZE
        // RE-PIN, 2026-11-22, gate-expectation correction,
        // pre-freeze): her plain settled body (the A6
        // assignment of record) and the live streaming diff
        // box. CABINET BUILD RE-PIN (owner display ruling
        // 2026-11-24 15:48 EST, Episode 15 — "keep the diff
        // but when it finishes it disappears"): the settled
        // bubble wrapper that carried a message's liveDiffs
        // under her words is REMOVED — at the finish the
        // diff leaves the chat face and stands only in the
        // record — so the count falls from three to two.
        // Her steps (episodesView) never receive it:
        // no bubbleNova within the episodes region of
        // messageView — the count's intent stands whole.
        // MESSAGE-COLOURS RE-PIN, pre-freeze (owner orders
        // 2026-11-26 06:43–06:44 EST): her body's assignment
        // takes the fill-wearing form bubbleNova(this,
        // herFill), so the no-arg form now stands ONCE (the
        // live streaming diff box) and the fill form ONCE
        // (her settled body) — the leg's intent (the bubble
        // ground is assigned at exactly the two chat-render
        // sites, and nowhere near her steps) stands whole.
        check(
            "a6.bubbleNova-assigned-once",
            act.split("NovaUi.bubbleNova(this)").size - 1 == 1 &&
                act.split("NovaUi.bubbleNova(this, herFill)").size - 1 == 1,
            "occurrences=${act.split("NovaUi.bubbleNova(this)").size - 1} plain, ${act.split("NovaUi.bubbleNova(this, herFill)").size - 1} fill-wearing"
        )
        val bodyIdx = act.indexOf("herBody.background = NovaUi.bubbleNova(this, herFill)")
        check(
            // RE-PIN (2026-11-22) - OWNER RIDER 2 (2026-11-22, owner's order 2026-11-22 04:20-04:24 EST at the tab build freeze, pointing at the 2026-11-21 18:41 preview - 'This what I want'; gate-expectation fence satisfied by his named order here): her steps
            // render NOWHERE in the chat, so no episodes
            // region stands above (or anywhere around) the
            // bubble; the bubble wraps her message body only.
            "a6.rider2-no-steps-render-in-chat",
            !act.contains("NovaStepsView.episodesView(") && bodyIdx >= 0,
            "bubble at $bodyIdx"
        )
        // Theme tokens govern the bubble (premium themes):
        // bubbleNova's fill + border come from NovaTheme.
        val ui = src(tree, "NovaUi.kt")
        check(
            "a6.bubble-from-theme-tokens",
            ui.contains("d.setColor(NovaTheme.herBubble())") &&
                ui.contains("d.setStroke(dp(ctx, 1), NovaTheme.hairline())")
        )
    }

    private fun ruleLeg(tree: File) {
        // A4 (owner order 2026-11-21): the shade phrase is
        // banned at the relay's source, and a standing
        // speech rule files to MEMORY — the classifier is
        // driven functionally; the wiring is source shape.
        check(
            "a4.ruleFrom-catches-the-ban",
            NovaVoice.ruleFrom("Never say still standing in your shade") != null &&
                NovaVoice.ruleFrom("don't use the phrase \"in your shade\"") != null &&
                NovaVoice.ruleFrom("Stop saying that phrase") != null &&
                NovaVoice.ruleFrom("Do not call me boss") != null
        )
        check(
            "a4.ruleFrom-falls-through",
            NovaVoice.ruleFrom("my goal is to sell the car") == null &&
                NovaVoice.ruleFrom("goal: sell the car") == null &&
                NovaVoice.ruleFrom("remember that the shop closes at six") == null &&
                NovaVoice.ruleFrom("never send that email") == null &&
                NovaVoice.ruleFrom("never say") == null &&
                NovaVoice.ruleFrom("what did the shop say") == null
        )
        val chat = src(tree, "NovaChat.kt")
        check(
            "a4.rule-door-in-localRoute-writes-memories",
            chat.contains("NovaVoice.ruleFrom(t)") &&
                chat.contains("Saved to your memory: \$ruleText")
        )
        val ctx = src(tree, "NovaContext.kt")
        check(
            "a4.relay-tail-is-the-plain-form",
            ctx.contains("— still in your notifications") &&
                !ctx.contains("— still standing in your shade")
        )
        check(
            "a4.tab-truth-names-add_memory",
            ctx.contains("file it with add_memory, never with add_goal")
        )
        val brains = src(tree, "NovaBrains.kt")
        check(
            // The bare word is counted: the description
            // carries it backslash-quoted inside the Kotlin
            // string, the two schema enums carry it plain —
            // three occurrences in all.
            "a4.nova_tabs-offers-add_memory-in-both-shapes",
            brains.split("add_memory").size - 1 >= 3,
            "occurrences=${brains.split("add_memory").size - 1}"
        )
        val doors = src(tree, "NovaChatDoors.kt")
        check(
            "a4.runTabsTool-writes-memories",
            doors.contains("action == \"add_memory\"") &&
                doors.contains("Saved to his memory: \$text")
        )
        val core = File(tree, "project/assets/phone-core.txt").readText()
        check(
            "a4.ban-stands-in-phone-core",
            core.contains("Banned phrase (owner order, 2026-11-21)") &&
                !core.contains("applied to the owner's shade")
        )
    }

    private fun bookGateLeg(tree: File) {
        // A5 (owner defect report 2026-11-21 12:19 EST):
        // the Book speaks in chat only when spoken to, or
        // on his explicit setting (default OFF). The gates
        // are source shape (the postings are Android/store
        // glue; device proof pending). A5-4's flow
        // consumption is vc138's machinery — NOT touched
        // here; this leg pins that NovaBookFlow is absent
        // from the gate set by construction (no gate call
        // was added to it).
        val door = src(tree, "NovaBookDoor.kt")
        check(
            "a5.setting-reader-default-off",
            door.contains("fun chatProactiveOn(): Boolean") &&
                door.contains("optBoolean(\"bookChatProactive\", false)")
        )
        check(
            "a5.suggestion-card-gated-with-tap-bypass",
            door.contains("if (!fromOwnerTap && !chatProactiveOn()) return")
        )
        val page = src(tree, "NovaBookPage.kt")
        check(
            "a5.tab-row-is-his-tap-and-the-toggle-stands",
            page.contains("postPendingSuggestionCard(chatId, fromOwnerTap = true)") &&
                page.contains("Book in chat — ") &&
                page.contains("NovaStore.settings().put(\"bookChatProactive\", !bookChatOn)")
        )
        val chat = src(tree, "NovaChat.kt")
        check(
            "a5.planner-book-leg-gated",
            chat.contains("if (NovaBookDoor.chatProactiveOn()) for (t in NovaBook.allOpenTasks())")
        )
        check(
            "a5.drain-skips-book-rows-while-off",
            chat.contains("if (o.optString(\"source\") == \"book\" && !NovaBookDoor.chatProactiveOn()) continue")
        )
        val mail = src(tree, "NovaMail.kt")
        check(
            "a5.mail-book-line-gated",
            mail.contains("if (!NovaBookDoor.chatProactiveOn()) return \"\"")
        )
        val flow = src(tree, "NovaBookFlow.kt")
        check(
            "a5.flow-machinery-untouched-by-the-gate",
            !flow.contains("chatProactiveOn")
        )
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = args.getOrNull(1)?.let { File(it) }
            ?.takeIf { File(it, "project/src/com/nova/agent/NovaLinux.kt").isFile }
        if (tree == null) {
            println("Vc140BuilderSetupFixture: FAIL — tree root not resolved (arg 2)")
            kotlin.system.exitProcess(1)
        }
        proofLeg()
        passLeg(tree)
        gateLeg(tree)
        witnessLeg()
        grammarLeg()
        armLeg(tree)
        seamLeg(tree)
        valveLeg(tree)
        seatLeg(tree)
        orderDocLeg(tree)
        markerLeg()
        compressorLeg(tree)
        micLeg(tree)
        bubbleLeg(tree)
        ruleLeg(tree)
        bookGateLeg(tree)

        if (failures > 0) {
            println("Vc140BuilderSetupFixture: $failures FAILURES of $checks checks")
            kotlin.system.exitProcess(1)
        }
        println("Vc140BuilderSetupFixture: ALL PASS ($checks checks)")
    }
}
