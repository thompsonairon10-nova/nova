package com.nova.agent

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView

/** Full call surface. The original conversation owns all messages and jobs. */
internal class LivePortrait(ctx:Context, end:()->Unit):FrameLayout(ctx){
    private val face=NovaAvatarView(ctx).apply { fullscreen=true }
    private fun dp(n:Int)=NovaUi.dp(context,n)
    private fun label(size:Float)=TextView(context).apply {
        textSize=size
        gravity=Gravity.CENTER
        setTextColor(Color.WHITE)
        setBackgroundColor(0xa6000000.toInt())
        setPadding(dp(10),dp(8),dp(10),dp(8))
    }
    private val step=label(15f)
    private val caption=label(17f)
    private var expanded=false
    private var detail=""
    private fun redraw(){
        step.text=if(expanded) "▴\n$detail" else "▾"
    }
    init {
        isClickable=true
        setBackgroundColor(Color.BLACK)
        addView(face,LayoutParams(-1,-1))
        addView(step,LayoutParams(-2,-2,Gravity.TOP or Gravity.CENTER_HORIZONTAL).apply{
            setMargins(dp(56),dp(36),dp(56),0)
        })
        step.setOnClickListener { expanded=!expanded;redraw() }
        addView(label(28f).apply{
            text="×"
            contentDescription="End Live and return to messages"
            setOnClickListener { end() }
        },LayoutParams(dp(54),dp(58),Gravity.TOP or Gravity.START).apply{topMargin=dp(30)})
        caption.maxLines=3
        addView(caption,LayoutParams(-1,-2,Gravity.BOTTOM).apply{bottomMargin=dp(36)})
    }
    fun render(service:NovaLiveService){
        val chat=NovaChat.activeChat().optString("id")
        val line=NovaChat.zoneStepFor(chat)?.let { NovaStepsView.stepLineText(it.toJson()).trim() }.orEmpty()
        val speaking=NovaMouth.active!=null
        val busy=NovaChat.visibleChatBusy()
        val art=NovaAvatarMode.designing(line)
        face.update(when {
            speaking -> "chat"
            line.isNotEmpty() && art -> "paint"
            line.isNotEmpty() -> "work"
            busy -> "thinking"
            else -> "chat"
        })
        face.contentDescription="Nova Live"
        step.visibility=if(line.isBlank()) android.view.View.GONE else android.view.View.VISIBLE
        if(line.isBlank()) expanded=false
        step.contentDescription=if(expanded) "Hide task details" else "Show task details"
        detail=line
        redraw()
        caption.text=service.interim.ifBlank {
            service.dockStatus.takeUnless { it in setOf("listening","speaking","thinking","Nova speaking") }.orEmpty()
        }
        caption.visibility=if(caption.text.isBlank()) android.view.View.GONE else android.view.View.VISIBLE
    }
}
