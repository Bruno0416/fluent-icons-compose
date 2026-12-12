# Testing

- Every behaviour change has a JVM unit test in `library/src/test` (Kotlin) or
  `scripts/test_*.py` (generator). Details and the inventory: [docs/testing.md](../../docs/testing.md).
- Tests are deterministic and offline; the generator determinism tests use the `scripts/build/`
  cache populated by `python3 -I scripts/generate.py --check`. They fail, never skip, without it.
- Never delete, `@Ignore` or loosen a test to get green; fix the cause or report it as FAIL.
- `RtlMirroringTest` (instrumented) must keep compiling (`:fluent-icons:compileDebugAndroidTestKotlin`,
  `assembleDebugAndroidTest`). Running it needs a device; report it as NOT APPLICABLE when none is used.
- Public API changes: `./gradlew :fluent-icons:apiCheck` must fail first, then a reviewed `apiDump`.
