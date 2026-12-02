# Episode 12 — Money figures, corrected to the cent (2026-11-20)

**Symptom:** Early entries treated the dedicated key's $100 cap / $99.67 remaining as the money on the account.

**Cause:** The $100 is only the key's spending cap, not the account balance.

**Fix / rule:** Corrected on the record: the account's credit balance is **$19.47** (the owner's screenshot) — that is the fuel; the $100 is only the key's spending cap, and its usage at the checks of record ran $0.33241195 → $0.357569658 → $0.3984 across the evening as his account was used.

Source: NOVA-CODING-DEBUGGING-FULL-REPORT.md (sliced 2026-11-21).
