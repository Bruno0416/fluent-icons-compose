# Copyright 2026 Bruno0416
# SPDX-License-Identifier: Apache-2.0
"""Tests of scripts/generate.py (stdlib unittest).

Run from the repository root:
    python3 -I -m unittest discover -s scripts -p "test_*.py" -v

The determinism tests read the SVG cache in scripts/build/ (gitignored). Populate it first with
`python3 -I scripts/generate.py --check` (needs network once); they fail, never skip, without it.
"""
from __future__ import annotations

import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import generate  # noqa: E402

SVG_HEAD = '<svg width="24" height="24" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">'


class PureRulesTest(unittest.TestCase):
    def test_pascal_case_names(self) -> None:
        self.assertEqual("ArrowLeft", generate.pascal("arrow_left"))
        self.assertEqual("LineHorizontal3", generate.pascal("line_horizontal_3"))
        self.assertEqual("Icon3d", generate.pascal("3d"))

    def test_mirroring_rule(self) -> None:
        for mirrored in ("arrow_left", "chevron_right", "arrow_undo", "open", "send", "text_indent_increase"):
            self.assertTrue(generate.is_mirrored(mirrored), mirrored)
        for plain in ("heart", "search", "chevron_down", "text_align_left", "arrow_sort", "compass_northwest"):
            self.assertFalse(generate.is_mirrored(plain), plain)

    def test_parse_svg_accepts_plain_paths(self) -> None:
        svg = SVG_HEAD + '<path d="M2 2 L22 22Z" fill-rule="evenodd" fill-opacity="0.5"/></svg>'
        self.assertEqual([("M2 2 L22 22Z", True, 0.5)], generate.parse_svg("x", "regular", svg))

    def test_parse_svg_rejects_unsafe_input(self) -> None:
        bad = {
            "viewBox": '<svg viewBox="0 0 20 20"><path d="M0 0Z"/></svg>',
            "element": SVG_HEAD + '<circle r="2"/><path d="M0 0Z"/></svg>',
            "path data": SVG_HEAD + '<path d="M0 0Z&quot;);"/></svg>',
            "no path": SVG_HEAD + "</svg>",
        }
        for label, svg in bad.items():
            with self.subTest(label), self.assertRaises(SystemExit):
                generate.parse_svg("x", "regular", svg)

    def test_manifest_rejects_duplicates_and_bad_ids(self) -> None:
        original = generate.MANIFEST
        try:
            for body in ("heart\nheart\n", "Heart\n", "arrow-left\n"):
                with self.subTest(body), tempfile.TemporaryDirectory() as tmp:
                    manifest = Path(tmp) / "icons.txt"
                    manifest.write_text(body)
                    generate.MANIFEST = manifest
                    with self.assertRaises(SystemExit):
                        generate.read_manifest()
        finally:
            generate.MANIFEST = original


class DeterminismTest(unittest.TestCase):
    def setUp(self) -> None:
        cache = generate.BUILD / generate.UPSTREAM_REV / "folders.json"
        if not cache.exists():
            self.fail(f"SVG cache missing ({cache}); run `python3 -I scripts/generate.py --check` first")

    def test_two_runs_are_byte_identical(self) -> None:
        first = generate.generate(offline=True)
        second = generate.generate(offline=True)
        self.assertEqual(sorted(first), ["FilledIcons.kt", "FluentIconCatalog.kt", "RegularIcons.kt"])
        for name in first:
            self.assertEqual(first[name].encode(), second[name].encode(), name)

    def test_output_matches_committed_sources(self) -> None:
        for name, text in generate.generate(offline=True).items():
            self.assertEqual((generate.OUT / name).read_text(), text, f"{name} drifted; regenerate")

    def test_one_catalogue_entry_per_manifest_id(self) -> None:
        catalog = generate.generate(offline=True)["FluentIconCatalog.kt"]
        self.assertEqual(len(generate.read_manifest()), catalog.count('    FluentIconEntry("'))


if __name__ == "__main__":
    unittest.main()
