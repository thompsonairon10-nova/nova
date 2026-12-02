#!/bin/bash
# MEMORY BUILD (52) lane runner (preparation, 2026-11-22): compiles
# the lane's fixtures against the production classes build.sh
# produced, with the tree's shims first on the classpath — the
# chatrender runner's idiom, widened to this lane's suites:
#   VcVaultFixture          the vault port (re-run after the S2 reds)
#   Vc116SelfFilingFixture  re-pinned to the memory law (S2/S6 legs)
#   Vc125SourceFixture      + the S3 staged-seam filesystem legs
#   VcMemoryLawFixture      scopes 2/3/4/7 at their seams
#   MemoryFixture           + the snapshot byte-cap legs
#   AttachFixture           + the record-prune legs
#   VcGroundingFixture      + the name-rule legs
#   VcChatRenderFixture     regression (the turn gate's neighbour)
# Fixture scratch lives under tests/out-memorybuild — NOT /tmp
# (the VM's /tmp tmpfs is small and was full at lane time; the
# MemoryFixture byte-cap legs write ~150 MB of snapshots).
# Requires a prior build.sh run in this tree.
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-memorybuild/tree
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-memorybuild
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc memorybuild fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/VcVaultFixture.kt $T/fixtures/Vc116SelfFilingFixture.kt $T/fixtures/Vc125SourceFixture.kt $T/fixtures/VcMemoryLawFixture.kt $T/fixtures/MemoryFixture.kt $T/fixtures/AttachFixture.kt $T/fixtures/VcGroundingFixture.kt $T/fixtures/VcChatRenderFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
run() {
  local name="$1"; shift
  echo "=== $name ==="
  mkdir -p "$OUT/tmp-$name"
  timeout 600 $J -Xmx2g -cp "$CP" "$@" || FAIL=1
}

run vault com.nova.agent.VcVaultFixture "$OUT/tmp-vault" "$LANE"
run vc116 com.nova.agent.Vc116SelfFilingFixture "$OUT/tmp-vc116" "$LANE"
run vc125 com.nova.agent.Vc125SourceFixture "$OUT/tmp-vc125" "$LANE"
run memorylaw com.nova.agent.VcMemoryLawFixture "$OUT/tmp-memorylaw" "$LANE"
run memory com.nova.agent.MemoryFixture "$OUT/tmp-memory" "$LANE/project/src"
run attach com.nova.agent.AttachFixture "$OUT/tmp-attach"
run grounding com.nova.agent.VcGroundingFixture "$LANE"
run chatrender com.nova.agent.VcChatRenderFixture "$OUT/tmp-chatrender" "$LANE"
exit $FAIL
