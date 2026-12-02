#!/bin/bash
# VAULTFULL lane runner (preparation, 2026-11-23): compiles the
# lane's fixtures against the production classes in
# build-out/build (build.sh's kotlinc output — in this lane
# produced by the compile-prod reconstruction, scratch/
# compile-prod.sh, because the workspace quota blocks the
# aapt2 link's 600 MB unsigned.apk; the compile stages are
# build.sh's own invocations), shims first on the classpath —
# the memorybuild runner's idiom:
#   VaultCompletenessFixture  the library ingest (L0–L6)
#   LearningLawFixture        the Universal Learning Law (U1–U8)
#   PhoneWingFixture          the phone wing + snapshot rule (P1–P5)
#   VcVaultFixture            regression — the vault itself
# Fixture scratch lives under tests/out-vaultfull — NOT /tmp.
# The source bundle for the census legs is generated fresh
# from this tree (gates/gen_source_bundle.py).
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=$HOME/workspace/nova-vaultfull/tree
T=$LANE/tests
B=$LANE/build-out/build
OUT=$T/out-vaultfull
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/shims" "$OUT/work"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "build classes missing — run build.sh (or the compile reconstruction) first" >&2
  exit 1
fi

echo "=== generate the source bundle (census legs) ==="
python3 "$LANE/gates/gen_source_bundle.py" "$LANE/project" 149 "$OUT/work/nova-source.zip" > "$OUT/work/bundle.log" 2>&1 || { echo "bundle generation failed"; cat "$OUT/work/bundle.log"; exit 1; }

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

echo "=== kotlinc vaultfull fixtures (against the build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/VaultCompletenessFixture.kt $T/fixtures/LearningLawFixture.kt $T/fixtures/PhoneWingFixture.kt $T/fixtures/VcVaultFixture.kt || exit 1

CP="$OUT/classes:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
run() {
  local name="$1"; shift
  echo "=== $name ==="
  mkdir -p "$OUT/tmp-$name"
  timeout 900 $J -Xmx2g -cp "$CP" "$@" || FAIL=1
}
run vault-completeness com.nova.agent.VaultCompletenessFixture "$OUT/tmp-vault-completeness" "$LANE" "$OUT/work/nova-source.zip"
run learning-law com.nova.agent.LearningLawFixture "$OUT/tmp-learning-law"
run phone-wing com.nova.agent.PhoneWingFixture "$OUT/tmp-phone-wing"
run vc-vault-regression com.nova.agent.VcVaultFixture "$OUT/tmp-vc-vault" "$LANE"
exit $FAIL
