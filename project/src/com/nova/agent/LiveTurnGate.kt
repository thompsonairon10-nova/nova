package com.nova.agent

/** One foreground conversation; callbacks from a previous microphone lease are stale. */
internal class LiveTurnGate {
    enum class Phase { IDLE, LISTEN, HEAR, WAIT, SPEAK, CLOSED }
    @Volatile var phase = Phase.IDLE
        private set
    @Volatile var ticket = 0L
        private set
    @Synchronized fun listen(): Long {
        if(phase != Phase.IDLE) return -1L
        phase=Phase.LISTEN
        return ++ticket
    }
    @Synchronized fun move(id:Long, from:Phase, to:Phase):Boolean {
        if(id!=ticket || phase!=from || phase==Phase.CLOSED) return false
        phase=to
        return true
    }
    @Synchronized fun mute() {
        if(phase==Phase.LISTEN || phase==Phase.HEAR){ ++ticket; phase=Phase.IDLE }
    }
    @Synchronized fun close(){ ++ticket; phase=Phase.CLOSED }
    fun current(id:Long)=ticket==id && phase!=Phase.CLOSED

    // Compare message IDs, never answer strings. Two turns may say the same thing.
    fun replyIndex(owner:String, rows:List<Pair<String,String>>):Int {
        if(owner.isBlank()) return -1
        val anchor=rows.indexOfLast { it.first==owner && it.second=="user" }
        if(anchor<0) return -1
        for(i in rows.lastIndex downTo anchor+1) if(rows[i].second=="user") return -1
        return (rows.lastIndex downTo anchor+1).firstOrNull { rows[it].second=="nova" } ?: -1
    }
}

/** Voice may wait without a deadline while Nova is executing a chat task. */
internal object LiveReplyWaitPolicy {
    const val IDLE_TIMEOUT_MS=30L*60L*1000L
    const val BUSY_EXTENSION_MS=5L*60L*1000L
    fun deadline(now:Long, current:Long, chatBusy:Boolean):Long? =
        if(chatBusy) now+BUSY_EXTENSION_MS else if(now>=current) null else current
}
