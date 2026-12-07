# Raw order backup — dependency updates

- Date: 2026-12-07
- Source: direct user instruction in the Shary app agent session
- Language note: the user's text is preserved verbatim; surrounding metadata is
  agent-authored English per repository policy.
- Branch: `chore/dependency-updates` (from `frontend-design-proposals-6-7-8`)

## Verbatim order

> see if you can update all the packages in the project

## Context

The request followed a review of Android UI/UX libraries. The intent was to
move the project's dependencies to current stable releases where the toolchain
allows it, not to add new UI libraries.

## Decisions taken

1. Update every library to the latest stable release that works with the
   project's Kotlin/AGP/Hilt constraints.
2. Raise `compileSdk` to 37.1 because current AndroidX, Compose, OkHttp, and
   Firebase artifacts require it.
3. Hold AGP at 9.2.1 and Gradle at 9.4.1: AGP 9.5's new DSL rejects the Kotlin
   Android Gradle plugin unless the project migrates to AGP built-in Kotlin,
   which is a separate build-system migration.
4. Hold Kotlin at 2.4.21: Hilt 2.61's bundled `kotlin-metadata-jvm` reads
   metadata up to 2.4.0; Kotlin 2.5 metadata fails in kapt.
5. Keep kapt and Hilt rather than mixing a KSP migration into a dependency
   update.
6. Keep `targetSdk` at 35; changing runtime behavior is out of scope.
