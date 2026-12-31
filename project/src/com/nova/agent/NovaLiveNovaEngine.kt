package com.nova.agent

import android.media.AudioManager
import android.content.Context
import android.content.Intent
import android.os.*
import android.speech.*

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
    @Volatile private var enabled=true
    private var offline=false
    private val once=(ctx as? NovaLiveService)?.oneQuestion==true
    private var retries=0
    private val progressLock=Any()
    private var progressWorker=false
    private var progressPending=""
    private var progressLast=""
    private var recognizer:SpeechRecognizer?=null
    private fun sameChat()=NovaChat.activeChat().optString("id")==chat
    private fun status(s:String){ NovaLiveService.instance?.localStatus(s) }

    override fun createOffer():String {
        check(chat.isNotEmpty()) { "Open a conversation first." }
        offline=Build.VERSION.SDK_INT>=31 && runCatching {
            SpeechRecognizer.isOnDeviceRecognitionAvailable(ctx)
        }.getOrDefault(false)
        check(offline || SpeechRecognizer.isRecognitionAvailable(ctx)) {
            "Enable a speech recognition service in Android Settings and try again."
        }
        return "nova-local"
    }
    override fun setRemoteAnswer(sdp:String) {}
    override fun sendDataChannel(text:String) {}
    override fun setMicEnabled(enabled:Boolean) {
        this.enabled=enabled
        if(!enabled){gate.mute();releaseMic()} else schedule(0)
    }
    private val audio=ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val clock get()=SystemClock.elapsedRealtime()
    private var health:LiveMicHealth?=null
    private val recovery = MicRetry()
    private var waiting=false
    private fun blocked()=audio.mode!=AudioManager.MODE_NORMAL || audio.isMicrophoneMute
    private val monitor=object:Runnable {
        override fun run(){
            if(!enabled || gate.phase!=Phase.LISTEN) return
            when {
                blocked() -> pauseForCall()
                health?.stalled(clock)==true -> recover(gate.ticket)
                else -> main.postDelayed(this,500)
            }
        }
    }
    private fun pauseForCall(){
        gate.mute()
        releaseMic()
        if(!waiting) status("Live — waiting for call or microphone mute to end")
        waiting=true
        recovery.reset()
        schedule(750)
    }
    private fun recover(id:Long){
        if(!enabled || !gate.current(id) || gate.phase!=Phase.LISTEN) return
        if(blocked()){pauseForCall();return}
        val delay = recovery.retry()
        if(delay == null){
            NovaRepairHistory.record("microphone",false)
            inputError(id,"Microphone busy. Close other recording apps and try again.")
            return
        }
        gate.mute()
        releaseMic()
        status("Live — reopening microphone")
        schedule(delay)
    }
    private fun releaseMic(){
        main.removeCallbacks(monitor)
        health=null
        NovaLiveService.instance?.meter?.reset()
        val r=recognizer
        recognizer=null
        runCatching { r?.cancel() }
        runCatching { r?.destroy() }
        NovaLiveService.instance?.interim=""
    }
    override fun truncateResponse(){
        if(gate.phase==Phase.SPEAK || synchronized(progressLock){progressWorker}) NovaVoiceStack.stopPlayback()
    }
    override fun close(){
        val talking=gate.phase==Phase.SPEAK || synchronized(progressLock){progressWorker}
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
            if(blocked()){pauseForCall();return@postDelayed}
            if(waiting){waiting=false;retries=0;schedule(600);return@postDelayed}
            val id=gate.listen()
            if(id<0) return@postDelayed
            health=LiveMicHealth(true,clock)
            main.postDelayed(monitor,500)
            status("Live — opening microphone")
            try { androidEar(id) }
            catch(e:SecurityException){ inputError(id,"Microphone permission unavailable") }
            catch(e:Exception){ recover(id) }
        },delay)
    }
    private fun inputError(id:Long,reason:String){
        if(!gate.move(id,Phase.LISTEN,Phase.IDLE)) return
        releaseMic()
        fail(reason)
    }
    private fun androidEar(id:Long){
        val r=if(offline && Build.VERSION.SDK_INT>=31)
            SpeechRecognizer.createOnDeviceSpeechRecognizer(ctx)
        else SpeechRecognizer.createSpeechRecognizer(ctx)
        recognizer=r
        r.setRecognitionListener(object:RecognitionListener{
            override fun onReadyForSpeech(params:Bundle?){ if(gate.current(id) && gate.phase==Phase.LISTEN && recognizer===r) {
                health?.ready()
                status("Live — listening")
            } }
            override fun onBeginningOfSpeech(){ if(gate.current(id)) health?.speech(clock) }
            override fun onRmsChanged(rmsdB:Float){
                if(recognizer===r && gate.current(id) && gate.phase==Phase.LISTEN)
                    { health?.ready()
                      NovaLiveService.instance?.meter?.sample(rmsdB,clock) }
            }
            override fun onBufferReceived(buffer:ByteArray?){}
            override fun onEndOfSpeech(){ if(gate.current(id)) health?.end(clock) }
            override fun onPartialResults(partialResults:Bundle?){
                if(gate.current(id) && gate.phase==Phase.LISTEN && recognizer===r)
                    NovaLiveService.instance?.interim=partialResults?.getStringArrayList(
                        SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
            }
            override fun onEvent(eventType:Int,params:Bundle?){}
            override fun onError(error:Int){
                if(!gate.current(id) || gate.phase!=Phase.LISTEN) return
                if(blocked() || error==SpeechRecognizer.ERROR_AUDIO || error==SpeechRecognizer.ERROR_RECOGNIZER_BUSY){recover(id);return}
                val quiet=error==SpeechRecognizer.ERROR_NO_MATCH || error==SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                if(quiet) recovery.reset()
                if(quiet && once){
                    inputError(id,"No words recognized. Check microphone access and tap the mic again.")
                    return
                }
                if(quiet){
                    if(gate.move(id,Phase.LISTEN,Phase.IDLE)){
                        releaseMic()
                        schedule(if(quiet) 300L else 900L)
                    }
                } else if(offline && error in listOf(12,13) && SpeechRecognizer.isRecognitionAvailable(ctx)){
                    offline=false
                    gate.mute()
                    releaseMic()
                    schedule()
                } else inputError(id,when(error){
                    SpeechRecognizer.ERROR_NETWORK,SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Speech recognition needs internet. Check your connection or install English offline speech."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        "Allow microphone access in Settings → Apps → Nova → Permissions."
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Microphone busy. Close other recording apps and try again."
                    else -> "Check the English speech language and microphone in Android Settings, then retry."
                })
            }
            override fun onResults(results:Bundle?){
                if(gate.current(id) && gate.phase==Phase.LISTEN && blocked()){pauseForCall();return}
                if(!gate.move(id,Phase.LISTEN,Phase.HEAR)) return
                releaseMic()
                retries=0
                submit(id,results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty())
            }
        })
        r.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE,"en-US")
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true)
            .putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,offline))
    }
    private fun submit(id:Long,raw:String){
        if(!gate.move(id,Phase.HEAR,Phase.WAIT)) return
        if(!sameChat()){fail("Conversation changed. Restart Live.");return}
        val text=raw.trim()
        if(text.isNotEmpty() && recovery.transcribed())
            NovaRepairHistory.record("microphone",true)
        if(once){
            NovaLiveService.stop(ctx)
            if(text.isEmpty()) NovaChat.surfaceNote("No words recognized. Tap the mic and try again.")
            else if(sameChat()) NovaChat.sendUser(text)
            return
        }
        if(text.isEmpty()){resume(id,Phase.WAIT);return}
        if(NovaChat.visibleChatBusy()){
            NovaChat.surfaceNote("Live skipped a turn while the chat was busy. Please repeat it.")
            resume(id,Phase.WAIT);return
        }
        val start=NovaChat.messages().length()
        synchronized(progressLock) { progressPending=""; progressLast="" }
        status("Live — thinking")
        try { NovaChat.sendUser(text) } catch(_:Exception){fail("Could not submit the voice message.");return}
        val messages=NovaChat.messages()
        val owner=(start until messages.length()).mapNotNull { messages.optJSONObject(it) }
            .firstOrNull { it.optString("kind")=="user" }?.optString("id").orEmpty()
        if(owner.isEmpty()){resume(id,Phase.WAIT);return}
        waitForReply(id,owner,start,SystemClock.elapsedRealtime()+LiveReplyWaitPolicy.IDLE_TIMEOUT_MS)
    }
    private fun waitForReply(id:Long,owner:String,start:Int,until:Long){
        main.postDelayed({
            if(!gate.current(id)) return@postDelayed
            if(!sameChat()){fail("Conversation changed. Restart Live.");return@postDelayed}
            if(NovaChat.visibleChatBusy()) narrateProgress(id)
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
                else -> {
                    val now=SystemClock.elapsedRealtime()
                    val deadline=LiveReplyWaitPolicy.deadline(now,until,NovaChat.visibleChatBusy())
                    if(deadline==null){
                        NovaChat.surfaceNote("Live did not receive a final reply. Check the chat for updates.")
                        resume(id,Phase.WAIT)
                    } else waitForReply(id,owner,start,deadline)
                }
            }
        },250)
    }
    private fun narrateProgress(id:Long){
        val line=runCatching {
            NovaChat.zoneStepFor(chat)?.let { NovaStepsView.stepLineText(it.toJson()).trim() }.orEmpty()
        }.getOrDefault("")
        if(line.isBlank() || !enabled) return
        val launch=synchronized(progressLock) {
            if(line!=progressLast) progressPending=line
            if(progressWorker || progressPending.isBlank()) false else { progressWorker=true; true }
        }
        if(!launch) return
        Thread({
            while(gate.current(id) && gate.phase==Phase.WAIT) {
                val next=synchronized(progressLock) {
                    val value=progressPending
                    if(value.isNotBlank()) progressLast=value
                    progressPending=""
                    if(value.isBlank()) progressWorker=false
                    value
                }
                if(next.isBlank()) return@Thread
                try {
                    NovaVoiceStack.speakLive(ctx,"I'm working on it. $next.") {
                        gate.current(id) && gate.phase==Phase.WAIT && enabled
                    }
                } catch (_:Exception) { }
            }
            synchronized(progressLock) { progressWorker=false; progressPending="" }
        },"NovaLiveProgress").apply { isDaemon=true; start() }
    }
    private fun speak(id:Long,reply:String){
        if(!gate.move(id,Phase.WAIT,Phase.SPEAK)) return
        try { NovaVoiceStack.stopPlayback() } catch (_:Exception) { }
        status("Live — speaking")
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
