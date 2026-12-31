package com.nova.agent

internal class LiveMicHealth(private val android:Boolean, start:Long) {
    @Volatile private var lastRead=start
    @Volatile private var lastSignal=start
    private var ready=false
    fun ready() { ready=true }
    private var began=0L
    private var ended=0L
    fun block(now:Long, signal:Boolean) {
        if(signal) lastSignal=now
        lastRead=now
    }
    fun speech(now:Long) { began=now }
    fun end(now:Long) { ended=now }
    fun stalled(now:Long):Boolean = when {
        !android -> now-lastRead>=4000 || now-lastSignal>=12000
        ended!=0L -> now-ended>=8000
        began!=0L -> now-began>=60000
        else -> !ready && now-lastRead>=15000
    }
}
