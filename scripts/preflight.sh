#!/usr/bin/env bash
# Copyright 2026 Bruno0416
# SPDX-License-Identifier: Apache-2.0
# Runs every CI check locally, in the same order and with the same commands as .github/workflows.
# Usage: scripts/preflight.sh [all|static|android]   (default: all)
# Prints PASS/FAIL per check and exits non-zero on the first failure. Needs: python3 (stdlib; PyYAML
# for the workflow check, see scripts/requirements-ci.txt), JDK 21, Android SDK (local.properties
# sdk.dir or ANDROID_HOME). The generator check downloads the pinned upstream SVGs once into
# scripts/build/ (gitignored) and runs offline afterwards.
set -euo pipefail

scope="${1:-all}"
root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root"

# PyYAML may live in another interpreter than the default python3 (e.g. the system one).
yaml_python="${PREFLIGHT_YAML_PYTHON:-python3}"
if ! "$yaml_python" -c "import yaml" 2>/dev/null && [ -x /usr/bin/python3 ] \
    && /usr/bin/python3 -c "import yaml" 2>/dev/null; then
  yaml_python=/usr/bin/python3
fi

step() {
  local label="$1"; shift
  echo "==> $label"
  if "$@"; then echo "PASS: $label"; else echo "FAIL: $label"; exit 1; fi
}

run_static() {
  step "generator --check (no drift)" python3 -I scripts/generate.py --check
  step "generator unit tests (determinism)" python3 -I -m unittest discover -s scripts -p "test_*.py"
  step "docs link check" python3 -I scripts/check_docs.py
  step "workflow policy + YAML parse" "$yaml_python" -I scripts/check_workflows.py
  if command -v actionlint >/dev/null 2>&1; then
    step "actionlint" actionlint
  else
    echo "NOT APPLICABLE: actionlint not installed (YAML parse + policy check still ran)"
  fi
}

run_android() {
  step "Gradle build, tests, lint, API, sample, androidTest compile, lock verification" \
    ./gradlew --no-configuration-cache \
      :fluent-icons:testDebugUnitTest \
      :fluent-icons:lintDebug \
      :fluent-icons:assembleRelease \
      :fluent-icons:apiCheck \
      :fluent-icons:compileDebugAndroidTestKotlin \
      :fluent-icons:assembleDebugAndroidTest \
      :sample:assembleDebug \
      :sample:lintDebug \
      resolveAndLockAll
}

case "$scope" in
  static) run_static ;;
  android) run_android ;;
  all) run_static; run_android ;;
  *) echo "usage: $0 [all|static|android]" >&2; exit 2 ;;
esac
echo "PREFLIGHT ($scope): PASS"
