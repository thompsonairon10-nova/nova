package com.nova.agent

fun main() {
    val gate = NovaReviewGate
    check(gate.passed("CLOSED_PASS"))
    for (state in listOf("PASS","OPEN_WALL","CLOSED_FAIL","CLOSED_SET","")) check(!gate.passed(state))
    val good = "DONE exit=0"
    check(gate.completed(true,0,good))
    check(!gate.completed(false,0,good))
    for (exit in listOf(1,124,null)) check(!gate.completed(true,exit,good))
    for (log in listOf("",good+"\nDONE exit=1",good+"\n"+good)) check(!gate.completed(true,0,log))
    for (state in NovaToolStatus.State.values()) {
        val text = """{"status":"$state"}"""
        check(gate.failed(text) == (state.name in setOf("TIMEOUT","FAILED")))
    }
    check(!gate.failed("unknown result"))
    check(gate.failed("""{"status":"SUCCESS","exitCode":1}"""))
    check(gate.previous("a","b","old"){true}=="a")
    check(gate.previous("a","a","old"){true}==null)
    check(gate.previous("bad","b","old"){it=="old"}==null)
    check(gate.previous("","b",""){false}=="b")
    val mic = LiveMicHealth(true,100)
    mic.ready()
    check(!mic.stalled(3600000))
    mic.end(3600010)
    check(mic.stalled(3608010))
    check(NovaInsets.bottomPadding(12,300,20)==300)
    check(NovaInsets.bottomPadding(12,0,20)==20)
    println("Review gate checks passed")
}
