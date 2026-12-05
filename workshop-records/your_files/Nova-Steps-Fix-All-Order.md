# Nova — Steps, Fixed All The Way (order for Nova's agents)

From Harlem. This order REPLACES the earlier steps-feed order and its update — build from this one alone. Everything below is one build, the agents' own, shipped separate from everything else.

## What Harlem wants

The step line under her logo standing the WHOLE time she works — like he had it before — for every kind of work: her own turn, jobs running in parallel, agents on jobs, and while she is thinking. No gaps where the line stands empty while work is live.

## The source facts (checked in her code)

- The line is drawn by the zone in `NovaMainActivity.tickChrome`, fed by `NovaSteps.steps()`.
- **Gap 1 — parallel jobs and agents.** `steps()` returns the active turn's steps alone. Since the parallel-jobs build, each job keeps its steps in its own per-job record (`NovaSteps.steps(ownerKey)`), and they never reach the line. Harlem saw it: the line came up for Nova, never for the jobs running beside her.
- **Gap 2 — thinking.** The zone only counts a step whose type renders in the thread, and `NovaStepsView.stepRendersInThread` throws out `brain` and `model` steps — the thinking and model-call phases. So while she thinks, no step counts, and at the start of a job the line stands empty until the first tool moves.
- The display itself — `NovaSteps`, `NovaUnderLogo`, `NovaStepsView`, the line's rules (whole sentence, 5-second hold, last step standing until the answer renders) — is correct as shipped and is NOT to be redesigned.

## What to build

1. **The feeder** (Gap 1): `NovaChat.zoneStepFor(chatId)` walks the jobs in claim order, skips talk turns, and returns the first work job's currently running step from its per-job record. `tickChrome` takes the feeder first; the shipped `steps()` read stays as fallback. When a job settles, the next job's step takes the line, until all jobs are done. Agents' jobs feed the line the same way — a job is a job.
2. **Thinking steps** (Gap 2): when no tool step is running but a job is live and thinking or calling its model, the line stands with that phase as its step — plain words for what she is doing (thinking it through, working it out), in the line's own form, under the same hold rules. The thinking box keeps streaming exactly as it does; this gives the thinking its step on the line, it does not change the box.
3. One sentence in `steps-and-thinking.md` corrected to match: the line is fed from the jobs' records, thinking included.

## What must NOT change

- No new surface, no restyle, no words added to or removed from the line's form.
- No change to how jobs run, how agents are staffed, or how steps are recorded.
- Once the answer renders, the line clears, as it does now. A straight answer with no work behind it shows no line, as it does now.
- Nothing else. If it is not written here, it does not ship.

## The proof it works

Feed-level checks, all of them: (1) a parallel job's running step reaches the line, and hands over to the next job when it settles; (2) an agent's job running step reaches the line the same way; (3) a job in its thinking phase, no tool moving, holds a step on the line; (4) her foreground turn's step still comes through unchanged. (Workshop reference: StepsFeedFixture, 20/20 — its SF1 leg is the parallel leg; the thinking leg is new with this order.)
