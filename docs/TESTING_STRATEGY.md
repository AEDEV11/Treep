# Testing strategy — Phase 2

Phase 2 verification uses local emulator/synthetic data. Exact build/test evidence and limitations are recorded in `PROGRESS.md`. Emulator suites require serial execution or a single shared Emulator Suite instance because they bind the same Auth/Firestore/Functions/Storage ports and filesystem state.

## Implemented test layers

- Kotlin JVM tests: **11 passed** across phone number normalization/validation, session-state resolution, environment/bootstrap behavior and design tokens.
- Compose UI tests: Passenger public-before-auth welcome, Partner entry/account type choice, verification additional-information/resubmission rendering, and OTP input validation with fake auth actions. Sources compile; runtime has not been verified because the available host emulators could not boot (see `PROGRESS.md`).
- Android app instrumentation tests: both app shells show a recoverable configuration error when production Firebase config is absent, instead of silently connecting to emulators. Sources compile; runtime has not been executed.
- Functions domain tests: **2 passed** for allowed/denied verification transitions and structured invalid-transition errors.
- Firestore/Storage Rules tests: **6 passed** covering owner profile/privacy, immutable protected fields, public-profile allowlist behavior, operator tenant scope, assignment/versioned reviewer access, private document upload/read, MIME/size/state constraints, cross-account denial and submitted-document immutability.
- Emulator integration test: **1 passed** synthetic passenger profile/consent/deletion request; Auth emulator phone OTP wrong/correct code; partner draft/document submission; super admin role grant and self/passenger escalation rejection; unassigned reviewer denial; request-more-info/revision resubmission/rejection/resubmission/approval; operator invite, expiry/replay denial and membership revoke.
- Android build: Passenger and Partner dev, staging and prod debug variants assemble successfully. Instrumentation source compilation succeeds for all three targets.
- Web/Functions checks: Admin and Public TypeScript/Vite production builds and callable Functions TypeScript compilation pass.
- Super Admin browser E2E: Playwright drives an authenticated synthetic `SUPER_ADMIN` through the real Admin client against Auth, Firestore, Functions and Storage emulators. It creates synthetic queue states and a synthetic private PDF; it uses the trusted emulator bootstrap and loopback-only project guard. Screenshots and axe accessibility scans are part of `npm run test:admin:ui`.
- Public browser E2E: `npm --workspace @treep/public-web run test:e2e` checks public routes, navigation, mobile behavior, metadata, accessibility, responsive widths and browser errors.

## Current local workflow

The complete emulator test creates synthetic Auth users and one valid synthetic PDF in Firebase Storage emulator; it never includes real identity data. Auth emulator supplies the phone verification code through its local emulator endpoint. The test bootstraps roles directly through Admin SDK/emulator and then validates the callable API and Rules boundaries. The separate Admin browser harness signs in through the Auth emulator UI, provisions only a synthetic role in the Emulator Suite, then uses the same client guards and protected functions as the app. Neither harness is live Google OAuth or live SMS evidence. The existing emulator-only Functions configuration does not enforce App Check, so these local runs do not validate live App Check.

## Deferred / incomplete coverage

- Android Compose tests are present and compile; full instrumentation requires a bootable Android emulator. In this run, API 37 emulator segfaulted (exit 139) and API 35 AVD timed out on a pending snapshot. A successful Gradle unit/build run does not imply instrumentation execution.
- Storage signature validation is exercised indirectly by integration for a valid PDF; negative malformed-byte/signature tests and raster image decoder coverage remain incomplete.
- Additional-information, reject and approve transitions are covered in one local integration journey. Exhaustive transition pairs, concurrency/race cases, rate-limit behavior, every error code, expiry scheduled behavior, profile photo upload, invitation wrong-contact and all membership revocation races need more tests.
- Live OAuth, SMS delivery, Android App Check attestation and Web reCAPTCHA verification require approved Firebase project configuration and cannot be claimed locally.
- No production/staging deployment, legal compliance, malware scanning, retention cleanup or production-scale load behavior is tested.

## Super Admin final validation — 3 December 2026

### Approved corrected release smoke tests

Before deploying the exact approved manifest `90c8f32b690bd9f6b5982781a05bc73a500a091927ab730aa9c49175603d6d36`, compiled Chromium preview passed at 1440×900 and 390×844 with visible branded login/Google control, nonblank root, JS/CSS loading, reload, no page exception, failed asset or overflow. The local artifact was not rebuilt. Three screenshots without account or verification data are in [the corrected deployment screenshots](screenshots/super-admin-corrected-deployment/).

After Admin-only release `1796268066596000`, fresh headless Chromium contexts on both Admin domains loaded the corrected hashed assets and login, with no app script exception or failed Admin asset. Headless reCAPTCHA Enterprise/App Check token exchange returned 403 and Google logged storage-access denial, so headless App Check validation was inconclusive. In the interactive browser, both domains passed authorized Google account selection, logout/relogin, session restoration, backend-sourced dashboard metrics and protected empty-queue reads with no browser warnings/errors. An unprivileged account received the expected Admin-access denial on the custom domain. Protected callable success supports App Check operation in that session; raw token contents and direct Auth claim/profile values were not inspected.

Interactive dashboard and queue were checked at 1920×1080, 1440×900, 1280×800, 768×1024 and 390×844 with no horizontal overflow. The expanded/collapsed sidebar, mobile menu, account menu, filters, loading state and empty state were exercised. The live queue has no records, so pagination, document preview and review decisions remain untested live; the compiled emulator suite covers those paths with synthetic data. No live review mutation was performed. Firefox/WebKit executables were unavailable.

### Compiled Admin release gate after runtime crash

The failed Hosting artifact was reproduced locally using Vite preview: HTTP 200, empty `#root`, and `TypeError: l is not a constructor`. The Vite dev server did not reproduce it. This is why the release gate now tests compiled output, not only dev-server behavior.

- `npm run test:admin:ui:compiled` builds emulator-mode Admin output, serves it with Vite preview, and runs the full synthetic authenticated browser suite against Auth, Firestore, Functions and Storage emulators. It checks same-origin asset failures and does not rewrite the committed screenshots. The final run passed all flows and 1920, 1440, 1280, 1024, 768 and 390 px responsive checks after waiting for fonts and two animation frames before width measurement. An earlier run encountered a transient mobile drawer overflow assertion; the repeat and final run passed after this measurement settling change.
- Build the live-development artifact with `npm --workspace @treep/admin-web run build -- --mode live-development`, then run `npm --workspace @treep/admin-web run test:e2e:compiled-live`. Chromium checks the compiled login at 1440×900 and 390×844, initial load and reload, nonempty root, assets, console/page errors and overflow. Both passed. Firefox/WebKit were attempted but their Playwright browser executables are unavailable, so those browser engines are unverified.
- The current local preview origin is not authorized for live Firebase Google sign-in. Compiled local tests therefore do not prove live OAuth, reCAPTCHA/App Check, protected live reads or unauthorized-account denial. Those checks remain the post-approval live smoke gate; never perform verification approval/rejection solely for smoke testing.

The corrected live-development artifact manifest is `90c8f32b690bd9f6b5982781a05bc73a500a091927ab730aa9c49175603d6d36`. The existing dev-server Admin UI suite also passed, as did Phase 2 integration (1/1), Rules (6/6), Functions domain (2/2), bootstrap (2/2), Admin production/live-development typecheck/build and `git diff --check`. Only Admin build/test scripts changed, so the earlier Public regression remains applicable. These were the pre-deployment local results; the corrected Admin version is now live as recorded above.

The authenticated Admin E2E command is `npm run test:admin:ui`. It provisions 27 synthetic applications across the supported statuses, a private emulator PDF, an authenticated synthetic administrator and reviewer history. It covers backend-sourced dashboard/queue data, filters, pagination, loading/empty/error states, the private preview, required review reasons, approve/reject/request-information/suspend actions, audit history, sign-out, re-login and session restoration. It refuses non-loopback emulator endpoints or a project other than `demo-treep`. It does not grant a live role or edit production security configuration.

Responsive overflow/clipping checks run for dashboard, queue and details at 1920×1080, 1440×900, 1280×800, 1024×768, 768×1024 and 390×844. Axe WCAG 2.2 AA returned zero violations on login, desktop/mobile dashboard, queue, details, approval/rejection dialogs and mobile navigation. Login keyboard order, Escape behavior, focus restoration after review refresh, and mobile navigation keyboard behavior passed. Representative screenshots are stored at `docs/screenshots/super-admin-emulator-validation/`.

Final local regression run: Admin production/live-development builds, Public production/prerender, Public E2E (19 passed, 1 Hosting-only test skipped), Admin authenticated emulator E2E, Phase 2 integration (1/1), Rules (6/6), Functions domain tests (2/2), trusted bootstrap tests (2/2), `git diff --check`. Current and parent dependency audits are unchanged at 20 package rows (6 high, 14 moderate); the Functions audit is clear. See `SECURITY_DEPENDENCY_AUDIT.md` for exposure and remediation detail.

## Phase 3+ future test scenarios

Trip capacity races, payment reconciliation/webhook/refund cases, route coverage, manifest authorization, vehicle/driver overlap, Maps and offline operations remain future-phase tests. Their appearance in the original plan does not mean those features exist in this codebase.

## Exit criteria

Both mobile apps, Admin/Public web and Functions compile; required local Auth/Firestore/Storage/Functions scenarios pass; rules deny unauthorized access; results and warnings are recorded; no unhandled critical defect remains. Production integration readiness additionally requires external provider/configuration/legal/security gates and separate owner authorization.

## Phase 2.1

Phase 2.1 passed six Rules tests and the full synthetic verification journey on `demo-treep` using a single Functions emulator worker. On an Android 17 USB device, six shared Compose tests and both unavailable-configuration app tests passed after the Espresso 3.7.0 and UI fixes.

Live-development verification on 2 December 2026:

- Admin and Public TypeScript checks and `--mode live-development` builds passed; both sites are deployed and load their expected sign-in/landing shells with no browser console errors.
- Passenger and Partner live-development APKs assembled and launched on the Android 17 USB device. Their separately registered App Check debug tokens exchanged successfully. Callable probes without a token and with an invalid token were rejected; a valid token reached the callable's authentication guard. This verifies the App Check gate, not a signed-in workflow.
- Firebase readback confirmed deployed Firestore/Storage Rules match the local files and all 13 composite indexes are `READY`. `npm run test:rules` passed **6/6** locally. Functions domain tests passed **2/2**; the emulator integration journey passed **1/1**.
- A valid web App Check token was not directly inspected. Both deployed sites loaded the registered reCAPTCHA Enterprise scripts without console errors. No Android Google sign-in, phone OTP, or real SMS was performed. Two Firebase fictional phone numbers are configured, but their NANP format does not pass the app's Philippine-only phone entry validation.
- No live user profile, partner application, verification document, Admin review, invitation, or cross-account authorization workflow was exercised. These require a synthetic Auth identity, an owner-authorized Admin UID, and approved live policy/checklist documents. Do not grant an Admin role without the exact authorized UID.

Firebase live authentication and the full Admin verification workflow remain pending those gates. No production or staging services were provisioned.

The normal parallel Functions Emulator run timed out during the long integration scenario in this environment. The runner now uses `--inspect-functions=9229`, which serializes Functions execution; the serialized rerun passed 1/1. This changes local test scheduling only and does not alter deployed Functions.

### Final Phase 2.1 regression run — 2 December 2026

- Admin and Public TypeScript checks and live-development Vite builds passed. Production-mode isolation builds also passed. The Admin live-development JS chunk is 742.89 kB and triggers Vite's advisory; Public has no matching advisory.
- Passenger and Partner `assembleDevDebug` passed with live-development config. Shared Kotlin JVM suites passed **12/12**; Passenger and Partner app unit test tasks had no test sources. Instrumentation sources compiled for identity and both apps. The connected instrumentation command was attempted but did not run because no device was attached.
- Functions TypeScript compilation and domain tests passed **2/2**. The combined Emulator Suite run passed **6/6** Firestore/Storage Rules tests and **1/1** serialized integration workflow. Emulator integration covered synthetic Auth OTP wrong/correct code behavior, profile/partner/verification lifecycle, invitation expiry/replay denial, and membership revocation. This is emulator evidence, not live SMS or live workflow evidence.
- Live configuration readback matched the existing Admin and Public app registrations and their separate App Check site keys. Hosted pages loaded reCAPTCHA Enterprise scripts. No direct web token acquisition, token acceptance by a protected callable, signed-in live user journey, or live document access was tested.
- Live anonymous requests to a synthetic nonexistent verification path returned 403. JSON API CORS was wildcard across the tested origins; the tested XML endpoint had no allow-origin response. This confirms that CORS is not an authorization test. The live bucket had no objects, so document upload/download-token and object-level ACL tests could not be run.
- The trusted Super Admin bootstrap was not run because the owner deferred device profile initialization and ADC setup. No live SMS, Google OAuth, Passenger/Partner profile, onboarding, verification submission, or Admin review was performed.

Known output: emulator tooling emitted a Java `sun.misc.Unsafe` deprecation warning. Android library-stripping warnings for `libandroidx.graphics.path.so` and `libdatastore_shared_counter.so` remain documented from earlier builds; these were packaged unstripped and no runtime/security issue was identified. The Admin bundle warning is an optimization item, not a build failure.
