# Technology stack

## Required choices

| Area | Baseline |
|---|---|
| Android | Kotlin, native Android, Jetpack Compose, Material 3, Gradle Kotlin DSL, Gradle Version Catalog, coroutines/Flow, Hilt, Navigation Compose, ViewModel, DataStore, WorkManager for deferred non-authoritative jobs, Coil, Google Maps Compose |
| Web | React + TypeScript + Vite, Firebase Web SDK, accessible responsive styling, Firebase Hosting |
| Backend | Firebase/Google Cloud services listed in SOFTWARE_REQUIREMENTS; Cloud Functions second generation in TypeScript |
| Payment | Provisional PayMongo v2 Hosted Checkout behind a provider interface; no live integration before account approval |
| Maps | Google Maps Platform Android SDK, Places, Geocoding, Routes; keys restricted by environment, app/signature, API, and web origin |
| Test/dev | Firebase Emulator Suite; Android unit/ViewModel/Compose tests; Functions, rules, web, integration and end-to-end tests |

## Phase 1 pinned versions

The initial version set is pinned to stable releases checked on 2 December 2026 and recorded in `gradle/libs.versions.toml` and the npm lockfiles.

| Component | Version |
|---|---:|
| Gradle Wrapper | 9.9.3 |
| Android Gradle Plugin | 9.5.3 |
| Kotlin / Compose compiler plugin | 2.4.21 |
| Kotlin Symbol Processing | 2.3.14 |
| Dagger Hilt | 2.60.1 |
| Compose BOM | 2026.09.00 |
| AndroidX Navigation Compose | 2.10.2 |
| Firebase Android BoM | 35.2.0 |
| React / React DOM | 19.3.1 |
| Vite | 8.4.1 |
| TypeScript | 7.0.2 |
| Firebase Web SDK | 12.19.0 |
| Firebase CLI | 15.37.0 |
| Cloud Functions SDK / Admin SDK | 7.4.0 / 14.5.1 |
| Node.js development toolchain | 22 |
| Cloud Functions runtime | Node.js 22 |

Compose and Firebase libraries use their BOMs; individual managed libraries do not get explicit versions. AGP built-in Kotlin is used for Android modules; the Compose compiler plugin is pinned to Kotlin 2.4.21. Firebase Web SDK 12.19.0 keeps the shared web/CLI development toolchain on Node 22; newer Web SDK releases require Node 24. The npm lockfiles pin the resolved dependency graph. Firebase Android main modules are used; KTX artifacts were removed from the Firebase BoM.

## Official release references

- [Android Gradle Plugin and Gradle compatibility](https://developer.android.com/build/releases/about-agp)
- [Kotlin releases](https://kotlinlang.org/docs/releases.html)
- [Kotlin and AGP compatibility](https://developer.android.com/build/kotlin-support)
- [Compose BOM and compiler plugin setup](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler)
- [Firebase Android setup and BoM](https://firebase.google.com/docs/android/setup)
- [Firebase Android SDK release notes](https://firebase.google.com/support/release-notes/android)
- [React versions](https://react.dev/versions)
- [Vite supported releases](https://vite.dev/releases)
- [Firebase Functions runtimes](https://firebase.google.com/docs/functions/manage-functions)

## Dependency policy

Use a root version catalog and dependency locking where supported. Upgrade deliberately, review release notes and security advisories, then run module builds and test suites. Do not use dynamic version ranges, commit credentials, or introduce dependencies without a named need.
