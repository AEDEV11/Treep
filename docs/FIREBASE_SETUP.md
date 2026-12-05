# Firebase setup

## Current Android build configuration (Batch 2)

Both Android apps apply the Google Services Gradle plugin and require their own local, ignored `src/dev/google-services.json` for development builds. Use `:android:app-passenger:assembleDevDebug` and `:android:app-partner:assembleDevDebug`; the `.dev` package suffixes select their separate Firebase Android registrations in `treep-c0e36`. The plugin generates `google_app_id`, `project_id`, `google_api_key`, `google_storage_bucket`, `gcm_defaultSenderId`, and `default_web_client_id`. Authentication passes the generated app `R.string.default_web_client_id` to the shared sign-in flow. Firebase uses the default app; Play Integrity App Check is installed during application startup before protected operations. Functions remain in `asia-southeast1`. Batches 3, 5, and 6 changed client boundaries only: identity repository/provider contracts live in the domain package; Partner verification/membership state uses a typed app repository over the existing identity callable boundary; Admin callable and private Storage access now sit behind an Admin web repository adapter. Batch 7 organized static Public pages and shared presentation components without adding Firebase access or dependencies. Firebase-backed Android implementations and configuration remain in their adapters and Hilt wiring. No project registration, provider setting, backend callable, or Rules configuration changed. Batch 8 also removed the unused Android debug/release App Check provider sources and dependency and deleted obsolete current install-run arguments; current Android Firebase setup remains the default app plus Play Integrity.

Staging and production currently have no Google Services JSON and remain unconfigured. They cannot silently fall back to the development project. The former Android `treepFirebaseDevMode`, `treepFirebaseDevDebugAppCheck`, Firebase connection BuildConfig fields, manual JSON parsing, and manually constructed FirebaseOptions are no longer active build inputs. Do not use the historical emulator instructions below for the current Android development build. Local emulator tooling remains separate; this refactoring did not run emulator acceptance tests or change Firebase backend settings.

| Environment | Project | Selection |
|---|---|---|
| Local emulator | `demo-treep` | Vite development mode and separate emulator tooling; not the current Android dev build |
| Live development | `treep-c0e36` | Android `dev` variants with app-specific Google Services JSON; Vite `--mode live-development` |
| Staging | Unprovisioned | Independent staging configuration |
| Production | Unprovisioned | Independent production configuration |

## Live development inventory

Verified on 2 December 2026. The project uses Blaze billing, the existing Standard Native Firestore `(default)` database in `asia-southeast1`, and bucket `treep-c0e36.firebasestorage.app` in `asia-southeast1`. No new Firebase project, database, or bucket was created. Google and phone authentication providers are enabled; email/password remains disabled in the live project. The Admin and Public Hosting sites are `treep-c0e36-admin` and `treep-c0e36` respectively. Authorized Auth domains include the Firebase domain and both Hosting domains. Two fictional phone test numbers are configured; no SMS was sent. No Super Admin UID or platform role has been created.

The exact development apps are registered and use separate configurations. Existing non-development Android registrations were left untouched:

| App | Firebase registration and package/name | Live-development config |
|---|---|---|
| Passenger | `1:385697829243:android:617002668c764846cfadde`, `com.aedev.treep.dev` | `com.aedev.treep.dev` |
| Partner | `1:385697829243:android:ac8b353703052c6ecfadde`, `com.aedev.treep.partner.dev` | `com.aedev.treep.partner.dev` |
| Admin web | `1:385697829243:web:436edd4f97127e78cfadde`, `Treep: Super Admin` | Admin live-development config |
| Public web | `1:385697829243:web:dc3cdc73cab0ce0ecfadde`, `Treep: Public` | Public live-development config |

Both Android registrations contain the current debug SHA-1 and SHA-256 fingerprints verified by Gradle's signing report. Each app's `src/dev/google-services.json` matches its package and Firebase app registration. These files are local-only, mode `0600`, and ignored by Git. Live-development Passenger and Partner APKs both built, installed, and launched on the USB Android 17 device.

For web, `config/firebase/.env.live-development.local` contains distinct Admin/Public client settings and is ignored by Git. Its variable names match both Vite configurations; the values were compared with Firebase app registrations. The tracked example contains placeholders and keeps emulator use disabled for live mode. The local file is mode `0600`. Live builds must use `--mode live-development`; emulator, staging, and production configurations remain separate, and staging/production are not provisioned.

## Live deployment and App Check status

- The deployed Firestore and Storage Rules were read back from Firebase and match the checked-in rule files. Firestore reports all 13 composite indexes as `READY`; one redundant single-field composite entry was removed from the manifest because Firestore provides that single-field index automatically.
- 26 callable Functions are active in `asia-southeast1`, using Node.js 22 and the configured maximum of two instances with zero minimum instances. The emulator-only expiry function was not deployed. The Functions Artifact Registry repository has a 30-day cleanup policy.
- The Functions runtime currently uses the project's default Compute service account, which has the project-wide `roles/editor` binding. This is broader than the intended least-privilege runtime identity. No IAM change was made; replace this identity with a dedicated, tested least-privilege service account before production or sensitive live identity data.
- The Storage bucket has uniform bucket-level access disabled and public access prevention inherited. No live verification object was uploaded. Bucket CORS metadata matches `firebase/storage.cors.json` (Admin Hosting origin, GET only), but the XML API preflight returned no `Access-Control-Allow-Origin` header and the Firebase Storage API returned wildcard CORS for both Admin and Public origins. Effective Admin-only CORS is therefore unverified; CORS is not an authorization boundary, and Firebase Storage Rules plus authenticated requests remain the access control.
- The Cloud Billing Budgets API denied this account's read request (`PERMISSION_DENIED`). Existing budget alert configuration is therefore unverified; no budget was created or changed.
- Admin is hosted at `https://treep-c0e36-admin.web.app`; its custom domain is `https://treep-admin.aesprt.com`. Public is hosted at `https://treep-c0e36.web.app`. The web apps use separate registered App Check reCAPTCHA Enterprise score keys and their own app configuration. Firebase Auth authorizes both Admin domains. The owner added the custom Admin host to the existing restricted Super Admin key's allowed domains. Following that console change, App Check-backed protected callable reads passed on both Admin hosts; we could not independently read back the key configuration with the active gcloud identity. No all-domains setting is used.
- Historical App Check validation (2 December 2026): debug tokens were registered separately for the two Android dev apps and token exchange succeeded for each. The debug-provider source and dependency were removed during the 5 December refactoring closeout. Current Android dev builds install Play Integrity. This cleanup did not modify Firebase Console provider settings or enforcement and did not resolve the separate Partner App Check rejection.
- The Admin browser acquired App Check successfully and protected dashboard callables returned data on both `.web.app` and the custom Admin domain after the owner-managed Enterprise key allowlist update. The Public static site does not initialize Firebase. Production Play Integrity is not verified. App Check enforcement remains enabled for callable Functions; Firestore/Storage enforcement remains off pending metrics review and owner approval.
- Admin and Public live-development builds and TypeScript checks passed. Hosting root/deep-link, response-header, and hashed-asset cache checks passed. The reviewed Admin session changes were deployed only to the live-development Admin Hosting site (version `f43ef12088863eaa`); no production environment was deployed.

Live Super Admin Google sign-in, active profile/role readback, protected Admin dashboard reads, refresh/session restoration, logout/relogin, and denial of an unprivileged account passed on the Firebase-hosted Admin domain. The custom Admin domain's App Check-backed queue read and logout/relogin passed after the owner updated the existing reCAPTCHA key's restricted domain allowlist. Passenger/Partner live profile, OTP, onboarding, document upload, and verification-review workflows remain unverified. No real SMS or identity document was used.

## Local emulator suite

Use Node 22, npm and the repository Firebase CLI. The current Android development builds use their app-specific live-development Google Services configurations; the former Android emulator Gradle properties are obsolete. The emulator suite remains available for its separate non-Android tooling. Copy `config/firebase/web.development.env.example` to `config/firebase/.env.development.local` for Vite development mode. Functions use `asia-southeast1`.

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

Two fictional NANP-format Firebase phone numbers are configured for repeatable Auth tests and do not send SMS. The current app phone-entry flow accepts Philippine numbers only, so these tests are not usable through the Android phone-entry screen. No safe NTC-designated fictional Philippine subscriber range was identified; retain Auth Emulator OTP tests rather than inventing a live number. Do not send real SMS without separate owner approval and cost approval.

### Final Phase 2.1 validation — 2 December 2026

Create-only writes added `platformSettings/policyVersions` and `platformSettings/verificationRequirements` for live development. The identifiers are `DEV_ONLY_SYNTHETIC_2026-12-02_V1` and `DEV_ONLY_SYNTHETIC_CHECKLIST_2026-12-02_V1`. Both records carry the `LIVE_DEVELOPMENT` environment, `synthetic: true`, `SYNTHETIC_DEVELOPMENT_ONLY` legal status, `productionReady: false`, and server timestamps. Terms/privacy copy is explicitly test copy. Partner categories and document requirements are placeholders for workflow testing, not legal documents, regulatory advice, or a final Philippine requirements matrix. Replace them with owner/counsel-approved versions before production; existing records were not overwritten.

Firebase App Management readback matched the Admin and Public local project/app IDs, API keys, auth domain, and bucket to their separate existing registrations. App Check API readback matched each app's configured reCAPTCHA Enterprise site key; both are restricted to the intended domains. Hosted pages loaded the Enterprise script. Direct browser token acquisition and a protected callable with that token were not verified. Callable enforcement remains on; Firestore/Storage App Check enforcement remains off pending metrics review and owner approval.

Live Super Admin authentication, profile/role readback, protected dashboard reads, refresh/session restoration, logout/relogin, and unauthorized-account denial passed on the Firebase-hosted Admin domain. The custom Admin domain still requires App Check allowlist update and retest. Passenger/Partner live profiles, OTP, onboarding, document upload, and verification review remain open. See `PROGRESS.md` and `DEPLOYMENT_GUIDE.md` for the current status.


### Super Admin bootstrap — applied 2026-12-03

The owner-authorized existing Auth UID was verified against its enabled Google account and exact verified email, then initialized through `scripts/live-development/bootstrap-admin.mjs` in project `treep-c0e36` using the recorded owner authorization reference. The trusted tool created a minimal private active `users/{uid}` profile because none existed, set matching `SUPER_ADMIN` and role-version data in Auth custom claims and Firestore, wrote the administrative audit event, revoked refresh tokens, verified readback, and passed an idempotent replay. No other UID was granted privileges. No Passenger/Partner profile or consent was created. No App Check key/domain, Auth provider, Rules, IAM, Function, Storage, or Public Hosting configuration was changed. Do not infer privileges from an email address or reuse the grant for another account.
