"""Report-generation tests — Nova Promotion Gate (design
section 7.3). The generator fills only what an identified
source supports, seeds Section 4 with every mandatory
unknown, and always decides HOLD."""

from __future__ import annotations

import hashlib
import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent.parent / "tools" / "promotion-gate"))

from nova_promotion_gate.report import build_report, render_markdown  # noqa: E402

CORPUS = Path(__file__).resolve().parent / "corpus"

MANIFEST = {
    "build": {"version_code": 138, "version_name": "15.5.46"},
    "manifest_source": "lane",
    "legs": [
        {
            "id": "gate-leg-2",
            "title": "A harmless local-write case passes nova-v1",
            "proof_classes": [1, 2, 4],
            "mandatory": True,
            "smoke_scope": "full",
            "required_signals": [
                "identity.build",
                "quarantine.count",
                "quarantine.examples",
                "sandbox.boundary",
            ],
            "required_run_kinds": ["local_write"],
            "not_applicable": [
                {
                    "signal": "physical.response",
                    "rationale": "the case exercises no actuator",
                }
            ],
            "acceptance": "Section 3 passes nova-v1 and the owner observes the state outcome",
            "evidence_required": ["audit_log", "owner_observation"],
        }
    ],
}


def make_case(tmp: Path, **overrides) -> dict:
    log_copy = tmp / "audit.jsonl"
    log_copy.write_bytes((CORPUS / "nova-good.jsonl").read_bytes())
    evidence = tmp / "note.txt"
    evidence.write_text("owner note", encoding="utf-8")
    case = {
        "case_id": "case-test-1",
        "build": {
            "version_code": 138,
            "version_name": "15.5.46",
            "source_pin": "e8aed6df",
        },
        "device": {"model": "SM-A166U", "android": "17", "api": 37,
                   "runtime": "nova"},
        "leg_manifest": MANIFEST,
        "audit_log": "audit.jsonl",
        "profile": "nova-v1",
        "evidence": [
            {
                "kind": "owner_note",
                "path": "note.txt",
                "sha256": hashlib.sha256(b"owner note").hexdigest(),
                "bytes": 10,
                "source": "owner message",
            }
        ],
        "observations": [
            {
                "signal": "identity.build",
                "status": "observed",
                "value": "versionCode 138 on the device",
                "source": "owner phone report",
                "evidence_ref": "note.txt",
            },
            {
                "signal": "quarantine.count",
                "status": "observed",
                "value": "1",
                "source": "checker result",
                "evidence_ref": "audit.jsonl",
            },
            {
                "signal": "quarantine.examples",
                "status": "observed",
                "value": "q-0001 archive/quarantine/q-0001.json — payload failed schema validation",
                "source": "owner phone report",
                "evidence_ref": "note.txt",
            },
        ],
    }
    case.update(overrides)
    return case


class ReportTests(unittest.TestCase):
    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())

    def test_clean_checker_still_holds(self):
        report = build_report(make_case(self.tmp), self.tmp, "1.0.0")
        self.assertTrue(report["gate_result"]["promotable"])
        self.assertEqual(report["gate_exit_code"], 0)
        self.assertEqual(report["decision"], "HOLD_DO_NOT_PROMOTE")
        md = render_markdown(report)
        self.assertIn("HOLD_DO_NOT_PROMOTE", md)
        self.assertNotIn("APPROVED_FOR_PROMOTION", md)

    def test_section3_matches_verifier_result(self):
        report = build_report(make_case(self.tmp), self.tmp, "1.0.0")
        counts = report["gate_result"]["counts"]
        self.assertEqual(counts["total_events"], 8)
        self.assertEqual(counts["quarantines_logged"], 1)
        md = render_markdown(report)
        self.assertIn("total_events=8", md)

    def test_unobserved_mandatory_signal_seeded_in_section4(self):
        report = build_report(make_case(self.tmp), self.tmp, "1.0.0")
        joined = "\n".join(report["section4"])
        self.assertIn("sandbox.boundary", joined)
        self.assertIn("physical.response", joined)  # the N/A rationale repeats

    def test_generic_statement_fills_no_other_signal(self):
        case = make_case(
            self.tmp,
            observations=[
                {
                    "signal": "physical.response",
                    "status": "observed",
                    "value": "it works",
                    "source": "owner phone report",
                    "evidence_ref": "note.txt",
                }
            ],
        )
        report = build_report(case, self.tmp, "1.0.0")
        joined = "\n".join(report["section4"])
        for sig in (
            "identity.build",
            "quarantine.count",
            "quarantine.examples",
            "sandbox.boundary",
        ):
            self.assertIn(sig, joined)

    def test_missing_log_is_not_run_never_exit0(self):
        case = make_case(self.tmp, audit_log=None)
        report = build_report(case, self.tmp, "1.0.0")
        self.assertIsNone(report["gate_result"])
        self.assertEqual(report["gate_exit_code"], 1)
        self.assertEqual(report["decision"], "HOLD_DO_NOT_PROMOTE")
        md = render_markdown(report)
        self.assertIn("NOT RUN — no conforming audit log supplied", md)

    def test_unknown_identity_stays_unverified(self):
        case = make_case(self.tmp, device={})
        report = build_report(case, self.tmp, "1.0.0")
        md = render_markdown(report)
        self.assertIn("UNVERIFIED", md)

    def test_evidence_hash_mismatch_named(self):
        case = make_case(self.tmp)
        (self.tmp / "note.txt").write_text("tampered", encoding="utf-8")
        report = build_report(case, self.tmp, "1.0.0")
        statuses = {ev["kind"]: ev["status"] for ev in report["evidence"]}
        self.assertEqual(statuses["owner_note"], "hash_mismatch")
        self.assertTrue(
            any("hash_mismatch" in item for item in report["section4"])
        )

    def test_device_build_mismatch_named(self):
        case = make_case(self.tmp)
        case["device"] = dict(case["device"], build_version_code=137)
        report = build_report(case, self.tmp, "1.0.0")
        self.assertTrue(
            any("identity mismatch" in item for item in report["section4"])
        )

    def test_regeneration_supersedes_and_original_unchanged(self):
        case = make_case(self.tmp)
        first = build_report(case, self.tmp, "1.0.0")
        first_json = json.dumps(first, sort_keys=True)
        case2 = make_case(self.tmp, supersedes_report_id=first["report_id"])
        second = build_report(case2, self.tmp, "1.0.0")
        self.assertEqual(second["supersedes"], first["report_id"])
        self.assertNotEqual(second["report_id"], first["report_id"])
        self.assertEqual(json.dumps(first, sort_keys=True), first_json)


class GeneratorParity(unittest.TestCase):
    """Section 7.1 generator legs: on the workshop corpus,
    Section 3 is field-for-field a fresh verifier result,
    Sections 2 and 4 stay placeholders/unknowns, Section 5
    is HOLD on the good and the bad log alike, and the
    verifier exit is preserved."""

    def test_good_and_bad_samples(self):
        from nova_promotion_gate.verifier import verify_log

        for name in ("sample-good.jsonl", "sample-bad.jsonl"):
            case = {
                "case_id": "parity",
                "build": {"version_code": 1, "version_name": "sample"},
                "device": {},
                "leg_manifest": {
                    "build": {"version_code": 1, "version_name": "sample"},
                    "legs": [
                        {
                            "id": "sample-leg",
                            "proof_classes": [3],
                            "mandatory": True,
                            "required_signals": ["sandbox.boundary"],
                        }
                    ],
                },
                "audit_log": str(CORPUS / name),
                "profile": "reference-v1",
                "evidence": [],
                "observations": [],
            }
            tmp = Path(tempfile.mkdtemp())
            report = build_report(case, tmp, "1.0.0")
            fresh = verify_log(CORPUS / name, profile="reference-v1")
            self.assertEqual(report["gate_result"]["counts"], fresh["counts"])
            self.assertEqual(
                report["gate_result"]["violations"], fresh["violations"]
            )
            self.assertEqual(report["decision"], "HOLD_DO_NOT_PROMOTE")
            self.assertEqual(
                report["gate_exit_code"], 0 if fresh["promotable"] else 1
            )
            md = render_markdown(report)
            self.assertIn("HOLD_DO_NOT_PROMOTE", md)
            self.assertNotIn("APPROVED_FOR_PROMOTION", md)


if __name__ == "__main__":
    unittest.main()
