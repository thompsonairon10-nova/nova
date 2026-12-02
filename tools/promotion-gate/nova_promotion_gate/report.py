"""Nova Promotion Gate — the report generator.

Case first, report second (gate design section 4). The
generator fills only what an identified source supports:
unknown identity stays UNVERIFIED, a log claim never fills
an observed signal, and Section 4 is machine-seeded with
every mandatory unknown, mismatch, and unexercised item —
an empty Section 4 is a positive claim, permitted only when
the completeness check finds nothing to seed.

The generator's decision is always HOLD_DO_NOT_PROMOTE. A
failed checker result holds because the record failed; a
clean one holds because Sections 2 and 4 still require
device confirmation. The generator never writes
APPROVED_FOR_PROMOTION — promotion lives in the ledger,
decided by the owner.

Every report is immutable once written: regeneration makes
a new report ID with a ``supersedes`` pointer, never an
overwrite of the earlier report's content.
"""

from __future__ import annotations

import json
from datetime import datetime, timezone
from pathlib import Path

from . import casefile
from .envelope import sha256_file
from .verifier import verify_log

DECISION_HOLD = "HOLD_DO_NOT_PROMOTE"


def _now_stamp() -> tuple[str, str]:
    now = datetime.now(timezone.utc)
    return (
        now.strftime("%Y-%m-%dT%H:%M:%S.") + f"{now.microsecond // 1000:03d}Z",
        now.strftime("%Y%m%d_%H%M%S") + f"_{now.microsecond // 1000:03d}",
    )


def _counts_summary(counts: dict) -> str:
    return (
        f"total_events={counts.get('total_events', 0)}, "
        f"runs_checked={counts.get('runs_checked', 0)}, "
        f"snapshots_minted={counts.get('snapshots_minted', 0)}, "
        f"quarantines_logged={counts.get('quarantines_logged', 0)}, "
        f"rollbacks_verified={counts.get('rollbacks_verified', 0)}"
    )


def build_report(case: dict, base_dir: Path, tool_version: str) -> dict:
    """Build the report object (the structured twin). The
    Markdown rendering is a pure function of this object, so
    the two can never disagree."""
    base_dir = Path(base_dir)
    problems = casefile.validate_case(case)
    manifest, manifest_problems = casefile.load_leg_manifest(case, base_dir)
    problems.extend(manifest_problems)

    build = case.get("build") or {}
    device = case.get("device") or {}
    observations = case.get("observations") or []

    # --- evidence inventory: verify every named file live ---
    evidence_results = []
    for item in case.get("evidence") or []:
        path = casefile.resolve(base_dir, item.get("path"))
        status = "ok"
        actual_sha = None
        actual_bytes = None
        if path is None or not path.exists():
            status = "missing"
        else:
            actual_sha = sha256_file(path)
            actual_bytes = path.stat().st_size
            if actual_sha != item.get("sha256"):
                status = "hash_mismatch"
            elif item.get("bytes") is not None and actual_bytes != item.get("bytes"):
                status = "bytes_mismatch"
        evidence_results.append(
            {
                "kind": item.get("kind"),
                "path": item.get("path"),
                "source": item.get("source"),
                "declared_sha256": item.get("sha256"),
                "actual_sha256": actual_sha,
                "status": status,
            }
        )

    # --- the checker result, from the library, never a
    # subprocess to a foreign script ---
    audit_ref = case.get("audit_log")
    export_ref = case.get("export_manifest")
    profile = case.get("profile") or "nova-v1"
    gate_result = None
    gate_exit = 1
    if audit_ref:
        audit_path = casefile.resolve(base_dir, audit_ref)
        export_path = casefile.resolve(base_dir, export_ref) if export_ref else None
        if audit_path is not None:
            gate_result = verify_log(
                audit_path,
                target_run_id=case.get("run_id"),
                profile=profile,
                export_manifest_path=export_path,
            )
            gate_exit = 0 if gate_result["promotable"] else 1

    # --- Section 4 seeding ---
    section4: list[str] = []
    observed = {
        obs["signal"]: obs
        for obs in observations
        if isinstance(obs, dict) and obs.get("status") == "observed"
    }
    if manifest:
        for leg in manifest.get("legs") or []:
            if not isinstance(leg, dict):
                continue
            for sig in leg.get("required_signals") or []:
                if sig not in observed:
                    section4.append(
                        f"mandatory signal not observed: {sig} "
                        f"(leg {leg.get('id')})"
                    )
            for na in leg.get("not_applicable") or []:
                section4.append(
                    f"not applicable, declared before the run "
                    f"(leg {leg.get('id')}): "
                    f"{na.get('proof_class') or na.get('signal')} — "
                    f"{na.get('rationale')}"
                )
    if gate_result:
        for violation in gate_result["violations"]:
            section4.append(f"checker violation: {violation}")
        counts = gate_result["counts"]
        if counts.get("quarantines_logged", 0) > 0 and (
            "quarantine.examples" not in observed
        ):
            section4.append(
                "quarantine count has no example evidence: "
                f"{counts['quarantines_logged']} logged, none observed "
                "with ids/paths/reasons"
            )
        for run_id, info in (gate_result.get("runs") or {}).items():
            if info.get("sandbox_claim") == "absent":
                section4.append(
                    f"run {run_id}: no sandbox/egress claim in the "
                    "record — proof 3 UNVERIFIED for this run"
                )
    else:
        section4.append(
            "no conforming audit log supplied — Section 3 NOT RUN; "
            "every leg requiring audit evidence holds"
        )
    for ev in evidence_results:
        if ev["status"] != "ok":
            section4.append(
                f"evidence {ev['kind']} ({ev['path']}): {ev['status']}"
            )
    device_build = device.get("build_version_code")
    if (
        device_build is not None
        and build.get("version_code") is not None
        and device_build != build.get("version_code")
    ):
        section4.append(
            f"identity mismatch: device reports build "
            f"{device_build}, case is for {build.get('version_code')}"
        )
    for problem in problems:
        section4.append(f"case problem: {problem}")

    generated_at, stamp_slug = _now_stamp()
    scope = (case.get("run_id") or "full_log").replace("/", "_")[-12:]
    import secrets

    report_id = f"vr_{stamp_slug}_{secrets.token_hex(3)}_{scope}"

    return {
        "report_id": report_id,
        "generated_at": generated_at,
        "tool_version": tool_version,
        "case_id": case.get("case_id"),
        "supersedes": case.get("supersedes_report_id"),
        "build": build,
        "device": device,
        "profile": profile,
        "audit_log": audit_ref,
        "gate_result": gate_result,
        "gate_exit_code": gate_exit,
        "observations": observations,
        "evidence": evidence_results,
        "section4": section4,
        "decision": DECISION_HOLD,
    }


def render_markdown(report: dict) -> str:
    build = report.get("build") or {}
    device = report.get("device") or {}
    gate = report.get("gate_result")
    observations = report.get("observations") or []

    def val(mapping, key, fallback="UNVERIFIED"):
        value = mapping.get(key)
        return fallback if value in (None, "") else str(value)

    build_line = (
        f"{val(build, 'version_name')} / versionCode "
        f"{val(build, 'version_code')}"
    )
    if build.get("source_pin"):
        build_line += f" / source {build['source_pin']}"

    lines: list[str] = []
    lines.append("# Device Verification Report")
    lines.append("")
    lines.append("## 1. Run & Hardware Identity")
    lines.append(f"- **Report ID:** `{report['report_id']}`")
    lines.append(f"- **Executed At (UTC):** `{report['generated_at']}`")
    lines.append(f"- **Build / Commit / Version:** `{build_line}`")
    lines.append(
        f"- **Device & OS:** `{val(device, 'model')}` | Android "
        f"`{val(device, 'android')}` (SDK `{val(device, 'api')}`)"
    )
    lines.append(f"- **Execution Environment:** `{val(device, 'runtime')}`")
    lines.append(
        f"- **Workspace Root:** `{val(device, 'workspace_root')}`"
    )
    lines.append(f"- **Audit Log File:** `{report.get('audit_log') or 'none supplied'}`")
    lines.append(
        f"- **Gate Tool:** `nova-promotion-gate {report['tool_version']}` "
        f"(profile `{report['profile']}`)"
    )
    lines.append("")
    lines.append("## 2. Observed Hardware & Runtime Behavior (Ground Truth)")
    if observations:
        for obs in observations:
            lines.append(
                f"- **{obs.get('signal')}:** `{obs.get('status')}` — "
                f"{obs.get('value') if obs.get('value') not in (None, '') else 'no value recorded'} "
                f"(source: {obs.get('source') or 'unnamed'}; "
                f"evidence: {obs.get('evidence_ref') or 'none'})"
            )
    else:
        lines.append(
            "- No observations recorded. Every signal is UNVERIFIED "
            "until the owner's phone report or a named on-device "
            "witness supplies it."
        )
    lines.append("")
    lines.append("## 3. Log Gate Check (`nova-promotion-gate`)")
    if gate is None:
        lines.append("- **Status:** `NOT RUN — no conforming audit log supplied`")
        lines.append("- **Exit Code:** `1`")
        lines.append("- **Log `promotable` Flag:** `false`")
    else:
        counts = gate["counts"]
        violations = gate["violations"]
        lines.append(
            f"- **Command Run:** `nova-promotion-gate verify "
            f"{report.get('audit_log')} --profile {report['profile']}`"
        )
        lines.append(f"- **Exit Code:** `{report['gate_exit_code']}`")
        lines.append(
            f"- **Log `promotable` Flag:** "
            f"`{str(gate['promotable']).lower()}`"
        )
        lines.append(f"- **Event Counts:** `{_counts_summary(counts)}`")
        lines.append(
            f"- **Violations Reported:** "
            f"`{'; '.join(violations) if violations else 'none'}`"
        )
    lines.append("")
    lines.append("## 4. Discrepancies, Caveats & Unknowns")
    if report["section4"]:
        for item in report["section4"]:
            lines.append(f"- {item}")
    else:
        lines.append(
            "- None. (A positive claim: the completeness check found "
            "no unknown, mismatch, or unexercised mandatory item.)"
        )
    lines.append("")
    lines.append("## 5. Promotion Gate Decision")
    lines.append(f"- **Gate Status:** `{DECISION_HOLD}`")
    lines.append(
        "- **Decided By:** `nova-promotion-gate (generator)` — the "
        "owner's decision is recorded in the promotion ledger, "
        "never by the checker or the generator."
    )
    if gate is not None and gate["promotable"]:
        rationale = (
            "Log gate passed with zero violations; awaiting owner "
            "confirmation of observed hardware behavior."
        )
    elif gate is None:
        rationale = "No conforming audit log supplied; the case holds."
    else:
        rationale = (
            f"Log gate failed (exit_code={report['gate_exit_code']}, "
            "promotable=false); hold promotion."
        )
    lines.append(f"- **Rationale:** `{rationale}`")
    lines.append("")
    return "\n".join(lines)


def write_report(case: dict, base_dir: Path, out_md, out_json, tool_version: str):
    report = build_report(case, base_dir, tool_version)
    markdown = render_markdown(report)
    out_md = Path(out_md)
    out_json = Path(out_json)
    out_md.parent.mkdir(parents=True, exist_ok=True)
    out_json.parent.mkdir(parents=True, exist_ok=True)
    out_md.write_text(markdown, encoding="utf-8")
    out_json.write_text(
        json.dumps(report, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    return report
