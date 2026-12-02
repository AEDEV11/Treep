# Firebase setup

| Environment | Project | Selection |
|---|---|---|
| Local emulator | `demo-treep` | Default Android dev build and Vite development mode |
| Live development | `treep-c0e36` | Android `-PtreepFirebaseDevMode=live` and Vite `--mode live-development` |
| Staging | Unprovisioned | Independent staging configuration |
| Production | Unprovisioned | Independent production configuration |

## Live development inventory

Firebase CLI access is confirmed. The project has Blaze billing enabled, a Standard Native Firestore `(default)` in Singapore, and the Firebase bucket `treep-c0e36.firebasestorage.app` in Singapore. Firebase Auth, Firestore, Storage, Rules, Functions and Hosting APIs were observed enabled. No callable was listed. The default Hosting site is `treep-c0e36`. There were no registered web apps. Google and phone providers are enabled. Email/password is disabled in the live project. Admin uses Google sign-in in live development and retains email/password for the emulator. Authorized domains observed were `localhost`, `treep-c0e36.firebaseapp.com`, and `treep-c0e36.web.app`. No test phone numbers were configured. The App Check service query returned no enforcement entries. Both deployed Rules releases differ from the checked-in Phase 2 rules. Live App Check provider registration and validation are pending.

| App | Existing Firebase registration and Android package | Required Android dev package |
|---|---|---|
| Passenger | `1:385697829243:android:edeefbe23e005bd9cfadde`, `com.aedev.treep.passenger` | `com.aedev.treep.dev` |
| Partner | `1:385697829243:android:b4f44ef0c4efa9b3cfadde`, `com.aedev.treep.partner` | `com.aedev.treep.partner.dev` |

Both existing registrations contain the current debug SHA-1 and SHA-256 fingerprints. The Gradle signing report gives SHA-1 `58:5B:64:83:FC:ED:CE:AC:B4:15:12:A1:6A:C6:AE:88:FD:4D:A6:2E` and SHA-256 `82:E2:68:9D:84:D6:2B:BB:AA:21:76:EC:D1:57:3E:2B:9C:3C:AB:BF:29:E2:95:63:14:90:F3:B5:80:22:C8:99`. Register these for the exact dev packages after approval and download each matching config to its module's ignored `src/dev/google-services.json`. Gradle reads the matching entry directly and rejects missing or mismatched files. The existing downloads cannot build live dev APKs because their package names differ.

For web, fill `config/firebase/.env.live-development.local` using the example and the individual Admin/Public client registrations. Use the corresponding API key, Firebase app ID and reCAPTCHA Enterprise public site key for each site. Vite builds for Hosting must use `--mode live-development`. Keep all debug tokens out of Git. Android opts into the debug App Check provider with `-PtreepFirebaseDevDebugAppCheck=true` on a live dev debug APK, after registering its debug token securely. Other live builds use Play Integrity.

## Local emulator suite

Use Node 22, npm and the repository Firebase CLI. Android defaults to `demo-treep` and `10.0.2.2`. Use `-PtreepFirebaseEmulatorHost=127.0.0.1` with ADB reverse for the Auth, Firestore, Functions and Storage ports on a USB device. Copy `config/firebase/web.development.env.example` to `config/firebase/.env.development.local` for Vite development mode. Functions use `asia-southeast1`.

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

## Testing and policy configuration

Use Firebase fictional phone numbers for repeatable live Auth validation after approval. Real SMS requires an owner-approved number and cost approval. Live profile/verification flows also need environment-approved policy versions and a synthetic verification checklist in Firestore. Treat these as synthetic test settings. Production consent text and retention still require review. See DEPLOYMENT_GUIDE.md for the approval plan.
