#!/bin/bash
# ROLLBACK-RESTORE lane runner (2026-11-26): compiles the
# lane's two edited production files, then the lane's new
# fixture plus the rollback neighbourhood, and runs them.
#   RollbackRestoreFixture  (the lane's proof: the cabinet
#                            rollback log gains its Restore
#                            door over the standing machinery
#                            + the approved full-details form
#                            on every save; Episode 46)
#   CabinetFixture          (the cabinet home + records —
#                            the log's index and counts)
#   Vc116CabinetLabelsFixture (the cabinet labels census)
#   Vc90SettingsPagesFixture  (the Settings Rollback page
#                            over the same snapshot API —
#                            the neighbouring surface)
#   Vc97SnapshotFixture     (the snapshot family census)
#   Ep35FixFixture          (the round that carried the
#                            full-details form's seams)
#
# CLASSPATH NOTE (environment, of record in the lane's
# BUILD-REPORT): this lane's full build.sh proof build was
# attempted three times and died at the packaging zip with
# EDQUOT — the box's btrfs incompressible-write pool is
# exhausted (a 445 MB /dev/urandom write fails while df
# shows 43G free; compressible writes pass). So the
# battery compiles the lane's edited production files
# (NovaCabinetRecords, NovaCabinetPage) against the frozen
# vc173 base's own build classes (the freeze's build of
# the identical base sources) and runs with those lane
# classes FIRST on the classpath: the restore machinery
# exercised (NovaStore) is the base's, byte-identical to
# the lane tree's — the lane does not touch NovaStore.
# The freeze's own proof build on the merged tree remains
# the packaging proof of record, as at every freeze.
# Usage: run-fixtures-rollbackrestore.sh [tree] [base-classes-tree]
set -u
TC=$HOME/workspace/nova-apk/toolchain
export JAVA_HOME=$TC/jdk17
J=$JAVA_HOME/bin/java
LANE=${1:-$HOME/workspace/nova-rollback-restore/tree}
BASE=${2:-$HOME/workspace/nova-vc173/tree}
T=$LANE/tests
B=$BASE/build-out/build
OUT=$T/out-rollbackrestore
rm -rf "$OUT"; mkdir -p "$OUT/classes" "$OUT/prod" "$OUT/shims"
FAIL=0

if [ ! -d "$B/classes-kotlin" ]; then
  echo "base build classes missing at $B" >&2
  exit 1
fi

echo "=== compile shims ==="
$JAVA_HOME/bin/javac -cp "$TC/platform-extract/android-35/android.jar" -d "$OUT/shims" $(find $T/shims -name '*.java') || exit 1

SRC=$LANE/project/src/com/nova/agent
echo "=== kotlinc lane production files (against the base build's classes) ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/prod" \
  $SRC/NovaCabinetRecords.kt \
  $SRC/NovaCabinetPage.kt || exit 1

echo "=== kotlinc rollback-restore fixtures ==="
$J -Xmx3g -Dkotlin.daemon.enabled=false -cp $TC/kotlin-2.4.21/lib/kotlin-compiler.jar org.jetbrains.kotlin.cli.jvm.K2JVMCompiler \
  -Xfriend-paths="$B/classes-kotlin" \
  -cp "$OUT/prod:$OUT/shims:$B/classes-kotlin:$B/classes:$TC/platform-extract/android-35/android.jar:$T/json-20240303.jar:$LANE/project/libs/zxing-core-3.5.3.jar" \
  -d "$OUT/classes" \
  $T/fixtures/RollbackRestoreFixture.kt \
  $T/fixtures/CabinetFixture.kt \
  $T/fixtures/Vc116CabinetLabelsFixture.kt \
  $T/fixtures/Vc90SettingsPagesFixture.kt \
  $T/fixtures/Vc97SnapshotFixture.kt \
  $T/fixtures/Ep35FixFixture.kt || exit 1

CP="$OUT/classes:$OUT/prod:$OUT/shims:$B/classes-kotlin:$B/classes:$T/json-20240303.jar:$TC/kotlin-2.4.21/lib/kotlin-stdlib.jar:$TC/platform-extract/android-35/android.jar:$LANE/project/libs/zxing-core-3.5.3.jar"
for suite in RollbackRestoreFixture CabinetFixture Vc116CabinetLabelsFixture Vc90SettingsPagesFixture Vc97SnapshotFixture Ep35FixFixture; do
  echo "=== $suite ==="
  timeout 300 $J -cp "$CP" com.nova.agent.$suite "$(mktemp -d)" "$LANE" || FAIL=1
done
exit $FAIL
