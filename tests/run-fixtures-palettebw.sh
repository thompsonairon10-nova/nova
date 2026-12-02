#!/bin/bash
# PALETTE-BW LANE RUNNER (2026-11-26): the lane's own
# fixture (PaletteBwFixture) plus BubbleColourFixture and the direct legs whose
# pins this set touches or whose censuses cover the touched
# files — AppearanceIconFixture (the shipped colour road +
# the messageView negative space), ThemeFixture N1c,
# Vc66ShellFixture, Vc88RenderFixture, Vc88StreamFixture
# (her call-site form), DiffSettleFixture DF5,
# Vc73LookFixture, Vc90ThinkingBoxFixture,
# Vc140BuilderSetupFixture A6 (her bubble form + count),
# Vc99ThemeCensusFixture (colour-literal census over the
# touched files), Vc80SettingsFixture (the Appearance page
# shell), LoginFixture (the account record layer),
# Vc92DocsCensusFixture + Vc141DocsSweepFixture +
# Vc98NoMuseDocsFixture (the doc updates + the name rule).
# Mechanics mirror the freeze runner of record: fixtures
# compile against the tree's own build classes (run
# build.sh first), friend-paths, shims first. TMPDIR is
# pinned to the lane's big-disk tmp by the caller.
set -u
LANE=$HOME/workspace/nova-palette-bw
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
T=$LANE/tree/tests
B=$LANE/tree/build-out/build
OUT=$T/out-palettebw
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims"
FAIL=0
if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh first" >&2
  exit 1
fi
echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1
echo "=== kotlinc fixtures (against the lane build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/tree/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/BubbleColourFixture.kt $T/fixtures/PaletteBwFixture.kt $T/fixtures/AppearanceIconFixture.kt $T/fixtures/ThemeFixture.kt $T/fixtures/Vc66ShellFixture.kt $T/fixtures/Vc88RenderFixture.kt $T/fixtures/Vc88StreamFixture.kt $T/fixtures/DiffSettleFixture.kt $T/fixtures/Vc73LookFixture.kt $T/fixtures/Vc90ThinkingBoxFixture.kt $T/fixtures/Vc140BuilderSetupFixture.kt $T/fixtures/Vc99ThemeCensusFixture.kt $T/fixtures/Vc80SettingsFixture.kt $T/fixtures/LoginFixture.kt $T/fixtures/Vc92DocsCensusFixture.kt $T/fixtures/Vc141DocsSweepFixture.kt $T/fixtures/Vc98NoMuseDocsFixture.kt || exit 1
CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/tree/project/libs/zxing-core-3.5.3.jar"
TREE=$LANE/tree
run() { echo "--- $1 ---"; shift; timeout 300 $J -cp "$CP" "$@" || FAIL=1; }
run palettebw com.nova.agent.PaletteBwFixture "$(mktemp -d)" "$TREE"
run bubblecolour com.nova.agent.BubbleColourFixture "$(mktemp -d)" "$TREE"
run appearanceicon com.nova.agent.AppearanceIconFixture "$(mktemp -d)" "$TREE"
run theme com.nova.agent.ThemeFixture "$(mktemp -d)" "$TREE"
run vc66shell com.nova.agent.Vc66ShellFixture "$(mktemp -d)" "$TREE"
run vc88render com.nova.agent.Vc88RenderFixture "$(mktemp -d)" "$TREE"
run vc88stream com.nova.agent.Vc88StreamFixture "$(mktemp -d)" "$TREE"
run diffsettle com.nova.agent.DiffSettleFixture "$(mktemp -d)" "$TREE"
run vc73look com.nova.agent.Vc73LookFixture "$(mktemp -d)" "$TREE"
run vc90thinkingbox com.nova.agent.Vc90ThinkingBoxFixture "$(mktemp -d)" "$TREE"
run vc140 com.nova.agent.Vc140BuilderSetupFixture "$(mktemp -d)" "$TREE" "$HOME/workspace/Nova-v15.5.24.apk"
run vc99themecensus com.nova.agent.Vc99ThemeCensusFixture "$(mktemp -d)" "$TREE"
run vc80settings com.nova.agent.Vc80SettingsFixture "$(mktemp -d)" "$TREE"
run login com.nova.agent.LoginFixture "$(mktemp -d)" "$TREE"
run vc92docscensus com.nova.agent.Vc92DocsCensusFixture "$(mktemp -d)" "$TREE"
run vc141docssweep com.nova.agent.Vc141DocsSweepFixture "$(mktemp -d)" "$TREE"
run vc98nomusedocs com.nova.agent.Vc98NoMuseDocsFixture "$(mktemp -d)" "$TREE"
if [ "$FAIL" = "0" ]; then echo "PALETTEBW RUNNER: ALL PASS"; else echo "PALETTEBW RUNNER: FAILURES PRESENT"; exit 1; fi
