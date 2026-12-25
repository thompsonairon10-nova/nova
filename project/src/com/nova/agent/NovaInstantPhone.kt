package com.nova.agent

/**
 * Instant phone commands, taken as a behavior from OpenUltron's
 * phone instant-command set and rewritten for Nova's own doors.
 * A match runs on the phone without an AI call. Unmatched text
 * falls through to the existing chat path.
 *
 * Credit for the instant-command idea: OpenUltron by
 * codeWithNitish01, Apache-2.0. No OpenUltron source is copied.
 */
object NovaInstantPhone {

    sealed class Command {
        data class Flashlight(val on: Boolean) : Command()
        data class Timer(val seconds: Int) : Command()
        data class Volume(val percent: Int) : Command()
        data class Brightness(val percent: Int) : Command()
        data class Alarm(val hour: Int, val minute: Int) : Command()
        data class Media(val action: String) : Command()
        object Battery : Command()
        object Time : Command()
        object Mute : Command()
        object Unmute : Command()
        object Lock : Command()
        object Hello : Command()
        object Thanks : Command()
        object Who : Command()
        object Hush : Command()
    }

    fun match(raw: String): Command? {
        val text = raw.trim().lowercase()
            .replace(Regex("""^(hey\s+)?nova[,:]?\s+"""), "")
            .replace(Regex("""[.!?]+$"""), "")
            .trim()
        if (text.isEmpty()) return null

        flashlight(text)?.let { return it }
        timer(text)?.let { return it }
        volume(text)?.let { return it }
        brightness(text)?.let { return it }
        alarm(text)?.let { return it }
        media(text)?.let { return it }
        if (text == "battery" || text == "what's my battery" || text == "whats my battery" ||
            text == "how much battery" || text == "battery level" || text == "what's my battery level" ||
            text == "whats my battery level"
        ) return Command.Battery
        if (text == "time" || text == "what's the time" || text == "whats the time" ||
            text == "what time is it" || text == "date" || text == "what's the date" ||
            text == "whats the date" || text == "what's today's date" || text == "whats todays date"
        ) return Command.Time
        if (text == "mute" || text == "mute volume" || text == "mute the phone") return Command.Mute
        if (text == "unmute" || text == "unmute volume") return Command.Unmute
        if (text == "lock" || text == "lock phone" || text == "lock the phone" ||
            text == "lock screen" || text == "lock my phone"
        ) return Command.Lock
        if (text == "hello" || text == "hi" || text == "hey" || text == "good morning" ||
            text == "good afternoon" || text == "good evening"
        ) return Command.Hello
        if (text == "thanks" || text == "thank you" || text == "thanks nova" || text == "thank you nova") {
            return Command.Thanks
        }
        if (text == "who are you" || text == "what are you" || text == "what's your name" ||
            text == "whats your name"
        ) return Command.Who
        if (text == "stop talking" || text == "be quiet" || text == "stop speaking" || text == "quiet") {
            return Command.Hush
        }
        return null
    }

    private fun flashlight(text: String): Command.Flashlight? {
        val on = Regex("""^(?:turn|switch)\s+on\s+(?:the\s+)?(?:flashlight|torch|flash light)$""")
        val off = Regex("""^(?:turn|switch)\s+off\s+(?:the\s+)?(?:flashlight|torch|flash light)$""")
        val bare = Regex("""^(?:flashlight|torch)\s+(on|off)$""")
        return when {
            on.matches(text) -> Command.Flashlight(true)
            off.matches(text) -> Command.Flashlight(false)
            else -> bare.matchEntire(text)?.let { Command.Flashlight(it.groupValues[1] == "on") }
        }
    }

    private fun timer(text: String): Command.Timer? {
        val m = Regex(
            """^(?:set\s+(?:a\s+)?)?timer\s+(?:for\s+)?(\d+)\s*(seconds?|secs?|s|minutes?|mins?|m|hours?|hrs?|h)$"""
        ).matchEntire(text) ?: return null
        val n = m.groupValues[1].toIntOrNull() ?: return null
        if (n <= 0) return null
        val unit = m.groupValues[2]
        val seconds = when {
            unit.startsWith("h") -> n * 3600
            unit.startsWith("m") -> n * 60
            else -> n
        }
        if (seconds > 24 * 3600) return null
        return Command.Timer(seconds)
    }

    private fun volume(text: String): Command.Volume? {
        val m = Regex("""^(?:set\s+)?(?:the\s+)?volume\s+(?:to\s+)?(\d{1,3})\s*%?$""").matchEntire(text)
            ?: return null
        val n = m.groupValues[1].toIntOrNull() ?: return null
        if (n !in 0..100) return null
        return Command.Volume(n)
    }

    private fun brightness(text: String): Command.Brightness? {
        val m = Regex("""^(?:set\s+)?(?:the\s+)?(?:screen\s+)?brightness\s+(?:to\s+)?(\d{1,3})\s*%?$""").matchEntire(text)
            ?: return null
        val n = m.groupValues[1].toIntOrNull() ?: return null
        if (n !in 0..100) return null
        return Command.Brightness(n)
    }

    private fun alarm(text: String): Command.Alarm? {
        val m = Regex(
            """^(?:set\s+(?:an?\s+)?)?alarm\s+(?:for|at)\s+(\d{1,2})(?::(\d{2}))?\s*(am|pm)?$|""" +
                """^wake me(?: up)? at\s+(\d{1,2})(?::(\d{2}))?\s*(am|pm)?$"""
        ).matchEntire(text) ?: return null
        val hourRaw = (m.groupValues[1].ifEmpty { m.groupValues[4] }).toIntOrNull() ?: return null
        val minute = (m.groupValues[2].ifEmpty { m.groupValues[5] }.ifEmpty { "0" }).toIntOrNull() ?: return null
        val meridiem = m.groupValues[3].ifEmpty { m.groupValues[6] }
        if (minute !in 0..59) return null
        val hour = when (meridiem) {
            "am" -> when (hourRaw) {
                12 -> 0
                in 1..11 -> hourRaw
                else -> return null
            }
            "pm" -> when (hourRaw) {
                12 -> 12
                in 1..11 -> hourRaw + 12
                else -> return null
            }
            else -> if (hourRaw in 0..23) hourRaw else return null
        }
        return Command.Alarm(hour, minute)
    }

    private fun media(text: String): Command.Media? = when (text) {
        "pause", "pause the music", "pause music", "pause the song" -> Command.Media("pause")
        "play", "play the music", "resume", "resume the music", "unpause" -> Command.Media("play")
        "next song", "next track", "skip", "skip song", "skip this song" -> Command.Media("next")
        "previous song", "previous track", "last song" -> Command.Media("previous")
        else -> null
    }
}
