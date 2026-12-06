# Episode 5 — The auto-briefing that would not stop (2026-11-20 → vc133)

**Symptom:** Her automatic "Here's your day" briefing kept posting into chat — PC-link failures, goals, ideas, weather — after the owner had asked her to stop it, and he wanted the PC link, goals, and ideas out of the chat (the owner's screenshots + words).

**Cause:** The briefing composer had exactly **one** trigger (at the head of her send path, before his message is even appended) and **no toggle, setting, or chat command existed anywhere** — which is why telling her in chat could never work. The PC failures reached chat only as failed actions inside the briefing's attention section.

**Fix / rule:** vc133 removed the trigger and the briefing machinery entire. His narrowing the same evening stands in the build: the PC link and all its machinery stay; her personality is unchanged; automatic ideas/goals keep filing into their own tabs — only the chat posting died.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
