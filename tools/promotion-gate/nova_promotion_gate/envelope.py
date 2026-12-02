"""Nova Promotion Gate — envelope of record.

The audit envelope's one home in Nova's shipped documents is
the named section "The audit envelope of record" in
contracts/tool-contracts.md. This module is the tool-side
statement of the same union: every audit line is one JSON
object carrying the eight top-level keys below, in the
meanings the gate design settled. No other module in this
package restates the schema; they import it from here.
"""

from __future__ import annotations

import hashlib
import json
import re
from datetime import datetime

# The eight top-level envelope keys (gate design section 3.5).
ENVELOPE_KEYS = (
    "schema_version",
    "timestamp",
    "run_id",
    "device",
    "event_type",
    "phase",
    "status",
    "payload",
)

# Schema versions this tool knows. A version outside this set
# fails closed under nova-v1. "1" is the reference/workshop
# form; "nova-audit-1" is the version LD-3's writer emits.
KNOWN_SCHEMA_VERSIONS = {"1", "nova-audit-1"}

VALID_EVENT_TYPES = {"run", "snapshot", "quarantine", "rollback"}
VALID_STATUSES = {"ok", "blocked", "quarantined", "rolled_back", "failed"}

# The device object LD-3's writer builds once per run: a
# stable install-scoped pseudonymous id plus observed device
# facts. No owner name, email, phone number, or account ID
# ever rides in it.
DEVICE_FIELDS = ("id", "model", "android", "api", "runtime")

# The five proofs a promotion case must answer (gate design
# section 1.4). Leg manifests name proof classes from this
# set, by number.
PROOF_CLASSES = {1, 2, 3, 4, 5}

_TS_RE = re.compile(
    r"^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d+)?(Z|[+-]\d{2}:?\d{2})?$"
)


def is_iso8601(value) -> bool:
    """True when value is a string shaped like a UTC ISO-8601
    timestamp and parses as a real date/time."""
    if not isinstance(value, str) or not _TS_RE.match(value):
        return False
    text = value[:-1] + "+00:00" if value.endswith("Z") else value
    try:
        datetime.fromisoformat(text)
    except ValueError:
        return False
    return True


def sha256_bytes(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def sha256_file(path) -> str | None:
    try:
        h = hashlib.sha256()
        with open(path, "rb") as handle:
            for chunk in iter(lambda: handle.read(1024 * 1024), b""):
                h.update(chunk)
        return h.hexdigest()
    except OSError:
        return None


def canonical_json(obj) -> str:
    """The one canonical JSON form used for hashing inside
    this package (ledger entries, device identity compare):
    keys sorted, minimal separators, UTF-8 text kept as-is.
    The Kotlin mirror in NovaDeviceProofs implements the
    identical form."""
    return json.dumps(obj, sort_keys=True, separators=(",", ":"), ensure_ascii=False)


def canonical_sha256(obj) -> str:
    return sha256_bytes(canonical_json(obj).encode("utf-8"))
