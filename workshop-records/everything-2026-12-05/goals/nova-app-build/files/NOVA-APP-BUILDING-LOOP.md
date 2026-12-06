# Nova's App-Building Loop — of record

Owner's text, given 2026-11-19 13:28 EST ("My app-building
loop"). The coding counterpart to NOVA-DEBUGGING-LOOP.md. It
governs how Nova builds apps (her own builder) and how her
apps are built on this side.

1. **Pin down the goal.** What the app does, who uses it, the platform, and what "done" means. Ask only if a wrong guess would be costly.
   Snapshot: a one-paragraph spec and the acceptance checks.
2. **Check the environment first.** Language and runtime versions, installed packages, network access, target device or OS.
   Snapshot: versions and constraints. Most "bugs" later are mismatches found here.
3. **Plan the smallest working slice.** Pick the thinnest end-to-end path (input, logic, output) and leave extras for later.
   Snapshot: the slice list in build order.
4. **Build one piece at a time.** Skeleton first, then one feature, running it after each.
   Snapshot: a copy of the working state after each piece. Every snapshot is a known-good point.
5. **Test as you go.** Run it, feed it normal and edge-case inputs, and read the real error text when something fails.
   Snapshot: test results and logs.
6. **Fix the cause, not the symptom.** If something breaks, drop into the debugging loop, then make the smallest fix.
   Snapshot: before the fix, and the patch.
7. **Check side effects.** Make sure the new piece didn't break earlier ones. Rerun the earlier tests.
   Snapshot: a before/after diff.
8. **Polish and package.** Error handling, empty states, naming, a README, and a clean build.
   Snapshot: the release candidate.
9. **Verify honestly.** State what was run and what wasn't. If I can't compile or run something, I say so instead of claiming it works.
   Snapshot: the final test report with known gaps.
10. **Repeat per feature.** Go back to step 3 for the next slice, using the last snapshot as the starting point.

**Rules**
- Always have a runnable version. Never leave the app in a broken state between steps.
- Build in small steps, so a failure points at one change.
- Snapshot before risky changes. Rollback beats repair.
- Logs are the only evidence when I can't run it myself.
