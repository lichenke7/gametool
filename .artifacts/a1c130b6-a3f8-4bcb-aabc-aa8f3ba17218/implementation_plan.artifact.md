# Fix Kotlin Metadata Version Mismatch in Room Compiler

The build failure `Provided Metadata instance has version 2.1.0, while maximum supported version is 2.0.0` is caused by a version mismatch between the Kotlin compiler (producing metadata version 2.1.0) and the Room compiler 2.6.1 (which only supports up to metadata version 2.0.0).

## Proposed Changes

We will update Room and Hilt to more recent versions that are compatible with the Kotlin version being used in the project. We will also update the Kotlin version to `2.1.0` to be consistent with the metadata version being produced.

### Dependencies

#### [MODIFY] [libs.versions.toml](file:///Users/lichenke/Documents/projects/lck/gametool/gradle/libs.versions.toml)
- Update `kotlin` to `2.1.0`.
- Add `room` and `hilt` versions.

#### [MODIFY] [build.gradle.kts (root)](file:///Users/lichenke/Documents/projects/lck/gametool/build.gradle.kts)
- Update Hilt plugin to use the version from `libs`.

#### [MODIFY] [app/build.gradle.kts](file:///Users/lichenke/Documents/projects/lck/gametool/app/build.gradle.kts)
- Update `roomVersion` to `2.7.0-alpha11` (or latest available).
- Update Hilt dependencies.

## Verification Plan

### Automated Tests
- Run `./gradlew :app:kaptDebugKotlin` to verify that the Room compiler now supports the Kotlin metadata version.
- Run a full build: `./gradlew assembleDebug`.
