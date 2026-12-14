#!/usr/bin/env python3
# Copyright 2026 Bruno0416
# SPDX-License-Identifier: Apache-2.0
"""Generate the Compose `ImageVector` sources of the :fluent-icons library.

Reads the curated manifest (icons.txt), downloads the matching official 24dp SVGs of
microsoft/fluentui-system-icons at the commit pinned in UPSTREAM_REV into build/ (gitignored),
and writes RegularIcons.kt / FilledIcons.kt / FluentIconCatalog.kt next to the hand-written library sources.

Usage (stdlib only, run in isolated mode):
    python3 -I scripts/generate.py            # regenerate
    python3 -I scripts/generate.py --check    # fail if committed output is stale
    python3 -I scripts/generate.py --offline  # use the scripts/build/ cache only

Downloaded SVGs are untrusted data: they are only parsed (never executed) and every path must
match a strict character whitelist before it is emitted as a Kotlin string.
"""
from __future__ import annotations

import json
import re
import sys
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO = HERE.parent
MANIFEST = HERE / "icons.txt"
BUILD = HERE / "build"
OUT = REPO / "library/src/main/java/io/github/bruno0416/fluent/icons"
PACKAGE = "io.github.bruno0416.fluent.icons"

UPSTREAM_REPO = "microsoft/fluentui-system-icons"
# Pinned upstream commit (main at the time of generation). Bump deliberately, regenerate, review.
UPSTREAM_REV = "e4d15eae757a9b04c9b22186c0b1806f7a7134cc"
STYLES = ("regular", "filled")

# Upstream publishes no RTL metadata for the SVG assets, so directional glyphs are matched by
# name tokens. Text alignment glyphs are physical and are never mirrored.
MIRROR_TOKENS = re.compile(
    r"(^|_)(left|right|back|forward|previous|next|undo|redo|reply|send|sign_in|sign_out|"
    r"text_indent|text_wrap)(_|$)|^open$|^arrow_turn|^arrow_curve|^arrow_bounce|^arrow_redo|^arrow_undo"
)
NEVER_MIRROR = re.compile(r"align|compass|sort")
PATH_DATA = re.compile(r"^[MmLlHhVvCcSsQqTtAaZz0-9eE\s,.\-+]+$")


def is_mirrored(icon_id: str) -> bool:
    return bool(MIRROR_TOKENS.search(icon_id)) and not NEVER_MIRROR.search(icon_id)


def pascal(icon_id: str) -> str:
    name = "".join(part.capitalize() for part in icon_id.split("_"))
    if not name[0].isalpha():
        name = "Icon" + name
    return name


def read_manifest() -> list[str]:
    ids: list[str] = []
    for line in MANIFEST.read_text().splitlines():
        line = line.split("#", 1)[0].strip()
        if line:
            ids.append(line)
    seen: set[str] = set()
    for i in ids:
        if i in seen:
            sys.exit(f"duplicate manifest entry: {i}")
        if not re.fullmatch(r"[a-z][a-z0-9_]*", i):
            sys.exit(f"invalid manifest entry: {i}")
        seen.add(i)
    return ids


def fetch(url: str, dest: Path, offline: bool) -> str | None:
    if dest.exists():
        return dest.read_text()
    if offline:
        sys.exit(f"offline and not cached: {dest}")
    try:
        with urllib.request.urlopen(url, timeout=30) as r:
            text = r.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        if e.code == 404:
            dest.parent.mkdir(parents=True, exist_ok=True)
            dest.write_text("")  # cache the absence
            return None
        raise
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_text(text)
    return text


def folder_index(offline: bool) -> dict[str, str]:
    """Map manifest id -> upstream folder name (e.g. arrow_left -> 'Arrow Left')."""
    api = f"https://api.github.com/repos/{UPSTREAM_REPO}/git/trees/"
    cache = BUILD / UPSTREAM_REV / "folders.json"
    if cache.exists():
        return json.loads(cache.read_text())
    if offline:
        sys.exit("offline and folder index not cached")
    root = json.load(urllib.request.urlopen(api + UPSTREAM_REV, timeout=30))
    sha = next(t["sha"] for t in root["tree"] if t["path"] == "assets")
    tree = json.load(urllib.request.urlopen(api + sha, timeout=30))
    if tree.get("truncated"):
        sys.exit("upstream assets tree truncated")
    index = {re.sub(r"[^a-z0-9]+", "_", t["path"].lower()).strip("_"): t["path"] for t in tree["tree"]}
    cache.parent.mkdir(parents=True, exist_ok=True)
    cache.write_text(json.dumps(index))
    return index


def parse_svg(icon_id: str, style: str, svg: str) -> list[tuple[str, bool, float]]:
    """Return [(pathData, evenOdd, alpha)] for a 24x24 Fluent SVG."""
    if not re.search(r'viewBox="0 0 24 24"', svg):
        sys.exit(f"{icon_id}/{style}: viewBox is not 0 0 24 24")
    if re.search(r"<(circle|rect|ellipse|line|polygon|polyline|g|defs|mask|clipPath)\b", svg):
        sys.exit(f"{icon_id}/{style}: unsupported SVG element (only <path> is handled)")
    paths: list[tuple[str, bool, float]] = []
    for tag in re.findall(r"<path\b[^>]*>", svg):
        attrs = dict(re.findall(r'([\w:-]+)="([^"]*)"', tag))
        d = attrs.get("d", "")
        if not d or not PATH_DATA.match(d):
            sys.exit(f"{icon_id}/{style}: unsafe or empty path data")
        alpha = float(attrs.get("fill-opacity", attrs.get("opacity", "1")))
        paths.append((" ".join(d.split()), attrs.get("fill-rule") == "evenodd", alpha))
    if not paths:
        sys.exit(f"{icon_id}/{style}: no <path>")
    return paths


# Generated files carry Microsoft's icon path data and stay under its MIT licence
# (LICENSES/FluentUISystemIcons-MIT.txt), unlike the Apache-2.0 generator itself.
HEADER = f"""// Generated by scripts/generate.py — do not edit.
// Source: https://github.com/{UPSTREAM_REPO} @ {UPSTREAM_REV} (MIT, (c) Microsoft Corporation).
// SPDX-License-Identifier: MIT
@file:Suppress("ktlint", "detekt", "RedundantVisibilityModifier", "ObjectPropertyName", "unused")

"""


def render_style(style: str, icons: list[tuple[str, list[tuple[str, bool, float]]]]) -> str:
    cls = style.capitalize()
    out = [HEADER, f"package {PACKAGE}\n\n", "import androidx.compose.ui.graphics.vector.ImageVector\n\n"]
    out.append(f"/** Fluent UI System Icons, {style} style, 24dp. Reached as `FluentIcons.{cls}.<Name>`. */\n")
    out.append(f"public object {cls}Icons {{\n")
    for icon_id, _ in icons:
        n = pascal(icon_id)
        out.append(f"    /** `ic_fluent_{icon_id}_24_{style}` */\n")
        out.append(f"    public val {n}: ImageVector\n")
        out.append(f"        get() = _{n} ?: build{n}().also {{ _{n} = it }}\n\n")
    for icon_id, _ in icons:
        out.append(f"    private var _{pascal(icon_id)}: ImageVector? = null\n")
    out.append("}\n\n")
    for icon_id, paths in icons:
        n = pascal(icon_id)
        mirror = "true" if is_mirrored(icon_id) else "false"
        out.append(f'private fun build{n}(): ImageVector = fluentVector("{cls}.{n}", {mirror}) {{\n')
        for d, even_odd, alpha in paths:
            args = [f'"{d}"']
            if even_odd:
                args.append("evenOdd = true")
            if alpha != 1.0:
                args.append(f"alpha = {alpha}f")
            out.append(f"    fluentPath({', '.join(args)})\n")
        out.append("}\n\n")
    return "".join(out).rstrip() + "\n"


def render_catalog(ids: list[str], has_filled: set[str]) -> str:
    out = [HEADER, f"package {PACKAGE}\n\n"]
    out.append("/** One bundled icon: upstream id, mirroring flag and both styles (filled may be absent). */\n")
    out.append("internal class FluentIconEntry(\n    val id: String,\n    val name: String,\n    val autoMirror: Boolean,\n")
    out.append("    val regular: () -> androidx.compose.ui.graphics.vector.ImageVector,\n")
    out.append("    val filled: (() -> androidx.compose.ui.graphics.vector.ImageVector)?,\n)\n\n")
    out.append("/** Every bundled icon in manifest order. Referenced only by the catalogue and tests. */\n")
    out.append("internal val FluentIconCatalog: List<FluentIconEntry> = listOf(\n")
    for i in ids:
        n = pascal(i)
        filled = f"{{ FluentIcons.Filled.{n} }}" if i in has_filled else "null"
        mirror = "true" if is_mirrored(i) else "false"
        out.append(f'    FluentIconEntry("{i}", "{n}", {mirror}, {{ FluentIcons.Regular.{n} }}, {filled}),\n')
    out.append(")\n")
    return "".join(out)


def generate(offline: bool) -> dict[str, str]:
    """Return {file name: Kotlin source} for the manifest. Pure function of manifest + SVG cache."""
    ids = read_manifest()
    index = folder_index(offline)
    regular: list = []
    filled: list = []
    for icon_id in ids:
        folder = index.get(icon_id)
        if folder is None:
            sys.exit(f"{icon_id}: no such upstream icon at {UPSTREAM_REV}")
        for style, bucket in (("regular", regular), ("filled", filled)):
            url = (f"https://raw.githubusercontent.com/{UPSTREAM_REPO}/{UPSTREAM_REV}/assets/"
                   f"{urllib.parse.quote(folder)}/SVG/ic_fluent_{icon_id}_24_{style}.svg")
            svg = fetch(url, BUILD / UPSTREAM_REV / folder / f"{icon_id}_24_{style}.svg", offline)
            if svg:
                bucket.append((icon_id, parse_svg(icon_id, style, svg)))
            elif style == "regular":
                sys.exit(f"{icon_id}: no 24 regular SVG upstream")
    return {
        "RegularIcons.kt": render_style("regular", regular),
        "FilledIcons.kt": render_style("filled", filled),
        "FluentIconCatalog.kt": render_catalog(ids, {i for i, _ in filled}),
    }


def main() -> None:
    check = "--check" in sys.argv
    offline = "--offline" in sys.argv
    files = generate(offline)
    stale = []
    for name, text in files.items():
        target = OUT / name
        if check:
            if not target.exists() or target.read_text() != text:
                stale.append(name)
        else:
            OUT.mkdir(parents=True, exist_ok=True)
            target.write_text(text)
    count = len(read_manifest())
    if check:
        if stale:
            sys.exit(f"STALE generated files: {', '.join(stale)} — run scripts/generate.py")
        print(f"OK: {count} icons up to date @ {UPSTREAM_REV[:10]}")
    else:
        print(f"generated {', '.join(files)} from {count} manifest entries")


if __name__ == "__main__":
    main()
