# Branching and release

- Flow: feature branch → `candidate` → `main` → release. Never commit directly to `main`; never
  force-push `main` or `candidate`; never move or delete tags.
- While CI is suspended, promotion is manual and requires a recorded `scripts/preflight.sh` PASS on
  the exact commit being promoted.
- Versions: SemVer in `gradle.properties` (`VERSION_NAME`). Bump it, move `[Unreleased]` entries of
  [CHANGELOG.md](../../CHANGELOG.md) under the new version, commit `chore(release): x.y.z`.
- Releases produce an AAR, `SHA256SUMS` and `version.json`; GitHub releases are drafts published by
  the owner. No Maven Central or other registry publication without an explicit owner decision.
- Procedure: [docs/release.md](../../docs/release.md).
