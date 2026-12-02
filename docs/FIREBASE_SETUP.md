# Firebase setup — local Phase 2

## Environment status

The repository contains no registered Firebase project, production credentials or downloaded app configuration. `.firebaserc` aliases are proposals only (`treep-dev`, `treep-staging`, `treep-prod`); no project/resource was created. Emulator tests use the demo project ID `demo-treep`. Proposed region `asia-southeast1` has not been provisioned.

## Local emulator suite

Use Node 22/npm 10+, Java 17, Android SDK/Gradle wrapper and Firebase CLI pinned in the repository lockfiles. `firebase.json` configures Auth `9099`, Firestore `8080`, Functions `5001`, Hosting `5000`, Storage `9199`, and Emulator UI `4000`. Android emulator clients use host `10.0.2.2`; web and Node tests use loopback. Functions region is `asia-southeast1`.

Copy `config/firebase/web.development.env.example` to `config/firebase/.env.development.local` for the web dev server. Its demo config uses local emulators. Both existing Admin/Public web clients connect Auth, Firestore, Functions and Storage; Admin verification data/actions go through callable Functions. If a non-emulator web environment is configured, a reCAPTCHA v3 App Check site key is required. Do not silently use demo project IDs outside emulator mode.

For Android `devDebug`, emulator configuration is built in, with `treepFirebaseEmulatorHost` override in user `~/.gradle/gradle.properties` for physical devices. Cleartext HTTP is permitted only for dev debug variants. Staging values come from protected Gradle properties and connect to staging without emulator fallback. Production fields remain blank, and no emulator fallback is allowed; current production app initialization therefore returns a safe unavailable state.

Emulator-only policy seed and administrator setup require a running local emulator suite:

```sh
GCLOUD_PROJECT=demo-treep FIREBASE_AUTH_EMULATOR_HOST=127.0.0.1:9099 FIRESTORE_EMULATOR_HOST=127.0.0.1:8080 node scripts/emulator/bootstrap.mjs seed
GCLOUD_PROJECT=demo-treep FIREBASE_AUTH_EMULATOR_HOST=127.0.0.1:9099 FIRESTORE_EMULATOR_HOST=127.0.0.1:8080 node scripts/emulator/bootstrap.mjs admin <existing-emulator-uid> SUPER_ADMIN
```

The script checks the exact demo project and loopback emulator hosts; it cannot bootstrap a Firebase cloud project. There are no hardcoded passwords. Sign in again after role changes to refresh the token. The seed creates explicitly labeled local-draft terms and provisional test checklists, not approved legal policy.

Run emulator verification **sequentially** because suites use the same local ports and Storage emulator working directory:

```sh
npm run test:rules
npm run test:phase2
```

Do not run both commands concurrently. `npm run test:emulators` runs both node test files in one Emulator Suite instance.

## Google, phone and App Check configuration

Google sign-in uses Credential Manager and needs a registered Firebase Android app plus matching web client ID for live OAuth. Phone OTP uses Firebase Auth phone provider; emulator tests use the Auth emulator's generated verification code. Real SMS requires an approved Firebase project/provider, valid app identity, billing/quota and abuse configuration. Neither live Google OAuth nor SMS is verified here.

Outside emulators, Android installs Play Integrity App Check; web initializes reCAPTCHA v3 App Check; callable functions enforce App Check. Live provider keys, project IDs, app signatures/authorized domains and release credentials must be configured in owner-controlled protected environments. No Firebase Authentication provider or App Check service was provisioned here.

## Security and resource gates

Firestore and Storage rules in the repository are Phase 2 scoped; unimplemented collections remain default-denied. Functions are not deployed. Staging/production must never point at `demo-*`; missing values must fail safely. Before provisioning, owner must approve globally unique IDs, region, billing account, IAM, app registrations, legal texts, retention/deletion schedule, App Check providers, budgets, backups and production administrator procedure. No production credentials, identity documents or emulator data belong in source control.
