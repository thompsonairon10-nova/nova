# Rollback Procedure — NovaPhone + Nova Powers (prepared 2026-12-21)

Use only if a new build misbehaves on the phone or the Mac runtime regresses.
Never touches pairing/vault/keystore files; no secret values here.

## A. Phone APK rollback (keep data & pairing)
1. Previous known-good APK lineage: the installed vc342 (`15.5.250`) was running
   before; the vc343 file built earlier sits at `~/nova/build/Nova-parity-dev.apk`
   (overwritten on each build — copy the next good APK aside before building again:
   `cp ~/nova/build/Nova-parity-dev.apk ~/nova/build/archive/Nova-vcNNN.apk`).
2. Install the archived good APK over the bad one (same lineage signer `88ab6132…`,
   `-r` keeps app data/pairing):
   `adb -s <serial> install -r ~/nova/build/archive/<good>.apk`
3. Verify: `adb shell dumpsys package com.nova.agent | grep -E "versionCode|lastUpdateTime"`,
   `pidof`, `logcat -d -t 300 | grep -c "FATAL EXCEPTION"`.
4. If the bad build cannot start, `adb shell am force-stop com.nova.agent` first.
   Never uninstall (uninstall erases the vault + pairing).

## B. Source rollback (git, no force-push)
Each verified milestone is a commit on `main`:
- vc343 baseline (settings restorations + Phase-1 collective): nova `d99b45a`
- remote handoff state: `0170e2e` (nova) / `3947b90` (CLI) / `5994556` (combine)
- source-scan gate fix: nova `bd5ec00`
- Phase 2 stability: nova `54a631d`, CLI `26a6e13`, combine `6b8c05f`
- Phase 3 perf: nova `3059cfb`, CLI `6e7f169`, combine `d2a4686`

Revert one commit (safe, creates a new commit):
`git -C ~/nova revert --no-edit <hash>` (same for `~/Nova-Powers-CLI`, `~/combine`).
Then `bash tools/refresh-repository-knowledge.sh` in each repo and push `main` (no force).

## C. Mac runtime rollback
- `launchctl kickstart -k gui/$(id -u)/com.nova.powers.pc` restarts the PC server
  (term-sync/web only — pairing listener 17655 and stream server are not restarted).
- Old terminal windows keep running old code until reopened.

## D. File-level rollback
- Any edit inside a turn can be reverted with the transaction snapshot tool
  (`transaction snapshot/restore`, hash-verified) — collective verify failure with
  `rollback:true` restores it automatically.
- Self-heal snapshots/restores on failed post-check.
- Durable jobs interrupted by process death are marked INTERRUPTED, never auto-replayed.

## E. Memory/experience data
- `~/.nova-cli/memory/experience.jsonl` is capped (2000 rows, trimmed to 1500).
- Facts can be removed with `SisterMind.forget(key)`; no bulk reset needed.

## F. If pairing looks broken
Do NOT rotate secrets or restart pairing. Read-only: `curl -s http://127.0.0.1:17655/health`
(`clients:1, roads:["tunnel"]` = healthy). Report to the owner; pairing changes need the
owner's explicit order.
