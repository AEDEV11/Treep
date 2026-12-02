# Firebase environment configuration

The repository contains no registered Firebase projects or downloadable app configuration. The Android `devDebug` variants and the web development template use the local-only `demo-treep` ID and connect to Emulator Suite endpoints. A `demo-*` ID is required by the client bootstrap code whenever emulators are enabled. Phase 2 rules now allow only narrowly scoped identity/verification reads and uploads; client writes and unimplemented data remain denied by default.

## Android

The dev flavor is ready for emulators and uses `10.0.2.2` for the Android Emulator host. For a physical Android device, set `treepFirebaseEmulatorHost` in your user-level `~/.gradle/gradle.properties` to the development machine's LAN address. Cleartext traffic is enabled only in the `devDebug` manifest so local HTTP emulators work; staging and production variants do not enable it.

Staging variants compile without Firebase values and skip initialization until every value is provided. Add these properties only to a protected user/CI configuration, never to the repository:

```properties
treepFirebaseStagingProjectId=...
treepFirebaseStagingApiKey=...
treepFirebaseStagingApplicationId=...
treepFirebaseStagingStorageBucket=...
```

Production variants currently contain blank Firebase fields because no project has been provisioned; clients show a safe unavailable state and never fall back to emulators. Add config only after the production resource gate through a protected release-build path. The API key and app IDs are client identifiers, not server secrets. Restrict them by Android package, signing certificate, API, and environment. Never store provider credentials, service-account keys, or webhook secrets in Gradle properties or client builds.

## Web

Copy `web.development.env.example` to `.env.development.local` in this directory. Vite loads this shared file for both web workspaces. The values point at local emulators only. Do not put production web configuration in local environment files; pass staging configuration through a protected build environment after the project and web apps are registered. A non-emulator web config also requires a reCAPTCHA v3 App Check site key.

## Cloud resources

`.firebaserc` records proposed aliases only. It does not create projects or register apps. `treep-dev`, `treep-staging`, and `treep-prod` remain subject to global availability, owner/billing approval, and region approval. Use `--project demo-treep` for local Emulator Suite runs. `npm run test:rules` and `npm run test:phase2` use the same ports; run sequentially, or use `npm run test:emulators` for one suite. Callable Functions enforce App Check outside emulators; Android uses Play Integrity and web uses reCAPTCHA v3. Live providers, projects and deployments are not configured or tested.
