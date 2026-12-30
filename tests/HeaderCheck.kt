package com.nova.agent
fun main() {
 val held=NovaUnderLogo.gapLine("", "Editing · file", true, "Thinking")
 check(held=="Editing · file")
 check(NovaUnderLogo.zoneLine(held,held,true,false)==held)
 for (line in listOf(held,"Editing ; file","Editing: file","Editing file","  Editing · file","Writing code","Running terminal command")) {
   for (voice in listOf(false,true)) for(stream in listOf(false,true)) for(tool in listOf(false,true)){
     check(NovaAvatarMode.choose(voice,true,"",true,stream,false,line,tool)=="work"){line}
   }
 }
 check(NovaAvatarMode.choose(true,true,"",streaming=true,editing=true)=="work")
 check(NovaAvatarMode.choose(true,true,"",visibleTool=true,visibleLine="Applying changes")=="work")
 check(NovaAvatarMode.choose(true,true,"",visibleLine="Debugging code",visibleTool=true)=="work")
 check(NovaAvatarMode.choose(false,true,"",visibleLine="Thinking",thinking=true)=="thinking")
 check(NovaAvatarMode.choose(false,true,"",streaming=true)=="chat")
 check(NovaAvatarMode.choose(false,false,"")=="idle")
 println("64 editing, label and state transition checks passed")
}
