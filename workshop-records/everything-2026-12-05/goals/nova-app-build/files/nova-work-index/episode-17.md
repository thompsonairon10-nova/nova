# Episode 17 — Java programs cannot use the network in the build machine (root-caused 2026-11-12)

**Symptom:** Gradle and the SDK manager died with SSL-shaped errors for days — Gradle wrapper downloads dying with `Unsupported or unrecognized SSL message` / SSLException, sdkmanager dying in `HttpURLConnection.doTunneling0`, Gradle failing with "Could not dispatch a message to the daemon / Broken pipe" before compiling anything.

**Cause:** The machine's permission gate intercepts Java TCP connections and answers with a plain-text banner instead of the destination. Non-Java tools (curl, git, Python) are unaffected. It was never an SSL problem.

**Fix / rule:** This one root cause sits underneath the owner's named exception (episode 1) and several "live fetch" proofs that had to be done against captured real responses instead. The vc102 legs are the owner's named exception wherever they appear.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
