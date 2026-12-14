#!/usr/bin/env python3
# Copyright 2026 Bruno0416
# SPDX-License-Identifier: Apache-2.0
"""Dump or check the JVM-visible API of the release AAR (library/api/fluent-icons.api).

Why: neither org.jetbrains.kotlinx.binary-compatibility-validator 0.18.1 nor Kotlin 2.4.21's built-in
ABI validation wires the Android target when AGP 9 provides Kotlin (see docs/testing.md). This is a
deliberately small replacement based on `javap -public`, run by the Gradle tasks
`:fluent-icons:apiDump` and `:fluent-icons:apiCheck`.

Limit: bytecode has no Kotlin visibility, so Kotlin `internal` top-level declarations (public in
bytecode) appear in the dump too. The dump is therefore a superset of the Kotlin public API: a change
is never missed, but an internal change also requires a reviewed dump update. Compiler-generated
classes and members (names with a `$` segment: lambdas, ComposableSingletons, access$, $stable,
internal name mangling) are dropped because they are not API and change between compiler versions.

Usage (stdlib only):
    python3 -I scripts/api_dump.py --aar <release.aar> --javap <javap> --dump <file.api> [--check]
"""
from __future__ import annotations

import argparse
import difflib
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path


def class_names(jar: Path) -> list[str]:
    with zipfile.ZipFile(jar) as z:
        names = [n[:-6].replace("/", ".") for n in z.namelist() if n.endswith(".class")]
    return sorted(n for n in names if not n.endswith("module-info") and not n.endswith(".R")
                  and ".R$" not in n and not n.endswith(".BuildConfig"))


def is_synthetic_class(name: str) -> bool:
    """Compiler-generated classes (lambdas, Compose singletons) are not API and are unstable."""
    simple = name.rsplit(".", 1)[-1]
    nested = simple.split("$")[1:]
    return simple.startswith("ComposableSingletons") or any(not p or not p[0].isupper() for p in nested)


def is_synthetic_member(line: str) -> bool:
    # `$` marks compiler-generated members: access$..., $stable, lambda$..., internal name mangling.
    head = line.split("(", 1)[0]
    return "$" in head.split()[-1] if head.split() else False


def filter_block(lines: list[str]) -> list[str]:
    header, members = lines[0], lines[1:-1]
    kept = [m for m in members if not is_synthetic_member(m)]
    if not kept and header.split(" class ")[-1].split()[0].endswith("Kt"):
        return []  # file facade with nothing but synthetic accessors
    return [header, *kept, lines[-1]]


def dump(aar: Path, javap: str) -> str:
    with tempfile.TemporaryDirectory() as tmp:
        with zipfile.ZipFile(aar) as z:
            z.extract("classes.jar", tmp)
        jar = Path(tmp) / "classes.jar"
        blocks: list[str] = []
        for cls in class_names(jar):
            if is_synthetic_class(cls):
                continue
            out = subprocess.run(
                [javap, "-public", "-cp", str(jar), cls],
                check=True, capture_output=True, text=True,
            ).stdout
            lines = [line.rstrip() for line in out.splitlines() if not line.startswith("Compiled from")]
            lines = filter_block(lines) if lines else []
            if lines:
                blocks.append("\n".join(lines))
    return "\n\n".join(blocks) + "\n"


def main() -> None:
    ap = argparse.ArgumentParser()
    ap.add_argument("--aar", type=Path, required=True)
    ap.add_argument("--javap", required=True)
    ap.add_argument("--dump", type=Path, required=True)
    ap.add_argument("--check", action="store_true")
    args = ap.parse_args()
    current = dump(args.aar, args.javap)
    if not args.check:
        args.dump.parent.mkdir(parents=True, exist_ok=True)
        args.dump.write_text(current)
        print(f"API dump written: {args.dump}")
        return
    reference = args.dump.read_text() if args.dump.exists() else ""
    if reference != current:
        diff = difflib.unified_diff(reference.splitlines(), current.splitlines(),
                                    "reference", "current", lineterm="", n=1)
        print("\n".join(list(diff)[:200]))
        sys.exit(f"API changed: review, then run ./gradlew :fluent-icons:apiDump ({args.dump})")
    print(f"API check OK: {args.dump}")


if __name__ == "__main__":
    main()
