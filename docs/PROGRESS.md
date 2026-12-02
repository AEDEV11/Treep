# Project progress

**As of:** 2 December 2026. **Current phase:** Phase 2.1 — live Firebase integration and validation. **Status:** Live-development infrastructure and web delivery are configured and deployed; signed-in authentication, Admin review, and partner verification workflows remain unverified pending an authorized Admin UID and approved synthetic policy settings. Phase 3 is not authorized and has not started.

## Phase 2.1 — live-development integration

The owner approved live-development integration for `treep-c0e36`, using its existing Blaze billing, Singapore Firestore database and Storage bucket. The existing Admin/Public web app registrations were reused; exact Passenger and Partner dev Android registrations were added without changing the older Android registrations. No duplicate web app, database, bucket, or project was created.

Both web sites and 26 callable Functions are deployed; Firestore and Storage Rules read back exactly as the reviewed local rules, and all 13 composite indexes are `READY`. The Admin and Public web builds and TypeScript checks pass. Android live-development apps build and launch on the USB device. App Check debug-token exchange and callable enforcement checks pass for both Android apps. No Super Admin UID was granted, no live policy data or identity documents were created, and no real SMS was sent.

### Verification in Phase 2.1

- Admin and Public TypeScript checks and live-development Vite builds passed. Hosting root/deep-link, response-header and hashed-asset cache checks passed; browser pages showed the expected Admin sign-in/Public shell with no console errors. The hosted sites loaded the reCAPTCHA Enterprise scripts; a web token was not directly inspected. Admin bundle size remains above Vite's advisory threshold.
- Passenger and Partner live-development APKs built, installed and launched on Android 17. Their per-app App Check debug-token exchanges succeeded. Calls missing or using invalid App Check were rejected; valid tokens reached the callable Auth guard. No live sign-in was performed. The two configured fictional phone test numbers are NANP-format and do not pass the app's +63-only input validation.
- Firestore/Storage Rules deployment readback exactly matched the repository source. All 13 composite indexes report `READY`. Firebase Rules tests passed 6/6, Functions domain tests 2/2, and the full local Emulator Suite identity/verification journey 1/1. The 26 deployed callables are in `asia-southeast1`, Node.js 22, with zero minimum/two maximum instances; a 30-day Artifact Registry cleanup policy is set.
- Admin document preview uses Firebase Storage `getBytes`. Added/read back the Admin-origin GET bucket CORS metadata; however, the XML API preflight returned no allow-origin header, and the Firebase Storage endpoint returned wildcard CORS for both tested sites. Effective Admin-only CORS is unverified; CORS is not authorization, and Firestore/Storage Rules remain decisive. No live document upload/read was tested. Bucket uniform access is disabled and public access prevention is inherited.
- Project IAM readback found that all 26 functions use the default Compute service account with project-level `roles/editor`, a broad permission that needs a separate least-privilege migration and runtime test before production. No IAM permissions were changed. Billing is enabled, but Cloud Billing Budgets API access was denied; existing budget alerts could not be verified.
- Existing USB-device instrumentation verification passed eight UI tests (six shared Compose tests plus two app configuration-guard tests). The API 37 emulator had previously segfaulted with exit 139 and the API 35 AVD had a pending snapshot timeout; no existing AVD data was deleted. The initial test run also found an outdated transitive Espresso dependency and two UI assertion issues; Espresso 3.7.0 and the UI fixes resolved them.
- No Google Sign-In, Android OTP, live profile initialization, partner onboarding, live document upload, Admin review, or live cross-account authorization workflow was executed. Full live validation requires a synthetic Auth account, an exact owner-authorized Admin UID, and approved synthetic policy/checklist documents. No real SMS was sent.

## Baseline and environment

- Phase 1 baseline commit: `876f153 chore: establish phase 1 foundation baseline`.
- Local Git was initialized because the repository had no metadata. Ignore rules exclude credentials, local Firebase configuration, build outputs, dependency directories, emulator data, and IDE state. No remote is configured and no source was pushed.
- The supplied logo at `assets/branding/treep_logo.png` is unchanged (SHA-256 `27a4893c8d66018756cb5ef75954a5bc198820f0feaa5c5945b7409f12da9b5a`).
- At the Phase 1 baseline, no Firebase project, paid resource, production credential, or deployment had been created. Phase 2.1 later deployed only the owner-approved live-development scope described above.

## Phase 1 foundation

Phase 1 remains in the baseline commit: Gradle/npm monorepo, separate Passenger and Partner Android apps, shared Compose modules, web workspaces, Firebase emulator setup, branding, Hilt, and environment configuration. Phase 1 build/test evidence was recorded in the baseline report.

The Android build has previously emitted native library stripping warnings for `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so`; both were packaged unstripped. Firebase emulator JVM output includes a `sun.misc.Unsafe` deprecation warning. These did not indicate a build or runtime failure in the completed checks. Admin web production bundle size exceeds Vite's 500 kB advisory threshold; it builds successfully.

## Phase 2 delivered

- Added `:core:identity` with Firebase Auth, Credential Manager Google authentication, phone OTP, one-UID session/profile model, repositories/use cases, StateFlow session routing, Hilt bindings, verified-contact linking, profile photo/document upload support, and safe unavailable states when environment configuration is absent.
- Integrated Passenger authentication, profile, consent, settings, logout and deletion-request screens while leaving public browsing available. Integrated Partner account-type selection, invitation-only assigned-driver path, draft onboarding, private document submissions, verification status/review details and revision-based resubmission.
- Added Auth/Firestore/Storage/Functions emulator connectivity for both Android apps and the existing Admin and Public React applications. Added App Check enforcement to callable functions outside emulators and web App Check configuration requirements.
- Added callable-backed profile, consent, account-deletion request, partner onboarding, document registration and server-side file validation, verification review, role assignment, invitation/membership, and audit workflows.
- Replaced baseline deny-all product rules with narrow owner/reviewer access and retained default deny for unimplemented data. Storage documents are private and immutable after upload.
- Extended Admin with authenticated role-gated verification queue, filters, details, private document viewing and confirmed review actions.
- Added Firestore indexes, local admin bootstrap and synthetic end-to-end coverage. Legal document requirements and retention remain environment/owner/counsel gates.

## Phase 2 verification

All results below are local. Synthetic identities and documents only were used.

- Android: Passenger and Partner `assembleDevDebug`, `assembleStagingDebug`, and `assembleProdDebug` succeeded. Shared design-system, Firebase bootstrap, and identity JVM suites passed **11 tests, 0 failures**. Compose instrumentation source compilation succeeded for `:core:identity`, Passenger, and Partner. At initial Phase 2 review, device execution was blocked by the API 37 emulator segfault and API 35 snapshot timeout. Phase 2.1 later ran the instrumentation suites on a USB Android 17 device, passing **8/8** UI tests.
- Web: `npm run build:web` succeeded for Admin and Public. The latest live-development Admin build emits a Vite chunk-size advisory (742.89 kB minified JS chunk); Public builds without that advisory.
- Cloud Functions: TypeScript compilation succeeded; domain tests passed **2/2**.
- Firebase integration: `npm run test:phase2` passed **1/1** integration journey using Auth, Firestore, Functions and Storage emulators. It covered synthetic profile/consent/deletion request, wrong and correct phone OTP, partner onboarding and PDF upload, duplicate-safe submission, privilege denials, reviewer scoping, additional information, rejection/resubmission/approval, invitation replay, expiry, and membership revocation.
- Security Rules: `npm run test:rules` passed **6/6** Firestore/Storage Rules tests.
- `git diff --check` passed. The supplied logo hash remains `27a4893c8d66018756cb5ef75954a5bc198820f0feaa5c5945b7409f12da9b5a`. Git has no remote.

This verifies the callable workflows and Rules locally; it does not prove that either Android binary connected to local emulators on a device. Live Google OAuth has not been exercised. Real SMS delivery was not tested; fictional Firebase phone numbers are configured but use a number format the current app UI rejects. The emulator OTP check exercises the Auth Emulator endpoint rather than a live SMS service.

## Known warnings and limits

- The emulator JVM prints a Java `Unsafe` deprecation warning; Firebase tooling may also make a metadata-server probe in this non-GCP environment.
- Native libraries `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` are packaged without symbol stripping. No runtime, security or compatibility issue was identified in these build checks.
- Admin web bundle-size warning is an optimization item, not a failed build.
- Android device-level Compose tests passed 8/8 on the connected Android 17 device during Phase 2.1. API 37 emulator segfault and API 35 snapshot timeout remain host-emulator issues, but did not block the USB-device test run.
- Document file signatures, size and MIME are checked server-side. Malware scanning is **not implemented** (`NOT_SCANNED`).
- The checklist is a versioned environment setting and is not legal advice or a confirmed statement of Philippine regulatory requirements. Legal requirements, retention/deletion policy and production consent text need owner/counsel review.
- Account deletion currently records a request only. Deactivation, Firebase Auth deletion, personal-data erasure/anonymization and lawful record retention are separate operations and are not automated.
- Verification expiry has an emulator-only callable for tests; no production schedule or deployment exists.

## Next step

Obtain the exact Firebase Auth UID the owner authorizes as Super Admin and separate approval to grant that role. Then initialize approved synthetic live policy/checklist settings and complete the signed-in Passenger, Partner, Admin, upload and cross-account security walkthrough. Review the default Functions service account's Editor role and grant access to inspect billing budgets. Production App Check, final legal consent, retention and document requirements remain open. Browser UI end-to-end automation and malware scanning are not implemented. Phase 3 still requires explicit owner approval.
