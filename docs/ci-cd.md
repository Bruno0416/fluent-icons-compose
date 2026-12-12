# CI/CD

## Current state: Actions suspended

GitHub Actions are **disabled at repository level** and the repository variable
`CI_ENABLED` is `false` (or unset). Every job carries `if: vars.CI_ENABLED == 'true'`, so even if
Actions were enabled by mistake nothing runs. A skipped job is **never** evidence: the gate is local
(`scripts/preflight.sh`). To turn CI on, follow [reenable-ci.md](reenable-ci.md) exactly.

## Workflows

| Workflow | Triggers | Jobs |
|---|---|---|
| `.github/workflows/ci.yml` | push to `main`/`candidate`, `pull_request`, `workflow_dispatch` | `static` (generator `--check`, generator tests, docs links, workflow policy) and `android` (unit tests, lint, release AAR, `apiCheck`, androidTest compile, sample, dependency-lock verification). Reports uploaded as an artifact. |
| `.github/workflows/release.yml` | `workflow_dispatch` (`version`, `draft_release`) | `build` (SemVer + `VERSION_NAME` validation, full preflight, `dist/` with AAR, API dump, licences, `version.json`, `SHA256SUMS`, artifact upload) and optional `draft-release` (the only `contents: write` job; creates a **draft** GitHub release). No registry publication. |

Policies (enforced by `scripts/check_workflows.py`): top-level `permissions: contents: read`,
`concurrency` group, `timeout-minutes` and the `CI_ENABLED` gate on every job, actions pinned to
full commit SHAs, `persist-credentials: false` on checkout, no publication steps, drafts only.

Pinned actions: `actions/checkout@3d3c42e…` (v7.0.1), `actions/setup-java@d1374f8…` (v6.3.0),
`actions/setup-python@6d4fd22…` (v7.1.0), `gradle/actions/setup-gradle@8da46b5…` (v6.4.1),
`actions/upload-artifact@cf430e0…` (v7.0.2). The draft-release job fetches the run's artifact with
the preinstalled `gh` CLI instead of a further third-party action.

## Local preflight

```sh
scripts/preflight.sh            # static + android
scripts/preflight.sh static     # Python checks only (fast)
scripts/preflight.sh android    # Gradle checks only
```

CI calls the same script with the same scope, so a local PASS and a CI PASS mean the same thing.
`actionlint` runs when installed; otherwise preflight prints NOT APPLICABLE for it (YAML parsing
and the policy check still run). PyYAML is taken from `python3`, else `/usr/bin/python3`, else
`PREFLIGHT_YAML_PYTHON`.

## Dependency locking

`lockAllConfigurations()` for every project; the plugin classpath is locked too
(`buildscript-gradle.lockfile`, `settings-gradle.lockfile`). Lockfiles are committed.

```sh
./gradlew resolveAndLockAll                 # verify (fails if resolution leaves the lock state)
./gradlew resolveAndLockAll --write-locks   # refresh after a deliberate version change; review the diff
```

## Branching

feature branch → `candidate` → `main` → release. While CI is suspended, promotion is manual: the
person promoting records a `scripts/preflight.sh` PASS on the exact commit. Details:
[release.md](release.md).
