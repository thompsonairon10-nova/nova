# Nova Promotion Gate

Nova's own device-proof gate tool: a versioned NovaLinux
command that verifies an append-only JSONL audit record and
generates the device-verification report for a verification
case. It is Nova's maintained machinery — rewritten and
structured as her own modules, versioned with the tree,
pinned in a bundle manifest, and covered by her fixtures.

The owner's sent `verify_promotion_gate.py` and
`generate_device_report.py` are the behavioural reference
and conformance oracle for this tool. They remain in the
layered-design workshop as provenance; they are **not**
shipped, imported, copied into this bundle, or invoked by
the production tool.

## Commands

```text
nova-promotion-gate verify <audit.jsonl> [--run-id <id>]
    [--profile reference-v1|nova-v1]
    [--export-manifest <export-manifest.json>]
nova-promotion-gate report <case-input.json>
    --out <report.md> --json-out <report.json>
```

- `verify` prints one canonical JSON result and exits 0
  only when the selected record is complete and
  violation-free under the named profile. `reference-v1`
  reproduces the reference checker's invariants and
  violation names; `nova-v1` adds the envelope-of-record
  union (device object, per-run sequence, manifest
  references, LD-2 quarantine provenance, LD-3 export
  integrity) and is the only profile that can support
  promotion of Nova's own legs.
- `report` builds a verification case's report (Markdown +
  structured JSON twin) from the same result object the
  library returns. The generated decision is always
  `HOLD_DO_NOT_PROMOTE`.

## The standing rule

The checker never promotes anything. A clean exit means the
*record* passed the named profile — it does not prove the
phone did what the record says. Promotion is the owner's
decision, recorded in the append-only, hash-chained
promotion ledger (`archive/device-proofs/ledger.jsonl`);
Nova prepares and records, the owner decides. No report,
incomplete evidence, or a truncated record is a failure,
not a pass; a clean checker exit never overrides a device
contradiction or an unverified critical signal — HOLD wins;
`SMOKE_PROVEN` is not `PROMOTED`.

## Layout

```text
nova_promotion_gate/
  envelope.py   the envelope of record (one statement)
  verifier.py   the two profiles, one library
  casefile.py   case input + leg-manifest validation
  report.py     the report generator (decision: HOLD)
  ledger.py     the hash-chained ledger + derived states
  __main__.py   the two command faces
VERSION         the tool version (the bundle pin names it)
```

Standard library only. No network. The verifier opens the
audit log read-only and hashes it before and after the run;
a changed input hash is a violation.
