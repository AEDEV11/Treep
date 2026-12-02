# Firebase environment configuration

The repository contains no registered Firebase projects or downloadable app configuration. The Android `devDebug` variants and the web development template use the local-only `demo-treep` ID and connect to Emulator Suite endpoints. A `demo-*` ID is required by the client bootstrap code whenever emulators are enabled.

## Android

The dev flavor is ready for emulators and uses `10.0.2.2` for the Android Emulator host. For a physical Android device, set `treepFirebaseEmulatorHost` in your user-level `~/.gradle/gradle.properties` to the development machine's LAN address. Cleartext traffic is enabled only in the `devDebug` manifest so local HTTP emulators work; staging and production variants do not enable it.

Staging variants compile without Firebase values and skip initialization until every value is provided. Add these properties only to a protected user/CI configuration, never to the repository:

```properties
treepFirebaseStagingProjectId=...
treepFirebaseStagingApiKey=...
treepFirebaseStagingApplicationId=...
treepFirebaseStagingStorageBucket=...
```

Production variants intentionally contain blank Firebase fields during Phase 1 and always skip Firebase initialization. Add production config only with the production resource gate and a protected release-build path; no local production configuration is accepted. The API key and app IDs are client identifiers, not server secrets. Restrict them by Android package, signing certificate, API, and environment. Never store provider credentials, service-account keys, or webhook secrets in Gradle properties or client builds.

## Web

Copy `web.development.env.example` to `.env.development.local` in this directory. Vite loads this shared file for both web workspaces. The values point at local emulators only. Do not put production web configuration in local environment files; pass staging configuration through a protected build environment after the project and web apps are registered.

## Cloud resources

`.firebaserc` records proposed aliases only. It does not create projects or register apps. `treep-dev`, `treep-staging`, and `treep-prod` remain subject to global availability, owner/billing approval, and region approval. Use `--project demo-treep` for local Emulator Suite runs. Firestore and Storage rules default to deny all access until a later phase adds reviewed rules and matching tests.
