# Episode 4 — "She doesn't read the whole message" — the chat-leakage defect (2026-11-20 → vc135)

**Symptom:** The owner's words: "She doesn't read the whole message / Or doesn't reply to the whole message." His screenshot: a multi-part message; she answered the greeting part, ran a notifications check, and the real ask was never answered.

**Cause:** Proven by a full inspection of the shipped code: **not** a truncation — his message reaches the model whole (appended verbatim, after window trimming, by construction it cannot be the one dropped, and no output cap is set). The real chain: (1) no whole-message coverage rule exists anywhere in her prompt, core, contract, persona, or documents — the only answering instruction is "answer helpfully and plainly," while brevity is instructed at three layers; (2) tools are advertised from the first round on the chat seat, and any prose written beside a tool call is demoted to thinking and never delivered, so the post-tool answer is a fresh generation with no duty to re-cover the earlier parts; (3) the free ERNIE seat is the weakest reader in the map, with no scaffolding. Two narrow real code drops also exist: messages *beginning* with a door shape (`idea:`, `remember:`, `remind me…`) are swallowed whole by the save route, and a second message sent while she is busy overwrote the first in a single queue slot (the queue half is vc111's rework).

**Fix / rule:** Chartered as vc135. Checker history, answered to the owner plainly: the backstage review pass was removed entire in vc115 by design; the surviving output check is journal-only and never checked completeness — before vc135, nothing checked a reply for completeness before it sent.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
