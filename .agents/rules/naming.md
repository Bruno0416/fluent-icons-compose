# Naming

- Package `io.github.bruno0416.fluent.icons`, Gradle path `:fluent-icons`, group
  `io.github.bruno0416`: fixed. Consumers rely on them for `includeBuild` substitution and imports.
- Icon names are derived, never chosen: upstream folder `Arrow Left` → manifest id `arrow_left`
  (lower snake case) → Kotlin `ArrowLeft` (PascalCase; a leading digit gets an `Icon` prefix).
  Never add aliases or hand-named icons.
- Generated files keep their names (`RegularIcons.kt`, `FilledIcons.kt`, `FluentIconCatalog.kt`) and
  the "do not edit" header.
- No product or app names in identifiers, packages, files or docs: the library is app-agnostic.
- Branches: `feat/…`, `fix/…`, `docs/…`, `chore/…`, `ci/…`. Commits: Conventional Commits.
