# Phase 3 implementation checklist

Authorized by the owner on 5 December 2026. Local repository changes, emulator testing, builds, documentation, connected Android testing with synthetic data, screenshots and local commits are authorized. The owner later authorized deployment of the updated Cloud Functions, Firestore and Storage Rules, Firestore indexes and Hosting to `treep-c0e36`, followed by live testing. IAM, billing, Authentication or App Check setting changes, Git push and Google Play publishing remain outside that authorization.

## Current closeout — 5 December 2026

Validated implementation checkpoint: `d8242c0`; this closeout also fixes the invalid placeholder API key in the Partner emulator build. The documentation closeout is committed separately.

Phase 2.1 remains completed by owner acceptance. Phase 3 implementation and local validation are complete, but the signed-in Partner operational walkthrough is still open. The owner-approved synthetic route is Sablayan → Santa Cruz → Mamburao with fares of PHP 150, PHP 100 and PHP 250 for the three forward pairs; these are acceptance values, not commercial fares. The owner subsequently authorized live deployment and testing. Deployment succeeded, but the live phone test could not start: the one authorized read to verify the exact fictional Auth test entry returned HTTP 403. **Phase 3 is not yet ready for owner acceptance.** Do not infer commercial route coverage, travel times, ferry schedules or operator coverage from the locality catalog.

| Gate | Current result |
|---|---|
| Super Admin browser after the mobile-label fix | **Pass.** `./gradlew testFirebaseAdminBrowser` passed on the compiled Admin app. Desktop and mobile oversight, operator directory and scoped records, audit history, protected access and verification review, responsive layouts, accessibility checks and browser error checks passed. |
| Connected Android suites | **Pass: 27/27.** Identity 11/11, Passenger 6/6 and Partner 10/10 on the attached device using the `demo-treep` emulators. |
| Partner operational callable coverage | **Pass for synthetic backend workflows only.** Vehicle registration, driver eligibility, assignments, route templates/fare validation, trip publication and schedule contention, 30-minute turnaround, manual booking capacity and cancellation, manifests, dashboard metrics and role boundaries passed their local suites. These suites use synthetic operator and route fixtures. The connected Partner tests do not exercise a signed-in operational UI-to-callable journey. |
| Pilot locality and turnaround artifact | **Pass.** Exactly 11 approved Occidental Mindoro localities and `turnaroundMinutes: 30` were applied and read back twice against `demo-treep`; the artifact target is metadata only. No live target request or write occurred. |
| Live Firebase deployment | **Pass.** The owner-authorized deploy to `treep-c0e36` completed for Functions, Firestore rules and indexes, Storage rules, and both Hosting targets. Live inventory contains 47 deployed functions; the sole local-only export is the emulator-only expiry callable. Both Hosting sites returned HTTP 200. |
| Live Partner build | **Pass.** `./gradlew :android:app-partner:assembleDevDebug -PtreepFirebaseDevMode=live` succeeded with Play Integrity App Check enabled. The APK was not installed or exercised: ADB was denied shell access to managed work-profile user 150. No device policy was bypassed. |
| Live signed-in operational walkthrough | **Open.** The read-only Identity Platform config check for the designated fictional test entry returned HTTP 403 once; it was not retried under the same principal. No live authentication or operational records were created. The owner must verify the test entry and enter any code privately before this test can continue. |
| Phase 3 emulator suites | **Pass: 7/7.** `testFirebaseOperations`, `testFirebaseRoutes`, `testFirebaseTrips`, `testFirebaseManualBookings`, `testFirebaseManifests`, `testFirebasePartnerDashboard` and `testFirebaseAdminOperations` each passed on `demo-treep`. Turnaround publication and contention assertions passed. |
| Identity and Firestore/Storage Rules regressions | **Pass: 7/7.** `testFirebaseRegressions` passed after the Phase 3 emulator tasks. Functions TypeScript compilation and domain tests passed 2/2. |
| Android JVM and builds | Identity, Firebase and Design System JVM tests passed 24/24 at the previous unchanged code checkpoint. The current Passenger and Partner dev debug APKs and all three connected-test APKs were rebuilt for this closeout; paths are listed below. |

The initial aggregate run exposed parallel emulator port contention between `testFirebaseRegressions` and Phase 3 suites. The Gradle task now runs regressions after the Phase 3 emulator tasks. The ordered aggregate rerun completed successfully in 8m 46s. The initial failed aggregate result is superseded by that successful run.

The ignored `build/reports/firebase/operations.xml` predates this run and is not used as current evidence. The current `testFirebaseOperations` task output reported one passing suite group.

### Current artifacts

- Approved pilot data: [`config/pilot/occidental-mindoro.json`](../config/pilot/occidental-mindoro.json)
- Emulator-only idempotent applier: [`scripts/pilot/apply-approved-config.mjs`](../scripts/pilot/apply-approved-config.mjs)
- Passenger dev debug APK: `android/app-passenger/build/outputs/apk/dev/debug/app-passenger-dev-debug.apk`
- Partner dev debug APK: `android/app-partner/build/outputs/apk/dev/debug/app-partner-dev-debug.apk`
- Passenger connected-test APK: `android/app-passenger/build/outputs/apk/androidTest/dev/debug/app-passenger-dev-debug-androidTest.apk`
- Partner connected-test APK: `android/app-partner/build/outputs/apk/androidTest/dev/debug/app-partner-dev-debug-androidTest.apk`
- Identity connected-test APK: `core/identity/build/outputs/apk/androidTest/debug/identity-debug-androidTest.apk`
- Fresh sanitized Admin desktop screenshot: [`docs/screenshots/phase-3-acceptance/admin-operations-desktop.png`](screenshots/phase-3-acceptance/admin-operations-desktop.png)
- Fresh sanitized Admin mobile screenshot: [`docs/screenshots/phase-3-acceptance/admin-operations-mobile.png`](screenshots/phase-3-acceptance/admin-operations-mobile.png)

The Partner screenshot test ran on the device, but ADB could not retrieve its app-cache files from the managed work profile. The profile denied shell access. This did not affect the connected test results. The Admin screenshots are fresh and sanitized.

### Production and deployment status

The live deployment changed only the authorized Functions, Firestore and Storage Rules, Firestore indexes and Hosting resources. No live operational data, IAM, billing, Authentication or App Check settings were changed. No push or Play publishing occurred. Production readiness remains a separate review: retain the scheduled Firebase dependency re-audit on or after 9 December 2026 and the previously recorded App Check, infrastructure and legal/privacy/retention obligations. The local pilot applier remains emulator-only.

The historical checkpoint sections below are superseded by these results. Phase 3 must not be marked accepted on behalf of the owner.

## Historical vehicle validation checkpoint

Vehicle save confirmation is localized in English and Filipino. The integration suite now covers canonical duplicate plates, identifier changes, explicit deactivation and unverified or suspended owners. Partner dev debug assembly, Identity and Firebase JVM test tasks, Functions compilation and both domain tests passed. The emulator suite stopped before executing tests. Firebase CLI 15.37.0 requires Firestore v1.22.0. The IDE sees that JAR in the owner cache, but the shell cannot access the file or resolve Google Storage. The IDE Gradle runner subsequently passed the vehicle, driver and assignment suite against `demo-treep`.

## Historical first batch — vehicles

- Callable vehicle registration, edits, status changes and paginated lists use existing approved operator ownership and auditable, revision-checked Firestore transactions. The Partner app exposes the localized flow through its workspace.
- Passenger and Partner `assembleDevDebug` passed. Functions TypeScript compilation and 2 existing domain tests passed. The new vehicle integration test passes syntax checking.
- The `demo-treep` smoke test stopped before executing any tests. This shell cannot resolve `storage.googleapis.com` to fetch Firestore emulator v1.22.0. Run the vehicle integration test with Auth, Firestore and Functions emulators once the JAR is available to the runner.
- Vehicle plates are immutable registration identifiers. The initial Android workspace uses the approved owner membership returned by the existing membership lookup.

For each batch, record domain and UI changes, actual verification, unresolved issues and a local commit. Phase 4 requires separate direction.
