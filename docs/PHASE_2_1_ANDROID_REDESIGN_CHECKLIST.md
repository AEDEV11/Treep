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
- [x] Passenger `devDebug`, `stagingDebug`, and `prodDebug` assembly tasks succeeded; dev JVM unit-test task succeeded, with no app JVM unit-test sources present.
- [x] Passenger Android test APK assembled successfully, including the Home/guest navigation test against truthful pre-launch copy; connected UI tests remain pending because no device/accelerated emulator is available.
- [x] Inherited rendered screenshots exist in `docs/screenshots/android-redesign/passenger/`; inspected home light/dark. Test fixtures use synthetic sample data.
- [ ] Validate auth/navigation regression, accessibility, large text, IME and scroll behavior on an actual device.
- [x] Passenger shell checkpoint: `9db1e04`. Full Passenger acceptance remains partial until complete screen review and connected tests.

## Stage F — Partner redesign

- [ ] Review all onboarding, draft persistence, upload, verification, invitation, role navigation and account states against Phase 2 requirements.
- [x] Partner onboarding carries the server `requirementsVersion` into the document step, displays an explicit unavailable state when the server returns no required document categories, and uses localized upload-success copy. State is keyed by request ID. Missing required fields now show inline validation and stage-specific document, declaration, and Philippine phone guidance. Missing or unsupported verification types now show a localized retry state instead of silently selecting another type. The phone gate uses the shared Philippine mobile-number normalizer, not a country-code prefix check.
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
- [ ] Read back safe generated BuildConfig fields and directly verify signing SHA-1/SHA-256 against Firebase registration. Generated outputs/Google Services JSON are hidden by IDE exclusion rules; signingReport succeeded but its fingerprint output was not exposed by Android Studio.
- [ ] Check device availability. Current `adb devices -l` is empty; `TreepPhase21Api35` failed to start because `/dev/kvm` is absent and x86_64 emulation requires acceleration.
- [ ] If hardware becomes available, install development APKs and validate startup/session restoration and permitted auth paths. Do not send real SMS or delete live accounts.
- [ ] APK output paths could not be verified because build output directories are excluded from IDE file listing. Continue after exclusion/hardware availability.

## Stage H — Remaining Phase 2.1

- [ ] Rerun the documented synthetic verification lifecycle against `demo-treep`. The prior continuation document records an earlier 1/1 pass. A follow-up `test:phase2` run with explicit JDK 25 reached the emulator launcher and confirmed `demo-treep`, but DNS resolution for `storage.googleapis.com` failed while downloading the Firestore emulator v1.22.0; no integration or Rules tests ran and no cloud mutation occurred.
- [ ] Continue the App Check investigation without weakening protection. Existing evidence records headless Chromium 403 responses and prior interactive protected success; this session produced no new browser evidence because the Playwright Chromium executable is absent.
- [ ] Refresh read-only IAM, Storage, App Check, billing, privacy/legal/retention/deletion assessments. Prior partial readbacks are documented in `PHASE_2_1_LIVE_CONTINUATION.md`; the current safe Firebase CLI identity helper reports no authorized account, so new cloud inspection needs owner login.
- [ ] Refresh dependency findings after registry access and the documented upstream release window. The current audit attempt failed with `EAI_AGAIN registry.npmjs.org`; last reported findings remain 20 root (6 high, 14 moderate), four production gRPC-chain high rows, zero Functions findings, and unresolved `tar@7.5.24`. Do not force upgrades or mark findings fixed.

## Stage I — Final regression

- [x] Passenger and Partner `devDebug`, `stagingDebug`, and `prodDebug` assembly tasks; exact live `devDebug` build with requested Firebase flags.
- [x] Design-system and identity JVM tests: 3/3 and 10/10. App JVM test tasks succeeded, with no app JVM test sources. Passenger, Partner and core identity Android test APKs compiled.
- [x] Functions domain unit tests passed 2/2. Public and Admin web builds completed with `env OPENSSL_CONF=/dev/null npm run build:web`.
- [ ] Compose UI tests; connected tests only when hardware is available.
- [ ] Firestore/Storage Rules and Phase 2 emulator integration rerun; blocked downloading the Firestore emulator because `storage.googleapis.com` did not resolve. Earlier results remain documented separately.
- [ ] Admin compiled browser smoke; static artifact assertions/local preview startup passed, browser launch failed because the Playwright Chromium executable is missing. Dependency audit refresh failed with registry DNS `EAI_AGAIN`; prior findings remain unchanged and unresolved.
- [x] `git diff --check` and official logo hash verified for this checkpoint.
- [ ] Sanitized actual light/dark screenshots for both apps; inherited rendered screenshots are present, but no connected recapture occurred in this resume.
- [ ] Update remaining project docs and report only executed tests/results. Phase 2.1 remains open; Phase 3 has not started.

## Toolchain note

Direct shell `./gradlew` lacks Java on `PATH`; use Android Studio Gradle. Firebase CLI works with JDK 25 at `/usr/lib/jvm/java-25-openjdk` set as `JAVA_HOME`, but this host currently cannot resolve `storage.googleapis.com` to download the Firestore emulator. Node requires `OPENSSL_CONF=/dev/null` per process because the configured system OpenSSL path is missing. Playwright Chromium is not installed in the browser cache.
