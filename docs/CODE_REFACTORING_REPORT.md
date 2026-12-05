# Code refactoring report

Status: **Refactoring implementation COMPLETE; engineering validation PARTIAL; live operational acceptance NOT COMPLETE.** Batches 1–8 are implemented, including the verified dead-code cleanup below. The separate Partner App Check rejection still blocks Phase 3. No Firebase registration, provider setting, enforcement setting, or backend contract changed.

## Checkpoint and preservation

- Refactoring baseline: branch `main`, HEAD `45f4548` (`refactor(android): simplify Firebase configuration with Google Services`). Incoming closeout checkpoint: `8752a7951ca60b66b5a30543417df22097a04f1c`. Local code commits for this closeout: `e654391` (remove unused App Check implementation) and `06519a8` (declare disabled backup data rules); documentation reconciliation is committed separately.
- Preserved owner changes: target-SDK suppression comments in `android/app-passenger/build.gradle.kts` and `android/app-partner/build.gradle.kts`, separate edits in `core/identity/.../IdentityScreens.kt` and `PartnerOnboardingScreen.kt`, and untracked `scripts/live-development/check-passenger-key.mjs`. They remain unstaged and excluded from the refactoring commit.
- The separate identity UI edits remain untouched and uncommitted; the Batch 8 audit did not incorporate them.
- The Partner App Check blocker remains: `ensureUserProfile` was rejected before handler execution with Auth VALID and App Check INVALID. Client Play Integrity selection and server enforcement remain unchanged. No live sign-in or Firebase mutation was attempted.

## Baseline architecture

- Android applications: `android/app-passenger` and `android/app-partner`, with `core/common`, `core/designsystem`, `core/firebase`, `core/identity`, and `core/navigation` shared modules.
- Web workspaces: `apps/admin-web`, `apps/public-web`, `packages/branding`, and `packages/firebase-web`. Public does not depend on the Firebase web package.
- Android development flavors retain `.dev` application ID suffixes. Google Services 4.6.0 generates Firebase resources from each app's ignored `src/dev/google-services.json`; staging and production remain unconfigured. The Firebase bootstrapper installs Play Integrity App Check on the generated default app. See `FIREBASE_SETUP.md` for the verified Batch 2 migration.
- Admin `App.tsx` now composes focused session, authorization, repository, dashboard, queue, review, and operations modules. Firebase callable and private Storage access stay in the repository adapter. Passenger and Partner hosting, navigation, and workspace responsibilities have also been separated. Public `App.tsx` now composes route metadata, a shared page shell, and page modules; home sections and shared chrome have focused owners.

## Historical measured baseline

The following evidence predates Batch 2 and is retained for comparison; current gate results appear under each completed batch.

- `npm run build:web` with process-local `OPENSSL_CONF=/dev/null`: passed. Admin TypeScript and Vite passed; Vite reported one chunk-size advisory for the 774.94 kB main JS chunk. Public TypeScript, Vite, and production prerender passed; four routes and a 404 page were rendered. Vite also printed a plugin timing diagnostic for Public, not a compile failure.
- Android Studio Gradle runner: `:core:firebase:testDebugUnitTest :core:identity:testDebugUnitTest :android:app-passenger:assembleDevDebug :android:app-partner:assembleDevDebug -PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=false` finished successfully. The runner reported identity tests: 17 passed, 0 skipped, 0 failed. It did not return per-task warning counts or artifact paths.
- Direct shell Gradle attempt failed before build execution because Java was unavailable on PATH; the historical Java path also lacked its `conf/security/java.security` file in this shell. This is a shell environment limitation, not an Android build result.
- No Android lint, test APK compilation, release assembly, web browser tests, or full dead-code audit has been completed in this batch. Warning counts for those gates are not yet measured.

## Batch 2 — implementation verified and accepted (historical implementation record)

The working tree now applies Google Services plugin 4.6.0 to both apps through the version catalog. The `.dev` application ID suffixes remain unchanged, and each dev build requires its own local `src/dev/google-services.json`. Staging and production retain their existing application IDs and intentionally have no JSON; the plugin ignores missing JSON for those variants, while `FirebaseEnvironment` keeps them unconfigured. Manual Gradle JSON parsing and Firebase BuildConfig connection fields were removed. Hilt reads options from the default Firebase app; the bootstrapper installs Play Integrity App Check before protected service use. Both sign-in and reauthentication now read the generated OAuth resource. The Functions provider remains pinned to `asia-southeast1` in `core/identity`.

This historical Batch 2 checkpoint records an Android Studio build for `processDevDebugGoogleServices` and both `assembleDevDebug` tasks, followed by Firebase (4), identity (17), and design-system (3) JVM tests, both dev Android test Kotlin compilations and both dev lint tasks. Partner lint initially found two untranslated app-name errors; the brand/build labels were made nontranslatable. At that checkpoint, Passenger's lint report had 0 errors and 4 warnings, while the updated Partner warning count had not yet been inspected. APK metadata, signatures, generated resources, and app registrations were still pending at that point. A later reference audit confirmed no call sites for the obsolete debug/release App Check factory and no dependency consumer outside its declaration, but source/dependency deletion was still pending in that intermediate record. The final closeout below completes that cleanup and records the fresh lint and APK evidence. No live sign-in, emulator acceptance or deployment occurred.

The Partner Gradle file still contains the owner's pre-existing `//noinspection OldTargetApi` comment. The owner's untracked diagnostic script remains untouched. Do not stage the owner comment in a refactoring commit.

### Validation provenance (completed or deferred)

From Android Studio's Gradle runner at the current uncommitted working tree, run `:android:app-passenger:processDevDebugGoogleServices :android:app-partner:processDevDebugGoogleServices :android:app-passenger:assembleDevDebug :android:app-partner:assembleDevDebug :android:app-passenger:assembleProdDebug :android:app-partner:assembleProdDebug :core:firebase:testDebugUnitTest :core:identity:testDebugUnitTest`. Confirm generated dev resources contain the intended app registrations and project `treep-c0e36` without printing API keys or OAuth values, and confirm prod variants have no default Firebase app. Then compile both app Android test APKs and run lint. The assembly, resource, JVM test, Android test-source compilation, and lint gates listed above passed in Android Studio before APK inspection. Physical installation remains deferred. Production variant behavior was reviewed statically; no production APK installation was attempted.

### Artifact inspection on 2026-12-05

Android Studio's VFS did not expose the ignored generated values XML, and the expected generated resource path was absent. The freshly assembled dev APKs were inspected with Android SDK build-tools 36.0.0 AAPT2. Each packaged resource was compared privately in memory with the package-specific client in its existing local `src/dev/google-services.json`; only comparison results were emitted. For both Passenger and Partner, `google_app_id`, `project_id`, `google_api_key`, `google_storage_bucket`, `gcm_defaultSenderId`, and `default_web_client_id` are **MATCH**. Both app IDs match their expected distinct registrations in project `treep-c0e36`; neither app has the other's registration.

- Passenger: `android/app-passenger/build/outputs/apk/dev/debug/app-passenger-dev-debug.apk`; package `com.aedev.treep.dev`; version code 1; version name 0.1.0; APK SHA-256 `8a5a9f479f19ec3832d2089ba105305686c6f64fc9f3d684ed3875919f22a470`.
- Partner: `android/app-partner/build/outputs/apk/dev/debug/app-partner-dev-debug.apk`; package `com.aedev.treep.partner.dev`; version code 1; version name 0.1.0; APK SHA-256 `52cec9c5369932545057b5128a02870313af9f986a2188e63b3f3fdbbf00dfea`.

These APKs came from the previously successful Android Studio `assembleDevDebug` tasks; no rebuild followed the source inspection. The APK hashes above are artifact hashes, not signing certificate fingerprints. A complete JetBrains Runtime 21 at `~/.gradle/jdks/jetbrains_s_r_o_-21-amd64-linux.2` ran Android SDK build-tools 36.0.0 `apksigner verify --verbose --print-certs` successfully on both exact APK files. Each cryptographic verification exited 0 with one signer; v1=false, v2=true, v3=false, v4=false. Both certificates have SHA-1 `585b6483fcedceacb41512a16ac6ae88fd4da62e` and SHA-256 `82e2689d84d62bbbaa2176ecd1573e2b9c3cabbf29e295631490f3b58022c899`. Recomputed APK hashes during signing verification exactly matched the resource-checked artifact hashes above.

[The historical handover](AGENT_HANDOVER.md) records those same fingerprints for both earlier dev APKs. The retained Passenger staging APK independently matches the historical handover's artifact SHA-256 `73c796b30ee228375faafefed31745dff6e5fc4c72a43b89546f3327aa791ed3`; the earlier Partner dev APK has not been located for independent signing inspection. Therefore the Partner compatibility result is a **documented fingerprint match**, not independent previous-APK verification or proof of installation success. The owner explicitly accepted the documented historical signing certificate match as sufficient for the Batch 2 refactoring checkpoint. Independent previous-APK or installed-app signer inspection was not performed. Actual APK update compatibility is **NOT TESTED** and physical-device installation verification is deferred to the separately authorized live acceptance stage. No connected test, installation, sign-in, or live mutation was run.

## Batch 3 — shared Android architecture

The identity domain now owns the `IdentityAuthRepository`, `IdentityProfileRepository`, and `GoogleIdentityProvider` ports. `IdentityUseCases` depends on those ports rather than concrete authentication helpers or a data-package repository contract. `IdentitySessionManager` receives configured-service state and an `IdentityErrorClassifier` through Hilt instead of importing Firebase environment and Firebase-specific error mapping. Firebase auth, callable, Firestore, Storage and Credential Manager implementations remain in infrastructure/auth/data; `FirebaseAuth` is injected into the profile adapter instead of looked up globally. Domain identity timestamps are epoch-millisecond values; Firestore `Timestamp` conversion stays in the data adapter. Existing auth-package type aliases retain source compatibility.

The shared `core/common`, `core/firebase`, `core/designsystem`, and `core/navigation` modules were reviewed; no speculative changes were needed in those boundaries for this batch. No callable names, payloads, server contracts, App Check configuration, authentication behavior, or business rules changed. English and Filipino Compose strings now use configuration-aware resources and plural resources for resend timing and uploaded-document counts.

Validation: `:core:identity:testDebugUnitTest` passed (17 passed, 0 skipped, 0 failed); `:core:identity:compileDebugAndroidTestKotlin` passed; `:core:identity:lintDebug` passed with 0 errors and 0 warnings after correcting 8 resource-configuration errors and 2 plural warnings found on the first run; `git diff --check` passed. No Firebase emulator, live sign-in, APK install, or backend operation was run.

## Batch 4 — Passenger Android

`MainActivity` now only performs Android hosting, edge-to-edge setup, and theme composition. The navigation/authentication host is in `PassengerNavigation.kt`; the home, bookings, and alerts workspace is in `PassengerWorkspace.kt`; profile and private-access presentations are in `PassengerProfileScreens.kt`. Existing identity workflows continue through the shared `IdentityViewModel`, and the same route names, session restoration, guest browsing, photo upload progress/error handling, settings navigation, and tab-state restoration are preserved. No trip discovery or booking behavior was added.

Validation: `:android:app-passenger:assembleDevDebug`, `:android:app-passenger:assembleDevDebugAndroidTest`, and `:android:app-passenger:lintDevDebug` all passed. Verified artifacts: `android/app-passenger/build/outputs/apk/dev/debug/app-passenger-dev-debug.apk` (22,956,034 bytes) and `android/app-passenger/build/outputs/apk/androidTest/dev/debug/app-passenger-dev-debug-androidTest.apk` (1,139,269 bytes). The IDE Gradle runner did not return lint warning counts. No device install, live sign-in, emulator test, or Firebase mutation was run.

## Batch 5 — Partner Android

`MainActivity.kt` now hosts the app and applies edge-to-edge/theme setup. `PartnerNavigation.kt` owns session-gated navigation state; `PartnerOperationalDestinations.kt` owns the existing operator feature routes; `PartnerWorkspace.kt` and `PartnerOnboardingFlow.kt` own dashboard/profile and typed onboarding presentation. `PartnerAccessRepository` maps the existing verification and membership callable responses into immutable app models, while `PartnerAccessViewModel` owns refresh/draft state and stale-load protection. Existing vehicle, driver, assignment, route, trip, manual booking, and manifest screens retain their feature-specific callables and UI. No callable name, payload, permission, server business rule, or product behavior changed.

Validation: `:android:app-partner:compileDevDebugKotlin`, `:android:app-partner:assembleDevDebug`, `:android:app-partner:assembleDevDebugAndroidTest`, `:android:app-partner:testDevDebugUnitTest`, `:android:app-partner:lintDevDebug`, and `git diff --check` passed. The unit-test task had no JVM test sources/results (0 unit tests); Android instrumentation sources compiled into the test APK but were not run. Verified artifacts: `android/app-partner/build/outputs/apk/dev/debug/app-partner-dev-debug.apk` (24,246,701 bytes) and `android/app-partner/build/outputs/apk/androidTest/dev/debug/app-partner-dev-debug-androidTest.apk` (1,138,724 bytes). The IDE Gradle runner did not expose lint warning counts. No device installation, live sign-in, emulator acceptance, or Firebase mutation was run. Local implementation commit: `3cf88df`.

## Batch 6 — Super Admin web

`App.tsx` now composes focused auth/session, authorization, dashboard, queue, review, operations, and Firebase repository modules. The repository adapter owns callable invocation and private Storage reads; feature hooks own immutable local state, request sequencing, and stale-session guards. Closing or replacing a review releases private document object URLs. Existing role gating, callable names/payloads, layouts, and CSS cascade are preserved.

Validation: `OPENSSL_CONF=/dev/null npm run build` passed TypeScript and Vite (2,244 modules). `git diff --check` passed. Main JS is 778.66 kB (239.69 kB gzip) versus the measured 774.94 kB baseline (238.59 kB gzip); the existing Vite 500 kB chunk advisory remains and was not suppressed or threshold-adjusted. The package has no offline component-test script; emulator/live E2E scripts were not run. No Firebase interaction occurred. Local implementation commit: `e651377`.

## Batch 7 — Public website

`HomePage` now composes audience- and purpose-focused sections under `pages/home`. Home copy/data, concept previews, route metadata, the 404 page, and shared Navbar/Footer/BackToTop components have separate owners. Legal content and the generic legal-page renderer remain distinct. The Public site still uses static information only and has no Firebase dependency. CSS rules remain in source order; a section index improves navigation without changing the cascade. No rule was removed because the review did not prove any selector unused.

Validation: `OPENSSL_CONF=/dev/null npm run build` passed TypeScript, Vite (2,226 modules), and production prerendering of four routes plus the 404 page. Generated home, privacy, and 404 HTML retained their route metadata and `noindex` directives; the 404 has no canonical link. `git diff --check` passed. All 20 local Playwright tests stopped at browser startup because Chromium was missing. `npx playwright install chromium` could not resolve `cdn.playwright.dev` (`EAI_AGAIN`), so browser behavior and axe checks remain unverified. No Hosting or Firebase operation occurred. Local implementation commit: `0ae8ed8`.

## Batch 8 — dead-code and warning audit

Static and indexed reference checks, strict TypeScript no-unused builds, Android Gradle compilation/lint, and dependency declaration review found no other actionable unused code or dependency. No resource, asset, or CSS selector was removed because this pass did not prove one safe to delete; Public CSS source order remains unchanged.

The Admin entrypoint now dynamically loads the Admin app and Firebase runtime. This removed the single Vite chunk-size advisory: the historical 778.66 kB entry chunk exceeded 500 kB; the latest build's largest emitted chunk is 387.49 kB, with no size warning. No manual vendor chunk configuration was added. TypeScript strict no-unused checks pass in both web apps.

The final monorepo reference audit confirmed the debug and release `DevelopmentAppCheck.kt` source-set files had no call sites, including Kotlin variants/tests, Hilt/KSP, reflection/string references, Gradle, generated-source references, build scripts, or CI. `libs.firebase.appcheck.debug` had one consumer in `core/firebase/build.gradle.kts`; the implementation was removed as one change with that dependency and its version-catalog alias. The two current Android Studio install configurations no longer pass obsolete Firebase project/debug-App-Check properties. The active bootstrapper still initializes the default Firebase app and installs Play Integrity. No Firebase Console provider setting or enforcement was changed. Historical token-validation records remain dated evidence.

Validation on the current code: Android Studio Gradle build passed for both dev APKs, both Android test APKs, both dev lint tasks, Firebase/identity/design-system JVM tests (4/17/3 passed), and the Partner unit-test task (no JVM test sources). Passenger's unit-test task also passed with no JVM test sources. The two app lint tasks passed, but the Gradle runner did not expose current issue counts. Fresh artifacts: Passenger APK 22,956,107 bytes and test APK 1,139,269 bytes; Partner APK 24,246,701 bytes and test APK 1,138,724 bytes. No APK was installed.

`OPENSSL_CONF=/dev/null npm run build:web` passed Admin and Public TypeScript/Vite builds; Public prerendered four routes and a 404 page. The 20-test Public Playwright run remains unverified: browser startup stopped all tests because Chromium is unavailable, and the browser download failed DNS resolution. Admin has no offline component-test script; emulator/live E2E was not run. `git diff --check` passed before the B8 code commit `acd0465`.

No Firebase emulator, live auth, App Check setting, backend, Hosting, deployment, or data operation was run. Physical-device APK update compatibility remains deferred; the 9 December 2026 dependency re-audit remains scheduled. Phase 3 remains blocked by the separate Partner App Check issue.

## Final closeout — 5 December 2026

### Status and scope

- Refactoring implementation: **COMPLETE** across Batches 1–8 and Passenger Android, Partner Android, shared Android, Super Admin, and Public.
- Engineering validation: **PARTIAL**. Android builds, Android test APK compilation, shared JVM tests, lint, web production builds, prerendering, and static APK inspection passed. Public browser regression is **BLOCKED** before browser launch. Admin protected workflows were not exercised.
- Live operational acceptance: **NOT COMPLETE**. Phase 3 remains blocked by the separate Partner App Check provider mismatch and signed-in Partner workflows. This closeout does not resolve or retest that issue.

### Android validation and warnings

Both `assembleDevDebug`, both `assembleDevDebugAndroidTest`, both `lintDevDebug`, and the Passenger and Partner `testDevDebugUnitTest` Gradle tasks completed successfully in Android Studio. The app unit-test tasks have no JVM test sources. Shared JVM tests passed: Firebase 4, identity 17, and design system 3. No connected tests or live Firebase tests ran.

Fresh AGP lint reports contain no errors. Passenger: 2 warnings (GradleDependency 1, ObsoleteSdkInt 1). Partner: 11 warnings (PluralsCandidate 10, ObsoleteSdkInt 1) and 1 hint (AutoboxingStateCreation). The DataExtractionRules warning was resolved by explicitly excluding app data from cloud backup and device transfer in both apps, consistent with the existing `allowBackup=false`. The plural suggestions would change user-visible string resources, the dependency-age suggestion is not a behavior-preserving version update, and the icon qualifier warning remains because moving the existing adaptive icons broke AAPT resource linking and was reverted. No thresholds were raised and no blanket suppressions were added.

The Gradle runner does not expose compiler or general Gradle warning totals. A separate shell compile attempt stopped before Gradle configuration because its selected OpenJDK 25 installation lacks `conf/security/java.security`; it is an environment failure, not a compilation result. The successful Android Studio assemble tasks are the build evidence. Do not infer zero non-lint warnings.

### Web validation and browser regression

Fresh `npm run build:web` passed both workspaces' TypeScript checks and Vite production builds. Admin emitted 2,244 modules; its largest JS chunk is 387.49 kB (116.18 kB gzip), with no size advisory. Public emitted 2,226 modules; its largest JS chunk is 210.59 kB. Production prerender emitted the four expected public routes and a 404 page. No Firebase initialization is imported by Public source.

The repository's 20-test Playwright suite was run against the local production preview. The host environment is Node v22.23.1, npm 10.9.8, and Playwright 1.65.2. The existing browser cache contains Chromium revision 1254, while this Playwright version requires revision 1255; no compatible system Chromium is installed. All 20 cases stopped before test execution because the required Chromium/headless-shell revision 1255 is absent. The supported `npx playwright install chromium` process failed with DNS `EAI_AGAIN` for `cdn.playwright.dev`. This regression suite is **BLOCKED**, not passed. No browser assertions ran.

Super Admin has no offline component-test script. No emulator or live Firebase workflow was substituted. Admin authorization, review queue, document access, object URL cleanup, operational oversight, and mobile protected workflows remain for separately authorized acceptance.

### Fresh dev APK inspection

Both APKs were assembled after the manifest resource changes and inspected without installation. AAPT confirmed package IDs, version code 1, and version name 0.1.0. In-memory comparisons confirmed each package's distinct Firebase registration for project `treep-c0e36` and all six packaged values (`google_app_id`, `project_id`, `google_api_key`, `google_storage_bucket`, `gcm_defaultSenderId`, and `default_web_client_id`); no configuration values were emitted. APK signing verification succeeded with Android SDK `apksigner`; both use the documented development certificate fingerprint SHA-256 `82e2689d84d62bbbaa2176ecd1573e2b9c3cabbf29e295631490f3b58022c899` (SHA-1 `585b6483fcedceacb41512a16ac6ae88fd4da62e`). This verifies static signing and packaging only. Play Integrity attestation/token issuance and APK update compatibility remain untested.

- Passenger `com.aedev.treep.dev`: [app-passenger-dev-debug.apk](../android/app-passenger/build/outputs/apk/dev/debug/app-passenger-dev-debug.apk), 23,879,730 bytes; SHA-256 `789d51707b129bab23627d123414c901886c1a2e8939022e196b6d0ca79ac6bd`.
- Partner `com.aedev.treep.partner.dev`: [app-partner-dev-debug.apk](../android/app-partner/build/outputs/apk/dev/debug/app-partner-dev-debug.apk), 24,250,962 bytes; SHA-256 `66fe90e41fa5e08244ad762f0b2a4cde54d212663ef4c0a44fdfd537c82d0b44`.

The current dev builds select Play Integrity, initialize the default Firebase app, and do not enable emulator routing or debug App Check. The two obsolete provider source files, dependency, alias, and current run-configuration arguments are absent. Static inspection does not establish successful live attestation.

### Architecture and behavior-preservation review

The final dependency direction remains app → shared modules, identity domain contracts → infrastructure adapters, Firebase SDK types contained in Firebase infrastructure, and no cycle among shared Android modules. Passenger and Partner activities primarily host their applications; navigation and workspace/profile/onboarding responsibilities remain separated. Partner's typed membership/verification repository and StateFlow model retain existing callable contracts and server-owned rules. Admin retains session/auth, authorization, repository, dashboard, queue, review, and operations boundaries with private document access and stale-request protection. Public remains Firebase-independent and retains route metadata, legal content, 404 handling, prerendering, CSS ordering, and its existing presentation.

A diff review from baseline `45f4548` through pre-closeout refactor checkpoint `8752a79` covered 69 files across ten architecture commits. The closeout code changes were reviewed separately in `e654391` and `06519a8`. Across the full range through `06519a8`, `firebase/functions`, `firestore.rules`, and `storage.rules` are unchanged from the baseline. No verified changes to callable contracts, schemas, storage paths, verification states, fare, scheduling, turnaround, inventory, booking fees, cancellation, manifest privacy, routes, legal copy, or application appearance were identified. This is a static/code review, not proof of complete runtime equivalence.

The inherited owner edits to the two app Gradle files and two identity UI files, plus the untracked passenger-key diagnostic, remain separate and excluded from cleanup commits. No Firebase Console changes, live authentication, records, emulator acceptance, app install/launch, or website deployment were performed. Keep the 9 December 2026 Firebase dependency re-audit. Await explicit owner review before Partner App Check remediation and Phase 3 live operational acceptance.
