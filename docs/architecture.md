# Architecture

```mermaid
flowchart LR
  manifest[scripts/icons.txt] --> gen[scripts/generate.py]
  upstream[(microsoft/fluentui-system-icons @ UPSTREAM_REV)] -->|24dp SVGs, cached in scripts/build/| gen
  gen --> generated[RegularIcons.kt / FilledIcons.kt / FluentIconCatalog.kt]
  hand[FluentIcons.kt / IconPair.kt / FluentVector.kt / FluentIconCatalogScreen.kt] --> aar[:fluent-icons AAR]
  generated --> aar
  aar --> sample[:sample app]
  aar --> consumer[consumer app via includeBuild]
```

## Gradle build

| Project | Dir | Role |
|---|---|---|
| `:fluent-icons` | `library/` | The library (`com.android.library`, Kotlin built into AGP 9, Compose compiler plugin). group `io.github.bruno0416`, version `VERSION_NAME`. |
| `:sample` | `sample/` | Demo app, never published, never substituted into consumers. |

Single version catalog `gradle/libs.versions.toml`, Gradle wrapper 9.6.1, dependency locking on
every configuration and on the plugin classpath. AGP/Kotlin/Compose must equal those of consuming
apps because a composite build shares one plugin classpath.

## Library sources (`library/src/main/java/io/github/bruno0416/fluent/icons/`)

| File | Kind | Content |
|---|---|---|
| `FluentIcons.kt` | hand-written | Entry object: `Regular`, `Filled`, `pick`, `Size`. |
| `IconPair.kt` | hand-written | Lazy regular/filled pair. |
| `FluentVector.kt` | hand-written, internal | `fluentVector` / `fluentPath` builders used by generated code: 24dp, 24 viewport, solid black fill, `autoMirror` flag. |
| `FluentIconCatalogScreen.kt` | hand-written | Developer catalogue grid + LTR/RTL previews. |
| `RegularIcons.kt`, `FilledIcons.kt` | generated | One cached property per icon (`_Name ?: buildName().also { … }`) and one private builder per icon. |
| `FluentIconCatalog.kt` | generated, internal | `FluentIconEntry` list in manifest order (catalogue and tests only). |

Runtime behaviour: a vector is built (path strings parsed by Compose `addPathNodes`) on first
access and cached in a backing field; no reflection, no resources. The caching is not synchronized:
two threads racing on first access may each build a vector, which is harmless (equal values).
R8 removes unreferenced icon properties and builders in the consumer's release build.

The AAR also ships `assets/licenses/fluent-ui-system-icons-LICENSE.txt` (MIT text) and
`consumer-rules.pro` (no rules needed today).

## Scripts

| Script | Purpose |
|---|---|
| `scripts/generate.py` | Generator ([generation.md](generation.md)). |
| `scripts/test_generate.py` | Generator unit + determinism tests. |
| `scripts/api_dump.py` | API dump/check of the release AAR ([testing.md](testing.md#api-compatibility)). |
| `scripts/check_docs.py`, `scripts/check_workflows.py` | Docs link check, workflow policy. |
| `scripts/preflight.sh` | Runs every check (local gate = CI). |
| `scripts/package_release.sh` | Release `dist/` with checksums and metadata. |
