# Changelog

All notable changes are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses
[Semantic Versioning](https://semver.org/) (pre-1.0: minor versions may break the API, always noted).

## [Unreleased]

## [0.1.0] — not released yet

First standalone and first public version, extracted from an app project without API changes.
Date it when the release is cut (see [docs/release.md](docs/release.md)).

### Added

- `FluentIcons.Regular` / `FluentIcons.Filled`: 292 Fluent UI System Icons (24dp, regular + filled)
  at upstream revision `e4d15eae757a9b04c9b22186c0b1806f7a7134cc`.
- `FluentIcons.pick`, `IconPair`, `FluentIcons.Size`, `FluentIconCatalogScreen`.
- Generator `scripts/generate.py` with `--check` / `--offline`, determinism tests.
- API dump (`library/api/fluent-icons.api`) checked by `:fluent-icons:apiCheck`.
- Dependency locking, sample app, local preflight, gated CI and draft-only release workflows.
- Apache-2.0 licence (`LICENSE`, `NOTICE`) for the project's own code; SPDX identifiers in
  sources. Generated icon files declare `SPDX-License-Identifier: MIT` (Microsoft Fluent UI System
  Icons data, not relicensed).
