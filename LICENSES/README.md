# Licences

This repository contains material under two licences. The root [NOTICE](../NOTICE) is the summary
that travels with redistributions.

| What | Files | Licence | Text |
|---|---|---|---|
| Library implementation | Hand-written Kotlin in `library/src` (`FluentIcons.kt`, `IconPair.kt`, `FluentVector.kt`, `FluentIconCatalogScreen.kt`, tests) | Apache-2.0 | [LICENSE](../LICENSE) |
| Sample app, build scripts, docs | `sample/`, `*.gradle.kts`, `docs/`, Markdown files | Apache-2.0 | [LICENSE](../LICENSE) |
| Generator and scripts | `scripts/*.py`, `scripts/*.sh` | Apache-2.0 | [LICENSE](../LICENSE) |
| Generated icon catalogue | `RegularIcons.kt`, `FilledIcons.kt`, `FluentIconCatalog.kt` (icon path data and names) | MIT, (c) Microsoft Corporation | [FluentUISystemIcons-MIT.txt](FluentUISystemIcons-MIT.txt) |
| Third-party: Fluent UI System Icons | Upstream SVGs (downloaded at generation time into the gitignored `scripts/build/`, never committed); icon names in `scripts/icons.txt` | MIT, (c) Microsoft Corporation | [FluentUISystemIcons-MIT.txt](FluentUISystemIcons-MIT.txt), [NOTICE](NOTICE) |
| Third-party: Gradle Wrapper | `gradlew`, `gradle/wrapper/gradle-wrapper.jar` | Apache-2.0, Gradle authors | [LICENSE](../LICENSE) |

## SPDX identifiers

- Hand-written Kotlin sources, Gradle Kotlin DSL scripts, Python and shell scripts start with
  `SPDX-License-Identifier: Apache-2.0`.
- The three generated files start with `SPDX-License-Identifier: MIT`, emitted by
  `scripts/generate.py`. Their path data is Microsoft's material and is **not** relicensed under
  Apache-2.0. The generator itself is Apache-2.0; its output stays MIT.

## Upstream licence

[FluentUISystemIcons-MIT.txt](FluentUISystemIcons-MIT.txt) is byte-identical to the `LICENSE` file
of [microsoft/fluentui-system-icons](https://github.com/microsoft/fluentui-system-icons) at the
pinned revision `e4d15eae757a9b04c9b22186c0b1806f7a7134cc`, and to the copy packaged in the AAR at
`library/src/main/assets/licenses/fluent-ui-system-icons-LICENSE.txt`.

## Obligations for apps that ship the library

The Fluent licence text is packaged in the AAR as
`assets/licenses/fluent-ui-system-icons-LICENSE.txt` and therefore reaches the app's assets. An app
must still list it on its open-source notices screen: MIT requires the copyright and permission
notice to be reproduced. Redistributing this project itself (source or binary) also requires
keeping [LICENSE](../LICENSE) and [NOTICE](../NOTICE) (Apache-2.0, section 4).

## Dependencies

The library's runtime classpath (`releaseRuntimeClasspath` in `library/gradle.lockfile`) contains
only AndroidX/Jetpack Compose, Kotlin and kotlinx, JetBrains annotations, JSpecify and Guava's
`listenablefuture`, all under Apache-2.0. They are declared as dependencies, not bundled into the
AAR. Test and build tooling (JUnit, Hamcrest, AGP and its tools) is not redistributed.
