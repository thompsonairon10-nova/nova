# Nova — Steps Revert Order

Owner's words, 2026-11-25. Checked against the source code before anything changed.

## The order

- **Remove the new steps** — the floating pill added in build 73 comes out entire: its file, its wiring, its check.
- **Put back what I had** — the display returns to exactly what build 72 shipped: the step line under the logo naming the deed, the "Nova is working" line, and the thinking as it was.
- **His reason:** the new pill only ever says she's *working* — it never shows what she's actually doing. He tested it himself on 73: "I did it just say working."
- **His header stays as it is** — the logo already there is not changed, not covered, not moved.

## What the source check proved (2026-11-25)

- The old display was never removed from 73 — its three files (NovaUnderLogo.kt, NovaStepsView.kt, NovaSteps.kt) are byte-identical to build 72's. The pill was only added on top.
- The pill (NovaStepsTop.kt) is referenced by nothing but itself and NovaMainActivity.
- NovaMainActivity in 73 also carries the mic fix — that stays, byte-exact. The revert touches the pill's lines only.

## What stays

Everything else in build 73 stands untouched: the Linux fix, multi-job part two, the HTML engine, GitHub full power, the agent permissions, agents-only-when-needed, and the mic fix.

## Carried out

Build 74 (vc166 / v15.5.74) — the revert freeze, running 2026-11-25.
