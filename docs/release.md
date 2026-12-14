# Release

## Branching and promotion

```
feat/… ──PR──▶ candidate ──PR──▶ main ──workflow_dispatch──▶ release (draft)
```

- Work on short-lived branches from `candidate`; integrate through a pull request.
- `candidate` → `main` when the batch is ready. `main` is always releasable.
- While Actions are suspended ([ci-cd.md](ci-cd.md)), every promotion is **manual** and needs a
  recorded `scripts/preflight.sh` PASS on the exact commit being promoted. Skipped CI jobs are never
  evidence.
- Never commit directly to `main`, never force-push `main`/`candidate`, never move or delete tags.

## Versioning

SemVer 2.0.0, single source: `VERSION_NAME` in `gradle.properties`. Pre-1.0, a breaking API change
bumps the minor version and is flagged in the CHANGELOG.

## Procedure

1. On a branch: bump `VERSION_NAME`, move `[Unreleased]` notes in `CHANGELOG.md` under the new
   version with the date, commit `chore(release): x.y.z`, promote to `main`.
2. Local build of the artifacts (always possible, CI or not):
   ```sh
   scripts/preflight.sh
   scripts/package_release.sh x.y.z "$(git rev-parse HEAD)"
   (cd dist && sha256sum --check SHA256SUMS)
   ```
   `dist/` contains `fluent-icons-x.y.z.aar`, `fluent-icons-x.y.z.api`, the project's `LICENSE`
   (Apache-2.0) and `NOTICE`, the Fluent MIT licence and its notice (`NOTICE-FluentUISystemIcons`),
   `version.json` (coordinates, commit, upstream revision, AGP/Kotlin/Compose versions) and
   `SHA256SUMS`.
3. With CI enabled: run the **Release** workflow on `main` with `version=x.y.z`
   (`draft_release=true` to get a draft GitHub release). Review the draft, its checksums and notes;
   publishing it (which creates tag `vx.y.z`) is a manual owner action.

There is **no** Maven Central (or other registry) publication. Consumers use a pinned commit
through `includeBuild` (README). Adding publication needs an owner decision, signing keys and a new
reviewed workflow.
