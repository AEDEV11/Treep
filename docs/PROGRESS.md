# Project progress

**As of:** 2 December 2026. **Current phase:** Phase 1 — foundation. **Implementation status:** complete and verified; awaiting owner review. Phase 2 has not started and requires approval of this Phase 1 review.

## Phase 1 delivered

- Established the Gradle and npm monorepo with pinned Gradle wrapper, Android/Kotlin plugins, version catalog, npm lockfiles, shared TypeScript packages, and CI.
- Added separate native Passenger and Partner Android applications, each with dev, staging, and production flavors, plus shared Kotlin common, design system, navigation, and Firebase modules.
- Added shared Compose design tokens and components and used the supplied Treep logo from assets/branding/treep_logo.png unchanged in Android and web branding assets.
- Added React, TypeScript, and Vite Admin and Public web shells with shared branding and lazy Firebase initialization.
- Added environment-specific Firebase bootstrap and configuration patterns. Dev builds use the demo project and local emulators; staging values come from local/CI properties; production configuration is intentionally blank. Emulator HTTP permission is limited to Android dev debug builds.
- Added Firebase Emulator Suite configuration for Auth, Firestore, Functions, Hosting, Storage, and Emulator UI, with default-deny Firestore and Storage rules.
- Added Hilt dependency injection, app-specific Compose navigation hosts, and local run/build instructions.
- Updated the project overview, architecture and implementation documentation, testing strategy, Firebase setup, deployment guidance, decisions, changelog, and this progress record.

## Build and test evidence

- Clean root dependency install: npm ci --no-audit — passed.
- Clean Functions dependency install: npm ci --prefix firebase/functions --no-audit — passed.
- Web production builds: npm run build:web — Admin and Public passed.
- Cloud Functions TypeScript build: npm run build --prefix firebase/functions — passed.
- Firebase CLI check: npm exec firebase -- --version — passed, version 15.37.0.
- Android builds: ./gradlew :android:app-passenger:assembleDevDebug :android:app-passenger:assembleStagingDebug :android:app-partner:assembleDevDebug :android:app-partner:assembleStagingDebug :core:designsystem:testDebugUnitTest :core:firebase:testDebugUnitTest — passed. Four dev/staging APKs were produced. The Android unit tests passed: one design-token test and three Firebase-environment tests.
- Clean-install Firebase rules suite: npm run test:rules — passed against the local demo-treep Emulator Suite. Firestore denied unauthenticated and authenticated reads/writes; Storage denied unauthenticated and authenticated uploads. Two rules tests passed, zero failed.
- APK metadata inspection confirmed distinct Passenger and Partner dev/staging application IDs and labels. Manifest inspection confirmed cleartext emulator access is limited to the Passenger and Partner devDebug variants; staging has no cleartext opt-in.

The Android build emitted warnings that two native libraries contain symbols that cannot be stripped; the build packaged them as-is. The emulator run emitted expected permission-denied rule logs and a Java Unsafe deprecation warning from the emulator runtime. These did not fail builds or tests.

## External gates and remaining limits

- No Firebase project or cloud resource was created. The dev/staging/prod aliases are proposed IDs; availability, region, billing ownership, and provisioning approval remain open.
- Staging app configuration is not supplied in this workspace, so staging clients skip Firebase initialization until the required local or CI properties are provided. Production configuration remains blank by design.
- The baseline rules deny all product data access. Authentication, role policy, data models, and product workflows belong to later approved phases.
- Business and merchant eligibility, payment provider approval, legal/privacy/cancellation review, pilot geography/operators, support contacts, and cost assumptions remain open gates recorded in DECISIONS.md.
- There are no known code blockers for the Phase 1 foundation. Phase 2 is not authorized by this implementation task and has not been started.

## Next step

Review and approve the Phase 1 foundation. After explicit approval, begin Phase 2 — Identity and verification, subject to the relevant identity, role, document handling, and access-rule decisions.
