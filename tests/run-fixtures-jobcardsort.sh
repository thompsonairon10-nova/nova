#!/usr/bin/env bash
# JobCardSortFixture runner (build 65 §12) — host proof for the
# question→job-card sort fix at the pure layer. Compiles the
# three self-contained Java files under test (NovaJobCardParse
# + NovaCronParse + NovaCronMath, org.json only) with javac and
# the fixture with kotlinc, then runs it. Mirrors the freeze
# battery's harness (JDK 21 + the workspace Kotlin install).
set -u
LANE="$HOME/workspace/nova-65full/tree"
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
OUT=$(mktemp -d)
JSON_JAR=$LANE/tests/json-20240303.jar
SRC=$LANE/project/src/com/nova/agent

B=$LANE/build-out/build
if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi
# NovaCronMath calls NovaNaturalTime (a Kotlin object inside
# NovaChat.kt), so the pure layer compiles against the build's
# classes; the freshly compiled classes below shadow the
# build's copies of the three files under test.
echo "=== javac pure layer ==="
$JAVA_HOME/bin/javac -encoding UTF-8 -cp "$JSON_JAR:$B/classes-kotlin:$B/classes" -d "$OUT/classes" \
  $SRC/NovaCronMath.java $SRC/NovaCronParse.java $SRC/NovaJobCardParse.java || exit 1

echo "=== kotlinc JobCardSortFixture ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -cp "$OUT/classes:$JSON_JAR:$B/classes-kotlin:$B/classes" -d "$OUT/fx.jar" \
  $LANE/tests/fixtures/JobCardSortFixture.kt || exit 1

CP="$OUT/classes:$OUT/fx.jar:$JSON_JAR:$B/classes-kotlin:$B/classes:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar"
$J -cp "$CP" com.nova.agent.JobCardSortFixture "$(mktemp -d)" "$LANE"
