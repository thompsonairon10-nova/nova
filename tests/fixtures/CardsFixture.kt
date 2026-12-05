package com.nova.agent

import java.io.File
import org.json.JSONArray
import org.json.JSONObject

/**
 * CardsFixture — build 33 leg C §EVERY-CARD (NovaCardRegistry).
 *
 * One registry + one renderer, data-driven on (kind +
 * payload), for all 11 card kinds. Behaviour legs run the
 * pure seams; source-shape legs pin the wiring (the tap
 * road each kind rides, the messageView hook, the motion
 * constants' single home). The secure-entry leg drives a
 * real submit with a sentinel secret, then greps the REAL
 * log files — the store file holds the chat transcript AND
 * the journal/actions rings (NovaStore STORE_DIR /
 * STORE_FILE; NovaJournal writes into the same store) —
 * for the sentinel and finds NOTHING.
 *
 * Usage: CardsFixture <tempdir> <laneRoot> <baseRoot>
 */
object CardsFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean) {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name")
        }
    }

    private fun obj(vararg pairs: Pair<String, Any?>): JSONObject {
        val o = JSONObject()
        for ((k, v) in pairs) {
            when (v) {
                null -> o.put(k, JSONObject.NULL)
                is JSONObject -> o.put(k, v)
                is JSONArray -> o.put(k, v)
                is String -> o.put(k, v)
                is Int -> o.put(k, v)
                is Long -> o.put(k, v)
                is Double -> o.put(k, v)
                is Boolean -> o.put(k, v)
                else -> o.put(k, v.toString())
            }
        }
        return o
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        val root = File(args[1])
        val base = File(args[2])
        val srcDir = File(root, "project/src/com/nova/agent")
        val baseSrc = File(base, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val regSrc = src("NovaCardRegistry.kt")
        val mainSrc = src("NovaMainActivity.kt")
        val chatSrc = src("NovaChat.kt")

        // ---------- the registry: all 11 kinds, nothing else ----------
        val kinds = listOf(
            "decision", "day", "list", "preview", "live",
            "schedule", "secure", "approval", "map", "product",
            "flight-hotel"
        )
        check("reg.eleven-kinds", NovaCardRegistry.KINDS == kinds)
        for (k in kinds) check("reg.known-$k", NovaCardRegistry.isKnown(k))
        check("reg.unknown-rejected", !NovaCardRegistry.isKnown("bogus-kind"))
        check("reg.unknown-empty-rejected", !NovaCardRegistry.isKnown(""))

        // ---------- 1. decision: options + the answer road ----------
        val decPayload = obj(
            "question" to "Tea or coffee?",
            "options" to JSONArray().put("Tea").put(obj("label" to "Coffee", "value" to "coffee"))
        )
        check(
            "decision.options-parsed",
            NovaCardRegistry.decisionOptions(decPayload) == listOf("Tea", "Coffee")
        )
        check(
            "decision.options-empty",
            NovaCardRegistry.decisionOptions(obj()).isEmpty()
        )
        val decisionRider = NovaCardRegistry.decisionRider("Tea or coffee?", listOf("Tea", "Coffee"))
        val decisionPayload = decisionRider?.optJSONObject("payload")
        val decisionRiderOptions = if (decisionPayload == null) emptyList() else NovaCardRegistry.decisionOptions(decisionPayload)
        check(
            "decision.rider-produced-from-real-options",
            decisionRider?.optString("kind") == "decision" &&
                decisionRiderOptions == listOf("Tea", "Coffee")
        )
        check("decision.rider-refuses-one-option", NovaCardRegistry.decisionRider("Pick", listOf("Only one")) == null)
        check(
            "decision.rider-wired-at-message-append",
            chatSrc.contains("NovaCardRegistry.decisionRider(finalText, cardOptions)") &&
                mainSrc.contains("if (!NovaCardRegistry.ownsDecisionRider(m)) addOptionsRow(wrap, m)")
        )
        check(
            "decision.road-with-message",
            NovaCardRegistry.decisionAnswerRoad("msg-1") == "chooseOption"
        )
        check(
            "decision.road-without-message",
            NovaCardRegistry.decisionAnswerRoad("") == "sendUser"
        )
        check(
            "decision.wiring-chooseOption",
            regSrc.contains("NovaChat.chooseOption(messageId, label)")
        )
        check(
            "decision.wiring-sendUser",
            regSrc.contains("NovaChat.sendUser(label)")
        )

        // ---------- 2. day: real sources composed, honestly ----------
        val anchor = NovaCalendar.startOfDay(System.currentTimeMillis())
        val events = JSONArray().put(
            obj("id" to "e1", "title" to "Dentist", "startAt" to anchor + 10 * 3_600_000L)
        )
        val calCard = NovaCalendar.cardPayload("agenda", anchor, events, System.currentTimeMillis())
        check("day.cal-agenda-title", calCard.optString("title").isNotEmpty())
        check("day.cal-agenda-one-event", calCard.optJSONArray("events")?.length() == 1)
        val dayPayload = NovaCardRegistry.dayPayload(
            calCard,
            listOf(obj("text" to "Call mum", "fireAt" to anchor + 12 * 3_600_000L)),
            JSONArray().put(obj("name" to "Nightly backup", "scheduleText" to "every day at 2:00 AM"))
        )
        check(
            "day.sections",
            NovaCardRegistry.daySections(dayPayload) == listOf(
                "Events" to 1, "Reminders" to 1, "Jobs" to 1
            )
        )
        val dayLines = NovaCardRegistry.dayLines(dayPayload)
        check("day.lines-three", dayLines.size == 3)
        check("day.line-event-real", dayLines.any { it.contains("Dentist") })
        check("day.line-reminder-real", dayLines.any { it.contains("Call mum") })
        check("day.line-job-real", dayLines.any { it.contains("Nightly backup") })
        val emptyDay = NovaCardRegistry.dayPayload(null, emptyList(), null)
        check(
            "day.empty-is-empty",
            NovaCardRegistry.daySections(emptyDay).all { it.second == 0 } &&
                NovaCardRegistry.dayLines(emptyDay).isEmpty()
        )

        // ---------- 3. list: rows in payload order ----------
        val listPayload = obj(
            "items" to JSONArray()
                .put(obj("title" to "Alpha", "url" to "https://a.example"))
                .put(obj("title" to "Beta", "url" to "https://b.example"))
        )
        check(
            "list.rows-in-order",
            NovaCardRegistry.listItems(listPayload).map { it.optString("title") } == listOf("Alpha", "Beta")
        )
        check("list.wiring-linksCard", regSrc.contains("NovaCards.linksCard(act, rider)"))

        // ---------- 4. preview: the page rides the payload ----------
        check(
            "preview.html-present",
            NovaCardRegistry.previewHtml(obj("html" to "<p>hi</p>")) == "<p>hi</p>"
        )
        check(
            "preview.html-absent-null",
            NovaCardRegistry.previewHtml(obj()) == null
        )
        check("preview.wiring-htmlCard", regSrc.contains("NovaHtmlCard.htmlCardView(act, msg)"))

        // ---------- 5. live: a REAL setting or read-only ----------
        // The store is initialised below (secure leg) — but the
        // live leg only needs the root, which init provides;
        // run the store init FIRST so savedLive reads real state.
        val storeDir = File(dir, "store-home")
        storeDir.mkdirs()
        NovaStore.initForAccount(storeDir, "cardsfx")
        val storeFile = NovaStore.currentFile()
        check(
            "live.store-file-is-real-path",
            storeFile != null &&
                storeFile.path.endsWith(
                    NovaStore.STORE_DIR + File.separator + "accounts" + File.separator +
                        "cardsfx" + File.separator + NovaStore.STORE_FILE
                )
        )
        check(
            "live.showWorkLive-default-off",
            NovaCardRegistry.liveSettingValue(NovaPhoneHands.LIVE_KEY) == false
        )
        check(
            "live.apply-on",
            NovaCardRegistry.liveApply(NovaPhoneHands.LIVE_KEY, true) &&
                NovaPhoneHands.savedLive()
        )
        check(
            "live.apply-off",
            NovaCardRegistry.liveApply(NovaPhoneHands.LIVE_KEY, false) &&
                !NovaPhoneHands.savedLive()
        )
        check(
            "live.unknown-setting-null",
            NovaCardRegistry.liveSettingValue("no-such-setting") == null
        )
        check(
            "live.unknown-setting-no-write",
            !NovaCardRegistry.liveApply("no-such-setting", true)
        )
        check("live.wiring-switchRow", regSrc.contains("NovaScreens.switchRow(act, card, label, sub, current)"))
        check("live.wiring-rerender", regSrc.contains("NovaChat.onTranscriptChanged?.invoke()"))

        // ---------- 6. schedule: the LIVE record, or its snapshot ----------
        // Seed one open reminder + one cron job in the store.
        val rems = NovaStore.store().optJSONArray("reminders") ?: JSONArray().also {
            NovaStore.store().put("reminders", it)
        }
        rems.put(
            obj(
                "id" to "rem-1", "text" to "Call mum", "type" to "reminder",
                "status" to "scheduled", "fireAt" to anchor + 18 * 3_600_000L
            )
        )
        val jobs = NovaCron.jobs()
        jobs.put(obj("id" to "job-1", "name" to "Nightly backup", "scheduleText" to "every day at 2:00 AM"))
        NovaStore.saveNow()
        val schedRem = NovaCardRegistry.scheduleRecord(obj("reminderId" to "rem-1"))
        check("schedule.reminder-live-found", schedRem != null && schedRem.optString("text") == "Call mum")
        val schedRemLines = NovaCardRegistry.scheduleLines(obj("reminderId" to "rem-1"), schedRem)
        check("schedule.reminder-lines-name-time", schedRemLines.any { it.contains("Call mum") } && schedRemLines.size >= 2)
        val schedJob = NovaCardRegistry.scheduleRecord(obj("jobId" to "job-1"))
        check("schedule.job-live-found", schedJob != null && schedJob.optString("name") == "Nightly backup")
        check(
            "schedule.gone-record-null",
            NovaCardRegistry.scheduleRecord(obj("reminderId" to "rem-gone", "jobId" to "job-gone")) == null
        )
        val goneLines = NovaCardRegistry.scheduleLines(
            obj("name" to "Call mum", "scheduleText" to "tonight at 6:00 PM"),
            null
        )
        check(
            "schedule.gone-snapshot-says-so",
            goneLines.any { it.contains("live record is gone") }
        )
        check("schedule.wiring-openReminders", regSrc.contains("NovaChat.openReminders()"))
        check("schedule.wiring-jobById", regSrc.contains("NovaCron.jobById(jobId)"))

        // ---------- 7. secure: sentinel NEVER lands in any log ----------
        // The real log files: the store file holds the chat
        // transcript AND the journal/actions rings — one file,
        // located from NovaStore's own constants above.
        val sentinel = "CARDSFX-SENTINEL-9f27c1-SECRET-VALUE"
        val secure = NovaCardRegistry.submitSecure("agentmail", sentinel)
        check("secure.slot-known", secure.slot == "agentmail")
        check("secure.masked-tail-only", secure.maskedTail == "••••ALUE")
        check("secure.result-carries-no-secret", !secure.toString().contains(sentinel))
        // The fail-closed read: no bridge runs in a fixture, so
        // the vault refuses rather than storing plaintext.
        check("secure.no-bridge-fails-closed", !secure.saved)
        // A journal line + a chat-visible note name the SLOT
        // only — the shape the renderer surfaces — and still
        // the sentinel must not appear anywhere on disk.
        NovaJournal.write("cards", "secure-submit", "secure entry submitted for agentmail (••••ALUE)")
        NovaJournal.logAction("Secure entry submitted for agentmail", "done")
        NovaStore.saveNow()
        val storeText = if (storeFile != null && storeFile.isFile) storeFile.readText() else ""
        check("secure.store-file-nonempty", storeText.isNotEmpty())
        check("secure.sentinel-absent-store-file", !storeText.contains(sentinel))
        check("secure.sentinel-absent-store-json", !NovaStore.store().toString().contains(sentinel))
        check("secure.sentinel-absent-journal", !NovaJournal.entries().toString().contains(sentinel))
        check("secure.sentinel-absent-actions", !NovaJournal.actions().toString().contains(sentinel))
        val unknownSlot = NovaCardRegistry.submitSecure("no-such-slot", sentinel)
        check("secure.unknown-slot-refuses", !unknownSlot.saved)
        check("secure.unknown-slot-no-secret", !unknownSlot.toString().contains(sentinel))
        check(
            "secure.empty-value-saves-nothing",
            !NovaCardRegistry.submitSecure("agentmail", "   ").saved
        )
        check("secure.wiring-storeKey", regSrc.contains("NovaVault.storeKey(slot, v)"))
        check("secure.wiring-masked-field", regSrc.contains("TYPE_TEXT_VARIATION_PASSWORD"))
        check("secure.wiring-live-tab-first", regSrc.contains("NovaChatDoors.secureTab()"))
        check("secure.wiring-secureTabCard", regSrc.contains("NovaCards.secureTabCard(act, tab)"))

        // ---------- 8. approval: the pending ask, or read-only ----------
        // No ask is pending in a fixture: the lookup seam must
        // read the live pending list (empty here) and the card
        // therefore renders the already-answered form.
        check(
            "approval.no-pending-ask",
            NovaGate.pending.none { it.id == "ask-gone" }
        )
        check("approval.wiring-pending-lookup", regSrc.contains("NovaGate.pending.firstOrNull { it.id == askId }"))
        check("approval.wiring-askCard", regSrc.contains("NovaCards.askCard(act, ask)"))

        // ---------- 9. map: geo: road, no tiles, no invented place ----------
        val uri = NovaCardRegistry.mapUri("Dentist office", 40.7128, -74.0060)
        check("map.uri-geo-scheme", uri.startsWith("geo:40.7128,-74.006"))
        check("map.uri-carries-coords", uri.contains("40.7128") && uri.contains("-74.006"))
        check(
            "map.action-with-coords",
            NovaCardRegistry.mapPlaceHasAction(obj("name" to "X", "lat" to 1.0, "lng" to 2.0))
        )
        check(
            "map.action-with-url",
            NovaCardRegistry.mapPlaceHasAction(obj("name" to "X", "url" to "https://maps.example/x"))
        )
        check(
            "map.no-action-without-destination",
            !NovaCardRegistry.mapPlaceHasAction(obj("name" to "X"))
        )
        check("map.wiring-geo-intent", regSrc.contains("mapUri(name, p.optDouble(\"lat\", 0.0), p.optDouble(\"lng\", 0.0))"))
        check("map.honest-no-tiles-note", regSrc.contains("draws no map of its own"))

        // ---------- 10. product: price/store only where returned ----------
        check(
            "product.price-and-store",
            NovaCardRegistry.productLines(obj("price" to "$12.99", "store" to "Shop")) == listOf("$12.99 · Shop")
        )
        check(
            "product.price-only",
            NovaCardRegistry.productLines(obj("price" to "$12.99")) == listOf("$12.99")
        )
        check(
            "product.neither-is-empty",
            NovaCardRegistry.productLines(obj("title" to "Widget")).isEmpty()
        )
        check("product.wiring-host", regSrc.contains("NovaWeb.hostOf(url)"))

        // ---------- 11. flight-hotel: real URL or display-only ----------
        val flight = obj(
            "kind" to "flight", "title" to "JFK → LAX",
            "detail" to "Fri, Dec 12 · nonstop", "price" to "$189",
            "store" to "Airline", "url" to "https://air.example/book"
        )
        check("flight.action-with-url", NovaCardRegistry.tripHasAction(flight))
        check(
            "flight.lines-carry-detail",
            NovaCardRegistry.tripLines(flight).any { it.contains("nonstop") } &&
                NovaCardRegistry.tripLines(flight).any { it.contains("$189") }
        )
        check(
            "flight.no-action-without-url",
            !NovaCardRegistry.tripHasAction(obj("kind" to "hotel", "title" to "Hotel"))
        )
        check("flight.honest-no-engine-note", regSrc.contains("no flight/hotel"))

        // ---------- motion: ONE home for every card-motion constant ----------
        check("motion.enter-300ms", NovaCardMotion.ENTER_DURATION_MS == 300L)
        check("motion.enter-from-96", NovaCardMotion.ENTER_SCALE_FROM == 0.96f)
        check("motion.glide-220ms", NovaCardMotion.GLIDE_DURATION_MS == 220L)
        check("motion.fade-180ms", NovaCardMotion.FADE_DURATION_MS == 180L)
        check("motion.spring-used", regSrc.contains("OvershootInterpolator()"))
        check(
            "motion.skin-and-entrance-applied-in-render",
            regSrc.contains("NovaCardMotion.applySkin(act, kind, view)") &&
                regSrc.contains("applyEntrance(root)")
        )

        // ---------- the renderer hook in messageView ----------
        check(
            "hook.rider-in-stamp",
            mainSrc.contains("\"card\"")
        )
        check(
            "hook.render-called",
            mainSrc.contains("NovaCardRegistry.render(this, noteUni.optString(\"kind\", \"\")") &&
                mainSrc.contains("NovaCardRegistry.render(this, herUni.optString(\"kind\", \"\")")
        )
        check(
            "hook.null-is-no-card",
            mainSrc.contains("if (cv != null) wrap.addView(cv)")
        )
        check(
            "hook.only-two-call-sites",
            mainSrc.split("NovaCardRegistry.render").size - 1 == 2
        )

        // ---------- fence: the card homes this leg did not touch ----------
        val cardsHere = File(srcDir, "NovaCards.kt")
        val cardsBase = File(baseSrc, "NovaCards.kt")
        check(
            "fence.novaCards-untouched",
            cardsHere.isFile && cardsBase.isFile &&
                cardsHere.readBytes().contentEquals(cardsBase.readBytes())
        )
        val gateHere = File(srcDir, "NovaGate.kt")
        val gateBase = File(baseSrc, "NovaGate.kt")
        check(
            "fence.novaGate-untouched",
            gateHere.isFile && gateBase.isFile &&
                gateHere.readBytes().contentEquals(gateBase.readBytes())
        )
        val loginHere = File(srcDir, "NovaLogin.kt")
        val loginBase = File(baseSrc, "NovaLogin.kt")
        check(
            "fence.novaLogin-untouched",
            loginHere.isFile && loginBase.isFile &&
                loginHere.readBytes().contentEquals(loginBase.readBytes())
        )

        println("CardsFixture: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}
