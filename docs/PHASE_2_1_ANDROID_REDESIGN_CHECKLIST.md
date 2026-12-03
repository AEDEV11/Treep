# Phase 2.1 Android Redesign Checklist

Updated: 2026-12-03

Status key: **Done** = implemented and verified in this repository/session; **Partial** = implementation exists but acceptance is incomplete or unverified; **Pending** = not yet completed. Prior reports are not treated as current test evidence unless repository artifacts support them.

## Resume checkpoint and protections

- Branch `main`; resume began at `3b051edbd6b54710d8c8db5debcd0fff96e7d4ba`; Passenger app `9db1e04`, Partner app `f0e5fff`, shared identity `ff20604`, SDK catalog `a98b05e`, OAuth config `199aaf2`. Earlier checkpoints: helper `73d055e`, resume docs `62d409f`, design system `528baeb`.
- The inherited worktree held extensive Android redesign changes and screenshots/assets. Preserve all work; do not reset, stash, discard, or overwrite it.
- Keep owner files `gradle.properties` and `gradle/gradle-daemon-jvm.properties` untouched and unstaged.
- No live deployment, infrastructure mutation, unapproved live data change, real SMS, Git push, publishing, or Phase 3 work.
- The live Super Admin stays protected; deployment evidence is in `PROGRESS.md`.

## Stage B — Credential helper

- [x] Inspect helper and supported formats; parse active-account and bullet-list output; strip terminal controls; deduplicate; return only validated addresses.
- [x] Keep diagnostics generic, never print raw CLI output, token values, credential bodies, or sensitive CLI config. Remove `FIREBASE_TOKEN` from child environment.
- [x] Unit tests: 2 passed, 0 failed using `env OPENSSL_CONF=/dev/null node --test scripts/live-development/firebase-cli-identity.test.mjs`.
- [x] Prior secret scan and safe helper identity check were reported complete; no broad duplicate scan.
- [x] Commit: `73d055e`.
- The safe `npm run firebase:whoami` check now reports no authorized Firebase CLI account and emits no sensitive data. Reauthentication is needed only for the remaining live read-only assessments.

## Stage D — Shared Compose design system

- [x] Brand and semantic palettes align with current shared web tokens.
- [x] Light/dark theme, typography, tabular numerals, spacing, radii, borders, elevation, motion and system bar icon appearance implemented.
- [x] Rounded 24 dp vector icons, 2 dp strokes, no unnecessary icon dependency; Google mark remains a separate multicolor component.
- [x] Reusable app/identity components compiled; current screens use the shared forms, buttons, cards, status, navigation and feedback components. Search UI is not required while trip search remains unimplemented.
- [x] Light/dark component catalog and Passenger/Partner workspace previews rendered and inspected.
- [x] `:core:designsystem:assembleDebug` succeeded; `:core:designsystem:testDebugUnitTest` passed 3/3.
- [x] Official logo SHA-256 matched source, branding copy, and design-system copy.
- [x] Adaptive launcher XMLs and light/night window styles are present in both apps.
- [x] Focused design-system commit: `528baeb`. On-device launcher/splash/system-bar validation remains pending device access.

## Stage E — Passenger redesign

- [ ] Review all shared authentication, account, navigation and screen states against the Phase 2 requirements.
- [x] Passenger Home shows a planned state and explicitly says routes, schedules and seat booking are unavailable. Removed placeholder pickup/drop-off values and future booking walkthrough copy; English/Filipino resources match.
- [x] Shared auth/session error codes and upload failures map to English/Filipino resources instead of displaying raw exception text.
- [x] The shared identity review found and fixed two fail-closed gaps: unknown/missing verification states and invitation-only partner types no longer become editable drafts; phone OTP now follows explicit sign-in, account-link, or reauthentication intent and requires the original signed-in user for link/reauth.
- [x] Continued auth/account review found that Google sign-in could implicitly link to any current user and a cancelled phone request could still start automatic authentication. Google now follows explicit sign-in; callbacks from a cancelled in-flight request are ignored and its resend state is released, while automatic verification after a normal code-sent return remains enabled. Failed account-deletion requests close the confirmation so the localized error is visible; added Compose coverage. Source checkpoint: `3a02eb0`.
- [x] Passenger `devDebug`, `stagingDebug`, and `prodDebug` assembly tasks succeeded; dev JVM unit-test task succeeded, with no app JVM unit-test sources present.
- [x] Passenger Android test APK assembled successfully, including the Home/guest navigation test against truthful pre-launch copy; connected UI tests remain pending because no device/accelerated emulator is available.
- [x] Inherited rendered screenshots exist in `docs/screenshots/android-redesign/passenger/`; inspected home light/dark. Test fixtures use synthetic sample data.
- [ ] Validate auth/navigation regression, accessibility, large text, IME and scroll behavior on an actual device.
- [x] Passenger shell checkpoint: `9db1e04`. Full Passenger acceptance remains partial until complete screen review and connected tests.

## Stage F — Partner redesign

- [ ] Review all onboarding, draft persistence, upload, verification, invitation, role navigation and account states against Phase 2 requirements.
- [x] Partner onboarding carries the server `requirementsVersion` into the document step, displays an explicit unavailable state when the server returns no required document categories, and uses localized upload-success copy. State is keyed by request ID. Missing required fields now show inline validation and stage-specific document, declaration, and Philippine phone guidance. Missing or unsupported verification types now show a localized retry state instead of silently selecting another type. The phone gate uses the shared Philippine mobile-number normalizer, not a country-code prefix check.
- [x] Verification-listener decoding rejects unknown or missing backend status/type values, including invitation-only `ASSIGNED_DRIVER`, rather than treating them as an editable draft. Parser tests cover every supported status and both supported self-service partner types.
- [x] Partner `devDebug`, `stagingDebug`, and `prodDebug` assembly tasks succeeded; dev JVM unit-test task succeeded, with no app JVM unit-test sources present.
- [x] Partner Android test APK assembled successfully, including UI cases for checklist version, missing requirements, required-field inline errors, unsupported verification types, and malformed Philippine phone input; connected UI tests remain pending because no device/accelerated emulator is available.
- [x] Inherited rendered screenshots exist in `docs/screenshots/android-redesign/partner/`; inspected light/dark dashboards and onboarding. Test fixtures use synthetic sample data.
- [ ] Validate blank-phone gate, keyboard/IME, upload progression, verification state, accessibility and role navigation on an actual device.
- [x] Partner shell checkpoint: `f0e5fff`; shared identity/onboarding checkpoint: `ff20604`; localized-error/onboarding-validation batch: `d6b504a`; unsupported Partner type guard: `2f01aea`; strict Philippine phone validation: `b30b5e3`. Full Partner acceptance remains partial until remaining screen-state review and connected tests.

## Stage G — Live Android Firebase configuration and device validation

- [x] Verified Gradle application IDs: Passenger `com.aedev.treep.dev`, Partner `com.aedev.treep.partner.dev`.
- [x] Ran both live `devDebug` builds with `-PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=true`; they succeeded. Gradle source asserts Firebase project `treep-c0e36`, a matching app registration, live emulator isolation and debug-only App Check selection.
- [x] Required a configured OAuth web client ID for both live builds because Google sign-in consumes it. Both builds passed after this validation was made mandatory; config change is committed in `199aaf2`.
- [x] SDK 37 minor API catalog and dependent Android library build scripts are committed in `a98b05e`.
- [x] Read-only Firebase CLI app listing returned the Passenger Development and Partner Development Android registrations in `treep-c0e36`; the Gradle live-build assertions matched the configured project/application registration. This does not verify signing fingerprints.
- [ ] Read back safe generated BuildConfig fields and directly verify signing SHA-1/SHA-256 against Firebase registration. Generated outputs/Google Services JSON are hidden by IDE exclusion rules; matching Firebase Console fingerprints remain unverified.
- [ ] Check device availability. `adb devices -l` is empty. `/dev/kvm` exists, but API 37 and API 35 emulator launches crashed in Android emulator `RenderThread` with SIGSEGV; no instrumentation test executed.
- [ ] If hardware becomes available, install development APKs and validate startup/session restoration and permitted auth paths. Do not send real SMS or delete live accounts.
- [x] APK output paths were located under each app's `build/outputs/apk/{dev,staging,prod}/debug/`; current sizes and hashes are recorded in `AGENT_HANDOVER.md`.

## Stage H — Remaining Phase 2.1

- [x] Synthetic `demo-treep` Firestore/Storage Rules and Phase 2 emulator regression passed 7/7 using `env OPENSSL_CONF=/dev/null npm run test:emulators`; no live project was targeted.
- [ ] Continue App Check review without weakening protection. The compiled Admin login smoke passed in Chromium at 1440×900 and 390×844, with no App Check request from the login screen. It did not call protected endpoints; the prior headless 403 versus interactive protected-success discrepancy remains unverified.
- [ ] Refresh read-only IAM, Storage, App Check, billing, privacy/legal/retention/deletion assessments. Firebase CLI `projects:list` and `apps:list ANDROID` show the project and Android registrations, but the active gcloud identity received permission denied for `gcloud projects describe treep-c0e36`; use an owner-authorized gcloud identity before further GCP readbacks. No cloud resource was changed.
- [x] Fresh dependency audits completed after registry access: root 20 findings (6 high, 14 moderate), production-only 4 high rows from the same gRPC chain, Functions 0. No lockfile, dependency, override, or risk status changed; re-audit Firebase on or after 9 December 2026.

## Stage I — Final regression

- [x] Passenger and Partner `devDebug`, `stagingDebug`, and `prodDebug` assembly tasks; both live `devDebug` builds also passed with `-PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=true`. Latest matrix passed after checkpoint `3a02eb0`.
- [x] Design-system, Firebase, and identity JVM tests passed 3/3, 4/4, and 17/17. Passenger, Partner, and core identity Android test APKs compiled, including the account-deletion error Compose case; connected tests did not run.
- [x] Functions domain unit tests passed 2/2. Public and Admin production builds completed with `env OPENSSL_CONF=/dev/null npm run build:web`.
- [x] Public Playwright suite passed 19 tests with 1 Hosting-only test skipped. One earlier full run had a transient privacy-page visibility timeout; the focused retry and subsequent complete run passed.
- [ ] Compose UI tests; connected tests only when hardware is available.
- [x] Firestore/Storage Rules and Phase 2 emulator integration passed 7/7 in `demo-treep`.
- [x] Admin compiled browser smoke passed in Chromium at 1440×900 and 390×844 with successful render/reload, loaded assets, no exceptions or failed requests, and no App Check request on the login page. Firefox/WebKit binaries are unavailable. No credentials were submitted.
- [x] `git diff --check` and official logo hash verified for this checkpoint.
- [ ] Sanitized actual light/dark screenshots for both apps; inherited rendered screenshots are present, but no connected recapture occurred in this resume.
- [x] Update project handover, checklist, progress, changelog and dependency audit with executed results. Phase 2.1 remains open; Phase 3 has not started.

## Toolchain note

Use `/usr/lib/jvm/java-25-openjdk` as process-local `JAVA_HOME` and prepend its `bin` to `PATH`. Android SDK and Playwright Chromium are available; DNS to npm and Google storage resolves. Node commands require process-local `OPENSSL_CONF=/dev/null`. `/dev/kvm` exists, but AVD startup currently segfaults in emulator `RenderThread`; no device is attached. Firebase CLI can list `treep-c0e36`; the active gcloud account cannot read that project and must be replaced with an owner-authorized identity for GCP assessments.
