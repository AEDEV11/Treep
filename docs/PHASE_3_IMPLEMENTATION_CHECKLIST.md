# Phase 3 implementation checklist

Authorized by the owner on 5 December 2026. Phase 3 local implementation, emulator testing, builds, documentation and local commits are authorized. Live deployment, live data mutations, IAM, billing, security enforcement, Git push and Google Play publishing require separate approval.

- [x] Initial operational architecture and Firestore data contracts published in [the data contract](PHASE_3_DATA_CONTRACTS.md)
- [x] Vehicle registration and management implemented and validated in the emulator. English and Filipino resources compile.
- [x] Driver directory, operational status and fleet membership safeguards implemented. Driver operations passed emulator validation.
- [x] Driver–vehicle assignment lifecycle implemented. Concurrency, idempotency, history and role isolation passed emulator validation.
- [x] Route templates and centavo fares implemented and validated with synthetic canonical localities. Pilot locality catalog remains an owner input.
- [x] Trip creation, scheduling, publication and cancellation implemented. Driver and vehicle calendar conflicts, registered capacity and turnaround configuration passed emulator validation.
- [x] Transactional whole-trip capacity management implemented and validated under concurrent manual booking requests.
- [x] Manual passenger bookings without platform booking fees validated in the emulator.
- [x] Passenger manifests implemented and emulator-validated for approved owners and eligible assigned drivers.
- [x] Partner operational dashboard implemented with scoped, emulator-validated metrics and configuration alerts.
- [x] Super Admin operational oversight implemented. Current validation results are recorded below.
- [ ] Complete the browser, emulator and connected Android acceptance gates.
- [ ] Validate the owner-approved pilot configuration and prepare the environment-specific artifact.
- [ ] Present Phase 3 as ready for owner acceptance once the open gates pass.

## Final validation checkpoint — 5 December 2026

Implementation HEAD under review is `0789df93f12f4c23da713f3ad15c9ecabb0f962d`. The validation worktree also contained a pre-existing Partner Gradle change and an untracked owner diagnostic. Both were preserved. Phase 2.1 remains completed by owner acceptance.

| Gate | Observed result |
|---|---|
| Cloud Functions unit tests | Functions compiled and 2 passed. |
| Web builds | Admin and Public passed. Public prerendered four pages and the 404. Admin emitted Vite's existing bundle-size advisory. |
| Public browser, development server | 18 passed, 1 Hosting-only skip. The screenshot-only case was excluded to preserve existing review images. The IDE Gradle runner could access installed Chromium after the shell runner failed to find it. |
| Public browser, compiled Hosting | 19 passed, including the compiled enhancements case, navigation, legal pages, responsive layouts and the browser console check. |
| Compiled Admin browser | The initial `demo-treep` run passed all 47 logged checkpoints, including sign-in and session restoration, verification queue, operational oversight, dashboard loading and error handling, responsive views and no unexpected browser errors. Review of the synthetic mobile capture revealed an incorrect audit column label. The CSS correction and browser assertion are in place. The production build and script syntax check passed. The IDE runner timed out on the post-correction attempts without producing a fresh result. The browser assertion remains unverified. |
| Phase 2 integration and Firestore/Storage Rules | 7 passed on `demo-treep`, comprising the identity and verification integration journey and six rules tests. |
| Phase 3 emulator integration | 7 passed, 0 failed, 0 skipped on `demo-treep`. Covered vehicle, driver and assignment operations, routes, trips, manual bookings, manifests, the Partner dashboard and Super Admin oversight. |
| Security and concurrency | Phase 3 tests passed tenant and role isolation, stale claims, direct client access denial, private-field exclusions, revision and assignment races, shared driver and vehicle calendar contention, and transactional capacity contention and release. Phase 3 ran without the Functions debugger's serialized execution mode. |
| Android JVM | 24 passed, 0 failed, 0 skipped across Identity (17), Firebase (4) and Design System (3), from the Gradle JUnit reports. |
| Android builds | Passenger and Partner dev, staging and prod debug builds succeeded. Both dev instrumentation APKs and the Identity debug instrumentation APK assembled. The dev build task explicitly selected emulator routing. |
| Android connected UI and Partner workflows | The shell's `adb devices -l` listed zero devices after USB debugging was enabled. The IDE connected run also returned no result before timing out. Connected execution and the synthetic Partner device walkthrough remain open. |
| Pilot configuration | The approved catalog, route scope, turnaround duration and target environment remain unrecorded. See the [configuration contract](PHASE_3_DATA_CONTRACTS.md#pilot-configuration-review). |

APK paths are relative to the repository root. The app builds use `android/app-passenger/build/outputs/apk/{dev,staging,prod}/debug/app-passenger-{dev,staging,prod}-debug.apk` and `android/app-partner/build/outputs/apk/{dev,staging,prod}/debug/app-partner-{dev,staging,prod}-debug.apk` with matching flavor names in folder and filename. The app instrumentation paths are `android/app-{passenger,partner}/build/outputs/apk/androidTest/dev/debug/app-{passenger,partner}-dev-debug-androidTest.apk` with matching app names. The Identity instrumentation APK is `core/identity/build/outputs/apk/androidTest/debug/identity-debug-androidTest.apk`.

The initial Admin browser run saved synthetic [desktop](../build/reports/firebase/admin-operations-desktop.png) and [mobile](../build/reports/firebase/admin-operations-mobile.png) oversight screenshots locally. The mobile image shows the label defect that prompted the correction. Current Android screenshots are pending.

Phase 3 is **pending validation and pilot configuration**. Deployment readiness remains open. All new Firebase test activity is scoped to `demo-treep`.

## Historical vehicle validation checkpoint

Vehicle save confirmation is localized in English and Filipino. The integration suite now covers canonical duplicate plates, identifier changes, explicit deactivation and unverified or suspended owners. Partner dev debug assembly, Identity and Firebase JVM test tasks, Functions compilation and both domain tests passed. The emulator suite stopped before executing tests. Firebase CLI 15.37.0 requires Firestore v1.22.0. The IDE sees that JAR in the owner cache, but the shell cannot access the file or resolve Google Storage. The IDE Gradle runner subsequently passed the vehicle, driver and assignment suite against `demo-treep`.

## Historical first batch — vehicles

- Callable vehicle registration, edits, status changes and paginated lists use existing approved operator ownership and auditable, revision-checked Firestore transactions. The Partner app exposes the localized flow through its workspace.
- Passenger and Partner `assembleDevDebug` passed. Functions TypeScript compilation and 2 existing domain tests passed. The new vehicle integration test passes syntax checking.
- The `demo-treep` smoke test stopped before executing any tests. This shell cannot resolve `storage.googleapis.com` to fetch Firestore emulator v1.22.0. Run the vehicle integration test with Auth, Firestore and Functions emulators once the JAR is available to the runner.
- Vehicle plates are immutable registration identifiers. The initial Android workspace uses the approved owner membership returned by the existing membership lookup.

For each batch, record domain and UI changes, actual verification, unresolved issues and a local commit. Phase 4 requires separate direction.
