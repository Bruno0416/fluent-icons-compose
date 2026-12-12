# Generation

`scripts/generate.py` (Python 3.11+, stdlib only, always run with `python3 -I`) turns the curated
manifest `scripts/icons.txt` into three Kotlin files under
`library/src/main/java/io/github/bruno0416/fluent/icons/`: `RegularIcons.kt`, `FilledIcons.kt`,
`FluentIconCatalog.kt`. They carry a "Generated … do not edit" header. There is exactly one
catalogue (`FluentIconCatalog.kt`).

```sh
python3 -I scripts/generate.py            # download what is missing, regenerate
python3 -I scripts/generate.py --check    # exit 1 if committed files differ from fresh output
python3 -I scripts/generate.py --offline  # never touch the network (cache only)
python3 -I -m unittest discover -s scripts -p "test_*.py"   # generator tests
```

## Pinned upstream

`UPSTREAM_REV = e4d15eae757a9b04c9b22186c0b1806f7a7134cc` of `microsoft/fluentui-system-icons`.
The generator resolves folder names through the GitHub git-trees API at that commit and downloads
`assets/<Folder>/SVG/ic_fluent_<id>_24_{regular,filled}.svg` from `raw.githubusercontent.com` at the
same commit. Everything is cached under `scripts/build/<rev>/` (gitignored); a 404 is cached as an
empty file (style absent). Because the source is addressed by an immutable commit SHA, the cache
is content-stable; there is no separate per-file hash list (a possible future hardening).

Bumping upstream: change `UPSTREAM_REV`, regenerate, review the Kotlin diff (renamed or removed
icons are API changes, see [api.md](api.md#stability)), run `./gradlew :fluent-icons:apiCheck`, update
`LICENSES/NOTICE` and the CHANGELOG.

## Adding an icon

1. Find the folder in upstream `assets/` (e.g. `Arrow Sync`) and append its id (`arrow_sync`) to
   `scripts/icons.txt` in the fitting section.
2. `python3 -I scripts/generate.py`.
3. `./gradlew :fluent-icons:apiDump` (new getters), review, add a CHANGELOG entry.
4. `scripts/preflight.sh`.

## Safety checks (fail loudly)

Duplicate or malformed manifest id; id missing upstream; no 24dp regular SVG; viewBox other than
`0 0 24 24`; any element other than `<path>` (circle, rect, g, mask, …); empty path data or path
data outside the whitelist `[MmLlHhVvCcSsQqTtAaZz0-9eE whitespace , . - +]`. SVGs are untrusted
input: they are parsed with regular expressions, never executed or rendered, and only whitelisted
path strings reach Kotlin string literals. `fill-rule="evenodd"` and `fill-opacity`/`opacity` are
honoured.

## RTL mirroring

Upstream publishes no RTL metadata for the SVG assets, so `autoMirror` comes from a name rule:
an id is mirrored when it matches `MIRROR_TOKENS` (a `_`-delimited token `left`, `right`, `back`,
`forward`, `previous`, `next`, `undo`, `redo`, `reply`, `send`, `sign_in`, `sign_out`,
`text_indent`, `text_wrap`; or `open` exactly; or a prefix `arrow_turn`, `arrow_curve`,
`arrow_bounce`, `arrow_redo`, `arrow_undo`) and does not match `NEVER_MIRROR` (`align`, `compass`,
`sort`: physical, not directional). 25 of the 292 icons are mirrored. The Kotlin test
`autoMirrorFollowsTheDirectionalNameRule` pins the same rule.

## Determinism

Output depends only on the manifest, the cached SVGs and the generator source: no timestamps,
manifest order is preserved, path whitespace is normalized. `scripts/test_generate.py` runs the
generator twice offline and asserts byte-identical output equal to the committed files. Those tests
need the cache (run `--check` once with network first) and fail — never skip — without it.
