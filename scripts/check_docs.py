#!/usr/bin/env python3
# Copyright 2026 Bruno0416
# SPDX-License-Identifier: Apache-2.0
"""Check that every relative Markdown link (and #anchor) in the repository resolves.

Usage: python3 -I scripts/check_docs.py      (stdlib only; external http(s) links are not fetched)
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SKIP_DIRS = {".git", ".gradle", ".kotlin", "build", ".idea", ".impeccable", ".serena"}
LINK = re.compile(r"(?<!!)\[[^\]]*\]\(([^)\s]+)(?:\s+\"[^\"]*\")?\)")
FENCE = re.compile(r"^(```|~~~)")


def markdown_files() -> list[Path]:
    return sorted(p for p in ROOT.rglob("*.md") if not SKIP_DIRS.intersection(p.relative_to(ROOT).parts))


def anchors(path: Path) -> set[str]:
    out: set[str] = set()
    in_fence = False
    for line in path.read_text(encoding="utf-8").splitlines():
        if FENCE.match(line):
            in_fence = not in_fence
        if in_fence or not line.startswith("#"):
            continue
        title = line.lstrip("#").strip().lower()
        slug = re.sub(r"[^\w\- ]", "", title).replace(" ", "-")
        out.add(slug)
    return out


def links(path: Path) -> list[str]:
    found: list[str] = []
    in_fence = False
    for line in path.read_text(encoding="utf-8").splitlines():
        if FENCE.match(line):
            in_fence = not in_fence
            continue
        if not in_fence:
            found += LINK.findall(re.sub(r"`[^`]*`", "", line))
    return found


def main() -> None:
    errors: list[str] = []
    files = markdown_files()
    for md in files:
        for target in links(md):
            if re.match(r"^[a-z]+:", target):  # http(s), mailto: not checked offline
                continue
            path_part, _, anchor = target.partition("#")
            dest = (md.parent / path_part).resolve() if path_part else md
            rel = md.relative_to(ROOT)
            if not dest.exists():
                errors.append(f"{rel}: broken link {target}")
            elif anchor and dest.suffix == ".md" and anchor not in anchors(dest):
                errors.append(f"{rel}: missing anchor {target}")
    if errors:
        print("\n".join(errors))
        sys.exit(f"FAIL: {len(errors)} broken link(s)")
    print(f"OK: links resolve in {len(files)} Markdown files")


if __name__ == "__main__":
    main()
