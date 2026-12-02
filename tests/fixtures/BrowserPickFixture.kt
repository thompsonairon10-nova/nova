package com.nova.agent

import java.io.File
import org.json.JSONObject

/**
 * BrowserPickFixture — the FIREFOX lane acceptance legs
 * (2026-11-27) against the shipped seams: NovaBrowserJob's
 * browser pick (profile -> browser), the foreground gate,
 * the hands-off and missing-browser lines,
 * NovaBrowserJobTool's two tool schemas, and
 * AppNameResolver's known-apps table.
 *
 * The owner's word (2026-11-27): Firefox sits alongside
 * Chrome, and she uses the one he names — never a silent
 * swap. Unnamed stays Chrome, byte-for-byte the old
 * behaviour; naming Firefox follows everywhere the pick
 * reaches (lease, gate, lines, schema, name resolution).
 *
 *   B1  unnamed is Chrome, byte-for-byte the old behaviour.
 *   B2  Firefox named follows everywhere (profile, package,
 *       lease key); legacy profiles unchanged.
 *   B3  the foreground gate follows the named browser.
 *   B4  hands-off lines name the named browser.
 *   B5  missing-browser lines name the missing browser,
 *       state she never swaps, and offer the other one.
 *   B6  tool schema: both builders name both browsers;
 *       parameter names stay exactly task, target, profile.
 *   B7  name resolution: "firefox" resolves to Firefox;
 *       "chrome" / "browser" still resolve to Chrome only.
 *   B8  no-silent-swap sweep: the foreground gate allows
 *       exactly the named browser, Nova herself, or no
 *       foreground — for every browser, every foreground.
 */
object BrowserPickFixture {

    private var checks = 0
    private var failures = 0

    private fun check(name: String, ok: Boolean, detail: String = "") {
        checks++
        if (ok) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name${if (detail.isNotEmpty()) ": $detail" else ""}")
        }
    }

    @JvmStatic
    fun main(args: Array<String>) {
        val tmpDir = if (args.isNotEmpty()) File(args[0]) else File("/tmp")
        tmpDir.mkdirs()

        legB1()
        legB2()
        legB3()
        legB4()
        legB5()
        legB6()
        legB7()
        legB8()

        println("BROWSERPICK: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }

    // ---------- B1: unnamed is Chrome ----------

    private fun legB1() {
        val picked = NovaBrowserJob.browserForProfile(NovaBrowserJob.DEFAULT_PROFILE)
        check("B1: the unnamed (default) profile picks Chrome", picked == NovaBrowserJob.CHROME_BROWSER, picked.toString())
        check("B1: the Chrome browser's profile is chrome:default", picked.profile == "chrome:default", picked.profile)
        check(
            "B1: the default profile constant is chrome:default",
            NovaBrowserJob.DEFAULT_PROFILE == "chrome:default", NovaBrowserJob.DEFAULT_PROFILE
        )
        check(
            "B1: the Chrome browser's package is com.android.chrome",
            picked.packageName == "com.android.chrome", picked.packageName
        )
        check(
            "B1: the Chrome package constant is com.android.chrome",
            NovaBrowserJob.CHROME_PACKAGE == "com.android.chrome", NovaBrowserJob.CHROME_PACKAGE
        )
        check("B1: the Chrome browser's display name is Chrome", picked.displayName == "Chrome", picked.displayName)
        check(
            "B1: the default lease key is byte-for-byte the old browser_session:chrome:default",
            NovaBrowserJob.leaseKeyFor(NovaBrowserJob.DEFAULT_PROFILE) == "browser_session:chrome:default",
            NovaBrowserJob.leaseKeyFor(NovaBrowserJob.DEFAULT_PROFILE)
        )
    }

    // ---------- B2: Firefox named follows everywhere ----------

    private fun legB2() {
        val picked = NovaBrowserJob.browserForProfile("firefox:default")
        check("B2: firefox:default picks the Firefox browser", picked == NovaBrowserJob.FIREFOX_BROWSER, picked.toString())
        check(
            "B2: the Firefox profile constant is firefox:default",
            NovaBrowserJob.FIREFOX_PROFILE == "firefox:default", NovaBrowserJob.FIREFOX_PROFILE
        )
        check("B2: the Firefox browser's profile is firefox:default", picked.profile == "firefox:default", picked.profile)
        check(
            "B2: the Firefox browser's package is org.mozilla.firefox",
            picked.packageName == "org.mozilla.firefox", picked.packageName
        )
        check(
            "B2: the Firefox package constant is org.mozilla.firefox",
            NovaBrowserJob.FIREFOX_PACKAGE == "org.mozilla.firefox", NovaBrowserJob.FIREFOX_PACKAGE
        )
        check("B2: the Firefox browser's display name is Firefox", picked.displayName == "Firefox", picked.displayName)
        check(
            "B2: the Firefox lease key follows the named profile",
            NovaBrowserJob.leaseKeyFor("firefox:default") == "browser_session:firefox:default",
            NovaBrowserJob.leaseKeyFor("firefox:default")
        )
        check(
            "B2: any firefox:* profile drives Firefox (the word before the colon decides)",
            NovaBrowserJob.browserForProfile("firefox:work").packageName == NovaBrowserJob.FIREFOX_PACKAGE,
            NovaBrowserJob.browserForProfile("firefox:work").toString()
        )
        check(
            "B2: legacy chrome:* profiles are unchanged",
            NovaBrowserJob.browserForProfile("chrome:work").packageName == NovaBrowserJob.CHROME_PACKAGE,
            NovaBrowserJob.browserForProfile("chrome:work").toString()
        )
        check(
            "B2: an unrecognised profile word falls back to Chrome, never to Firefox",
            NovaBrowserJob.browserForProfile("opera:default") == NovaBrowserJob.CHROME_BROWSER,
            NovaBrowserJob.browserForProfile("opera:default").toString()
        )
        check(
            "B2: BROWSERS carries exactly Chrome then Firefox",
            NovaBrowserJob.BROWSERS == listOf(NovaBrowserJob.CHROME_BROWSER, NovaBrowserJob.FIREFOX_BROWSER),
            NovaBrowserJob.BROWSERS.toString()
        )
    }

    // ---------- B3: the foreground gate follows the named browser ----------

    private fun legB3() {
        check(
            "B3: Firefox in front is allowed for a Firefox job",
            NovaBrowserJob.foregroundBlock("org.mozilla.firefox", NovaBrowserJob.FIREFOX_BROWSER) == null
        )
        check(
            "B3: Chrome in front is allowed for a Chrome job",
            NovaBrowserJob.foregroundBlock("com.android.chrome", NovaBrowserJob.CHROME_BROWSER) == null
        )
        check(
            "B3: Nova herself in front is allowed for a Firefox job",
            NovaBrowserJob.foregroundBlock("com.nova.agent", NovaBrowserJob.FIREFOX_BROWSER) == null
        )
        check(
            "B3: no foreground read is allowed for a Firefox job",
            NovaBrowserJob.foregroundBlock(null, NovaBrowserJob.FIREFOX_BROWSER) == null
        )
        val chromeInFrontOfFirefox = NovaBrowserJob.foregroundBlock("com.android.chrome", NovaBrowserJob.FIREFOX_BROWSER)
        check(
            "B3: Chrome in front BLOCKS a Firefox job, naming Firefox and the app in front",
            chromeInFrontOfFirefox != null &&
                chromeInFrontOfFirefox.contains("not Firefox") &&
                chromeInFrontOfFirefox.contains("com.android.chrome"),
            chromeInFrontOfFirefox ?: "null"
        )
        val firefoxInFrontOfChrome = NovaBrowserJob.foregroundBlock("org.mozilla.firefox", NovaBrowserJob.CHROME_BROWSER)
        check(
            "B3: Firefox in front BLOCKS a Chrome job, naming Chrome and the app in front",
            firefoxInFrontOfChrome != null &&
                firefoxInFrontOfChrome.contains("not Chrome") &&
                firefoxInFrontOfChrome.contains("org.mozilla.firefox"),
            firefoxInFrontOfChrome ?: "null"
        )
        check(
            "B3: the Chrome blocked line is byte-for-byte the old line",
            NovaBrowserJob.foregroundBlock("com.example.other", NovaBrowserJob.CHROME_BROWSER) ==
                "BLOCKED: the app in front is com.example.other, not Chrome — a browser job drives his real Chrome in the open. Bring Chrome forward (signed in, on the starting page) and ask me again. Nothing was touched.",
            NovaBrowserJob.foregroundBlock("com.example.other", NovaBrowserJob.CHROME_BROWSER) ?: "null"
        )
    }

    // ---------- B4: hands-off lines ----------

    private fun legB4() {
        check(
            "B4: the Chrome hands-off line is byte-for-byte the old line",
            NovaBrowserJob.handsOffLine(NovaBrowserJob.CHROME_BROWSER) ==
                "BLOCKED: my hands are off — the accessibility switch is not on, so I can't drive Chrome. Turn Nova on under Settings > Accessibility, then ask me again. Nothing was touched.",
            NovaBrowserJob.handsOffLine(NovaBrowserJob.CHROME_BROWSER)
        )
        check(
            "B4: the Firefox hands-off line names Firefox in the same form",
            NovaBrowserJob.handsOffLine(NovaBrowserJob.FIREFOX_BROWSER) ==
                "BLOCKED: my hands are off — the accessibility switch is not on, so I can't drive Firefox. Turn Nova on under Settings > Accessibility, then ask me again. Nothing was touched.",
            NovaBrowserJob.handsOffLine(NovaBrowserJob.FIREFOX_BROWSER)
        )
    }

    // ---------- B5: missing-browser lines ----------

    private fun legB5() {
        val firefoxMissing = NovaBrowserJob.missingBrowserLine(NovaBrowserJob.FIREFOX_BROWSER)
        check(
            "B5: the Firefox missing line says Firefox is not installed on this phone",
            firefoxMissing.contains("Firefox is not installed on this phone"), firefoxMissing
        )
        check(
            "B5: the Firefox missing line states she never swaps",
            firefoxMissing.contains("never swap"), firefoxMissing
        )
        check(
            "B5: the Firefox missing line ends with Nothing was touched.",
            firefoxMissing.endsWith("Nothing was touched."), firefoxMissing
        )
        check(
            "B5: the Firefox missing line names Chrome as the alternative",
            firefoxMissing.contains("Chrome"), firefoxMissing
        )
        val chromeMissing = NovaBrowserJob.missingBrowserLine(NovaBrowserJob.CHROME_BROWSER)
        check(
            "B5: the Chrome missing line names Chrome",
            chromeMissing.contains("Chrome"), chromeMissing
        )
        check(
            "B5: the Chrome missing line offers Firefox as the alternative",
            chromeMissing.contains("Firefox"), chromeMissing
        )
    }

    // ---------- B6: tool schema ----------

    private fun propertyKeysInOrder(properties: JSONObject): List<String> {
        val names = properties.names() ?: return emptyList()
        val out = ArrayList<String>(names.length())
        for (i in 0 until names.length()) out.add(names.getString(i))
        return out
    }

    private fun checkToolSchema(label: String, description: String, properties: JSONObject) {
        check(
            "B6: $label description names both browsers (his real Chrome or his real Firefox)",
            description.contains("his real Chrome or his real Firefox"), description
        )
        val profileDescription = properties.getJSONObject("profile").optString("description", "")
        check(
            "B6: $label profile description names both chrome:default and firefox:default",
            profileDescription.contains("chrome:default") && profileDescription.contains("firefox:default"),
            profileDescription
        )
        check(
            "B6: $label parameter names stay exactly {task, target, profile} (declaration order is Vc139's pin; the org.json runtime map does not promise it)",
            propertyKeysInOrder(properties).size == 3 &&
                propertyKeysInOrder(properties).toSet() == setOf("task", "target", "profile"),
            propertyKeysInOrder(properties).toString()
        )
    }

    private fun legB6() {
        val oa = NovaBrowserJobTool.oaBrowserJobTool()
        val oaFunction = oa.getJSONObject("function")
        checkToolSchema(
            "oaBrowserJobTool",
            oaFunction.optString("description", ""),
            oaFunction.getJSONObject("parameters").getJSONObject("properties")
        )
        val g = NovaBrowserJobTool.gBrowserJobTool()
        checkToolSchema(
            "gBrowserJobTool",
            g.optString("description", ""),
            g.getJSONObject("parameters").getJSONObject("properties")
        )
    }

    // ---------- B7: name resolution ----------

    private fun legB7() {
        val known = AppNameResolver.knownApps()
        check(
            "B7: \"firefox\" resolves to exactly org.mozilla.firefox",
            known["firefox"]?.contentEquals(arrayOf("org.mozilla.firefox")) == true,
            known["firefox"]?.contentToString() ?: "missing"
        )
        check(
            "B7: \"chrome\" still resolves to exactly com.android.chrome",
            known["chrome"]?.contentEquals(arrayOf("com.android.chrome")) == true,
            known["chrome"]?.contentToString() ?: "missing"
        )
        check(
            "B7: \"browser\" still resolves to exactly com.android.chrome",
            known["browser"]?.contentEquals(arrayOf("com.android.chrome")) == true,
            known["browser"]?.contentToString() ?: "missing"
        )
    }

    // ---------- B8: no-silent-swap sweep ----------

    private fun legB8() {
        val foregrounds: List<String?> = listOf(
            "com.android.chrome", "org.mozilla.firefox", "com.nova.agent", "com.example.other", null
        )
        for (browser in NovaBrowserJob.BROWSERS) {
            for (foreground in foregrounds) {
                val allowed = foreground == null || foreground == browser.packageName || foreground == "com.nova.agent"
                val block = NovaBrowserJob.foregroundBlock(foreground, browser)
                check(
                    "B8: ${browser.displayName} job, foreground=${foreground ?: "null"} — ${if (allowed) "allowed" else "blocked, no swap"}",
                    (block == null) == allowed,
                    block ?: "null"
                )
            }
        }
    }
}
