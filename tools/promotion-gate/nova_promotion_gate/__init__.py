"""Nova Promotion Gate — versioned NovaLinux tool package.

The checker and report generator are one maintained tool:
Nova's own machinery, rewritten and structured as her own
modules, versioned with the tree, pinned in a bundle
manifest, and covered by her fixtures. The owner's sent
reference scripts remain in the layered-design workshop as
provenance and as a conformance oracle for the tests; they
are not shipped, imported, or invoked by this package.
"""

from pathlib import Path

_VERSION_FILE = Path(__file__).resolve().parent.parent / "VERSION"
try:
    __version__ = _VERSION_FILE.read_text(encoding="utf-8").strip()
except OSError:
    __version__ = "0.0.0-unversioned"
