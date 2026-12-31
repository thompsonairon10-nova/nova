package com.nova.agent

fun main() {
    val meter = LiveInputMeter()
    check(meter.height(4,0) == 0.15f)
    meter.sample(30f,1)
    check(meter.height(4,1) == 1f)
    meter.sample(-10f,2)
    check(meter.height(3,2) == 1f && meter.height(4,2) == 0.15f)
    meter.sample(Float.NaN,3)
    check(meter.height(3,3) == 1f)
    check(meter.height(3,453) == 0.15f)
    meter.sample(5f,454)
    check(meter.height(2,454) == 0.15f && meter.height(4,454) in 0.5f..0.6f)
    meter.reset()
    check((0..4).all { meter.height(it,455) == 0.15f })
    println("Meter checks passed")
}
