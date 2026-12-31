package com.nova.agent

/** Double volume-down stops the visible busy turn. Never consume volume events. */
class NovaStopGesture {
    private var first = -1L

    fun reset() { first = -1L }

    fun press(time: Long, active: Boolean): Boolean {
        if (!active || time < 0L) { reset(); return false }
        if (first >= 0L && time > first && time - first <= 700L) {
            reset()
            return true
        }
        first = time
        return false
    }
}
