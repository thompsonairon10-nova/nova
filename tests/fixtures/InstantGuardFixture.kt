// Instant phone commands and screen guards, host-side.
// Run: InstantGuardFixture

package com.nova.agent

private var failures = 0
private var checks = 0

private fun ok(cond: Boolean, label: String) {
    checks++
    if (cond) println("  PASS  $label")
    else {
        failures++
        println("  FAIL  $label")
    }
}

fun main() {
    val flashOn = NovaInstantPhone.match("turn on the flashlight")
    ok(flashOn == NovaInstantPhone.Command.Flashlight(true), "natural flashlight on")
    val flashOff = NovaInstantPhone.match("Hey Nova, turn off the torch")
    ok(flashOff == NovaInstantPhone.Command.Flashlight(false), "wake-prefixed flashlight off")
    ok(NovaInstantPhone.match("flashlight on") == NovaInstantPhone.Command.Flashlight(true), "bare flashlight on")
    ok(NovaInstantPhone.match("set a timer for 10 minutes") == NovaInstantPhone.Command.Timer(600), "timer minutes")
    ok(NovaInstantPhone.match("timer for 30 seconds") == NovaInstantPhone.Command.Timer(30), "timer seconds")
    ok(NovaInstantPhone.match("volume 40") == NovaInstantPhone.Command.Volume(40), "volume percent")
    ok(NovaInstantPhone.match("what's my battery") == NovaInstantPhone.Command.Battery, "battery question")
    ok(NovaInstantPhone.match("what time is it") == NovaInstantPhone.Command.Time, "time question")
    ok(NovaInstantPhone.match("mute") == NovaInstantPhone.Command.Mute, "mute")
    ok(NovaInstantPhone.match("unmute") == NovaInstantPhone.Command.Unmute, "unmute")
    ok(NovaInstantPhone.match("brightness 40") == NovaInstantPhone.Command.Brightness(40), "brightness percent")
    ok(NovaInstantPhone.match("set an alarm for 7:30 am") == NovaInstantPhone.Command.Alarm(7, 30), "morning alarm")
    ok(NovaInstantPhone.match("wake me at 7 pm") == NovaInstantPhone.Command.Alarm(19, 0), "evening alarm")
    ok(NovaInstantPhone.match("pause") == NovaInstantPhone.Command.Media("pause"), "pause music")
    ok(NovaInstantPhone.match("next song") == NovaInstantPhone.Command.Media("next"), "next song")
    ok(NovaInstantPhone.match("lock my phone") == NovaInstantPhone.Command.Lock, "lock phone")
    ok(NovaInstantPhone.match("hello") == NovaInstantPhone.Command.Hello, "hello")
    ok(NovaInstantPhone.match("thank you") == NovaInstantPhone.Command.Thanks, "thanks")
    ok(NovaInstantPhone.match("who are you") == NovaInstantPhone.Command.Who, "who are you")
    ok(NovaInstantPhone.match("stop talking") == NovaInstantPhone.Command.Hush, "stop talking")
    ok(NovaInstantPhone.match("hello open settings") == null, "compound hello stays with the brain")
    ok(NovaInstantPhone.match("turn on the flashlight and open settings") == null, "compound ask stays with the brain")
    ok(NovaInstantPhone.match("open battery settings") == null, "battery settings is not a battery read")
    ok(NovaInstantPhone.match("volume 140") == null, "out-of-range volume is not claimed")
    ok(NovaInstantPhone.match("brightness 140") == null, "out-of-range brightness is not claimed")
    ok(NovaInstantPhone.match("play some jazz") == null, "a named song stays with the brain")

    val card = NovaScreenGuard.scrub("Card 4111 1111 1111 1111 expires soon")
    ok(card.contains("[card hidden]") && !card.contains("4111"), "card number hidden")
    val code = NovaScreenGuard.scrub("Your verification code is 482193")
    ok(code.contains("[code hidden]") && !code.contains("482193"), "one-time code hidden")
    ok(NovaScreenGuard.scrub("Meeting at 2026") == "Meeting at 2026", "ordinary year stays")
    ok(NovaScreenGuard.sensitivePackage("com.chase.sig.android"), "bank package refused")
    ok(NovaScreenGuard.sensitivePackage("com.x8bit.bitwarden"), "password package refused")
    ok(!NovaScreenGuard.sensitivePackage("com.android.settings"), "settings package allowed")
    ok(!NovaScreenGuard.sensitivePackage(null), "missing package is not treated as sensitive")

    println("INSTANT GUARD: ${checks - failures}/$checks passed")
    if (failures != 0) kotlin.system.exitProcess(1)
}
