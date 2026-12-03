#!/bin/bash
# VC203 FREEZE extended runner — the standing extended
# battery in the vc196 form (Vc137Indexes, Vc136Kb,
# VcVault, Cabinet, DocRewrite, Vc98, Vc118Creator,
# Vc92LaneH), run against this tree because the restore
# re-ships cargo the strip-era re-pins touched. Compiled
# against the production classes build.sh produced in
# THIS tree, shims first on the classpath — the
# lane-runner idiom of record. Lives OUTSIDE the tree.
# Caller forces TMPDIR to the freeze tmpdir. Requires a
# prior build.sh run. Vc137 reads the freeze-root
# INDEXES-SHA256-TABLE-FREEZE.txt from the freeze root
# (~/workspace/nova-vc217/), regenerated from this tree's
# indexes/ and verified identical to vc196's.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
export PATH=$JAVA_HOME/bin:$PATH
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-vc230
T=$LANE/tests
B=$LANE/build-out/build
OUT=$HOME/workspace/nova-vc230/scratch/fixture-out-ext
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc fixtures ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/Vc137IndexesFixture.kt $T/fixtures/Vc136KbFixture.kt $T/fixtures/VcVaultFixture.kt \
  $T/fixtures/CabinetFixture.kt $T/fixtures/DocRewriteFixture.kt \
  $T/fixtures/Vc98NoMuseDocsFixture.kt $T/fixtures/Vc118CreatorFixture.kt \
  $T/fixtures/Vc92LaneHFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
run() { echo "=== $1 ==="; timeout 900 $J -Xmx4g -cp "$CP" "com.nova.agent.$1" "$(mktemp -d)" "$LANE" || FAIL=1; }
echo "=== Vc137IndexesFixture ==="; timeout 900 $J -Xmx4g -cp "$CP" com.nova.agent.Vc137IndexesFixture "$(mktemp -d)" "$LANE/." || FAIL=1
run Vc136KbFixture
run VcVaultFixture
run CabinetFixture
run DocRewriteFixture
run Vc98NoMuseDocsFixture
run Vc118CreatorFixture
run Vc92LaneHFixture

if [ $FAIL -eq 0 ]; then
  echo "VC215 EXTENDED RUNNER: ALL PASS"
else
  echo "VC215 EXTENDED RUNNER: FAILURES PRESENT"
  exit 1
fi
