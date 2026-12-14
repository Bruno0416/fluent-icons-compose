#!/usr/bin/env bash
# Copyright 2026 Bruno0416
# SPDX-License-Identifier: Apache-2.0
# Collects the release AAR, licences and version metadata into dist/ and writes SHA256SUMS.
# Usage: scripts/package_release.sh <version> <commit-sha>
# Requires a prior `./gradlew :fluent-icons:assembleRelease` (scripts/preflight.sh runs it).
# Never publishes anything.
set -euo pipefail

version="${1:?version required}"
commit="${2:?commit sha required}"
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root"

declared="$(sed -n 's/^VERSION_NAME=//p' gradle.properties)"
[ "$declared" = "$version" ] || { echo "version $version != VERSION_NAME $declared" >&2; exit 1; }
aar="library/build/outputs/aar/fluent-icons-release.aar"
[ -f "$aar" ] || { echo "missing $aar: run ./gradlew :fluent-icons:assembleRelease" >&2; exit 1; }

rm -rf dist && mkdir -p dist
cp "$aar" "dist/fluent-icons-$version.aar"
cp LICENSE NOTICE LICENSES/FluentUISystemIcons-MIT.txt dist/
cp LICENSES/NOTICE dist/NOTICE-FluentUISystemIcons
cp library/api/fluent-icons.api "dist/fluent-icons-$version.api"

toml() { sed -n "s/^$1 = \"\(.*\)\"/\1/p" gradle/libs.versions.toml; }
upstream="$(sed -n 's/^UPSTREAM_REV = "\(.*\)"/\1/p' scripts/generate.py)"
cat > dist/version.json <<EOF
{
  "group": "io.github.bruno0416",
  "artifact": "fluent-icons",
  "version": "$version",
  "commit": "$commit",
  "upstreamFluentRevision": "$upstream",
  "agp": "$(toml agp)",
  "kotlin": "$(toml kotlin)",
  "compose": "$(toml composeUi)",
  "minSdk": 23
}
EOF

(cd dist && sha256sum -- * | grep -v ' SHA256SUMS$' > SHA256SUMS)
echo "dist/ ready:"
cat dist/SHA256SUMS
