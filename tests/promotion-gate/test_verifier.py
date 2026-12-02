"""Verifier tests — Nova Promotion Gate.

Two halves:

1. Reference conformance (design section 7.1): the workshop
   corpus under reference-v1 must match the owner's reference
   checker semantically — exit code, counts, promotable flag,
   and violations verbatim and in order. The expected values
   below are the oracle's own outputs on this corpus,
   recorded when the native tool was built.

2. Nova-profile mutations (sections 7.2 and 7.5): each case
   starts from the known-good LD-3-shaped lifecycle in
   corpus/nova-good.jsonl and mutates one fact; the expected
   result is failure with the named violation.
"""

from __future__ import annotations

import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent.parent / "tools" / "promotion-gate"))

from nova_promotion_gate.verifier import verify_log  # noqa: E402

CORPUS = Path(__file__).resolve().parent / "corpus"

EXPECTED_BAD_VIOLATIONS = [
    "line_2:invalid_json:Expecting property name enclosed in double quotes",
    "run_demo_bad:line_3:snapshot_not_minted_inside_mutation",
    "run_demo_bad:line_4:quarantine_bad_status:ok",
    "run_demo_bad:line_4:quarantine_missing_reason_or_path",
    "run_demo_bad:line_5:rollback_unverified_clean(status=rolled_back,clean=False)",
    "run_demo_bad:line_6:run_end_not_clean(status=failed,exit=3,verified=False)",
    "run_demo_bad:line_1:snapshot_minted_after_run_event:snap_late",
]


def load_lines(name: str) -> list[dict]:
    return [
        json.loads(line)
        for line in (CORPUS / name).read_text(encoding="utf-8").splitlines()
        if line.strip()
    ]


def write_tmp(records: list, suffix: str = ".jsonl") -> Path:
    handle = tempfile.NamedTemporaryFile(
        "w", suffix=suffix, delete=False, encoding="utf-8"
    )
    with handle:
        for rec in records:
            if isinstance(rec, str):
                handle.write(rec + "\n")
            else:
                handle.write(json.dumps(rec) + "\n")
    return Path(handle.name)


def verify_records(records: list, profile: str = "nova-v1", **kw) -> dict:
    return verify_log(write_tmp(records), profile=profile, **kw)


class ReferenceConformance(unittest.TestCase):
    def test_good_log(self):
        result = verify_log(CORPUS / "sample-good.jsonl")
        self.assertTrue(result["promotable"])
        self.assertEqual(
            result["counts"],
            {
                "total_events": 4,
                "runs_checked": 1,
                "snapshots_minted": 1,
                "quarantines_logged": 1,
                "rollbacks_verified": 0,
            },
        )
        self.assertEqual(result["violations"], [])

    def test_good_log_run_slice(self):
        result = verify_log(
            CORPUS / "sample-good.jsonl", target_run_id="run_demo_good"
        )
        self.assertTrue(result["promotable"])

    def test_bad_log_seven_violations_verbatim(self):
        result = verify_log(CORPUS / "sample-bad.jsonl")
        self.assertFalse(result["promotable"])
        self.assertEqual(result["violations"], EXPECTED_BAD_VIOLATIONS)
        self.assertEqual(result["counts"]["total_events"], 5)

    def test_empty_log(self):
        result = verify_log(CORPUS / "sample-empty.jsonl")
        self.assertFalse(result["promotable"])
        self.assertEqual(result["violations"], ["no_events_found_for_log"])

    def test_missing_log(self):
        result = verify_log(CORPUS / "does-not-exist.jsonl")
        self.assertFalse(result["promotable"])
        self.assertEqual(len(result["violations"]), 1)
        self.assertTrue(result["violations"][0].startswith("missing_audit_log:"))

    def test_rollback_without_clean_end_passes_reference_completeness(self):
        # Section 7.2: a run with a verified rollback and no
        # clean end passes the completeness rule (reference).
        records = [
            {
                "schema_version": "1", "timestamp": "2026-11-21T21:19:00Z",
                "run_id": "r1", "device": "SAMPLE",
                "event_type": "snapshot", "phase": "mutation", "status": "ok",
                "payload": {"snapshot_id": "s1", "minted_inside_mutation": True,
                            "targets": ["a.json"]},
            },
            {
                "schema_version": "1", "timestamp": "2026-11-21T21:19:00Z",
                "run_id": "r1", "device": "SAMPLE",
                "event_type": "run", "phase": "start", "status": "ok",
                "payload": {"sandbox_isolated": True,
                            "network_egress_disabled": True,
                            "snapshot_id": "s1"},
            },
            {
                "schema_version": "1", "timestamp": "2026-11-21T21:19:00Z",
                "run_id": "r1", "device": "SAMPLE",
                "event_type": "rollback", "phase": "recovery",
                "status": "rolled_back",
                "payload": {"snapshot_id": "s1", "state_verified_clean": True},
            },
        ]
        result = verify_records(records, profile="reference-v1")
        self.assertTrue(result["promotable"], result["violations"])
        # nova-v1 is stricter: LD-3 closes every run with an
        # end event, so the same shape fails there by name.
        result_nova = verify_records(records, profile="nova-v1")
        self.assertFalse(result_nova["promotable"])
        self.assertTrue(
            any("run_missing_end_event" in v for v in result_nova["violations"])
        )


class NovaProfile(unittest.TestCase):
    def setUp(self):
        self.good = load_lines("nova-good.jsonl")

    def assert_violation(self, records, needle, **kw):
        result = verify_records(records, **kw)
        self.assertFalse(result["promotable"], f"expected failure: {needle}")
        self.assertTrue(
            any(needle in v for v in result["violations"]),
            f"{needle} not in {result['violations']}",
        )
        return result

    def test_ld3_lifecycle_passes_nova_v1(self):
        # Section 7.5, LD-3 leg: snapshot minted inside the
        # call, run mutation, clean end, quarantine lifted
        # with LD-2's keys, rollback in its own run verified
        # against the earlier mint (R-2).
        result = verify_records(self.good)
        self.assertTrue(result["promotable"], result["violations"])
        self.assertEqual(result["counts"]["total_events"], 8)
        self.assertEqual(result["counts"]["rollbacks_verified"], 1)
        self.assertEqual(result["runs"]["turn-1001"]["sandbox_claim"], "absent")

    def test_ld3_lifecycle_fails_reference_v1_by_design(self):
        # R-1/R-2 contrast: the honest LD-3 record makes no
        # sandbox claim and rolls back across runs, so the
        # reference profile must refuse it by name.
        result = verify_records(self.good, profile="reference-v1")
        self.assertFalse(result["promotable"])
        self.assertTrue(
            any("run_not_sandbox_isolated" in v for v in result["violations"])
        )
        self.assertTrue(
            any("rollback_unknown_snapshot" in v for v in result["violations"])
        )

    def test_missing_envelope_keys(self):
        for key in (
            "schema_version", "timestamp", "run_id", "device",
            "event_type", "phase", "status", "payload",
        ):
            records = load_lines("nova-good.jsonl")
            del records[0][key]
            self.assert_violation(records, "missing_envelope_keys")

    def test_unknown_schema_and_bad_timestamp(self):
        records = load_lines("nova-good.jsonl")
        records[0]["schema_version"] = "nova-audit-99"
        self.assert_violation(records, "unknown_schema_version")
        records = load_lines("nova-good.jsonl")
        records[0]["timestamp"] = "yesterday-ish"
        self.assert_violation(records, "invalid_timestamp")

    def test_unknown_event_status_payload_forms(self):
        records = load_lines("nova-good.jsonl")
        records[0]["event_type"] = "teleport"
        self.assert_violation(records, "invalid_event_type")
        records = load_lines("nova-good.jsonl")
        records[0]["status"] = "shrug"
        self.assert_violation(records, "invalid_status")
        records = load_lines("nova-good.jsonl")
        records[0]["payload"] = ["not", "an", "object"]
        self.assert_violation(records, "payload_not_object")
        records = load_lines("nova-good.jsonl")
        records[0]["run_id"] = "  "
        self.assert_violation(records, "missing_run_id")

    def test_device_object_rules(self):
        records = load_lines("nova-good.jsonl")
        del records[0]["device"]["api"]
        self.assert_violation(records, "device_missing_fields")
        records = load_lines("nova-good.jsonl")
        records[2]["device"] = dict(records[2]["device"], model="OTHER")
        self.assert_violation(records, "device_identity_changed")

    def test_sequence_gap_duplicate_regression(self):
        records = load_lines("nova-good.jsonl")
        records[3]["payload"]["sequence"] = 9
        self.assert_violation(records, "sequence_out_of_order")
        records = load_lines("nova-good.jsonl")
        records[3]["payload"]["sequence"] = 3
        self.assert_violation(records, "sequence_out_of_order")
        records = load_lines("nova-good.jsonl")
        del records[0]["payload"]["sequence"]
        self.assert_violation(records, "sequence_missing")

    def test_missing_event_and_target(self):
        records = load_lines("nova-good.jsonl")
        del records[0]["payload"]["event"]
        self.assert_violation(records, "missing_payload_event")
        records = load_lines("nova-good.jsonl")
        del records[0]["payload"]["target"]
        self.assert_violation(records, "missing_payload_target")

    def test_snapshot_mutations(self):
        records = load_lines("nova-good.jsonl")
        del records[0]["payload"]["snapshot_id"]
        self.assert_violation(records, "snapshot_missing_id")
        records = load_lines("nova-good.jsonl")
        records[0]["payload"]["minted_inside_mutation"] = False
        self.assert_violation(records, "snapshot_not_minted_inside_mutation")
        records = load_lines("nova-good.jsonl")
        records[0]["payload"]["targets"] = []
        self.assert_violation(records, "snapshot_missing_targets")
        records = load_lines("nova-good.jsonl")
        records[0]["status"] = "failed"
        records[0]["payload"]["error"] = {"code": "x", "message": "y"}
        self.assert_violation(records, "snapshot_failed_status")
        records = load_lines("nova-good.jsonl")
        del records[0]["payload"]["manifest_sha256"]
        self.assert_violation(records, "snapshot_missing_manifest_hash")
        records = load_lines("nova-good.jsonl")
        dup = json.loads(json.dumps(records[0]))
        dup["payload"]["sequence"] = 7
        records.insert(6, dup)
        self.assert_violation(records, "duplicate_snapshot_id")

    def test_snapshot_reference_ordering(self):
        # Section 7.5: the same lifecycle with the snapshot
        # event moved after the mutation fails ordering.
        records = load_lines("nova-good.jsonl")
        snap = records.pop(0)
        for rec in records[:5]:
            rec["payload"]["sequence"] -= 1
        snap["payload"]["sequence"] = 3
        records.insert(2, snap)
        self.assert_violation(records, "snapshot_minted_after_run_event")
        records = load_lines("nova-good.jsonl")
        records[1]["payload"]["snapshot_id"] = "snap-never-minted"
        self.assert_violation(records, "references_unknown_snapshot")

    def test_run_end_rules(self):
        records = load_lines("nova-good.jsonl")
        del records[5]
        self.assert_violation(records, "incomplete_run_without_verified_end_or_rollback")
        records = load_lines("nova-good.jsonl")
        records[5]["payload"]["exit_code"] = 3
        self.assert_violation(records, "run_end_not_clean")
        records = load_lines("nova-good.jsonl")
        records[5]["payload"]["output_verified"] = False
        self.assert_violation(records, "run_end_not_clean")

    def test_sandbox_claim_rules(self):
        records = load_lines("nova-good.jsonl")
        records[1]["payload"]["sandbox_isolated"] = False
        records[1]["payload"]["network_egress_disabled"] = True
        self.assert_violation(records, "run_sandbox_claim_false")
        records = load_lines("nova-good.jsonl")
        records[1]["payload"]["sandbox_claimed"] = True
        self.assert_violation(records, "run_gate_run_missing_sandbox_claims")
        records = load_lines("nova-good.jsonl")
        for rec in records:
            if rec["event_type"] == "run":
                rec["payload"]["sandbox_isolated"] = True
                rec["payload"]["network_egress_disabled"] = True
        result = verify_records(records)
        self.assertTrue(result["promotable"], result["violations"])
        self.assertEqual(result["runs"]["turn-1001"]["sandbox_claim"], "claimed")

    def test_quarantine_rules(self):
        records = load_lines("nova-good.jsonl")
        records[3]["status"] = "ok"
        self.assert_violation(records, "quarantine_bad_status")
        records = load_lines("nova-good.jsonl")
        del records[3]["payload"]["reason"]
        self.assert_violation(records, "quarantine_missing_reason_or_path")
        records = load_lines("nova-good.jsonl")
        del records[3]["payload"]["source"]
        self.assert_violation(records, "quarantine_missing_source")
        records = load_lines("nova-good.jsonl")
        del records[3]["payload"]["sha256"]
        self.assert_violation(records, "quarantine_missing_payload_hash")

    def test_rollback_rules(self):
        records = load_lines("nova-good.jsonl")
        records[6]["payload"]["state_verified_clean"] = False
        self.assert_violation(records, "rollback_unverified_clean")
        records = load_lines("nova-good.jsonl")
        del records[6]["payload"]["verify_method"]
        self.assert_violation(records, "rollback_missing_verify_method")
        records = load_lines("nova-good.jsonl")
        del records[6]["payload"]["post_state_manifest_sha256"]
        self.assert_violation(records, "rollback_missing_post_state_manifest")
        records = load_lines("nova-good.jsonl")
        records[6]["payload"]["snapshot_id"] = "snap-ghost"
        self.assert_violation(records, "rollback_unknown_snapshot")

    def test_error_facts_required_on_failure(self):
        records = load_lines("nova-good.jsonl")
        records[5]["status"] = "failed"
        records[5]["payload"]["exit_code"] = 1
        records[5]["payload"]["output_verified"] = False
        self.assert_violation(records, "missing_error_facts")

    def test_multi_run_slice_does_not_launder(self):
        records = load_lines("nova-good.jsonl")
        dirty = json.loads(json.dumps(records[:6]))
        for rec in dirty:
            rec["run_id"] = "turn-dirty"
            if rec["event_type"] == "snapshot":
                rec["payload"]["snapshot_id"] = "snap-D"
            elif "snapshot_id" in rec["payload"]:
                rec["payload"]["snapshot_id"] = "snap-D"
        dirty[5]["payload"]["exit_code"] = 3
        combined = records + dirty
        path = write_tmp(combined)
        full = verify_log(path, profile="nova-v1")
        self.assertFalse(full["promotable"])
        sliced = verify_log(path, target_run_id="turn-1001", profile="nova-v1")
        self.assertTrue(sliced["promotable"], sliced["violations"])

    def test_export_manifest_and_truncation(self):
        manifest = CORPUS / "nova-good.export-manifest.json"
        result = verify_log(
            CORPUS / "nova-good.jsonl",
            profile="nova-v1",
            export_manifest_path=manifest,
        )
        self.assertTrue(result["promotable"], result["violations"])
        # A clean-boundary truncation: the prefix is valid
        # JSONL, but the manifest names more than the file
        # holds — the export check must refuse it.
        lines = (CORPUS / "nova-good.jsonl").read_text(encoding="utf-8").splitlines()
        truncated = Path(tempfile.mkdtemp()) / "nova-good.jsonl"
        truncated.write_text("\n".join(lines[:5]) + "\n", encoding="utf-8")
        result = verify_log(
            truncated,
            profile="nova-v1",
            export_manifest_path=manifest,
        )
        self.assertFalse(result["promotable"])
        self.assertTrue(
            any("export_manifest_hash_mismatch" in v for v in result["violations"])
        )
        self.assertTrue(
            any("export_manifest_lines_mismatch" in v for v in result["violations"])
        )


if __name__ == "__main__":
    unittest.main()
