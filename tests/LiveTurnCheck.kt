package com.nova.agent
import com.nova.agent.LiveTurnGate.Phase
fun main(){
 val gate=LiveTurnGate()
 repeat(3){
  val id=gate.listen()
  check(id>0 && gate.listen()<0)
  check(gate.move(id,Phase.LISTEN,Phase.HEAR))
  check(!gate.move(id,Phase.LISTEN,Phase.HEAR))
  check(gate.move(id,Phase.HEAR,Phase.WAIT))
  check(gate.move(id,Phase.WAIT,Phase.SPEAK))
  check(gate.listen()<0)
  check(gate.move(id,Phase.SPEAK,Phase.IDLE))
 }
 val old=gate.listen()
 gate.mute()
 check(!gate.current(old))
 val fresh=gate.listen()
 check(!gate.move(old,Phase.LISTEN,Phase.HEAR))
 check(gate.move(fresh,Phase.LISTEN,Phase.HEAR))
 gate.mute()
 check(!gate.current(fresh))
 val rows=listOf("0" to "nova","1" to "user","2" to "note","3" to "nova")
 check(gate.replyIndex("1",rows)==3)
 check(gate.replyIndex("1",rows.take(3))<0)
 check(gate.replyIndex("1",rows+("4" to "user"))<0)
 check(gate.replyIndex("missing",rows)<0)
 val closing=gate.listen()
 gate.close()
 check(!gate.current(closing) && gate.listen()<0)
 val vad=NovaLiveAudio.Vad()
 val quiet=ByteArray(2048)
 val loud=ByteArray(2048){if(it%2==0)0 else 8}
 vad.accept(loud)
 repeat(13){vad.accept(quiet)}
 check(vad.lastSegment.isEmpty())
 repeat(8){vad.accept(loud)}
 repeat(13){vad.accept(quiet)}
 check(vad.lastSegment.size==21*2048)
 val wav=NovaLiveAudio.wavBytes(vad.lastSegment)
 check(wav.size==44+21*2048 && String(wav,0,4)=="RIFF")
 println("PASS: three hands-free cycles, overlap, mute, late callbacks, reply identity, hang-up, noise rejection, voice segmentation and WAV")
}
