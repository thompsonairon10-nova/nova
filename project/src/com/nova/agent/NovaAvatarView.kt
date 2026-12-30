package com.nova.agent

import android.content.Context
import android.graphics.*
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.os.SystemClock
import android.widget.ImageView
import java.nio.ByteOrder
import kotlin.math.sqrt

// A per-utterance envelope. Decode the existing rendered file only; never
// capture system audio. A failed decoder must not interrupt the speaker.
internal class NovaMouth {
    private val levels = FloatArray(18001)
    @Volatile var opening = 0f
    @Volatile private var stopped = false
    fun begin(path: String) {
        active = this
        Thread({
            val extractor = MediaExtractor()
            var codec: MediaCodec? = null
            try {
                extractor.setDataSource(path)
                val fmt = extractor.getTrackFormat(0)
                extractor.selectTrack(0)
                val decoder = MediaCodec.createDecoderByType(fmt.getString(MediaFormat.KEY_MIME)!!)
                codec = decoder
                decoder.configure(fmt,null,null,0)
                decoder.start()
                var end = false
                var rate = fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                var channels = fmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                val info = MediaCodec.BufferInfo()
                while (!stopped && active === this) {
                    if (!end) {
                        val id = decoder.dequeueInputBuffer(2000L)
                        if (id >= 0) {
                            val n = extractor.readSampleData(decoder.getInputBuffer(id)!!,0)
                            end = n < 0
                            decoder.queueInputBuffer(id,0,n.coerceAtLeast(0),if(end) 0L else extractor.sampleTime,
                                if(end) MediaCodec.BUFFER_FLAG_END_OF_STREAM else 0)
                            if(!end) extractor.advance()
                        }
                    }
                    val id = decoder.dequeueOutputBuffer(info,3000L)
                    if(id == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        rate = decoder.outputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        channels = decoder.outputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    }
                    if(id < 0) continue
                    if(info.size > 0) {
                        val data = decoder.getOutputBuffer(id)!!.order(ByteOrder.LITTLE_ENDIAN)
                        data.position(info.offset)
                        data.limit(info.offset+info.size)
                        val pcm = data.asShortBuffer()
                        val count = (rate*channels/100).coerceAtLeast(1)
                        var slot = (info.presentationTimeUs/10000).toInt()
                        while(pcm.hasRemaining()) {
                            val n = minOf(count,pcm.remaining())
                            var sum = 0.0
                            repeat(n) { val x=pcm.get().toDouble(); sum+=x*x }
                            if(slot in levels.indices) levels[slot] = NovaAvatarMode.level(sqrt(sum/n))
                            slot++
                        }
                        ready = true
                    }
                    decoder.releaseOutputBuffer(id,false)
                    if(info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                }
            } catch (_: Exception) {
                // Closed mouth on unavailable decoder.
            } finally {
                runCatching { codec?.release() }
                extractor.release()
            }
        }, "NovaSpeechEnvelope").start()
    }
    @Volatile private var ready = false
    fun sample(ms:Int) {
        if(!ready || stopped) return
        val i=(ms/10).coerceIn(1,levels.size-2)
        opening = (levels[i-1]+2*levels[i]+levels[i+1])/4
    }
    fun close() {
        stopped=true
        opening=0f
        if(active===this) active=null
    }
    companion object { @Volatile var active:NovaMouth?=null }
}

@Suppress("DEPRECATION")
internal class NovaAvatarView(context:Context): ImageView(context) {
    private val face by lazy { runCatching { context.assets.open("avatar-chat.png").use { BitmapFactory.decodeStream(it) } }.getOrNull() }
    private fun movie(asset:String) = runCatching { context.assets.open(asset).use { Movie.decodeStream(it) } }.getOrNull()
    private val work by lazy { movie("avatar-work.gif") }
    private val debug by lazy { movie("avatar-debug.gif") }
    private val brush=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val path=Path()
    private val src=Rect(0,0,416,416)
    private val dst=RectF()
    private var mode="idle"
    fun update(next:String) {
        if(mode==next) return
        mode=next
        setLayerType(if(next=="work" || next=="debug") LAYER_TYPE_SOFTWARE else LAYER_TYPE_NONE,null)
        contentDescription=when(next) {
            "work" -> "Nova working — open cabinet"
            "debug" -> "Nova debugging — open cabinet"
            "chat" -> "Nova chatting — open cabinet"
            else -> "Nova — her cabinet"
        }
        invalidate()
    }
    override fun onDraw(c:Canvas) {
        val speech=NovaMouth.active
        val state=if(speech!=null) "chat" else mode
        val clip=when(state) { "work"->work; "debug"->debug; else->null }
        val head=if(state=="chat") face else null
        if(clip==null && head==null) { super.onDraw(c);return }
        val size=minOf(width-paddingLeft-paddingRight,height-paddingTop-paddingBottom).toFloat()
        val checkpoint=c.save()
        c.translate((width-size)/2,paddingTop.toFloat())
        path.reset()
        path.addCircle(size/2,size/2,size/2,Path.Direction.CW)
        c.clipPath(path)
        if(clip!=null) {
            c.scale(size/clip.width(),size/clip.height())
            clip.setTime((SystemClock.uptimeMillis()%clip.duration().coerceAtLeast(1)).toInt())
            clip.draw(c,0f,0f)
        } else if(head!=null) {
            c.scale(size/416f,size/416f)
            c.drawBitmap(head,0f,0f,brush)
            val gap=(speech?.opening ?: 0f)*16f
            if(gap>0.6f) {
                // Move the original lower lip down, tapering at both corners.
                for(x in -31..31) {
                    val u=x/32f
                    val y=(266f-.082f*x-.005f*x*x).toInt()
                    val h=gap*(1-u*u)*(1-u*u)
                    val px=215+x
                    src.set(px,y,px+1,y+48)
                    dst.set(px.toFloat(),y+h,px+1f,y+48f)
                    c.drawBitmap(head,src,dst,brush)
                    brush.color=0xff451623.toInt()
                    c.drawRect(px.toFloat(),y.toFloat(),px+1f,y+h,brush)
                    if(h>4f) {
                        brush.color=0xffedcaba.toInt()
                        c.drawRect(px.toFloat(),y.toFloat(),px+1f,y+h*.23f,brush)
                    }
                }
            }
        }
        c.restoreToCount(checkpoint)
        if(isShown && windowVisibility==VISIBLE && (clip!=null || speech!=null))
            postInvalidateDelayed(if(clip!=null) 85L else 32L)
    }
}
