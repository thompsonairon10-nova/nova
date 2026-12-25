package com.nova.agent

/**
 * Screen-driving guards taken as behavior from OpenUltron Pilot
 * and rewritten for Nova: hide card numbers and one-time codes
 * before a screen read is used, and refuse to drive banking,
 * payment, wallet, and password apps.
 *
 * Credit for the guard idea: OpenUltron by codeWithNitish01,
 * Apache-2.0. No OpenUltron source is copied.
 */
object NovaScreenGuard {

    private val CARD = Regex("""\b(?:\d[ -]*?){13,19}\b""")
    private val CODE_WORD = Regex("""\b(otp|one[- ]time|verification code|security code|passcode|pin)\b""", RegexOption.IGNORE_CASE)
    private val CODE_DIGITS = Regex("""\b\d{4,8}\b""")

    private val SENSITIVE_MARKS = listOf(
        "bank", "wallet", "paypal", "venmo", "cashapp", "squareup.cash",
        "password", "1password", "lastpass", "bitwarden", "keepass",
        "authenticator", "chase", "wellsfargo", "bankofamerica", "citi."
    )

    fun scrub(text: String): String {
        if (text.isEmpty()) return text
        var out = CARD.replace(text) { match ->
            val digits = match.value.filter { it.isDigit() }
            if (digits.length in 13..19) "[card hidden]" else match.value
        }
        if (CODE_WORD.containsMatchIn(out)) {
            out = CODE_DIGITS.replace(out, "[code hidden]")
        }
        return out
    }

    fun sensitivePackage(packageName: String?): Boolean {
        val pkg = packageName?.lowercase()?.trim().orEmpty()
        if (pkg.isEmpty()) return false
        return SENSITIVE_MARKS.any { pkg.contains(it) }
    }

    fun refuseLine(packageName: String): String =
        "BLOCKED: $packageName looks like a banking, payment, wallet, or password app. I will not read or drive that screen. Nothing was touched."
}
