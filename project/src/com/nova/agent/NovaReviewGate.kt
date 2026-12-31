package com.nova.agent

internal object NovaReviewGate {
    // A later success on the same tool may belong to a different operation.
    // Only explicit failures enter the incident count.
    fun failed(output: String): Boolean {
        val result = NovaToolStatus.read(output) ?: return false
        return when (result.state) {
            NovaToolStatus.State.FAILED, NovaToolStatus.State.TIMEOUT -> true
            NovaToolStatus.State.SUCCESS -> result.exitCode?.let { it != 0 } ?: false
            else -> false
        }
    }
    fun previous(old:String, current:String, saved:String, valid:(String)->Boolean):String? = when {
        old != current && old.isNotEmpty() && valid(old) -> old
        saved.isNotEmpty() && valid(saved) -> null
        else -> current
    }
    fun passed(verdict: String) = verdict == "CLOSED_PASS"
    fun completed(ok: Boolean, exit: Int?, log: String) =
        ok && exit == 0 && log.lineSequence().map { it.trim() }
            .filter { it.startsWith("DONE exit=") }.toList() == listOf("DONE exit=0")
}
