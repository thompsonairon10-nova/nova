"""Compile and run Android-independent release checks before vault access."""
import os
import subprocess
import tempfile
from pathlib import Path

root = Path(__file__).resolve().parents[1]
tools = Path.home() / "workspace/nova-apk/toolchain"
android = tools / "platform-extract/android-35/android.jar"
src = root / "project/src/com/nova/agent"
sources = ["NovaLiveAudio", "MicRetry", "LiveInputMeter", "LiveMicHealth", "LiveTurnGate", "NovaSourceRepair", "NovaRuntimeRecovery", "NovaReviewGate", "NovaToolStatus", "NovaAvatarMode", "NovaInsets"]
checks = ["MicRetry", "LiveInputMeter", "Mic", "LiveTurn", "LiveWait", "SourceRepair", "RuntimeRecovery", "ReviewGate", "Avatar", "Work", "Design"]
with tempfile.TemporaryDirectory() as tmp:
    jar = Path(tmp) / "checks.jar"
    subprocess.run(["bash", tools / "kotlin-2.4.21/bin/kotlinc", "-cp", android,
                    *(src / (s + ".kt") for s in sources),
                    *(root / "tests" / (s + "Check.kt") for s in checks),
                    "-include-runtime", "-d", jar], check=True, timeout=180,
                   env=dict(os.environ, JAVA_HOME=str(tools / "jdk17")))
    for name in checks:
        subprocess.run([tools / "jdk17/bin/java", "-cp", f"{jar}:{android}",
                        f"com.nova.agent.{name}CheckKt"], check=True, timeout=60)
