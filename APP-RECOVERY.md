# NovaPhone maintenance

Self-heal checks the bundled source archive against its SHA-256 pin in the background. It compares archived files to the carried source tree. Missing, eligible text sources up to 4 MiB are restored from verified bytes with a no-replace hard link. Existing edits remain in place. This repairs source copies only. A failed audit is reported as incomplete.

Use self_maintain inspect for aggregate counts, structured tool failures and exhausted mic retries, and recurring NovaLog warnings. Three warnings with the same Nova component prefix during one process lifetime flag investigation. Warnings do not establish a defect. Silent failures need separate probes. No message text or tool arguments are sent to the warning tracker.

Source changes go through the existing approval flow. The additional text and path checks are conservative heuristics, not a sandbox. Shared files containing protected references may be refused. Check dependencies and run integration tests before accepting a signed update. No autonomous deployment or arbitrary code rewriting is enabled.

Host checks: compile tests/SourceRepairCheck.kt with project/src/com/nova/agent/NovaSourceRepair.kt using kotlinc -include-runtime -d check.jar and run java -jar check.jar.

## Candidate packaging

Only paths declared in the maintenance record enter the candidate source ZIP. Each file must match its recorded SHA-256. Packaging rejects duplicate paths, symlinks, protected references and edited content. The archive replaces the previous candidate atomically only after all entries pass. This check does not establish that a source change fixes a runtime defect.

## Runtime recovery scope

The tool registry reinstates missing built-in registrations before dispatch and preserves existing handlers. Permission checks still apply. It does not replay a timed-out operation. Engine history keeps the previous validated snapshot in the same settings store. Restored queued and running records are marked stopped, never executed again. Loss of the entire settings store is outside this mechanism.

Learned skills keep a verified local copy beside SKILL.md when eligible. Only missing files are recovered, and only from the exact indexed content. Deleting a skill through Forget moves the whole folder including the backup. The chat activity checks the main column, header, avatar, model bar, composer and input controls for detachment on its existing timer.

Closed source candidates compile against declared edits and library dependencies. Their staged inputs must still match after compilation. This is a consistency check, not a behavioral test of arbitrary candidate code. The Mac release wrapper runs tests/release-recovery.py before signing. Run the same script directly for regression checks without packaging. On-device checks still require testing the actual changed feature.

## Review fixes for staged 362

Only CLOSED_PASS is a passing compile. A unique compile job must finish OK with exit code zero and one matching completion marker. Unresolved dependencies block packaging. Old unverified source-only results must be prepared again. The release runner executes 11 host suites. Android lifecycle and the behavior of newly proposed code still need separate validation.

Candidate edits require an exact module path in NovaSourceRepair and the checksum from the bundled archive. The list restricts automatic changes to selected input, voice, avatar and layout helpers. Treat candidates as untrusted until independently reviewed. The checks cannot isolate running code from the app's permissions.

Pending, cancelled and unknown outcomes leave tool history intact. Structured failures and exceptions are counted at the execution boundary. A successful unrelated call cannot clear past incidents. History is cumulative. Once Android signals readiness, silence alone no longer triggers the microphone startup timeout.
