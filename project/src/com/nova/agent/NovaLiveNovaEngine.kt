package com.nova.agent

import android.content.Context
import android.content.Intent
import android.os.*
import android.speech.*
import java.io.File
import com.nova.agent.LiveTurnGate.Phase

/** Local, hands-free turn taking. NovaChat alone persists both sides of the turn.
 * Audio capture is suspended during thinking and playback to prevent speaker echo. */
class NovaLiveNovaEngine(private val ctx:Context): NovaRealtimeClient.Engine {
    override var onOwnerTranscript: ((String, Boolean) -> Unit)? = null
    override var onNovaTranscript: ((String, Boolean) -> Unit)? = null
    override var onInterrupted: (() -> Unit)? = null
    override var onDropped: (() -> Unit)? = null
    override var onError: ((String) -> Unit)? = null
    private val main=Handler(Looper.getMainLooper())
    private val gate=LiveTurnGate()
    private val chat=NovaChat.activeChat().optString("id")
    private var enabled=true
    private var useAndroid=false
    private var retries=0
    private var capture:NovaLiveAudio.Capture?=null
    private var recognizer:SpeechRecognizer?=null
    private fun whisper()=runCatching { NovaVoiceStack.record(ctx).hearReady }.getOrDefault(false)
    private fun sameChat()=NovaChat.activeChat().optString("id")==chat
    private fun status(s:String){ NovaLiveService.instance?.localStatus(s) }

    override fun createOffer():String {
        check(chat.isNotEmpty()) { "Open a conversation first." }
        useAndroid=Build.VERSION.SDK_INT>=31 && runCatching {
            SpeechRecognizer.isOnDeviceRecognitionAvailable(ctx)
        }.getOrDefault(false)
        if(!useAndroid && !whisper()) {
            runCatching { NovaVoiceStack.ensureSetupKicked(ctx,"live voice") }
            error("Install an offline speech language on the phone or wait for Whisper setup and retry Live.")
        }
        return "nova-local"
    }
    override fun setRemoteAnswer(sdp:String) {}
    override fun sendDataChannel(text:String) {}
    override fun setMicEnabled(enabled:Boolean) {
        this.enabled=enabled
        if(!enabled){gate.mute();releaseMic()} else schedule(0)
    }
    private fun releaseMic(){
        val r=recognizer
        recognizer=null
        runCatching { r?.cancel() }
        runCatching { r?.destroy() }
        capture?.stop()
        capture=null
    }
    override fun truncateResponse(){
        if(gate.phase==Phase.SPEAK) NovaVoiceStack.stopPlayback()
    }
    override fun close(){
        val talking=gate.phase==Phase.SPEAK
        gate.close()
        main.removeCallbacksAndMessages(null)
        releaseMic()
        if(talking) NovaVoiceStack.stopPlayback()
    }
    private fun fail(reason:String){
        if(gate.phase==Phase.CLOSED) return
        onError?.invoke(reason)
    }
    private fun schedule(delay:Long=350){
        main.postDelayed({
            if(!enabled || gate.phase!=Phase.IDLE) return@postDelayed
            if(!sameChat()){fail("Conversation changed. Start Live in the new chat.");return@postDelayed}
            val id=gate.listen()
            if(id<0) return@postDelayed
            status("Live — listening")
            try { if(useAndroid) androidEar(id) else linuxEar(id) }
            catch(e:Exception){ inputError(id,"Microphone unavailable: "+e.javaClass.simpleName) }
        },delay)
    }
    private fun inputError(id:Long,reason:String){
        if(!gate.move(id,Phase.LISTEN,Phase.IDLE)) return
        releaseMic()
        if(useAndroid && whisper()){ useAndroid=false;schedule() }
        else {
            if(useAndroid) runCatching { NovaVoiceStack.ensureSetupKicked(ctx,"live voice") }
            fail(reason)
        }
    }
    private fun androidEar(id:Long){
        check(Build.VERSION.SDK_INT>=31)
        val r=SpeechRecognizer.createOnDeviceSpeechRecognizer(ctx)
        recognizer=r
        r.setRecognitionListener(object:RecognitionListener{
            override fun onReadyForSpeech(params:Bundle?){}
            override fun onBeginningOfSpeech(){}
            override fun onRmsChanged(rmsdB:Float){}
            override fun onBufferReceived(buffer:ByteArray?){}
            override fun onEndOfSpeech(){}
            override fun onPartialResults(partialResults:Bundle?){}
            override fun onEvent(eventType:Int,params:Bundle?){}
            override fun onError(error:Int){
                if(!gate.current(id) || gate.phase!=Phase.LISTEN) return
                val quiet=error==SpeechRecognizer.ERROR_NO_MATCH || error==SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                if(quiet || (error==SpeechRecognizer.ERROR_RECOGNIZER_BUSY && ++retries<=3)){
                    if(gate.move(id,Phase.LISTEN,Phase.IDLE)){
                        releaseMic()
                        schedule(if(quiet) 300L else 900L)
                    }
                } else inputError(id,"On-device speech failed ($error). Check microphone access and the offline speech language.")
            }
            override fun onResults(results:Bundle?){
                if(!gate.move(id,Phase.LISTEN,Phase.HEAR)) return
                releaseMic()
                retries=0
                submit(id,results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty())
            }
        })
        r.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true))
    }
    private fun linuxEar(id:Long){
        val vad=NovaLiveAudio.Vad()
        val cap=NovaLiveAudio.Capture { block ->
            if(gate.current(id) && gate.phase==Phase.LISTEN &&
                vad.accept(block)==NovaLiveAudio.VadEvent.SEGMENT_READY &&
                vad.lastSegment.isNotEmpty() && gate.move(id,Phase.LISTEN,Phase.HEAR)){
                val pcm=vad.lastSegment
                main.post {
                    if(!gate.current(id)) return@post
                    releaseMic()
                    status("Live — transcribing")
                    Thread({
                        var file:File?=null
                        val text=try {
                            val wav=File.createTempFile("live-", ".wav",ctx.cacheDir)
                            file=wav
                            wav.writeBytes(NovaLiveAudio.wavBytes(pcm))
                            NovaVoiceStack.transcribe(ctx,wav)
                        } catch(_:Exception){ null } finally { file?.delete() }
                        val problem=if(text==null) runCatching { NovaVoiceStack.lastHearError(ctx) }.getOrNull() else null
                        main.post done@{
                            if(!gate.current(id)) return@done
                            if(problem!=null) fail("Whisper could not transcribe. Check voice setup.")
                            else submit(id,text.orEmpty())
                        }
                    },"NovaLiveHear").start()
                }
            }
        }
        capture=cap
        cap.start()
    }
    private fun submit(id:Long,raw:String){
        if(!gate.move(id,Phase.HEAR,Phase.WAIT)) return
        if(!sameChat()){fail("Conversation changed. Restart Live.");return}
        val text=raw.trim()
        if(text.isEmpty()){resume(id,Phase.WAIT);return}
        if(NovaChat.visibleChatBusy()){
            NovaChat.surfaceNote("Live skipped a turn while the chat was busy. Please repeat it.")
            resume(id,Phase.WAIT);return
        }
        val start=NovaChat.messages().length()
        status("Live — thinking")
        try { NovaChat.sendUser(text) } catch(_:Exception){fail("Could not submit the voice message.");return}
        val messages=NovaChat.messages()
        val owner=(start until messages.length()).mapNotNull { messages.optJSONObject(it) }
            .firstOrNull { it.optString("kind")=="user" }?.optString("id").orEmpty()
        if(owner.isEmpty()){resume(id,Phase.WAIT);return}
        waitForReply(id,owner,start,SystemClock.elapsedRealtime()+180000L)
    }
    private fun waitForReply(id:Long,owner:String,start:Int,until:Long){
        main.postDelayed({
            if(!gate.current(id)) return@postDelayed
            if(!sameChat()){fail("Conversation changed. Restart Live.");return@postDelayed}
            val m=NovaChat.messages()
            val rows=(start until m.length()).map {
                val row=m.optJSONObject(it)
                row?.optString("id").orEmpty() to row?.optString("kind").orEmpty()
            }
            val index=gate.replyIndex(owner,rows)
            val answer=if(index>=0) m.optJSONObject(start+index)?.optString("text").orEmpty() else ""
            when {
                rows.lastOrNull { it.second=="user" }?.first!=owner -> resume(id,Phase.WAIT)
                answer.isNotBlank() && !NovaChat.visibleChatBusy() -> speak(id,answer)
                SystemClock.elapsedRealtime()>=until -> {NovaChat.surfaceNote("Live timed out waiting for a reply.");resume(id,Phase.WAIT)}
                else -> waitForReply(id,owner,start,until)
            }
        },250)
    }
    private fun speak(id:Long,reply:String){
        if(!gate.move(id,Phase.WAIT,Phase.SPEAK)) return
        onNovaTranscript?.invoke(reply,false)
        Thread({
            val ok=runCatching {
                NovaVoiceStack.speakLive(ctx,reply){gate.current(id)}
            }.getOrDefault(false)
            main.post {
                if(gate.current(id)){
                    onNovaTranscript?.invoke(reply,true)
                    if(!ok) NovaChat.surfaceNote("Live could not play the ElevenLabs reply. Check voice settings.")
                    resume(id,Phase.SPEAK)
                }
            }
        },"NovaLiveSpeak").start()
    }
    private fun resume(id:Long,from:Phase){
        if(gate.move(id,from,Phase.IDLE)){
            if(enabled) schedule() else status("Live — muted")
        }
    }
}
