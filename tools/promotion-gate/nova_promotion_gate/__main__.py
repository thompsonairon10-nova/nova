"""Nova Promotion Gate — Nova's own device-proof gate tool.

One library, two command faces:

    nova-promotion-gate verify <audit.jsonl>
        [--run-id <id>] [--profile reference-v1|nova-v1]
        [--export-manifest <export-manifest.json>]
    nova-promotion-gate report <case-input.json>
        --out <report.md> --json-out <report.json>

``verify`` prints one canonical JSON result and exits 0 only
when the selected record is complete and violation-free.
``report`` calls the verifier library directly — never a
subprocess to a foreign script — and preserves the gate
result in its own exit behaviour, while the report's
decision still defaults to HOLD: the checker never promotes
anything; Nova prepares and records, the owner decides.
"""

from __future__ import annotations

import argparse
import json
import sys
from pathlib import Path

from . import __version__
from .casefile import load_json
from .report import write_report
from .verifier import PROFILES, exit_code_for, verify_log


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(
        prog="nova-promotion-gate",
        description="Verify Nova audit records and generate "
        "device-verification reports. Fail-closed: a clean "
        "exit means the record passed the named profile — "
        "promotion is the owner's decision, recorded in the "
        "promotion ledger.",
    )
    parser.add_argument(
        "--version", action="version", version=f"nova-promotion-gate {__version__}"
    )
    sub = parser.add_subparsers(dest="command", required=True)

    p_verify = sub.add_parser("verify", help="Verify an audit log")
    p_verify.add_argument("log_path", type=Path)
    p_verify.add_argument("--run-id", dest="run_id", default=None)
    p_verify.add_argument(
        "--profile", choices=PROFILES, default="reference-v1"
    )
    p_verify.add_argument(
        "--export-manifest", dest="export_manifest", type=Path, default=None
    )

    p_report = sub.add_parser("report", help="Generate a report from a case input")
    p_report.add_argument("case_input", type=Path)
    p_report.add_argument("--out", type=Path, required=True)
    p_report.add_argument("--json-out", dest="json_out", type=Path, required=True)

    args = parser.parse_args(argv)

    if args.command == "verify":
        result = verify_log(
            args.log_path,
            target_run_id=args.run_id,
            profile=args.profile,
            export_manifest_path=args.export_manifest,
        )
        print(json.dumps(result, indent=2, ensure_ascii=False))
        return exit_code_for(result)

    if args.command == "report":
        case = load_json(args.case_input)
        report = write_report(
            case,
            args.case_input.parent,
            args.out,
            args.json_out,
            __version__,
        )
        return report["gate_exit_code"]

    return 2


if __name__ == "__main__":
    raise SystemExit(main())
