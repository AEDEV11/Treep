# Changelog

## 2026-12-06 — Partner UI redesign continuation (incomplete)

- Added guided trip drafts, route and assignment setup, stop reordering, driver confirmation, assignment cards, manual-booking summary, and retained-data refresh feedback.
- Made Trips an in-shell bottom tab with saved form state and removed its duplicate route destination. Organized Profile into compact partner, preference, and account sections; added existing-contract language selection.
- Rendered the synthetic KPI and Profile previews. Partner APK/test APK assembly, Partner/Passenger compilation and lint, shared JVM tasks, and diff check passed. Instrumentation did not execute. The working-tree APK is not installed or approved; screenshots, all-screen/device review, signature/Firebase-resource verification, and focused commits remain open.


## 2026-12-06 — Partner navigation blocker correction

- Confirmed route and assignment destinations already exist with role-scoped access. Fixed the trip draft UX by adding permitted setup/refresh actions and preserving draft state across setup navigation; added English/Filipino strings and focused role/navigation/prerequisite regression test sources.
- Partner dev APK and Android test APK assembled; Kotlin/test-source compilation and lint passed. testDevDebugUnitTest is NO-SOURCE; instrumentation was not run.
- Recorded candidate SHA-256 ec69d18a5a7053d9d77fd7270655f129e787f7bd322adf15a6b40ef99d3ec017, size 23,441,040 bytes, version 1 / 0.1.0, matching signer. Owner subsequently approved the exact hash; candidate remains uninstalled pending owner installation through the normal work-profile path.
- ADB cannot inspect work-profile user 150; no bypass was attempted. No live assignment/route/trip writes, publication, deployment, Rules/App Check change, or Phase 4 work occurred. Phase 3 remains partial/blocked; passenger isolation and Admin preview root cause remain unproven.


## 2026-12-06 — Admin Hosting preflight refreshed

- Firebase Console showed Admin Hosting version `06892f0128921c61` / release `1796528461597000` as current, superseding the prior expected version. Both Admin domains returned HTTP 200; the Firebase domain rendered sign-in.
- In-app Google sign-in failed on App Check/reCAPTCHA HTTP 403 before protected reads. No deployment or Admin review occurred.
- Recalculated the exact approved candidate manifest and repeated root, production-only, and Functions audits. Manifest matches; unresolved dependency results remain unchanged at 20 / 4 / 0.
- Identified version `7e3035d4f2999005` / release `1796268066596000` as the latest previously verified working Admin release and recorded rollback steps. Deployment awaits artifact-specific risk acceptance if still needed.

## 2026-12-06 — Owner-assisted Phase 3 onboarding and Admin blocker

- Completed the approved fictional phone challenge privately in the Partner work profile. Sanitized logs recorded 21 valid Auth + App Check callable requests.
- Created and submitted one synthetic independent-driver application and uploaded one watermarked document through normal Partner flows. Recorded request/operator/document IDs and retained the submitted/quarantined records for owner disposition.
- Confirmed deployed Admin Hosting reports missing Firebase configuration. Built and checked a local Admin-only candidate against the registered Firebase and reCAPTCHA configuration; it is not deployed. Recorded exact deployment target, manifest, and rollback source in the Phase 3 acceptance matrix.
- No Admin review, operational trip/booking, real SMS/payment, cleanup, deployment, or Phase 4 work occurred. Phase 3 remains blocked.

## 2026-12-06 — Phase 3 live read-only continuation

- Recorded fresh Android registration and signing, Partner Play Integrity settings, 47 deployed Functions, 14 READY indexes, 11 active pilot localities, 30-minute turnaround, and Public/Admin Hosting versions. Rules release reads returned 403; live callable acceptance remains unproven.
- Ran the current Public Playwright suite: 19 passed, one configured skip. Its screenshot capture case modified tracked review images, which require owner reconciliation and are excluded from this documentation checkpoint.
- Confirmed installed dev APKs have compatible signers but different hashes from local candidates. No app install, authentication, operational write, deployment or Phase 4 implementation occurred. Phase 3 remains blocked.

## 2026-12-06 — Phase 3 functional audit checkpoint

- Added [Phase 3 acceptance matrix](PHASE_3_ACCEPTANCE_MATRIX.md), tracing client, callable, data, authorization, transactions, evidence, and status for gates A–M. No Phase 3 acceptance or Phase 4 start is claimed.
- Current working-tree Android assembly/test/lint gate, Functions TypeScript/domain tests (2/2), and Admin/Public TypeScript/Vite/prerender passed. Public Playwright 20 cases were blocked before assertions by missing Chromium 1255 and a DNS failure during install.
- Recorded owner-confirmed Partner App Check function separately from unverified sanitized live attestation/callable evidence. No live authentication, operational write, APK installation, deployment, IAM or Rules change occurred. Current Firebase CLI principal is unavailable. Preserve all owner and Partner UI edits and the 9 December dependency re-audit.

## 2026-12-05 — Owner accepts comprehensive refactoring

- Marked Batches 1–8 **COMPLETED BY OWNER ACCEPTANCE** at `main` / `3c0cfec`, including Partner UID-scoping correction `c17bccf`, Google Services migration, dead-code/debug App Check cleanup, and Admin bundle optimization.
- Recorded independent Public browser 20/20, shared JVM 24/24 and Functions domain 2/2 evidence. Engineering validation remains PARTIAL; connected Partner UID tests, APK update compatibility, authenticated live workflows, staging/production Google Services and clean-CI checks, and full warning inventory remain open. Accepted lint debt: Passenger GradleDependency 1 and ObsoleteSdkInt 1; Partner PluralsCandidate 10 and ObsoleteSdkInt 1.
- Phase 3 remains BLOCKED by the separate Partner App Check rejection. Live configuration and SetIamPolicy audit readback require an authorized principal; no Firebase, IAM, deployment, APK installation or operational write was authorized. Keep the 9 December Firebase dependency re-audit.


## 2026-12-05 — Independent post-refactor verification

- Reviewed the full refactoring range (`68a6ac9..ec7c1d0`) across Android, Admin web, Public web, and untouched Firebase backend/Rules. Confirmed backend contracts, schemas, Storage paths, Security Rules, and Play Integrity initialization order remain preserved.
- Fixed one Batch 5 regression (`c17bccf`) where Activity-scoped `PartnerAccessViewModel` retained operational access state across sign-out or UID changes; added `PartnerAccessViewModelTest` and resolved Partner's `AutoboxingStateCreation` lint hint in `VehicleManagementScreen.kt`.
- Verified pure committed `HEAD` (`c17bccf`) in isolated Git worktrees: Functions TypeScript + domain tests passed (2/2), Admin/Public production builds and prerender passed, `--configure-on-demand` `:core:*` builds/JVM tests and `:core:identity:lintDebug` passed (0 issues), and the 20-test Public Playwright browser suite passed **20/20** on Chromium 1255 against an isolated static preview.
- Rebuilt Partner `devDebug` APK (`0cf89c5b5b04346d84bc654f2c115f67ee250a3cbff30f599ff3b69d5f8d8334`), verified v2 signing and packaged Firebase resources in memory, and confirmed fresh Partner lint at 0 errors, 11 warnings, 0 hints (Passenger unchanged at 0 errors, 2 warnings, 0 hints). Preserved all owner working-tree files, the 9 December 2026 dependency re-audit, and the separate Partner App Check Phase 3 blocker.

## 2026-12-05 — Final refactoring cleanup and validation

- Removed the unused Android App Check debug/release factory sources, debug dependency, and version-catalog alias as one cleanup. Removed obsolete Firebase project/debug-provider arguments from current Android install run configurations; Play Integrity initialization and Firebase Console settings are unchanged.
- Added explicit backup/transfer exclusions to match the existing `allowBackup=false` policy in both apps. Adaptive icon resources remain under `mipmap-anydpi-v26`; moving them caused AAPT resource-link failures and was reverted.
- Fresh web TypeScript/Vite builds passed. Admin's largest emitted chunk is 387.49 kB without a Vite size advisory; Public prerender emitted four routes and a 404 page. Firebase/identity/design-system JVM tests passed 4/4, 17/17, and 3/3.
- Public Playwright ran all 20 repository cases against a local production preview; all stopped before browser execution because required Chromium revision 1255 is absent. The supported install failed with `EAI_AGAIN` for `cdn.playwright.dev`.
- Fresh lint reports contain zero errors: Passenger has 2 warnings (GradleDependency 1, ObsoleteSdkInt 1); Partner has 11 warnings (PluralsCandidate 10, ObsoleteSdkInt 1) and 1 hint (AutoboxingStateCreation). Both APKs and Android test APKs assembled; both app lint and unit-test Gradle tasks completed. APK signatures and package-specific Firebase resources were statically verified; paths, hashes, sizes and fingerprints are recorded in `CODE_REFACTORING_REPORT.md`.
- Phase 3 remains blocked by the separate Partner App Check rejection. No live auth, emulator acceptance, Firebase write, deployment, device install, or push occurred. The 9 December 2026 Firebase dependency re-audit remains scheduled.

## 2026-12-05 — Public website refactor (Batch 7)

- Split the home page into topic-focused sections and moved route metadata, the 404 view, and shared Navbar/Footer/BackToTop into dedicated modules.
- Kept legal content and CSS rule order intact; added a stylesheet section index without changing the cascade or removing unverified rules.
- TypeScript/Vite build and prerender passed for four routes plus 404. Playwright's 20-test suite could not launch without Chromium; the browser download failed DNS resolution. Local commit: `0ae8ed8`.

## 2026-12-05 — Super Admin web refactor (Batch 6)

- Split the Admin app's session/auth, authorization, Firebase repository, dashboard, queue, review, and operational responsibilities into focused modules and hooks.
- Preserved protected access, callable contracts, responsive layouts, CSS cascade, stale-session guards, and private-document object URL cleanup.
- TypeScript and Vite production build passed (2,244 modules); the existing 500 kB chunk advisory remains at 778.66 kB (774.94 kB baseline). No emulator/live E2E was run. Local commit: `e651377`.

## 2026-12-05 — Partner Android refactor (Batch 5)

- Reduced Partner `MainActivity.kt` to Android app hosting. Split navigation, operational destinations, workspace, and onboarding presentation into focused files.
- Added a typed access repository for existing verification and membership call responses plus a focused `PartnerAccessViewModel` with immutable `StateFlow` UI state and stale-load protection.
- Preserved existing callable names/contracts and server-owned rules. Dev APK/test APK assembly, the unit-test task (0 JVM tests present), and `lintDevDebug` passed. Local commit: `3cf88df`.

## 2026-12-05 — Passenger Android refactor (Batch 4)

- Reduced Passenger `MainActivity` to application hosting and edge-to-edge setup. Split navigation/auth orchestration, workspace tabs, and profile/access presentations into focused files.
- Preserved existing routes, identity ViewModel workflows, guest browsing, session restoration, photo upload state, settings, and tab restoration. No passenger trip discovery or booking behavior was added.
- Passenger dev APK and Android test APK assembly passed; `lintDevDebug` passed. No device, live Firebase, or emulator flow was run.

## 2026-12-05 — Shared Android architecture refactor (Batch 3)

- Moved identity auth/profile repository and Google identity provider ports into the identity domain boundary; injected error classification and Firebase service availability into session orchestration.
- Removed Firebase `Timestamp` from identity models and convert timestamps at the Firestore adapter. Injected `FirebaseAuth` instead of looking it up globally in the profile repository.
- Kept Firebase registrations, App Check settings, callable contracts, and server behavior unchanged. Identity tests passed 17/17, Android test source compilation passed, and identity lint passed with 0 errors and 0 warnings.
- Batches 4–8 remain authorized and in progress. Phase 3 remains blocked by the separate Partner App Check issue.

## 2026-12-05 — Owner-assisted Partner acceptance continuation (BLOCKED)

- Investigation base: Git HEAD `9c5be3918ba5add49f0bab265389c69141af209b` on `main` (36 commits ahead of `origin/main`).
- Owner confirmed successful authentication using the approved synthetic identity. The Partner app denied the next protected action; the owner signed out and returned to Welcome to Treep. Retry and a second sign-in were not attempted.
- Confirmed App Check rejection for `ensureUserProfile`: Cloud Logs Explorer recorded Auth `VALID`, App Check `INVALID`, and the App Check token decode error `app-check/invalid-argument`. The broader request-log view showed HTTP 401 POSTs in the same window; a narrower request-log query timed out, so the exact status match is unverified. The handler was rejected before its profile transaction; `getPolicyDocuments` was not reached on that failed path.
- Reconciled the exact Partner app: Firebase lists Fraud Defense/reCAPTCHA Enterprise with a configured key and one-hour TTL while the live native client uses Play Integrity. The Play Integrity API is disabled; Play Console linkage is unverified. The ADB-sideloaded signer matches the SHA shown in the PI form, but PI is not registered. Advanced values appear in the form but are not confirmed saved. No Firebase settings were changed.
- Added startup-stage diagnostics with sanitized callable/category logging and English/Filipino profile and policy messages in local commit `6852af7`. No build or tests were run. Identity-scoped records could not be read under the only available principal; pre-existing or earlier-session writes remain unknown.
- Proposed exact dev-only PI registration and sideload settings, pending separate explicit owner approval. No sign-in/Retry was initiated during this investigation. Operator onboarding and operational acceptance remain untested; Phase 3 is blocked. Preserve the 9 December 2026 dependency re-audit and all owner changes.
- Separate read-only note: Logs Explorer showed multiple `SetIamPolicy` entries between about 15:37 and 15:52 HKT. The investigation made no IAM changes; the owner is unsure whether they initiated them and will review. Intent and effects are unverified.

## 2026-12-05 — Phase 3 live acceptance attempt (BLOCKED)

- Validated the actual checkout at 938c741e9361f97688370c3971f5a2794eb76645, not the previously reported HEAD. Preserved existing owner changes.
- Confirmed 47 active Gen 2 Functions, 14/14 ready composite indexes, all 11 approved active localities, the 30-minute turnaround, and HTTP 200 from both Hosting URLs. No Firebase writes or deployment occurred in this run.
- Built and signature-verified the live Partner dev APK. Updated the already-installed app without clearing data and launched it on Samsung SM-A366B / Android 17; native UI capture failed.
- Auth config, Android app registration, App Check provider config, Rules release and Hosting-site metadata returned HTTP 403. Unauthenticated admin callable, Firestore user read and Storage read probes were denied.
- The authorized Super Admin session showed an empty operator directory at desktop and mobile widths. No operational records were intentionally created through a test flow and no screenshots were captured. The launched Partner app's restored session and possible background identity/profile activity remain unverified. Live Partner authentication and every signed-in operational workflow remain untested.
- Phase 3 is not ready for owner acceptance. Retain the 9 December 2026 Firebase dependency re-audit. No IAM, billing, App Check setting, Rules, deployment or Git push change occurred.

## 2026-12-05 — Phase 3 post-deployment verification

- Read back all 47 deployed Gen 2 Functions: `asia-southeast1`, `nodejs22`, 256 MiB, 60-second timeout and max two instances. The local-only expiry callable is absent as expected. Fourteen composite indexes are `READY`.
- Verified the Partner live build uses project `treep-c0e36`, package `com.aedev.treep.partner.dev`, emulators off and debug App Check off (Play Integrity selected). Runtime token issuance remains unverified.
- Initial Firestore live readback found no locality documents and no `platformSettings/tripOperations` document. After separate owner approval, wrote the 11 approved locality documents and `turnaroundMinutes: 30`; all 12 documents matched on readback (12 writes, 12 reads). No live operational records were written.
- Rules-release and Hosting-release metadata reads returned HTTP 403 and were not retried. The prior deployment completed successfully, and both Hosting endpoints return HTTP 200.
- The local signed-in operational walk-through remains incomplete. The owner directed that remaining acceptance continue against live Firebase only; local emulators were stopped. The live signed-in Partner dashboard and runtime App Check remain unverified; the owner will enter the approved code privately. No live OTP was shared with the agent.

## 2026-12-05 — Authorized live Phase 3 deployment and acceptance attempt

- Deployed updated Cloud Functions, Firestore Rules and indexes, Storage Rules, and both Hosting targets to `treep-c0e36`; the Firebase deploy completed successfully. Post-deploy inventory lists 47 deployable functions; the local-only expiry export is emulator-specific. Both Hosting sites returned HTTP 200.
- Built the Partner live-development APK successfully with Play Integrity App Check enabled. The managed work profile denied ADB shell access to user 150, so the APK was not installed or exercised on the handset. No device policy was bypassed.
- The authorized read-only Identity Platform check for the exact fictional test entry returned HTTP 403 and was not retried. No live phone authentication or operational data writes were performed. Signed-in fare, seat, schedule, audit, manifest and driver-permission acceptance remains open.
- Replaced the malformed emulator-only Partner API-key placeholder so Firebase SDK initialization accepts its required API-key format. This does not alter live Firebase configuration.
- Retained the 9 December 2026 Firebase dependency re-audit and all separate production-readiness obligations. No IAM, billing, Auth, App Check setting, Git push, or Android publishing change occurred.

## 2026-12-05 — Phase 3 final acceptance closeout

- Validated implementation checkpoint committed locally as `d8242c0`; this commit records the follow-up documentation and closeout status.
- Added the owner-approved 11-locality Occidental Mindoro artifact, stable locality IDs and the 30-minute turnaround. Added a dry-run-first, emulator-only guarded applier and verified repeat application against `demo-treep`.
- Corrected narrow Admin oversight sizing and validated the post-fix compiled browser suite. Captured fresh sanitized desktop and mobile screenshots.
- Updated Passenger and Partner connected tests to distinguish dev-emulator welcome behavior from missing production configuration. All 27 connected tests passed.
- Added saved turnaround buffer assertions and ordered the aggregate emulator tasks to avoid parallel port contention. Seven Phase 3 suites, seven Identity/Rules regressions and two Functions domain tests passed.
- Phase 3 remains pending a connected signed-in Partner UI-to-callable walkthrough with owner-approved pilot route and fare scope. The locality catalog does not imply direct route coverage. No live Firebase configuration or deployment was changed.

## Historical Phase 3 — Pre-closeout validation checkpoint

- Corrected mobile Admin oversight labels to use the relevant table column and added a browser assertion for the audit record label.
- Recorded build, test and device evidence in the [Phase 3 checklist](PHASE_3_IMPLEMENTATION_CHECKLIST.md).
- Documented the required [pilot configuration inputs](PHASE_3_DATA_CONTRACTS.md#approved-pilot-configuration). Phase 3 acceptance remains pending.

## Phase 3 — Super Admin operations oversight

- Added a protected, read-only operator directory and scoped vehicle, driver, route, trip and audit views.
- Added local browser coverage for the oversight workspace and preserved the existing verification flow.

## Phase 3 — Partner operations summary

- Added backend-derived operational counts and setup alerts to the Partner owner workspace.

## Phase 3 — Passenger manifests

- Added a Partner trip manifest with capacity and minimal passenger details.
- Scoped the assigned driver's trip and manifest reads to their current active assignment. Omitted contact and financial data from manifests.

## Phase 3 — Manual bookings and trip inventory

- Added the localized Partner manual booking flow for recording, editing and cancelling outside reservations.
- Serialized whole-trip inventory adjustments with each booking change. Added idempotency, duplicate passenger checks, server-calculated fares and zero platform fees.

## Phase 3 — Trip scheduling

- Added a localized Partner trip workspace for draft creation, draft editing, publication and cancellation.
- Added transaction-owned schedule reservations for driver UIDs and vehicle plates, route and fare snapshots, and registered-capacity checks. Publication requires an explicit turnaround buffer.

## Phase 3 — Route templates and fares

- Added the Partner route editor for ordered canonical localities, route status, and pickup/drop-off fare pairs in integer centavos.
- Added bounded locality and route lists, transactional revision checks, and synthetic emulator coverage for locality eligibility, fare validation and concurrent edits.

## Phase 3 — Driver and vehicle assignments

- Added scoped Partner assignment lists, creation and end workflows, with English and Filipino strings.
- Added transaction-owned driver and vehicle links, idempotent creation, revision-checked ending, and preserved assignment history.

## Phase 3 — Vehicle and driver management

- Confirmed vehicle saves in English and Filipino and expanded local emulator test coverage for stale changes, canonical plates, deactivation and operator authorization.
- Added the Partner driver directory with operational status and eligibility. Hardened existing fleet invitation and revocation ownership checks and retained canonical membership records.

## 2026-12-05 — Owner accepts Phase 2.1

- Recorded successful live authentication from the owner's manual testing and opened Phase 3 for local implementation.
- Retained open security advisories and production-readiness obligations.

## 2026-12-05 — Phase 2.1 Android phone verification

- Added localized security-verification progress and cancellation for Passenger and Partner, guarded native SDK callbacks, and improved expired-session recovery and resend protection.
- Documented the separate Android reCAPTCHA dependency for an approved future Identity Platform rollout. Native fallback stays in Firebase Auth. Recorded the shell access blocker for Java 25 and the approved scope for key and PH policy correction.
- Validated and committed the Android patch at `81d5ed1`. Both JVM suites passed, identity instrumentation compiled and six APKs were built. Both dev APKs use live Firebase routing and the Firebase-managed browser return activity.

## 2026-12-04 — Owner removes TalkBack-specific roadmap requirements

- Removed TalkBack-specific implementation, testing, and acceptance from Phase 2.1 and every future phase. Status is **REMOVED BY OWNER DECISION**, not passed or deferred.
- Preserved existing standard Android UI behavior, accessibility semantics, localization, and large-text support. Updated the implementation plan, acceptance matrix, owner decision register, Android checklist, progress log, and handover.
- Updated the live-auth record: exact fictional entries are configured, Passenger and Partner tests have separate approvals, Passenger's 403 correlates with the Android API key being restricted to the Partner development package, and Partner Auth returned 17006 because the `PH` SMS region is disabled. App Check token retrieval errors remain separate. No code or cloud setting changed; key and SMS-region changes require separate owner approval.

## 2026-12-04 — Phase 2.1 large-text, locale and IME acceptance

- Shared Compose app bars, bottom navigation and primary/outlined/Google buttons now allow long English and Filipino labels to wrap at large font sizes while keeping button text centered.
- Added connected UI cases for 1.5× text scaling, 48 dp touch targets, Passenger phone-form keyboard reachability, and Partner focused-field scrolling/Continue reachability. Passenger, Partner and identity connected suites passed 5/5, 9/9 and 10/10 respectively, with one screenshot-only skip in each Passenger/Partner suite.
- Captured eight clean synthetic app screenshots at 1.5× font scale in English and Filipino under `docs/screenshots/phase-2.1-device/large-text/`. The later owner decision removes TalkBack-specific acceptance from the roadmap. Updated the acceptance matrix, device checklist, owner decision register, handover, and security/current-status records.
- No Firebase/GCP configuration or live record changed; no SMS, deletion processing, publication, push, or Phase 3 work occurred.

## 2026-12-03 — Phase 2.1 connected validation and acceptance matrix

- Aligned three Android instrumentation assertions with the user-visible localized error and scrollable settings layout (`200ca2a`). Physical Android 17 connected suites passed: identity 10/10, Passenger 4/4, Partner 9/9.
- Captured and reviewed 30 actual synthetic-fixture Android screenshots (15 per app) at `docs/screenshots/phase-2.1-device/`.
- Added a persistent Phase 2.1 acceptance matrix and updated current Android, live-integration, App Check and security evidence. No Firebase resource or live dev-app data was changed.

## 2026-12-03 — Explicit Android auth actions and deletion errors

- Google sign-in now always signs in rather than implicitly linking an existing Firebase account. Phone automatic verification distinguishes a cancelled in-flight request from normal completion, preserving auto-verification after `CodeSent` while ignoring callbacks for a cancelled request and releasing its resend token.
- Failed account-deletion requests now close the confirmation and show the localized error. Added Compose coverage for this failure state. Checkpoint: `3a02eb0`.
- Passenger/Partner dev, staging, and prod builds, live dev builds, identity JVM tests (17/17), design-system tests (3/3), Firebase tests (4/4), and Android test APK compilation passed. Connected UI tests remain unrun because no Android device/working AVD is available; Phase 2.1 remains open.

## 2026-12-03 — Shared identity state review

- Rejected missing or unknown verification statuses and unsupported partner types instead of falling back to editable drafts. Phone OTP now preserves the caller's explicit sign-in, account-link, or reauthentication intent during automatic verification and code entry; link/reauth require the original current account.
- Added parser, phone-action and Compose intent coverage. Identity JVM tests passed 17/17; Passenger/Partner dev, staging and production Android builds and their dev test APKs passed/compiled. Connected UI tests remain unrun because no device is attached and the available API 35/API 37 emulators crash during startup.
- Emulator regression passed 7/7 in `demo-treep`; Functions tests passed 2/2; Public browser tests passed 19 with one Hosting-only skip; the compiled Admin login smoke passed at desktop and mobile sizes. Dependency audits remain at 20 root findings (6 high, 14 moderate), four production gRPC-chain rows and zero Functions findings. No cloud mutation or deployment occurred. Phase 2.1 remains open.

## 2026-12-03 — Admin compiled-live smoke wait

- Updated the compiled Admin browser smoke to wait for `domcontentloaded` instead of full network idle, since optional external App Check/reCAPTCHA traffic can continue after the login view is usable. The Chromium smoke passed render, reload, assets and error checks at 1440×900 and 390×844. It made no App Check request from the login page; protected-call verification remains open.

## 2026-12-03 — Android error handling and onboarding validation

- Localized shared identity/auth/session and upload errors in English and Filipino instead of showing raw exception text. Partner onboarding now shows inline missing-field validation and stage-specific guidance for required documents, declarations and Philippine phone verification.
- Added identity error-resource and Partner onboarding UI coverage. Focused reviews removed the unsupported partner-type fallback and tightened the onboarding phone gate to use the shared Philippine mobile-number validator. Identity JVM tests passed 10/10; Passenger and Partner dev/staging/prod assembly plus their dev Android test APKs and the core identity test APK built successfully. The malformed-phone test compiled but connected tests remain pending device availability.

## 2026-12-03 — Corrected Super Admin deployed to Admin Hosting

- Owner approved corrected commit `9749d904fe45931befe048cfea63ad6cf5e99d80`, exact artifact manifest `90c8f32b690bd9f6b5982781a05bc73a500a091927ab730aa9c49175603d6d36`, and the documented unresolved dependency risks for this deployment only. Rechecked Git, target, last-known-good version, artifact/security scan and compiled Chromium browser gate without rebuilding.
- Deployed only `hosting:admin` to site `treep-c0e36-admin` in project `treep-c0e36`: version `7e3035d4f2999005`, release `1796268066596000`, released `2026-12-03T03:21:06.596Z`. Firebase readback confirms it is active; `f43ef12088863eaa` remains available for rollback. No rollback or other cloud-resource deployment occurred.
- Both Admin domains serve the new assets and pass login render/reload. Interactive authorized sessions passed Google account selection, logout/relogin, protected dashboard and empty queue reads, session restoration, responsive dashboard/queue and mobile navigation. The available unprivileged account was denied on the custom domain. Headless Chromium's reCAPTCHA/App Check exchange returned 403, while interactive protected requests succeeded and browser error logs were clear. No live review mutation was performed; record-dependent queue actions remain untested live.
- Root audit remains 20 findings (6 high, 14 moderate), production-manifest audit four high gRPC-chain rows, Functions audit zero; `tar` and gRPC findings remain unresolved. Phase 2.1 remains open and Phase 3 blocked.

## 2026-12-03 — Corrected Admin production bundle prepared locally

- Reproduced the blank-page crash from the failed compiled artifact and traced `l is not a constructor` to a circular import between generated Firebase vendor chunks, with Firebase Logger used before initialization. Removed the manual Vite vendor-group configuration, restoring a stable compiled bundle without changing Admin behavior or Firebase dependencies.
- Added compiled live-development Chromium smoke checks and a compiled-emulator mode for the full authenticated synthetic Admin UI suite. The corrected compiled preview renders on desktop and mobile without browser exceptions, console errors or failed assets. Dev-server UI, Phase 2 integration, Rules, Functions and bootstrap regression checks pass. Firefox/WebKit and live Google OAuth/App Check remain untested for this local candidate.
- Built a 12-file, 883,836-byte live-development artifact with SHA-256 manifest `90c8f32b690bd9f6b5982781a05bc73a500a091927ab730aa9c49175603d6d36`. Vite's 500 kB chunk advisory returns; unresolved dependency findings are unchanged. The prior release `f43ef12088863eaa` remains live. Fresh owner approval is required before Admin-only deployment; Phase 2.1 remains open and Phase 3 blocked.

## 2026-12-03 — Admin deployment attempt rolled back

- Owner approved the exact `aeb84df` Admin artifact and accepted the documented dependency risks for this Admin-only deployment. Firebase CLI deployed only `hosting:admin` to `treep-c0e36-admin`: version `6dd2f74c843eb331`, release `1796265470058000`, at `2026-12-03T02:37:50.058Z` UTC.
- Live runtime validation found a blank page on the Firebase-hosted Admin URL and `TypeError: l is not a constructor` in `firebase-vendor-Bx0nlMq9.js:1:551`. The new candidate's sign-in, App Check, protected queue, unauthorized-account and responsive flows were not tested after that critical failure. No sensitive live mutation was performed.
- Rolled back to last-known-good version `f43ef12088863eaa` at `2026-12-03T02:40:00.205Z` UTC (release `1796265600205000`). Both Admin domains returned HTTP 200 afterward; the existing authorized session loaded the prior dashboard and empty queue. No backend, Rules, Public Hosting, Auth, IAM, App Check, billing or Android resources changed.
- Phase 2.1 remains open, Phase 3 remains blocked, dependency findings remain unresolved, and a corrected artifact requires new validation and explicit deployment approval.

## 2026-12-03 — Super Admin final validation and security hardening

- Added a loopback-guarded Firebase Emulator + Playwright/axe workflow with synthetic Admin and applicant accounts, synthetic verification records/document, responsive checks, action coverage and screenshot capture. No live identity or document is used.
- Fixed the additional-information callable payload to send `additionalInformation`, added an accessible post-action announcement, restored focus to the drawer opener, marked loading feedback as a status, and corrected the Admin account menu accessible name.
- Preserved drawer focus restoration when review refresh replaces the original queue row, with a stable request-based opener fallback.
- Raised muted Admin text contrast and adjusted queue filters/table layouts for tablet and mobile widths.
- Audited dependencies against parent commit `27260bd`: the same 20 package findings remain (6 high, 14 moderate), none introduced by the redesign. No safe compatible dependency remediation was available; details are in `SECURITY_DEPENDENCY_AUDIT.md`.
- Passed Admin production/live-development builds, Public production/prerender and E2E, Admin emulator UI E2E (dashboard, queue and details at six viewport sizes), Phase 2 integration, Rules, Functions domain tests, trusted bootstrap tests and `git diff --check`.
- Measured the Admin production bundle at 802,729 JS bytes across chunks, largest 202,520 bytes; the parent was 752,997 JS bytes in one chunk. The largest chunk is now below Vite's 500 kB advisory.
- Prepared the Admin-only Hosting plan and verified the current release/rollback version. No Hosting deployment, push, live role grant, or backend/security configuration change was made.

## 2026-12-03 — Treep Super Admin redesign (local review)

- Reworked Admin sign-in and the authenticated workspace around the Public site's Plus Jakarta Sans, Treep blue/gold identity, bright surfaces, compact controls, and semantic status colors. The shared branding package now provides Admin font assets and tokens; the supplied PNG logo remains unchanged, and the Admin uses the existing derived WebP mark with the Treep wordmark used by Public.
- Added a collapsible, preference-persisted sidebar with Dashboard and Verification requests only, an account dropdown, responsive mobile navigation, page context, live status metrics, and a bounded recent-applications list.
- Replaced the split queue/detail layout with callable-backed filters, cursor pagination, a responsive application table, and an accessible verification details drawer. Added requirement status, private document previews via authenticated Storage, review history, error/empty/loading states, and a reason-confirmation dialog for supported review actions.
- Preserved sign-in flows, explicit Google account selection in live development, role and claims refresh, protected callable operations, assignment checks, review transitions, App Check, and private document handling. No Phase 3 functionality or deployment was added; Phase 2.1 remains unchanged.
- Validation: Admin production and live-development builds, Public production build/prerender, Functions domain tests (2/2), Firestore/Storage Rules tests (6/6), and `git diff --check` passed. The local sign-in screen was visually reviewed at the requested viewport sizes and its keyboard focus order was checked. The authenticated Admin dashboard and review workflow were not signed into locally; see `PROGRESS.md` for the test boundary and bundle-size measurement.

## 2026-12-03 — Super Admin login blocker fix (both Admin domains verified)

- Confirmed the initial denial followed successful Google authentication but lacked an authorized `platformRole`/active canonical profile; the first browser attempt also selected an unintended Google account. Admin now selects an account explicitly, refreshes stale claims once, and reports auth, App Check, domain and backend errors distinctly.
- Applied the previously authorized Super Admin grant only to the intended existing UID using the trusted idempotent bootstrap. Verified matching Auth custom claims and role version, active private `users/{uid}` profile, administrative audit record, refresh-token revocation and replay behavior. No additional identity received privileges.
- Auth readback confirms Google provider and both Admin domains authorized. On `treep-c0e36-admin.web.app`, live sign-in, dashboard/protected reads, refresh, logout/relogin and unauthorized-account denial passed. The owner added `treep-admin.aesprt.com` to the existing restricted Super Admin reCAPTCHA key; sign-in, App Check-backed queue refresh, reload/session restoration, logout/relogin and protected reads then passed on the custom domain. No console warnings/errors were observed.
- Deployed only Admin Hosting: version `f43ef12088863eaa`, release `1796251639087000`; previous version `6d4f58ff87ecb5f0` is documented for rollback. No backend, Rules, IAM, Auth, Functions, or Public Hosting resource changed. After deployment, the owner updated only the existing restricted reCAPTCHA allowed-domain list in console; no App Check enforcement or allow-all setting was changed.
- Admin production/live builds passed; bootstrap helper tests 2/2, Functions domain tests 2/2, Firestore/Storage Rules tests 6/6. Vite chunk-size advisory and Rules Emulator Java deprecation warning remain non-blocking. Phase 2.1 and Phase 3 status are unchanged outside this Admin access fix; Phase 3 has not started.


## 2026-12-03 — Phase 2.2 permanent development deployment

- Promoted the exact reviewed Public Hosting version `603c03c3a6ef18c2` from the owner-approved preview channel to the `live` channel for development site `treep-c0e36`. Permanent development URL: `https://treep-c0e36.web.app`; live release `1796249147773000` finalized at `2026-12-02T22:05:47.773Z`.
- Captured the previous live version `b465da79a10db282` before promotion and documented the version-clone rollback command. Firebase readback confirms the permanent Public channel now serves the reviewed 22-file version.
- Post-deployment routes, metadata, legal draft/noindex labels, security headers and assets were verified. The permanent-URL Playwright suite passed **20/20**, including the 404 experience and accessibility scans. No Admin or backend Firebase resource was changed.
- Phase 2.2 development website release is complete. Legal drafts remain unapproved, no consent policies were activated, and this is not a commercial launch. Phase 2.1 validation and Phase 3 authorization remain open.

## 2026-12-03 — Phase 2.2 Public development preview deployment

- Deployed the existing built Public site only to Firebase Hosting preview channel `phase-2-2-review-2026-12-03` in project `treep-c0e36`, release `603c03c3a6ef18c2`. The review URL is `https://treep-c0e36--phase-2-2-review-2026-12-03-serf0som.web.app`; channel expiry is 10 December 2026. The live Public channel and separate Admin site were not changed.
- Added an explicit Playwright preview configuration and `test:preview` command. It validates Firebase HTTPS preview origins and preserves distinct deployed-preview screenshots under `docs/screenshots/phase-2.2/development-preview/`.
- Deployed route/browser checks passed **20/20**; the Hosting Emulator suite passed **20/20**; live-development TypeScript/build/prerender passed; four deployed Lighthouse runs returned performance 96–100, accessibility 100, best practices 100, and SEO 69 (intentional draft `noindex`). See `PROGRESS.md` for per-route vitals, security headers, cache behavior, access caveat and rollback command.
- Firebase Hosting preview URLs are public to anyone who knows the URL; the preview is time-limited but not access-controlled. The legal documents remain development drafts and no production release or policy activation occurred.

## 2026-12-03 — Phase 2.2 final public website refinement

- Added the responsive `/account-deletion` legal-layout route and Public Hosting rewrite, prerendered with its own noindex metadata. Linked it from the legal footer and Privacy Policy.
- Added a complete development draft describing the actual in-app request checks and backend behavior, the absence of an external request channel/completion worker, possible deletion/retention categories, privacy rights, and owner/counsel release requirements.
- Added Google Play's current official account-deletion references and documented both discoverable in-app and external request requirements; no compliance claim, production policy activation, Firebase modification, or Hosting deployment was made.
- Added generated complete Markdown review copies for all three legal drafts, plus four-route accessibility, responsive, route/metadata, and internal-link browser coverage and final screenshots.
- Verification: production and live-development TypeScript/build/prerender passed; dev E2E **19/20** (one Hosting-only skip); Hosting Emulator E2E **20/20**; axe reported zero WCAG 2.2 AA violations on four routes; all 28 route/viewport combinations and internal links passed. Four-route Lighthouse results and all eight reviewed screenshots are recorded in `PROGRESS.md` and `docs/screenshots/phase-2.2/`.

## 2026-12-03 — Phase 2.2 Public website (local review)

- Replaced the Public web placeholder with branded passenger and partner information, route-based hero art, planned feature explanations, approved partner pricing model, accessible FAQs, and pre-launch messaging.
- Added responsive `/`, `/privacy-policy`, `/terms-of-service`, and 404 routes; mobile navigation, section tracking, FAQ accordion, legal table of contents, copyable section links, reading progress, back-to-top, print layout, reduced-motion behavior, route-specific metadata, and static prerendering.
- Added separate substantive privacy and terms development drafts with an owner/counsel review checklist. No production policy activation, Firebase writes, booking features, forms, or Hosting deployment were added.
- Added optimized WebP brand derivative, derived favicon/social assets, local Plus Jakarta Sans WOFF2 and OFL notice, Lucide React, Playwright and axe browser tests, review screenshots, and Public-only Hosting rewrites/CSP.
- Verification: production and live-development Public builds passed; dev browser suite passed 15/15; Firebase Hosting Emulator browser suite passed 16/16; axe reported zero violations on all routes. Actual Lighthouse results and intentional development `noindex` are recorded in `PROGRESS.md`.

## 2026-12-02 — Phase 2.1 final live validation

- Confirmed the owner-authorized existing account is the intended Super Admin target, but did not run the trusted bootstrap because device profile initialization and owner ADC setup were deferred. No role/claim/audit grant was written.
- Added two create-only, development-only synthetic policy and verification configuration records with server timestamps. They are explicitly not production legal text or an authoritative Philippine regulatory checklist.
- Revalidated Admin/Public Firebase registration values and App Check site-key associations against the existing project registrations. Hosted pages loaded the reCAPTCHA Enterprise script; direct web token acquisition and protected-callable acceptance remain unverified.
- Rebuilt both live-development web apps and Android apps; ran Kotlin, Functions, Firestore/Storage Rules, and serialized Emulator Suite tests. Android instrumentation source compilation passed, but device execution was unavailable because no device was attached.
- Inspected live Functions IAM, Storage bucket controls, CORS behavior, and Billing Budgets API access. No IAM, bucket, budget, Rules, Hosting, or production-resource changes were made. Follow-up plan and limitations are documented in `SECURITY_ARCHITECTURE.md`, `FIREBASE_SETUP.md`, and `DEPLOYMENT_GUIDE.md`.
- Phase 2.1 remains incomplete pending signed-in live validation and approved security-hardening decisions. Phase 3 has not started.

## 2026-12-02 — Phase 2.1 live-development integration

- Configured the ignored local Admin/Public live Firebase environment from their existing registrations and restored the tracked example to placeholders. Verified ignore rules and kept Android Firebase configuration and debug tokens out of Git.
- Reused the existing Android and Web app registrations, added the required live development package configurations and debug fingerprints, registered separate Android debug App Check tokens, and authorized Admin/Public Hosting domains.
- Deployed reviewed Firestore/Storage Rules and 13 composite indexes; removed one redundant single-field composite index from the manifest. Deployed 26 Node.js 22 callable Functions in Singapore and configured a 30-day artifact cleanup policy.
- Mapped/deployed separate Admin and Public Hosting sites. Both TypeScript checks and live-development web builds passed; Android live-development apps assembled and launched. Firebase readback confirmed both Rules releases, all indexes, and artifact cleanup policy.
- Verified Android App Check debug token exchange and callable rejection for missing/invalid tokens; valid tokens reached authentication guards. The hosted web apps load reCAPTCHA Enterprise scripts without console errors.
- No live sign-in, real SMS, Super Admin grant, user profile, partner verification document or Admin review was performed. These remain pending owner-authorized Admin UID and policy settings; Phase 3 has not started.
- The local Phase 2 integration runner now serializes Functions Emulator execution on port 9229. This avoids the callable deadline observed with the default parallel worker; the updated script passed the synthetic journey.
- Added the Admin-origin GET CORS config for Firebase Storage. Cloud readback matches the local file; the XML API preflight returned no allow-origin header, while the Firebase Storage endpoint returned wildcard CORS, so effective origin restriction is unverified and Storage Rules remain the security boundary. Recorded the broad default Functions runtime IAM binding and the blocked Billing Budgets read as owner follow-ups.

## 2026-12-02 — Phase 2.1 preparation (before deployment approval)

Phase 2.1 adds explicit live dev selectors, app-specific configuration checks, App Check provider setup, Hosting targets and headers, bounded live callables, and a trusted Admin bootstrap. Cloud setup awaits owner approval.

## 2026-12-02 — Phase 2 identity and verification

- Added shared Kotlin identity/authentication module for both Android apps: Credential Manager Google sign-in, Firebase phone OTP, account linking, profile/session state, consent, account settings and deletion requests.
- Added Passenger and Partner authentication/onboarding experiences, invitation-only assigned-driver membership, private document uploads and verification status/resubmission UI.
- Added Firebase callable workflows for profile initialization, consent, onboarding, document registration and server-side signature checks, verification submission/review, administrative role changes, operator invitations and audit history.
- Added authenticated, role-protected Admin verification queue and review screens; connected existing web applications to the local emulator environment and configured App Check architecture.
- Added narrowly scoped Firestore and Storage rules, Firestore composite indexes, emulator-only administrator bootstrap, unit/rules/integration tests, and Phase 2 schema/security/testing documentation.
- Verification: Passenger and Partner dev/staging/prod debug APK assembly passed; 11 Kotlin JVM, 2 Functions domain, 6 Rules, and 1 complete emulator integration test passed; Admin/Public web and Functions builds passed. Compose instrumentation source compilation passed, but device execution remains blocked by API 37 emulator segfault and API 35 pending snapshot timeout.
- At the initial Phase 2 report, no Firebase project or production resource had been deployed. Phase 2.1 later performed the approved live-development work listed above; real SMS and live Google OAuth were still not used. Phase 3 has not started.

## 2026-12-02 — Phase 1 foundation

- Added the Gradle/npm monorepo, separate Passenger and Partner Android apps, shared Kotlin modules, Admin and Public Vite workspaces, design system, Hilt setup, and Firebase environment/emulator foundation.
- Added supplied Treep logo as the branding asset without modification, CI/build configuration, and default-deny Firebase Security Rules.
- Established local Git baseline `876f153`; no remote was configured.

## 2026-12-02 — Phase 0 planning packet

- Added product, architecture, requirements, data, security, implementation, testing, legal, cost, and operations planning documents.
- Recorded English and Filipino localization, proposed Singapore region, supplied logo, provisional payment provider recommendation, and open owner/counsel gates.
- No product implementation, cloud provisioning, deployment, billing change, or live payment integration was performed in Phase 0.
