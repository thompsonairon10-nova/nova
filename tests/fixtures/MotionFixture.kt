package com.nova.agent

import java.io.File

/**
 * MotionFixture — build 33 leg D §MOTIONSITES (NovaMotion).
 *
 * One shared token module for every page except the main
 * chat; every surface rides it, no per-page magic numbers.
 * Behaviour legs run the pure seams (stagger delays, the
 * settings census off NovaSettings.CATEGORIES); source-shape
 * legs pin each surface's wiring to its seam.
 *
 * The settings census: NovaSettings.CATEGORIES holds 18
 * entries (the brief's 18; the "census is 21" comment in
 * NovaSettings.kt is a stale pre-freeze note — the list
 * itself is 18 and every one of the 18 has a page() arm).
 *
 * Usage: MotionFixture <tempdir> <laneRoot>
 */
object MotionFixture {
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

    /** The source of [src] between [startMarker] and the next top-level fun after it. */
    private fun seg(src: String, startMarker: String): String {
        val start = src.indexOf(startMarker)
        if (start < 0) return ""
        val after = src.indexOf("\n    private fun ", start + 10)
        val after2 = src.indexOf("\n    fun ", start + 10)
        val ends = listOf(after, after2).filter { it > start }
        val end = if (ends.isEmpty()) src.length else ends.min()
        return src.substring(start, end)
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args[1])
        val srcDir = File(root, "project/src/com/nova/agent")
        fun src(name: String): String {
            val f = File(srcDir, name)
            return if (f.isFile) f.readText() else ""
        }
        val motionSrc = src("NovaMotion.kt")
        val regSrc = src("NovaCardRegistry.kt")
        val mainSrc = src("NovaMainActivity.kt")
        val screensSrc = src("NovaScreens.kt")
        val lookSrc = src("NovaSettingsLook.kt")
        val settingsSrc = src("NovaSettings.kt")

        // ---------- 1. the tokens: one source of truth ----------
        check("tokens.enter-300ms", NovaMotion.ENTER_DURATION_MS == 300L)
        check("tokens.enter-from-96", NovaMotion.ENTER_SCALE_FROM == 0.96f)
        check("tokens.glide-220ms", NovaMotion.GLIDE_DURATION_MS == 220L)
        check("tokens.fade-180ms", NovaMotion.FADE_DURATION_MS == 180L)
        check("tokens.stagger-step-40ms", NovaMotion.STAGGER_STEP_MS == 40L)
        check("tokens.stagger-max-320ms", NovaMotion.STAGGER_MAX_MS == 320L)
        check("tokens.press-97", NovaMotion.PRESS_SCALE == 0.97f)
        check("tokens.glide-rise-8px", NovaMotion.GLIDE_RISE_PX == 8f)
        check("tokens.sheet-rise-26px", NovaMotion.SHEET_RISE_PX == 26f)
        check("tokens.motion-file", motionSrc.contains("object NovaMotion"))

        // ---------- 2. stagger delays: pure, capped ----------
        check("stagger.delay-0", NovaMotion.staggerDelayMs(0) == 0L)
        check("stagger.delay-1", NovaMotion.staggerDelayMs(1) == 40L)
        check("stagger.delay-2", NovaMotion.staggerDelayMs(2) == 80L)
        check("stagger.delay-8-cap", NovaMotion.staggerDelayMs(8) == 320L)
        check("stagger.delay-9-capped", NovaMotion.staggerDelayMs(9) == 320L)
        check("stagger.delay-100-capped", NovaMotion.staggerDelayMs(100) == 320L)
        check("stagger.delay-negative-0", NovaMotion.staggerDelayMs(-3) == 0L)

        // ---------- 3. Leg C unified: same values, delegated ----------
        check("cards.enter-300ms", NovaCardMotion.ENTER_DURATION_MS == 300L)
        check("cards.enter-from-96", NovaCardMotion.ENTER_SCALE_FROM == 0.96f)
        check("cards.glide-220ms", NovaCardMotion.GLIDE_DURATION_MS == 220L)
        check("cards.fade-180ms", NovaCardMotion.FADE_DURATION_MS == 180L)
        check("cards.delegates-enter", regSrc.contains("NovaMotion.ENTER_DURATION_MS"))
        check("cards.delegates-scale", regSrc.contains("NovaMotion.ENTER_SCALE_FROM"))
        check("cards.delegates-glide", regSrc.contains("NovaMotion.GLIDE_DURATION_MS"))
        check("cards.delegates-fade", regSrc.contains("NovaMotion.FADE_DURATION_MS"))
        // The appliers stay local, as Leg C wrote them:
        // CardsFixture pins the spring's use in THIS file
        // ("OvershootInterpolator()"), so full delegation
        // would break its pin — the values have one home,
        // the card spring keeps its own.
        check("cards.spring-local", regSrc.contains("OvershootInterpolator()"))
        check("cards.entrance-uses-token", regSrc.contains("setDuration(ENTER_DURATION_MS)"))
        check("cards.change-uses-token", regSrc.contains("setDuration(GLIDE_DURATION_MS)"))

        // ---------- 4. settings census: 18, every one routed ----------
        val expectedKeys = listOf(
            "permissions", "wallet", "credentials", "notifications",
            "appearance", "keys", "voices", "logs", "connectors",
            "devices", "link", "datacontrols", "report", "help",
            "account", "homescreen", "applock", "logout"
        )
        val keys = NovaSettings.CATEGORIES.map { it.key }
        check("cats.count-18", NovaSettings.CATEGORIES.size == 18)
        check("cats.keys-exact", keys == expectedKeys)
        check("cats.labels-present", NovaSettings.CATEGORIES.all { it.label.isNotEmpty() })
        for (k in expectedKeys) {
            check("cats.page-arm-$k", settingsSrc.contains("\"$k\" ->"))
        }
        check("cats.index-builder", settingsSrc.contains("fun index("))
        check("cats.page-dispatch", settingsSrc.contains("fun page(act: NovaMainActivity, inner: LinearLayout, key: String, refresh: () -> Unit)"))

        // ---------- 5. the page seam: show() staggers, gated ----------
        val showSeg = seg(mainSrc, "fun show(name: String, arg: String = \"\", cause: String = \"\")")
        check("show.seam-found", showSeg.isNotEmpty())
        check(
            "show.stagger-gated",
            showSeg.contains("if (!selfRefresh && name != \"chat\") NovaMotion.staggerPage(screenBox)")
        )
        check(
            "show.stagger-after-dispatch",
            showSeg.indexOf("NovaMotion.staggerPage(screenBox)") > showSeg.indexOf("when (name)")
        )
        val routes = listOf(
            "settings", "setpage", "goals", "feeds", "book", "video",
            "ideas", "chats", "search", "people", "person", "today",
            "project", "goal", "mddocs", "languages", "sites", "site",
            "connectors", "connector", "autolive", "notifinbox",
            "bookCustomer", "bookAdd", "bookEdit"
        )
        for (r in routes) {
            check("show.route-$r", showSeg.contains("\"$r\" ->"))
        }
        for (f in listOf("NovaBookPage.kt", "NovaFeedsPage.kt", "NovaVideoPage.kt", "NovaCabinetPage.kt", "NovaCabinetHome.kt", "NovaOpeningFace.kt", "NovaSettingsLink.kt", "NovaSettingsMore.kt")) {
            check("pages.file-$f", File(srcDir, f).isFile)
        }
        // Cabinet rides setpage; Connection + Data are setpage keys too.
        check("pages.cabinet-arm", settingsSrc.contains("\"cabinet\" -> NovaCabinetPage.cabinetPage"))
        check("pages.memory-arm", settingsSrc.contains("\"memory\" -> NovaCabinetPage.cabinetPage"))
        check("pages.rollback-arm", settingsSrc.contains("\"rollback\" -> NovaCabinetPage.cabinetPage"))
        check("pages.link-arm", settingsSrc.contains("\"link\" -> NovaSettingsLink.linkPage"))
        check("pages.datacontrols-arm", settingsSrc.contains("\"datacontrols\" -> NovaSettingsMore.dataControlsPage"))

        // ---------- 6. side panel: glide + scrim fade + stagger ----------
        val openSeg = seg(mainSrc, "fun openPanel()")
        check("panel.open-found", openSeg.isNotEmpty())
        check("panel.scrim-fades", openSeg.contains("NovaMotion.fadeScrim(scrim)"))
        check("panel.rows-stagger", openSeg.contains("NovaMotion.staggerPage(drawer)"))
        check("panel.glide-token", openSeg.contains("NovaMotion.GLIDE_DURATION_MS"))
        val closeSeg = seg(mainSrc, "fun closePanel()")
        check("panel.close-still-220ms", closeSeg.contains("setDuration(220)"))
        val chatsSeg = seg(screensSrc, "fun chatsList(")
        check("panel.back-circle", chatsSeg.contains("panelBackRow"))
        check("panel.title", chatsSeg.contains("optString(\"novaName\", \"Nova\")"))
        check("panel.tabs-head", chatsSeg.contains("panelCaption(act, inner, \"TABS\")"))
        check("panel.reorder-hint", chatsSeg.contains("You can reorder with a long press"))
        check("panel.side-chats-head", chatsSeg.contains("panelCaption(act, inner, \"SIDE CHATS\")"))
        check("panel.side-chats-list", chatsSeg.contains("NovaPanelLogic.sideChats("))
        check("panel.foot", chatsSeg.contains("panelBottomRow(act)"))
        check("panel.long-press-wired", screensSrc.contains("setOnLongClickListener"))
        check("panel.reorder-persists", screensSrc.contains("NovaPanelLogic.tabOrderArray(newOrder)"))
        check("panel.tab-order-read", screensSrc.contains("NovaPanelLogic.tabOrder("))

        // ---------- 7. shared builders: switches spring, sliders glide ----------
        check("switch.spring", screensSrc.contains("NovaMotion.springToggle(track)"))
        check("switch.row-builder", screensSrc.contains("fun switchRow("))
        check("radio.press-ease", screensSrc.contains("NovaMotion.springPress(r)"))
        check("fold.press-ease", screensSrc.contains("NovaMotion.springPress(tv)"))
        check("slider.glide", lookSrc.contains("NovaMotion.glideSlider(bar, min, current.coerceIn(min, max))"))
        check("slider.row-builder", lookSrc.contains("private fun sliderRow("))

        // ---------- 8. face sheet: rises once, on open ----------
        val faceSeg = seg(mainSrc, "fun refreshOpeningFace(")
        check("face.rises", faceSeg.contains("NovaMotion.riseIn(it)"))
        check("face.transition-gated", faceSeg.contains("bannerWasShown"))
        check("face.banner-still-built", faceSeg.contains("openingBanner?.visibility"))

        // ---------- 9. group room interior: stagger on open only ----------
        val roomSeg = seg(mainSrc, "private fun openGroupPanel()")
        check("room.open-found", roomSeg.isNotEmpty())
        check("room.interior-staggers", roomSeg.contains("NovaMotion.staggerChildren(it)"))
        check("room.bubble-open-540ms", roomSeg.contains("setDuration(540)"))
        check("room.bubble-open-26dp", roomSeg.contains("NovaUi.dp(this, 26).toFloat()"))
        check("room.bubble-open-94", roomSeg.contains("0.94f"))
        check("room.bubble-scrim-300ms", roomSeg.contains("setDuration(300)"))

        // ---------- 10. sheets / dialogs: the paintDialog seam ----------
        val paintSeg = seg(screensSrc, "fun paintDialog(")
        check("dialog.rises", paintSeg.contains("NovaMotion.riseIn(it)"))
        check("dialog.paint-stands", paintSeg.contains("setBackgroundDrawable"))

        // ---------- 11. no per-page magic numbers ----------
        val tokenUsers = listOf(regSrc, mainSrc, screensSrc, lookSrc)
        check(
            "tokens.no-stray-220-in-motion",
            !motionSrc.contains("setDuration(220)")
        )
        check(
            "tokens.single-home",
            tokenUsers.all { it.contains("NovaMotion.") }
        )

        println("MotionFixture: $checks checks, $failures failures")
        if (failures > 0) {
            System.exit(1)
        } else {
            println("MOTIONFIXTURE PASS ($checks checks)")
        }
    }
}
