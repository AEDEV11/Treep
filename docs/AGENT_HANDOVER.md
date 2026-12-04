# Agent Handover

Updated: 2026-12-04

## Live fictional phone-auth readiness — 4 December 2026

- Resume checkpoint: clean `main` at `0fc3d8c`, three commits ahead of `origin/main`. Current continuation changes are documentation only; no Firebase/cloud settings or app source changed.
- ADB reports the Samsung SM-A366B / Android 17 online, with Passenger and Partner Development packages installed at version `0.1.0`. `accessibility_enabled=0`; TalkBack was not tested or enabled.
- Firebase Console access to `treep-c0e36` failed under the currently signed-in browser account (“project does not exist or you do not have permission”). The Firebase CLI session was logged out after `firebase login:list --json` exposed cached credential material. Do not run JSON login-list diagnostics or print auth/config responses. Neither designated test-number entry was verified; no code was read.
- No phone auth request, Auth user, profile/consent write, session change, verification record, or SMS was created. The historical deletion-request account was not used. The owner must verify both configured fictional entries first, then separately approve Passenger and Partner tests; the owner enters each configured OTP privately on the device.
- Passenger test scope: dedicated Auth UID distinct from the historical deletion-request UID; validate canonical UID, synthetic profile/current consent completion, restored session, logout, and reauthentication. Partner scope: a separate dedicated UID, synthetic profile/current consent, and onboarding access only. No verification submission/review record.
- Forced local validation: Firebase environment tests **4/4** and Philippine phone normalizer tests **2/2** passed. Source review shows App Check is installed for live configurations; the development debug provider requires its explicit dev-only flag and `treep-c0e36`, normal live builds use Play Integrity, and release builds reject the debug provider. Live attestation and remote provider configuration remain unverified.
- No real SMS, cloud mutation, deploy, push, or Phase 3 work occurred. Firebase CLI reauthentication is required for read-only project checks. The prior credential-bearing diagnostic was followed by successful `firebase logout`; do not reproduce the credential values.

## Current checkpoint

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
- Eight synthetic app-only English and Filipino large-text PNGs are under `docs/screenshots/phase-2.1-device/large-text/{en-GB,fil-PH}/`; existing screenshot assets were preserved. TalkBack was not enabled, so spoken navigation remains unverified. App locale/font scale and accessibility settings were restored; device display size and density remain 1080×2340 / 450 dpi.
- Read-only App Check review confirms an unresolved aggregate/app-specific provider mismatch and Android Play Integrity `n/a` / `NO_INTEGRITY`. Auth, Firestore and Storage remain Unenforced; AI Logic and Realtime Database are Off. No setting changed. Headless Admin token retry was not attempted during the prior one-day SDK throttle.
- GCP read-only access remains unavailable under active `adriel.dev.123@gmail.com`; one project read was denied and not retried. Exact owner reauthentication and minimum read permissions are in `PHASE_2_1_OWNER_DECISION_REGISTER.md`. Historical IAM/Storage/billing findings are clearly distinguished from fresh evidence.
- The live fictional Philippine OTP configuration is not compatible with Treep's validator; no number was added and no real SMS was sent. No live Partner write/review/role grant, deletion processing, cloud mutation, publication, push, or Phase 3 work occurred. The historical account deletion request has not been refreshed and remains owner follow-up.
- The [acceptance matrix](PHASE_2_1_ACCEPTANCE_MATRIX.md) and [owner decision register](PHASE_2_1_OWNER_DECISION_REGISTER.md) are the current status/action sources. Phase 2.1 is not accepted. Re-run dependency audits on or after 9 December 2026.

## Earlier owner-gate continuation (superseded) — 4 December 2026

- This continuation recovered clean `main` at `8f22bfd`, two commits ahead of `origin/main`. No owner modifications or screenshot evidence were present or changed. Documentation updates are committed locally in the current checkpoint; no push occurred.
- Safe `gcloud auth list --filter=status:ACTIVE --format='value(account)'` reports `adriel.dev.123@gmail.com`; `gcloud config list --format='get(core.account,core.project)'` reports project `queueease-6f749`. The historical read-only `treep-c0e36` project description was denied under that identity and was not repeated. `npm run firebase:whoami` safely reports the separate Firebase CLI account `aedev98@gmail.com`. The owner register now uses account-neutral `gcloud auth login` steps and lists the minimum read-only permissions by task.
- Current Firebase App Check reads with active CLI 15.34.1 reproduce the aggregate/provider mismatch. Aggregate listing marks all six apps “not configured”; the direct Super Admin provider listing reports reCAPTCHA Enterprise configured, TTL 1 hour, minimum score 0.5. Active CLI source inspection confirms the aggregate uses provider `:batchGet` responses and the per-app command uses `GET`; this establishes divergent paths, not which response is stale or incomplete. The Admin source initializes the configured provider; prior evidence records key match and both Admin domains allowed. Prior interactive protected reads succeeded, while headed and headless automation returned HTTP 403 `PERMISSION_DENIED: App attestation failed`. This supports an automation/browser-attestation hypothesis but does not confirm a cause. API-key/reCAPTCHA restriction readback remains blocked by GCP access. No App Check token request was retried during its one-day throttle, and no setting changed.
- Current `adb devices -l` is empty. No TalkBack validation was possible and no device preference was changed. Do not repeat the previously successful large-text, localization, or keyboard checks unless a future change affects them.
- The owner register now provides canonical `+639XXXXXXXXX` compatibility limits (syntax alone does not prove a number fictional), exact Firebase Console setup, separate Passenger/Partner test-account requirements, an evidence-based App Check read-only investigation, scoped IAM permission bundles, a Partner synthetic lifecycle approval request with expected writes/cost/cleanup and a rejection finish, and an account-deletion decision workflow for owner/Philippine-counsel review. The Partner approval request and test OTP authorization remain outstanding.
- Last known deletion status is the historical 3 December live read: `REQUESTED`, Auth enabled, profile `ACTIVE`; it was not refreshed or processed. No real SMS, live test identity/verification, account deactivation, deletion, cloud mutation, deployment, Git push, publishing, or Phase 3 work occurred. Keep the 9 December 2026 dependency re-audit schedule.

### Exact next actions

1. Reconnect the Samsung SM-A366B, enable TalkBack temporarily from its saved original state, validate the listed announcements/focus paths, then restore settings.
2. Owner configures and reads back a confirmed-fictional Philippine test number in Firebase Authentication; returns persona reservation and explicit authorization before any live test account sign-in.
3. Owner authenticates gcloud as the project-authorized identity, sets local project `treep-c0e36`, verifies the selected account/project, and supplies only the listed read-only permissions. Refresh IAM, runtime identity, Storage and budget reads after that identity/grant changes.
4. Owner reviews/approves or declines the precise synthetic Partner request after phone setup and assigns the private retention-ledger owner. Approval membership or cleanup needs separate authorization.
5. Owner and qualified Philippine counsel decide the deletion, retention, legal-hold, financial/audit and notification policy. Do not process the existing request until a separate execution approval.
6. On or after 9 December 2026, re-audit root, production-only and Functions dependencies and verify supported upstream fixes before considering changes.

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
5. Run focused TalkBack checks, settle legal/retention policy with Philippine counsel, and re-audit dependencies on or after 9 December 2026. Keep Phase 2.1 open; do not start Phase 3.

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
