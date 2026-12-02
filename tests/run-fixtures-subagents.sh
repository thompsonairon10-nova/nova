#!/bin/bash
# SUB-AGENTS lane runner (Sister set Lane A, 2026-11-29):
# compiles the lane's fixture (SubAgentsFixture) + the
# neighbouring standing suites (Vc108ToolLoading,
# AgentPerms, AgentUse, Vc92RosterSpawn, Vc73Roster)
# against the production classes build.sh produced in THIS
# tree, with the tree's shims first on the classpath — the
# blockersay lane runner idiom, cut to this lane. Requires a
# prior build.sh run in this tree. TMPDIR is forced to the
# lane tmpdir by the caller (mktemp must not land on the
# 512 MB /tmp tmpfs).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$(cd "$(dirname "$0")/.." && pwd)
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-subagents
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc SubAgentsFixture + neighbours ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/SubAgentsFixture.kt $T/fixtures/Vc108ToolLoadingFixture.kt $T/fixtures/AgentPermsFixture.kt $T/fixtures/AgentUseFixture.kt $T/fixtures/Vc92RosterSpawnFixture.kt $T/fixtures/Vc73RosterFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
echo "=== subagents-check ==="
timeout 300 $J -cp "$CP" com.nova.agent.SubAgentsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc108-tool-loading-check (neighbour) ==="
timeout 600 $J -cp "$CP" com.nova.agent.Vc108ToolLoadingFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== agent-perms-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.AgentPermsFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== agent-use-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.AgentUseFixture "$(mktemp -d)" "$LANE" || FAIL=1
echo "=== vc92-roster-spawn-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc92RosterSpawnFixture "$LANE/project" "$LANE" || FAIL=1
echo "=== vc73-roster-check (neighbour) ==="
timeout 300 $J -cp "$CP" com.nova.agent.Vc73RosterFixture "$LANE/project" || FAIL=1

if [ $FAIL -eq 0 ]; then
  echo "SUBAGENTS LANE RUNNER: ALL PASS"
else
  echo "SUBAGENTS LANE RUNNER: FAILURES PRESENT (see suite lines above)"
  exit 1
fi
