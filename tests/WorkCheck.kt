package com.nova.agent
fun main(){
 val cases=listOf("Edit", "Editing · file", "Code", "Coding", "Diff", "Reviewing diff", "Build", "Building", "Debugging", "debug_run", "Terminal", "Tool", "Tools", "Automation", "Automating", "Working")
 var tests=0
 for(label in cases) for(voice in listOf(true,false)) for(stream in listOf(true,false)){
    check(NovaAvatarMode.choose(voice,true,"",true,stream,visibleLine=label)=="work"){label}
    check(NovaAvatarMode.choose(voice,true,label,true,stream)=="work"){label}
    tests+=2
 }
 println("$tests activity priority checks passed")
}
