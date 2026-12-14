# AGENTS.md — fluent-icons-compose

Entry point for every coding agent and for humans. Read it fully before changing anything.

## What this is

A standalone Android library: Fluent UI System Icons as Compose `ImageVector`s
(`io.github.bruno0416:fluent-icons`, package `io.github.bruno0416.fluent.icons`), plus a demo app
(`:sample`) and a Python generator (`scripts/`). See [README.md](README.md) and
[docs/architecture.md](docs/architecture.md).

## Instruction hierarchy

1. Explicit instructions from the owner in the current session.
2. This file.
3. Topic rules in [.agents/](.agents/README.md).
4. Everything in [docs/](docs/architecture.md).

If two levels conflict, stop, report it and fix the lower one in the same change.
`CLAUDE.md` and any other tool-specific file only point here; they never restate rules.

## Non-negotiable rules

- **Public API is stable.** `FluentIcons.Regular/Filled`, `IconPair`, `pick`, `FluentIcons.Size`,
  `FluentIconCatalogScreen` and every generated icon name are API. Any change shows up in
  `library/api/fluent-icons.api` and needs an explicit, reviewed `apiDump` plus a CHANGELOG entry;
  removals or renames are breaking (major version once 1.0). Package name never changes.
- **Generated files are never edited by hand** (`RegularIcons.kt`, `FilledIcons.kt`,
  `FluentIconCatalog.kt`). Change `scripts/icons.txt` or `scripts/generate.py` and regenerate; one
  catalogue only.
- **Pinned upstream.** Icons come only from the official 24dp SVGs of
  `microsoft/fluentui-system-icons` at `UPSTREAM_REV`. Bumps are deliberate, reviewed changes.
- **Versions match consumers.** AGP, Kotlin and Compose stay identical to the apps that include this
  build (`gradle/libs.versions.toml`); dependency lockfiles are committed and refreshed deliberately.
- **No app coupling.** No dependency on any app, backend, provider, theme palette or navigation; no
  product names in identifiers or docs. No new runtime dependency without a written reason.
- **Local-first.** `scripts/preflight.sh` passes before every commit you hand over. GitHub Actions
  are suspended (`CI_ENABLED=false`): a skipped job is never evidence. Never push, create
  repositories or call GitHub APIs unless the owner asks.
- **Never weaken a gate** (test, lint, API check, generator check, lock verification) to get green.
- **Evidence or it did not happen.** Report checks as PASS / FAIL / BLOCKED / NOT APPLICABLE with
  the exact command and its output.
- **Licences.** The project's own code is Apache-2.0 (`LICENSE`, `NOTICE`); new hand-written
  sources start with `SPDX-License-Identifier: Apache-2.0`. Fluent icon data is MIT, (c) Microsoft:
  the generated files keep `SPDX-License-Identifier: MIT` and are never relicensed; keep
  `LICENSES/` and the AAR asset. See [LICENSES/README.md](LICENSES/README.md).
- Conventional Commits, English for code and docs, short-lived branches (see
  [.agents/rules/release.md](.agents/rules/release.md)).

## Where things are

| Need | Location |
|---|---|
| Topic rules (naming, testing, release, CI) | [.agents/README.md](.agents/README.md) |
| Architecture, API, generation, tests | [docs/architecture.md](docs/architecture.md), [docs/api.md](docs/api.md), [docs/generation.md](docs/generation.md), [docs/testing.md](docs/testing.md) |
| CI/CD, release, re-enabling Actions | [docs/ci-cd.md](docs/ci-cd.md), [docs/release.md](docs/release.md), [docs/reenable-ci.md](docs/reenable-ci.md) |
| Local gate | `scripts/preflight.sh` |

## Definition of done

Code + tests + docs (+ API dump and CHANGELOG when the API changes) updated, `scripts/preflight.sh`
PASS with recorded output, commit in Conventional Commits form.
