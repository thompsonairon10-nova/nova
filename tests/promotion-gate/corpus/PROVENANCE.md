# Test corpus — provenance

- `sample-good.jsonl`, `sample-bad.jsonl`,
  `sample-empty.jsonl` — the owner's workshop samples,
  copied verbatim from
  `~/workspace/nova-layered-design/workshop/` when this
  lane was built (2026-11-22). They are the reference
  conformance corpus: under `reference-v1` the native
  verifier must match the reference checker's exit code,
  counts, promotable flag, and violations (verbatim, in
  order) on each. The reference scripts themselves are
  never copied into the tool bundle — only these sample
  logs live here, as test data.
- `nova-good.jsonl` — a synthetic LD-3-shaped lifecycle,
  written for this lane in the exact shapes LD-3's
  `NovaAudit` writer emits (schema `nova-audit-1`, device
  object, per-run sequences, snapshot manifest references,
  an LD-2 quarantine lift with its keys unrenamed, and a
  rollback recorded as its own run referencing the earlier
  mint). It passes `nova-v1` and — by design, per
  reconciliations R-1/R-2 in the lane fence — fails
  `reference-v1`.
- `nova-good.export-manifest.json` — the LD-3 export
  manifest for `nova-good.jsonl`, computed from the file
  (SHA-256, bytes, line count, per-run first/last
  sequence) in the shape `NovaAudit.exportManifest`
  writes.
