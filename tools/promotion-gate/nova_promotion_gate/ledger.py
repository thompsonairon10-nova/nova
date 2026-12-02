"""Nova Promotion Gate — the append-only promotion ledger.

The ledger is the decision record (gate design section 5).
It is append-only and hash-chained: every entry names the
SHA-256 of the entry before it, and carries its own SHA-256
over the canonical form of everything else in the entry.
The chain does not make same-device tampering impossible;
it makes a quiet rewrite detectable — any break derives
HOLD for every state that depended on the broken suffix.

Promotion states are DERIVED from the ledger, never stored
as truth: index.json is a cache that may be deleted and
rebuilt, and if index and ledger disagree, the ledger wins.

Who decides: the owner. A checker pass alone creates no
PROMOTED state; a generated report alone creates none. Only
an owner ``decision_recorded`` entry promotes the named
legs — and only for the scope it names (a smoke-scoped
approval derives SMOKE_PROVEN, never PROMOTED).
"""

from __future__ import annotations

import json
from pathlib import Path

from .envelope import canonical_json, canonical_sha256, sha256_bytes

LEDGER_VERSION = 1

ENTRY_TYPES = {
    "case_created",
    "evidence_attached",
    "checker_completed",
    "observations_confirmed",
    "decision_recorded",
    "decision_superseded",
    "regression_hold",
    "evidence_corrected",
}

GENESIS = "GENESIS"

# Leg states (gate design section 2.3).
PENDING = "PENDING"
HOLD = "HOLD"
SMOKE_PROVEN = "SMOKE_PROVEN"
PROMOTED = "PROMOTED"
REGRESSION_HOLD = "REGRESSION_HOLD"


def entry_hash(entry_without_hash: dict) -> str:
    return canonical_sha256(entry_without_hash)


def append_entry(ledger_path, fields: dict) -> dict:
    """Append one entry. ``fields`` carries everything except
    entry_id / previous_entry_sha256 / entry_sha256, which are
    computed here. The write is one line, flushed and synced,
    in the writer discipline of the audit stream itself."""
    path = Path(ledger_path)
    path.parent.mkdir(parents=True, exist_ok=True)
    entries, _problems = read_entries(path)
    previous = entries[-1]["entry_sha256"] if entries else GENESIS
    entry = dict(fields)
    entry["ledger_version"] = LEDGER_VERSION
    entry["previous_entry_sha256"] = previous
    entry["entry_id"] = f"le_{len(entries) + 1:06d}_" + canonical_sha256(
        {"previous": previous, "fields": fields}
    )[:12]
    body = {k: v for k, v in entry.items()}
    entry["entry_sha256"] = entry_hash(body)
    line = canonical_json(entry)
    with path.open("a", encoding="utf-8") as handle:
        handle.write(line + "\n")
        handle.flush()
        try:
            import os

            os.fsync(handle.fileno())
        except OSError:
            pass
    return entry


def read_entries(ledger_path) -> tuple[list[dict], list[str]]:
    """Read the ledger and verify the chain. Returns
    (entries, problems): a corrupt line, a hash mismatch, or
    a broken link is a named problem, never skipped."""
    path = Path(ledger_path)
    entries: list[dict] = []
    problems: list[str] = []
    if not path.exists():
        return entries, problems
    previous = GENESIS
    with path.open("r", encoding="utf-8") as handle:
        for line_no, raw in enumerate(handle, start=1):
            stripped = raw.strip()
            if not stripped:
                continue
            try:
                entry = json.loads(stripped)
            except json.JSONDecodeError:
                problems.append(f"ledger_line_{line_no}:invalid_json")
                break
            if not isinstance(entry, dict):
                problems.append(f"ledger_line_{line_no}:not_object")
                break
            claimed = entry.get("entry_sha256")
            body = {k: v for k, v in entry.items() if k != "entry_sha256"}
            if entry_hash(body) != claimed:
                problems.append(f"ledger_line_{line_no}:entry_hash_mismatch")
                break
            if entry.get("previous_entry_sha256") != previous:
                problems.append(f"ledger_line_{line_no}:chain_link_broken")
                break
            if entry.get("entry_type") not in ENTRY_TYPES:
                problems.append(
                    f"ledger_line_{line_no}:unknown_entry_type:"
                    f"{entry.get('entry_type')}"
                )
                break
            entries.append(entry)
            previous = claimed
    return entries, problems


def derive_states(
    entries: list[dict],
    manifest: dict | None,
    chain_problems: list[str] | None = None,
) -> dict:
    """Derive per-leg and per-build states from the ledger.

    Rules of record:
    - only an owner decision_recorded approval promotes;
      scope "full" -> PROMOTED, scope "smoke" -> SMOKE_PROVEN;
    - a decision_recorded hold, or any chain problem, holds;
    - regression_hold reopens the named legs; an entry with
      impeaches_evidence true reopens every leg bound to that
      report's evidence;
    - a build is PROMOTED only when every mandatory leg is
      PROMOTED and no regression hold is active.
    """
    legs: dict[str, dict] = {}
    if manifest and isinstance(manifest.get("legs"), list):
        for leg in manifest["legs"]:
            if isinstance(leg, dict) and leg.get("id"):
                legs[leg["id"]] = {
                    "state": PENDING,
                    "mandatory": bool(leg.get("mandatory")),
                    "decided_by_entry": None,
                }
    problems: list[str] = list(chain_problems or [])
    regression_active: set[str] = set()

    def hold_leg(leg_id: str, state: str, entry_id) -> None:
        if leg_id in legs:
            legs[leg_id]["state"] = state
            legs[leg_id]["decided_by_entry"] = entry_id

    for entry in entries:
        etype = entry.get("entry_type")
        leg_ids = entry.get("leg_ids") or []
        if etype == "decision_recorded":
            decision = entry.get("decision")
            scope = entry.get("scope") or "full"
            actor = entry.get("actor") or ""
            for leg_id in leg_ids:
                if decision == "approve" and actor == "owner":
                    hold_leg(
                        leg_id,
                        PROMOTED if scope == "full" else SMOKE_PROVEN,
                        entry.get("entry_id"),
                    )
                    regression_active.discard(leg_id)
                elif decision == "approve":
                    # An approval not recorded as the owner's
                    # promotes nothing; the leg holds and the
                    # index says why.
                    hold_leg(leg_id, HOLD, entry.get("entry_id"))
                    problems.append(
                        f"{entry.get('entry_id')}:approval_actor_not_owner"
                    )
                else:
                    hold_leg(leg_id, HOLD, entry.get("entry_id"))
        elif etype == "decision_superseded":
            for leg_id in leg_ids:
                hold_leg(leg_id, HOLD, entry.get("entry_id"))
        elif etype == "regression_hold":
            if entry.get("impeaches_evidence"):
                targets = list(legs.keys())
            else:
                targets = list(leg_ids)
            for leg_id in targets:
                hold_leg(leg_id, REGRESSION_HOLD, entry.get("entry_id"))
                regression_active.add(leg_id)

    if problems and (chain_problems):
        # A broken chain impeaches every derived state.
        for leg in legs.values():
            if leg["state"] in (PROMOTED, SMOKE_PROVEN):
                leg["state"] = HOLD

    mandatory = [leg for leg in legs.values() if leg["mandatory"]]
    if mandatory and all(leg["state"] == PROMOTED for leg in mandatory):
        build_state = PROMOTED
    elif any(leg["state"] != PENDING for leg in legs.values()):
        build_state = HOLD
    else:
        build_state = PENDING

    return {
        "legs": legs,
        "build_state": build_state,
        "regression_active": sorted(regression_active),
        "problems": problems,
    }


def verify_report_binding(entry: dict, report_path) -> list[str]:
    """The case consistency check: a sealed report whose file
    hash no longer matches the hash its ledger entry recorded
    is named, and every state derived from that entry falls
    back to HOLD (gate design sections 5.1/7.3)."""
    from .envelope import sha256_file

    declared = entry.get("report_sha256")
    if not declared:
        return ["report_binding_missing_hash"]
    actual = sha256_file(report_path)
    if actual is None:
        return ["report_binding_file_missing"]
    if actual != declared:
        return ["report_binding_hash_mismatch"]
    return []


def rebuild_index(ledger_path, manifest: dict | None) -> dict:
    """The derived index: a cache, rebuilt from the ledger
    alone. Deleting it loses nothing."""
    entries, problems = read_entries(ledger_path)
    derived = derive_states(entries, manifest, chain_problems=problems)
    ledger_sha = None
    path = Path(ledger_path)
    if path.exists():
        from .envelope import sha256_file

        ledger_sha = sha256_file(path)
    return {
        "index_version": 1,
        "generated_from_ledger_sha256": ledger_sha,
        "entries_read": len(entries),
        "chain_problems": problems,
        "legs": derived["legs"],
        "build_state": derived["build_state"],
        "regression_active": derived["regression_active"],
        "problems": derived["problems"],
    }
