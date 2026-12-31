package com.nova.agent
fun main(){
 val first=LiveReplyWaitPolicy.IDLE_TIMEOUT_MS
 check(first==1_800_000L)
 check(LiveReplyWaitPolicy.deadline(first+1,first,true)==first+1+300_000L)
 check(LiveReplyWaitPolicy.deadline(first+3_600_000L,first,true)==first+3_900_000L)
 check(LiveReplyWaitPolicy.deadline(first+1,first,false)==null)
 check(LiveReplyWaitPolicy.deadline(first-1,first,false)==first)
 println("live reply wait policy: active chat tasks have no voice timeout")
}
