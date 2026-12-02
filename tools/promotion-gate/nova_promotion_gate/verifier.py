"""Nova Promotion Gate — the verifier.

Two profiles, one library:

- ``reference-v1`` reproduces the owner's reference checker's
  invariants and violation names exactly, so the workshop
  corpus yields the same exit code, counts, promotable flag,
  and violations in the same order. (The reference scripts
  stay in the layered-design workshop as provenance and
  conformance oracle; nothing here imports or copies them.)

- ``nova-v1`` is the only profile that can support promotion
  of Nova's own legs. It includes every reference-v1 rule and
  adds the union requirements of the envelope of record:
  known schema version, real timestamps, the device object
  (complete, and identical across one run), per-run sequence
  integrity, fine-grained event/target fields, error facts on
  blocked/failed lines, snapshot manifest references,
  LD-2 quarantine provenance, rollback verification facts,
  and LD-3 export-manifest integrity.

Two reconciliations with LD-3's writer of record, named in
the lane fence (R-1, R-2):

- R-1 (sandbox honesty): under nova-v1 a run event whose
  payload carries sandbox_isolated / network_egress_disabled
  not-true — or declares sandbox_claimed: true without both
  fields true — violates. A run event carrying neither field
  makes NO sandbox claim (LD-3's local-write lifecycles emit
  exactly that, honestly) and passes, with the run's claim
  recorded as "absent" so the report layer marks proof 3
  UNVERIFIED for it. reference-v1 keeps the oracle semantics:
  every run event must carry both fields, true.

- R-2 (reference resolution): nova-v1 resolves snapshot
  references log-wide in file order — LD-3 records a rollback
  as its own run referencing a snapshot minted in an earlier
  run, and LD-3's own verify resolves the same way.
  reference-v1 keeps the oracle's per-run resolution.

The verifier opens the audit log read-only and hashes it
before and after the run; a changed input hash is a
violation (the evidence moved during verification). It never
writes into the audit stream and never uses the network.
"""

from __future__ import annotations

import json
from collections import defaultdict
from pathlib import Path

from .envelope import (
    DEVICE_FIELDS,
    ENVELOPE_KEYS,
    KNOWN_SCHEMA_VERSIONS,
    VALID_EVENT_TYPES,
    VALID_STATUSES,
    canonical_json,
    is_iso8601,
    sha256_file,
)

PROFILES = ("reference-v1", "nova-v1")


def _empty_counts() -> dict:
    return {
        "total_events": 0,
        "runs_checked": 0,
        "snapshots_minted": 0,
        "quarantines_logged": 0,
        "rollbacks_verified": 0,
    }


def verify_log(
    log_path,
    target_run_id: str | None = None,
    profile: str = "reference-v1",
    export_manifest_path=None,
) -> dict:
    """Verify one audit log. Returns the canonical result
    object the CLI prints and the report generator consumes."""
    if profile not in PROFILES:
        raise ValueError(f"unknown profile: {profile}")
    nova = profile == "nova-v1"
    path = Path(log_path)
    result = {
        "tool": "nova-promotion-gate",
        "profile": profile,
        "promotable": False,
        "log_path": str(path),
        "target_run_id": target_run_id,
        "counts": _empty_counts(),
        "violations": [],
        "runs": {},
        "input_sha256_before": None,
        "input_sha256_after": None,
        "input_changed": False,
    }
    violations: list[str] = result["violations"]
    counts: dict = result["counts"]

    if not path.exists() or not path.is_file():
        violations.append(f"missing_audit_log:{path}")
        return result

    result["input_sha256_before"] = sha256_file(path)

    events_by_run: dict[str, list[tuple[int, dict]]] = defaultdict(list)
    # Log-wide mint registry (file order) for nova-v1's R-2
    # resolution; reference-v1 resolves per run instead.
    global_minted: dict[str, int] = {}

    with path.open("r", encoding="utf-8") as handle:
        raw_lines = handle.readlines()

    for line_no, raw_line in enumerate(raw_lines, start=1):
        stripped = raw_line.strip()
        if not stripped:
            continue
        try:
            record = json.loads(stripped)
        except json.JSONDecodeError as exc:
            violations.append(f"line_{line_no}:invalid_json:{exc.msg}")
            continue
        if not isinstance(record, dict):
            violations.append(f"line_{line_no}:record_not_json_object")
            continue
        missing = sorted(set(ENVELOPE_KEYS) - set(record.keys()))
        if missing:
            violations.append(
                f"line_{line_no}:missing_envelope_keys:{','.join(missing)}"
            )
            continue

        event_type = record.get("event_type")
        status = record.get("status")
        run_id = record.get("run_id")
        payload = record.get("payload")

        if event_type not in VALID_EVENT_TYPES:
            violations.append(f"line_{line_no}:invalid_event_type:{event_type}")
            continue
        if status not in VALID_STATUSES:
            violations.append(f"line_{line_no}:invalid_status:{status}")
            continue
        if not isinstance(run_id, str) or not run_id.strip():
            violations.append(f"line_{line_no}:missing_run_id")
            continue
        if not isinstance(payload, dict):
            violations.append(f"line_{line_no}:payload_not_object")
            continue

        if nova:
            _nova_line_checks(result, record, line_no)

        if event_type == "snapshot":
            snap_id = payload.get("snapshot_id")
            if (
                isinstance(snap_id, str)
                and snap_id.strip()
                and snap_id not in global_minted
            ):
                global_minted[snap_id] = line_no

        if target_run_id and run_id != target_run_id:
            continue

        counts["total_events"] += 1
        events_by_run[run_id].append((line_no, record))

    if counts["total_events"] == 0:
        scope = f"run_id={target_run_id}" if target_run_id else "log"
        violations.append(f"no_events_found_for_{scope}")
        _finish(result, path, export_manifest_path, raw_lines, events_by_run, nova)
        return result

    for run_id, entries in events_by_run.items():
        counts["runs_checked"] += 1
        _verify_run(result, run_id, entries, global_minted, nova)

    _finish(result, path, export_manifest_path, raw_lines, events_by_run, nova)
    return result


def _nova_line_checks(result: dict, record: dict, line_no: int) -> None:
    """Per-line nova-v1 envelope checks, applied during the
    scan (so violations stay in line order)."""
    violations: list[str] = result["violations"]
    payload = record["payload"]
    schema = record.get("schema_version")
    if schema not in KNOWN_SCHEMA_VERSIONS:
        violations.append(f"line_{line_no}:unknown_schema_version:{schema}")
    if not is_iso8601(record.get("timestamp")):
        violations.append(f"line_{line_no}:invalid_timestamp")
    device = record.get("device")
    if not isinstance(device, dict):
        violations.append(f"line_{line_no}:device_not_object")
    else:
        missing_fields = [f for f in DEVICE_FIELDS if f not in device]
        if missing_fields:
            violations.append(
                f"line_{line_no}:device_missing_fields:{','.join(missing_fields)}"
            )
    event_name = payload.get("event")
    if not isinstance(event_name, str) or not event_name.strip():
        violations.append(f"line_{line_no}:missing_payload_event")
    target = payload.get("target")
    if (
        not isinstance(target, dict)
        or not target.get("kind")
        or not target.get("name")
    ):
        violations.append(f"line_{line_no}:missing_payload_target")
    if record.get("status") in ("blocked", "failed"):
        error = payload.get("error")
        if (
            not isinstance(error, dict)
            or not error.get("code")
            or not error.get("message")
        ):
            violations.append(f"line_{line_no}:missing_error_facts")


def _verify_run(
    result: dict,
    run_id: str,
    entries: list[tuple[int, dict]],
    global_minted: dict[str, int],
    nova: bool,
) -> None:
    violations: list[str] = result["violations"]
    counts: dict = result["counts"]
    minted_snapshots: dict[str, int] = {}
    run_ended_ok = False
    has_end_event = False
    snapshot_refs: list[tuple[int, str]] = []
    rollback_refs: list[tuple[int, str]] = []
    device_canonical: str | None = None
    expected_sequence = 1
    sandbox_claim = "absent"

    for line_no, record in entries:
        etype = record["event_type"]
        status = record["status"]
        payload = record["payload"]

        if nova:
            device = record.get("device")
            if isinstance(device, dict):
                canon = canonical_json(device)
                if device_canonical is None:
                    device_canonical = canon
                elif canon != device_canonical:
                    violations.append(
                        f"{run_id}:line_{line_no}:device_identity_changed"
                    )
            seq = payload.get("sequence")
            if not isinstance(seq, int) or isinstance(seq, bool):
                violations.append(f"{run_id}:line_{line_no}:sequence_missing")
            elif seq != expected_sequence:
                violations.append(
                    f"{run_id}:line_{line_no}:sequence_out_of_order"
                    f"(expected={expected_sequence},got={seq})"
                )
                expected_sequence = seq + 1
            else:
                expected_sequence = seq + 1

        if etype == "snapshot":
            snap_id = payload.get("snapshot_id")
            minted_inside = payload.get("minted_inside_mutation") is True
            targets = payload.get("targets")
            if not isinstance(snap_id, str) or not snap_id.strip():
                violations.append(f"{run_id}:line_{line_no}:snapshot_missing_id")
            elif snap_id in minted_snapshots:
                violations.append(
                    f"{run_id}:line_{line_no}:duplicate_snapshot_id:{snap_id}"
                )
            else:
                minted_snapshots[snap_id] = line_no
                counts["snapshots_minted"] += 1
            if not minted_inside:
                violations.append(
                    f"{run_id}:line_{line_no}:snapshot_not_minted_inside_mutation"
                )
            if not isinstance(targets, list) or len(targets) == 0:
                violations.append(
                    f"{run_id}:line_{line_no}:snapshot_missing_targets"
                )
            if status != "ok":
                violations.append(
                    f"{run_id}:line_{line_no}:snapshot_failed_status:{status}"
                )
            if nova:
                if not payload.get("manifest_ref"):
                    violations.append(
                        f"{run_id}:line_{line_no}:snapshot_missing_manifest_ref"
                    )
                if not payload.get("manifest_sha256"):
                    violations.append(
                        f"{run_id}:line_{line_no}:snapshot_missing_manifest_hash"
                    )

        elif etype == "run":
            if nova:
                iso = payload.get("sandbox_isolated")
                egress = payload.get("network_egress_disabled")
                claimed = payload.get("sandbox_claimed") is True
                if iso is True and egress is True:
                    sandbox_claim = "claimed"
                elif iso is not None or egress is not None or claimed:
                    sandbox_claim = "false"
                    if iso is not None and iso is not True:
                        violations.append(
                            f"{run_id}:line_{line_no}:run_sandbox_claim_false"
                        )
                    if egress is not None and egress is not True:
                        violations.append(
                            f"{run_id}:line_{line_no}:run_egress_claim_false"
                        )
                    if claimed and (iso is not True or egress is not True):
                        violations.append(
                            f"{run_id}:line_{line_no}:run_gate_run_missing_sandbox_claims"
                        )
            else:
                if payload.get("sandbox_isolated") is not True:
                    violations.append(
                        f"{run_id}:line_{line_no}:run_not_sandbox_isolated"
                    )
                if payload.get("network_egress_disabled") is not True:
                    violations.append(
                        f"{run_id}:line_{line_no}:run_network_egress_not_disabled"
                    )

            snap_ref = payload.get("snapshot_id")
            if isinstance(snap_ref, str) and snap_ref.strip():
                snapshot_refs.append((line_no, snap_ref))

            if record.get("phase") == "end":
                has_end_event = True
                if (
                    status == "ok"
                    and payload.get("exit_code") == 0
                    and payload.get("output_verified") is True
                ):
                    run_ended_ok = True
                else:
                    violations.append(
                        f"{run_id}:line_{line_no}:run_end_not_clean"
                        f"(status={status},exit={payload.get('exit_code')},"
                        f"verified={payload.get('output_verified')})"
                    )
            elif status in {"blocked", "failed"}:
                violations.append(
                    f"{run_id}:line_{line_no}:run_phase_"
                    f"{record.get('phase')}_status_{status}"
                )

        elif etype == "quarantine":
            counts["quarantines_logged"] += 1
            if status != "quarantined":
                violations.append(
                    f"{run_id}:line_{line_no}:quarantine_bad_status:{status}"
                )
            if not payload.get("reason") or not payload.get("quarantine_path"):
                violations.append(
                    f"{run_id}:line_{line_no}:quarantine_missing_reason_or_path"
                )
            if nova:
                if not payload.get("source"):
                    violations.append(
                        f"{run_id}:line_{line_no}:quarantine_missing_source"
                    )
                if not payload.get("sha256"):
                    violations.append(
                        f"{run_id}:line_{line_no}:quarantine_missing_payload_hash"
                    )

        elif etype == "rollback":
            snap_id = payload.get("snapshot_id")
            if not isinstance(snap_id, str) or not snap_id.strip():
                violations.append(
                    f"{run_id}:line_{line_no}:rollback_missing_snapshot_id"
                )
            else:
                rollback_refs.append((line_no, snap_id))
            if status != "rolled_back" or payload.get("state_verified_clean") is not True:
                violations.append(
                    f"{run_id}:line_{line_no}:rollback_unverified_clean"
                    f"(status={status},clean={payload.get('state_verified_clean')})"
                )
            else:
                counts["rollbacks_verified"] += 1
            if nova:
                if not payload.get("verify_method"):
                    violations.append(
                        f"{run_id}:line_{line_no}:rollback_missing_verify_method"
                    )
                if not payload.get("post_state_manifest_sha256"):
                    violations.append(
                        f"{run_id}:line_{line_no}:rollback_missing_post_state_manifest"
                    )

    # Reference resolution: per-run under reference-v1,
    # log-wide in file order under nova-v1 (R-2).
    registry = global_minted if nova else minted_snapshots
    for line_no, snap_ref in snapshot_refs:
        mint_line = registry.get(snap_ref)
        if mint_line is None:
            violations.append(
                f"{run_id}:line_{line_no}:references_unknown_snapshot:{snap_ref}"
            )
        elif mint_line > line_no:
            violations.append(
                f"{run_id}:line_{line_no}:snapshot_minted_after_run_event:{snap_ref}"
            )
    for line_no, snap_ref in rollback_refs:
        mint_line = registry.get(snap_ref)
        if mint_line is None:
            violations.append(
                f"{run_id}:line_{line_no}:rollback_unknown_snapshot:{snap_ref}"
            )
        elif mint_line > line_no:
            violations.append(
                f"{run_id}:line_{line_no}:rollback_before_snapshot_minted:{snap_ref}"
            )

    has_run_events = any(rec["event_type"] == "run" for _, rec in entries)
    if has_run_events and not run_ended_ok and not rollback_refs:
        violations.append(
            f"{run_id}:incomplete_run_without_verified_end_or_rollback"
        )
    if nova:
        has_snapshot_events = any(
            rec["event_type"] == "snapshot" for _, rec in entries
        )
        if (has_run_events or has_snapshot_events) and not has_end_event:
            violations.append(f"{run_id}:run_missing_end_event")

    result["runs"][run_id] = {
        "sandbox_claim": sandbox_claim if nova else "claimed-or-violation",
        "ended_ok": run_ended_ok,
        "events": len(entries),
    }


def _finish(
    result: dict,
    path: Path,
    export_manifest_path,
    raw_lines: list[str],
    events_by_run: dict,
    nova: bool,
) -> None:
    violations: list[str] = result["violations"]
    result["input_sha256_after"] = sha256_file(path)
    if (
        result["input_sha256_before"] is not None
        and result["input_sha256_after"] != result["input_sha256_before"]
    ):
        result["input_changed"] = True
        violations.append("input_changed_during_verification")

    if nova and export_manifest_path:
        _check_export_manifest(result, path, export_manifest_path, raw_lines)

    result["promotable"] = (
        result["counts"]["total_events"] > 0 and len(violations) == 0
    )


def _check_export_manifest(
    result: dict, path: Path, export_manifest_path, raw_lines: list[str]
) -> None:
    """LD-3 export integrity: the manifest must name this
    log's segment with the hash, byte count, and line count
    the file actually has, and each run's first/last sequence
    must match the record. A clean-boundary truncation fails
    here: the manifest names more than the file holds."""
    violations: list[str] = result["violations"]
    mpath = Path(export_manifest_path)
    try:
        manifest = json.loads(mpath.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError):
        violations.append(f"export_manifest_unreadable:{mpath}")
        return
    if not isinstance(manifest, dict):
        violations.append("export_manifest_not_object")
        return
    if manifest.get("schema_version") not in KNOWN_SCHEMA_VERSIONS:
        violations.append(
            f"export_manifest_unknown_schema:{manifest.get('schema_version')}"
        )
    segments = manifest.get("segments")
    entry = None
    if isinstance(segments, list):
        for seg in segments:
            if isinstance(seg, dict) and seg.get("file") == path.name:
                entry = seg
                break
    if entry is None:
        violations.append(f"export_manifest_missing_segment:{path.name}")
        return
    actual_sha = sha256_file(path)
    if entry.get("sha256") != actual_sha:
        violations.append("export_manifest_hash_mismatch")
    try:
        actual_bytes = path.stat().st_size
    except OSError:
        actual_bytes = None
    if entry.get("bytes") != actual_bytes:
        violations.append(
            f"export_manifest_bytes_mismatch"
            f"(manifest={entry.get('bytes')},actual={actual_bytes})"
        )
    if entry.get("lines") != len(raw_lines):
        violations.append(
            f"export_manifest_lines_mismatch"
            f"(manifest={entry.get('lines')},actual={len(raw_lines)})"
        )
    runs = manifest.get("runs")
    if isinstance(runs, dict):
        actual: dict[str, list[int]] = {}
        for raw in raw_lines:
            try:
                rec = json.loads(raw)
            except json.JSONDecodeError:
                continue
            if not isinstance(rec, dict):
                continue
            rid = rec.get("run_id")
            payload = rec.get("payload")
            if isinstance(rid, str) and isinstance(payload, dict):
                seq = payload.get("sequence")
                if isinstance(seq, int) and not isinstance(seq, bool):
                    actual.setdefault(rid, []).append(seq)
        for rid, bounds in runs.items():
            seqs = actual.get(rid)
            if not seqs:
                violations.append(f"export_manifest_run_absent:{rid}")
                continue
            if (
                not isinstance(bounds, dict)
                or bounds.get("first_sequence") != min(seqs)
                or bounds.get("last_sequence") != max(seqs)
            ):
                violations.append(f"export_manifest_sequence_mismatch:{rid}")


def exit_code_for(result: dict) -> int:
    return 0 if result.get("promotable") else 1
