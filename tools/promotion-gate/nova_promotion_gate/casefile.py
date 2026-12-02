"""Nova Promotion Gate — the verification case and the leg
manifest.

A case comes first; a report is generated into a case, never
into a vacuum (gate design section 4.1). This module loads
and validates the two machine-readable inputs:

- the **case input**: one build, one device, one evidence
  bundle inventory (every file with SHA-256, byte count, and
  source), the audit log and its export manifest when
  supplied, structured observations, and the owner's report
  stored verbatim when it exists;
- the **leg manifest**: the only place that may declare a
  proof or signal not applicable for a leg, and it must do
  so before the device run (section 2.2).

Validation here is structural. Whether the evidence hashes
still match the files on disk is checked by the report
generator against the live files, and any mismatch is named
in Section 4 of the report — never silently repaired.
"""

from __future__ import annotations

import json
from pathlib import Path

from .envelope import PROOF_CLASSES

SIGNAL_STATUSES = {"observed", "not_exercised", "unverified", "contradicted"}

# The signal taxonomy of record (gate design section 4.4).
SIGNALS = (
    "identity.build",
    "identity.device",
    "identity.workspace",
    "process.exit",
    "process.timeout",
    "sandbox.boundary",
    "network.egress",
    "state.pre",
    "state.post",
    "rollback.state",
    "quarantine.count",
    "quarantine.examples",
    "connector.response",
    "physical.response",
    "freshness.age",
)

MANIFEST_FIELDS = (
    "build",
    "legs",
)


def load_json(path) -> dict:
    with Path(path).open("r", encoding="utf-8") as handle:
        data = json.load(handle)
    if not isinstance(data, dict):
        raise ValueError(f"{path}: top level is not a JSON object")
    return data


def validate_leg_manifest(manifest: dict) -> list[str]:
    """Structural problems with a leg manifest, in order.
    An empty list means the manifest is well-formed."""
    problems: list[str] = []
    if not isinstance(manifest, dict):
        return ["manifest_not_object"]
    build = manifest.get("build")
    if not isinstance(build, dict):
        problems.append("manifest_missing_build")
    else:
        for key in ("version_code", "version_name"):
            if build.get(key) in (None, ""):
                problems.append(f"manifest_build_missing_{key}")
    legs = manifest.get("legs")
    if not isinstance(legs, list) or not legs:
        problems.append("manifest_missing_legs")
        return problems
    seen_ids: set[str] = set()
    for idx, leg in enumerate(legs):
        where = f"leg[{idx}]"
        if not isinstance(leg, dict):
            problems.append(f"{where}:not_object")
            continue
        leg_id = leg.get("id")
        if not isinstance(leg_id, str) or not leg_id.strip():
            problems.append(f"{where}:missing_id")
        elif leg_id in seen_ids:
            problems.append(f"{where}:duplicate_id:{leg_id}")
        else:
            seen_ids.add(leg_id)
            where = f"leg[{leg_id}]"
        classes = leg.get("proof_classes")
        if not isinstance(classes, list) or not classes:
            problems.append(f"{where}:missing_proof_classes")
        else:
            for cls in classes:
                if cls not in PROOF_CLASSES:
                    problems.append(f"{where}:unknown_proof_class:{cls}")
        if not isinstance(leg.get("mandatory"), bool):
            problems.append(f"{where}:mandatory_not_bool")
        if leg.get("smoke_scope") not in ("smoke", "full", "both", None):
            problems.append(f"{where}:unknown_smoke_scope:{leg.get('smoke_scope')}")
        signals = leg.get("required_signals")
        if signals is not None:
            if not isinstance(signals, list):
                problems.append(f"{where}:required_signals_not_list")
            else:
                for sig in signals:
                    if sig not in SIGNALS:
                        problems.append(f"{where}:unknown_signal:{sig}")
        for na in leg.get("not_applicable") or []:
            if not isinstance(na, dict) or not na.get("rationale"):
                problems.append(f"{where}:not_applicable_missing_rationale")
            target = na.get("proof_class") if isinstance(na, dict) else None
            sig = na.get("signal") if isinstance(na, dict) else None
            if target is None and sig is None:
                problems.append(f"{where}:not_applicable_names_nothing")
    return problems


def load_leg_manifest(case: dict, base_dir: Path) -> tuple[dict | None, list[str]]:
    """The case names its manifest inline or by path."""
    inline = case.get("leg_manifest")
    if isinstance(inline, dict):
        return inline, validate_leg_manifest(inline)
    ref = case.get("leg_manifest_path")
    if isinstance(ref, str) and ref:
        path = (base_dir / ref) if not Path(ref).is_absolute() else Path(ref)
        try:
            manifest = load_json(path)
        except (OSError, ValueError, json.JSONDecodeError) as exc:
            return None, [f"manifest_unreadable:{exc}"]
        return manifest, validate_leg_manifest(manifest)
    return None, ["case_names_no_leg_manifest"]


def validate_case(case: dict) -> list[str]:
    """Structural problems with a case input, in order."""
    problems: list[str] = []
    if not isinstance(case, dict):
        return ["case_not_object"]
    if not case.get("case_id"):
        problems.append("case_missing_case_id")
    build = case.get("build")
    if not isinstance(build, dict):
        problems.append("case_missing_build")
    evidence = case.get("evidence")
    if evidence is not None:
        if not isinstance(evidence, list):
            problems.append("case_evidence_not_list")
        else:
            for idx, item in enumerate(evidence):
                if not isinstance(item, dict):
                    problems.append(f"evidence[{idx}]:not_object")
                    continue
                for key in ("kind", "path", "sha256", "source"):
                    if not item.get(key):
                        problems.append(f"evidence[{idx}]:missing_{key}")
    observations = case.get("observations")
    if observations is not None:
        if not isinstance(observations, list):
            problems.append("case_observations_not_list")
        else:
            for idx, obs in enumerate(observations):
                if not isinstance(obs, dict):
                    problems.append(f"observation[{idx}]:not_object")
                    continue
                if obs.get("signal") not in SIGNALS:
                    problems.append(
                        f"observation[{idx}]:unknown_signal:{obs.get('signal')}"
                    )
                if obs.get("status") not in SIGNAL_STATUSES:
                    problems.append(
                        f"observation[{idx}]:unknown_status:{obs.get('status')}"
                    )
    return problems


def resolve(base_dir: Path, ref) -> Path | None:
    if not isinstance(ref, str) or not ref:
        return None
    path = Path(ref)
    return path if path.is_absolute() else (base_dir / path)
