package com.nova.agent

/** Five recent Android microphone levels. No audio is retained. */
internal class LiveInputMeter {
    private val levels = FloatArray(5)
    private var last = -1L

    fun reset() {
        levels.fill(0f)
        last = -1L
    }

    fun sample(db: Float, now: Long) {
        if (!db.isFinite()) return
        if (last >= 0 && now - last > 450) reset()
        levels.copyInto(levels, 0, 1)
        levels[4] = ((db + 2f) / 14f).coerceIn(0f, 1f)
        last = now
    }

    fun height(index: Int, now: Long): Float =
        if (last < 0 || now - last > 450) 0.15f else 0.15f + 0.85f * levels[index]
}
