# Episode 2 — The version-code collision (2026-11-20)

**Symptom:** The owner could not install v15.5.23. He hit it himself: "It won't let me install," 2026-11-20 02:37 EST.

**Cause:** Build numbers had stopped being delivery order — vc114 shipped (code 114) before vc112 (code 112), and Android refuses to install a lower code over a higher one.

**Fix / rule:** The permanent versionCode rule: codes follow freeze/delivery order, never build number; each new code must exceed the highest delivered code, verified from the binary. vc112 was re-stamped 115 and re-delivered. The original code-112 file (MD5 `13d5fbcb…`) will not install over v15.5.22; do not use it.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
