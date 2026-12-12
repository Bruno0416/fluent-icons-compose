# Testing

| Suite | Command | Needs |
|---|---|---|
| Library JVM unit tests | `./gradlew :fluent-icons:testDebugUnitTest` | JDK, SDK |
| Android lint | `./gradlew :fluent-icons:lintDebug :sample:lintDebug` | JDK, SDK |
| API compatibility | `./gradlew :fluent-icons:apiCheck` | JDK, SDK, python3 |
| Instrumented (compile only in CI/preflight) | `./gradlew :fluent-icons:compileDebugAndroidTestKotlin :fluent-icons:assembleDebugAndroidTest` | JDK, SDK |
| Instrumented (run) | `./gradlew :fluent-icons:connectedDebugAndroidTest` | device/emulator |
| Generator | `python3 -I -m unittest discover -s scripts -p "test_*.py"` | SVG cache |
| Everything CI runs | `scripts/preflight.sh` | all of the above except a device |

## JVM unit tests (`library/src/test`)

`FluentIconsTest`: unique ids/names, ≥150 icons, regular/filled coverage and matching mirror flags,
24dp size and 24 viewport with non-empty paths for every vector, caching (`assertSame`), tintable
fill, directional vs plain glyphs, `pick` and `IconPair`.

`FluentIconsApiTest`: public API presence (`FluentIcons`, `Size`, `RegularIcons`, `FilledIcons`,
`IconPair`, `FluentIconCatalogScreen`); every `Regular`/`Filled` getter (found by reflection) equals
the catalogue and resolves to a non-empty vector; paired names give distinct vectors named
`Fluent.{Regular,Filled}.<Name>`; size scale and 24dp default; `autoMirror` equals the documented
name rule for every icon in both styles; every path is a solid black fill with no stroke and
unspecified vector tint (so `Icon` tint applies); unknown ids/names are absent and naming rules hold.

`unitTests.isReturnDefaultValues = true` lets `ImageVector` build on the JVM without Robolectric.

## Instrumented (`library/src/androidTest`)

`RtlMirroringTest` renders `ArrowLeft` and `Search` in LTR and RTL and compares pixels. It is
compiled by preflight but not run there (no device in CI). It uses the deprecated
`createComposeRule` (v1) API and calls `setContent` twice in one test; review both points the first
time it is run on a device.

## API compatibility

Neither `org.jetbrains.kotlinx.binary-compatibility-validator` 0.18.1 (registers no tasks: it waits
for the `kotlin-android` plugin, which AGP 9 built-in Kotlin does not apply) nor Kotlin 2.4.21's
built-in `abiValidation` (tasks exist, but no Android compilation is wired, so the dump is empty,
even with `binariesSource = MAIN_COMPILATION`) works with AGP 9.4.1 built-in Kotlin. Re-check on
every Kotlin/AGP bump and switch back to the official tooling when it works.

Meanwhile `scripts/api_dump.py` runs `javap -public` over `classes.jar` of the release AAR and
writes `library/api/fluent-icons.api` (`:fluent-icons:apiDump`); `:fluent-icons:apiCheck` (also part
of `check`) fails on any difference and prints a diff. Compiler-generated classes/members are
excluded. Limitation: bytecode has no Kotlin visibility, so `internal` top-level declarations
(`FluentIconEntry`, `FluentIconCatalogKt`, `FluentVectorKt`) appear in the dump; the dump is a
superset of the Kotlin API and internal changes there need a reviewed dump update too.
