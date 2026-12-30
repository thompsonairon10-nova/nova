package com.nova.agent

fun main() {
    val actions=listOf("run_command","terminal","tool","Searching GitHub","reading a file",
        "tool globe","write_file","compiling Kotlin","editing code","Inspecting settings","list_dir")
    val faults=listOf("debug_run terminal","diagnosing failed tests","repair_skill","tool fixing")
    for(speaking in listOf(false,true)){
        for(action in actions) check(NovaAvatarMode.choose(speaking,true,action,true,true)=="work")
        for(fault in faults) check(NovaAvatarMode.choose(speaking,true,fault,true,true)=="work")
        check(NovaAvatarMode.choose(speaking,false,"",remote=true)=="work")
    }
    check(NovaAvatarMode.choose(false,false,"")=="idle")
    check(NovaAvatarMode.choose(false,true,"")=="thinking")
    check(NovaAvatarMode.choose(false,false,"",thinking=true)=="thinking")
    check(NovaAvatarMode.choose(false,true,"",thinking=true,streaming=true)=="chat")
    check(NovaAvatarMode.choose(true,false,"")=="chat")
    check(NovaAvatarMode.choose(true,true,"",thinking=true)=="chat")
    check(NovaAvatarMode.level(0.0)==0f)
    check(NovaAvatarMode.level(120.0)==0f)
    check(NovaAvatarMode.level(3000.0) in 0.45f..0.55f)
    check(NovaAvatarMode.level(32768.0)==1f)
    println("42 avatar mode and speech-level checks passed")
}
