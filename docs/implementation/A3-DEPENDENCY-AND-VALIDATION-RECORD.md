# A3 dependency and validation record

## Android toolchain envelope
- Android Gradle Plugin: 9.4.0
- Gradle wrapper distribution: 9.6.0
- JDK: 17
- Compile SDK: 37
- Build Tools: 36.0.0
- Min SDK: 31
- Target SDK: 36

## Selected library/plugin candidates
- Kotlin Compose compiler plugin: 2.5.0 (AGP 9 built-in Kotlin integration; no legacy Kotlin Android plugin applied)
- KSP: 2.3.16
- Compose BOM: 2026.09.00
- Room: 2.8.5
- DataStore: deferred until preferences implementation
- Room schema export: app/schemas

These versions are candidates, not a validated compatibility claim. Exact-SHA CI must establish plugin resolution, dependency resolution, compilation, lint and tests. If resolution fails, update this record with official compatibility evidence before changing versions.

## License review boundary
Only AndroidX, Kotlin, KSP, Gradle and JUnit dependencies are currently declared. Record transitive dependency licenses from the resolved Gradle graph before release. No release or distribution is authorized by this record.

## Validation
Run only after queued/running Actions inventory is reviewed. Evidence must include exact checkout SHA, Gradle dependency resolution, unit test XML, lint report, APK checksum, and migration instrumentation result.
