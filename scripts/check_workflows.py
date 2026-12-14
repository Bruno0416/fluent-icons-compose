#!/usr/bin/env python3
# Copyright 2026 Bruno0416
# SPDX-License-Identifier: Apache-2.0
"""Static policy check of .github/workflows/*.yml (needs PyYAML, see scripts/requirements-ci.txt).

Enforces: valid YAML; top-level `permissions` with no write scope; every job gated by
`vars.CI_ENABLED == 'true'`, with `timeout-minutes`; every `uses:` pinned to a full commit SHA;
a `concurrency` group; release workflow never publishes and creates at most a draft release.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

try:
    import yaml
except ImportError:  # reported, never skipped
    sys.exit("FAIL: PyYAML missing: python3 -m pip install --require-hashes -r scripts/requirements-ci.txt")

ROOT = Path(__file__).resolve().parent.parent
PINNED = re.compile(r"^[\w.-]+/[\w./-]+@[0-9a-f]{40}$")
GATE = "vars.CI_ENABLED == 'true'"


def check(path: Path) -> list[str]:
    errors: list[str] = []
    text = path.read_text(encoding="utf-8")
    doc = yaml.safe_load(text)
    name = path.name
    # PyYAML reads the bare key `on` as boolean True.
    if not isinstance(doc, dict) or ("on" not in doc and True not in doc):
        return [f"{name}: not a workflow"]
    perms = doc.get("permissions")
    if not isinstance(perms, dict) or any(v == "write" for v in perms.values()):
        errors.append(f"{name}: top-level permissions must exist and be read-only")
    if "concurrency" not in doc:
        errors.append(f"{name}: missing concurrency")
    for job_id, job in (doc.get("jobs") or {}).items():
        where = f"{name}:{job_id}"
        if GATE not in str(job.get("if", "")):
            errors.append(f"{where}: missing `if: {GATE}` gate")
        if "timeout-minutes" not in job:
            errors.append(f"{where}: missing timeout-minutes")
        for step in job.get("steps") or []:
            uses = step.get("uses")
            if uses and not uses.startswith("./") and not PINNED.match(uses):
                errors.append(f"{where}: action not pinned to a commit SHA: {uses}")
    lowered = text.lower()
    for forbidden in ("publishtomavencentral", "publishallpublicationsto", "sonatype", "gradlew publish"):
        if forbidden in lowered:
            errors.append(f"{name}: publication step is forbidden ({forbidden})")
    if "gh release create" in text and "--draft" not in text:
        errors.append(f"{name}: releases must be created as drafts")
    return errors


def main() -> None:
    files = sorted((ROOT / ".github/workflows").glob("*.y*ml"))
    if not files:
        sys.exit("FAIL: no workflows found")
    errors = [e for f in files for e in check(f)]
    if errors:
        print("\n".join(errors))
        sys.exit(f"FAIL: {len(errors)} workflow policy violation(s)")
    print(f"OK: {len(files)} workflows parse and follow the policy")


if __name__ == "__main__":
    main()
