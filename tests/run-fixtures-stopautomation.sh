#!/bin/bash
# BUILD 87 PART 2 lane runner (screen-automation stop): compiles the
# lane's fixture (StopAutomationFixture) plus its named neighbours
# (Vc88StopFixture, SelfDriveFixture, Slot65BrowserFixture,
# HungStepFixture) against the production classes build.sh produced
# in THIS tree, with the tree's shims first on the classpath — the
# standing lane-runner idiom (see run-fixtures-hungstep.sh). Requires
# a prior build.sh run in this tree. Each fixture runs against the
# tree root passed as its second argument; pass a pristine tree root
# as BASE_ROOT to re-run the source-pin legs against base sources
# (red-on-base: the new legs fail there).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-vc179/tree
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-stopautomation
FIXTURES="StopAutomationFixture Vc88StopFixture SelfDriveFixture Slot65BrowserFixture HungStepFixture"
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc fixtures (against the build's classes) ==="
SRCS=""
for f in $FIXTURES; do SRCS="$SRCS $T/fixtures/$f.kt"; done
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $SRCS || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for f in $FIXTURES; do
  echo "=== $f ==="
  timeout 600 $J -cp "$CP" com.nova.agent.$f "$(mktemp -d)" "$LANE" || FAIL=1
done
exit $FAIL
