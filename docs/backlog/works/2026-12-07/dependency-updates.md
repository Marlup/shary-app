# Dependency updates to the latest compatible stable stack

## Scope

Update the project's Gradle dependencies and build configuration to current
stable releases while keeping the existing architecture, kapt/Hilt setup, and
runtime behavior. No new UI libraries were added.

## Change list

1. Raised `compileSdk` to 37 with `compileSdkMinor = 1` (Android 37.1) to satisfy
   current AndroidX, Compose, OkHttp, and Firebase AAR metadata.
2. Updated AndroidX: core 1.19.1, appcompat 1.8.0, lifecycle 2.11.1, work 2.12.0,
   activity-compose 1.13.0, fragment 1.9.1, datastore 1.3.0, biometric 1.4.0,
   room 2.8.5.
3. Updated Compose: BOM 2026.12.00, UI/foundation 1.13.1, Material 3 1.5.0,
   Navigation Compose 2.10.2, Hilt navigation 1.4.0.
4. Updated Kotlin toolchain: Kotlin 2.4.21, serialization 1.12.0. Kept AGP 9.2.1
   and Gradle 9.4.1.
5. Updated Firebase BOM 35.2.0 and removed the explicit analytics/messaging
   version pins and the duplicate `-ktx` dependencies; all Firebase artifacts
   now resolve through the BOM.
6. Updated Hilt 2.61, google-services 4.6.0, OkHttp 5.5.1, Ktor 3.6.2,
   protobuf 4.36.2 with plugin 0.10.1, BouncyCastle 1.87, coroutines 1.11.0,
   MockK 1.14.13, UiAutomator 2.4.1, and Material (View) 1.14.0.
7. Replaced the deprecated `kotlinOptions { jvmTarget }` block with the
   `kotlin { compilerOptions }` DSL.
8. Migrated `ContactTagPicker` from the removed Material 3
   `ExposedDropdownMenu` to `DropdownMenu`.

## Plan source

[[docs/backlog/orders_draft/2026-12-07/raw-order-update-packages.md]]

## Viability and complexity

| Area | Viability | Complexity | Notes |
|---|---|---|---|
| AndroidX and Compose update | High | Medium | Required compileSdk 37.1. |
| Firebase BOM consolidation | High | Low | Removes duplicate/ktx artifacts. |
| Kotlin 2.4 update | High | Medium | Hilt metadata ceiling at 2.4. |
| AGP/Gradle update | Blocked | High | AGP 9.5 new DSL requires built-in Kotlin migration. |
| Hilt/kapt | High | Low | Hilt 2.61 works with Kotlin 2.4. |

## Design decisions

1. **Compatibility over absolute latest.** AGP 9.5.3 and Kotlin 2.5.0 were tested
   and rejected for this patch:
   - AGP 9.5 new DSL fails with `org.jetbrains.kotlin.android`; migrating to
     built-in Kotlin plus KSP/Compose changes is a separate task.
   - Hilt 2.61 cannot read Kotlin 2.5 metadata (its bundled reader supports up
     to 2.4.0), failing kapt.
2. **compileSdk 37.1 is mandatory** for Compose UI 1.13.1 and several other AARs.
   Platform 37.1 and build-tools 37.0.0 were installed locally.
3. **Firebase BOM only.** Removed explicit `firebase-analytics:23.0.0` and
   `firebase-messaging:25.0.1` pins and the unused `-ktx` aliases to prevent
   version drift.
4. **`targetSdk` stays 35.** Raising it would change runtime behavior and needs
   its own validation.
5. **No new libraries.** The update does not add Material 3 Adaptive, Coil,
   Haze, Lottie, Vico, or Reorderable.

## Implementation

- `gradle/libs.versions.toml` — version updates and Firebase alias cleanup.
- `app/build.gradle.kts` — compileSdk 37.1, compilerOptions DSL, Firebase
  dependency cleanup.
- `app/src/main/java/com/shary/app/ui/screens/user/components/ContactTagPicker.kt`
  — `DropdownMenu` migration.
- `gradle.properties` — unchanged after investigation (legacy DSL remains
  enabled).
- Local SDK: `platforms;android-37.1`, `build-tools;37.0.0`.

## Validation

- `./gradlew :app:assembleDebug` — **BUILD SUCCESSFUL** (2m 04s, Kotlin 2.4.21,
  kapt/Hilt passed).
- `./gradlew :app:testDebugUnitTest` — **BUILD SUCCESSFUL** (55s).
- Both commands run with `--no-daemon -Pkotlin.compiler.execution.strategy=in-process`.
- No instrumentation or emulator run was performed as part of this update.

## Result summary

The project now runs on the latest stable dependency set that is compatible with
its current build architecture: Compose BOM 2026.12, Material 3 1.5, Firebase
35.2, Kotlin 2.4.21, compileSdk 37.1. Debug build and JVM tests pass.

Residual work:

- Migrate to AGP 9.5 + built-in Kotlin (and likely KSP) before AGP 10.
- Consider `targetSdk` 36/37 with a dedicated behavior-validation pass.
- Migrate remaining Material 3 deprecated APIs (`rememberModalBottomSheetState`,
  `VisualTransformation`, value-based `Slider`) when the UI redesign lands.
- Verify the ContactTagPicker dropdown width on a device; the replacement menu
  compiles and preserves actions but may not span the text field identically.
