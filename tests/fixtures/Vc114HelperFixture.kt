package com.nova.agent

import java.io.File

/**
 * Vc114HelperFixture — host proof for vc114 / v15.5.22,
 * "the helper handles it" (design INSPECTION-AND-DESIGN §8.5;
 * contract: REVERIFY-VC114 rulings R1–R11).
 *
 * Pins, against the REVERIFY contract:
 *  1. The widened helper API census: transaction codes
 *     PING=1, TOGGLE=2, STATE=3, EXIT=5, GRANT_PERM=6 …
 *     DEVICEIDLE_ADD=15 with their exact names; GRANT_WSS
 *     retired entire (no field, no client method); no
 *     EXEC-shaped field anywhere (the enumerated API is the
 *     guardrail — design §7.1).
 *  2. The three tables + packages of R2, enumerated exactly:
 *     PERMISSIONS (28, manifest order), PERMISSION_OPS (28,
 *     parallel), OPS (8, the §2.2 family minus the charter
 *     walls), SETTINGS (adb_wifi_enabled writable,
 *     location_mode read-only), PACKAGES == her own + the
 *     sibling; every PERMISSIONS row declared in the shipped
 *     AndroidManifest.xml; the four index doors round-trip
 *     and answer -1 for strangers.
 *  3. NovaPermState.deriveState: the five named witness
 *     states of design §5.3.1 from staged tuples — including
 *     W2 (granted + op-ignored) and the probe-refused state.
 *  4. The verbatim wording pins of R4: wrongAppWording and
 *     the stateSummary forms.
 *  5. House + heal plan (R3/R4/R9): parseHouseState on a
 *     staged HOUSE_STATE string, healPlan's legs exactly —
 *     and the helper-down (null house) empty plan.
 *  6. The vc114 pivot rows of R8 as data, and
 *     PERMISSION_DENIED's row unchanged.
 *  7. Source pins for the seats the other waves rewired:
 *     the bridge's contactsWall + the removed swallow,
 *     the link's helper statics + the Stage 8 GRANT_PERM
 *     re-point, the GRANT_WSS removal across the direct
 *     subsystem, and missingPerm's helper branch (R7).
 *
 * Machinery level only: NovaPermState / NovaDirectApi's new
 * members are written by the W1/W3 waves to the same
 * REVERIFY contract; this fixture compiles and runs at
 * integration against the built classes. No check here
 * claims device proof: DEVICE PROOF PENDING over everything
 * the widened helper does (REVERIFY §8.6.3).
 *
 * Usage: Vc114HelperFixture <tempdir> <treeRoot>
 */
object Vc114HelperFixture {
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

    // ---------- the R2 tables, of record ----------

    private val EXPECTED_PERMISSIONS = listOf(
        "android.permission.SEND_SMS",
        "android.permission.READ_SMS",
        "android.permission.RECEIVE_SMS",
        "android.permission.READ_MEDIA_IMAGES",
        "android.permission.READ_MEDIA_VISUAL_USER_SELECTED",
        "android.permission.READ_EXTERNAL_STORAGE",
        "android.permission.CAMERA",
        "android.permission.CALL_PHONE",
        "android.permission.READ_CONTACTS",
        "android.permission.ACCESS_FINE_LOCATION",
        "android.permission.ACCESS_COARSE_LOCATION",
        "android.permission.RECORD_AUDIO",
        "android.permission.POST_NOTIFICATIONS",
        "android.permission.BLUETOOTH_CONNECT",
        "android.permission.ANSWER_PHONE_CALLS",
        "android.permission.READ_PHONE_STATE",
        "android.permission.READ_CALENDAR",
        "android.permission.WRITE_CALENDAR",
        "android.permission.WRITE_SECURE_SETTINGS",
        "android.permission.health.READ_STEPS",
        "android.permission.health.READ_HEART_RATE",
        "android.permission.health.READ_HEART_RATE_VARIABILITY",
        "android.permission.health.READ_SLEEP",
        "android.permission.health.READ_EXERCISE",
        "android.permission.health.READ_DISTANCE",
        "android.permission.health.READ_TOTAL_CALORIES_BURNED",
        "android.permission.health.READ_WEIGHT",
        "android.permission.health.READ_BLOOD_PRESSURE"
    )

    /** Parallel to EXPECTED_PERMISSIONS ("" = no shadow op). */
    private val EXPECTED_PERMISSION_OPS = listOf(
        "android:send_sms",
        "android:read_sms",
        "android:receive_sms",
        "",
        "",
        "android:read_external_storage",
        "android:camera",
        "android:call_phone",
        "android:read_contacts",
        "android:fine_location",
        "android:coarse_location",
        "android:record_audio",
        "",
        "",
        "android:answer_phone_calls",
        "android:read_phone_state",
        "android:read_calendar",
        "android:write_calendar",
        "",
        "",
        "",
        "",
        "",
        "",
        "",
        "",
        "",
        ""
    )

    private val EXPECTED_OPS = listOf(
        "android:schedule_exact_alarm",
        "android:system_alert_window",
        "android:request_install_packages",
        "android:get_usage_stats",
        "android:picture_in_picture",
        "android:write_settings",
        "android:manage_external_storage",
        "android:read_contacts"
    )

    private val EXPECTED_OP_NAMES = listOf(
        "Schedule exact alarms",
        "Draw over other apps",
        "Install unknown apps",
        "Usage access",
        "Picture in picture",
        "Modify system settings",
        "All files access",
        "Read contacts"
    )

    private val SETTING_KEYS = listOf(
        "adb_wifi_enabled", "screen_off_timeout", "bluetooth_on",
        "wifi_on", "airplane_mode_on", "mobile_data", "location_mode"
    )

    private const val CONTACTS = "android.permission.READ_CONTACTS"
    private const val WSS = "android.permission.WRITE_SECURE_SETTINGS"

    @JvmStatic
    fun main(args: Array<String>) {
        val root = File(args.getOrElse(1) { args.getOrElse(0) { "." } })

        apiCensus()
        tables(root)
        witnessStates()
        wording()
        houseAndHeal()
        pivotRows()
        sourcePins(root)

        println("VC114-HELPER: $passes passed, $failures failed")
        if (failures > 0) kotlin.system.exitProcess(1)
        println("VC114-HELPER FIXTURE: ALL PASS")
    }

    // ---------- 1. the API census ----------

    private fun apiCensus() {
        check(
            "vc114 api: the shipped codes stand (PING=1, TOGGLE=2, STATE=3, EXIT=5)",
            NovaDirectApi.PING == 1 && NovaDirectApi.TOGGLE == 2 &&
                NovaDirectApi.STATE == 3 && NovaDirectApi.EXIT == 5
        )
        check(
            "vc114 api: the widened codes 6-14 land in design §8.1 order (GRANT_PERM, REVOKE_PERM, PERM_STATE, OP_SET, OP_STATE, SETTING_PUT, SETTING_GET, PKG_STATE, HOUSE_STATE)",
            NovaDirectApi.GRANT_PERM == 6 && NovaDirectApi.REVOKE_PERM == 7 &&
                NovaDirectApi.PERM_STATE == 8 && NovaDirectApi.OP_SET == 9 &&
                NovaDirectApi.OP_STATE == 10 && NovaDirectApi.SETTING_PUT == 11 &&
                NovaDirectApi.SETTING_GET == 12 && NovaDirectApi.PKG_STATE == 13 &&
                NovaDirectApi.HOUSE_STATE == 14
        )
        check(
            "vc114 api: DEVICEIDLE_ADD=15 (ruling R1 — the deviceidle whitelist write leg §8.1's table omitted)",
            NovaDirectApi.DEVICEIDLE_ADD == 15
        )
        check(
            "vc114 api: the OP_SET wire modes stand (R2: ALLOW=0, IGNORE=1, DENY=2, DEFAULT=3)",
            NovaDirectApi.OP_MODE_ALLOW == 0 && NovaDirectApi.OP_MODE_IGNORE == 1 &&
                NovaDirectApi.OP_MODE_DENY == 2 && NovaDirectApi.OP_MODE_DEFAULT == 3
        )
        val fieldNames = NovaDirectApi::class.java.declaredFields.map { it.name }
        val methodNames = NovaDirectApi::class.java.declaredMethods.map { it.name }
        check(
            "vc114 api: GRANT_WSS is retired entire — no field of that name and no grantWriteSecureSettings method (the removal pin, design §8.5)",
            "GRANT_WSS" !in fieldNames && "grantWriteSecureSettings" !in methodNames,
            fieldNames
        )
        check(
            "vc114 api: no field names an EXEC door — the enumerated API carries no shell-string transaction (design §7.1)",
            fieldNames.none { it.contains("EXEC") },
            fieldNames
        )
        check(
            "vc114 api: the package constants name her own package and the sibling (R2)",
            NovaDirectApi.OWN_PACKAGE == "com.nova.agent" &&
                NovaDirectApi.SIBLING_PACKAGE == "com.nova.ai"
        )
    }

    // ---------- 2. the tables ----------

    /** Render one SETTINGS row to a token string, whatever
     *  row shape the table ships (array row, or a row object
     *  whose fields carry namespace / key / writable). */
    private fun renderSettingRow(row: Any?): String {
        if (row == null) return ""
        if (row is Array<*>) return row.joinToString("|") { it.toString() }
        if (row is Collection<*>) return row.joinToString("|") { it.toString() }
        val fields = row.javaClass.declaredFields.filter { !it.isSynthetic }
        if (fields.isEmpty()) return row.toString()
        return fields.joinToString("|") { f ->
            f.isAccessible = true
            f.get(row).toString()
        }
    }

    private fun settingRows(): List<String> {
        val field = NovaDirectApi::class.java.getField("SETTINGS")
        val table = field.get(null) ?: return emptyList()
        val n = java.lang.reflect.Array.getLength(table)
        return (0 until n).map { renderSettingRow(java.lang.reflect.Array.get(table, it)) }
    }

    private fun tokens(rendered: String): List<String> =
        rendered.split("|").map { it.trim() }

    private fun tables(root: File) {
        val perms = NovaDirectApi.PERMISSIONS.toList()
        check(
            "vc114 tables: PERMISSIONS is exactly the R2 census — 28 rows, manifest order, dangerous + development only",
            perms == EXPECTED_PERMISSIONS, perms
        )
        check(
            "vc114 tables: PERMISSIONS contains READ_CONTACTS and WRITE_SECURE_SETTINGS",
            CONTACTS in perms && WSS in perms
        )
        check(
            "vc114 tables: PERMISSIONS excludes the normal/install-time and special-access rows (INTERNET, VIBRATE, WRITE_SETTINGS, SCHEDULE_EXACT_ALARM, REQUEST_INSTALL_PACKAGES ride elsewhere or nowhere)",
            listOf(
                "android.permission.INTERNET",
                "android.permission.VIBRATE",
                "android.permission.WRITE_SETTINGS",
                "android.permission.SCHEDULE_EXACT_ALARM",
                "android.permission.REQUEST_INSTALL_PACKAGES"
            ).none { it in perms },
            perms
        )
        val manifest = File(root, "project/AndroidManifest.xml")
            .let { if (it.isFile) it.readText() else "" }
        val declared = Regex("""android:name="([^"]+)"""")
            .findAll(manifest.lineSequence().filter { it.contains("uses-permission") }.joinToString("\n"))
            .map { it.groupValues[1] }.toSet()
        check(
            "vc114 tables: every PERMISSIONS row is declared in project/AndroidManifest.xml (a permission she does not declare is ungrantable — §2.1's wall)",
            declared.isNotEmpty() && perms.all { it in declared },
            "declared=$declared"
        )
        val permOps = NovaDirectApi.PERMISSION_OPS.toList()
        check(
            "vc114 tables: PERMISSION_OPS is parallel to PERMISSIONS (28) and exact (R2)",
            permOps == EXPECTED_PERMISSION_OPS, permOps
        )
        check(
            "vc114 tables: the READ_CONTACTS shadow op sits at READ_CONTACTS' own index",
            perms.indexOf(CONTACTS) >= 0 &&
                permOps[perms.indexOf(CONTACTS)] == "android:read_contacts"
        )
        check(
            "vc114 tables: NovaPermState.opShadowFor reads the same table (single source, R4) — contacts maps, WSS has none",
            NovaPermState.opShadowFor(CONTACTS) == "android:read_contacts" &&
                (NovaPermState.opShadowFor(WSS) ?: "").isEmpty()
        )
        val ops = NovaDirectApi.OPS.toList()
        check(
            "vc114 tables: OPS is exactly the 8 R2 opstrs (the §2.2 family)",
            ops == EXPECTED_OPS, ops
        )
        check(
            "vc114 tables: OP_NAMES is parallel to OPS (8) and exact (R2)",
            NovaDirectApi.OP_NAMES.toList() == EXPECTED_OP_NAMES,
            NovaDirectApi.OP_NAMES.toList()
        )
        check(
            "vc114 tables: nothing in OPS / OP_NAMES names accessibility or notification listeners (the §2.7 charter walls are API-absent)",
            (ops + NovaDirectApi.OP_NAMES.toList()).none {
                it.lowercase().contains("accessibility") ||
                    it.lowercase().contains("notification")
            }
        )
        val rows = settingRows()
        check(
            "vc114 tables: SETTINGS carries the 7 R2 rows",
            rows.size == 7, rows
        )
        val adbRow = rows.firstOrNull { it.contains("adb_wifi_enabled") } ?: ""
        val locRow = rows.firstOrNull { it.contains("location_mode") } ?: ""
        check(
            "vc114 tables: SETTINGS has adb_wifi_enabled (global) writable",
            tokens(adbRow).contains("global") &&
                tokens(adbRow).any { it == "rw" || it.equals("true", true) || it == "writable" || it == "read-write" },
            adbRow
        )
        check(
            "vc114 tables: SETTINGS has location_mode (secure) read-only",
            tokens(locRow).contains("secure") &&
                tokens(locRow).any {
                    it == "ro" || it.equals("false", true) || it == "read-only" ||
                        it == "readonly" || it == "read_only"
                },
            locRow
        )
        check(
            "vc114 tables: PACKAGES is exactly [com.nova.agent, com.nova.ai] (her own + the sibling witness, R2)",
            NovaDirectApi.PACKAGES.toList() == listOf("com.nova.agent", "com.nova.ai"),
            NovaDirectApi.PACKAGES.toList()
        )
        check(
            "vc114 tables: permIndex round-trips every PERMISSIONS row and answers -1 for strangers (incl. INTERNET, which the table excludes)",
            perms.indices.all { NovaDirectApi.permIndex(perms[it]) == it } &&
                NovaDirectApi.permIndex("android.permission.INTERNET") == -1 &&
                NovaDirectApi.permIndex("com.example.NOPE") == -1
        )
        check(
            "vc114 tables: opIndex round-trips every OPS row and answers -1 for strangers",
            ops.indices.all { NovaDirectApi.opIndex(ops[it]) == it } &&
                NovaDirectApi.opIndex("android:bogus_op") == -1
        )
        check(
            "vc114 tables: settingIndex round-trips every SETTINGS row (namespace + key, the R2 lookup shape) and answers -1 for strangers",
            rows.indices.all { i ->
                val key = SETTING_KEYS.firstOrNull { rows[i].contains(it) }
                val ns = tokens(rows[i]).firstOrNull { it == "global" || it == "system" || it == "secure" }
                key != null && ns != null && NovaDirectApi.settingIndex(ns, key) == i
            } &&
                NovaDirectApi.settingIndex("global", "bogus_key") == -1 &&
                NovaDirectApi.settingIndex("bogus", "wifi_on") == -1,
            rows
        )
        check(
            "vc114 tables: pkgIndex round-trips both PACKAGES rows and answers -1 for strangers",
            NovaDirectApi.pkgIndex("com.nova.agent") == 0 &&
                NovaDirectApi.pkgIndex("com.nova.ai") == 1 &&
                NovaDirectApi.pkgIndex("com.example.other") == -1
        )
    }

    // ---------- 3. the witness states ----------

    private fun witnessStates() {
        check(
            "vc114 witness: the op-mode ints mirror AppOpsManager (R4: ALLOWED=0, IGNORED=1, DENIED=2, DEFAULT=3, UNKNOWN=-1)",
            NovaPermState.OP_ALLOWED == 0 && NovaPermState.OP_IGNORED == 1 &&
                NovaPermState.OP_DENIED == 2 && NovaPermState.OP_DEFAULT == 3 &&
                NovaPermState.OP_UNKNOWN == -1
        )
        val s = NovaPermState
        check(
            "vc114 witness: an undeclared permission derives NOT_DECLARED (whatever the other witnesses say)",
            s.deriveState(false, false, s.OP_UNKNOWN, false) == NovaPermState.State.NOT_DECLARED &&
                s.deriveState(false, true, s.OP_ALLOWED, false) == NovaPermState.State.NOT_DECLARED
        )
        check(
            "vc114 witness: declared + not granted derives DENIED",
            s.deriveState(true, false, s.OP_UNKNOWN, false) == NovaPermState.State.DENIED &&
                s.deriveState(true, false, s.OP_IGNORED, false) == NovaPermState.State.DENIED
        )
        check(
            "vc114 witness: granted with a live op derives GRANTED (allowed, default and unknown op alike)",
            s.deriveState(true, true, s.OP_ALLOWED, false) == NovaPermState.State.GRANTED &&
                s.deriveState(true, true, s.OP_DEFAULT, false) == NovaPermState.State.GRANTED &&
                s.deriveState(true, true, s.OP_UNKNOWN, false) == NovaPermState.State.GRANTED
        )
        check(
            "vc114 witness: W2 — granted but the op says no derives GRANTED_BUT_OP_IGNORED (ignore and deny alike)",
            s.deriveState(true, true, s.OP_IGNORED, false) == NovaPermState.State.GRANTED_BUT_OP_IGNORED &&
                s.deriveState(true, true, s.OP_DENIED, false) == NovaPermState.State.GRANTED_BUT_OP_IGNORED
        )
        check(
            "vc114 witness: granted but the probe read was refused derives GRANTED_BUT_READ_REFUSED",
            s.deriveState(true, true, s.OP_ALLOWED, true) == NovaPermState.State.GRANTED_BUT_READ_REFUSED
        )
        check(
            "vc114 witness: the op verdict outranks the probe (R4's order: op-ignored is checked before probe-refused)",
            s.deriveState(true, true, s.OP_IGNORED, true) == NovaPermState.State.GRANTED_BUT_OP_IGNORED
        )
    }

    // ---------- 4. the wording pins (R4, verbatim) ----------

    private fun witness(
        state: NovaPermState.State,
        selfGranted: Boolean,
        opMode: Int,
        siblingGranted: Boolean?
    ): NovaPermState.Witness = NovaPermState.Witness(
        perm = CONTACTS,
        state = state,
        selfGranted = selfGranted,
        opMode = opMode,
        siblingGranted = siblingGranted
    )

    private fun wording() {
        check(
            "vc114 wording: wrongAppWording(\"Contacts\") is the R4 sentence verbatim (W1: the grant she can see is on Nova AI, and the entry named Nova is named)",
            NovaPermState.wrongAppWording("Contacts") ==
                "BLOCKED: The Contacts grant I can see is on Nova AI, not on me — Android keeps a separate switch for each app's permissions, and the switch for the entry named Nova is still off. I just asked Android for Nova's Contacts permission: grant it in the prompt if one is showing, or in Settings › Apps › Nova › Permissions, then ask me again. I will not make up a number.",
            NovaPermState.wrongAppWording("Contacts")
        )
        val s = NovaPermState
        check(
            "vc114 wording: stateSummary for DENIED+sibling is the pinned form",
            s.stateSummary(witness(NovaPermState.State.DENIED, false, s.OP_UNKNOWN, true), "Contacts") ==
                "What I can read: Contacts is granted to Nova AI, not to me.",
            s.stateSummary(witness(NovaPermState.State.DENIED, false, s.OP_UNKNOWN, true), "Contacts")
        )
        check(
            "vc114 wording: stateSummary for GRANTED_BUT_OP_IGNORED is the pinned form",
            s.stateSummary(witness(NovaPermState.State.GRANTED_BUT_OP_IGNORED, true, s.OP_IGNORED, false), "Contacts") ==
                "What I can read: Contacts shows granted to me, but the phone's app-op behind it is set to ignore, so the read comes back empty.",
            s.stateSummary(witness(NovaPermState.State.GRANTED_BUT_OP_IGNORED, true, s.OP_IGNORED, false), "Contacts")
        )
        check(
            "vc114 wording: stateSummary's remaining forms are the pinned R4 forms (DENIED, GRANTED, READ_REFUSED, NOT_DECLARED)",
            s.stateSummary(witness(NovaPermState.State.DENIED, false, s.OP_UNKNOWN, false), "Contacts") ==
                "What I can read: Contacts is not granted to me." &&
                s.stateSummary(witness(NovaPermState.State.GRANTED, true, s.OP_ALLOWED, null), "Contacts") ==
                "What I can read: Contacts is granted to me." &&
                s.stateSummary(witness(NovaPermState.State.GRANTED_BUT_READ_REFUSED, true, s.OP_ALLOWED, false), "Contacts") ==
                "What I can read: Contacts shows granted to me, and the read itself was refused by the system." &&
                s.stateSummary(witness(NovaPermState.State.NOT_DECLARED, false, s.OP_UNKNOWN, null), "Contacts") ==
                "What I can read: Contacts is not among the permissions this build of Nova declares."
        )
    }

    // ---------- 5. house + heal plan ----------

    private fun houseAndHeal() {
        val grantedSubset = setOf(CONTACTS, "android.permission.CAMERA", WSS)
        val staged = listOf(
            "deviceidle=whitelisted",
            "grants=granted:${grantedSubset.joinToString(",")} denied:android.permission.SEND_SMS",
            "ops=READ_CONTACTS: ignore"
        ).joinToString("\n")
        val house = NovaPermState.parseHouseState(staged)
        check(
            "vc114 house: parseHouseState reads the staged HOUSE_STATE (deviceidle whitelisted, the grants subset, the ops line carried)",
            house != null && house.deviceidleWhitelisted == true &&
                house.grantedPerms == grantedSubset &&
                house.opsLine.contains("READ_CONTACTS"),
            house
        )
        if (house != null) {
            val opModes = mapOf(
                "android:read_contacts" to NovaPermState.OP_IGNORED,
                "android:get_usage_stats" to NovaPermState.OP_DENIED,
                "android:schedule_exact_alarm" to NovaPermState.OP_ALLOWED
            )
            val plan = NovaPermState.healPlan(house, opModes)
            val expectedPermLegs = EXPECTED_PERMISSIONS
                .filter { it !in grantedSubset }.map { "perm:$it" }
            val expectedOpLegs = EXPECTED_OPS
                .filter { opModes[it] == NovaPermState.OP_IGNORED || opModes[it] == NovaPermState.OP_DENIED }
                .map { "op:$it" }
            check(
                "vc114 house: healPlan on the whitelisted house yields NO deviceidle leg (the leg is absent when she is already whitelisted)",
                "deviceidle" !in plan, plan
            )
            check(
                "vc114 house: healPlan's perm legs are exactly the missing table perms, in table order (a granted perm earns no leg; a missing one earns exactly one)",
                plan.filter { it.startsWith("perm:") } == expectedPermLegs &&
                    "perm:android.permission.SEND_SMS" in plan &&
                    "perm:$CONTACTS" !in plan && "perm:$WSS" !in plan,
                plan
            )
            check(
                "vc114 house: healPlan's op legs are exactly the staged ignored/denied ops, in OPS order (the allowed op earns none)",
                plan.filter { it.startsWith("op:") } == expectedOpLegs &&
                    plan == expectedPermLegs + expectedOpLegs,
                plan
            )
            val absent = NovaPermState.parseHouseState(
                "deviceidle=absent\ngrants=granted: denied:\nops="
            )
            check(
                "vc114 house: a deviceidle=absent house puts the deviceidle leg FIRST in the plan",
                absent != null &&
                    NovaPermState.healPlan(absent, emptyMap()).firstOrNull() == "deviceidle",
                absent
            )
        }
        check(
            "vc114 house: helper-down (null house) parses to null and plans EMPTY — the SelfHeal leg is skipped, never an error (R9, fail-closed)",
            NovaPermState.parseHouseState(null) == null &&
                NovaPermState.healPlan(null, emptyMap()).isEmpty()
        )
    }

    // ---------- 6. the pivot rows (R8) ----------

    private fun pivotRows() {
        val helperDown = NovaPivot.alternativesFor(NovaPivot.Wall.HELPER_DOWN)
        check(
            "vc114 pivot: HELPER_DOWN carries 2 alternatives, the first starting the direct route herself (R8)",
            helperDown.size == 2 && helperDown[0].startsWith("I start my direct route"),
            helperDown
        )
        check(
            "vc114 pivot: HELPER_DOWN's rows are the R8 rows verbatim (helper start, then the Settings errand for the entry named Nova)",
            helperDown == listOf(
                "I start my direct route myself — I drive the start from here",
                "you grant it in Settings › Apps › Nova › Permissions, then say the word and I retry"
            ),
            helperDown
        )
        val refused = NovaPivot.alternativesFor(NovaPivot.Wall.GRANT_REFUSED_BY_PLATFORM)
        check(
            "vc114 pivot: GRANT_REFUSED_BY_PLATFORM carries the single Settings road naming the entry named Nova (R8)",
            refused.size == 1 && refused[0].contains("the entry named Nova") &&
                refused == listOf(
                    "you grant it in Settings › Apps › Nova › Permissions — the entry named Nova — then say the word and I retry"
                ),
            refused
        )
        val unreadable = NovaPivot.alternativesFor(NovaPivot.Wall.GRANTED_BUT_UNREADABLE)
        check(
            "vc114 pivot: GRANTED_BUT_UNREADABLE's alternative opens a diagnosis session (R8 — NovaDiagnose is the backing, never a settings errand dressed up)",
            unreadable.size == 1 && unreadable[0].contains("diagnosis session") &&
                unreadable == listOf(
                    "I open a diagnosis session and work through my own records to find which side of the grant is lying"
                ),
            unreadable
        )
        check(
            "vc114 pivot: nearestTrueThingFor is null for all three new rows (each carries a real alternative)",
            NovaPivot.nearestTrueThingFor(NovaPivot.Wall.HELPER_DOWN) == null &&
                NovaPivot.nearestTrueThingFor(NovaPivot.Wall.GRANT_REFUSED_BY_PLATFORM) == null &&
                NovaPivot.nearestTrueThingFor(NovaPivot.Wall.GRANTED_BUT_UNREADABLE) == null
        )
        check(
            "vc114 pivot: PERMISSION_DENIED's row is UNCHANGED (its existing single alternative, byte-identical)",
            NovaPivot.alternativesFor(NovaPivot.Wall.PERMISSION_DENIED) ==
                listOf("you grant it in Settings, then say the word and I retry"),
            NovaPivot.alternativesFor(NovaPivot.Wall.PERMISSION_DENIED)
        )
    }

    // ---------- 7. source pins ----------

    private fun sourcePins(root: File) {
        fun src(name: String): String =
            File(root, "project/src/com/nova/agent/$name")
                .let { if (it.isFile) it.readText() else "" }

        val bridge = src("NovaBridge.java")
        check(
            "vc114 source: NovaBridge gates contacts through contactsWall and names GRANTED_BUT_READ_REFUSED (R6)",
            bridge.contains("contactsWall") && bridge.contains("GRANTED_BUT_READ_REFUSED")
        )
        check(
            "vc114 source: NovaBridge's swallow is removed entire — the old comment and blockedContacts are both gone (R6; a refusal surfaces, never an empty list)",
            !bridge.contains("Caller sees an empty list and reports NOTFOUND truthfully") &&
                !bridge.contains("blockedContacts")
        )
        val link = src("NovaDirectLink.java")
        check(
            "vc114 source: NovaDirectLink carries the helper statics, journalled under \"helper\" (R5)",
            link.contains("helperGrantIfUp") && link.contains("journalDetail(\"helper\"")
        )
        val stage8At = link.indexOf("Stage 8")
        val stage8 = if (stage8At >= 0) {
            link.substring(stage8At, minOf(link.length, stage8At + 1500))
        } else ""
        check(
            "vc114 source: Stage 8 re-points to the GRANT_PERM leg — the stage calls grantBootArmPermission, which fires NovaDirectApi.grantPerm (R5)",
            stage8.contains("grantBootArmPermission") &&
                link.contains("NovaDirectApi.grantPerm") &&
                link.contains("\"grant-perm\""),
            stage8.take(200)
        )
        check(
            "vc114 source: NovaDirectLink carries no GRANT_WSS and no grantWriteSecureSettings (the removal pin across the link)",
            !link.contains("GRANT_WSS") && !link.contains("grantWriteSecureSettings")
        )
        check(
            "vc114 source: NovaDirectServer and NovaDirectApi carry no GRANT_WSS (the removal pin across the subsystem)",
            !src("NovaDirectServer.java").contains("GRANT_WSS") &&
                !src("NovaDirectApi.java").contains("GRANT_WSS")
        )
        val phoneTools = src("NovaPhoneTools.kt")
        val mpAt = phoneTools.indexOf("fun missingPerm")
        val mpRegion = if (mpAt >= 0) {
            val rest = phoneTools.substring(mpAt)
            val next = rest.indexOf("\n    private fun", 10)
            if (next > 0) rest.substring(0, next) else rest.take(3000)
        } else ""
        check(
            "vc114 source: NovaPhoneTools.missingPerm carries the helper branch — helperGrantIfUp behind the table's permIndex (R7; every non-helper path stays byte-identical)",
            mpRegion.contains("helperGrantIfUp") && mpRegion.contains("permIndex"),
            mpRegion.take(200)
        )
    }
}
