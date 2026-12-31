package com.nova.agent

internal class MicRetry {
    private var attempts = 0
    fun retry(): Long? = if (attempts >= 3) null else 1000L shl attempts++
    fun reset() { attempts = 0 }
    fun transcribed(): Boolean {
        val recovered = attempts > 0
        reset()
        return recovered
    }
}
