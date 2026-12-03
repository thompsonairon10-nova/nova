# The Unified Loop — Design of Record

Owner's design, 2026-11-21. One loop for all of Nova's coding and debugging.
Reference implementation: `agent_loop.py` in this folder, consolidated from the
owner's filed specimens (see `intake/INDEX.md` for the full lineage and hashes).

## (a) The loop, in the owner's words (condensed faithfully)

It is an autoregressive token-prediction loop conditioned on context and tools.
Each step takes everything in the current context window — system instructions,
conversation history, code/files, and any tool results — and outputs the next
most probable token until a stop condition is hit. Across a turn, the single
loop behaves like this:

1. **Ingest context** — read the prompt, prior turns, state snapshots/files,
   and any tool definitions or schemas.
2. **Attend & reason internally** — track constraints, data structures, edge
   cases, and hypotheses across the sequence being generated.
3. **Emit tokens (text or tool call)** — write the next part of the response,
   or emit a structured tool/function call to inspect, run, or retrieve.
4. **Pause for environment/tool output** — if a tool was called, yield control
   to the harness/runtime, receive the tool output or error back as new
   context, and resume predicting from that updated state.
5. **Terminate** — finish once the response or requested step is complete.

Nothing inside the model switches between a "coder brain" and a "debugger
brain" — the same next-token loop routes attention differently depending on
whether the context calls for specifying behavior (writing) or resolving a
mismatch between expected and observed behavior (debugging).

### The four attention shapes

- **Planning & Reasoning** — when context has a problem statement, attention
  favors decomposing goals, checking constraints, and sequencing dependencies
  before emitting final output.
- **Code Generation** — when context has a spec or interface, attention maps
  requirements directly to syntax, types, and control flow.
- **Debugging & Recovery** — when context contains a stack trace, failed test,
  or unexpected state (observation), attention shifts to comparing intended
  state against actual state, isolating the delta, and emitting a patch or a
  diagnostic tool call.
- **Self-Correction & Adaptation** — if a tool call fails or hits an obstacle,
  that failure becomes the next observation in context; on the next pass the
  same forward pass routes around the blocked path, with no special
  "error-handler loop."

In short: **the loop never changes — only the state inside the context window
changes on each iteration**, which shifts where attention focuses and what
action gets emitted next.

## (b) Settled decisions of record

- **ONE loop for ALL coding and debugging.** Every coding turn and every
  debugging turn runs this single loop; it is not a mode for some tasks.
- **NO app-building in it.** The unified loop covers debugging + coding only;
  app-building stays its own separate road, untouched. (It supersedes the
  separate debugging and coding loops of record from 2026-11-19.)
- **Snapshots at each step** — the owner's standing snapshot law applied inside
  the loop: after every step, before the next pass, the state is written down
  (goal, workspace, history, last observation) and hashed, so a step is
  provable and a bad step rolls back to the last good state.
- **The loop never changes — context state does.** Coding and debugging are
  the same loop fed different context (a spec vs. a mismatch); a failed tool
  call is just the next observation.
- **Rollback rewinds the model too.** The backend re-syncs the conversation
  from the rolled-back history; a rollback that only rewinds files is theatre.
- **Rollback is a budgeted tool, with an uncapped controller door.** The model
  may list snapshots and roll back mid-loop, capped per target step
  (`max_rollbacks_per_step`, default 2) so rewinding cannot become its own
  infinite loop; the external controller may force a rollback (`force=True`)
  with no cap. Her own recovery is capped; the owner's isn't.
- **Checkpoints are atomic and resumable.** Full agent state (goal, workspace,
  history, snapshots, rollback counts) persists as JSON via temp-file + fsync
  + atomic replace — a save lands whole or not at all — and a later process
  resumes with step numbering continuing cleanly. The model may also save a
  checkpoint itself, mid-run, at a milestone — inside a caged checkpoint
  directory it cannot escape.

## (c) Mapping: design beat → where it lives in `agent_loop.py`

| Design beat | Lives in |
|---|---|
| The one loop itself (ingest → emit → pause → resume → terminate) | `UnifiedAgent.run()` — model proposes an action, harness executes it, observation returns as context, repeat until final text or `max_steps` |
| Harness keeps control of every tool call | `GeminiBackend.next_action()` with `automatic_function_calling` disabled; `ToolRegistry.execute()` intercepts, runs, and structures every call |
| Model seam (any provider behind one protocol) | `ModelBackend` protocol; `GeminiBackend` is the reference instance |
| Typed, honestly hashable state | `AgentWorkspace` (`files` / `ast_policy` / `docker_config`) with `to_dict` / `from_dict` / `to_json` / `from_json` and `clone()` |
| Snapshot at each step, hashed | `UnifiedAgent._record_snapshot()` + `_compute_hash()` (SHA-256 over goal + workspace + history); `StateSnapshot` |
| Rollback (state + history, linear timeline) | `UnifiedAgent.rollback(step, force=False)` — restores the snapshot, truncates later snapshots |
| Rollback rewinds the model too | `GeminiBackend._sync_contents()` — detects shrunk history (rollback/resume) and rebuilds the conversation |
| Rollback as a tool, budgeted | `rollback_to_step` / `list_snapshots` tools (`rollback_to_step_handler`, `list_snapshots_handler`); budget enforced in `rollback()` via `rollback_counts_by_step` and `max_rollbacks_per_step` |
| Failure becomes the next observation | `ToolRegistry.execute()` and every handler return structured `Observation(ok=False, …)` — unknown tools, exceptions, gate rejections, timeouts; nothing escapes the loop |
| Static gate before code is stored or run | `AstSafetyPolicy` + `analyze_python_ast()`; gate in `write_file_handler` (pre-write) and re-check of all files in `run_python_docker_handler` (pre-run); violations return line-level reasons as observations |
| Caged runs | `run_python_docker_handler()` — ephemeral container, `--network=none`, memory/swap/CPU/PID limits, read-only rootfs, `--cap-drop=ALL`, `no-new-privileges`, timeout with forced container removal; output tailed to 4,000 chars |
| Atomic, resumable checkpoints | `_atomic_write_json()` (temp + fsync + `os.replace`); `AgentWorkspace.save_checkpoint()` / `load_checkpoint()`; `UnifiedAgent.save_checkpoint()` / `load_checkpoint()` / `to_checkpoint_dict()`; `auto_checkpoint` per step |
| Checkpoint as a tool, path caged | `save_checkpoint_handler()` — paths resolved and proven contained under `UnifiedAgent.checkpoint_dir`; traversal refused |
| Terminate discipline | `max_steps` hard cap with a named `RuntimeError`; final text from the model ends the run and is snapshotted |
| Resume continues step numbering | `UnifiedAgent.run()` starts from `start_step = len(self.snapshots)` |

## (d) What Nova's build still adds beyond this reference

The specimens are the reference skeleton, not her build — she is Kotlin, on a
phone, behind her router. Her harness still needs, beyond anything filed here:

- **An ingest door that classifies sends** — a file or link from the owner
  enters as read-only context (read and report); tools cannot fire on a send
  until a work word is given in Build. No specimen models this.
- **Per-step tool gating** — the specimens offer the full registry every step
  (all-or-nothing); her door/valve must set what each step may touch.
- **Observation size bounds in history** — the runner tools cap output tails,
  but observations in general land in history whole; her raw-dump habit needs
  a bound at the loop level.
- **Snapshots by hash/reference, not deep-copy** — the specimens deep-copy the
  workspace per snapshot, fine at demo scale; her world is files and a
  1.16 GiB payload, so her snapshots record hashes and references.
- **A router backend instead of a single provider** — the specimens hard-wire
  one Gemini backend behind the `ModelBackend` protocol; hers swaps in her
  router (the protocol seam allows exactly that).
- **The static-gate pattern transferred to her Android builder** — the AST
  denylist itself is Python-specific; the pattern (generated code passes a
  static policy check before it compiles or runs, rejections return as
  observations in the same loop) is what transfers.
- **The Docker contract, phone-grade** — no Docker exists in her Linux; the
  contract crosses instead: isolated by default, no network unless the job
  needs it, resources bounded in writing, output capped.

## (e) The hash-collision refinement

The state hash makes no-progress mechanically detectable: **the same state
hash twice means she is standing in a state she has already visited** — no
progress by definition. The harness can catch that itself and force the
rollback question, instead of waiting for the model to notice it is circling.
Attention proposes; the hash disposes.
