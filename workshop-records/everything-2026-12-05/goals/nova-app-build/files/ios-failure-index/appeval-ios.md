# AppEval (iOS/Swift partition) — REJECT

**Link:** paper arXiv:2608.18588 (Xie et al., 2026). No public GitHub
repository or dataset release could be found for it as of this writing.

**What it is:** a unified benchmark framework for LLM-based mobile app
repair across HarmonyOS/ArkTS, iOS/Swift and Android/Kotlin. Its record
schema is exactly on this index's bar: one issue, one hidden behaviour
test, one reference production fix, accepted only when the same
installed-app target reaches a genuine assertion failure on the defective
revision and passes after the fix, with infrastructure failures classified
separately. On paper it is the most precisely on-bar design for native iOS
repair anywhere in this index.

**What actually exists (verified from the paper):** only the Android
partition. It contains **200 audited instrumentation tasks from 24
independently buildable repositories** — and it is already an entry in the
Android sibling index. For iOS the paper states, in its own words, that
"audited iOS and HarmonyOS results are required before drawing
cross-platform conclusions", that current audited statistics "are dominated
by Android", and that "the iOS and HarmonyOS partitions … are necessary to
test whether findings transfer". No iOS task count, no iOS repository list,
and no iOS data release appears anywhere in the paper.

**Pass evidence / why / how for iOS:** none — there are no iOS records.
Zero is the verified iOS count.

**Record shape / size / licence:** the schema is defined (a record tuple
of repo, defective base commit, issue, known-fix files, test patch, fix
patch, build/test commands and evidence), but no iOS instance of it has
been published, in any format, under any licence.

**Maintenance:** the framework is active research (submitted Aug 2026);
an audited iOS partition is promised future work, not a release.

**Verdict: REJECT** — for iOS this is a schema and a promise, not a
source: the partition is unaudited and unreleased, no public repository
exists to mine, and the only real data under this name is Android's. A
watch item — if the iOS partition is ever audited and released, it would
likely enter a future index at the top of the shortlist.
