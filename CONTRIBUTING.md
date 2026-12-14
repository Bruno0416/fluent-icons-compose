# Contributing

Contributions are welcome. The project's own code is licensed under the
[Apache License 2.0](LICENSE); unless you state otherwise, a contribution you submit is licensed
under the same terms (section 5 of the licence). Icon path data comes only from the upstream
Fluent UI System Icons and stays MIT (see [LICENSES/README.md](LICENSES/README.md)); never add icon
artwork from any other source. The notes below describe how changes are made.

## Setup

- JDK 21, Android SDK with platform 37 (`local.properties` with `sdk.dir=...`, gitignored, or
  `ANDROID_HOME`), Python 3.11+ (stdlib), optionally PyYAML (`scripts/requirements-ci.txt`) and
  `actionlint`.
- First run of the generator check downloads the pinned upstream SVGs into `scripts/build/`.

## Workflow

1. Branch from `candidate`: `feat/...`, `fix/...`, `docs/...`, `chore/...`.
2. Make the change with its tests and docs. For new icons: [docs/generation.md](docs/generation.md).
3. If the API dump changes, review the diff, run `./gradlew :fluent-icons:apiDump`, add a
   [CHANGELOG.md](CHANGELOG.md) entry and say why in the commit body.
4. If a dependency changes, refresh lockfiles with `./gradlew resolveAndLockAll --write-locks` and
   review the lockfile diff.
5. Run `scripts/preflight.sh` and keep its output for the review.
6. Commit with [Conventional Commits](https://www.conventionalcommits.org/) (`feat(icons): add
   arrow_sync`, `fix(generator): ...`, `docs: ...`).
7. Promotion: feature → `candidate` → `main` → release. See [docs/release.md](docs/release.md).

## Style

- Kotlin official code style, explicit API mode (`public` is mandatory on API declarations).
- Python: stdlib only, run with `python3 -I`; external data (SVGs) is untrusted and only parsed.
- New hand-written source files start with `// SPDX-License-Identifier: Apache-2.0` (`#` in
  scripts). Generated files keep the `SPDX-License-Identifier: MIT` header emitted by the generator.
- No speculative abstractions; no new runtime dependency without a written reason.
