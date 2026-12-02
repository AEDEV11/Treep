# Project progress

**As of:** 2 December 2026. **Current phase:** Phase 2 — identity and verification. **Status:** Implemented; local service-level checks pass; Android UI runtime verification is blocked by the host emulator; owner review is pending. Phase 1 is conditionally approved; Phase 3 is not authorized and has not started.

## Baseline and environment

- Phase 1 baseline commit: `876f153 chore: establish phase 1 foundation baseline`.
- Local Git was initialized because the repository had no metadata. Ignore rules exclude credentials, local Firebase configuration, build outputs, dependency directories, emulator data, and IDE state. No remote is configured and no source was pushed.
- The supplied logo at `assets/branding/treep_logo.png` is unchanged (SHA-256 `27a4893c8d66018756cb5ef75954a5bc198820f0feaa5c5945b7409f12da9b5a`).
- No Firebase project, paid resource, production credential, or deployment was created.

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

- Android: Passenger and Partner `assembleDevDebug`, `assembleStagingDebug`, and `assembleProdDebug` succeeded. Shared design-system, Firebase bootstrap, and identity JVM suites passed **11 tests, 0 failures**. Compose instrumentation source compilation succeeded for `:core:identity`, Passenger, and Partner. Device execution was attempted but not possible: the API 37 emulator segfaulted (exit 139) before ADB boot; the available API 35 AVD exited because a snapshot operation remained pending past its timeout. Android UI test results are therefore **not run**, not passed.
- Web: `npm run build:web` succeeded for Admin and Public. Admin emits a Vite chunk-size advisory (750.55 kB minified JS chunk); Public builds without that advisory.
- Cloud Functions: TypeScript compilation succeeded; domain tests passed **2/2**.
- Firebase integration: `npm run test:phase2` passed **1/1** integration journey using Auth, Firestore, Functions and Storage emulators. It covered synthetic profile/consent/deletion request, wrong and correct phone OTP, partner onboarding and PDF upload, duplicate-safe submission, privilege denials, reviewer scoping, additional information, rejection/resubmission/approval, invitation replay, expiry, and membership revocation.
- Security Rules: `npm run test:rules` passed **6/6** Firestore/Storage Rules tests.
- `git diff --check` passed. The supplied logo hash remains `27a4893c8d66018756cb5ef75954a5bc198820f0feaa5c5945b7409f12da9b5a`. Git has no remote.

This verifies the callable workflows and Rules locally; it does not prove that either Android binary has connected to the emulators on a device. Live Google OAuth and SMS delivery require approved Firebase configuration and credentials, which are not present. The emulator OTP check exercises the Auth Emulator endpoint rather than a live SMS service.

## Known warnings and limits

- The emulator JVM prints a Java `Unsafe` deprecation warning; Firebase tooling may also make a metadata-server probe in this non-GCP environment.
- Native libraries `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` are packaged without symbol stripping. No runtime, security or compatibility issue was identified in these build checks.
- Admin web bundle-size warning is an optimization item, not a failed build.
- Android device-level Compose tests remain unverified because the local API 37 emulator segfaulted and the available API 35 AVD could not start due to its pending snapshot lock. Re-run the instrumentation suites on a bootable emulator or physical test device before claiming complete UI verification.
- Document file signatures, size and MIME are checked server-side. Malware scanning is **not implemented** (`NOT_SCANNED`).
- The checklist is a versioned environment setting and is not legal advice or a confirmed statement of Philippine regulatory requirements. Legal requirements, retention/deletion policy and production consent text need owner/counsel review.
- Account deletion currently records a request only. Deactivation, Firebase Auth deletion, personal-data erasure/anonymization and lawful record retention are separate operations and are not automated.
- Verification expiry has an emulator-only callable for tests; no production schedule or deployment exists.

## Next step

Resolve the Android device-level test environment, then owner review and explicit approval of the Phase 2 completion report. Do not begin Phase 3 until that approval is given.
