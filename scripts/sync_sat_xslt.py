#!/usr/bin/env python3
"""Synchronize the official SAT XSLT sheets into the Python and Dart packages.

The canonical copy lives in ``packages/shared-data/sat/xsd/resources`` (same
layout as the official ``www.sat.gob.mx`` URLs). This script materializes:

* ``packages/python/catalogmx/data/sat/xslt/**`` (byte-identical copies);
* ``packages/dart/lib/src/cfdi/sat_xslt.generated.dart`` (base64 per sheet, so
  the bytes, BOMs included, survive unchanged on pure Dart, Flutter and web).

TypeScript copies the sheets into ``dist/`` at build time and Kotlin adds them
to the JAR in ``processResources``; neither keeps a checked-in copy.
"""

from __future__ import annotations

import argparse
import base64
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parents[1]
SHARED_RESOURCES = REPO_ROOT / "packages" / "shared-data" / "sat" / "xsd" / "resources"
PYTHON_XSLT = REPO_ROOT / "packages" / "python" / "catalogmx" / "data" / "sat" / "xslt"
DART_GENERATED = (
    REPO_ROOT / "packages" / "dart" / "lib" / "src" / "cfdi" / "sat_xslt.generated.dart"
)

_CHUNK = 64


def canonical_sheets() -> dict[str, bytes]:
    """Every official ``.xslt`` keyed by its POSIX path relative to the resources root."""
    return {
        path.relative_to(SHARED_RESOURCES).as_posix(): path.read_bytes()
        for path in sorted(SHARED_RESOURCES.rglob("*.xslt"))
    }


def _dart_source(sheets: dict[str, bytes]) -> bytes:
    lines = [
        "// GENERATED FILE. DO NOT EDIT.",
        "// Run: python scripts/sync_sat_xslt.py",
        "// Source: packages/shared-data/sat/xsd/resources (official SAT XSLT sheets).",
        "",
        "/// Base64 of each official SAT XSLT sheet, keyed by its path relative to",
        "/// the resources root (`www.sat.gob.mx/...`).",
        "const Map<String, String> satXsltBase64 = {",
    ]
    for name, content in sheets.items():
        if "'" in name or "$" in name or "\\" in name:
            raise ValueError(f"{name} cannot be embedded in a Dart string literal")
        encoded = base64.b64encode(content).decode("ascii")
        chunks = [encoded[i : i + _CHUNK] for i in range(0, len(encoded), _CHUNK)]
        lines.append(f"  '{name}':")
        for index, chunk in enumerate(chunks):
            suffix = "," if index == len(chunks) - 1 else ""
            # `dart format` style: adjacent string continuations get 4 extra spaces.
            indent = " " * (6 if index == 0 else 10)
            lines.append(f"{indent}'{chunk}'{suffix}")
    lines.append("};")
    return ("\n".join(lines) + "\n").encode()


def expected_outputs() -> dict[Path, bytes]:
    """Return every generated artifact and its deterministic content."""
    sheets = canonical_sheets()
    if not sheets:
        raise SystemExit(f"no .xslt sheets found under {SHARED_RESOURCES}")
    return {
        **{PYTHON_XSLT / name: content for name, content in sheets.items()},
        DART_GENERATED: _dart_source(sheets),
    }


def synchronize(*, check: bool) -> None:
    """Write generated outputs, or fail if checked outputs are stale."""
    expected = expected_outputs()
    stale: list[str] = []
    for target, content in expected.items():
        if target.exists() and target.read_bytes() == content:
            continue
        if check:
            stale.append(str(target.relative_to(REPO_ROOT)))
            continue
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(content)

    for orphan in sorted(PYTHON_XSLT.rglob("*.xslt")):
        if orphan in expected:
            continue
        if check:
            stale.append(str(orphan.relative_to(REPO_ROOT)))
        else:
            orphan.unlink()

    if stale:
        raise SystemExit(
            "SAT XSLT package copies are stale; run scripts/sync_sat_xslt.py: "
            + ", ".join(stale)
        )


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--check", action="store_true", help="fail instead of updating stale files"
    )
    args = parser.parse_args()
    synchronize(check=args.check)


if __name__ == "__main__":
    main()
