# Nova's Debugging Loop — of record

Owner's text, given 2026-11-19 13:21 EST. This replaces the
debugging loop previously shown to him. It governs how Nova
debugs (her self-diagnosis and repair) and how her builds are
debugged on this side.

1. **Get the exact symptom.** Error text, failing step, device and version.
   📸 Snapshot: the raw error, a screenshot, and the app and OS versions, saved untouched as the baseline.
2. **Check the cheapest things first.** File integrity, digests, requirements vs. the device (SDK level, chip type).
   📸 Snapshot: hashes, the requirements table, and device settings, so any later mismatch shows up as a diff.
3. **Form a short list of likely causes.** Rank by probability and by how easy each is to test.
   📸 Snapshot: the ranked list, with what each cause predicts you'd see.
4. **Test one thing at a time.**
   📸 Snapshot before each test (current settings and state) and after it (result and logs). Mark the cause confirmed or ruled out.
5. **Find the root cause, not just the symptom.**
   📸 Snapshot: the evidence chain from symptom to cause, so the diagnosis can be re-checked.
6. **Make the smallest fix.**
   📸 Snapshot: the original files, kept as a backup, plus the patch. Nothing is changed in place, so rollback is trivial.
7. **Verify, and say what's unverified.**
   📸 Snapshot: the post-fix state and logs, compared against the step 1 baseline. List what was checked and what couldn't be.
8. **Check for side effects.**
   📸 Snapshot: a before/after diff of everything the fix could touch, such as settings, permissions, and files that read the changed value.
9. **Repeat from step 1 with the new result.**
   📸 Snapshot: the new error becomes the new baseline. Keep the old ones as a history.
10. **Where you can't run the code, rely on logs.**
    📸 Snapshot: log excerpts with timestamps. They're the only evidence, so save them before anything overwrites them.

**The rule behind all of it:** snapshot before you change anything, and again after. That way every conclusion points to a saved state of memory and logs and phone-storage files.
