# Nova — Steps Feed Fix Order

From Harlem, through the workshop. Build this exactly as written — nothing added, nothing taken out.

## What is wrong

Her step line under the logo — the line that names what she is doing while she works — only shows steps for her own foreground turn. When a job runs in parallel, in the background, its steps never reach the line. Harlem saw it on his phone: the line came up for Nova, never for the parallel jobs.

The display itself is NOT broken and must NOT be changed. The feed that carries the steps to it is what is cut.

## The source facts (checked in her code)

- The line is drawn by the zone in `NovaMainActivity.tickChrome`. It reads only `NovaSteps.steps()` — the face-scoped read, which returns the active turn's steps alone.
- Since the parallel-jobs build, each job's steps live in its own per-job record (`NovaSteps.steps(ownerKey)` over the live ledger). They are never mirrored into the feed the line reads.
- Her own talk-note road already proves it: `NovaChat.liveDoingFor` reads `NovaSteps.live` directly per job, because the line's feed does not carry parallel jobs.
- `NovaSteps`, `NovaUnderLogo`, and `NovaStepsView` are correct as shipped. Do not touch them.

## What to build

1. A feeder: `NovaChat.zoneStepFor(chatId)` — walks the jobs in claim order, skips talk turns, and returns the first work job's currently running, renderable step from its per-job record. When that job settles, the next job's step takes over, until all jobs are done.
2. `tickChrome` takes the feeder's step FIRST. The shipped `steps()` read stays as the fallback. The line's own rules — the whole sentence, the 5-second minimum hold, the last step standing until the answer renders — stay exactly as they are.
3. One sentence in `steps-and-thinking.md` corrected to say the line is fed from the jobs' records, not the face's turn alone.

## What must NOT change

- No display change: no new surface, no restyle, no words added or removed from the line.
- No change to how parallel jobs run or record their steps.
- Nothing else in this order. If it is not written here, it does not ship.

## The proof it works

A check at the feed level, not the display: a job running in parallel writes a running step → the line's feed carries that step → when the job settles, the feed hands over to the next job. And the foreground turn's step still comes through the same feed, unchanged. (Workshop reference: StepsFeedFixture, 20/20, leg SF1 is the parallel leg.)
