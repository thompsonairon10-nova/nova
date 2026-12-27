package com.nova.agent

fun main() {
    val echoes = NovaTerminalEchoSuppressor(windowMs = 30, maxEntriesPerSession = 2)
    echoes.remember("powers", "  hello  ", 100)
    check(echoes.shouldSuppress("powers", "hello", 101))
    check(echoes.shouldSuppress("powers", "hello", 102)) // repeat mirror frame
    check(!echoes.shouldSuppress("shell", "hello", 102)) // isolated by session
    check(!echoes.shouldSuppress("powers", "hello", 130)) // expired
    echoes.remember("powers", "failed send", 150)
    echoes.forget("powers", "failed send")
    check(!echoes.shouldSuppress("powers", "failed send", 151))

    echoes.remember("powers", "first", 200)
    echoes.remember("powers", "second", 201)
    echoes.remember("powers", "third", 202)
    check(!echoes.shouldSuppress("powers", "first", 203)) // bounded history
    check(echoes.shouldSuppress("powers", "third", 203))
    echoes.clear("powers")
    check(!echoes.shouldSuppress("powers", "third", 204))
    println("Terminal echo suppression fixture passed")
}
