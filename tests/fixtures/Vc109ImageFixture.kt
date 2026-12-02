package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * Vc109ImageFixture — host proof for vc109 / Nova v15.5.24,
 * SHE MAKES PICTURES: the generate_image door (design
 * INSPECTION-AND-DESIGN.md §7, as re-based by
 * REVERIFY-VC109.md §1.5 + §9 and the wire shapes pinned in
 * EXTERNAL-PIN.md — the dedicated Image API, NOT the chat
 * shape the design first assumed).
 *
 * The pins drive NovaImage's model seams directly (the
 * house style of Vc112StepsFixture /
 * Vc108ToolLoadingFixture): the request builder, the
 * routing table, and the executor through its three test
 * seams — imageTransportOverride (the transport is fed the
 * request BODY string and answers (status, body), so a
 * script can count calls per model by reading the body's
 * model field), imageKeyOverride (the router key, without
 * the vault), and imagePublisherOverride (the publisher,
 * answering the thread record a real publish would have
 * built, so no MediaStore / Android context is needed on
 * host). Source-shape legs read the production files from
 * File(tree, "project/src/com/nova/agent/…").
 *
 * ADAPTATION, recorded: parseImageResponse's result type
 * was not yet in the tree when this suite was written, so
 * its behaviour is pinned THROUGH the executor + transport
 * override (F3/F4: parsed bytes are exactly what the
 * publisher receives; an unparseable b64_json is a road
 * failure) and its handling of the recorded response
 * shapes is source-pinned in F10 — never by guessing a
 * return-type shape the contract did not name.
 *
 *  - F1 request shapes (EXTERNAL-PIN): road-1 generation
 *    body == {model: FIRST, prompt, n:1,
 *    output_format:"png"}, no input_references, no
 *    aspect_ratio; aspect "16:9" -> aspect_ratio; the edit
 *    body rides FALLBACK + input_references[0] as an
 *    image_url part carrying the data URL verbatim.
 *  - F2 routing: routeFor(false) == the IMAGE pick's four
 *    slots; routeFor(true) == the pick minus the free road
 *    (sixpick re-pin (2026-11-21): was [FIRST, FALLBACK] /
 *    [FALLBACK]); the road constants and the Image API
 *    endpoint are byte-exact.
 *  - F3 executor fallback: road 1 answers 429 -> road 2
 *    answers the recorded success body -> the result names
 *    Muse Image as maker AND names the switch ("Recraft
 *    V4.1 Flash didn't answer"); consumePublishedRecord() == the
 *    publisher's canned record; the record carries NO
 *    "base64" key anywhere (walked).
 *  - F4 no-image + bad-bytes triggers: a 200 with
 *    {"data":[]} on road 1 -> road 2 called exactly once;
 *    a data[0].b64_json that is not base64 is a road
 *    failure (falls back on road 1, fails the ask on
 *    road 2, nothing published).
 *  - F5 both roads fail: the result names BOTH scripted
 *    errors exactly; consumePublishedRecord() == null;
 *    the publisher never ran — no record is stashed.
 *  - F6 edit routing at the executor: a turn-carried image
 *    (turnImageDataUrl) -> the transport sees ONLY the
 *    FALLBACK model and the body carries
 *    input_references; road 1 is never called.
 *  - F7 no-key pivot: imageKeyOverride = "" -> the result
 *    is NovaImage.NO_KEY_RESULT byte-exact (the router's
 *    verbatim line) and the transport never runs;
 *    NovaTurnWall.kindFor == IMAGE_NO_ROUTE; the kind is
 *    pivot-class (isPivotClass, the real function, +
 *    PIVOT_CLASS source pin); pivotWallFor maps it to
 *    NovaPivot.Wall.IMAGE_NO_ROUTE; alternativesFor
 *    offers exactly the /key- and /model-backed doors.
 *  - F8 Leg 4 composition (the valve as built, REVERIFY
 *    §1.5): generate_image is in the WORKING seat's set
 *    and in no other seat's; ALL_TOOL_NAMES has 27
 *    entries (vc118-A: six mail tools follow generate_image
 *    at index 18; vc128: edit_chat_message appends after
 *    email_draft; vc129-freeze: book appends last); against the VOICE
 *    set the call classifies KNOWN_UNSENT (the valve's
 *    case — never executed blind), against WORKING it
 *    classifies SENT; the seven registration sites exist
 *    (NovaBrains.kt source pins).
 *  - F9 local brain: the LOCAL exclusion is F8's;
 *    LOCAL_BRAIN_REFUSAL is one line naming /model (vc118-A re-pin: the /key door is removed) and
 *    /key; NovaChat.kt's generate_image arm checks the
 *    local-brain state (the refusal) BEFORE calling
 *    runGenerateImageTool (source pin).
 *  - F10 result life (NovaImage.kt source pins): the
 *    production publisher writes MediaStore with
 *    RELATIVE_PATH "Pictures/Nova", IS_PENDING 1 then 0,
 *    MIME from the response media_type (never a hard-coded
 *    literal); receiptFromBytes receipts the working
 *    copy; the thread record is built by fileRecord with
 *    the MediaStore URI as its publishedTo and carries an
 *    "attachId"; parseImageResponse's recorded-shape
 *    handling (data / b64_json / media_type / data-URL
 *    prefix). Negative pin: publishPicture is called
 *    only from the success leg — no code path publishes
 *    bytes parseImageResponse did not return.
 *  - F11 httpPost seam: NovaBrains.httpPost is internal
 *    (not private) with the 30_000 default in its
 *    signature; NovaImage passes IMAGE_CALL_TIMEOUT_MS
 *    (120_000) at its call.
 *  - F12 renderer (NovaMainActivity.kt source pins): an
 *    image/ mime branch exists in messageView's nova
 *    attachment block and renders through
 *    imageAttachmentView; that view builds ACTION_VIEW
 *    and ACTION_SEND / EXTRA_STREAM intents on the
 *    MediaStore URI; NovaFileProvider is not referenced
 *    by the branch.
 *
 * Usage: Vc109ImageFixture <tempdir> <treeRoot>
 */
object Vc109ImageFixture {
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

    // ---------- recorded wire data (EXTERNAL-PIN) ----------

    /** A small REAL PNG (1x1, 70 bytes), base64 — the
     *  recorded success body's b64_json payload. */
    private const val PNG_B64 =
        "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAIAAACQd1PeAAAADUlEQVR4nGP4z8DwHwAFAAH/iZk9HQAAAABJRU5ErkJggg=="

    private fun pngBytes(): ByteArray = java.util.Base64.getDecoder().decode(PNG_B64)

    /** The recorded success body (EXTERNAL-PIN, verbatim
     *  shape): data[0].b64_json + media_type, usage.cost. */
    private fun successBody(): String =
        JSONObject()
            .put(
                "data", JSONArray().put(
                    JSONObject().put("b64_json", PNG_B64).put("media_type", "image/png")
                )
            )
            .put("usage", JSONObject().put("cost", 0.01))
            .toString()

    private fun errorBody(message: String): String =
        JSONObject().put("error", JSONObject().put("message", message)).toString()

    // ---------- seam state (reset per scenario) ----------

    private val capturedBodies = mutableListOf<String>()
    private val capturedModels = mutableListOf<String>()
    private var transportCalls = 0
    private var publisherCalls = 0
    private var publishedBytes: ByteArray? = null
    private var publishedMime: String? = null
    private var canned: JSONObject? = null

    private fun cannedRecord(): JSONObject = JSONObject()
        .put("name", "Nova-109-test.png")
        .put("mime", "image/png")
        .put(
            "dl", JSONObject()
                .put("state", "saved")
                .put("uri", "content://media/external/images/media/109")
        )

    /** Clear every seam + counter and drain any record a
     *  previous scenario stashed, so scenarios are
     *  independent in any order. */
    private fun resetSeams() {
        NovaImage.imageTransportOverride = null
        NovaImage.imageKeyOverride = null
        NovaImage.imagePublisherOverride = null
        NovaImage.consumePublishedRecord()
        capturedBodies.clear()
        capturedModels.clear()
        transportCalls = 0
        publisherCalls = 0
        publishedBytes = null
        publishedMime = null
        canned = null
    }

    /** Install a scripted transport: counts every call,
     *  records each body's model (the transport seam is fed
     *  the request body string), then answers per [script]
     *  keyed on that model. */
    private fun installTransport(script: (String) -> Pair<Int, String>) {
        NovaImage.imageTransportOverride = { body: String ->
            transportCalls++
            capturedBodies.add(body)
            val model = try {
                JSONObject(body).optString("model")
            } catch (e: Exception) {
                ""
            }
            capturedModels.add(model)
            script(model)
        }
    }

    /** Install the canned publisher: captures the exact
     *  bytes + mime it is handed, answers [cannedRecord]. */
    private fun installPublisher() {
        val rec = cannedRecord()
        canned = rec
        NovaImage.imagePublisherOverride = { bytes: ByteArray, mime: String ->
            publisherCalls++
            publishedBytes = bytes
            publishedMime = mime
            rec
        }
    }

    /** True when [key] appears as a key anywhere inside a
     *  JSONObject / JSONArray tree (the no-inline-base64
     *  walk of F3). */
    private fun hasKeyDeep(node: Any?, key: String): Boolean = when (node) {
        is JSONObject -> {
            if (node.has(key)) true
            else {
                var found = false
                val keys = node.keys()
                while (keys.hasNext() && !found) {
                    if (hasKeyDeep(node.opt(keys.next()), key)) found = true
                }
                found
            }
        }
        is JSONArray -> {
            var found = false
            for (i in 0 until node.length()) {
                if (hasKeyDeep(node.opt(i), key)) {
                    found = true
                    break
                }
            }
            found
        }
        else -> false
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args.getOrElse(0) { "." })
        dir.mkdirs()
        val storeDir = File(dir, "store")
        storeDir.mkdirs()
        try {
            NovaStore.init(storeDir)
        } catch (e: Exception) {
            // The store backs the journal the executor may
            // write; a host store failure must not mask the
            // pins below — the seams themselves are in-memory.
            println("INFO NovaStore.init on host: ${e.message}")
        }
        val tree = File(args.getOrElse(1) { args.getOrElse(0) { "." } })
        fun src(name: String): String {
            val f = File(tree, "project/src/com/nova/agent/$name")
            return if (f.isFile) f.readText() else ""
        }
        val imageSrc = src("NovaImage.kt")
        val brainsSrc = src("NovaBrains.kt")
        val chatSrc = src("NovaChat.kt")
        val mainSrc = src("NovaMainActivity.kt")
        val turnWallSrc = src("NovaTurnWall.kt")

        f1RequestShapes()
        f2Routing()
        f3ExecutorFallback()
        f4NoImageAndBadBytes()
        f5BothRoadsFail()
        f6EditRouting()
        f7NoKeyPivot(turnWallSrc)
        f8Leg4Composition(brainsSrc)
        f9LocalBrain(chatSrc)
        f10ResultLife(imageSrc)
        f11HttpPostSeam(brainsSrc, imageSrc)
        f12Renderer(mainSrc)

        resetSeams()
        println("VC109-IMAGE: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VC109-IMAGE FIXTURE: ALL PASS")
    }

    // ---------- F1: request shapes ----------

    private fun f1RequestShapes() {
        val prompt = "a red lighthouse at dusk"
        val gen = NovaImage.buildImageRequestBody(NovaImage.IMAGE_ROAD_FIRST, prompt, null, null)
        check(
            "vc109 F1: road-1 generation body == {model: FIRST, prompt, n:1, output_format:\"png\"} (the EXTERNAL-PIN recorded shape)",
            gen.optString("model") == NovaImage.IMAGE_ROAD_FIRST &&
                gen.optString("prompt") == prompt &&
                gen.optInt("n") == 1 &&
                gen.optString("output_format") == "png",
            "body=$gen"
        )
        check(
            "vc109 F1: the generation body carries NO input_references and NO aspect_ratio (both ride only when the ask carries them)",
            !gen.has("input_references") && !gen.has("aspect_ratio"),
            "body=$gen"
        )
        val wide = NovaImage.buildImageRequestBody(NovaImage.IMAGE_ROAD_FIRST, prompt, "16:9", null)
        check(
            "vc109 F1: with aspect \"16:9\" the body carries aspect_ratio \"16:9\" (and still no input_references)",
            wide.optString("aspect_ratio") == "16:9" &&
                wide.optString("model") == NovaImage.IMAGE_ROAD_FIRST &&
                !wide.has("input_references"),
            "body=$wide"
        )
        val dataUrl = "data:image/png;base64,$PNG_B64"
        val edit = NovaImage.buildImageRequestBody(NovaImage.IMAGE_ROAD_FALLBACK, prompt, null, dataUrl)
        val refs = edit.optJSONArray("input_references")
        val ref0 = refs?.optJSONObject(0)
        check(
            "vc109 F1: the edit body rides FALLBACK + input_references[0] == {type:\"image_url\", image_url:{url: the data URL verbatim}} (the EXTERNAL-PIN recorded edit shape)",
            edit.optString("model") == NovaImage.IMAGE_ROAD_FALLBACK &&
                refs != null && refs.length() == 1 &&
                ref0?.optString("type") == "image_url" &&
                ref0?.optJSONObject("image_url")?.optString("url") == dataUrl,
            "body=$edit"
        )
    }

    // ---------- F2: routing ----------

    private fun f2Routing() {
        check(
            "vc109 F2: the road constants are byte-exact (his order, EXTERNAL-PIN re-check: the free listing still live)",
            NovaImage.IMAGE_ROAD_FIRST == "recraft/recraft-v4.1-flash-v2:free" &&
                NovaImage.IMAGE_ROAD_FALLBACK == "meta/muse-image" &&
                NovaImage.IMAGE_API_URL == "https://openrouter.ai/api/v1/images",
            "first=${NovaImage.IMAGE_ROAD_FIRST} fallback=${NovaImage.IMAGE_ROAD_FALLBACK} url=${NovaImage.IMAGE_API_URL}"
        )
        // FINAL-SHAPE RESTORATION (owner, 2026-11-27): the
        // router-deletion form of this fixture (2026-11-25)
        // walked the ONE section's chain and set an owner-set
        // one chain as the F3–F6 device; that form is
        // withdrawn entire — the IMAGE pick stands again and
        // these legs are the vc174 fixture's standing legs,
        // restored: F2 pins routeFor(false) == the IMAGE
        // pick's shipped four slots and routeFor(true) ==
        // the edit walk skipping the free road.
        check(
            "vc109 F2: routeFor(false) == the IMAGE pick's four slots in order — a generation walks the pick, each slot at most once (sixpick re-pin (2026-11-21): was the two roads [FIRST, FALLBACK])",
            NovaImage.routeFor(false) == listOf(NovaImage.IMAGE_ROAD_FIRST, NovaImage.IMAGE_ROAD_FALLBACK, "minimax/minimax-m3.1-flash", "baidu/ernie-5.5-flash-preview:free"),
            "route=${NovaImage.routeFor(false)}"
        )
        check(
            "vc109 F2: routeFor(true) == the pick minus the free road — an edit never goes to road 1 (generation-only by its own FAQ), starting at Muse Image (sixpick re-pin (2026-11-21): was [FALLBACK] alone, the shipped edit pin; the pick's walk supersedes the pin's form)",
            NovaImage.routeFor(true) == listOf(NovaImage.IMAGE_ROAD_FALLBACK, "minimax/minimax-m3.1-flash", "baidu/ernie-5.5-flash-preview:free"),
            "route=${NovaImage.routeFor(true)}"
        )
    }

    // ---------- F3: executor fallback ----------

    private fun f3ExecutorFallback() {
        resetSeams()
        NovaImage.imageKeyOverride = "fixture-router-key"
        installTransport { model ->
            when (model) {
                NovaImage.IMAGE_ROAD_FIRST -> 429 to errorBody("rate limited")
                NovaImage.IMAGE_ROAD_FALLBACK -> 200 to successBody()
                else -> 500 to errorBody("unexpected model $model")
            }
        }
        installPublisher()
        val result = NovaImage.runGenerateImageTool(
            JSONObject().put("prompt", "a red lighthouse at dusk"), null
        )
        check(
            "vc109 F3: road 1 was called once and road 2 exactly once, in that order (one ask = at most one call per road)",
            capturedModels == listOf(NovaImage.IMAGE_ROAD_FIRST, NovaImage.IMAGE_ROAD_FALLBACK),
            "models=$capturedModels"
        )
        check(
            "vc109 F3: the result names Muse Image as the maker of the picture",
            result.contains("Muse Image"),
            "result=$result"
        )
        check(
            "vc109 F3: the switch is visible, never silent — the result names it (\"Recraft V4.1 Flash didn't answer\") (sixpick re-pin (2026-11-21): the walk names the answering and failing models by their pick friendly names)",
            result.contains("Recraft V4.1 Flash didn't answer"),
            "result=$result"
        )
        check(
            "vc109 F3: the publisher received exactly the parsed PNG bytes + the response's media_type (parseImageResponse's output is the publisher's input)",
            publisherCalls == 1 &&
                publishedBytes != null && publishedBytes!!.contentEquals(pngBytes()) &&
                publishedMime == "image/png",
            "calls=$publisherCalls mime=$publishedMime bytes=${publishedBytes?.size}"
        )
        val consumed = NovaImage.consumePublishedRecord()
        check(
            "vc109 F3: consumePublishedRecord() == the publisher's canned record (the MediaStore URI riding its dl block)",
            consumed != null && canned != null &&
                (consumed === canned || consumed.toString() == canned.toString()) &&
                consumed.optJSONObject("dl")?.optString("uri") ==
                "content://media/external/images/media/109" &&
                consumed.optJSONObject("dl")?.optString("state") == "saved",
            "consumed=$consumed"
        )
        check(
            "vc109 F3: the published record contains NO \"base64\" key anywhere (walked — the thread record rides by reference, never inline base64)",
            consumed != null && !hasKeyDeep(consumed, "base64"),
            "consumed=$consumed"
        )
    }

    // ---------- F4: no-image + bad-bytes triggers ----------

    private fun f4NoImageAndBadBytes() {
        // (a) Road 1 answers 200 with no image in it.
        resetSeams()
        NovaImage.imageKeyOverride = "fixture-router-key"
        installTransport { model ->
            when (model) {
                NovaImage.IMAGE_ROAD_FIRST -> 200 to """{"data":[]}"""
                NovaImage.IMAGE_ROAD_FALLBACK -> 200 to successBody()
                else -> 500 to errorBody("unexpected model $model")
            }
        }
        installPublisher()
        val resultA = NovaImage.runGenerateImageTool(
            JSONObject().put("prompt", "a harbour in fog"), null
        )
        check(
            "vc109 F4: a no-image road-1 reply (200, {\"data\":[]}) is a fallback trigger — road 2 called exactly once and the picture is Muse Image's",
            capturedModels == listOf(NovaImage.IMAGE_ROAD_FIRST, NovaImage.IMAGE_ROAD_FALLBACK) &&
                capturedModels.count { it == NovaImage.IMAGE_ROAD_FALLBACK } == 1 &&
                resultA.contains("Muse Image") && publisherCalls == 1,
            "models=$capturedModels result=$resultA"
        )
        NovaImage.consumePublishedRecord()

        // (b) Road 1 answers an image whose b64_json is not
        // base64 ("A" — a lone base64 char is undecodable in
        // every decoder). That is a road failure, not a
        // picture: the ask falls back.
        resetSeams()
        NovaImage.imageKeyOverride = "fixture-router-key"
        installTransport { model ->
            when (model) {
                NovaImage.IMAGE_ROAD_FIRST ->
                    200 to """{"data":[{"b64_json":"A","media_type":"image/png"}]}"""
                NovaImage.IMAGE_ROAD_FALLBACK -> 200 to successBody()
                else -> 500 to errorBody("unexpected model $model")
            }
        }
        installPublisher()
        val resultB = NovaImage.runGenerateImageTool(
            JSONObject().put("prompt", "a harbour in fog"), null
        )
        check(
            "vc109 F4: an invalid-base64 b64_json on road 1 is a road failure — the ask falls back and the publisher receives road 2's real PNG bytes, never the bad payload",
            capturedModels == listOf(NovaImage.IMAGE_ROAD_FIRST, NovaImage.IMAGE_ROAD_FALLBACK) &&
                publisherCalls == 1 &&
                publishedBytes != null && publishedBytes!!.contentEquals(pngBytes()) &&
                resultB.contains("Muse Image"),
            "models=$capturedModels result=$resultB"
        )
        NovaImage.consumePublishedRecord()

        // (c) The same bad bytes on road 2 (after a no-image
        // road 1) fail the ask exactly: nothing is
        // published, no record is stashed.
        resetSeams()
        NovaImage.imageKeyOverride = "fixture-router-key"
        installTransport { model ->
            when (model) {
                NovaImage.IMAGE_ROAD_FIRST -> 200 to """{"data":[]}"""
                NovaImage.IMAGE_ROAD_FALLBACK ->
                    200 to """{"data":[{"b64_json":"A","media_type":"image/png"}]}"""
                else -> 500 to errorBody("unexpected model $model")
            }
        }
        installPublisher()
        val resultC = NovaImage.runGenerateImageTool(
            JSONObject().put("prompt", "a harbour in fog"), null
        )
        check(
            "vc109 F4: an invalid-base64 b64_json on road 2 fails the ask exactly — the publisher never ran and no record is stashed",
            resultC.isNotBlank() && publisherCalls == 0 &&
                NovaImage.consumePublishedRecord() == null,
            "result=$resultC publisherCalls=$publisherCalls"
        )
    }

    // ---------- F5: both roads fail ----------

    private fun f5BothRoadsFail() {
        resetSeams()
        NovaImage.imageKeyOverride = "fixture-router-key"
        installTransport { model ->
            when (model) {
                NovaImage.IMAGE_ROAD_FIRST -> 429 to errorBody("recraft quota exhausted for today")
                NovaImage.IMAGE_ROAD_FALLBACK -> 502 to errorBody("muse upstream is down")
                else -> 500 to errorBody("unexpected model $model")
            }
        }
        installPublisher()
        val result = NovaImage.runGenerateImageTool(
            JSONObject().put("prompt", "a lighthouse nobody will see"), null
        )
        check(
            "vc109 F5: every road fails — the result names the errors exactly (each road's own scripted message, verbatim) (sixpick re-pin (2026-11-21): the walk now runs all four slots)",
            result.contains("recraft quota exhausted for today") &&
                result.contains("muse upstream is down"),
            "result=$result"
        )
        check(
            "vc109 F5: every road was tried once each, the publisher never ran, and consumePublishedRecord() == null — no record stashed, no picture claimed (sixpick re-pin (2026-11-21))",
            capturedModels == listOf(NovaImage.IMAGE_ROAD_FIRST, NovaImage.IMAGE_ROAD_FALLBACK, "minimax/minimax-m3.1-flash", "baidu/ernie-5.5-flash-preview:free") &&
                publisherCalls == 0 &&
                NovaImage.consumePublishedRecord() == null,
            "models=$capturedModels publisherCalls=$publisherCalls"
        )
    }

    // ---------- F6: edit routing at the executor ----------

    private fun f6EditRouting() {
        resetSeams()
        NovaImage.imageKeyOverride = "fixture-router-key"
        installTransport { 200 to successBody() }
        installPublisher()
        val dataUrl = "data:image/png;base64,$PNG_B64"
        val result = NovaImage.runGenerateImageTool(
            JSONObject().put("prompt", "make it blue hour"), dataUrl
        )
        val body = capturedBodies.firstOrNull()?.let {
            try {
                JSONObject(it)
            } catch (e: Exception) {
                null
            }
        }
        val refs = body?.optJSONArray("input_references")
        val ref0 = refs?.optJSONObject(0)
        check(
            "vc109 F6: a turn-carried image makes the ask an edit — the transport sees ONLY the FALLBACK model (road 1 is never called)",
            capturedModels == listOf(NovaImage.IMAGE_ROAD_FALLBACK),
            "models=$capturedModels"
        )
        check(
            "vc109 F6: the edit body carries input_references[0] as the image_url part with the turn image's data URL verbatim",
            body != null &&
                body.optString("model") == NovaImage.IMAGE_ROAD_FALLBACK &&
                refs != null && refs.length() == 1 &&
                ref0?.optString("type") == "image_url" &&
                ref0?.optJSONObject("image_url")?.optString("url") == dataUrl,
            "body=$body"
        )
        check(
            "vc109 F6: the edit's result life is a generation's — published once, Muse Image named as maker",
            publisherCalls == 1 && result.contains("Muse Image"),
            "result=$result publisherCalls=$publisherCalls"
        )
        NovaImage.consumePublishedRecord()
    }

    // ---------- F7: no-key pivot ----------

    private fun f7NoKeyPivot(turnWallSrc: String) {
        resetSeams()
        NovaImage.imageKeyOverride = ""
        installTransport { 200 to successBody() }
        installPublisher()
        val result = NovaImage.runGenerateImageTool(
            JSONObject().put("prompt", "a picture with no key behind it"), null
        )
        check(
            "vc109 F7: NO_KEY_RESULT is the router's verbatim no-key line (NovaBrains.kt's sync-leg sentence, byte-exact)",
            NovaImage.NO_KEY_RESULT ==
                "Nova router — the router needs its OpenRouter key first; mine is built in, and it isn't available in this build, so nothing was dispatched. There is no key for you to add — the fix is a new build carrying a working key.",
            "noKey=${NovaImage.NO_KEY_RESULT}"
        )
        check(
            "vc109 F7: with no key the executor returns NO_KEY_RESULT byte-exact and the transport + publisher are NEVER invoked (nothing was dispatched)",
            result == NovaImage.NO_KEY_RESULT && transportCalls == 0 && publisherCalls == 0 &&
                NovaImage.consumePublishedRecord() == null,
            "result=$result transportCalls=$transportCalls"
        )
        check(
            "vc109 F7: NovaTurnWall.kindFor(the no-key result) == IMAGE_NO_ROUTE (\"image-no-route\")",
            NovaTurnWall.IMAGE_NO_ROUTE == "image-no-route" &&
                NovaTurnWall.kindFor(result) == NovaTurnWall.IMAGE_NO_ROUTE,
            "kind=${NovaTurnWall.kindFor(result)}"
        )
        val pivotClassBody = turnWallSrc
            .substringAfter("private val PIVOT_CLASS")
            .substringBefore(")")
        check(
            "vc109 F7: the kind is pivot-class — isPivotClass(IMAGE_NO_ROUTE) is true (the real function) and the kind stands in PIVOT_CLASS itself (source pin, the set is private)",
            NovaTurnWall.isPivotClass(NovaTurnWall.IMAGE_NO_ROUTE) &&
                pivotClassBody.contains("IMAGE_NO_ROUTE"),
            "pivotClass=$pivotClassBody"
        )
        check(
            "vc109 F7: pivotWallFor maps the kind to NovaPivot.Wall.IMAGE_NO_ROUTE",
            NovaTurnWall.pivotWallFor(NovaTurnWall.IMAGE_NO_ROUTE, result) ==
                NovaPivot.Wall.IMAGE_NO_ROUTE,
            "wall=${NovaTurnWall.pivotWallFor(NovaTurnWall.IMAGE_NO_ROUTE, result)}"
        )
        val alts = NovaPivot.alternativesFor(NovaPivot.Wall.IMAGE_NO_ROUTE)
        check(
            "vc109 F7: alternativesFor(IMAGE_NO_ROUTE) offers exactly the /model-backed alternative — the /key door is removed (vc118-A), so the one road is the pick (no invented cure)",
            alts.isNotEmpty() &&
                alts.all { it.contains("/model") } &&
                alts.none { it.contains("/key") },
            "alts=$alts"
        )
    }

    // ---------- F8: Leg 4 composition ----------

    private fun f8Leg4Composition(brainsSrc: String) {
        val working = NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.WORKING, false)
        check(
            "vc109 F8: generate_image is in the WORKING seat's set",
            "generate_image" in working,
            "working=$working"
        )
        check(
            "vc109 F8: generate_image is in NO other seat's set (PLANNING / PHONE / VOICE / LOCAL / WORKER all lack it)",
            listOf(
                NovaBrains.ToolSeat.PLANNING, NovaBrains.ToolSeat.PHONE,
                NovaBrains.ToolSeat.VOICE, NovaBrains.ToolSeat.LOCAL,
                NovaBrains.ToolSeat.WORKER
            ).none { "generate_image" in NovaBrains.toolNamesForSeat(it, false) }
        )
        check(
            // vc129-freeze re-pin (merge of the vc128 + vc129
            // corrections, both pre-freeze on their lanes):
            // edit_chat_message appends after email_draft
            // (25 -> 26, vc128) and book appends after it
            // (26 -> 27, vc129) — the census grows 25 -> 27,
            // generate_image's position at index 18 — the
            // property this check exists to hold — is
            // untouched, and the array's last entry is now
            // book. The pin's intent (the census is exact,
            // positions of record stand) is unchanged.
            // vc118-B freeze re-pin (pre-freeze, this freeze):
            // the census grows by exactly the seven chartered
            // connector tools — github, plaid, spotify,
            // dropbox, zoom, instagram, facebook append after
            // book in NovaBrains' merged order; generate_image
            // keeps index 18, so its array position on every
            // form is unchanged, and the last entry is now
            // facebook. Intent preserved at the new membership.
            // self-view re-pin (2026-11-23, build 60,
            // pre-freeze): the census grows by exactly one —
            // self_view appends after phone_hands;
            // generate_image keeps index 18, and the last
            // entry is now self_view. Intent preserved at
            // the new membership.
            // cli-anything re-pin (2026-11-23, build 61,
            // pre-freeze): the census grows by exactly one —
            // cli_hub appends after self_view;
            // generate_image keeps index 18, and the last
            // entry is now snaga_bridge. Intent preserved at
            // the new membership.
            // BUILD 65 FREEZE RE-PIN Q3 (2026-11-23; gate-expectation fence, parent sign-off of record in
            // FREEZE-REPORT.md): the census grows by exactly the five build-65 merge tools in the merged
            // landing order (S24 re-derivation) — rewrite_doc after snaga_bridge, self_drive after
            // rewrite_doc, build_project after self_drive, self_maintain after build_project, nova_update
            // last — 38 -> 43; generate_image keeps index 18. Intent preserved at the new membership.
            "vc109 F8: ALL_TOOL_NAMES has 51 entries (vc118-A re-pin: the six mail tools append after generate_image, whose position at index 18 still fixes its array position on every form; vc128 re-pin: edit_chat_message appends after email_draft; vc129-freeze re-pin: book appends after it; vc118-B freeze re-pin: the seven connector tools append after book; phone-hands re-pin 2026-11-21: phone_hands appends after facebook; self-view re-pin 2026-11-23: self_view appends after phone_hands; cli-anything re-pin 2026-11-23: cli_hub appends after self_view; snaga re-pin 2026-11-23: snaga_bridge appends after cli_hub; build-65 re-pin Q3 2026-11-23: rewrite_doc, self_drive, build_project, self_maintain, nova_update append in merged landing order; build-68 (vc160) re-pin 2026-11-24: browser_job appends after nova_update; build-101 (vc193): build_app + verify_signed_app append after browser_job (carried unpinned here); build-102 (vc194) re-pin 2026-11-29: Lane A’s five append after verify_signed_app, run_workflow last)",
            NovaBrains.ALL_TOOL_NAMES.size == 51 &&
                NovaBrains.ALL_TOOL_NAMES[18] == "generate_image" &&
                NovaBrains.ALL_TOOL_NAMES.last() == "run_workflow",
            "all=${NovaBrains.ALL_TOOL_NAMES}"
        )
        check(
            "vc109 F8: the valve as built — a VOICE-seat call for generate_image classifies KNOWN_UNSENT (never executed blind; the valve spends a round and the full set rides the next), and against the WORKING set it classifies SENT",
            NovaBrains.classifyToolCall(
                "generate_image", NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.VOICE, false)
            ) == NovaBrains.ToolCallClass.KNOWN_UNSENT &&
                NovaBrains.classifyToolCall("generate_image", working) ==
                NovaBrains.ToolCallClass.SENT
        )
        check(
            "vc109 F8: source pin — the oaToolFor / gToolFor arms route generate_image to NovaImage's builders",
            brainsSrc.contains("\"generate_image\" -> NovaImage.toolOaGenerateImage()") &&
                brainsSrc.contains("\"generate_image\" -> NovaImage.toolGGenerateImage()")
        )
        check(
            "vc109 F8: source pin — allOaTools / allGTools put generate_image's declarations (the valve's full set carries it on both forms)",
            brainsSrc.contains(".put(NovaImage.toolOaGenerateImage())") &&
                brainsSrc.contains(".put(NovaImage.toolGGenerateImage())")
        )
        check(
            // vc130 FREEZE RE-POINT (2026-11-21; fence §6f): the anthropicTools
            // list was deleted with its provider; the generate_image entry's
            // standing form is the OA builder's name->builder arm, with the
            // full OA array carrying the same builder — one builder, no third.
            "vc109 F8: source pin — the OA builder carries the generate_image entry (name->builder arm + the full array; the Anthropic form removed with its provider, vc130)",
            brainsSrc.contains("\"generate_image\" -> NovaImage.toolOaGenerateImage()") &&
                brainsSrc.contains(".put(NovaImage.toolOaGenerateImage())") &&
                !brainsSrc.contains("anthropicTools()")
        )
    }

    // ---------- F9: local brain ----------

    private fun f9LocalBrain(chatSrc: String) {
        check(
            "vc109 F9: the LOCAL seat exclusion stands (F8's pin, restated for the local leg): generate_image is not in the LOCAL set",
            "generate_image" !in NovaBrains.toolNamesForSeat(NovaBrains.ToolSeat.LOCAL, false)
        )
        check(
            "vc109 F9: LOCAL_BRAIN_REFUSAL is ONE line naming the one door that changes it — /model (vc118-A: the /key door is removed)",
            NovaImage.LOCAL_BRAIN_REFUSAL.isNotBlank() &&
                !NovaImage.LOCAL_BRAIN_REFUSAL.contains("\n") &&
                NovaImage.LOCAL_BRAIN_REFUSAL.contains("/model") &&
                !NovaImage.LOCAL_BRAIN_REFUSAL.contains("/key"),
            "refusal=${NovaImage.LOCAL_BRAIN_REFUSAL}"
        )
        val armIdx = chatSrc.indexOf("\"generate_image\" ->")
            .let { if (it >= 0) it else chatSrc.indexOf("\"generate_image\"") }
        val refusalIdx = if (armIdx >= 0) chatSrc.indexOf("LOCAL_BRAIN_REFUSAL", armIdx) else -1
        val runIdx = if (armIdx >= 0) chatSrc.indexOf("runGenerateImageTool", armIdx) else -1
        check(
            "vc109 F9: source pin — NovaChat.kt's generate_image arm checks the local-brain state (the LOCAL_BRAIN_REFUSAL leg) BEFORE calling runGenerateImageTool, so a local-brain turn refuses in the family's own words and no provider call is made",
            armIdx >= 0 && refusalIdx > armIdx && runIdx > refusalIdx,
            "arm=$armIdx refusal=$refusalIdx run=$runIdx"
        )
    }

    // ---------- F10: result life (source pins) ----------

    private fun f10ResultLife(imageSrc: String) {
        check(
            "vc109 F10: source pin — NovaImage.kt stands at all (the production file the contract names)",
            imageSrc.isNotEmpty()
        )
        check(
            "vc109 F10: source pin — parseImageResponse handles the recorded shapes: the data array, b64_json, media_type, and a data:-URL prefix on the payload (EXTERNAL-PIN: the bytes may ride as a data URL)",
            imageSrc.contains("fun parseImageResponse") &&
                imageSrc.contains("\"data\"") &&
                imageSrc.contains("\"b64_json\"") &&
                imageSrc.contains("\"media_type\"") &&
                imageSrc.contains("\"data:\""),
            ""
        )
        check(
            "vc109 F10: source pin — the production publisher writes MediaStore with RELATIVE_PATH \"Pictures/Nova\" (the camera door's home, gallery-visible)",
            imageSrc.contains("RELATIVE_PATH") && imageSrc.contains("\"Pictures/Nova\"")
        )
        val pending1 = imageSrc.indexOf("IS_PENDING, 1")
        val pending0 = imageSrc.indexOf("IS_PENDING, 0")
        check(
            "vc109 F10: source pin — the IS_PENDING dance stands in order: 1 at insert, 0 after the bytes are written",
            pending1 >= 0 && pending0 > pending1,
            "pending1=$pending1 pending0=$pending0"
        )
        check(
            "vc109 F10: source pin — the saved MIME follows the response's media_type: the MediaStore MIME_TYPE is written from the parsed mime, never a hard-coded \"image/png\" literal",
            imageSrc.contains("MIME_TYPE") &&
                !imageSrc.contains("MIME_TYPE, \"image/png\"")
        )
        check(
            "vc109 F10: source pin — receiptFromBytes is called for the attachments-store working copy (the copy a later edit reads byte-exact)",
            imageSrc.contains("receiptFromBytes(")
        )
        val fileRecordIdx = imageSrc.indexOf("fileRecord(")
        val fileRecordRegion = if (fileRecordIdx >= 0) {
            imageSrc.substring(fileRecordIdx, minOf(imageSrc.length, fileRecordIdx + 600))
        } else {
            ""
        }
        check(
            "vc109 F10: source pin — the thread record is built by fileRecord with the MediaStore URI as its publishedTo (the uri rides the call), and the record carries an \"attachId\" naming its working copy",
            fileRecordIdx >= 0 && fileRecordRegion.contains("publishedTo") &&
                imageSrc.contains("\"attachId\""),
            "region=$fileRecordRegion"
        )
        val publishCalls = imageSrc.split("publishPicture(").size - 1 -
            (if (imageSrc.contains("fun publishPicture(")) 1 else 0)
        check(
            "vc109 F10: negative pin — publishPicture is CALLED from exactly one site (the parse-success leg): no code path in NovaImage.kt writes image bytes parseImageResponse did not return, and no placeholder is ever published",
            imageSrc.contains("publishPicture") && publishCalls == 1,
            "publishCalls=$publishCalls"
        )
    }

    // ---------- F11: httpPost seam ----------

    private fun f11HttpPostSeam(brainsSrc: String, imageSrc: String) {
        check(
            "vc109 F11: IMAGE_CALL_TIMEOUT_MS == 120_000 (a generation call gets a generous timeout — Muse Image's recorded latency is ~18.5 s E2E, the chat legs' 30 s would strangle it)",
            NovaImage.IMAGE_CALL_TIMEOUT_MS == 120_000,
            "timeout=${NovaImage.IMAGE_CALL_TIMEOUT_MS}"
        )
        val httpPostIdx = brainsSrc.indexOf("fun httpPost(")
        val httpPostRegion = if (httpPostIdx >= 0) {
            brainsSrc.substring(httpPostIdx, minOf(brainsSrc.length, httpPostIdx + 600))
        } else {
            ""
        }
        check(
            "vc109 F11: source pin — NovaBrains.httpPost is internal (not private, so NovaImage's executor can ride the shared seam) with the 30_000 default in its signature (the chat legs keep their shipped timeout)",
            brainsSrc.contains("internal fun httpPost(") &&
                !brainsSrc.contains("private fun httpPost(") &&
                httpPostRegion.contains("30_000"),
            "region=$httpPostRegion"
        )
        check(
            "vc109 F11: source pin — NovaImage passes IMAGE_CALL_TIMEOUT_MS at its httpPost call (the constant is used, not merely defined: it stands at the definition AND at least one call site)",
            imageSrc.contains("httpPost(") &&
                imageSrc.split("IMAGE_CALL_TIMEOUT_MS").size - 1 >= 2,
            "mentions=${imageSrc.split("IMAGE_CALL_TIMEOUT_MS").size - 1}"
        )
    }

    // ---------- F12: renderer (source pins) ----------

    private fun f12Renderer(mainSrc: String) {
        check(
            "vc109 F12: source pin — messageView's nova attachment block carries the image/ mime branch, rendering the picture through imageAttachmentView instead of the chip",
            mainSrc.contains("att.optString(\"mime\").startsWith(\"image/\")") &&
                mainSrc.contains("imageAttachmentView(att)")
        )
        val viewBody = mainSrc
            .substringAfter("private fun imageAttachmentView")
            .substringBefore("private fun messageView")
        check(
            "vc109 F12: source pin — imageAttachmentView builds the re-open + share intents on the MediaStore URI: ACTION_VIEW, and ACTION_SEND with EXTRA_STREAM (with the read grant)",
            viewBody.isNotEmpty() &&
                viewBody.contains("Intent.ACTION_VIEW") &&
                viewBody.contains("Intent.ACTION_SEND") &&
                viewBody.contains("Intent.EXTRA_STREAM") &&
                viewBody.contains("FLAG_GRANT_READ_URI_PERMISSION"),
            ""
        )
        check(
            "vc109 F12: source pin — NovaFileProvider is NOT referenced by the image branch (it serves only files/exports/ and would mislabel a PNG; the MediaStore URI needs no hop)",
            viewBody.isNotEmpty() && !viewBody.contains("NovaFileProvider")
        )
    }
}
