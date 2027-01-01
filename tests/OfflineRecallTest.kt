package com.nova.agent

fun main() {
    val notes = sequenceOf("automobile repair", "compile failure", "password: car", "phone microphone")
    check(NovaOfflineRecall.brief("fix car", notes).endsWith("[\"automobile repair\"]"))
    check("compile failure" in NovaOfflineRecall.brief("build error", notes))
    check("phone microphone" in NovaOfflineRecall.brief("handset mic", notes))
    check(NovaOfflineRecall.brief("pizza", notes).isEmpty())
    check(NovaOfflineRecall.brief("car", emptySequence()).isEmpty())
    println("Offline recall checks passed")
}
