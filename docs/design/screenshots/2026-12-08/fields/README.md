# Fields variant screenshots (JVM harness)

Generated on 2026-12-08 by `FieldsVariantScreenshotTest` using Robolectric +
Compose UI test. Each folder contains seven states for one variant:
`populated`, `empty`, `loading`, `searching`, `filtered`, `one-selected`,
`two-fields-nudge`.

| Variant | Folder |
|---|---|
| Baseline | `baseline/` |
| Ledger | `ledger/` |
| Canvas | `canvas/` |
| Console | `console/` |

## Caveats

- These are JVM renders, not device captures. Outfit/Gupter/JetBrains Mono come
  from Google Fonts and fall back to the platform sans-serif under Robolectric,
  so widths and line breaks differ from a device.
- Status/navigation insets resolve to zero and Skia-on-JVM antialiasing differs
  slightly.
- Use these images for layout/colour comparison; regenerate on a device for
  final visual sign-off.

## Regenerate

```powershell
.\gradlew.bat :app:testDebugUnitTest --tests "com.shary.app.ui.screens.field.variants.FieldsVariantScreenshotTest" --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process
```

Output: `app/build/reports/screenshots/fields/<variant>/<state>.png`.

See [`docs/testing/ui-variant-screenshots.md`](../../../testing/ui-variant-screenshots.md)
for the fixture matrix, semantics coverage, and selector gaps.
