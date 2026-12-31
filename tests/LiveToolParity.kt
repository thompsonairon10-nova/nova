package com.nova.agent
fun main(){
    val b=NovaBrains
    val roster=b.ALL_TOOL_NAMES
    check(roster.isNotEmpty() && roster.distinct()==roster)
    val voice=NovaBrains.ToolSeat.VOICE
    check(NovaBrains.callShapeFor(true,false,false,NovaBrains.TurnClass.TALK)==NovaBrains.CallShape.VOICE)
    check(NovaBrains.callShapeFor(false,false,false,NovaBrains.TurnClass.TALK)==NovaBrains.CallShape.TALK)
    fun verify(full:Boolean, expected:List<String>){
        val oa=b.oaToolsForSeat(voice,full)
        val g=b.gToolsForSeat(voice,full)
        val first=(0 until oa.length()).map{oa.getJSONObject(it).getJSONObject("function").getString("name")}
        val second=(0 until g.length()).map{g.getJSONObject(it).getString("name")}
        check(first==expected){"OA missing ${expected-first.toSet()}, extra ${first-expected.toSet()}"}
        check(second==expected){"Gemini missing ${expected-second.toSet()}, extra ${second-expected.toSet()}"}
        check(expected.all{b.classifyToolCall(it,expected.toSet())==NovaBrains.ToolCallClass.SENT})
    }
    for(full in listOf(false,true)){
        check(b.orderedToolNamesForSeat(voice,full)==roster)
        verify(full,roster)
        b.withHeldTools(setOf("shell","sms")){verify(full,roster-listOf("shell","sms").toSet())}
    }
    check("shell" !in b.toolNamesForSeat(NovaBrains.ToolSeat.WORKER,false))
    println("PASS ${roster.size} tools across voice, full catalog, both provider formats, held exclusions and worker isolation")
}
