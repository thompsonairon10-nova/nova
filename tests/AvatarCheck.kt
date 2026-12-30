package com.nova.agent
fun main(){
 val cases = listOf(
 Triple(false,"","idle"),Triple(true,"","chat"),Triple(true,"thinking","chat"),
 Triple(true,"run_command","work"),Triple(false,"terminal","work"),
 Triple(true,"write_file","work"),Triple(true,"compiling Kotlin","work"),
 Triple(true,"debug_run terminal","debug"),Triple(true,"diagnosing failed tests","debug"),
 Triple(true,"repair_skill","debug"),Triple(true,"editing code","work"))
 for((busy,step,want) in cases){
  check(NovaAvatarMode.choose(false,busy,step)==want){step}
  check(NovaAvatarMode.choose(true,busy,step)=="chat")
 }
 check(NovaAvatarMode.level(0.0)==0f)
 check(NovaAvatarMode.level(120.0)==0f)
 check(NovaAvatarMode.level(3000.0) in 0.45f..0.55f)
 check(NovaAvatarMode.level(32768.0)==1f)
 println("26 mode and audio checks passed")
}
