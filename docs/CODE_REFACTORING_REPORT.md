# Code refactoring report

Status: **In progress — audit baseline only**. Phase 3 acceptance remains paused. No client source, Firebase registration, security setting, or backend contract was changed in this batch.

## Checkpoint and preservation

- Starting branch and HEAD: `main` at `68a6ac9` (39 commits ahead of `origin/main`).
- Existing owner changes: modified `android/app-partner/build.gradle.kts` and untracked `scripts/live-development/check-passenger-key.mjs`. Both are outside this batch and must remain untouched.
- The Partner App Check blocker remains: `ensureUserProfile` was rejected before handler execution with Auth VALID and App Check INVALID. Client Play Integrity selection and server enforcement remain unchanged. No live sign-in or Firebase mutation was attempted.

## Baseline architecture

- Android applications: `android/app-passenger` and `android/app-partner`, with `core/common`, `core/designsystem`, `core/firebase`, `core/identity`, and `core/navigation` shared modules.
- Web workspaces: `apps/admin-web`, `apps/public-web`, `packages/branding`, and `packages/firebase-web`. Public does not depend on the Firebase web package.
- Android development flavors retain `.dev` application ID suffixes. Staging and production flavors are unprovisioned. Current Gradle scripts manually parse each app's local `src/dev/google-services.json` and copy Firebase values into BuildConfig. `FirebaseBootstrapper` constructs `FirebaseOptions` manually. Local dev JSON files exist for both applications and are ignored by Git.
- The Admin `App.tsx` combines authentication/session handling, callable invocation, queue and detail loading, document preview, and page orchestration. Passenger and Partner `MainActivity.kt` are large orchestration files. These are candidates for focused, behavior-preserving ownership moves after the configuration batch.

## Measured baseline

- `npm run build:web` with process-local `OPENSSL_CONF=/dev/null`: passed. Admin TypeScript and Vite passed; Vite reported one chunk-size advisory for the 774.94 kB main JS chunk. Public TypeScript, Vite, and production prerender passed; four routes and a 404 page were rendered. Vite also printed a plugin timing diagnostic for Public, not a compile failure.
- Android Studio Gradle runner: `:core:firebase:testDebugUnitTest :core:identity:testDebugUnitTest :android:app-passenger:assembleDevDebug :android:app-partner:assembleDevDebug -PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=false` finished successfully. The runner reported identity tests: 17 passed, 0 skipped, 0 failed. It did not return per-task warning counts or artifact paths.
- Direct shell Gradle attempt failed before build execution because Java was unavailable on PATH; the historical Java path also lacked its `conf/security/java.security` file in this shell. This is a shell environment limitation, not an Android build result.
- No Android lint, test APK compilation, release assembly, web browser tests, or full dead-code audit has been completed in this batch. Warning counts for those gates are not yet measured.

## Next controlled batch

Migrate Android Firebase setup to the Google Services plugin while retaining each registered `.dev` application ID and separate ignored configuration. Preserve the current Play Integrity provider, App Check initialization ordering, default live project `treep-c0e36` for active development APKs, and explicit isolation of unprovisioned staging and production. Verify generated resources and both APKs before removing manual BuildConfig fields or environment selectors. Do not merge the owner's pending Gradle edit into a refactoring commit.
