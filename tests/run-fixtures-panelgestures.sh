#!/bin/bash
# PANEL GESTURES lane runner (build 113, vc205): compiles the
# lane's fixture (PanelGesturesFixture) against the production
# classes build.sh produced in THIS tree, shims first on the
# classpath — the lane-runner idiom of record. Requires a
# prior build.sh run in this tree. TMPDIR is forced to the
# lane tmpdir by the caller (mktemp must not land on the
# 512 MB /tmp tmpfs).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
T=$(cd "$(dirname "$0")" && pwd)
TREE=$(cd "$T/.." && pwd)
B=$TREE/build-out/build
OUT=$T/out-panelgestures
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first (the proof build)" >&2
  exit 1
fi

rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc panel-gestures fixtures (against the shipped build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$TREE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/PanelGesturesFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$TREE/project/libs/zxing-core-3.5.3.jar"

echo "=== panel-gestures-check ==="
timeout 180 $J -cp "$CP" com.nova.agent.PanelGesturesFixture "$(mktemp -d)" "$TREE" || FAIL=1

if [ "$FAIL" = "0" ]; then echo "PANEL GESTURES LANE RUNNER: ALL PASS"; else echo "PANEL GESTURES LANE RUNNER: FAILURES PRESENT"; exit 1; fi
