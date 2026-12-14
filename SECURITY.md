# Security

## Reporting

Report suspected vulnerabilities privately, through GitHub private vulnerability reporting
(Security tab → "Report a vulnerability") or by email to brunomcalderonv@gmail.com. Do not open a
public issue. Include the affected commit, the steps to reproduce and the impact you expect.

## Supported versions

Only the latest commit on `main` (currently version 0.1.0) receives fixes.

## Scope and measures

The library holds no secrets, performs no I/O, networking or reflection at runtime, and declares no
Android permissions. The supply-chain surface is the build:

- **Upstream icons**: SVGs are downloaded only at generation time, from one pinned commit of
  `microsoft/fluentui-system-icons`. They are parsed, never executed; path data must match a strict
  character whitelist and only `<path>` elements on a 24×24 viewBox are accepted
  ([docs/generation.md](docs/generation.md)).
- **Dependencies**: versions in `gradle/libs.versions.toml`; every resolved configuration and the
  plugin classpath are locked (`*.lockfile`, committed). CI Python dependencies are hash-pinned.
- **Gradle wrapper**: distribution URL is pinned; `validateDistributionUrl=true`.
- **GitHub Actions**: third-party actions are pinned to full commit SHAs, workflows default to
  `contents: read`, and only the draft-release job gets `contents: write`. Nothing is published to a
  package registry.
- **Secrets**: none are needed today. Never commit keys, tokens or `local.properties`.
