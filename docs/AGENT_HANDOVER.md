# Agent Handover

Updated: 2026-12-03

## Current checkpoint

- Repository: `/home/adrielespiritu/Documents/AeDev/Treep`
- Branch: `main`
- Latest Android app checkpoint: `9db1e04` — `feat(android): redesign Passenger app shell`; Partner shell: `f0e5fff`; shared identity/onboarding: `ff20604`; SDK catalog: `a98b05e`; live OAuth config: `199aaf2`.
- Resume started from `3b051edbd6b54710d8c8db5debcd0fff96e7d4ba` with a dirty worktree.
- Checkpoints: helper `73d055e`; resume docs `62d409f`; design system `528baeb`; OAuth config `199aaf2`; SDK catalog `a98b05e`; shared identity/onboarding `ff20604`; Partner app `f0e5fff`; Passenger app `9db1e04`.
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
- `:core:identity:testDebugUnitTest` passed 8/8.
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

## Next actionable task

1. Finish the remaining focused review of shared account/auth, Partner verification and invitation states; validate current app integrations with available builds and unit tests.
2. Continue Stage H with the documented `demo-treep` verification scenario and read-only assessments. Do not execute live mutations or change cloud infrastructure.
3. Revisit connected tests, screenshot recapture and signing fingerprint verification when an authorized device or accelerated emulator is available. The current host has no `/dev/kvm` and `adb devices -l` is empty.

## Protected external state

- Do not deploy or modify the live Super Admin.
- No Hosting/Functions/Rules deployment, live IAM/App Check/billing change, unapproved live data mutation, real SMS, Git push, or Play publishing.
- Keep `gradle.properties` and `gradle/gradle-daemon-jvm.properties` untouched and out of commits.
- Do not begin Phase 3.

## Last-known integration context

- Firebase project: `treep-c0e36`; emulator project: `demo-treep`.
- Last reported Admin Hosting version: `7e3035d4f2999005`; deployed source commit `9749d904fe45931befe048cfea63ad6cf5e99d80`; rollback version `f43ef12088863eaa`.
- Live Firebase CLI grants were previously revoked after an unsafe JSON identity diagnostic. Reauthentication is unnecessary for local builds.
- Dependency risks and the scheduled 9 December 2026 Firebase SDK re-audit remain documented in `docs/SECURITY_DEPENDENCY_AUDIT.md`.

See `docs/PHASE_2_1_ANDROID_REDESIGN_CHECKLIST.md` for remaining work and verification evidence.
