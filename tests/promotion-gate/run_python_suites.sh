#!/bin/sh
# The Nova Promotion Gate tool's own Python suites, run as
# one named battery suite (gate-python-suites). Each test
# module runs against the tree's tools/promotion-gate
# package and its corpus; any failure fails the suite.
# Host-only: the tool's device behaviour is the leg
# manifest's DEVICE PROOF PENDING, not this suite's claim.
set -e
cd "$(dirname "$0")"
for t in test_verifier test_report test_ledger; do
    echo "=== $t ==="
    python3 -m unittest "$t"
done
echo "GATE-PYTHON-SUITES: all modules passed"
