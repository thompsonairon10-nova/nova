package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * CameraFixFixture — host proof for build 29, leg 1
 * (§CAMERA-FIX; owner order 2026-12-02: "Put the camera fix
 * in 29").
 *
 * The defect (diagnosed by Nova herself on device and
 * verified against the shipped 28 source): the camera
 * capture's pending record — the MediaStore URI and the
 * photo's name — lived ONLY in NovaMainActivity's in-memory
 * fields. Android closing Nova while the camera was open
 * returned her with both fields empty; the result handler
 * fell to the camera's thumbnail; Samsung's camera sends
 * none; the photo died behind "The camera didn't hand back
 * a photo."
 *
 * The fix, and what this fixture proves of it:
 *
 *  (a) At launch the record is written DOWN in the store
 *      (NovaPendingCapture, through NovaChat's wrappers)
 *      BEFORE the camera intent fires — pure-layer
 *      round-trips plus source pins over the launch body:
 *      exactly one write, in the MediaStore branch, ahead
 *      of startActivityForResult; the no-MediaStore-door
 *      branch writes NO record and clears any earlier one;
 *      a launch failure clears it with the pending entry.
 *  (b) Death return: with the in-memory fields empty, the
 *      handler restores the record — gated by
 *      NovaPendingCapture.shouldRestore on the CAMERA_REQUEST
 *      binding — and the restored URI flows into the
 *      EXISTING success path (IS_PENDING clear +
 *      loadAttachments, the gallery road), unchanged.
 *  (c) Cancel with a restored record: the pending
 *      MediaStore entry is deleted and the handler keeps
 *      its silence — no note on that branch.
 *  (d) Every settle consumes the record: the handler reads
 *      it and clears it BEFORE any branch (success, cancel,
 *      thumbnail), so it is spent exactly once.
 *  (e) No record + no thumbnail: the hand-back failure
 *      note stands, byte for byte, and the thumbnail
 *      fallback is untouched.
 *  (f) A stale record — bound to a foreign request, or
 *      malformed — restores nothing: the pure gate refuses
 *      it, and the handler's consume-first clear means it
 *      is ignored once and gone, never loaded.
 *
 * The face itself (the camera intent, MediaStore writes,
 * process death on a real phone) is Android-only: the host
 * proves the pure record decisions directly and pins the
 * face wiring by source, in the standing idiom. The
 * on-device leg — kill Nova mid-capture, return, the photo
 * lands — is a DEVICE GATE for the owner's phone report,
 * not claimed here.
 *
 * Usage: CameraFixFixture <tempdir> [treeRoot]
 */
object CameraFixFixture {
    private var failures = 0

    private fun check(name: String, cond: Boolean) {
        if (cond) {
            println("PASS $name")
        } else {
            println("FAIL $name")
            failures++
        }
    }

    private fun count(haystack: String, needle: String): Int {
        var n = 0
        var i = haystack.indexOf(needle)
        while (i >= 0) {
            n++
            i = haystack.indexOf(needle, i + needle.length)
        }
        return n
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tree = File(args[1])
        val mainSrc = File(tree, "project/src/com/nova/agent/NovaMainActivity.kt").readText()
        val chatSrc = File(tree, "project/src/com/nova/agent/NovaChat.kt").readText()
        val pureSrc = File(tree, "project/src/com/nova/agent/NovaPendingCapture.kt").readText()
        val manifest = File(tree, "project/AndroidManifest.xml").readText()

        // The launch and handler bodies, sliced by their
        // signature anchors and the next member after each.
        val launch = mainSrc.substring(
            mainSrc.indexOf("private fun startCameraCapture()"),
            mainSrc.indexOf("private fun handleCameraResult(")
        )
        val handler = mainSrc.substring(
            mainSrc.indexOf("private fun handleCameraResult("),
            mainSrc.indexOf("private fun clearStagedAttachment(")
        )

        // ---------- the pure record (NovaPendingCapture) ----------

        val rec = NovaPendingCapture.Record(
            "content://media/external/images/media/100042", "Nova-1733145600000.jpg", 3004, 1733145600000L
        )
        check("pure: the store key is pendingCameraCapture",
            NovaPendingCapture.STORE_KEY == "pendingCameraCapture")
        check("pure: a record round-trips through its JSON whole",
            NovaPendingCapture.recordFromJson(NovaPendingCapture.recordToJson(rec)) == rec)
        check("pure: the stored shape carries exactly uri/name/request/ts",
            NovaPendingCapture.recordToJson(rec).let {
                it.length() == 4 && it.has("uri") && it.has("name") && it.has("request") && it.has("ts")
            })
        check("pure: a missing value reads as no record",
            NovaPendingCapture.readRecord(null) == null)
        check("pure: an empty object reads as no record",
            NovaPendingCapture.recordFromJson(JSONObject()) == null)
        check("pure: an empty-uri record reads as no record",
            NovaPendingCapture.recordFromJson(JSONObject().put("uri", "")) == null)
        check("pure: the restore gate opens for the bound request",
            NovaPendingCapture.shouldRestore(rec, 3004))
        check("pure: the restore gate refuses a foreign request (stale record)",
            !NovaPendingCapture.shouldRestore(rec, 9999))
        check("pure: the restore gate refuses no record",
            !NovaPendingCapture.shouldRestore(null, 3004))

        // The death simulation at the pure layer: the store
        // root exactly as launch leaves it; the in-memory
        // fields are simply never consulted (there are none
        // host-side) — the record alone must carry the
        // capture, and the consume must spend it once.
        val root = JSONObject()
        root.put(NovaPendingCapture.STORE_KEY, NovaPendingCapture.recordToJson(rec))
        val restored = NovaPendingCapture.readRecord(root.optJSONObject(NovaPendingCapture.STORE_KEY))
        check("death: the record launch wrote is readable after the fields are gone",
            restored == rec && NovaPendingCapture.shouldRestore(restored, 3004))
        root.remove(NovaPendingCapture.STORE_KEY)
        check("death: once consumed, the record reads as none and restores nothing",
            NovaPendingCapture.readRecord(root.optJSONObject(NovaPendingCapture.STORE_KEY)) == null &&
                !NovaPendingCapture.shouldRestore(
                    NovaPendingCapture.readRecord(root.optJSONObject(NovaPendingCapture.STORE_KEY)), 3004
                ))

        check("pure file: NovaPendingCapture imports no android.* (host-pinnable)",
            !pureSrc.contains("import android"))

        // ---------- (a) launch writes the record down first ----------

        check("launch: the durable record is written before the intent fires",
            launch.indexOf("NovaChat.savePendingCapture(") > 0 &&
                launch.indexOf("NovaChat.savePendingCapture(") <
                launch.indexOf("startActivityForResult(intent, CAMERA_REQUEST)"))
        check("launch: the write stands in the MediaStore branch, after the pending fields are set",
            launch.indexOf("NovaChat.savePendingCapture(") > launch.indexOf("pendingCameraUri = uri"))
        check("launch: the record carries the uri, the name and the CAMERA_REQUEST binding",
            launch.contains("NovaPendingCapture.Record(") &&
                launch.contains("uri.toString(), name, CAMERA_REQUEST"))
        check("launch: exactly one record write in the launch body",
            count(launch, "NovaChat.savePendingCapture(") == 1)
        check("launch: the no-door branch and the launch failure each clear the record (no record written there)",
            count(launch, "NovaChat.clearPendingCapture()") == 2)

        // ---------- the store wrappers (NovaChat) ----------

        check("store: NovaChat carries the read/write/clear wrappers over the one root key",
            chatSrc.contains("fun pendingCapture(): NovaPendingCapture.Record?") &&
                chatSrc.contains("fun savePendingCapture(record: NovaPendingCapture.Record)") &&
                chatSrc.contains("fun clearPendingCapture()") &&
                chatSrc.contains("NovaPendingCapture.STORE_KEY") &&
                chatSrc.contains("NovaStore.mutate") && chatSrc.contains("NovaStore.saveNow()"))

        // ---------- (b) + (d) the handler restores, consuming first ----------

        check("handler: the record is read at the head",
            handler.contains("val storedCapture = NovaChat.pendingCapture()"))
        check("handler: the record is consumed before any branch (spent exactly once)",
            handler.indexOf("NovaChat.clearPendingCapture()") > 0 &&
                handler.indexOf("NovaChat.clearPendingCapture()") < handler.indexOf("resultCode != RESULT_OK") &&
                count(handler, "NovaChat.clearPendingCapture()") == 1)
        check("handler: restore is gated on empty in-memory fields + the request binding",
            handler.contains("if (uri == null && NovaPendingCapture.shouldRestore(storedCapture, CAMERA_REQUEST))"))
        check("handler: shouldRestore is the only restore gate",
            count(handler, "shouldRestore") == 1)
        check("handler: the restored uri is re-parsed and the recorded name kept",
            handler.contains("uri = Uri.parse(storedCapture!!.uri)") &&
                handler.contains("restoredName = storedCapture.name"))
        check("handler: the restored capture flows into the existing success path (IS_PENDING clear, then loadAttachments)",
            handler.indexOf("NovaPendingCapture.shouldRestore") <
                handler.indexOf("loadAttachments(listOf(uri))") &&
                handler.indexOf("MediaStore.Images.Media.IS_PENDING, 0") <
                handler.indexOf("loadAttachments(listOf(uri))"))

        // ---------- (c) cancel keeps its silence ----------

        val cancelBranch = handler.substring(
            handler.indexOf("if (resultCode != RESULT_OK)"),
            handler.indexOf("MediaStore.Images.Media.IS_PENDING, 0")
        )
        check("handler (cancel): the pending MediaStore entry is deleted",
            cancelBranch.contains("contentResolver.delete(uri, null, null)"))
        check("handler (cancel): no note is posted on the cancel branch",
            !cancelBranch.contains("surfaceNote"))

        // ---------- (e) the no-record road is unchanged ----------

        check("handler (no record, no thumbnail): the hand-back note stands byte for byte",
            mainSrc.contains("The camera didn't hand back a photo."))
        check("handler: the thumbnail fallback still reads the returned bitmap",
            handler.contains("data?.extras?.get(\"data\") as? android.graphics.Bitmap"))

        // ---------- the fences of the leg ----------

        check("fences: the manifest carries no second CAMERA declaration from this leg",
            count(manifest, "android.permission.CAMERA") == 1)

        if (failures > 0) {
            println("CAMERA-FIX FIXTURE: $failures FAILURE(S)")
            kotlin.system.exitProcess(1)
        }
        println("CAMERA-FIX FIXTURE: ALL PASS")
    }
}
