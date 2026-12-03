#!/bin/bash
# Parent bake-time run of the RP-218-X1 owed legs ONLY:
# BusSyncFixture (leg 9.1) + Vc102LinkFixture (4 legs) — the loopback-HTTP
# legs refused in the subagent contexts. Same idiom as run-fixtures-lane.sh.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
export PATH=$JAVA_HOME/bin:$PATH
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-vc230
T=$LANE/tests
B=$LANE/build-out/build
OUT=$HOME/workspace/nova-vc230/scratch/fixture-out-x1
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc fixtures (X1 legs only) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/BusSyncFixture.kt $T/fixtures/Vc102LinkFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
run() { echo "=== $1 ==="; timeout 600 $J -cp "$CP" "com.nova.agent.$1" "$(mktemp -d)" "$LANE" || FAIL=1; }
run BusSyncFixture
run Vc102LinkFixture

if [ $FAIL -eq 0 ]; then
  echo "X1 LEGS: ALL PASS"
else
  echo "X1 LEGS: FAILURES PRESENT"
  exit 1
fi
