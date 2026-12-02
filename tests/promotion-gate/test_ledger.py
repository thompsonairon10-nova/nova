"""Ledger and promotion-derivation tests — Nova Promotion
Gate (design section 7.4). The checker never promotes
anything; a report alone promotes nothing; only an owner
decision_recorded entry promotes the named legs, for the
scope it names."""

from __future__ import annotations

import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent.parent / "tools" / "promotion-gate"))

from nova_promotion_gate import ledger  # noqa: E402
from nova_promotion_gate.envelope import sha256_file  # noqa: E402

MANIFEST = {
    "build": {"version_code": 138, "version_name": "15.5.46"},
    "legs": [
        {"id": "L1", "proof_classes": [1], "mandatory": True},
        {"id": "L2", "proof_classes": [2], "mandatory": True},
        {"id": "L3", "proof_classes": [5], "mandatory": False},
    ],
}


def fields(entry_type: str, **kw) -> dict:
    base = {
        "entry_type": entry_type,
        "timestamp": "2026-11-22T09:00:00.000Z",
        "build": {"version_code": 138, "version_name": "15.5.46"},
        "device_ref": "install-7f3a",
        "report_id": "vr_test",
        "leg_ids": [],
        "decision": None,
        "actor": "nova",
        "rationale_ref": None,
        "report_sha256": None,
        "report_json_sha256": None,
        "audit_sha256": None,
        "checker_result_sha256": None,
    }
    base.update(kw)
    return base


class LedgerTests(unittest.TestCase):
    def setUp(self):
        self.tmp = Path(tempfile.mkdtemp())
        self.path = self.tmp / "ledger.jsonl"

    def derive(self):
        entries, problems = ledger.read_entries(self.path)
        self.assertEqual(problems, [])
        return ledger.derive_states(entries, MANIFEST)

    def test_checker_and_report_alone_promote_nothing(self):
        ledger.append_entry(self.path, fields("case_created", leg_ids=["L1"]))
        ledger.append_entry(
            self.path, fields("checker_completed", leg_ids=["L1", "L2"])
        )
        ledger.append_entry(
            self.path, fields("observations_confirmed", leg_ids=["L1"])
        )
        states = self.derive()
        self.assertEqual(states["legs"]["L1"]["state"], "PENDING")
        self.assertEqual(states["build_state"], "PENDING")

    def test_non_owner_approval_promotes_nothing(self):
        ledger.append_entry(
            self.path,
            fields("decision_recorded", leg_ids=["L1"], decision="approve",
                   actor="nova", scope="full"),
        )
        states = self.derive()
        self.assertEqual(states["legs"]["L1"]["state"], "HOLD")
        self.assertTrue(
            any("approval_actor_not_owner" in p for p in states["problems"])
        )

    def test_owner_approval_promotes_named_legs_only(self):
        ledger.append_entry(
            self.path,
            fields("decision_recorded", leg_ids=["L1"], decision="approve",
                   actor="owner", scope="full"),
        )
        states = self.derive()
        self.assertEqual(states["legs"]["L1"]["state"], "PROMOTED")
        self.assertEqual(states["legs"]["L2"]["state"], "PENDING")
        self.assertNotEqual(states["build_state"], "PROMOTED")

    def test_smoke_scope_derives_smoke_proven_not_promoted(self):
        ledger.append_entry(
            self.path,
            fields("decision_recorded", leg_ids=["L2"], decision="approve",
                   actor="owner", scope="smoke"),
        )
        states = self.derive()
        self.assertEqual(states["legs"]["L2"]["state"], "SMOKE_PROVEN")

    def test_whole_build_promotes_only_when_all_mandatory_promoted(self):
        for leg in ("L1", "L2"):
            ledger.append_entry(
                self.path,
                fields("decision_recorded", leg_ids=[leg], decision="approve",
                       actor="owner", scope="full"),
            )
        states = self.derive()
        self.assertEqual(states["build_state"], "PROMOTED")
        self.assertEqual(states["legs"]["L3"]["state"], "PENDING")

    def test_tampered_entry_breaks_chain_and_holds(self):
        ledger.append_entry(
            self.path,
            fields("decision_recorded", leg_ids=["L1"], decision="approve",
                   actor="owner", scope="full"),
        )
        ledger.append_entry(self.path, fields("case_created"))
        raw = self.path.read_text(encoding="utf-8").splitlines()
        import json

        first = json.loads(raw[0])
        first["decision"] = "hold"  # rewrite history
        raw[0] = json.dumps(first)
        self.path.write_text("\n".join(raw) + "\n", encoding="utf-8")
        entries, problems = ledger.read_entries(self.path)
        self.assertTrue(any("entry_hash_mismatch" in p for p in problems))
        states = ledger.derive_states(entries, MANIFEST, chain_problems=problems)
        self.assertNotEqual(states["legs"]["L1"]["state"], "PROMOTED")

    def test_supersede_and_regression(self):
        ledger.append_entry(
            self.path,
            fields("decision_recorded", leg_ids=["L1"], decision="approve",
                   actor="owner", scope="full"),
        )
        ledger.append_entry(
            self.path, fields("decision_superseded", leg_ids=["L1"])
        )
        states = self.derive()
        self.assertEqual(states["legs"]["L1"]["state"], "HOLD")
        ledger.append_entry(
            self.path,
            fields("decision_recorded", leg_ids=["L1"], decision="approve",
                   actor="owner", scope="full"),
        )
        ledger.append_entry(
            self.path, fields("regression_hold", leg_ids=["L1"])
        )
        states = self.derive()
        self.assertEqual(states["legs"]["L1"]["state"], "REGRESSION_HOLD")
        self.assertEqual(states["legs"]["L2"]["state"], "PENDING")

    def test_impeaching_regression_reopens_every_leg(self):
        for leg in ("L1", "L2"):
            ledger.append_entry(
                self.path,
                fields("decision_recorded", leg_ids=[leg], decision="approve",
                       actor="owner", scope="full"),
            )
        ledger.append_entry(
            self.path, fields("regression_hold", impeaches_evidence=True)
        )
        states = self.derive()
        self.assertEqual(states["legs"]["L1"]["state"], "REGRESSION_HOLD")
        self.assertEqual(states["legs"]["L2"]["state"], "REGRESSION_HOLD")

    def test_index_rebuild_reproduces_states(self):
        ledger.append_entry(
            self.path,
            fields("decision_recorded", leg_ids=["L1"], decision="approve",
                   actor="owner", scope="full"),
        )
        index = ledger.rebuild_index(self.path, MANIFEST)
        self.assertEqual(index["legs"]["L1"]["state"], "PROMOTED")
        self.assertEqual(index["entries_read"], 1)
        self.assertEqual(index["chain_problems"], [])

    def test_report_binding_detects_tampered_report(self):
        report_file = self.tmp / "report.md"
        report_file.write_text("sealed report", encoding="utf-8")
        entry = ledger.append_entry(
            self.path,
            fields("decision_recorded", leg_ids=["L1"], decision="approve",
                   actor="owner", scope="full",
                   report_sha256=sha256_file(report_file)),
        )
        self.assertEqual(ledger.verify_report_binding(entry, report_file), [])
        report_file.write_text("edited after sealing", encoding="utf-8")
        self.assertEqual(
            ledger.verify_report_binding(entry, report_file),
            ["report_binding_hash_mismatch"],
        )


if __name__ == "__main__":
    unittest.main()
