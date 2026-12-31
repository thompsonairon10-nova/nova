package com.nova.agent

fun main() {
    val retry = MicRetry()
    check(!retry.transcribed())
    check(List(5) { retry.retry() } == listOf(1000L,2000L,4000L,null,null))
    retry.reset()
    check(!retry.transcribed())
    check(retry.retry() == 1000L)
    check(retry.transcribed())
    check(!retry.transcribed())
    check(retry.retry() == 1000L)
    println("Mic retry checks passed")
}
