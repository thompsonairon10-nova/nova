#!/bin/bash
# CLONING ENGINE lane runner (build 97, item 15): compiles
# the lane's fixture (CloneEngineFixture) + the neighbouring
# standing suite (Vc117RepoFixture — the repo door's own
# fixture, whose road this engine extends) against the
# production classes build.sh produced, with the tree's
# shims first on the classpath — the blockerlog runner
# idiom, cut to this lane. Requires a prior build.sh run
# in this tree.
#
# The CloneEngineFixture runs REAL git clones (a real
# small public repo over the network, through the
# production composed scripts), so this runner needs
# network + git on the host, and its scratch lives on
# the lane tmpdir (TMPDIR), never the /tmp tmpfs.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-cloneengine
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc CloneEngineFixture + Vc117RepoFixture (neighbour) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/CloneEngineFixture.kt $T/fixtures/Vc117RepoFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
export TMPDIR=$HOME/workspace/nova-engines/lane-cloning/tmp
mkdir -p "$TMPDIR"
echo "=== cloneengine-check ==="
timeout 900 $J -cp "$CP" com.nova.agent.CloneEngineFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc117-repo-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc117RepoFixture "$(mktemp -d)" "$LANE" || FAIL=1
exit $FAIL
