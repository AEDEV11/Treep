# Agent Handover

Updated: 2026-12-03

## Current checkpoint

- Repository: `/home/adrielespiritu/Documents/AeDev/Treep`
- Branch: `main`
- Latest focused Android checkpoint: `b30b5e3` — `fix(android): validate partner phone format`. Unsupported Partner verification type guard: `2f01aea`; localization/onboarding validation: `d6b504a`; Passenger app shell: `9db1e04`; Partner shell: `f0e5fff`; shared identity/onboarding: `ff20604`; SDK catalog: `a98b05e`; live OAuth config: `199aaf2`.
- Resume started from `3b051edbd6b54710d8c8db5debcd0fff96e7d4ba` with a dirty worktree.
- Checkpoints: helper `73d055e`; resume docs `62d409f`; design system `528baeb`; OAuth config `199aaf2`; SDK catalog `a98b05e`; shared identity/onboarding `ff20604`; Partner app `f0e5fff`; Passenger app `9db1e04`; localized error/validation batch `d6b504a`; unsupported type guard `2f01aea`; phone validation `b30b5e3`.
- Owner files that must remain untouched and unstaged: `gradle.properties` (modified) and `gradle/gradle-daemon-jvm.properties` (untracked).
- Preserve all remaining inherited work; do not reset, stash, discard, or overwrite it.

## Existing implementation at resume

The initial status included inherited changes in:

- Passenger and Partner build configuration, manifests, styles, `MainActivity.kt`, UI instrumentation tests, and drawable/mipmap/night resources.
- `:core:designsystem` build configuration, colors, theme, buttons, tests, previews, components, icons, font assets, and font license.
- `:core:identity` build configuration, auth repository, models, identity/onboarding screens, English and Filipino resources, session tests, and UI instrumentation tests.
- `:core:firebase` and `:core:navigation` build configuration.
- `docs/PROGRESS.md`, `docs/SECURITY_DEPENDENCY_AUDIT.md`, untracked `docs/PHASE_2_1_LIVE_CONTINUATION.md`, and untracked Android redesign screenshots/assets.
- The helper source was modified beyond HEAD and its unit test was untracked. That work was reviewed and checkpointed separately.

These are inherited changes. Stage only files deliberately included in focused commits.

## Completed and validated in this resume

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

## Next actionable task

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
- The current safe `npm run firebase:whoami` check reports no authorized Firebase CLI account and emits only a generic status. Local builds do not require reauthentication; owner login is required for remaining live read-only assessments.
- Dependency risks and the scheduled 9 December 2026 Firebase SDK re-audit remain documented in `docs/SECURITY_DEPENDENCY_AUDIT.md`.

See `docs/PHASE_2_1_ANDROID_REDESIGN_CHECKLIST.md` for remaining work and verification evidence.
