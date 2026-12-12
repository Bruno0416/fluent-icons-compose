# fluent-icons-compose

Microsoft [Fluent UI System Icons](https://github.com/microsoft/fluentui-system-icons) as Jetpack
Compose `ImageVector`s for Android: 292 curated glyphs, each in a **regular** (outline) and a
**filled** style. Vectors are generated from the official 24dp SVGs at a
pinned upstream commit, built lazily on first access and cached. No resources, no fonts, no
reflection; R8 removes every icon the app never reads.

The library was extracted from an app project into this standalone repository. It has no runtime
dependency other than Compose UI/Foundation.

| | |
|---|---|
| Coordinates | `io.github.bruno0416:fluent-icons` (version `0.1.0`, see `gradle.properties`) |
| Package | `io.github.bruno0416.fluent.icons` |
| minSdk / compileSdk | 23 / 37 |
| Built with | AGP 9.4.1, Kotlin 2.4.21 (built into AGP), Compose UI 1.12.1, Gradle 9.6.1, JDK 21 |
| Status | Pre-1.0. Not published to any Maven repository yet. |

## Installation

There is no Maven publication yet. Consume the source with a **Gradle composite build**, pinned to a
commit through a git submodule (or any checkout you control).

```sh
git submodule add <this-repository-url> third_party/fluent-icons-compose
git -C third_party/fluent-icons-compose checkout <commit-sha>   # pin an exact, reviewed SHA
git add .gitmodules third_party/fluent-icons-compose
```

`settings.gradle.kts` of the consuming build:

```kotlin
includeBuild("third_party/fluent-icons-compose")
```

Module `build.gradle.kts`:

```kotlin
dependencies {
    implementation("io.github.bruno0416:fluent-icons:0.1.0")
}
```

Gradle substitutes that coordinate with the included project `:fluent-icons` automatically (the
project's `group` is `io.github.bruno0416` and its name is `fluent-icons`); the version string is
ignored for included builds. Requirements for the consumer:

- **Same AGP and Kotlin versions** as `gradle/libs.versions.toml` here (a composite build shares one
  plugin classpath). Bump both builds together.
- Compose enabled in the consuming module. The library ships no `material3` dependency; use
  `androidx.compose.material3.Icon` (or `Image`) from your own dependencies.
- Only the `:fluent-icons` project is substituted; the `:sample` app is never pulled in.

## Usage

```kotlin
import io.github.bruno0416.fluent.icons.FluentIcons
import io.github.bruno0416.fluent.icons.IconPair

@Composable
fun Toolbar(onBack: () -> Unit, favourite: Boolean, onFavourite: () -> Unit) {
    Row {
        IconButton(onClick = onBack) {
            // Directional glyph: mirrors automatically in right-to-left layouts.
            Icon(FluentIcons.Regular.ArrowLeft, contentDescription = stringResource(R.string.back))
        }
        IconButton(onClick = onFavourite) {
            Icon(
                imageVector = FluentIcons.pick(favourite, FluentIcons.Regular.Heart, FluentIcons.Filled.Heart),
                contentDescription = stringResource(if (favourite) R.string.unfavourite else R.string.favourite),
            )
        }
    }
}

// A pair declared once, resolved by state. Declaring it builds nothing.
val Favourite = IconPair({ FluentIcons.Regular.Heart }, { FluentIcons.Filled.Heart })
Icon(Favourite.resolve(selected), contentDescription = null)

// Glyph without a filled variant: both states use the same vector.
val Settings = IconPair.same { FluentIcons.Regular.Settings }
```

### API

| Symbol | Purpose |
|---|---|
| `FluentIcons.Regular.<Name>` / `FluentIcons.Filled.<Name>` | The icons (`RegularIcons`, `FilledIcons` objects), `ImageVector`, PascalCase of the upstream id (`arrow_left` → `ArrowLeft`; ids starting with a digit get an `Icon` prefix). |
| `FluentIcons.pick(selected, regular, filled)` | `filled` when `selected`, else `regular`. No animation. |
| `IconPair(regular, filled)`, `.regular`, `.filled`, `.resolve(selected)`, `IconPair.same(icon)` | Lazy regular/filled pair for selectable controls. |
| `FluentIcons.Size.{Small, Medium, Default, Large, ExtraLarge}` | 16 / 20 / 24 / 32 / 48 dp. |
| `@Composable FluentIconCatalogScreen(modifier)` | Developer catalogue grid (all icons, both styles, RTL markers). |

Full reference and stability rules: [docs/api.md](docs/api.md). The list of bundled icons is
[scripts/icons.txt](scripts/icons.txt); the sample app and `FluentIconCatalogScreen` show them all.

### Variants, size, tint, accessibility, RTL

- **Variants**: regular for the resting state, filled for selected/active. Every bundled glyph has
  both today; if a future manifest entry has no 24dp filled SVG upstream, the generator emits it
  only under `FluentIcons.Regular` (use `IconPair.same`).
- **Size**: every vector is authored at 24×24dp on a 24×24 viewport. Resize with
  `Modifier.size(FluentIcons.Size.Large)` (or any `Dp`); the vector scales without loss.
- **Tint**: paths use a solid black fill and no strokes, so `Icon` tints the whole glyph with
  `LocalContentColor` (or its `tint` argument). With `Image`, pass `colorFilter = ColorFilter.tint(...)`.
- **Accessibility**: pass a localized `contentDescription` for actionable icons; `null` for
  decorative ones next to a text label. Icons carry no built-in description.
- **RTL**: directional glyphs (left/right, back/forward, previous/next, undo/redo, reply, send,
  sign in/out, open, text indent/wrap, turn/curve arrows) set `autoMirror = true` and flip in RTL
  layouts. Alignment, compass and sort glyphs never mirror. The rule is documented in
  [docs/generation.md](docs/generation.md#rtl-mirroring).

## Sample app

`sample/` (`io.github.bruno0416.fluent.icons.sample`, minSdk 24 because of Material 3 1.5) shows the
API in use, an RTL switch and the full catalogue: `./gradlew :sample:installDebug`.

## Generation

`RegularIcons.kt`, `FilledIcons.kt` and `FluentIconCatalog.kt` are generated by
`scripts/generate.py` (Python stdlib) from `scripts/icons.txt` and must not be edited by hand.

```sh
python3 -I scripts/generate.py            # download pinned SVGs (cached in scripts/build/) and regenerate
python3 -I scripts/generate.py --check    # fail if the committed sources drift
python3 -I scripts/generate.py --offline  # use the cache only
```

Adding an icon, bumping the upstream revision and the safety checks: [docs/generation.md](docs/generation.md).

## Development

```sh
scripts/preflight.sh            # every CI check, locally (static + Android)
./gradlew :fluent-icons:testDebugUnitTest :fluent-icons:apiCheck
```

GitHub Actions are suspended for this repository (`CI_ENABLED=false`): local preflight is the
gate. Architecture: [docs/architecture.md](docs/architecture.md) · tests:
[docs/testing.md](docs/testing.md) · CI/CD: [docs/ci-cd.md](docs/ci-cd.md) · releases:
[docs/release.md](docs/release.md) · re-enabling CI: [docs/reenable-ci.md](docs/reenable-ci.md).

## Licences

- Icons: MIT, (c) Microsoft Corporation — [LICENSES/FluentUISystemIcons-MIT.txt](LICENSES/FluentUISystemIcons-MIT.txt)
  and [LICENSES/NOTICE](LICENSES/NOTICE). The text ships in the AAR as
  `assets/licenses/fluent-ui-system-icons-LICENSE.txt`; apps must list it in their notices.
- This project's own code: **no licence chosen yet — private, all rights reserved** until the owner
  decides. See [LICENSES/README.md](LICENSES/README.md).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) and, for coding agents, [AGENTS.md](AGENTS.md). Security
reports: [SECURITY.md](SECURITY.md). Changes: [CHANGELOG.md](CHANGELOG.md).
