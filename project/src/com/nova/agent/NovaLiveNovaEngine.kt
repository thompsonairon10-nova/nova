package com.nova.agent

import android.media.AudioManager
import android.content.Context
import android.content.Intent
import android.os.*
import android.speech.*

import com.nova.agent.LiveTurnGate.Phase

/** Local, hands-free turn taking. NovaChat alone persists both sides of the turn.
 * Local capture and Android speech recognition both monitor playback. */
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
    private var lastReport=0L
    private var busySince=0L
    @Volatile private var ownerTalking=false
    private var progressWorker=false
    private var progressLast=""
    private var recognizer:SpeechRecognizer?=null
    private fun sameChat()=NovaChat.activeChat().optString("id")==chat
    private fun status(s:String){ NovaLiveService.instance?.localStatus(s) }

    private var local = NovaVoiceStack.record(ctx).hearReady
    private var capture:NovaLiveAudio.Capture?=null
    private var spoken=""
    private var outputWords = ""

    // Keep the same recognizer through the cut so the opening words are retained.
    private fun armSpeech(id: Long, text: String) {
        outputWords = text
        if (once || !enabled || !gate.current(id) || capture != null || recognizer != null ||
            gate.phase !in listOf(Phase.WAIT, Phase.SPEAK) || blocked()) return
        try {
            androidEar(id)
            main.removeCallbacks(monitor)
            main.postDelayed(monitor,500)
        } catch (_: Exception) { retrySpeechEar(id) }
    }

    private fun retrySpeechEar(id: Long) {
        releaseMic()
        main.postDelayed({
            if (gate.current(id) && enabled && (gate.phase == Phase.SPEAK || gate.phase == Phase.WAIT))
                armSpeech(id, outputWords)
        }, 450L)
    }

    private fun acceptOverlap(id: Long, words: String, final: Boolean): Boolean {
        if (!enabled || !gate.current(id) || blocked()) return false
        if (gate.phase == Phase.LISTEN) return true
        if (gate.phase != Phase.SPEAK && gate.phase != Phase.WAIT) return false
        if (!LiveOverlap.owner(words, outputWords, final)) return false
        NovaRealtimeClient.onBargeIn()
        return gate.phase == Phase.LISTEN && gate.current(id)
    }

    private var readingAsk=""
    private var heardAsk=""
    private fun currentAsk():NovaGate.PendingAsk? {
        val ask=NovaGate.pending.firstOrNull() ?: return null
        val rows=NovaChat.messages()
        val prompt=NovaGate.approvalRequestText(ask.label)
        return ask.takeIf { (rows.length()-1 downTo maxOf(0,rows.length()-32)).any { i ->
            val row=rows.optJSONObject(i)
            row?.optString("kind")=="nova" && row.optString("text")==prompt && row.optString("liveApprovalId")==ask.id && ask.latch.count>0
        } }
    }
    // Consume final chat rows in order, including results from earlier jobs.
    private val inbox = NovaVoiceInbox(NovaChat.messages())
    private fun nextReply(owner: String? = null): String? {
        val reply = inbox.next(NovaChat.messages(), owner) ?: return null
        inbox.delivered(reply)
        return reply.text
    }
    private val prompts=object:Runnable {
        override fun run(){
            if(gate.phase==Phase.CLOSED || once) return
            main.postDelayed(this,500)
            if(!enabled || !sameChat() || readingAsk.isNotEmpty() || NovaMouth.active!=null) return
            if(ownerTalking || sending || gate.phase==Phase.HEAR || gate.phase==Phase.SPEAK) return
            val ask=currentAsk() ?: run {
                if(gate.phase==Phase.LISTEN && NovaLiveService.instance?.interim.isNullOrBlank()){
                    val reply=nextReply()
                    if(reply!=null){
                        val id=gate.ticket
                        if(gate.move(id,Phase.LISTEN,Phase.WAIT)){
                            if(capture==null) releaseMic()
                            speak(id,reply)
                        }
                        return
                    }
                }
                narrateProgress()
                return
            }
            if(heardAsk==ask.id) return
            if(gate.phase==Phase.LISTEN && capture==null){
                gate.mute()
                releaseMic()
            }
            readingAsk=ask.id
            if (gate.phase==Phase.IDLE) {
                val lease=gate.listen()
                gate.move(lease,Phase.LISTEN,Phase.WAIT)
            }
            armSpeech(gate.ticket, "Please confirm. "+ask.label+". Say yes for this time or no to decline.")
            val token=generation
            Thread({
                val ok=runCatching {
                    NovaVoiceStack.speakLive(ctx,"Please confirm. "+ask.label+". Say yes for this time or no to decline."){
                        enabled && gate.phase!=Phase.CLOSED && token==generation && NovaGate.pending.firstOrNull()===ask
                    }
                }.getOrDefault(false)
                main.post {
                    readingAsk=""
                    if(enabled && gate.phase==Phase.IDLE) schedule(0)
                    if(enabled && token==generation && !local && gate.phase==Phase.WAIT) resume(gate.ticket,Phase.WAIT)
                    if(ok && enabled && token==generation && currentAsk()===ask) heardAsk=ask.id
                }
            },"LiveReadback").start()
        }
    }
    private var sending=false
    private var streamFailed=false
    private var silenced=false
    @Volatile private var generation=0L
    private fun openLocal(id:Long){
        val vad=NovaLiveAudio.Vad(endpointMs=700)
        val interruption=NovaLiveAudio.Interruption()
        var voiced=0
        var held=false
        var overVoice=false
        var cut=false
        var pending=false
        lateinit var mic:NovaLiveAudio.Capture
        mic=NovaLiveAudio.Capture(blockBytes=1024, failed={ main.post {
            if(capture===mic && gate.current(id)){
                local=false
                releaseMic()
                if(gate.phase==Phase.LISTEN) recover(id) else armSpeech(id, outputWords)
            }
        } }) { bytes ->
            if(!pending && enabled && gate.current(id)){
                val rms=NovaLiveAudio.rmsPcm16(bytes)
                main.post { if(capture===mic && enabled) NovaLiveService.instance?.meter?.sample(rms/180f,clock) }
                val playing=NovaMouth.active!=null
                // Without hardware AEC, require a louder onset and confirm continued
                // speech after the speaker pauses. Never discard the entire reply window.
                if(playing && !mic.echoEnabled && !held && !cut && !vad.inSpeech() && rms < 1800){
                    vad.reset(); voiced=0; overVoice=false; interruption.reset(); ownerTalking=false
                } else {
                    if(!vad.inSpeech()) overVoice=playing
                    if(overVoice) interruption.feed(rms,bytes.size/32,held && (mic.echoEnabled || NovaVoiceStack.liveHeld()))
                    if(rms >= (if(playing) 1200 else 350)) voiced+=bytes.size/32
                    val event=vad.accept(bytes,bytes.size/32)
                    ownerTalking=vad.inSpeech()
                    if(overVoice && !held && interruption.pause()){
                        held=true
                        main.post { if(capture===mic && gate.current(id)) NovaVoiceStack.holdLive(true) }
                    }
                    if(overVoice && !cut && interruption.interrupt() &&
                        (mic.echoEnabled || (NovaVoiceStack.liveHeld() && interruption.confirmedAfterPause()))){
                        cut=true
                        main.post { if(gate.current(id) && capture===mic) NovaRealtimeClient.onBargeIn() }
                    }
                    if(event==NovaLiveAudio.VadEvent.SEGMENT_READY){
                        val pcm=vad.lastSegment
                        if(pcm.isNotEmpty() && (if(overVoice) cut else voiced>=128)){
                            pending=true
                            main.post {
                                if(capture===mic && gate.current(id) && enabled){
                                    if(gate.phase!=Phase.LISTEN) truncateResponse()
                                    if(gate.move(id,Phase.LISTEN,Phase.HEAR)){
                                        releaseMic()
                                        status("Live — transcribing")
                                        Thread({
                                            val words=runCatching {
                                                val wav=java.io.File.createTempFile("turn",".wav",ctx.cacheDir)
                                                try {
                                                    wav.writeBytes(NovaLiveAudio.wavBytes(pcm))
                                                    NovaClipRetry.transcribe(wav, { enabled && gate.current(id) }) {
                                                        NovaVoiceStack.transcribe(ctx,it)
                                                    }
                                                } finally { wav.delete() }
                                            }.getOrNull()
                                            main.post transcript@{
                                                if(gate.current(id) && enabled){
                                                    if(words==null){
                                                        if (once) {
                                                            fail("Whisper could not transcribe this recording after two attempts.")
                                                            return@transcript
                                                        }
                                                        local=false
                                                        NovaChat.surfaceNote("Local transcription failed. Switching to Android recognition. Please repeat that.")
                                                    }
                                                    submit(id,words.orEmpty())
                                                }
                                            }
                                        },"NovaWhisperTurn").start()
                                    }
                                }
                            }
                        }
                        if(held && !cut) main.post { if(capture===mic) NovaVoiceStack.holdLive(false) }
                        interruption.reset();held=false;voiced=0;overVoice=false;cut=false
                    }
                }
            }
        }
        capture=mic
        try { mic.start();main.removeCallbacks(monitor);main.postDelayed(monitor,500) } catch(e:Exception){mic.stop();capture=null;local=false;throw e}
    }

    override fun createOffer():String {
        check(chat.isNotEmpty()) { "Open a conversation first." }
        offline=Build.VERSION.SDK_INT>=31 && runCatching {
            SpeechRecognizer.isOnDeviceRecognitionAvailable(ctx)
        }.getOrDefault(false)
        check(local || offline || SpeechRecognizer.isRecognitionAvailable(ctx)) {
            "Enable a speech recognition service in Android Settings and try again."
        }
        if(!once) main.post(prompts)
        return "nova-local"
    }
    override fun setRemoteAnswer(sdp:String) {}
    override fun sendDataChannel(text:String) {}
    override fun setMicEnabled(enabled:Boolean) {
        this.enabled=enabled
        if(!enabled){truncateResponse();gate.mute();releaseMic()} else schedule(0)
    }
    private val audio=ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val clock get()=SystemClock.elapsedRealtime()
    private var health:LiveMicHealth?=null
    private val recovery = MicRetry()
    private var waiting=false
    private fun blocked()=audio.mode!=AudioManager.MODE_NORMAL || audio.isMicrophoneMute
    private val monitor=object:Runnable {
        override fun run(){
            if(!enabled || (gate.phase!=Phase.LISTEN && capture==null && recognizer==null)) return
            when {
                blocked() -> { if(gate.phase!=Phase.LISTEN) truncateResponse();pauseForCall() }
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
        if(capture!=null) NovaVoiceStack.holdLive(false)
        capture?.stop(); capture=null; ownerTalking=false
        health=null
        NovaLiveService.instance?.meter?.reset()
        val r=recognizer
        recognizer=null
        runCatching { r?.cancel() }
        runCatching { r?.destroy() }
        NovaLiveService.instance?.interim=""
    }
    override fun truncateResponse(){
        generation++
        silenced=true
        sending=false
        NovaVoiceStack.stopPlayback()
        val id=gate.ticket
        val phase=gate.phase
        if(phase==Phase.SPEAK || phase==Phase.WAIT){
            if(gate.move(id,phase,Phase.LISTEN)){
                if(capture==null && recognizer==null){gate.mute();schedule(0)} else {
                    status("Live — listening")
                    if (recognizer != null) {
                        health = LiveMicHealth(true,clock)
                        main.removeCallbacks(monitor)
                        main.postDelayed(monitor,500)
                    }
                }
            }
        }
    }
    override fun close(){
        val talking=gate.phase==Phase.SPEAK || progressWorker
        generation++
        gate.close()
        main.removeCallbacksAndMessages(null)
        releaseMic()
        if(talking || readingAsk.isNotEmpty() || sending) NovaVoiceStack.stopPlayback()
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
            if(local){
                try {
                    openLocal(id)
                    status("Live — listening")
                    if (once) main.postDelayed({
                        if (gate.current(id) && gate.phase == Phase.LISTEN && !ownerTalking)
                            inputError(id,"No speech detected. Check microphone access.")
                    }, 15000L)
                    return@postDelayed
                }
                catch(_:Exception){local=false}
            }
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
                if (recognizer !== r) return
                val words = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (acceptOverlap(id, words, false)) NovaLiveService.instance?.interim = words
            }
            override fun onEvent(eventType:Int,params:Bundle?){}
            override fun onError(error:Int){
                if (!gate.current(id) || recognizer !== r) return
                if (gate.phase == Phase.WAIT || gate.phase == Phase.SPEAK) {
                    if (offline && error in listOf(12,13)) offline=false
                    if (error == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) { releaseMic(); fail("Allow microphone access in Android Settings."); return }
                    retrySpeechEar(id)
                    return
                }
                if (gate.phase != Phase.LISTEN) return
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
                if (recognizer !== r || !gate.current(id)) return
                if (blocked()) { if(gate.phase!=Phase.LISTEN) truncateResponse(); pauseForCall(); return }
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (!acceptOverlap(id, words, true)) { retrySpeechEar(id); return }
                if(!gate.move(id,Phase.LISTEN,Phase.HEAR)) return
                releaseMic()
                retries=0
                submit(id,words)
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
            else if(sameChat()) NovaChat.sendLiveUser(text)
            return
        }
        if(text.isEmpty()){resume(id,Phase.WAIT);return}
        val command=text.lowercase().replace(Regex("""[^a-z ]"""),"").trim().replace(Regex("""\s+""")," ")
        if(Regex("""(?:nova )?(?:please )?(?:(?:(?:send|take|bring) me |go )?back to (?:the |my )?(?:messages|chat)|end (?:the |this )?(?:call|voice mode)|hang up)(?: please)?""").matches(command)){
            NovaChat.appendMessage("user",text,org.json.JSONObject().put("live",true),chat)
            NovaLiveService.stop(ctx)
            return
        }
        val decision=NovaGate.parseDecision(text)
        if(decision!=null && NovaGate.pending.isNotEmpty()){
            val ask=currentAsk()
            NovaChat.appendMessage("user",text,org.json.JSONObject().put("live",true),chat)
            if(ask!=null && (decision=="deny" || (heardAsk==ask.id && decision=="once"))){
                NovaGate.answer(ask.id,decision)
                heardAsk=""
            } else {
                NovaChat.surfaceNote("No approval recorded. After the spoken request, say yes for this action or no to decline.")
            }
            resume(id,Phase.WAIT)
            return
        }
        generation++; spoken="";streamFailed=false;sending=false;silenced=false
        if(local) runCatching { openLocal(id) }
        val previousOwner=inbox.latestOwner(NovaChat.messages())
        busySince=clock
        progressLast=""
        status("Live — thinking")
        try { NovaChat.sendLiveUser(text) } catch(_:Exception){fail("Could not submit the voice message.");return}
        val owner=inbox.latestOwner(NovaChat.messages())
        if(owner.isEmpty() || owner==previousOwner){resume(id,Phase.WAIT);return}
        waitForReply(id,owner,SystemClock.elapsedRealtime()+LiveReplyWaitPolicy.IDLE_TIMEOUT_MS)
    }
    private fun waitForReply(id:Long,owner:String,until:Long){
        val epoch=generation
        main.postDelayed({
            if(!gate.current(id) || gate.phase!=Phase.WAIT || silenced || epoch!=generation) return@postDelayed
            if(!sameChat()){fail("Conversation changed. Restart Live.");return@postDelayed}
            if (inbox.latestOwner(NovaChat.messages()) != owner) {
                resume(id, Phase.WAIT)
                return@postDelayed
            }
            if(NovaChat.visibleChatBusy() && !sending && !streamFailed && NovaGate.pending.isEmpty() && NovaTurnRegistry.runningTurnsFor(chat).size==1){
                val preview=NovaCodeDisplayPolicy.streamingText(NovaChat.streamingText).toString().trimStart()
                if(preview.startsWith(spoken)){
                    val rest=preview.drop(spoken.length)
                    val end=Regex("""[.!?]\s+""").find(rest)
                    if(end!=null && !rest.contains("```")){
                        val part=rest.take(end.range.last+1)
                        val token=generation
                        sending=true
                        armSpeech(id,part)
                        status("Live — speaking")
                        Thread({
                            val ok=runCatching { NovaVoiceStack.speakLive(ctx,part){
                                gate.current(id) && generation==token && enabled
                            } }.getOrDefault(false)
                            main.post {
                                if(gate.current(id) && generation==token){
                                    if(ok) spoken+=part else streamFailed=true
                                    sending=false
                                    status("Live — thinking")
                                }
                            }
                        },"LiveSentence").start()
                    }
                }
            }
            val answer=if(!sending && !ownerTalking && readingAsk.isBlank() && currentAsk()==null) nextReply(owner) else null
            when {
                answer!=null -> {
                    val remaining=answer.trimStart().removePrefix(spoken.trimEnd()).trim()
                    if(remaining.isEmpty()) resume(id,Phase.WAIT) else speak(id,remaining)
                }
                else -> {
                    val now=SystemClock.elapsedRealtime()
                    val deadline=LiveReplyWaitPolicy.deadline(now,until,NovaChat.visibleChatBusy())
                    if(deadline==null){
                        NovaChat.surfaceNote("Live did not receive a final reply. Check the chat for updates.")
                        resume(id,Phase.WAIT)
                    } else waitForReply(id,owner,deadline)
                }
            }
        },250)
    }
    // Poll the current job even after the original voice turn has ended.
    // Speak only known activity categories, never file paths or tool arguments.
    private fun narrateProgress(){
        if(!NovaChat.visibleChatBusy()){
            busySince=0L
            progressLast=""
            return
        }
        if(busySince==0L) busySince=clock
        if(progressWorker || sending || ownerTalking || NovaGate.pending.isNotEmpty() ||
            NovaChat.streamingText.isNotBlank() || clock-lastReport<5000L ||
            (gate.phase!=Phase.WAIT && !(gate.phase==Phase.LISTEN && capture!=null)) ||
            NovaLiveService.instance?.interim.orEmpty().isNotBlank()) return
        val line=NovaChat.zoneStepFor(chat)?.let {
            NovaStepsView.stepLineText(it.toJson()).trim().lowercase()
        }.orEmpty()
        val report=when {
            line.isEmpty() && (clock-busySince<2200 || progressLast.isNotEmpty()) -> return
            line.isEmpty() -> "I'm thinking through your request."
            NovaAvatarMode.designing(line) -> "I'm working on your design."
            "debug" in line || "diagnos" in line -> "I'm tracking down the problem."
            "test" in line -> "I'm running the tests."
            "build" in line || "compil" in line -> "I'm building the project."
            "search" in line -> "I'm looking that up."
            "edit" in line || "patch" in line -> "I'm making the changes."
            "terminal" in line || "command" in line -> "I'm running the command."
            "read" in line -> "I'm reading the file."
            else -> "I'm working on your request."
        }
        if(report==progressLast) return
        val token=generation
        val id=gate.ticket
        progressWorker=true
        armSpeech(id,report)
        lastReport=clock
        Thread({
            val played=runCatching {
                NovaVoiceStack.speakLive(ctx,report){
                    enabled && gate.current(id) && token==generation && !ownerTalking &&
                        gate.phase!=Phase.SPEAK && NovaGate.pending.isEmpty() &&
                        sameChat() && NovaChat.visibleChatBusy() && NovaChat.streamingText.isBlank()
                }
            }.getOrDefault(false)
            main.post {
                progressWorker=false
                if(played && token==generation) progressLast=report
            }
        },"NovaLiveProgress").apply { isDaemon=true; start() }
    }
    private fun speak(id:Long,reply:String){
        if(!gate.move(id,Phase.WAIT,Phase.SPEAK)) return
        try { NovaVoiceStack.stopPlayback() } catch (_:Exception) { }
        status("Live — speaking")
        val token=generation
        armSpeech(id,reply)
        onNovaTranscript?.invoke(reply,false)
        Thread({
            val ok=runCatching {
                NovaVoiceStack.speakLive(ctx,reply){gate.current(id) && token==generation}
            }.getOrDefault(false)
            main.post {
                if(gate.current(id) && token==generation){
                    onNovaTranscript?.invoke(reply,true)
                    if(!ok) NovaChat.surfaceNote("Live could not play the ElevenLabs reply. Check voice settings.")
                    resume(id,Phase.SPEAK)
                }
            }
        },"NovaLiveSpeak").start()
    }
    private fun resume(id:Long,from:Phase){
        if(gate.move(id,from,Phase.IDLE)){
            releaseMic()
            if(enabled) schedule() else status("Live — muted")
        }
    }
}
