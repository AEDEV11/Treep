# Phase 2.1 Android Redesign Checklist

Updated: 2026-12-05

## Phone authentication update — 5 December 2026

- [x] Owner-approved native Firebase phone app verification through the shared Activity-backed Compose flow.
- [x] Add an English and Filipino device-verification state, cancellation and retry. Preserve explicit sign-in, linking and reauthentication actions.
- [ ] Run the JVM suites, compile identity instrumentation and build both apps for dev, staging and production with Gradle 9.9.3 and the complete Java 25 daemon. Verify new artifact times, package names, checksums and signing reports.
- [ ] Apply and verify the authorized development key and PH policy corrections once project access is available.
- [ ] Verify official browser return and Play Integrity separately on Android. Reconfirm the fictional entries and obtain separate Passenger and Partner test approvals before attempting either live flow.

Status key: **Passed**, **Failed**, **Implemented but unverified**, **Blocked by environment**, **Awaiting owner action**, **Awaiting explicit approval**, **Awaiting legal decision**, and **REMOVED BY OWNER DECISION**. TalkBack-specific implementation, testing, and acceptance were removed by owner decision on 2026-12-04; they are not deferred or scheduled for any phase. Existing standard Android UI behavior, accessibility semantics, localization, and large-text support remain in scope. The current detailed status is in the [Phase 2.1 acceptance matrix](PHASE_2_1_ACCEPTANCE_MATRIX.md).

## Resume checkpoint and protections

- Branch `main`; resume began at `3b051edbd6b54710d8c8db5debcd0fff96e7d4ba`; Passenger app `9db1e04`, Partner app `f0e5fff`, shared identity `ff20604`, SDK catalog `a98b05e`, OAuth config `199aaf2`. Earlier checkpoints: helper `73d055e`, resume docs `62d409f`, design system `528baeb`.
- The inherited worktree held extensive Android redesign changes and screenshots/assets. Preserve all work; do not reset, stash, discard, or overwrite it.
- Keep owner files `gradle.properties` and `gradle/gradle-daemon-jvm.properties` untouched and unstaged.
- No live deployment, infrastructure mutation, unapproved live data change, real SMS, Git push, publishing, or Phase 3 work.
- The live Super Admin stays protected; deployment evidence is in `PROGRESS.md`.

## Live fictional phone-auth continuation — 4 December 2026

- [x] Confirmed the Samsung SM-A366B is connected; Passenger and Partner Development packages are installed. The approved Passenger phone-auth attempt returned HTTP 403, correlated with the Android API-key app restriction excluding the Passenger dev package.
- [x] Restored authorized read-only access to `treep-c0e36`; verified both exact fictional phone-entry memberships in memory without reading or recording codes.
- [x] Forced local validation passed Firebase environment isolation tests **4/4** and Philippine phone normalizer tests **2/2**.
- [x] Separate explicit owner approvals were obtained for Passenger and Partner phone-auth tests. The historical deletion-request account is excluded.
- [ ] Complete Passenger authentication/profile/current-consent, canonical UID, session restoration, logout, and reauthentication. The diagnostic shows an HTTP 403 permission denial, and the Firebase Android API-key application restriction excludes the Passenger dev package. No completion is claimed.
- [ ] Complete Partner authentication with a distinct UID, synthetic profile/current consent, and onboarding access only. The request returned Firebase Auth status `17006` because the `PH` region is not enabled; any region-policy change requires separate approval. Do not create a verification record.
- [x] Confirmed both exact configured entries use Firebase's no-SMS test path; codes remain private. No real SMS was reported as sent.
- [ ] Validate live App Check on the approved development client without disabling or bypassing it.
- [x] Owner decision: TalkBack-specific implementation, testing, and acceptance are **REMOVED BY OWNER DECISION** for all phases. No TalkBack testing is scheduled; preserve standard Android semantics, localization, and large-text support.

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
- [x] Focused design-system commit: `528baeb`. Physical screenshots are now available; dedicated launcher/splash/system-bar verification remains pending.

## Stage E — Passenger redesign

- [ ] Review all shared authentication, account, navigation and screen states against the Phase 2 requirements.
- [x] Passenger Home shows a planned state and explicitly says routes, schedules and seat booking are unavailable. Removed placeholder pickup/drop-off values and future booking walkthrough copy; English/Filipino resources match.
- [x] Shared auth/session error codes and upload failures map to English/Filipino resources instead of displaying raw exception text.
- [x] The shared identity review found and fixed two fail-closed gaps: unknown/missing verification states and invitation-only partner types no longer become editable drafts; phone OTP now follows explicit sign-in, account-link, or reauthentication intent and requires the original signed-in user for link/reauth.
- [x] Continued auth/account review found that Google sign-in could implicitly link to any current user and a cancelled phone request could still start automatic authentication. Google now follows explicit sign-in; callbacks from a cancelled in-flight request are ignored and its resend state is released, while automatic verification after a normal code-sent return remains enabled. Failed account-deletion requests close the confirmation so the localized error is visible; added Compose coverage. Source checkpoint: `3a02eb0`.
- [x] Passenger `devDebug`, `stagingDebug`, and `prodDebug` assembly tasks succeeded; dev JVM unit-test task succeeded, with no app JVM unit-test sources present.
- [x] Passenger production-config connected suite now has 5 passed, 0 failed, and 1 screenshot-only skip on Samsung SM-A366B (Android 17), including large-text and phone-form IME cases. This does not validate live authentication.
- [x] Inherited rendered screenshots exist in `docs/screenshots/android-redesign/passenger/`; inspected home light/dark. Test fixtures use synthetic sample data.
- [x] On device, verify selected auth/navigation labels at 1.5× font scale in English and Filipino, plus Passenger phone-form IME reachability.
- [x] Passenger shell checkpoint: `9db1e04`. Full Passenger acceptance remains partial until screen-state, language, and live-flow gates are complete. Existing standard accessibility semantics remain in scope; TalkBack-specific acceptance was removed by owner decision.

## Stage F — Partner redesign

- [ ] Review all onboarding, draft persistence, upload, verification, invitation, role navigation and account states against Phase 2 requirements.
- [x] Partner onboarding carries the server `requirementsVersion` into the document step, displays an explicit unavailable state when the server returns no required document categories, and uses localized upload-success copy. State is keyed by request ID. Missing required fields now show inline validation and stage-specific document, declaration, and Philippine phone guidance. Missing or unsupported verification types now show a localized retry state instead of silently selecting another type. The phone gate uses the shared Philippine mobile-number normalizer, not a country-code prefix check.
- [x] Verification-listener decoding rejects unknown or missing backend status/type values, including invitation-only `ASSIGNED_DRIVER`, rather than treating them as an editable draft. Parser tests cover every supported status and both supported self-service partner types.
- [x] Partner `devDebug`, `stagingDebug`, and `prodDebug` assembly tasks succeeded; dev JVM unit-test task succeeded, with no app JVM unit-test sources present.
- [x] Partner production-config connected suite has 9 passed, 0 failed, and 1 screenshot-only skip on Samsung SM-A366B (Android 17), covering supported role/parser, onboarding, required-field, checklist, phone-validation, workspace and synthetic screenshot cases. This does not validate live onboarding.
- [x] Inherited rendered screenshots exist in `docs/screenshots/android-redesign/partner/`; inspected light/dark dashboards and onboarding. Test fixtures use synthetic sample data.
- [x] On device, verify selected English/Filipino auth and onboarding labels at 1.5× font scale, focused-field scrolling, and Partner Continue visibility with IME.
- [x] Partner shell checkpoint: `f0e5fff`; shared identity/onboarding checkpoint: `ff20604`; localized-error/onboarding-validation batch: `d6b504a`; unsupported Partner type guard: `2f01aea`; strict Philippine phone validation: `b30b5e3`. Full Partner acceptance remains partial pending remaining screen-state and live-flow review. TalkBack-specific acceptance was removed by owner decision.

## Stage G — Live Android Firebase configuration and device validation

- [x] Verified Gradle application IDs: Passenger `com.aedev.treep.dev`, Partner `com.aedev.treep.partner.dev`.
- [x] Ran both live `devDebug` builds with `-PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=true`; they succeeded. Gradle source asserts Firebase project `treep-c0e36`, a matching app registration, live emulator isolation and debug-only App Check selection.
- [x] Required a configured OAuth web client ID for both live builds because Google sign-in consumes it. Both builds passed after this validation was made mandatory; config change is committed in `199aaf2`.
- [x] SDK 37 minor API catalog and dependent Android library build scripts are committed in `a98b05e`.
- [x] Read-only Firebase CLI listing confirmed both existing development Android registrations in `treep-c0e36`; local Google Services package/app IDs and web OAuth clients match. `signingReport` and Firebase SHA readbacks match SHA-1 and SHA-256 for both registrations.
- [x] Live `devDebug` BuildConfig selection was verified in the prior build: project `treep-c0e36`, emulators disabled, debug App Check enabled only for the dev debug build. This continuation used production-config tests and did not reset or change installed `.dev` app data.
- [x] Earlier combined connected run passed 23 tests across identity and Passenger/Partner; the latest per-module run passed 10 identity, 5 Passenger, and 9 Partner cases, with screenshot-only skips noted above. API 35/API 37 AVD startup remains a separate failure (emulator RenderThread SIGSEGV).
- [ ] Complete any additional live sign-in/session/profile/consent paths only within the existing owner authorization. Do not send real SMS, process the existing deletion request, or create a live verification record.
- [x] APK output paths were located under each app's `build/outputs/apk/{dev,staging,prod}/debug/`; current sizes and hashes are recorded in `AGENT_HANDOVER.md`.

## Stage H — Remaining Phase 2.1

- [x] Synthetic `demo-treep` Firestore/Storage Rules and Phase 2 emulator regression passed 7/7 using `env OPENSSL_CONF=/dev/null npm run test:emulators`; no live project was targeted.
- [x] Read-only App Check review: the Admin web app's reCAPTCHA Enterprise provider is configured (1-hour token TTL, minimum score 0.5). A direct modular SDK token request from headless Chromium on the live Admin origin returned `appCheck/initial-throttle`; the SDK reports a 403 and one-day retry delay. No protected Firestore/Functions request was made; root cause remains unresolved. The aggregate app listing conflicts with the app-specific provider readback and needs reconciliation.
- [x] Read-only enforcement status: Auth, Firestore and Storage are Unenforced; AI Logic and Realtime Database are Off; replay protection is Off. No App Check settings were changed.
- [ ] Complete remaining IAM, Storage, billing, privacy/legal/retention/deletion assessment. App Check read-only status is now recorded above; current gcloud access is insufficient for fresh GCP reads. No cloud resource was changed.
- [x] Fresh dependency audits completed after registry access: root 20 findings (6 high, 14 moderate), production-only 4 high rows from the same gRPC chain, Functions 0. No lockfile, dependency, override, or risk status changed; re-audit Firebase on or after 9 December 2026.

## Stage I — Final regression

- [x] Passenger and Partner `devDebug`, `stagingDebug`, and `prodDebug` assembly tasks; both live `devDebug` builds also passed with `-PtreepFirebaseDevMode=live -PtreepFirebaseDevDebugAppCheck=true`. Latest matrix passed after checkpoint `3a02eb0`.
- [x] The earlier JVM matrix passed design-system 3/3, Firebase 4/4, and identity 17/17. Latest core identity connected tests passed 10/10; Passenger and Partner production-config connected suites passed 5/5 and 9/9, with one screenshot-only skip in each.
- [x] Functions domain unit tests passed 2/2. Public and Admin production builds completed with `env OPENSSL_CONF=/dev/null npm run build:web`.
- [x] Latest Public Playwright regression passed 18 tests with 1 Hosting-only test skipped (the screenshot-writing test was excluded to preserve inherited screenshots). Earlier complete run passed 19 tests with 1 Hosting-only skip.
- [x] Connected Compose tests ran on physical Android 17: identity 10/10, Passenger 4/4, Partner 9/9. Two targeted screenshot instrumentation methods also passed 1/1 each.
- [x] Firestore/Storage Rules and Phase 2 emulator integration passed 7/7 in `demo-treep`.
- [x] Admin compiled browser smoke passed in Chromium at 1440×900 and 390×844 with successful render/reload, loaded assets, no exceptions or failed requests, and no App Check request on the login page. Firefox/WebKit binaries are unavailable. No credentials were submitted.
- [x] `git diff --check` and official logo hash verified for this checkpoint.
- [x] Captured 30 actual synthetic-fixture Android UI screenshots (15 Passenger, 15 Partner) at 1080×2340 in `docs/screenshots/phase-2.1-device/`. Inherited `docs/screenshots/android-redesign/` remains untouched; screenshots do not represent live account data.
- [x] Verify sampled Filipino/English large-text labels, Passenger/Partner IME reachability and focused-field scroll, plus visual status/navigation-bar clearance on device.
- [x] Owner decision recorded: TalkBack-specific testing is **REMOVED BY OWNER DECISION**, not passed or deferred and not scheduled for a future phase.
- [x] Update project handover, checklist, progress, changelog and dependency audit with executed results. Phase 2.1 remains open; Phase 3 has not started.

## Toolchain note

Use `/usr/lib/jvm/java-25-openjdk` as process-local `JAVA_HOME`; Gradle 9.9.3 and Java 25.0.5 passed. The Android SDK exists at `/home/adrielespiritu/Android/Sdk`, although `ANDROID_HOME` is unset and tools are not all on `PATH`. Node commands require process-local `OPENSSL_CONF=/dev/null`; npm/Google Storage DNS resolves. `/dev/kvm` exists; AVD startup previously segfaulted in emulator `RenderThread`. Wireless ADB is connected to the physical Android 17 device. Firebase CLI readbacks work, but the documented active gcloud identity lacks access for IAM, Storage and billing reads.

## Latest acceptance update — 2026-12-04

The [Phase 2.1 acceptance matrix](PHASE_2_1_ACCEPTANCE_MATRIX.md) is the current status source. Identity connected tests passed 10/10, Passenger 5/5 plus one screenshot-only skip, Partner 9/9 plus one screenshot-only skip; focused large-text and IME cases passed on the Samsung SM-A366B running Android 17. Eight clean synthetic app captures are saved under `docs/screenshots/phase-2.1-device/large-text/{en-GB,fil-PH}/`. The owner removed TalkBack-specific acceptance from all phases; it is not deferred or pending. The test app locale and font scale, system locale, and accessibility settings were restored to their original values; `wm size` remains 1080×2340 and density 450. Live phone/Partner flows, App Check provider/token reconciliation, and legal/retention decisions remain open. Phase 2.1 is not accepted and Phase 3 has not started.

## Owner-gate continuation — 2026-12-04

At that historical checkpoint `adb devices -l` was empty and no device setting changed. The owner later removed TalkBack-specific implementation/testing/acceptance from all phases. App Check's aggregate and direct provider reads still disagree; active Firebase CLI 15.34.1 uses distinct `batchGet` and per-app `GET` paths, without proving which provider response is stale. No token exchange was retried during the one-day throttle. The owner register contains the least-read access matrix, corrected gcloud instructions, phone setup, Partner approval request, and deletion/retention decisions. Phase 2.1 remains open.
