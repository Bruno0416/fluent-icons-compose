# fluent-icons-compose

Microsoft [Fluent UI System Icons](https://github.com/microsoft/fluentui-system-icons) as typed
Jetpack Compose `ImageVector`s for Android. The library bundles 292 curated glyphs, each in a
**Regular** (outline) and a **Filled** style, generated from the official 24dp SVGs at a pinned
upstream commit.

This is an independent project. It is not affiliated with or endorsed by Microsoft.

## Features

- Typed access: `FluentIcons.Regular.ArrowLeft`, `FluentIcons.Filled.Heart`. A misspelt name is a
  compile error; there is no string lookup.
- Lazy and cached: each vector is built on first access and reused afterwards.
- No resources, fonts or reflection. The only runtime dependencies are Compose UI and Foundation.
- Tintable: every path uses a solid fill, so `Icon` applies `LocalContentColor` or its `tint`.
- RTL aware: directional glyphs (arrows, chevrons, back/forward, undo/redo, send, …) set
  `autoMirror = true` and flip in right-to-left layouts.
- `IconPair` and `FluentIcons.pick` for controls that switch between Regular and Filled.
- `FluentIconCatalogScreen`, a developer grid of every bundled icon in both styles.
- Reproducible generation: a Python (stdlib only) generator with a drift check, and an API dump
  checked on every build.

## Platform and requirements

| | |
|---|---|
| Platform | Android only (`com.android.library`). There is no Kotlin Multiplatform, desktop or iOS target. |
| Coordinates | `io.github.bruno0416:fluent-icons`, version `0.1.0` |
| Package | `io.github.bruno0416.fluent.icons` |
| minSdk / compileSdk | 23 / 37 |
| Built with | Android Gradle Plugin 9.4.1, Kotlin 2.4.21 (built into AGP), Compose UI 1.12.1, Gradle 9.6.1 (wrapper), JDK 21 |
| Consumer needs | Compose enabled in the consuming module, the same AGP version as this build |

The library depends on `androidx.compose.ui:ui`, `ui-graphics`, `ui-tooling-preview` and
`androidx.compose.foundation:foundation`. It does not depend on Material 3; use
`androidx.compose.material3.Icon` (or `Image`) from your own dependencies.

## Installation

The library is **not published to Maven Central, JitPack or any other repository**. Use it from
source as a Gradle composite build, pinned to a reviewed commit or tag.

1. Check out the repository at a fixed revision inside your project, for example with a plain
   clone (a git submodule works the same way):

   ```sh
   git clone https://github.com/Bruno0416/fluent-icons-compose.git third_party/fluent-icons-compose
   git -C third_party/fluent-icons-compose checkout --detach <commit-sha>
   ```

2. Include the build in your `settings.gradle.kts`:

   ```kotlin
   includeBuild("third_party/fluent-icons-compose")
   ```

3. Depend on the library in your module's `build.gradle.kts`:

   ```kotlin
   dependencies {
       implementation("io.github.bruno0416:fluent-icons:0.1.0")
   }
   ```

Gradle substitutes that coordinate with the included project `:fluent-icons`, whose `group` is
`io.github.bruno0416` and whose project name is `fluent-icons`. With an included build the version
string is not used for resolution. Only `:fluent-icons` is substituted; the `:sample` app is never
pulled into your build.

Notes:

- A composite build shares the Android Gradle Plugin across builds. Keep AGP (and therefore the
  built-in Kotlin) at the version in [gradle/libs.versions.toml](gradle/libs.versions.toml), or
  update both builds together.
- The included build uses its own settings, version catalog and dependency lockfiles.
- Pin a full commit SHA and review the diff before moving the pin.

## Usage

```kotlin
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
                imageVector = FluentIcons.pick(
                    selected = favourite,
                    regular = FluentIcons.Regular.Heart,
                    filled = FluentIcons.Filled.Heart,
                ),
                contentDescription = stringResource(
                    if (favourite) R.string.unfavourite else R.string.favourite,
                ),
            )
        }
    }
}

// A pair declared once and resolved by state. Declaring it builds no vector.
val Favourite = IconPair({ FluentIcons.Regular.Heart }, { FluentIcons.Filled.Heart })

@Composable
fun FavouriteIcon(selected: Boolean) {
    Icon(Favourite.resolve(selected), contentDescription = null)
}

// The same glyph for both states (for example a glyph without a filled variant).
val Settings = IconPair.same { FluentIcons.Regular.Settings }
```

Sizing and tinting:

```kotlin
Icon(
    imageVector = FluentIcons.Filled.Star,
    contentDescription = null,
    modifier = Modifier.size(FluentIcons.Size.Large), // 32.dp
    tint = MaterialTheme.colorScheme.primary,
)

Image(
    imageVector = FluentIcons.Regular.Search,
    contentDescription = null,
    colorFilter = ColorFilter.tint(Color.Gray),
)
```

### API

| Symbol | Purpose |
|---|---|
| `FluentIcons.Regular.<Name>` / `FluentIcons.Filled.<Name>` | The icons (`RegularIcons`, `FilledIcons` objects), each an `ImageVector`. |
| `FluentIcons.pick(selected, regular, filled)` | `filled` when `selected`, else `regular`. No animation. |
| `IconPair(regular, filled)`, `.regular`, `.filled`, `.resolve(selected)`, `IconPair.same(icon)` | Lazy Regular/Filled pair for selectable controls. |
| `FluentIcons.Size.{Small, Medium, Default, Large, ExtraLarge}` | 16 / 20 / 24 / 32 / 48 dp. |
| `@Composable FluentIconCatalogScreen(modifier)` | Developer catalogue grid (all icons, both styles, RTL markers). |

Full reference and stability rules: [docs/api.md](docs/api.md). The authoritative JVM view of the
public API is [library/api/fluent-icons.api](library/api/fluent-icons.api).

## Catalogue

- The bundled icons are listed, grouped by purpose, in [scripts/icons.txt](scripts/icons.txt).
  Every entry currently has both a Regular and a Filled variant (292 each).
- Names are derived, never chosen: the upstream folder `Arrow Left` becomes the manifest id
  `arrow_left` and the Kotlin name `ArrowLeft`. Ids starting with a digit get an `Icon` prefix.
- Every vector is 24×24dp on a 24×24 viewport, named `Fluent.Regular.<Name>` or
  `Fluent.Filled.<Name>`. Resize with `Modifier.size(...)`; the vector scales without loss.
- Mirroring rule: left/right, back/forward, previous/next, undo/redo, reply, send, sign in/out,
  open, text indent/wrap and turn/curve arrows mirror; alignment, compass and sort glyphs never do
  ([docs/generation.md](docs/generation.md#rtl-mirroring)).
- Browse them with the sample app or `FluentIconCatalogScreen`.
- Accessibility: icons carry no built-in description. Pass a localized `contentDescription` for
  actionable icons and `null` for decorative ones next to a text label.

## Size considerations

- `RegularIcons` and `FilledIcons` hold one cached property and one private builder function per
  icon. Path data is stored as strings and parsed only when an icon is first read.
- With R8 enabled in the consuming app's release build, unreferenced icon properties and builders
  are removed, so the app keeps only the icons it uses. The library needs no keep rules
  (`consumer-rules.pro` is empty).
- Builds without R8 (typically debug) contain the code and path strings of all 584 vectors. The
  release AAR is about 370 KB.
- `FluentIconCatalogScreen` and the internal catalogue reference every icon. Calling the screen
  from release code keeps all icons; use it only in debug or preview code.

## Sample app

[`sample/`](sample/) (`io.github.bruno0416.fluent.icons.sample`, minSdk 24 because of Material 3
1.5) shows the API in use, an RTL switch and the full catalogue:

```sh
./gradlew :sample:assembleDebug
./gradlew :sample:installDebug   # with a device or emulator attached
```

## Generating the icon sources

`RegularIcons.kt`, `FilledIcons.kt` and `FluentIconCatalog.kt` are generated by
[scripts/generate.py](scripts/generate.py) (Python 3.11+, stdlib only) from
[scripts/icons.txt](scripts/icons.txt). Do not edit them by hand.

```sh
python3 -I scripts/generate.py            # download pinned SVGs (cached in scripts/build/) and regenerate
python3 -I scripts/generate.py --check    # fail if the committed sources drift
python3 -I scripts/generate.py --offline  # use the cache only
```

The generator downloads SVGs from one pinned commit of `microsoft/fluentui-system-icons`, accepts
only `<path>` elements on a 24×24 viewBox and validates path data against a strict character
whitelist. Adding an icon, bumping the upstream revision and the safety checks are described in
[docs/generation.md](docs/generation.md).

## Development

Requirements: JDK 21, an Android SDK with platform 37 (`ANDROID_HOME` or a `local.properties` with
`sdk.dir=...`, which is gitignored), Python 3.11+. PyYAML (see
[scripts/requirements-ci.txt](scripts/requirements-ci.txt)) and `actionlint` are used by the
workflow checks; `actionlint` is optional.

```sh
./gradlew :fluent-icons:testDebugUnitTest      # JVM unit tests
./gradlew :fluent-icons:lintDebug              # Android lint
./gradlew :fluent-icons:assembleRelease        # release AAR
./gradlew :fluent-icons:apiCheck               # public API against library/api/fluent-icons.api
./gradlew resolveAndLockAll                    # verify the dependency lockfiles
scripts/preflight.sh                           # all of the above plus generator, docs and workflow checks
```

The GitHub Actions workflows run only when the repository variable `CI_ENABLED` is `true`; the local
`scripts/preflight.sh` runs the same checks. More detail:
[architecture](docs/architecture.md), [testing](docs/testing.md), [CI/CD](docs/ci-cd.md),
[release](docs/release.md).

## License

- The project's own code (library implementation, sample app, build scripts, generator and
  scripts, documentation) is licensed under the [Apache License 2.0](LICENSE). See
  [NOTICE](NOTICE).
- The icon path data in the generated files (`RegularIcons.kt`, `FilledIcons.kt`,
  `FluentIconCatalog.kt`) is derived from the
  [Fluent UI System Icons](https://github.com/microsoft/fluentui-system-icons),
  Copyright (c) 2020 Microsoft Corporation, and stays under the
  [MIT License](LICENSES/FluentUISystemIcons-MIT.txt).
- The MIT text ships in the AAR as `assets/licenses/fluent-ui-system-icons-LICENSE.txt`. Apps that
  use the library must reproduce it in their open-source notices.

Details per file: [LICENSES/README.md](LICENSES/README.md).

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) and, for coding agents, [AGENTS.md](AGENTS.md). Security
reports: [SECURITY.md](SECURITY.md). Changes: [CHANGELOG.md](CHANGELOG.md).
