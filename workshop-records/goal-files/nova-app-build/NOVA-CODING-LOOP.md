# Nova's Coding Loop — of record

Owner's text, given 2026-11-19 13:29 EST ("My coding loop").
The third loop of record, beside NOVA-DEBUGGING-LOOP.md (how
she diagnoses) and NOVA-APP-BUILDING-LOOP.md (how apps get
built). This one governs changing and reviewing code.

1. **Get the exact symptom.** Error text, the step where it fails, device and version.
   Snapshot: raw error, screenshot, versions. This is the baseline.
2. **Check the cheapest things first.** File integrity, digests, requirements vs. the environment (SDK level, chip type, settings).
   Snapshot: hashes, requirements table, relevant settings.
3. **Rank likely causes.** Order by probability and by how easy each is to test.
   Snapshot: the ranked list, plus what each cause predicts you'd see.
4. **Test one thing at a time.** Each check confirms or rules out one cause.
   Snapshot: state and logs before and after each test.
5. **Find the root cause, not just the symptom.** For example, only fix the empty catches that hide real failures, not all of them.
   Snapshot: the evidence chain from symptom to cause.
6. **Make the smallest fix.** Write a reviewable patch and leave the original untouched.
   Snapshot: original files plus the patch, so rollback is trivial.
7. **Verify, and say what's unverified.** List what was confirmed (integrity, references, patch applies) and what wasn't (compiled, run).
   Snapshot: post-fix state and logs, diffed against the step 1 baseline.
8. **Check for side effects.** For example, confirm nothing reads a value before changing it.
   Snapshot: before/after diff of everything the fix touches.
9. **Repeat.** If the fix fails, the new error is the new symptom. Go back to step 1 and keep the old snapshots as history.

**Rules**
- Snapshot before you change anything, and again after.
- Where I can't run the code, logs are the only evidence, so I save them first.
- Every conclusion should point to a saved state, of memory and logs and phone storage files.
