package com.nova.agent
fun main() {
    for (speech in listOf(false,true)) {
        for (label in listOf("Designing", "Edit logo", "generate_image", "Painting", "editing a photo", "creating mockups")) {
            check(NovaAvatarMode.choose(speech,true,label,editing=true)=="paint") { label }
        }
        check(NovaAvatarMode.choose(speech,true,"Editing file",target="icon.svg")=="paint")
        check(NovaAvatarMode.choose(speech,true,"Editing file",target="main.kt")=="work")
        check(NovaAvatarMode.choose(speech,true,"Debugging UI")=="work")
        check(NovaAvatarMode.choose(speech,true,"",visibleLine="Editing file",heldDesign=true)=="paint")
    }
    check(NovaAvatarMode.choose(false,false,"",heldDesign=true)=="idle")
    println("21 painting checks passed")
}
