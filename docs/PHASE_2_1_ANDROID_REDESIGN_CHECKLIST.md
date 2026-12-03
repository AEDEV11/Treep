# Phase 2.1 Android Redesign Checklist

Updated: 2026-12-03

Status key: **Done** = implemented and verified in this repository/session; **Partial** = implementation exists but acceptance is incomplete or unverified; **Pending** = not yet completed. Prior reports are not treated as current test evidence unless repository artifacts support them.

## Resume checkpoint and protections

- Branch `main`; resume HEAD was `3b051edbd6b54710d8c8db5debcd0fff96e7d4ba` (`security: sanitize Firebase CLI identity diagnostics`).
- The inherited worktree already held extensive Android redesign changes and screenshots/assets. Preserve all work; do not reset, stash, discard, or overwrite it.
- Keep owner files `gradle.properties` and `gradle/gradle-daemon-jvm.properties` untouched and unstaged.
- No live deployment, live infrastructure mutation, unapproved live data change, real SMS, Git push, publishing, or Phase 3 work.
- The active live Super Admin remains protected; deployment records are in `PROGRESS.md`.

## Stage B — Credential helper

- [x] Inspect safe Firebase CLI identity helper and existing supported formats.
- [x] Parse the active-account line and bullet-list multi-account output, remove ANSI styling/hyperlink sequences, deduplicate, and return only validated email addresses.
- [x] Keep diagnostics generic; do not print raw CLI stdout/stderr, token values, credential contents, or CLI configuration. The child process does not inherit `FIREBASE_TOKEN`.
- [x] Unit tests: 2 passed, 0 failed with `env OPENSSL_CONF=/dev/null node --test scripts/live-development/firebase-cli-identity.test.mjs`.
- [x] Secret scan and `firebase:whoami` helper safety were previously reported complete. No new broad secret scan was repeated.
- [ ] Commit the focused helper/test/docs checkpoint.
- Not run: live CLI identity check. Prior handover records that CLI grants were revoked; local Android work does not require reauthentication.

## Stage D — Shared Compose design system

- [x] Brand and semantic palette values in `TreepColors.kt` match the current shared web tokens inspected in `packages/branding/tokens.css`.
- [x] Light/dark semantic color schemes, Plus Jakarta Sans typography, tabular numeral helper, spacing, radii, borders, elevation, motion, and system bar icon appearance are implemented.
- [ ] Render light and dark previews and inspect output; current previews exist but were not rendered in this session.
- [ ] Audit actual screens for component needs and unused additions; current component files are present.
- [x] Design-system focused Gradle test: `:core:designsystem:testDebugUnitTest` passed 3/3.
- [ ] Verify approved logo SHA-256 and inspect launcher/splash resources.
- [ ] Complete design-system build/preview/a11y review and commit a focused checkpoint.

## Stage E — Passenger redesign

- [ ] Review inherited Passenger shell and shared identity flows against Phase 2 screen requirements.
- [ ] Build Passenger dev/staging/prod variants and run applicable unit tests.
- [ ] Run available Compose UI tests; validate auth/navigation, empty states, light/dark, large text, IME, and accessibility.
- [ ] Capture sanitized rendered screenshots in `docs/screenshots/android-redesign/passenger/`.
- [ ] Commit Passenger checkpoint and update handover.

Current evidence: substantial `MainActivity.kt`, Gradle/resource changes, UI test, and image resources are already in the worktree; no Passenger build/test/device validation was run at resume.

## Stage F — Partner redesign

- [ ] Review inherited Partner shell, onboarding steps, draft persistence, upload and verification state behavior.
- [ ] Build Partner dev/staging/prod variants and run applicable unit tests.
- [ ] Run available Compose UI tests; validate blank-phone gate, form requirements, role navigation, verification states, light/dark, large text, IME, and accessibility.
- [ ] Capture sanitized rendered screenshots in `docs/screenshots/android-redesign/partner/`.
- [ ] Commit Partner checkpoint and update handover.

Current evidence: substantial `MainActivity.kt`, shared identity/onboarding UI/model, Gradle/resource changes, UI test, and image resources are already in the worktree; no Partner build/test/device validation was run at resume.

## Stage G — Live Android Firebase configuration and device validation

- [ ] Verify application IDs, Gradle live-development flags, generated BuildConfig values, Firebase project binding, app registration, signing fingerprints, OAuth config, emulator isolation, and debug-only App Check behavior.
- [ ] Check authorized device availability.
- [ ] If available, build/install Passenger and Partner development APKs and validate startup/session restoration and permitted auth flows; do not send real SMS or delete live accounts.
- [ ] Record exact APK paths and results, or exact hardware/credential blocker.

## Stage H — Remaining Phase 2.1

- [ ] Execute documented synthetic verification lifecycle against `demo-treep` and prepare (do not execute) equivalent live plan and approval gates.
- [ ] Investigate headless Chromium App Check 403 without weakening protection.
- [ ] Complete read-only IAM, Storage, App Check, billing, privacy/legal/retention/deletion, and dependency assessments; no live infrastructure changes without separate approval.
- [ ] Recheck dependency findings after the documented upstream release window; do not force upgrades or mark findings fixed without evidence.

## Stage I — Final regression

- [ ] Passenger and Partner development/staging/production builds.
- [ ] JVM and Compose UI tests, plus connected tests only when hardware is available.
- [ ] Functions, Firestore Rules, Storage Rules, Phase 2 emulator integration, Public/Admin builds, Admin compiled smoke, and dependency audits.
- [ ] `git diff --check` and approved logo hash.
- [ ] Sanitized actual rendered light/dark screenshots for both apps.
- [ ] Update applicable project docs; report exact executed and unavailable checks. Phase 2.1 stays open until its acceptance criteria pass.

## Current environment note

The shell lacks `java`/ `JAVA_HOME`, so direct `./gradlew` invocation could not start. Android Studio's Gradle build tool works and passed the design-system unit task. Node tests require a process-local `OPENSSL_CONF=/dev/null` override because the default OpenSSL config path in the shell is missing; no project configuration was changed.
