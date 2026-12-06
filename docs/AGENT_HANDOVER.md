# Agent Handover

## Latest continuation — 6 December 2026

The authorized Super Admin session restored on the custom Admin domain. Only the exact synthetic request was opened and approved at revision 1 with a test-only reason; Admin recorded the transition and updated queue counts. The blank-reason guard was verified. Private document preview returned a generic error; the uploaded watermarked fixture remains quarantined and malware is not scanned. No unrelated record was opened or changed.

ADB now detects a device, but the foreground is the default-user launcher and the approved work-profile Partner workspace is not accessible. Do not operate the default-user app; continue Partner vehicle/driver/route work only after the owner opens the work-profile app and leaves its workspace visible. Do not publish any trip while passenger-discovery exclusion is unproven. The request, operator, document and audit history remain retained. No direct Firestore mutation, Rules/IAM change, deployment or cleanup was performed. Admin deployment remains pending current-release reconciliation and exact artifact-specific dependency-risk acceptance. Phase 3 remains blocked; Phase 4 has not started. See [the acceptance matrix](PHASE_3_ACCEPTANCE_MATRIX.md) and [checklist](PHASE_3_IMPLEMENTATION_CHECKLIST.md).

## Admin Hosting preflight — 6 December 2026

Fresh Firebase Console release history supersedes the prior current-version snapshot: Admin site `treep-c0e36-admin` is on version `06892f0128921c61`, release `1796528461597000` (11:41 Asia/Manila). Both Admin domains return HTTP 200; the Firebase domain shows sign-in and no Firebase configuration error. A Google sign-in attempt in the Codex in-app browser failed at Firebase App Check/reCAPTCHA with HTTP 403 before protected reads. No review decision or deployment was made. The owner’s authorized browser sign-in is required to continue live review.

The exact local candidate still matches the approved 16-file / 892,435-byte manifest. Recalculation confirms registered Firebase project/app settings, exact registered reCAPTCHA site key, and emulator routing off; static scan found no private credential values or synthetic document. Admin and dependency source are unchanged since the build; HEAD is `08d1d1c`, with the prior `379aaf5` to `08d1d1c` delta limited to docs. Fresh audits remain root 20 (6 high, 14 moderate), production-only 4 high gRPC-chain rows, Functions 0. These are unchanged but unresolved; separate artifact-specific risk acceptance is still a precondition to deployment.

Firebase Console lists the last previously verified working Admin version `7e3035d4f2999005`, release `1796268066596000`, as Deployed. It passed both-domain sign-in, protected dashboard reads, and session/logout checks on 3 December. Use its documented clone-to-live command only if needed and verify both domains plus protected reads after rollback. Do not treat current `06892f0128921c61` as the approved candidate or assume it was deployed by this agent.

## 6 December 2026 owner-assisted live continuation

Current `main` HEAD at start was `379aaf5`. Owner work remains preserved, including staged and unstaged Partner UI edits, Android/localization/design-system edits, the untracked passenger-key diagnostic, synthetic PDFs under `output/pdf/`, and owner-edited Phase 2.2 screenshots. Do not rerun screenshot capture or stage/commit screenshot files.

The owner completed the approved fictional phone challenge privately in the Partner work profile. Sanitized Cloud Run logs showed 21 callable requests with valid Auth and valid App Check. One normal app-flow synthetic independent-driver request was created, updated twice, documented, and submitted. At the submission checkpoint, request `kqLi5K4r3VLuNdbdHyLV` / operator `MZ9mzpkH3qgXojRJ1REz` were `SUBMITTED`; the authorized Super Admin later approved the request, as recorded in the latest continuation above. The operator post-approval status was not independently read; document `ec5aa642-082f-4046-92b1-b203cc5f9dff` remains `QUARANTINED`. Do not expose applicant PII or bypass the normal Admin review path.

The deployed Admin site at version `e3792a8d6a06d3a0` renders a missing-Firebase-configuration error. The corrected local live-development candidate matches registered Firebase and reCAPTCHA values in memory and passes Chromium desktop/mobile rendering. Local OAuth/App Check prevented sign-in; Firefox/WebKit executables are unavailable. Candidate manifest: 16 files, 892,435 bytes, SHA-256 `32b00805ec812311548da80601670743cb5503ea79cfe56c1ed049a9a5729342`. Exact deployment scope and rollback are in the acceptance matrix. Do not deploy until separate owner approval.

No Admin review decision had yet occurred at that submission checkpoint; the later approval is recorded above. No vehicle, membership, assignment, route, trip, booking, real SMS, payment, IAM/Rules change, destructive cleanup, or Phase 4 implementation occurred. Passenger discovery isolation remains unproven, so do not publish a test trip. Rules release reads returned 403 and were not retried. Preserve the 9 December dependency re-audit.

## Phase 3 audit checkpoint — 6 December 2026

Current `main` started at `e3c93be`; [Phase 3 acceptance matrix](PHASE_3_ACCEPTANCE_MATRIX.md) traces gates A–M. The owner now confirms Partner App Check works, superseding the historical blocker description below as a report of current user experience. Fresh sanitized Auth/App Check callable evidence, deployed configuration readback, and complete live operational acceptance remain unavailable: the local Firebase CLI has no authorized account. Do not change the working provider configuration. No new live authentication, write, APK installation, deployment, or IAM change occurred in this audit. Before any operational write, confirm the exact synthetic identities/records, passenger isolation, cost, and cleanup with the owner. Current working-tree Android aggregate assembly/test/lint and Admin/Public builds passed; Functions domain tests passed 2/2. Public Playwright could not launch its 20 cases because Chromium 1255 is absent and the download failed DNS resolution. Phase 3 remains BLOCKED; Phase 4 has not begun. Preserve the accepted refactoring, current uncommitted Partner UI work, and the 9 December dependency re-audit.

## Owner acceptance and next action — 5 December 2026

Comprehensive refactoring is **COMPLETED BY OWNER ACCEPTANCE** at `main` / `3c0cfec`, including `c17bccf`. Independent gates: Public browser 20/20, shared JVM 24/24, Functions domain 2/2. Engineering validation remains PARTIAL; connected Partner UID tests, APK update compatibility, authenticated live workflows, staging/production Google Services and clean-CI validation, and full warning inventory are outstanding. Accepted lint debt: Passenger GradleDependency 1 and ObsoleteSdkInt 1; Partner PluralsCandidate 10 and ObsoleteSdkInt 1. Preserve owner Gradle comments, identity UI edits, five screenshot edits, and the untracked passenger-key script. Builds previously verified with separate working-tree edits are not pure-HEAD installation candidates. Phase 3 is BLOCKED by Partner App Check; no release is authorized. Next owner action: provide read-only Console access or sanitized readbacks of exact Partner dev App Check registration, Play Console linkage/API, signing certificate registration, and the 15:37–15:52 HKT SetIamPolicy audit entries; then separately approve any exact remediation. Keep the 9 December dependency re-audit.


Updated: 2026-12-05

## Independent post-refactor verification — 5 December 2026

Independent review of the completed refactoring (`68a6ac9..ec7c1d0`) confirmed Clean Architecture boundaries, Firebase-neutral identity domain contracts, Hilt and Play Integrity initialization ordering, absence of debug App Check code/dependencies, and zero changes to Cloud Functions, Firestore/Storage schemas and Security Rules, or callable contracts. One Batch 5 regression was identified and fixed in local commit `c17bccf`: `PartnerAccessViewModel` and `PartnerNavigation` now scope operational access state and in-flight load generations to `session.user?.uid` and clear stale state on sign-out or UID switch, covered by `PartnerAccessViewModelTest.kt`. The same commit replaced `mutableStateOf(0L)` with `mutableLongStateOf(0L)` in `VehicleManagementScreen.kt`, resolving Partner's `AutoboxingStateCreation` lint hint.

Isolated clean Git worktrees at committed `HEAD` (`c17bccf`) independently passed `npm run test:functions:unit` (2/2), `npm run build:web` (Admin max chunk 387.49 kB, Public max chunk 210.59 kB + 4 prerendered routes + `404.html`), the 20-test Public Playwright browser regression suite (**20/20 passed in 27.1s** on Chromium 1255 against a loopback static preview with `firebase.json` rewrites/headers), and `--configure-on-demand` `:core:*` Android unit tests, Android test compilation, and `:core:identity:lintDebug` (0 issues). Clean-worktree `:android:app-*` tasks stop at Gradle configuration because `create("dev") { require(...) }` eagerly checks gitignored `src/dev/google-services.json`; working-tree Partner rebuild/lint after `c17bccf` passed with **0 errors, 11 warnings (10 `PluralsCandidate`, 1 `ObsoleteSdkInt`), 0 hints** (Passenger unchanged at **0 errors, 2 warnings, 0 hints**) and rebuilt Partner `devDebug` APK SHA-256 `0cf89c5b5b04346d84bc654f2c115f67ee250a3cbff30f599ff3b69d5f8d8334` (`apksigner` v2 verified, all packaged Firebase resources matched in memory).

Preserve the two owner Gradle comments, the two separate `:core:identity` UI edits, the pre-existing unstaged `docs/screenshots/phase-2.2/*.png` modifications, and untracked `scripts/live-development/check-passenger-key.mjs`. Refactoring implementation is **COMPLETE** (ready for owner acceptance); engineering validation is **PARTIAL** (all offline/static + Public browser gates passed; emulator/connected/live gates excluded); Phase 3 live operational acceptance remains **BLOCKED** by the separate Partner App Check provider mismatch. Keep the 9 December 2026 Firebase dependency re-audit scheduled.

## Refactoring closeout — 5 December 2026

The final cleanup removed the unused debug and release `DevelopmentAppCheck.kt` definitions, the sole `firebase-appcheck-debug` dependency and its version-catalog alias. Current Android install configurations no longer pass obsolete Firebase project/debug-provider properties. Firebase bootstrap still initializes the Google Services default app and installs Play Integrity. Code commits: `e654391` removes the obsolete App Check implementation; `06519a8` adds explicit no-backup rules to clear Android lint warnings while preserving `allowBackup=false`. No Firebase Console settings, app registrations, enforcement settings, or backend contracts changed; the Partner App Check rejection remains a separate Phase 3 blocker.

The refactor diff from `45f4548` through `8752a79` spans 69 files across ten commits; Cloud Functions, Firestore Rules, and Storage Rules are unchanged in that range. Fresh `npm run build:web` passed Admin/Public TypeScript and Vite; Public prerender emitted four routes and 404, Admin's largest JS chunk is 387.49 kB, and Public's is 210.59 kB. Firebase/identity/design-system JVM tests passed 4/4, 17/17, and 3/3. Both dev APKs, both Android test APKs, both dev lint tasks, and both app unit-test Gradle tasks completed in Android Studio; the app tasks have no JVM tests. Fresh lint reports: Passenger 2 warnings (GradleDependency 1, ObsoleteSdkInt 1); Partner 11 (PluralsCandidate 10, ObsoleteSdkInt 1) and 1 hint (AutoboxingStateCreation), zero errors. The APK metadata, packaged Firebase resource matches, signatures, certificate fingerprints and SHA-256 hashes are recorded in `CODE_REFACTORING_REPORT.md`. The 20 Public Playwright cases stopped before execution because Chromium revision 1255 is absent; the supported installer failed `EAI_AGAIN` resolving `cdn.playwright.dev`. Engineering validation is PARTIAL and live operational acceptance is NOT COMPLETE; Phase 3 remains blocked by Partner App Check. No device install, live auth, emulator acceptance, Firebase write, deployment, or push occurred.

Preserve the two owner Gradle suppression comments, the two separate identity UI edits, and untracked `scripts/live-development/check-passenger-key.mjs`; none are staged for the refactor commits. Keep the 9 December 2026 Firebase dependency re-audit scheduled.

## Historical refactoring continuation checkpoint — superseded by closeout above

The authorized refactoring task started from `main` at `45f4548` (`refactor(android): simplify Firebase configuration with Google Services`), not the older revisions in the historical acceptance notes below. Batch 3 shared Android architecture work is implemented and validated: identity JVM tests 17/17, Android test source compilation passed, and `core:identity:lintDebug` passed with 0 errors and 0 warnings. Commit `c781d51` records that work. Batch 4 split Passenger hosting, navigation/auth, workspace, and profile/access UI; dev APK and Android test APK assembly and lint passed. Batch 5 split Partner hosting, navigation, operational destinations, workspace, and onboarding presentation, and added typed verification/membership access models with a focused repository and StateFlow state holder. Partner dev APK assembly, Android test APK assembly, the unit-test task (0 JVM tests present), and lint passed. Commit `3cf88df` records Batch 5. Batch 6 committed as `e651377`: Admin web now composes focused session/auth, dashboard, queue, review, operations, and repository modules. `OPENSSL_CONF=/dev/null npm run build` passed TypeScript and Vite (2,244 modules); B8 lazy-loaded the Admin app and Firebase runtime to remove the 500 kB chunk advisory; the latest largest emitted chunk is 387.49 kB. `git diff --check` passed. The Admin package has no offline component test script, and its emulator/live E2E scripts were not run. No Firebase operation or server-contract change occurred. Batch 7 committed as `0ae8ed8`: Public home sections, route metadata, not-found view, and shared layout components were split into focused modules. TypeScript/Vite and prerender passed for four routes plus 404. The 20-test local Playwright suite could not launch without Chromium, and the download failed DNS resolution. Batch 8 code commit `acd0465` applies the Admin startup chunk fix. Android dev APK/test APK assembly, lint, shared JVM tests (24 passed), Admin/Public production builds, and Public prerender passed. One full-scope cleanup remains: `developmentAppCheckFactory()` has no call sites and `firebase-appcheck-debug` is unused outside its declaration, but the source files/dependency were retained because the IDE tools do not expose file deletion and shell-based file edits are prohibited. No App Check setting changed. Current generated Passenger APK/test APK are 22,956,107/1,139,269 bytes; Partner APK/test APK are 24,246,701/1,138,724 bytes. Public browser tests did not run because Chromium could not be started; the download failed DNS. Preserve the modified Passenger and Partner Gradle files, the two separate identity UI edits, and the untracked passenger-key diagnostic. Phase 3 remains blocked; keep the 9 December 2026 dependency re-audit scheduled and APK update compatibility deferred.

## Current owner-assisted continuation — 5 December 2026

The latest continuation starts from `609fa0bcb9f23e3cfbdc2e4a10834474da442b6e`. The owner completed Partner authentication using the approved synthetic identity. The app showed a protected-action denial, then the owner signed out to the Welcome screen. Do not retry or start another sign-in until the denial is diagnosed.

The focused investigation was performed at Git HEAD `9c5be3918ba5add49f0bab265389c69141af209b` on `main`; the repository was 36 commits ahead of `origin/main`.

The exact Firebase Android app is `1:385697829243:android:ac8b353703052c6ecfadde` (`com.aedev.treep.partner.dev`). App Check lists Fraud Defense/reCAPTCHA Enterprise as the active provider with a configured key and one-hour TTL (key omitted), while the native client uses Play Integrity. Cloud Logs Explorer was scoped to `ensureuserprofile`, `asia-southeast1`, the callable verification log type, and 15:15–15:35 HKT. It confirmed Auth `VALID`, App Check `INVALID`, and token decode error `app-check/invalid-argument`. The broader request-log view showed HTTP 401 POSTs to this callable in the same window; a narrower request-log query timed out, so no exact status-to-verification-event match is claimed. This is a pre-handler rejection, so that invocation did not run the profile transaction; there is no handler-level Functions `HttpsError` for it. Existing identity profile records remain unread because the only available principal had a prior Firestore HTTP 403 and the owner has no alternative authorized account. The startup path awaits `ensureUserProfile` before `getPolicyDocuments`, so the latter was not reached for this failure.

The Play Integrity API is disabled. The current browser identity reached Play Console account signup, leaving existing Play Console linkage unverified; do not create a developer account. The ADB-sideloaded APK signer matches the SHA displayed in the PI form, but PI is not listed as registered. Firebase General has no SHA certificate entry. The PI form displayed PLAY_RECOGNIZED on, LICENSED off, and no explicit device-integrity requirement; effective saved settings are unknown. The likely configuration mismatch is confirmed, while the exact malformed-token origin is not isolated.

Proposed dev-only correction, pending explicit owner approval: switch only this Partner development app from Fraud Defense to Play Integrity, link its existing Play Console listing to `treep-c0e36`, enable the Play Integrity API, register the matching signer SHA, and set PLAY_RECOGNIZED off, LICENSED off, minimum integrity to Device integrity for this sideloaded build. Keep App Check enforcement and the one-hour TTL. Leave Admin web, Passenger, production, IAM, and Rules unchanged. Restore the prior Fraud Defense provider and TTL on this app to roll back; keep the shared Cloud API enabled unless its consumers are reviewed. No Firebase settings changed, and no sign-in/Retry was initiated during this diagnosis.

Separate audit follow-up: Logs Explorer displayed multiple `SetIamPolicy` entries between about 15:37 and 15:52 HKT. This investigation made no IAM changes; the owner is unsure whether they initiated the entries and will review. Do not infer intent or modify IAM based on this observation.

The local Android patch committed as `6852af7` adds sanitized callable/category diagnostics and separate English/Filipino profile-setup and policy-load messages; no build or tests were run. This was HEAD before the documentation commit. Phase 3 remains **BLOCKED — NOT READY FOR OWNER ACCEPTANCE**. Preserve owner changes `android/app-partner/build.gradle.kts` and `scripts/live-development/check-passenger-key.mjs`. Keep the 9 December 2026 dependency re-audit scheduled.

The CLI identity's earlier HTTP 403 reads remain un-retried. Do not change IAM, App Check enforcement, Auth, Rules, or credentials. Preserve owner changes `android/app-partner/build.gradle.kts` and `scripts/live-development/check-passenger-key.mjs`. Phase 3 is **BLOCKED — NOT READY FOR OWNER ACCEPTANCE**; all operator and operational workflows remain untested. Keep the 9 December 2026 dependency re-audit scheduled.

## Latest live acceptance handoff — 5 December 2026

The actual repository revision at validation start was 938c741e9361f97688370c3971f5a2794eb76645, not the reported 8d394490c16326d04f19b1672cbcc54d8dd3987a. Preserve the existing local Gradle comment change and untracked scripts/live-development/check-passenger-key.mjs. No implementation or Firebase configuration changes were made in this acceptance attempt.

The explicit live reads confirmed 47 active Gen 2 Functions, 14/14 ready composite indexes, all 11 approved active locality records and the 30-minute turnaround. Both Hosting URLs returned HTTP 200. Auth config, Firebase Android app registration, Android and web App Check provider config, Rules release metadata and Hosting site metadata returned HTTP 403 for the only available CLI principal. Do not repeat those same reads under that principal and do not change IAM.

The requested Partner live APK built and passed v2 signature verification. It is configured for treep-c0e36, package com.aedev.treep.partner.dev, emulators off, debug App Check off, and Play Integrity selected. The package was already installed in Android user 0 on Samsung SM-A366B / Android 17; the APK was updated in place without clearing app data and launched. UI hierarchy capture failed, so the existing session and account could not be identified. No phone authentication was started and no OTP was requested or read.

The existing authorized Super Admin session loaded the Operations oversight directory, which showed no operators. The owner chose to create the synthetic operator through the normal Partner onboarding and Admin verification flow, but no account or operational records were created. The run did not verify any signed-in Partner callable, routes, fares, trips, bookings, seats, reservations, manifests, driver scope, audit rows or cancellation lifecycle. No screenshots were captured. The run created no Firebase documents, Storage objects or other synthetic records.

Overall status: **BLOCKED — NOT READY FOR OWNER ACCEPTANCE**. No operational record or Storage object was created through a test flow. Because the existing Partner app was launched without an inspectable restored session, any background identity/profile activity remains unverified. Continue only after an already-authorized identity can read the required Auth/App Check/Rules settings and the native device workflow can be safely driven or observed. Keep the existing 9 December 2026 Firebase dependency re-audit.

## Phase 3 final acceptance closeout — 5 December 2026

The validated implementation checkpoint is `d8242c0`. The owner authorized live deployment and testing for Phase 3; deployment completed from this checkout. No Git push or Android publishing occurred.

Phase 2.1 remains **COMPLETED BY OWNER ACCEPTANCE**. Phase 3 implementation and local validation are complete, but the live signed-in Partner operational walkthrough remains open. The owner approved the synthetic Sablayan → Santa Cruz → Mamburao route and PHP 150 / PHP 100 / PHP 250 forward fares for acceptance; they are not commercial fares. The live deployment to `treep-c0e36` succeeded for Functions, Firestore and Storage Rules, indexes, and Hosting. Both Hosting sites returned HTTP 200 and 47 deployable functions are listed. **Phase 3 is not yet ready for owner acceptance.** The approved Occidental Mindoro catalog defines eligible locations only; do not infer other routes, fares, travel times, ferry schedules or operator coverage.

The Super Admin post-fix browser suite passed. Connected Identity, Passenger and Partner suites passed 11/11, 6/6 and 10/10. Seven Phase 3 callable suites, seven Identity/Rules regressions and two Functions domain tests passed against `demo-treep`. The 11-locality, 30-minute pilot artifact was applied and read back twice in the Firestore Emulator. The aggregate emulator run now schedules regressions after the Phase 3 tasks to avoid port contention. The final signed-in operational walkthrough was not completed locally; the owner has directed continuation against live Firebase only.

Fresh Admin screenshots and app/test APK paths are in the [closeout checklist](PHASE_3_IMPLEMENTATION_CHECKLIST.md). The live Partner APK has been rebuilt with Play Integrity selected; runtime token issuance and protected-callable acceptance remain unverified. The owner confirms the fictional Auth entry is approved and will enter the code privately; a signed-in dashboard result has not yet been reported. The approved live Firestore configuration was applied and read back: 11 locality documents plus the 30-minute turnaround setting, 12 writes and 12 reads total. No operational records were written. Rules-release and Hosting-release metadata reads returned HTTP 403, so do not retry them under the same principal without resolving authorization. The scheduled 9 December 2026 Firebase dependency re-audit and other production-readiness obligations remain separate.

The pilot artifact is [`config/pilot/occidental-mindoro.json`](../config/pilot/occidental-mindoro.json); its guarded, emulator-only applier is [`scripts/pilot/apply-approved-config.mjs`](../scripts/pilot/apply-approved-config.mjs). The owner has confirmed the Auth test entry and authorized profile path. Continue by validating the signed-in account/operator status read-only. Before any operational write, present the exact test records and obtain separate approval. Do not grant roles, approve verification applications, create trips, or write other live operational data before that approval.

The checkpoint and Phase 3 entries below are historical. The checklist and this dated section govern current status.

## Historical checkpoint — before Phase 3 final closeout

Phase 2.1 is **COMPLETED BY OWNER ACCEPTANCE** as of 5 December 2026. The owner confirmed successful manual live authentication. This is owner-confirmed evidence. Provider-specific coverage and independent device evidence are recorded only where separately documented. Preserve the existing phone OTP, Google, reCAPTCHA, Play Integrity and App Check implementation. Reopen authentication only for an evidenced regression.

Dependency advisories, App Check and infrastructure readiness, and legal, privacy and retention obligations remain open as separate production-readiness items. Phase 3 local implementation, emulator testing, builds, documentation and local commits are authorized. Live deployment, live data mutations, IAM, billing, security enforcement, Git push and Google Play publishing require separate approval. Follow [the Phase 3 checklist](PHASE_3_IMPLEMENTATION_CHECKLIST.md). The continuation notes below are historical.

## Historical Phase 3 validation before final closeout

The pre-closeout status and evidence below are superseded. Use the current [Phase 3 checklist](PHASE_3_IMPLEMENTATION_CHECKLIST.md) for validation results, APK paths and the remaining route-scope gate.

## Phase 3 Super Admin operations checkpoint

The Super Admin web workspace exposes a read-only operator directory and scoped vehicle, driver, route, trip and audit pages. The authorization test passed against `demo-treep`, including verification-staff denial, stale role-version denial, scoped audit ordering and private-field exclusion. Admin and Public web builds passed. `testFirebaseAdminBrowser` returned exit 1 on its first run. Subsequent IDE Gradle calls timed out, including a separate attempt to stage the emulator cache. The Public browser suite stopped at launch because the IDE terminal could not see the installed Playwright Chromium cache. No screenshot from the new oversight view was produced.

Next rerun `testFirebaseAdminBrowser`, the Public Playwright suite without the screenshot-capture case, `testFirebaseRegressions`, and connected Android UI tests when the respective runner and device are available. Pilot locality catalog data and an approved turnaround value remain environment inputs. Keep live deployment and Phase 4 outside this batch.

## Phase 3 Partner dashboard checkpoint

Partner owners see registered vehicles, active drivers, upcoming scheduled and published trips, confirmed passenger bookings and available seats. The summary provides missing-setup messages and a refresh action. The values come from the authorized operator's data. `testFirebasePartnerDashboard` and the Partner dev APK passed in Android Studio. The next batch is read-only Super Admin oversight.

## Phase 3 passenger manifest checkpoint

The Partner Trips screen includes a manifest for authorized owners and the current assigned driver. Driver access requires an active account, approved operator, active membership with `assigned_trips:view`, and a matching active assignment. The manifest omits passenger contacts and financial data and does not expose cancelled passenger details to drivers.

`testFirebaseManifests` and the Partner dev debug APK passed in Android Studio. Emulator checks cover scope isolation, minimal fields, cancelled details, and denied access after suspension, assignment ending or membership revocation. Its JUnit report is `build/reports/firebase/manifests.xml`. Next replace the Partner workspace placeholder with scoped aggregate metrics, then use the existing Super Admin role for read-only operational oversight.

## Phase 3 manual bookings and inventory checkpoint

The Partner trip screen opens manual bookings for one operator trip. An approved owner can save or cancel a party and edit its contact, pickup/drop-off and number of seats. The published trip fare pair determines the centavo amount and the platform fee is zero. The booking and seat counters share one transaction. Trip cancellation continues to require cancelling currently allocated bookings first.

`testFirebaseManualBookings` and Partner dev, staging and prod debug builds passed through Android Studio. The test verified competing requests, capacity restoration, duplicate and stale request handling, scoped permissions, and zero fee. Its report is `build/reports/firebase/manual-bookings.xml`. Next implement the trip manifest callable and Partner view for the owner and the currently assigned, active driver, with only the trip's necessary passenger fields.

## Phase 3 trip scheduling checkpoint

The owner approved the registered vehicle capacity as the limit and required explicit turnaround configuration. The Partner workspace implements draft editing, publication and cancellation. Publication requires an active route revision and assignment, protects driver and plate calendars across operators, and initializes whole-trip counters. Only local synthetic test configuration was added during test execution. No live configuration was changed.

`testFirebaseTrips` passed in Android Studio, including cross-operator vehicle and driver conflicts with distinct counterpart resources, turnaround enforcement across UTC day boundaries, and reservation release on cancellation. Partner dev, staging and prod debug APK builds passed. The JUnit report is `build/reports/firebase/trips.xml`. Next implement manual bookings and transactional seat deltas against the published trip document, including idempotency, booking revisions, whole-trip capacity, fare snapshots and zero platform fees. Then add the authorized manifest.

## Phase 3 route and fare checkpoint

The Partner workspace exposes route templates and explicit pickup/drop-off centavo fares for ordered canonical localities. The operative geography is the server-owned `serviceLocalities` catalog. The repository documents the locality and fare requirements but contains no approved pilot locality catalog. The local test suite creates synthetic catalog entries. Functions TypeScript, both domain tests, the Partner dev APK and the Partner Android instrumentation APK compiled. The focused `testFirebaseRoutes` Gradle task passed with one passing suite assertion group. A combined parallel run timed out, so route tests use their own emulator task. The task writes a JUnit report to `build/reports/firebase/routes.xml`.

Next is trip scheduling. Use the existing approved trip transitions, an active route and assignment, PHP centavo fare snapshots, Asia/Manila input and UTC intervals, and shared driver UID and plate calendars. The documented turnaround buffer is configuration, and pilot values are not recorded. Preserve local implementation and avoid publishing against real pilot data before those inputs are approved.

## Phase 3 driver–vehicle assignment checkpoint

Partner owners can create and end assignments from the workspace. Assigned drivers can read their own assignment history. The assignment transaction disallows a second active link for either participant inside the same operator. The paired records must be unlinked before vehicle or driver deactivation or membership revocation. Existing historical assignments stay available.

Android Studio's Gradle runner passed `:android:app-partner:assembleDevDebug testFirebaseOperations`, including Functions TypeScript compilation, both domain tests, and the vehicle, driver, and assignment emulator test. The installed host cache was available through this runner. `testFirebaseRegressions`, Partner staging debug and Partner prod debug builds also passed. Device UI validation remains open. Run `testFirebaseOperations` from Android Studio's Gradle runner or from the repository wrapper. The task compiles Functions and runs the local `demo-treep` vehicle, driver and assignment suite. The equivalent direct shell command remains below. The next batch is reusable route templates with ordered canonical localities and an operator-entered centavo fare matrix. The pilot locality catalog and supported service coverage were not found in the repository.

## Historical Phase 3 driver directory checkpoint

The Partner Drivers screen lists the independent operator's own driver record or the fleet owner's assigned drivers. It shows membership and assignment eligibility and supports activation/deactivation without deleting membership history. Driver changes use existing canonical memberships and a transaction-scoped owner check. The existing invitation and membership revocation callables use the same owner check. Driver tests are in the Phase 3 vehicle integration file and remain pending on the emulator. Functions compilation, both domain tests, both JVM tasks and all six dev/staging/prod debug APK builds passed. ADB reported no connected device.

From the Fedora host terminal in the repository, run:
```bash
npm run test:functions:unit
./node_modules/.bin/firebase setup:emulators:firestore --project demo-treep
FUNCTIONS_DISCOVERY_TIMEOUT=60 ./node_modules/.bin/firebase emulators:exec --project demo-treep --only auth,firestore,functions "node --test tests/firebase/phase3.vehicles.test.mjs"
```

Then run the Phase 2 invitation and Rules regressions with `npm run test:emulators` and continue with driver/vehicle assignments. Future assignment transactions must check current user, membership, driver status and vehicle state. No assignments are created by this batch.

## Historical Phase 3 vehicle validation checkpoint

Vehicle save confirmation is localized in English and Filipino. The integration suite now covers canonical duplicate plates, identifier changes, explicit deactivation and unverified or suspended owners. Partner dev debug assembly, Identity and Firebase JVM test tasks, Functions compilation and both domain tests passed. The emulator suite stopped before executing tests. Firebase CLI 15.37.0 requires Firestore v1.22.0. The IDE sees that JAR in the owner cache, but the shell cannot access the file or resolve Google Storage. The next action is to run the vehicle suite from the owner terminal, then verify the driver directory and membership changes.

## Historical Phase 3 first batch — vehicles

The initial data contract and vehicle backend and Android UI are implemented. Both dev APK builds, Functions compilation and existing domain tests passed. Vehicle-specific emulator evidence is pending because this shell cannot download the Firestore emulator JAR. Resume against `demo-treep` with [the vehicle test](../tests/firebase/phase3.vehicles.test.mjs), then continue with driver and fleet workflows. Existing owner changes outside this batch remain in the working tree.

## Historical phone authentication continuation from 7007c9f — 5 December 2026

- Owner approved the two development package key corrections, PH SMS policy correction and official Android reCAPTCHA phone verification. Historical statements requiring approval for the two scoped corrections are superseded.
- The shared native flow distinguishes verification progress, supports cancellation and retry, and ignores callbacks after OTP entry starts. Automatic credential use checks cancellation, Activity lifetime and the initiating account for linking or reauthentication. The resend cooldown survives recreation and changing the number in the same screen. The separate reCAPTCHA Android SDK is deferred to the Enterprise rollout.
- Continuation started at `b94f6cb`. The IDE file reader can read both the Fedora Java 25 `conf` symlink path and its package-owned target, while the agent shell cannot. Gradle 9.9.3 is cached, and running its wrapper on complete Azul Java 21 still selects the repository's Java 25 daemon and fails before tasks. No system JDK repair is indicated by this comparison. Run the matrix in a Fedora terminal or IDE context with a complete Java 25 daemon.
- The emulator artifact endpoint `storage.googleapis.com` cannot resolve in the agent shell. Resume the existing `demo-treep` suite from a network context that can fetch the emulator JAR. Reauthenticate project-authorized CLI accounts and reconnect the Samsung before the approved cloud reads and per-persona testing.

The Android patch was committed at `81d5ed1` after 17 Identity and 4 Firebase JVM tests passed, identity instrumentation compiled, and all six variant APKs were rebuilt. The Android Studio tool response timed out after 300 seconds, while the host Gradle build continued producing the fresh reports and artifacts below. The on-device instrumentation test and live flows still require an attached Samsung. The host IDE can see the cached Firestore and Storage emulator JARs, while the agent shell cannot see them or resolve the download host. Run the existing `npm run test:emulators` from the Fedora host against `demo-treep`.

Fresh artifact timestamps are on 4 December UTC (5 December in Manila). The four debug app APKs and instrumentation APK use signing certificate SHA-1 `585b6483fcedceacb41512a16ac6ae88fd4da62e` and SHA-256 `82e2689d84d62bbbaa2176ecd1573e2b9c3cabbf29e295631490f3b58022c899`. Production release artifacts are unsigned. Both dev APKs have emulator routing disabled and include the Firebase browser callback activity.

| Package | Build time (UTC) | APK SHA-256 |
|---|---|---|
| `com.aedev.treep.core.identity.test` | 17:45:48 | `e88f27ffa7833536c19cba667eb6937360c9c69f6e59aad3eff4b014b318f173` |
| `com.aedev.treep.dev` | 17:46:50 | `cf24a1798861bb0727c91973f1af108cddc782bc35a0fe307191eacbe4500034` |
| `com.aedev.treep.staging` | 17:46:51 | `73c796b30ee228375faafefed31745dff6e5fc4c72a43b89546f3327aa791ed3` |
| `com.aedev.treep` | 17:48:50 | `18156610747472af8470765e47f4a7249814b3387016e00315959c8318ba69a1` |
| `com.aedev.treep.partner.dev` | 17:48:45 | `e40b0c75f18268bde2c8b28282a33e17860464b010551e225ee636075db18427` |
| `com.aedev.treep.partner.staging` | 17:49:06 | `6336e765686f3f135c4a264991c68313977e9e842ce9d0db6d355bb9e6b391ac` |
| `com.aedev.treep.partner` | 17:49:54 | `4aa40a5ddcc34e363da8436fd0c7e9aedb7c9b7b31115d5ad21bb015f8116fd8` |

Reproduction command for a Fedora host or IDE with complete Java 25:

```sh
./gradlew \
  :core:identity:testDebugUnitTest :core:firebase:testDebugUnitTest \
  :core:identity:assembleDebugAndroidTest \
  :android:app-passenger:assembleDevDebug :android:app-passenger:assembleStagingDebug \
  :android:app-passenger:assembleProdRelease :android:app-passenger:signingReport \
  :android:app-partner:assembleDevDebug :android:app-partner:assembleStagingDebug \
  :android:app-partner:assembleProdRelease :android:app-partner:signingReport \
  -PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=false
```

Cached Firebase Auth `25.0.0` includes the SDK's browsable `RecaptchaActivity`. Confirm this activity in the fresh merged manifests and verify hosted browser return separately from fictional OTP and Play Integrity evidence. Both local Firebase dev configs match the intended project and package and select distinct keys.
- This IDE terminal has no authorized Firebase or Google Cloud CLI principal, and ADB reported no attached device. Current key association and fingerprints, SMS regions, Identity Platform subtype, authorized domain, Play Integrity and browser return are pending. Fresh per-persona owner approval is also needed after reconfirming exact fictional entries.
- The last live evidence remains Passenger HTTP 403 and Partner 17006. Track App Check throttle/token parsing independently. See the [acceptance matrix](PHASE_2_1_ACCEPTANCE_MATRIX.md) and [security architecture](SECURITY_ARCHITECTURE.md).
- Partner `17020` follow-up: the workspace APK built about one minute before the reported failure has `FIREBASE_USE_EMULATORS=true` and uses the emulator-only host `10.0.2.2:9099`. This explains the transport failure if that APK was installed on the Samsung. For live development, rebuild and install using `:android:app-partner:installDevDebug -PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=false`. The attempted live assembly stopped at the missing Java 25 `java.security` file. ADB had no connected device for installed-build confirmation or retesting.
- Both existing dev APKs carry the expected package names, and their SHA-1 and SHA-256 match both the local debug keystore and historical Firebase registrations. The current Passenger and Partner dev configurations select distinct API keys. Reconcile each key against the cloud before making the approved corrections.
- Local verification: `git diff --check` passed. Android Studio's Gradle build timed out. Terminal Gradle stopped before tasks because the Java 25 installation could not load `java.security`. New JVM test results, dev/staging/prod APKs, and instrumentation compilation are pending. ADB reported no connected device. `npm run test:emulators` stopped before running tests because the Firestore emulator download was unreachable. The in-memory scan of `firestore-debug.log` found 0 credential-pattern matches.

## Owner decision and live fictional phone-auth status — 4 December 2026

- Continued from owner checkpoint `ee288db`; repository checkpoint at the start of this documentation batch was `e7d05d3`. Read-only access to `treep-c0e36` is verified. Both exact owner-designated fictional phone entries are configured; membership alone was checked in memory. No OTP values were read, stored, or logged.
- The owner separately approved Passenger and Partner phone-auth tests. The owner initiated the Passenger flow on the connected Samsung SM-A366B / Android 17. The sanitized diagnostic confirms an HTTP 403 permission denial. Safe Auth and Firestore lookups previously found no matching Passenger user/profile. Canonical UID, profile/current consent, restored session, logout, and reauthentication remain unverified; the historical deletion-request account was not used.
- The pasted sanitized diagnostic shows project-config retrieval and phone-verification failures with HTTP 403 `Permission denied on the service`. Read-only Cloud API-key metadata shows the Android Firebase key is restricted to `com.aedev.treep.partner.dev`, while Passenger dev uses `com.aedev.treep.dev`; Identity Toolkit and Secure Token are included in the key's API allowlist and enabled. This package restriction mismatch is the strongest cause identified. A separate App Check token request was throttled and used a placeholder; do not bypass App Check. No key restriction was changed.
- The separately approved Partner app's development package and local debug signing certificate match the current Android key restriction. The sanitized Partner log separately reports an App Check token parse failure with a placeholder token; live App Check behavior remains unverified and must not be bypassed.
- The Partner test is separately approved but not complete. Scope is a distinct Auth UID, synthetic profile/current-consent completion, and onboarding access only. Its request reached Firebase Auth but failed with status `17006`: SMS cannot be sent until the `PH` destination region is enabled. No code-entry challenge, user, profile, or onboarding access was reached. Any SMS-region policy change requires separate owner approval; the phone-auth approval is insufficient. No upload, verification submission/review record, role grant, or deletion is authorized.
- The configured fictional entries use Firebase's no-SMS test path. No real SMS was reported as sent. Keep codes private and do not request or record them in chat/logs/screenshots.
- Read-only access assessment: 23 IAM bindings / 24 members and zero public members; all 26 Functions use the default Compute service account; three Storage buckets, UBLA enabled on two, inherited PAP on all, no public ACL/IAM bindings, and no wildcard CORS; billing is linked, budget inventory unavailable, and no Monitoring notification channels listed. No cloud setting changed.
- App Check was not disabled or bypassed. The live development app remains isolated to `treep-c0e36` with emulators disabled; live attestation and provider readiness remain unresolved. Do not use the debug provider to unblock the live test.
- TalkBack-specific implementation, testing, and acceptance are **REMOVED BY OWNER DECISION** for all phases. This is not a pass or deferral and must not be scheduled for a future phase. Preserve standard Android UI behavior, accessibility semantics, localization, and large-text support. Device settings were restored; no further TalkBack testing should be performed.
- No verification record, deletion, deployment, push, publication, or Phase 3 work occurred. Continue within the separate phone-auth approvals and keep Phase 2.1 open.

## Current checkpoint

The current Firebase and owner-decision state is summarized in the preceding section. The checkpoint bullets below preserve prior implementation evidence; dated read-access and phone-auth findings were superseded by the current continuation.

- Repository: `/home/adrielespiritu/Documents/AeDev/Treep`
- Branch: `main`
- Latest auth implementation checkpoint: `3a02eb0` — `fix(identity): preserve explicit auth actions`; latest test-only checkpoint: `200ca2a` — `test(android): align connected UI expectations`. The Admin smoke harness checkpoint is `88fcc63`. Previous Android checkpoints: `6e8af4a` fail-closed identity state; `b30b5e3` phone validation; `2f01aea` unsupported Partner verification type guard; `d6b504a` localization/onboarding validation; Passenger shell `9db1e04`; Partner shell `f0e5fff`; shared identity/onboarding `ff20604`; SDK catalog `a98b05e`; live OAuth config `199aaf2`.
- Resume started from `3b051edbd6b54710d8c8db5debcd0fff96e7d4ba` with a dirty worktree.
- Checkpoints: helper `73d055e`; resume docs `62d409f`; design system `528baeb`; OAuth config `199aaf2`; SDK catalog `a98b05e`; shared identity/onboarding `ff20604`; Partner app `f0e5fff`; Passenger app `9db1e04`; localized error/validation batch `d6b504a`; unsupported type guard `2f01aea`; phone validation `b30b5e3`.
- Owner files that must remain untouched and unstaged: `gradle.properties` (modified) and `gradle/gradle-daemon-jvm.properties` (untracked).
- Preserve all remaining inherited work; do not reset, stash, discard, or overwrite it.

## Previous acceptance checkpoint — 4 December 2026

- This continuation started from a clean worktree at `f1e924e` on `main`. The earlier handover notes about dirty `gradle.properties` and an untracked `gradle/gradle-daemon-jvm.properties` describe an earlier checkpoint; neither file was modified in this continuation. No unrelated owner edits were present or overwritten.
- The Android responsive-label/source-test/screenshot batch is committed locally as `6c5494b` (`fix(android): support large text in localized controls`). The acceptance and owner/security documentation batch is separate; neither commit has been pushed.
- Shared Compose app bars, bottom navigation and primary/outlined/Google buttons now wrap longer labels to two lines at large font sizes. Passenger and Partner instrumentation now covers 1.5× text, minimum 48 dp touch targets, phone-form IME reachability, and focused-field scroll/reachability.
- Physical device: Samsung SM-A366B, Android 17 / API 37, 1080×2340 at density 450. Passenger connected suite: 5 passed, 0 failed, 1 screenshot-only skip; Partner: 9 passed, 0 failed, 1 screenshot-only skip; identity: 10 passed. Passenger/Partner large-text visual cases and each targeted IME test passed. Design-system unit tests passed. XML reports are in their Gradle `build/outputs/androidTest-results/connected` directories.
- Eight synthetic app-only English and Filipino large-text PNGs are under `docs/screenshots/phase-2.1-device/large-text/{en-GB,fil-PH}/`; existing screenshot assets were preserved. App locale/font scale and accessibility settings were restored; device display size and density remain 1080×2340 / 450 dpi. TalkBack-specific acceptance was removed by owner decision.
- Read-only App Check review confirms an unresolved aggregate/app-specific provider mismatch and Android Play Integrity `n/a` / `NO_INTEGRITY`. Auth, Firestore and Storage remain Unenforced; AI Logic and Realtime Database are Off. No setting changed. Headless Admin token retry was not attempted during the prior one-day SDK throttle.
- GCP read-only access remains unavailable under active `adriel.dev.123@gmail.com`; one project read was denied and not retried. Exact owner reauthentication and minimum read permissions are in `PHASE_2_1_OWNER_DECISION_REGISTER.md`. Historical IAM/Storage/billing findings are clearly distinguished from fresh evidence.
- The live fictional Philippine OTP configuration is not compatible with Treep's validator; no number was added and no real SMS was sent. No live Partner write/review/role grant, deletion processing, cloud mutation, publication, push, or Phase 3 work occurred. The historical account deletion request has not been refreshed and remains owner follow-up.
- The [acceptance matrix](PHASE_2_1_ACCEPTANCE_MATRIX.md) and [owner decision register](PHASE_2_1_OWNER_DECISION_REGISTER.md) are the current status/action sources. Phase 2.1 is not accepted. Re-run dependency audits on or after 9 December 2026.

## Earlier owner-gate continuation (superseded) — 4 December 2026

- This continuation recovered clean `main` at `8f22bfd`, two commits ahead of `origin/main`. No owner modifications or screenshot evidence were present or changed. Documentation updates are committed locally in the current checkpoint; no push occurred.
- Safe `gcloud auth list --filter=status:ACTIVE --format='value(account)'` reports `adriel.dev.123@gmail.com`; `gcloud config list --format='get(core.account,core.project)'` reports project `queueease-6f749`. The historical read-only `treep-c0e36` project description was denied under that identity and was not repeated. `npm run firebase:whoami` safely reports the separate Firebase CLI account `aedev98@gmail.com`. The owner register now uses account-neutral `gcloud auth login` steps and lists the minimum read-only permissions by task.
- Current Firebase App Check reads with active CLI 15.34.1 reproduce the aggregate/provider mismatch. Aggregate listing marks all six apps “not configured”; the direct Super Admin provider listing reports reCAPTCHA Enterprise configured, TTL 1 hour, minimum score 0.5. Active CLI source inspection confirms the aggregate uses provider `:batchGet` responses and the per-app command uses `GET`; this establishes divergent paths, not which response is stale or incomplete. The Admin source initializes the configured provider; prior evidence records key match and both Admin domains allowed. Prior interactive protected reads succeeded, while headed and headless automation returned HTTP 403 `PERMISSION_DENIED: App attestation failed`. This supports an automation/browser-attestation hypothesis but does not confirm a cause. API-key/reCAPTCHA restriction readback remains blocked by GCP access. No App Check token request was retried during its one-day throttle, and no setting changed.
- At that historical checkpoint `adb devices -l` was empty and no device preference was changed. The later owner decision removes TalkBack-specific validation from the roadmap; do not schedule it. Do not repeat the previously successful large-text, localization, or keyboard checks unless a future change affects them.
- The owner register now provides canonical `+639XXXXXXXXX` compatibility limits (syntax alone does not prove a number fictional), exact Firebase Console setup, separate Passenger/Partner test-account requirements, an evidence-based App Check read-only investigation, scoped IAM permission bundles, a Partner synthetic lifecycle approval request with expected writes/cost/cleanup and a rejection finish, and an account-deletion decision workflow for owner/Philippine-counsel review. The Partner approval request and test OTP authorization remain outstanding.
- Last known deletion status is the historical 3 December live read: `REQUESTED`, Auth enabled, profile `ACTIVE`; it was not refreshed or processed. No real SMS, live test identity/verification, account deactivation, deletion, cloud mutation, deployment, Git push, publishing, or Phase 3 work occurred. Keep the 9 December 2026 dependency re-audit schedule.

### Exact next actions

1. Reconcile the current Passenger app state/error before continuing under the existing approval; then validate UID/profile/session/logout/reauthentication if sign-in succeeds.
2. Complete the separately approved Partner authentication/profile/onboarding flow only. Do not create a verification record, upload documents, or grant a role.
3. Continue authorized GCP read-only checks and refresh IAM, runtime identity, Storage, App Check, and budget evidence as needed. No cloud mutation is authorized.
4. Owner and qualified Philippine counsel decide the deletion, retention, legal-hold, financial/audit, and notification policy. Do not process the existing request until separate execution approval.
5. On or after 9 December 2026, re-audit root, production-only and Functions dependencies and verify supported upstream fixes before considering changes.

Phase 2.1 remains open. Continue to protect the deployed Super Admin and Public website; do not push, deploy, change cloud settings, process accounts, or begin Phase 3.

## Latest continuation update — 3 December 2026

- Start of this continuation: branch `main`, HEAD `7ab035e` (`docs: record Partner phone validation checkpoint`). The owner changes in `gradle.properties`, untracked `gradle/gradle-daemon-jvm.properties`, and inherited `docs/screenshots/android-redesign/` were preserved and excluded from commits.
- Shared identity review found that unknown/missing Firestore verification status/type fell back to an editable `DRAFT`/`INDEPENDENT_DRIVER`, and OTP automatic verification selected link versus sign-in from the current Firebase user instead of the explicit UI intent. The source batch now rejects unsupported verification values, carries explicit sign-in/link/reauth intent through phone-code request/resend, and fails closed if the original account is missing. Added parser, action-selection, and Compose intent-coverage tests.
- Verification: identity JVM suite 17/17; design-system 3/3; Firebase 4/4. Passenger and Partner dev/staging/prod Android builds succeeded. Passenger, Partner and core identity `devDebug` Android test APKs compiled; connected UI tests did not run. Both live `devDebug` app builds passed with `-PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=true`.
- Regression: `env OPENSSL_CONF=/dev/null npm run test:emulators` passed 7/7 against `demo-treep`; Functions domain unit tests passed 2/2; `npm run build:web` passed; Public Playwright passed 19 with one Hosting-only skip. The Admin compiled-live Chromium smoke passed 1440×900 and 390×844 after changing its navigation wait to `domcontentloaded`; it tested the login screen only and made no App Check request. No credential submission occurred.
- Dependency audit refreshed successfully: root 20 findings (6 high, 14 moderate), production-only 4 high package rows from the same gRPC chain, Functions 0. No dependency or lockfile change was made; retain the 9 December 2026 Firebase re-audit.
- Emulator conditions changed since the previous handover: `/dev/kvm`, Android SDK and Playwright Chromium are present; DNS to npm and Google storage resolves. `adb devices -l` is empty and API 37/API 35 AVD launches crashed in emulator `RenderThread` with SIGSEGV. Firebase CLI `projects:list` can see `treep-c0e36`, but the active gcloud identity receives permission denied for that project. Do not infer a valid GCP role from Firebase CLI visibility.
- Identity source and test changes are committed as `6e8af4a`. The Admin compiled-live smoke wait adjustment is a separate, validated test-harness change in this checkpoint. APK outputs were inspected after the final live dev build; `devDebug` uses the live Firebase selector and debug App Check flag, while staging/production outputs use their normal flavor configuration.
- The follow-up identity checkpoint is `3a02eb0`. Google authentication now always uses the explicit sign-in action instead of implicitly linking whichever account happens to be current. Phone auto-verification checks cancellation specifically, so a late callback from a cancelled request cannot start authentication while a callback after normal `CodeSent` completion can still finish automatically. Failed account-deletion requests now close the confirmation and expose the localized error. Added Compose coverage for the deletion error state. The full Passenger/Partner dev/staging/prod build matrix, both dev Android test APKs, the identity Android test APK and shared JVM suites passed; connected Compose tests remain unexecuted.
- No cloud writes, Hosting/Functions/Rules deployment, real SMS, App Check enforcement change, Git push or Phase 3 work occurred.

### Verified APK outputs

| Variant | Exact repository path | Size | SHA-256 |
|---|---|---:|---|
| Passenger `devDebug` (live config) | `android/app-passenger/build/outputs/apk/dev/debug/app-passenger-dev-debug.apk` | 22,922,683 bytes | `d61bda2245d7a926861605684eea54b87f1f0d9698a44cc3c4d0a119f7fef694` |
| Passenger `stagingDebug` | `android/app-passenger/build/outputs/apk/staging/debug/app-passenger-staging-debug.apk` | 22,922,671 bytes | `3b9a6ba6908e20478081c120d3033a2d5c2cf55a9c4a944fd10dab7509afe884` |
| Passenger `prodDebug` | `android/app-passenger/build/outputs/apk/prod/debug/app-passenger-prod-debug.apk` | 22,922,647 bytes | `e74984ab984e2287d2d649dba71976a6171d30ecd9a19d8de92316c889b25eee` |
| Partner `devDebug` (live config) | `android/app-partner/build/outputs/apk/dev/debug/app-partner-dev-debug.apk` | 22,935,435 bytes | `6628ecd3e53514aa6d25f2ce225d76de6c503ceb27c2c28b52ffe71cbb285ae6` |
| Partner `stagingDebug` | `android/app-partner/build/outputs/apk/staging/debug/app-partner-staging-debug.apk` | 22,935,427 bytes | `5833f295431277a59296dca652e7bfd0f301367ec7c7ba721b2c2218682b629b` |
| Partner `prodDebug` | `android/app-partner/build/outputs/apk/prod/debug/app-partner-prod-debug.apk` | 22,935,407 bytes | `b88686cbe885c7a89076dcc32d85cbcced86ab08d813f562ff9141c860115f93` |

Compiled test APKs: Passenger `android/app-passenger/build/outputs/apk/androidTest/dev/debug/app-passenger-dev-debug-androidTest.apk` (1,156,479 bytes, SHA-256 `01cba5787f4091a02f865419526978d13c837dc59e6225bdd1e885daa19ff383`); Partner `android/app-partner/build/outputs/apk/androidTest/dev/debug/app-partner-dev-debug-androidTest.apk` (1,137,343 bytes, SHA-256 `8959db61e29c5a636f424ab8777337762e23d05e9503bc5b06cb31ce2477d4f4`); shared identity `core/identity/build/outputs/apk/androidTest/debug/identity-debug-androidTest.apk` (23,461,933 bytes, SHA-256 `36457d1ed37299005afcfba2629a27f37fef01fda2d387dff6bf08b02b0c8739`). They compiled; they were not executed on a device.

### Last executed validation commands

- Android unit tests and test APK compile: `./gradlew :core:identity:testDebugUnitTest :core:identity:assembleDebugAndroidTest :android:app-passenger:assembleDevDebugAndroidTest`.
- Latest full Android matrix (live dev selector/debug App Check enabled): `./gradlew :android:app-passenger:assembleDevDebug :android:app-passenger:assembleStagingDebug :android:app-passenger:assembleProdDebug :android:app-passenger:assembleDevDebugAndroidTest :android:app-partner:assembleDevDebug :android:app-partner:assembleStagingDebug :android:app-partner:assembleProdDebug :android:app-partner:assembleDevDebugAndroidTest :core:identity:testDebugUnitTest :core:identity:assembleDebugAndroidTest :core:designsystem:testDebugUnitTest :core:firebase:testDebugUnitTest -PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=true` (BUILD SUCCESSFUL; identity 17/17, design-system 3/3, Firebase 4/4).
- Live Android dev builds: `./gradlew :android:app-passenger:assembleDevDebug :android:app-partner:assembleDevDebug -PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=true`.
- Emulator and Functions: `env OPENSSL_CONF=/dev/null npm run test:emulators` (7/7, `demo-treep` only); `env OPENSSL_CONF=/dev/null npm run test:functions:unit` (2/2).
- Web build and browser regression: `env OPENSSL_CONF=/dev/null npm run build:web`; `env OPENSSL_CONF=/dev/null npm --workspace @treep/public-web run test:e2e` (19 passed, one Hosting-only skip); `env OPENSSL_CONF=/dev/null npm --workspace @treep/admin-web run test:e2e:compiled-live` (Chromium passed at 1440×900 and 390×844).
- Dependency audit: `env OPENSSL_CONF=/dev/null npm audit --json`; `env OPENSSL_CONF=/dev/null npm audit --omit=dev --json`; `env OPENSSL_CONF=/dev/null npm audit --prefix firebase/functions --json`.
- Firebase CLI readbacks `firebase projects:list` and `firebase apps:list ANDROID --project treep-c0e36` succeeded. `gcloud projects describe treep-c0e36` failed because the active gcloud account lacks project access.

The first full Public browser run had one privacy-page visibility timeout; the focused retry and clean full rerun passed. Admin smoke only exercised login rendering and did not request an App Check token or call a protected endpoint. No credential was submitted.

### Exact next action

1. Follow the owner action and approval gates in `PHASE_2_1_OWNER_DECISION_REGISTER.md`; keep all cloud and live-record writes disabled until their exact separate approvals are in hand.
2. After owner-authorized gcloud access is restored, refresh IAM/runtime identities, Storage ACL/CORS/UBLA/PAP/token metadata, and billing budgets/recipients. Do not repeat the denied project read under the same principal.
3. Resolve App Check provider listing and valid-client metrics. Do not retry the throttled headless token request before its SDK retry time or weaken keys/enforcement to satisfy automation.
4. Obtain an owner-selected configured fictional Philippine test number and explicit authorization before any OTP or synthetic Partner live lifecycle. Keep existing deletion request unprocessed pending legal policy and explicit approval.
5. The owner later removed TalkBack-specific validation from the roadmap. Settle legal/retention policy with Philippine counsel, and re-audit dependencies on or after 9 December 2026. Keep Phase 2.1 open; do not start Phase 3.

## Existing implementation at resume

The initial status included inherited changes in:

- Passenger and Partner build configuration, manifests, styles, `MainActivity.kt`, UI instrumentation tests, and drawable/mipmap/night resources.
- `:core:designsystem` build configuration, colors, theme, buttons, tests, previews, components, icons, font assets, and font license.
- `:core:identity` build configuration, auth repository, models, identity/onboarding screens, English and Filipino resources, session tests, and UI instrumentation tests.
- `:core:firebase` and `:core:navigation` build configuration.
- `docs/PROGRESS.md`, `docs/SECURITY_DEPENDENCY_AUDIT.md`, untracked `docs/PHASE_2_1_LIVE_CONTINUATION.md`, and untracked Android redesign screenshots/assets.
- The helper source was modified beyond HEAD and its unit test was untracked. That work was reviewed and checkpointed separately.

These are inherited changes. Stage only files deliberately included in focused commits.

## Earlier resume record (historical; superseded by the latest continuation update)

- Firebase CLI identity helper checkpoint `73d055e`: tests passed 2/2. The helper parses active-account and bullet-list multi-account output, strips terminal controls, validates/deduplicates email addresses, suppresses raw CLI output, rejects JSON/debug invocations, and removes `FIREBASE_TOKEN` from the child environment.
- Shared design system built with `:core:designsystem:assembleDebug`; `:core:designsystem:testDebugUnitTest` passed 3/3.
- `:core:identity:testDebugUnitTest --rerun-tasks` passed 10/10 after adding localized error-resource mapping coverage.
- Passenger and Partner `devDebug` assembly and unit-test tasks succeeded. Neither app has JVM unit-test source files.
- Passenger, Partner and core identity Android test APK assembly tasks succeeded. Connected tests did not run.
- Light and dark Compose previews rendered for the design-system catalog, Passenger home and Partner dashboard. Existing screenshots are under `docs/screenshots/android-redesign/{passenger,partner}/`; sampled home/dashboard/onboarding images were visually reviewed and correspond to synthetic UI test fixtures. No screenshot was recaptured in this resume.
- The approved logo hash `27a4893c8d66018756cb5ef75954a5bc198820f0feaa5c5945b7409f12da9b5a` matches the source asset, branding-package copy and Android design-system copy. Adaptive icon XMLs and light/night window styles exist in both apps.
- Passenger and Partner `devDebug`, `stagingDebug`, and `prodDebug` assembly tasks succeeded. Their dev JVM unit-test tasks also succeeded; no app JVM test source files exist. The Android test APKs for both apps and core identity compiled, but connected tests did not run.
- The requested live development build passed for both apps with `-PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=true`. The app Gradle configuration asserts project `treep-c0e36`, matches the requested application registration, selects the live configuration and enables debug App Check only for this development build. The build files now require the web OAuth client used by Google sign-in; the live builds passed with that check enabled.
- Generated BuildConfig and Google Services JSON contents are hidden by IDE exclusion rules and were not read or printed. `signingReport` tasks succeeded, but Android Studio did not expose SHA-1/SHA-256 values in its result; matching Firebase Console fingerprints remain unverified. APK output directories were likewise hidden by exclusion rules, so no verified APK path is recorded.
- Partner onboarding now displays the backend `requirementsVersion`, explains when no document requirements are configured, and uses the existing English/Filipino upload-success resource. Request-scoped Compose state resets when the active request changes. The two corresponding UI tests are in the Partner Android test APK; they compiled but did not run on a device.
- Passenger Home now explicitly says routes, schedules and seat booking are unavailable in the pre-launch preview. Removed generic pickup/drop-off placeholders and future booking walkthrough copy. English/Filipino strings are aligned; Passenger shell checkpoint is `9db1e04`. The updated navigation/Home test compiled but did not run on a device.
- Passenger and Partner screens compile. Partner app and shared identity code are checkpointed, but complete screen/state review remains open. Existing synthetic rendered screenshots were sampled; connected behavior, actual-device accessibility/IME validation and screenshot recapture remain pending.
- `adb devices -l` returned no attached device. `TreepPhase21Api35` could not start because this host lacks `/dev/kvm`, required by the installed x86_64 image. Connected UI tests and screenshot recapture are blocked by host/device availability.
- Direct shell `./gradlew` cannot start because Java is absent from shell `PATH`; Android Studio's Gradle tool works. Node tests require process-local `OPENSSL_CONF=/dev/null` due a missing shell OpenSSL config file.
- `docs/DESIGN_SYSTEM.md` and `docs/PROGRESS.md` were updated. The shared design-system module and focused docs are committed in `528baeb`; the separate inherited `docs/PROGRESS.md` delta remains uncommitted.
- Additional validation: `env OPENSSL_CONF=/dev/null npm run test:functions:unit` passed 2/2. `env OPENSSL_CONF=/dev/null npm run build:web` built Public and Admin successfully. The Admin `test:e2e:compiled-live` script passed its static artifact assertions and local preview startup, then stopped because Playwright Chromium is not installed; no browser session or credential submission occurred.
- A follow-up `test:phase2` run with `JAVA_HOME=/usr/lib/jvm/java-25-openjdk` reached the Firebase Emulator Suite and confirmed project `demo-treep`, but failed downloading `cloud-firestore-emulator-v1.22.0.jar` because DNS could not resolve `storage.googleapis.com`; no integration or Rules tests ran and no cloud mutation occurred. A fresh `npm audit` attempt failed before results with `EAI_AGAIN registry.npmjs.org`; the existing 20 root / 6 high / 14 moderate, four production gRPC-chain rows, zero Functions findings, and `tar@7.5.24` remain last reported, not newly verified.
- The safe `npm run firebase:whoami` helper currently reports no authorized Firebase CLI account, with no token or configuration values printed. No cloud reads or mutations were performed in this session. `adb devices -l` is empty and `/dev/kvm` is unavailable; connected UI tests and actual device screenshot recapture remain blocked.

- Latest local source batch was committed as `d6b504a`: shared auth/session and upload errors map through English/Filipino resources without exposing raw exception text; Partner onboarding presents inline required-field and stage-specific missing document/declaration/phone guidance. Added `IdentityErrorResourcesTest` and a Partner UI test for inline validation. The identity JVM suite passed 10/10. The final Gradle batch passed identity unit tests, identity Android test APK assembly, Passenger and Partner `devDebug`/`stagingDebug`/`prodDebug` assembly, and both app `devDebug` Android test APK assembly tasks. Connected tests remain unrun.
- The focused state review confirmed server-supported resubmission for `ADDITIONAL_INFORMATION_REQUIRED`, `REJECTED`, and `EXPIRED`. It found that unknown Partner verification types silently defaulted to independent driver; commit `2f01aea` now rejects missing/unsupported types with a localized retry state, rejects assigned-driver as a verification application type, and adds parser coverage to the Partner UI test. Partner `devDebug`, `stagingDebug`, and `prodDebug` assembly, the Partner dev Android test APK, and `testDevDebugUnitTest` succeeded; connected tests remain unrun.
- Further phone-flow review found the onboarding gate checked only for a `+63` prefix. Commit `b30b5e3` uses `PhilippinePhoneNumber.normalize` for full canonical validation and adds an instrumentation case for malformed `+63` input. `:core:identity:testDebugUnitTest` passed 10/10; Partner dev/staging/prod builds and its dev Android test APK built successfully. Connected execution remains blocked by missing device/KVM.
- Final `git diff --check` passed and the official logo source hash still matches `27a4893c8d66018756cb5ef75954a5bc198820f0feaa5c5945b7409f12da9b5a`.

## Earlier next tasks (superseded by the latest continuation update)

1. Continue the focused review of shared account/auth, Partner verification and invitation states using the existing Android implementation and tests; keep Phase 2.1 open until device and emulator acceptance is available.
2. For current cloud read-only assessments, the owner must run `firebase login` locally; the safe identity helper currently reports no authorized account. Do not use JSON login-list diagnostics or expose tokens.
3. Retry the `demo-treep` lifecycle and Rules tests after DNS/network access to `storage.googleapis.com` is restored. Use `JAVA_HOME=/usr/lib/jvm/java-25-openjdk` and include its `bin` directory on `PATH`; the Firebase CLI and Java startup succeeded with this runtime. Install the missing Playwright Chromium executable before retrying the Admin compiled smoke.
4. Revisit connected UI tests, actual screenshot recapture and Firebase signing fingerprint readback when an authorized Android device or accelerated emulator is available. `adb devices -l` is empty and this host has no `/dev/kvm`.

## Protected external state

- Do not deploy or modify the live Super Admin.
- No Hosting/Functions/Rules deployment, live IAM/App Check/billing change, unapproved live data mutation, real SMS, Git push, or Play publishing.
- Keep `gradle.properties` and `gradle/gradle-daemon-jvm.properties` untouched and out of commits.
- Do not begin Phase 3.

## Last-known integration context

- Firebase project: `treep-c0e36`; emulator project: `demo-treep`.
- Last reported Admin Hosting version: `7e3035d4f2999005`; deployed source commit `9749d904fe45931befe048cfea63ad6cf5e99d80`; rollback version `f43ef12088863eaa`.
- `npm run firebase:whoami` now reports a cached Firebase CLI account without exposing its address in this document; `firebase projects:list` showed `treep-c0e36`. This does not establish GCP IAM access. The active gcloud identity was denied by `gcloud projects describe treep-c0e36`; use an owner-authorized identity for IAM, Storage, App Check and billing readbacks.
- Dependency risks and the scheduled 9 December 2026 Firebase SDK re-audit remain documented in `docs/SECURITY_DEPENDENCY_AUDIT.md`.

See `docs/PHASE_2_1_ANDROID_REDESIGN_CHECKLIST.md` for remaining work and verification evidence.

## Final Phase 2.1 validation update — 3 December 2026

- Starting checkpoint: `30d2bde` from the continuation request, with the previously protected owner files/screenshots preserved. The test-only alignment checkpoint at validation start was `200ca2a`; a focused documentation/screenshots commit follows this update.
- Fresh physical-device run on Samsung SM-A366B / Android 17 passed `:core:identity:connectedDebugAndroidTest` **10/10**, Passenger `connectedProdDebugAndroidTest` **4/4**, Partner `connectedProdDebugAndroidTest` **9/9**. Two focused screenshot methods then passed **1/1** each. Production-config tests have empty Firebase settings; no live sign-in or App Check token exchange occurred on the device.
- Device captures: 30 synthetic images, 1080×2340, 15 per app, in `docs/screenshots/phase-2.1-device/{passenger,partner}/`. Inherited `docs/screenshots/android-redesign/` remains untouched. Temporary prod and test APKs used for extraction were uninstalled; the existing Passenger/Partner `.dev` packages remained installed.
- Fresh CLI/config check: development Android package/app IDs and Web OAuth clients match `treep-c0e36`; Firebase SHA readback matches local debug SHA-1 and SHA-256. `signingReport` succeeded. Fresh `appcheck:services:list` reports Auth/Firestore/Storage Unenforced, AI Logic/Realtime Database Off and replay protection Off. App-specific Admin provider query says Enterprise configured (TTL 1h, score 0.5), while aggregate app listing says not configured. A direct headless modular SDK token request returned `appCheck/initial-throttle` with SDK 403 / one-day retry; no token, database call or configuration change.
- Firebase emulators passed **7/7**, Functions domain tests **2/2**, earlier Admin compiled emulator UI suite passed, Public screenshot-preserving browser suite **18 passed / 1 Hosting-only skip**, compiled Admin live smoke passed at 1440×900 and 390×844. Fresh audit remains root **20** (6 high/14 moderate), production-only **4** high gRPC-chain rows and Functions **0**.
- All six app APK outputs were rechecked; sizes and hashes remain in `Verified APK outputs`. Fresh Passenger/Partner `prodDebugAndroidTest` artifacts: 1,156,437 bytes / SHA-256 `e2b804b4e638653ad9fc21b11c27a68708fc8ea986533e595fe286c5ba74a526`; 1,164,571 bytes / SHA-256 `d48202408976569011287beeed40a99b95db1c1d15c85863506efc88b838ed90`.
- Toolchain: Fedora host; Java 25.0.5, Gradle 9.9.3, Node 22.23.1, npm 10.9.8, Firebase CLI 15.34.1, gcloud 594.0.1, Android SDK at `/home/adrielespiritu/Android/Sdk`; `ANDROID_HOME` unset, emulator not on PATH, `/dev/kvm` present, and physical ADB available. DNS resolves for npm/Google Storage.
- Open gates: safe Philippine OTP path, live Partner verification lifecycle, App Check discrepancy/403, fresh GCP IAM/Storage/billing readback, Filipino/large text/IME/insets/accessibility checks, legal/retention decisions, and dependency re-audit on/after 9 December. No cloud mutation, live verification, real SMS, permanent deletion, push, publish or Phase 3 work.
