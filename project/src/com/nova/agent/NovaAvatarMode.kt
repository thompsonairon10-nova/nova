package com.nova.agent

internal object NovaAvatarMode {
    private val debug = Regex("""\b(debug\w*|troubleshoot\w*|diagnos\w*|stacktrace|traceback|fixing|repair\w*|failed tests?)\b""")
    private val work = Regex("""\b(terminal|shell|run command|command|coding|code|compil\w*|build\w*|test\w*|patch\w*|edit file|write file|writing|executing|bash|gradle|git)\b""")
    fun choose(speaking:Boolean,busy:Boolean,step:String):String {
        if(speaking) return "chat"
        val hint=step.lowercase().replace('_',' ').trim()
        return when {
            debug.containsMatchIn(hint) -> "debug"
            work.containsMatchIn(hint) -> "work"
            busy || hint.isNotEmpty() -> "chat"
            else -> "idle"
        }
    }
    fun level(rms:Double) = ((rms-170.0)/5600.0).coerceIn(0.0,1.0).toFloat()
}
