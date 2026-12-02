# Treep

Treep is a monorepo for native Passenger and Partner Android apps, shared Kotlin libraries, and the Admin/Public React web apps. Phase 1 established the foundation; Phase 2 adds shared identity/authentication, partner verification and a protected Admin review workflow. Phase 3 remains unstarted and awaits explicit owner approval.

## Repository layout

```text
android/                 Passenger and Partner Android applications
core/                    Shared Kotlin environment, design, navigation, Firebase and identity modules
apps/admin-web/           React + TypeScript Admin verification dashboard
apps/public-web/          React + TypeScript public web shell
packages/branding/        Shared web brand tokens and supplied logo
packages/firebase-web/    Shared web Firebase and emulator bootstrap
firebase/                 Emulator rules, Phase 2 indexes, and callable Functions
config/firebase/          Environment setup notes and safe local example
docs/                     Product, architecture, security, and delivery documents
```

## Local development

Requirements: JDK 17 or newer, Android SDK platform 37, Gradle Wrapper (included), Node.js 22, npm 10+, and Firebase CLI (installed as a repository dependency). The Android SDK must have licenses accepted and `ANDROID_HOME` or `ANDROID_SDK_ROOT` configured.

Build both Android development apps and run shared unit tests:

```sh
./gradlew \
  :android:app-passenger:assembleDevDebug \
  :android:app-passenger:assembleStagingDebug \
  :android:app-partner:assembleDevDebug \
  :android:app-partner:assembleStagingDebug \
  :core:designsystem:testDebugUnitTest \
  :core:firebase:testDebugUnitTest \
  :core:identity:testDebugUnitTest
```

Build the two web shells:

```sh
npm ci
npm run build:web
```

Run the Firestore/Storage rules and Phase 2 emulator integration checks sequentially because they use the same local ports:

```sh
npm ci --prefix firebase/functions
npm run test:rules
npm run test:phase2
```

These commands use only synthetic identities/files and the `demo-treep` project ID. Android's `devDebug` flavor points at `10.0.2.2`; configure the LAN address in user-level Gradle properties to test with a physical device. Web environment setup, protected staging properties and emulator-only admin bootstrap are documented in [config/firebase/README.md](config/firebase/README.md) and [docs/FIREBASE_SETUP.md](docs/FIREBASE_SETUP.md).

## Environment and deployment safety

Firebase project aliases in `.firebaserc` are proposed identifiers; no Firebase projects, app registrations, paid services, or production resources have been created. Do not deploy until project IDs, region, billing, app registrations, legal gates, and owner approvals recorded in `docs/DECISIONS.md` are resolved. There are no production credentials in this repository.

Start with [docs/README.md](docs/README.md) for the planning packet and [docs/PROGRESS.md](docs/PROGRESS.md) for the current implementation status.
