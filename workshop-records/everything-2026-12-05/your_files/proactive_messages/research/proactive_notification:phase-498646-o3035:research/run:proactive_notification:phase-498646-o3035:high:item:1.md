<!-- proactive-explanation:run:proactive_notification:phase-498646-o3035:high:item:1 -->
# Device Care now pushing Optimized — don't let it switch Nova off Unrestricted

## Lookup

`⁨muse.db⁩` references:

| Table | Keys |
| --- | --- |
| `agent.context_items` | `agent_id=b3ee4219-7fe6-4c9c-b9ac-ba1090d8a557`; `agent_id=d35e8865-e06d-4aef-a852-1083238a8885` |
| `agent.message_mailbox` | `submission_id=5278e50b-7e50-e6e8-c75c-432df4e9456b` |
| `runtime.messages` | `message_id=assistant-msg-b68ce485-2daa-4ac1-9f9c-1295664883cb` |
Prepared: ⁨2026-11-19T22:53:40Z⁩.

## Why this matters

Why this matters now: at 22:39:58 UTC (17:39 EST), minutes after v15.5.15 was delivered and downloaded, Samsung Device Care sent a new warning on his A16: "High battery usage was detected in these apps with battery usage set to Unrestricted. Changing to Optimized can make your battery last longer." (source:12). This is the same Device Care thread as this morning — at 07:42 EST it flagged Nova as "crashing frequently" and pushed deep sleep, the main agent warned him not to tap it, and he took her out of deep sleep and set her as default assistant (~/MEMORY.md, DEVICE CARE / DEEP SLEEP entry; memory/2026-11-19.md#L392). Nova needs Battery = Unrestricted to keep background/memory behaviour alive on Samsung (memory/2026-11-10.md#L370), and his Unrestricted setup is what the morning's fix protected. If he taps Device Care's "change to Optimized" for Nova, it throttles exactly the background running (notification relays, background work) he just restored — the mirror image of this morning's trap.

Selected for high priority at ⁨2026-11-19T22:54:39.435259+00:00⁩. Record created ⁨2026-11-19T22:54:40.190777035+00:00⁩; delivery is not yet confirmed.


**Delivery outcome (⁨2026-11-19T22:54:59.985472+00:00⁩):** Sent. Queue state: `⁨delivered⁩`.
Reason: `⁨delivered⁩`.
`⁨agent.message_mailbox.submission_id=5278e50b-7e50-e6e8-c75c-432df4e9456b⁩` resolves the delivery transcript.
<!-- proactive-outcome:proactive_notifier:run:proactive_notification:phase-498646-o3035:high -->
