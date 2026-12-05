# Phase 3 implementation checklist

## Code refactoring status — 5 December 2026

Batches 2–5 are complete, with Batches 6–8 continuing as a separate behavior-preserving refactoring task. Batch 5 split Partner hosting, navigation, operational destinations, workspace, and onboarding presentation; verification/membership response mapping and refresh/draft UI state now use a typed repository and focused state holder. Dev APK assembly, Android test APK assembly, the unit-test task, and lint passed. These code changes are not Phase 3 acceptance evidence. Phase 3 remains blocked by the Partner App Check issue and the outstanding signed-in Partner workflow acceptance below. No acceptance item is marked complete by the refactor.

## Owner-assisted live continuation — 5 December 2026

This continuation began from `609fa0bcb9f23e3cfbdc2e4a10834474da442b6e`; the owner's modified `android/app-partner/build.gradle.kts` and untracked `scripts/live-development/check-passenger-key.mjs` remain preserved. The owner manually signed in to the installed Partner live-development app using the approved synthetic Firebase test identity and entered any verification code privately. No code was observed or recorded.

This focused diagnosis inspected the checkout at Git HEAD `9c5be3918ba5add49f0bab265389c69141af209b` on `main` (36 commits ahead of `origin/main`). The owner's Gradle comment change and untracked passenger-key diagnostic remain preserved.

| Acceptance area | Result | Evidence |
|---|---|---|
| Partner authentication | **PASS — owner-confirmed** | The owner confirmed sign-in completed with the approved fictional test identity. This confirms the app's auth step only; account/profile state was not independently read back. |
| Post-auth Partner startup | **FAIL — protected action denied** | The app displayed “We could not complete that request. This account is not allowed to perform that action.” The owner reported Retry and Sign out; they used Sign out only and the app returned to Welcome to Treep with Sign in and Create an account. Retry was not used. |
| App Check registration and distribution | **CONFIGURATION MISMATCH CONFIRMED** | Exact Firebase Android app `1:385697829243:android:ac8b353703052c6ecfadde`, package `com.aedev.treep.partner.dev`. App Check → Apps lists the app as Registered with Fraud Defense; its Fraud Defense/reCAPTCHA Enterprise card has a configured key and one-hour TTL (key omitted). The local live APK selects Play Integrity. The PI form shows a SHA-256 value matching the installed APK signer, but PI is not listed as the registered provider. Firebase General lists no SHA certificate. The installed package is ADB-sideloaded. The Play Integrity API is disabled; the current browser identity landed on Play Console account signup, so project linkage could not be inspected. The PI form displayed PLAY_RECOGNIZED on, LICENSED off, and no explicit device-integrity requirement; these are not confirmed as saved settings. |
| Failing startup call | **CONFIRMED — App Check rejection** | Cloud Logs Explorer query used `labels."firebase-log-type"="callable-request-verification"`, `resource.type="cloud_run_revision"`, `resource.labels.service_name="ensureuserprofile"`, `resource.labels.location="asia-southeast1"`, and 5 Dec 2026 15:15–15:35 HKT. It returned ten verification summaries (seven rejected, three passed). The expanded event at 15:19:14.134 HKT had Auth `VALID` and App Check `INVALID`. Companion runtime output reported an App Check token decode failure (`app-check/invalid-argument`). The broader request-log view showed HTTP 401 POSTs to `ensureUserProfile` during this window; a narrower request-log query timed out, so no exact 401-to-verification-event match is claimed. There is no handler-level Functions `HttpsError` for the rejected request because callable verification stopped it first. This is not a profile/policy guard denial. `getPolicyDocuments` follows `ensureUserProfile` sequentially and was not reached on this failed path. |
| Profile side effects | **NONE FROM THE REJECTED INVOCATION; EXISTING RECORDS UNVERIFIED** | The App Check wrapper rejected the observed `ensureUserProfile` request before its handler. Its handler transaction therefore did not run for that invocation. The identity-scoped `users/{uid}` and `publicProfiles/{uid}` documents were not independently read: the prior Firestore read returned HTTP 403 for the only available principal, and the owner has no second authorized account. Do not infer that records are absent or that earlier successful calls made no writes. |
| Android provider and initialization | **CLIENT CONFIGURATION CONSISTENT WITH PI** | Firebase BoM 35.2.0 includes `firebase-appcheck-playintegrity` (resolved SDK 20.1.0); the debug provider is `debugImplementation` only. `PartnerApplication` initializes Firebase, installs App Check before Firebase service use, and the generated live-dev flags show emulators and debug App Check off. The installed signer matches the SHA shown in the PI form, so a signer mismatch is not evidenced. |
| Startup diagnostics | **FOCUSED LOCAL CORRECTION COMMITTED** | The prior UI mapped `UNAUTHENTICATED` and `PERMISSION_DENIED` to the same message. Local commit `6852af7` records only callable name and error classification, tracks profile versus policy startup stage, and provides English/Filipino copy. A generic unauthenticated result is labelled as session-or-App-Check verification unless the exception explicitly names App Check. No build or tests were run. |
| Operational walkthrough and cleanup | **NOT TESTED** | Onboarding did not reach the operator workflow. No vehicle, driver, route, trip, booking, upload, or audit workflow was intentionally exercised. The wider live inventory and any profile side effect remain unverified. |

**Separate IAM audit follow-up:** During the read-only Logs Explorer review, the log list showed multiple `SetIamPolicy` entries between about 15:37 and 15:52 HKT. This investigation made no IAM changes. The owner is unsure whether they initiated those entries and will review them; their intent and effects have not been established here.

### Proposed dev-only correction — requires separate owner approval

For this exact Partner development registration, replace the active Fraud Defense provider with Play Integrity, register the already-matching installed signer SHA-256, link the existing Play Console app to Cloud project `treep-c0e36`, and enable the Play Integrity API. Do not create a new Play Console account. For the ADB-sideloaded development APK, set PLAY_RECOGNIZED **off**, LICENSED **off**, and minimum device integrity to **Device integrity**. Keep callable App Check enforcement enabled, retain the one-hour TTL unless separately reviewed, and leave Admin web, Passenger, staging, production, IAM, and Rules unchanged. The PI registration-form values are only displayed settings; their effective saved state still needs owner-confirmed readback.

This proposal keeps device attestation and does not bypass App Check. It removes the Play-store recognition requirement that an exclusively sideloaded build cannot satisfy while requiring Device integrity. Switching the Partner development app's provider may reject older clients using its former provider; other app registrations are unaffected. Rollback: restore this exact app's prior Fraud Defense provider and one-hour TTL; keep the project API enabled unless its other consumers are reviewed and the owner separately approves disabling it. No live setting was changed. Firebase's documented Play Integrity setup and sideload verdict recommendations are at [the Android Play Integrity guide](https://firebase.google.com/docs/app-check/android/play-integrity-provider); callable verification fields are described in [App Check Cloud Functions metrics](https://firebase.google.com/docs/app-check/monitor-functions-metrics).

No sign-in or Retry was initiated during this investigation. The prior CLI HTTP 403 reads remain un-retried under the same principal. Overall Phase 3 remains **BLOCKED — NOT READY FOR OWNER ACCEPTANCE**. The 9 December 2026 Firebase dependency re-audit remains scheduled.

## Latest live acceptance run — 5 December 2026

This run inspected the actual checkout at 938c741e9361f97688370c3971f5a2794eb76645, not the previously reported 8d394490c16326d04f19b1672cbcc54d8dd3987a. The checkout already contained a local Gradle comment change and an untracked passenger-key diagnostic; both were preserved. This run made no Firebase configuration, Rules, IAM, billing, deployment or operational-data writes.

| Acceptance area | Result | Evidence |
|---|---|---|
| Cloud Functions | **PASS** | Explicit treep-c0e36 inventory returned 47 Gen 2 functions, all ACTIVE in asia-southeast1. |
| Firestore composite indexes | **PASS** | The live inventory returned 14 indexes; all 14 were READY, matching the 14 local definitions. |
| Pilot configuration | **PASS** | Fresh read-only Firestore reads found all 11 approved locality IDs with canonical names and ACTIVE status, and platformSettings/tripOperations.turnaroundMinutes == 30. All 12 documents had only the expected fields. No writes were made in this run. |
| Hosting | **PARTIAL** | Both supplied Hosting URLs returned HTTP 200. Firebase Hosting site metadata returned HTTP 403, so the deployed target-to-site mapping was not independently read back in this run. |
| Firebase Auth and Android registration | **BLOCKED** | Identity Platform projects.getConfig and Firebase Android app registration reads returned HTTP 403. The Partner dev APK's local Firebase config matches the requested project/package, but remote app registration and current phone-test-entry membership were not independently verified. No phone-auth request or OTP was initiated. |
| App Check configuration | **BLOCKED** | Partner Play Integrity and Admin reCAPTCHA Enterprise per-app configuration reads returned HTTP 403. The Partner build selects Play Integrity locally. The existing authenticated Admin session loaded the protected operator-directory callable and displayed its empty state; the source enforces App Check, so this is runtime evidence for the Admin path, not an independent provider-configuration readback. |
| Firestore and Storage Rules | **PARTIAL** | Rules release metadata returned HTTP 403. Unauthenticated reads to a synthetic user path and Storage probe path were denied with HTTP 403. An unauthenticated listAdminOperators callable request was denied with HTTP 401. These probes do not establish that the deployed Rules release exactly matches the checked-in files. |
| Partner APK | **PASS — build only** | The requested live-development build succeeded at android/app-partner/build/outputs/apk/dev/debug/app-partner-dev-debug.apk. Verified package com.aedev.treep.partner.dev, project treep-c0e36, emulators false, debug App Check false, and a valid v2 APK signature. The configured Android provider is Play Integrity. |
| Physical Partner app | **BLOCKED** | The connected Samsung SM-A366B / Android 17 already had the dev package in Android user 0. The APK was updated in place without clearing app data and launched. Android UI hierarchy capture failed, leaving the restored account and screen unverified. No app data was cleared and no managed-profile policy was bypassed. |
| Super Admin live workspace | **PARTIAL** | The existing authorized Super Admin session restored. The Operations oversight page loaded an empty operator directory (“No operators found”). The page remained usable at 1280×900 and 390×844. No operator, vehicle, driver, route, trip or audit row was available to validate; no passenger details appeared. |
| Signed-in Partner operations | **NOT TESTED** | No test operator was present in the observed Admin directory. The owner chose creation through Partner onboarding and Super Admin verification, but the workflow could not proceed without verified test identity/config access and native UI control. No synthetic operational record was created. |
| Booking, scheduling and lifecycle | **NOT TESTED** | No route or trip was created. Fare snapshots, 12-seat inventory, turnaround conflict, capacity rejection, cancellations, metrics, manifest privacy, driver access, concurrency, idempotency, audit events and reservation release have no live results. Expected values remain expectations only. |
| Screenshots and synthetic-data inventory | **NOT TESTED / NONE CREATED** | No sanitized screenshot was captured. No operator, vehicle, driver, route, trip, booking or upload was intentionally created through a test flow. Because the existing app was launched but its restored session could not be inspected, background identity/profile activity and existing local app state remain unverified. The wider live operational inventory was not enumerated. |

The only available CLI principal received HTTP 403 for Auth config, app registration, App Check provider configuration and Rules release metadata. No same-read retry was made and no IAM change is authorized. Overall Phase 3 status is **BLOCKED — NOT READY FOR OWNER ACCEPTANCE**. Do not convert the successful build, function count, config readback, HTTP 200s or unauthenticated denials into a claim that the signed-in Partner acceptance passed. The 9 December 2026 Firebase dependency re-audit remains scheduled.

Authorized by the owner on 5 December 2026. Local repository changes, emulator testing, builds, documentation, connected Android testing with synthetic data, screenshots and local commits are authorized. The owner later authorized deployment of the updated Cloud Functions, Firestore and Storage Rules, Firestore indexes and Hosting to `treep-c0e36`, followed by live testing. The owner confirmed the fictional Auth test entry and that the verification code will be entered privately. IAM, billing, Authentication or App Check setting changes, Git push and Google Play publishing remain outside that authorization.

## Current closeout — 5 December 2026

Validated implementation checkpoint: `d8242c0`; this closeout also fixes the invalid placeholder API key in the Partner emulator build. The documentation closeout is committed separately.

Phase 2.1 remains completed by owner acceptance. Phase 3 implementation and local validation are complete, but the signed-in Partner operational walkthrough is still open. The owner-approved synthetic route is Sablayan → Santa Cruz → Mamburao with fares of PHP 150, PHP 100 and PHP 250 for the three forward pairs; these are acceptance values, not commercial fares. The owner authorized live deployment and testing and confirmed the fictional Auth test entry. Deployment succeeded. **Phase 3 is not yet ready for owner acceptance.** Do not infer commercial route coverage, travel times, ferry schedules or operator coverage from the locality catalog.

| Gate | Current result |
|---|---|
| Super Admin browser after the mobile-label fix | **Pass.** `./gradlew testFirebaseAdminBrowser` passed on the compiled Admin app. Desktop and mobile oversight, operator directory and scoped records, audit history, protected access and verification review, responsive layouts, accessibility checks and browser error checks passed. |
| Connected Android suites | **Pass: 27/27.** Identity 11/11, Passenger 6/6 and Partner 10/10 on the attached device using the `demo-treep` emulators. |
| Partner operational callable coverage | **Pass for synthetic backend workflows only.** Vehicle registration, driver eligibility, assignments, route templates/fare validation, trip publication and schedule contention, 30-minute turnaround, manual booking capacity and cancellation, manifests, dashboard metrics and role boundaries passed their local suites. These suites use synthetic operator and route fixtures. The connected Partner tests do not exercise a signed-in operational UI-to-callable journey. |
| Pilot locality and turnaround artifact | **Pass locally and live.** The 11 approved Occidental Mindoro locality records and `turnaroundMinutes: 30` passed two local emulator readbacks. After separate owner approval, the same 12 configuration documents were written to live `treep-c0e36` and all 12 were read back successfully. |
| Live Firebase deployment | **Pass.** The owner-authorized deploy to `treep-c0e36` completed for Functions, Firestore rules and indexes, Storage rules, and both Hosting targets. Live inventory contains 47 deployed functions; the sole local-only export is the emulator-only expiry callable. Both Hosting sites returned HTTP 200. |
| Cloud Functions readback | **Pass.** All 47 deployed functions are Gen 2 in `asia-southeast1`, runtime `nodejs22`, 256 MiB, 60-second timeout and max 2 instances. The local-only expiry callable is absent as expected. |
| Firestore indexes | **Pass.** The live index inventory contains 14 composite indexes; all are `READY`. |
| Firestore/Storage Rules and Hosting metadata readback | **Partial.** The deployment command completed successfully and both Hosting sites return HTTP 200. Direct Rules-release and Hosting-release metadata reads returned HTTP 403; no retry was made. Exact release IDs were not independently read back. |
| Live pilot configuration | **Pass.** The owner approved an exact configuration-only write. Eleven `serviceLocalities` documents and `platformSettings/tripOperations.turnaroundMinutes: 30` were merge-upserted in `treep-c0e36` / `(default)` and all 12 documents were read back successfully. No operational records were written. |
| Partner live configuration and App Check | **Pass for build configuration.** The APK targets `treep-c0e36`, package `com.aedev.treep.partner.dev`, emulators are disabled, and the debug App Check provider is disabled, selecting Play Integrity. Runtime token issuance and protected-callable acceptance remain unverified. |
| Live signed-in operational walkthrough | **Open.** The owner approved the fictional phone test and will enter the configured code privately. The owner has been asked to open the rebuilt live APK through the authorized work-profile route; a signed-in dashboard result has not yet been reported. No live operational records or permission changes have been made. |
| Local signed-in UI walkthrough | **Open.** It was not completed. The local emulator path was stopped after the owner directed that acceptance continue against live Firebase only. No further local operational testing is authorized in this continuation. |
| Phase 3 emulator suites | **Pass: 7/7.** `testFirebaseOperations`, `testFirebaseRoutes`, `testFirebaseTrips`, `testFirebaseManualBookings`, `testFirebaseManifests`, `testFirebasePartnerDashboard` and `testFirebaseAdminOperations` each passed on `demo-treep`. Turnaround publication and contention assertions passed. |
| Identity and Firestore/Storage Rules regressions | **Pass: 7/7.** `testFirebaseRegressions` passed after the Phase 3 emulator tasks. Functions TypeScript compilation and domain tests passed 2/2. |
| Android JVM and builds | Identity, Firebase and Design System JVM tests passed 24/24 at the previous unchanged code checkpoint. The current Passenger and Partner dev debug APKs and all three connected-test APKs were rebuilt for this closeout; paths are listed below. |

The initial aggregate run exposed parallel emulator port contention between `testFirebaseRegressions` and Phase 3 suites. The Gradle task now runs regressions after the Phase 3 emulator tasks. The ordered aggregate rerun completed successfully in 8m 46s. The initial failed aggregate result is superseded by that successful run.

The ignored `build/reports/firebase/operations.xml` predates this run and is not used as current evidence. The current `testFirebaseOperations` task output reported one passing suite group.

### Current artifacts

- Approved pilot data: [`config/pilot/occidental-mindoro.json`](../config/pilot/occidental-mindoro.json)
- Emulator-only idempotent applier: [`scripts/pilot/apply-approved-config.mjs`](../scripts/pilot/apply-approved-config.mjs)
- Passenger dev debug APK: `android/app-passenger/build/outputs/apk/dev/debug/app-passenger-dev-debug.apk`
- Partner dev debug APK (rebuilt with live Firebase configuration): `android/app-partner/build/outputs/apk/dev/debug/app-partner-dev-debug.apk`
- Passenger connected-test APK: `android/app-passenger/build/outputs/apk/androidTest/dev/debug/app-passenger-dev-debug-androidTest.apk`
- Partner connected-test APK: `android/app-partner/build/outputs/apk/androidTest/dev/debug/app-partner-dev-debug-androidTest.apk`
- Identity connected-test APK: `core/identity/build/outputs/apk/androidTest/debug/identity-debug-androidTest.apk`
- Fresh sanitized Admin desktop screenshot: [`docs/screenshots/phase-3-acceptance/admin-operations-desktop.png`](screenshots/phase-3-acceptance/admin-operations-desktop.png)
- Fresh sanitized Admin mobile screenshot: [`docs/screenshots/phase-3-acceptance/admin-operations-mobile.png`](screenshots/phase-3-acceptance/admin-operations-mobile.png)

The Partner screenshot test ran on the device, but ADB could not retrieve its app-cache files from the managed work profile. The profile denied shell access. This did not affect the connected test results. The Admin screenshots are fresh and sanitized.

### Production and deployment status

The live deployment changed only the authorized Functions, Firestore and Storage Rules, Firestore indexes and Hosting resources. No live operational data, IAM, billing, Authentication or App Check settings were changed. No push or Play publishing occurred. Production readiness remains a separate review: retain the scheduled Firebase dependency re-audit on or after 9 December 2026 and the previously recorded App Check, infrastructure and legal/privacy/retention obligations. The local pilot applier remains emulator-only.

### Live Firestore configuration readback

The owner separately approved a configuration-only write in `treep-c0e36` / `(default)`. The approved 11 `serviceLocalities/{id}` records from [`config/pilot/occidental-mindoro.json`](../config/pilot/occidental-mindoro.json) were merge-upserted with only `name` and `status: "ACTIVE"`; `platformSettings/tripOperations` was merge-upserted with `turnaroundMinutes: 30`. All 11 expected locality IDs/names/statuses and the turnaround field matched on readback (12 writes, 12 reads). No deletes, other collection writes, trips, vehicles, drivers, bookings or audit records were created.

Any live operational records require a separate, exact owner approval after the signed-in account and operator status are checked read-only. No role grants, verification approvals or permission changes are authorized by the configuration approval.

The historical checkpoint sections below are superseded by these results. Phase 3 must not be marked accepted on behalf of the owner.

## Historical vehicle validation checkpoint

Vehicle save confirmation is localized in English and Filipino. The integration suite now covers canonical duplicate plates, identifier changes, explicit deactivation and unverified or suspended owners. Partner dev debug assembly, Identity and Firebase JVM test tasks, Functions compilation and both domain tests passed. The emulator suite stopped before executing tests. Firebase CLI 15.37.0 requires Firestore v1.22.0. The IDE sees that JAR in the owner cache, but the shell cannot access the file or resolve Google Storage. The IDE Gradle runner subsequently passed the vehicle, driver and assignment suite against `demo-treep`.

## Historical first batch — vehicles

- Callable vehicle registration, edits, status changes and paginated lists use existing approved operator ownership and auditable, revision-checked Firestore transactions. The Partner app exposes the localized flow through its workspace.
- Passenger and Partner `assembleDevDebug` passed. Functions TypeScript compilation and 2 existing domain tests passed. The new vehicle integration test passes syntax checking.
- The `demo-treep` smoke test stopped before executing any tests. This shell cannot resolve `storage.googleapis.com` to fetch Firestore emulator v1.22.0. Run the vehicle integration test with Auth, Firestore and Functions emulators once the JAR is available to the runner.
- Vehicle plates are immutable registration identifiers. The initial Android workspace uses the approved owner membership returned by the existing membership lookup.

For each batch, record domain and UI changes, actual verification, unresolved issues and a local commit. Phase 4 requires separate direction.
