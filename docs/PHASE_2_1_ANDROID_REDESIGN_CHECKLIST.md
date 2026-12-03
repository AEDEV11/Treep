# Phase 2.1 Android Redesign Checklist

Updated: 2026-12-03

Status key: **Done** = implemented and verified in this repository/session; **Partial** = implementation exists but acceptance is incomplete or unverified; **Pending** = not yet completed. Prior reports are not treated as current test evidence unless repository artifacts support them.

## Resume checkpoint and protections

- Branch `main`; resume HEAD `3b051edbd6b54710d8c8db5debcd0fff96e7d4ba`; security checkpoint `73d055e`; current handover checkpoint `62d409f`.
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
- Live identity query not rerun: prior docs say cached CLI grants were revoked; local work does not require reauthentication.

## Stage D — Shared Compose design system

- [x] Brand and semantic palettes align with current shared web tokens.
- [x] Light/dark theme, typography, tabular numerals, spacing, radii, borders, elevation, motion and system bar icon appearance implemented.
- [x] Rounded 24 dp vector icons, 2 dp strokes, no unnecessary icon dependency; Google mark remains a separate multicolor component.
- [x] Reusable app/identity components compiled; current screens use the shared forms, buttons, cards, status, navigation and feedback components. Search UI is not required while trip search remains unimplemented.
- [x] Light/dark component catalog and Passenger/Partner workspace previews rendered and inspected.
- [x] `:core:designsystem:assembleDebug` succeeded; `:core:designsystem:testDebugUnitTest` passed 3/3.
- [x] Official logo SHA-256 matched source, branding copy, and design-system copy.
- [x] Adaptive launcher XMLs and light/night window styles are present in both apps.
- [ ] Focused design-system commit (next action). On-device launcher/splash/system-bar validation remains pending device access.

## Stage E — Passenger redesign

- [ ] Review all shared authentication, account, navigation and screen states against the Phase 2 requirements.
- [x] Passenger `devDebug` build task succeeded; app unit-test task succeeded, with no JVM unit-test sources present.
- [x] Passenger Android test APK assembled successfully; connected UI tests remain pending because no device/accelerated emulator is available.
- [x] Inherited rendered screenshots exist in `docs/screenshots/android-redesign/passenger/`; inspected home light/dark. Test fixtures use synthetic sample data.
- [ ] Validate auth/navigation regression, accessibility, large text, IME and scroll behavior on an actual device.
- [ ] Commit Passenger checkpoint and update handover.

## Stage F — Partner redesign

- [ ] Review all onboarding, draft persistence, upload, verification, invitation, role navigation and account states against Phase 2 requirements.
- [x] Partner `devDebug` build task succeeded; app unit-test task succeeded, with no JVM unit-test sources present.
- [x] Partner Android test APK assembled successfully; connected UI tests remain pending because no device/accelerated emulator is available.
- [x] Inherited rendered screenshots exist in `docs/screenshots/android-redesign/partner/`; inspected light/dark dashboards and onboarding. Test fixtures use synthetic sample data.
- [ ] Validate blank-phone gate, keyboard/IME, upload progression, verification state, accessibility and role navigation on an actual device.
- [ ] Commit Partner checkpoint and update handover.

## Stage G — Live Android Firebase configuration and device validation

- [ ] Verify package IDs, Gradle live-development flags, generated BuildConfig fields, Firebase project binding, app registration, signing fingerprints, OAuth, emulator isolation, and debug-only App Check.
- [ ] Check device availability. Current `adb devices -l` is empty; `TreepPhase21Api35` failed to start because `/dev/kvm` is absent and x86_64 emulation requires acceleration.
- [ ] If hardware becomes available, build/install development APKs and validate startup/session restoration and permitted auth paths. Do not send real SMS or delete live accounts.
- [ ] Record exact APK paths/results or exact blocker.

## Stage H — Remaining Phase 2.1

- [ ] Execute the documented synthetic verification lifecycle against `demo-treep`; prepare the live plan and owner gates without executing unapproved live mutations.
- [ ] Investigate headless Chromium App Check 403 without weakening protection.
- [ ] Complete read-only IAM, Storage, App Check, billing, privacy/legal/retention/deletion, and dependency assessments.
- [ ] Recheck dependency findings after the documented upstream release window; do not force upgrades or mark unresolved findings fixed.

## Stage I — Final regression

- [ ] Passenger and Partner development/staging/production builds.
- [ ] JVM and Compose UI tests; connected tests only when hardware is available.
- [ ] Functions, Firestore Rules, Storage Rules, Phase 2 emulator integration, Public/Admin builds, Admin compiled smoke, dependency audits.
- [ ] `git diff --check` and official logo hash.
- [ ] Sanitized actual light/dark screenshots for both apps; current inherited rendered screenshots are present, but no connected recapture occurred in this resume.
- [ ] Update the remaining project docs and report only executed tests/results. Phase 2.1 remains open; Phase 3 has not started.

## Toolchain note

Direct shell `./gradlew` lacks Java/ `JAVA_HOME`; use Android Studio Gradle. Node requires `OPENSSL_CONF=/dev/null` per process because the configured system OpenSSL path is missing.
