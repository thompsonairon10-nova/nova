# Episode 10 — The wrong key, refused (vc128's bake, 2026-11-20)

**Symptom:** The first key pasted for the bake failed its live check — no spending cap, $0 usage, no expiry — i.e., not the dedicated key of record.

**Cause:** The pasted key was not the dedicated key of record, as shown by the live check (no spending cap, $0 usage, no expiry).

**Fix / rule:** The bake stopped on the spot (the standing rule: verify the key live before every bake — cap, expiry, usage — and stop on any mismatch; the value is never written into any file, memory, or log). The second paste verified exactly (cap $100, spent $0.33241195 at that check) and the bake proceeded. The same discipline refused a pasted GitHub token earlier that day (06:09 EST): it was never recorded, never used, never stored, never passed to any build — treated as exposed on sight, and the owner was told to revoke it (revocation still unconfirmed in the records).

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
