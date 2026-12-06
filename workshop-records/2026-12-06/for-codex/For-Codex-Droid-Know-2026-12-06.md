# For Codex — the Droid know, and what to do with it

Owner's order, 2026-12-06: "Take the know but tell codex what to do"

Source: github.com/Zfinix/droid ("Droid" by Aster, Apache-2.0) — an agent that drives an Android phone's screen through an accessibility service. Read for the know only. **No droid code is copied into Nova, nothing from that repo is run, and nothing enters Nova except through a build on the owner's word.** Different stack entirely (a Rust agent shipped as a native library vs Nova's Kotlin + her Linux) — this is design knowledge, not parts.

## The know — what they solved, and how

1. **One body, many callers.** A single accessibility service owns the screen. The on-phone agent, outside MCP clients (Claude Code, Codex, Cursor), and editors over ACP all reach that SAME service through one small client (`asterctl`) over an abstract Unix socket (`@aster-eyes` — no file on disk, no permissions to get wrong, ~150µs to connect). Nobody gets a second pair of hands; every caller gets the same eyes.

2. **Receipt + diff — proof over claims.** Every action returns two lines: the receipt (the system accepted the event) and what actually changed (a diff of the screen tree, or pixels + OCR on blind/canvas screens). An empty diff prints `warning: nothing on screen changed; treat as not done`. A receipt alone is never reported as success.

3. **One target grammar, graceful fallback.** Every verb takes the same target forms — an element index from the map, a pixel pair, a grid cell, an OCR block — so when the accessibility tree is blind (canvas apps expose one element with nothing inside), the agent falls back tree → grid → OCR without learning a new syntax.

4. **Intent verbs skip the screen.** Where a system intent exists (open, settings, notifications, dial, sms, url, alarm, timer, event, media, volume), it is ONE call instead of a dozen read-tap steps that can each go wrong. Screen-driving is the fallback, not the first road.

5. **Consent lives in the chat.** A phone has no terminal to answer a permission prompt, so before a risky action the agent states the concrete effect and waits for a yes — buttons in the app, or "yes, always, or no" on the chat bridges. Same shape as Nova's approval cards.

6. **Runs score themselves and become skills.** After a run it scores its own rounds, keeps the shortest path, and saves it as a skill (`/learn` teaches a routine the same way). History keeps the receipts: sessions, turns, tool calls, tokens.

7. **Self-wake checkins.** The agent schedules its own wake-ups, ends the turn, and returns when the timer fires (`/checkins`, `/cron`) — rider checks, chunked recordings, anything needing a later look.

8. **Supervision with backoff.** A foreground service supervises the agent process and restarts it with backoff (5s → 5min); binaries/skills/instructions refresh on every service start, with install paths rebuilt rather than trusted.

## What Codex is to do with it

These are design tasks on Nova's side of the wall. Each lands as a proposal or a build leg ONLY on the owner's word — this document authorizes study and proposals, not silent changes.

A. **Receipt + diff for Nova's phone-control verbs.** Nova's automation road (NovaAutoRun and the doors it drives) should return, for every action, what actually changed — and treat an empty change as NOT DONE, in the step record and in what she reports. Draft the change against the shipped source and show the owner the diff before it rides any build. This is the same family as his master law: no fluff, all real runtime.

B. **One-service shape vs the PC link (audit spot item E8).** The PC link discards work frames in both directions (already leg 8 of build 142's list). Study how droid keeps ONE service as the single door for every caller, and whether NovaLink's frame handling should be re-shaped the same way — one door, every caller through it, frames answered or refused with a receipt, never silently dropped. Proposal only; the fix itself rides 142's leg as ordered.

C. **Intent-first audit of her automation verbs.** List where Nova screen-drives through many steps for something an Android intent does in one call (settings toggles, dial, sms, alarms, media). One page: the step-road she takes today vs the intent that replaces it. Owner picks what changes.

D. **Scored runs → her lessons.** Her always-learn standard already distills what she does into the cabinet. Compare droid's scoring (rounds scored, shortest path kept, receipts retained) against her lesson records and note, in one page, what her lessons are missing — scoring and path-shortening are the two candidate additions. Design note only; her memory law is untouched (personal memory still waits for his word; this is knowledge/lessons machinery).

E. **Consent wording check.** Compare droid's "state the concrete effect, wait for yes/always/no" against Nova's approval card wording. If hers ever states less than the concrete effect, that's a defect — report it with the file and line.

## Boundaries

- Nothing copied: no droid code, prompts, or skills enter Nova. If the owner ever orders an adaptation, Apache-2.0 attribution rides with it.
- Nothing from that repo is run, installed, or built here.
- The owner's laws stand over all of it: Law 18 / Don't-Add (nothing in his app without asking), Transparent Change Control (proposals separate from applied edits), money lock and account lock untouched.
