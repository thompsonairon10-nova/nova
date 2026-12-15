# Nova development

## Phone terminal changes

Keep the task within the requested scope. For terminal history changes, inspect
both the tab lifecycle and the polling loop in NovaMainActivity.kt.

- Save and restore the visible model and cursor together for each tab.
- Invalidate the old polling generation and start polling the selected tab.
- Apply responses only to the active generation and session. Advance the cursor
  after applying the corresponding lines.
- Retry failures from the last accepted cursor. Fetch recent history from zero
  on a fresh app launch and handle a server clear.
- Run `python3 tests/test_phone_terminal_history_contract.py` and compile the
  Kotlin sources. The source checks cover wiring, and device tests cover actual
  rendering and reconnection.
- Review the final diff against every requested item. Report unverified device
  behavior and any blockers. Wait for owner approval before installing an APK.
- For this repair, leave pairing, tokens, connection settings, and phone
  connections untouched.

## Authorized work and responses

Follow the standing guidance in `project/assets/docs/prompts/soul.md`. Respect existing security and approval gates.
