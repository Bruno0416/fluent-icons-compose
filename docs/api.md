# API reference

Package `io.github.bruno0416.fluent.icons`. Explicit API mode is on: everything not listed here is
`internal` or `private`. The authoritative JVM view is `library/api/fluent-icons.api`.

## `object FluentIcons`

| Member | Type | Notes |
|---|---|---|
| `Regular` | `RegularIcons` | Outline style. |
| `Filled` | `FilledIcons` | Solid style, for selected/active states. |
| `pick(selected: Boolean, regular: ImageVector, filled: ImageVector)` | `ImageVector` | `filled` if `selected`, else `regular`. |
| `Size.Small / Medium / Default / Large / ExtraLarge` | `Dp` | 16 / 20 / 24 / 32 / 48 dp, for `Modifier.size`. |

## `object RegularIcons`, `object FilledIcons` (generated)

One `public val <Name>: ImageVector` per manifest entry, e.g. `FluentIcons.Regular.ArrowLeft`,
`FluentIcons.Filled.Heart`. Every vector:

- is named `Fluent.Regular.<Name>` / `Fluent.Filled.<Name>`;
- has `defaultWidth = defaultHeight = 24.dp`, a 24×24 viewport, `tintColor = Color.Unspecified`;
- uses only filled paths with `SolidColor(Color.Black)` (so `Icon` tints it completely);
- sets `autoMirror = true` only for directional glyphs ([generation.md](generation.md#rtl-mirroring));
- is built on first access and then the same instance is returned.

Unknown names do not exist: there is no string lookup in the public API, so a typo is a compile
error. (The internal catalogue used by the catalogue screen returns no entry for unknown ids.)

## `class IconPair(regular: () -> ImageVector, filled: () -> ImageVector)`

`@Immutable`. `regular`, `filled` (evaluated on read; icon getters cache, so reads are cheap),
`resolve(selected)`, and `IconPair.same(icon)` for glyphs without a filled variant. Declaring a pair
builds no vector.

## `@Composable fun FluentIconCatalogScreen(modifier: Modifier = Modifier)`

Lazy grid of every bundled icon, regular next to filled, with its name; mirrored glyphs are marked
`↔`. Meant for debug screens and previews; R8 strips it when unused.

## Stability

Pre-1.0 (SemVer): additions are minor; removing or renaming an icon or member is breaking and is
called out in the CHANGELOG. Upstream renames are never followed silently: the manifest id is the
contract. `apiCheck` makes every surface change visible in review.
