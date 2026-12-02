# AFLNet

- **Link:** https://github.com/aflnet/aflnet (opened firsthand 2026-11-21;
  Apache-2.0). AFLNet is the stateful network-protocol fuzzer built on AFL —
  the tool, not a dataset.
- **Verified counts:** Bug records shipped as a dataset: **zero**. The README's
  tutorial works one anecdotal example: fuzzing Live555 at a pinned 2018
  commit, where AFLNet found 4 vulnerabilities, 2 of them zero-day at the
  time. The retrospective paper additionally names CVE-2019-7314.
- **Pass evidence:** NONE packaged. The Live555 findings were real and were
  fixed upstream in Live555, but the repo carries no per-bug records, no
  failing tests and no patches — the fixes live in Live555's own history.
- **WHY / HOW:** Only the tutorial narrative for the anecdote; nothing per-bug
  and indexable.
- **Record shape:** Fuzzer source code + tutorial documentation. (Per the task
  rule, only the README/metadata level was read.)
- **Size/format:** GitHub repo (C fuzzer).
- **Licence/maintenance:** Apache-2.0; the repo is a maintained tool project —
  as a tool.
- **Verdict: REJECT** — a fuzzer, not a failure corpus; its one worked example
  is an anecdote whose fixes live upstream.
