#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")/.."
src=project/src/com/nova/agent/NovaMainActivity.kt
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
{
cat <<'KT'
object NovaLiveService {
    var active=false
    var starts=0
    var stops=0
    fun isLive()=active
    fun start(owner:Any,once:Boolean){starts++;active=true}
    fun stop(owner:Any){stops++;active=false}
}
object NovaMicRoad { const val PERMISSION="mic" }
class Harness {
    var screen="chat"
    var pendingOnce=false
    var permission=-1
    var asks=0
    var visible=true
    val voiceBar:Any?=Any()
    fun show(next:String){ screen=next }
    fun checkSelfPermission(name:String)=permission
    fun requestPermissions(names:Array<String>,code:Int){check(code==9102);asks++}
KT
sed -n '/private var voiceDockCollapsed/,/private fun interruptVoice/{ /private fun interruptVoice/!p; }' "$src" |
  sed 's/android.content.pm.PackageManager.PERMISSION_GRANTED/0/g'
sed -n '/private fun refreshVoiceDock()/,/val live = active &&/p' "$src"
cat <<'KT'
        visible=live
    }
    fun run(){
        toggleCallPill()
        check(asks==1 && NovaLiveService.starts==0)
        permission=0
        startLiveSessionAndPill()
        refreshVoiceDock()
        check(visible)
        repeat(20) {
            toggleCallPill()
            repeat(3){ refreshVoiceDock() }
            check(visible==(it%2==1))
            check(NovaLiveService.active && NovaLiveService.stops==0)
        }
        toggleCallPill()
        screen="settings"
        toggleCallPill()
        check(visible && screen=="chat")
        startLiveSessionAndPill()
        check(NovaLiveService.starts==1)
        toggleCallPill()
        requestVoice(true)
        check(visible && NovaLiveService.active)
        endVoice()
        check(!visible && NovaLiveService.stops==1)
        toggleCallPill()
        refreshVoiceDock()
        check(visible && NovaLiveService.starts==2)
        println("Voice dock lifecycle passed")
    }
}
fun main(){Harness().run()}
KT
} > "$tmp/Dock.kt"
kotlinc "$tmp/Dock.kt" -include-runtime -d "$tmp/dock.jar"
java -jar "$tmp/dock.jar"
