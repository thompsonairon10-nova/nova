# Episode 14 — "Open YouTube says not installed" (v10.1, 2026-11-10)

**Symptom:** The owner's report "open YouTube says not installed" — opening YouTube reported it as not installed.

**Cause:** Android's package-visibility filtering plus an opener that collapsed "no answer" into "not installed" — Android's package-visibility rules plus an opener that turned "no answer" into "not installed." The stub test harness could never catch it because it never ran the native path.

**Fix / rule:** Fixed in v10.1 (273 checks PASS). Rule: a path no test exercises is unproven, however green the battery looks.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
