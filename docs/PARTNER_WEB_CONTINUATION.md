# Partner Web continuation

## Branch and baseline

- Branch: `feat/partner-web-pwa`
- Baseline: latest synchronized `main`
- Native Android application remains unchanged and retained.
- Untracked `core/common/bin/` is excluded.

## Current milestone

- M0 repository audit and parity analysis: complete and committed.
- M1 Partner workspace foundation: strict React/TypeScript/Vite build passes; shared branding and Firebase bootstrap are connected; PWA manifest/service worker shell is present.
- M2 application shell: desktop sidebar, compact mobile bottom navigation, responsive cards/forms, status states, approved brand assets, and reduced-motion support implemented.
- M3 authentication/identity: Google sign-in and Firebase phone OTP entry are integrated; Auth state, profile synchronization, and server-derived Partner access gate are implemented.
- M4 beginner setup: independent-driver/fleet-role selection and existing verification-status continuation are integrated behind server responses.
- M5–M10 operations: dashboard, vehicles, drivers, assignments, routes, guided trip drafts, manual bookings, manifests, profile language, notification preferences, and account-deletion request UI are implemented behind existing callables.
- M11 PWA: manifest, approved brand icons, static service-worker shell, and safe-update registration are implemented.
- M12 local quality: accepted Partner strict build, 7/7 unit tests, 12/12 Playwright/Axe checks, Firebase Rules emulator 6/6, and Partner Android unit/lint results are recorded. The M14 preview was exercised with the verified cached Playwright Chromium.
- M13 CI: Partner build and unit test steps added to the existing web/emulator job; dependency audit thresholds remain unchanged.
- Existing live Phase 3 blockers remain retained.
- M14 isolated Hosting preview: deployed and browser-validated; preview-host Auth, reCAPTCHA, and Partner API-key entries are present. A controlled phone test sign-in succeeded for the verified existing synthetic account; workspace restoration after refresh and sign-out passed. Google OAuth remains unverified after the approved key-referrer correction.
- M15 live Firebase acceptance: readiness matrix prepared; blocked pending a safe resolution/verification path for the Google Auth 403 and the preserved Passenger-isolation, private-document-preview, malware-scanning, deployed-Rules-parity, and dependency blockers.
- M16 visual/feature acceptance: desktop/mobile screenshots and browser checks are recorded; explicit owner visual/role sign-off remains pending.
- M17 production: blocked by unresolved live Phase 3 gates and separate deployment/legal/security approval.
- M18 Android retirement: not started and remains explicitly prohibited until verified parity and separate owner approval.
- Validation pass — 7 December 2026:
  - Chromium and Playwright runtime were resolved using the existing Playwright browser cache and installed Chromium.
  - Partner strict build passes.
  - 7 meaningful domain and validation tests pass.
  - Desktop and mobile Playwright welcome/Axe tests pass.
  - 320, 360, 430, 768, 1024, 1280, and 1920px overflow matrix is automated.
  - Real desktop/mobile screenshots are saved under `docs/screenshots/partner-web/`.
  - Authentication, onboarding, role-scoped operations, live emulator workflows, and owner visual acceptance remain unverified.
- Final regression attempt — 7 December 2026:
  - All web workspace builds passed.
  - Partner unit tests: 7/7 passed.
  - Partner Playwright/Axe: 6/6 passed.
  - Admin unit tests: 4/4 passed.
  - Public production build and prerender passed.
  - Production npm audit retains 4 existing high Firebase gRPC-chain advisories.
  - Firebase rules emulator check was blocked because the installed runtime is below Java 21.
  - Android Partner unit/lint check was blocked because no Android SDK location is configured.
- M14 infrastructure preparation — 7 December 2026:
  - Dedicated Partner web app already exists: `Treep: Partner Web`, app ID `1:385697829243:web:0d78dabccb382b81cfadde`.
  - Dedicated Partner Hosting site already exists: `treep-c0e36-partner`.
  - Repository `.firebaserc` and `firebase.json` now prepare target `partner` and SPA headers/caching.
  - Protected fixture seams are build-gated to Vite development mode and cannot activate in production artifacts.
  - Android SDK configured locally at `/home/jimac/Android/Sdk`; JDK 21+ installation remains required.
  - Live Auth provider, authorized-domain, and App Check inventory could not be authorized with the current CLI read scope; Firebase Console owner verification remains required.

## Exact next step

## 7 December 2026 continuation recovery

- Repository recovered from `6009a92`; the working branch remains `feat/partner-web-pwa`.
- Exact npm dependencies restored with `npm ci`.
- Partner strict production build passed.
- Partner unit tests passed 7/7.
- Firebase Rules emulator tests passed 6/6 with JDK 25.
- Partner Android unit-test and lint tasks passed.
- Partner Playwright and Axe tests passed 12/12 after adding isolated development fixture servers.
- Partner Hosting configuration now resolves as a separate top-level `partner` target with `treep-c0e36-partner`.
- Production dependency audit retains 4 existing high Firebase/gRPC-chain advisories; root audit retains 19 vulnerabilities (13 moderate, 6 high).

## M14 infrastructure and preview preflight — 7 December 2026

- Owner authorized only the isolated `partner-web-migration` Hosting preview. No production deployment or live operational mutation is authorized.
- Firebase CLI 15.37.0 confirms project `treep-c0e36`, target `partner`, site `treep-c0e36-partner`, the registered Partner Web App ID, and its SDK configuration. The ignored local live-development environment was restored from that registered configuration with restrictive file permissions.
- App Check `recaptcha-enterprise` is registered for the Partner Web app with 3600-second token TTL. Its site key matches a listed project reCAPTCHA key whose domains include the Firebase Hosting, Firebase Auth, and custom Partner domains.
- Current App Check service status is `UNENFORCED` for Identity Toolkit, Firestore, and Storage. No enforcement setting was changed. Callable source enables App Check outside emulator mode; deployed callable behavior remains unverified.
- Identity Toolkit Admin API verification returned nine authorized domains; all three Partner domains are present. Google and Phone are enabled; Email/Password is also enabled and unchanged. No Auth domain addition is required.
- At that 7 December checkpoint, the owner-supplied redacted `gcloud services api-keys describe` readback for `projects/385697829243/locations/global/keys/0ab25c93-2d58-40ac-8c3e-b20e167c72f0` in `treep-c0e36` / `385697829243`, combined with the owner's prior confirmation that this resource matches the registered Partner SDK key, reconciled its identity. The current exact referrers and API services are recorded in the deployment guide; the later owner-approved Auth-domain referrer addition is documented below.
- Current App Check service states remain `UNENFORCED` for Identity Toolkit, Firestore, and Storage. Source uses `enforceAppCheck: !isEmulator` for the shared callable options, but no deployed behavior probe was run. No project-level enforcement changed.
- Earlier API Keys API list and key-string lookup attempts returned `PERMISSION_DENIED`; these were not retried. The owner later supplied the redacted resource readback recorded above, which cleared the API-key verification gate before the isolated deployment.
- Rebuilt with `npm --workspace @treep/partner-web run build -- --mode live-development`; type-check and Vite build passed. The 12-file artifact is 966,971 bytes with sorted-file SHA-256 manifest `175338f74d0f0d52211a56334640e938662849dc0e43bc3664260f9e4a1a5e14`. Its project, Partner App ID, API key, and App Check site key match the registered local config. Emulator connections are disabled; no fixture values, debug token values, placeholders, or source maps are present.
- After tightening fixture guards, the Rollup graph contains 2 Firestore browser modules, 0 Firestore Compat modules, 0 `@grpc/grpc-js`, 0 `@grpc/proto-loader`, and 0 fixture repository modules. The existing four npm dependency findings remain documented and unsuppressed.
- The focused approved-owner Playwright test passed 2/2 across desktop and mobile, confirming development fixtures still work. Existing full regression evidence remains accepted; it was not repeated.
- Local service-worker review confirms production-only registration, same-origin GET handling, network-first navigation with cached-root fallback, and caching limited to same-origin assets/manifest. Firebase/API and cross-origin requests are not intercepted. Hosting keeps the worker/non-assets `no-cache` and hashed assets immutable; deployed browser behavior remains untested.
- A deployed browser run exposed a Partner CSP `connect-src` omission for reCAPTCHA Enterprise. The Partner CSP was corrected to allow only `https://www.google.com` and `https://www.recaptcha.net` for connections, then the same isolated preview channel was updated. No Firebase project settings changed.
- Final preview: `https://treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app`, release `1796660415736000`, version `83fae1c508f3b3a9`, expires `2026-12-14T16:20:02.046646326Z`. The 12 deployed files byte-hash match the local artifact manifest `175338f74d0f0d52211a56334640e938662849dc0e43bc3664260f9e4a1a5e14`.
- Browser acceptance passed at 390, 768, 1440, and 1920px: no horizontal overflow, welcome and Auth entry UI present, no production fixture content, manifest and active service worker valid, direct `/vehicles` Hosting fallback and refresh work, zero Axe violations, and zero console/page errors after the CSP correction. reCAPTCHA Enterprise bootstrap requests returned HTTP 200. No Auth sign-in, App Check token exchange, or operational mutation was attempted.
- Post-deployment verification confirms Public release `1796632531422000` / version `72e237ed9e97c589` and Admin release `1796528461597000` / version `06892f0128921c61` are unchanged; Partner live still has no current release. Preview-host additions are not in the existing Auth, reCAPTCHA, or API-key allowlists. Exact proposed entries are in the deployment guide; none were applied.
- M14 isolated preview deployment and unauthenticated browser acceptance passed. Authenticated flows remain pending owner approval for exact preview-host additions. No production Hosting, Functions, Rules, indexes, or live operational data were deployed or changed.

Exact next step at this preflight checkpoint: obtain owner approval before adding the preview hostname to Authentication, reCAPTCHA Enterprise, and Partner API-key allowlists. This checkpoint was superseded by the authenticated-acceptance update below.

## M14 authenticated-acceptance update — 8 December 2026

- Read-only readbacks after owner approval found all three exact preview-host entries already present: Authentication authorized domain `treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app`; Partner reCAPTCHA allowed domain with the same hostname; and Partner API-key referrer `https://treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app/*`. The Auth allowlist has 10 domains; the preview and project Auth domain `treep-c0e36.firebaseapp.com` are present, as are the three base Partner domains. Phone and Email/Password are enabled in the current Identity Toolkit config. Google was previously reported enabled, but its provider flag is not exposed by this config readback.
- Partner API key resource `projects/385697829243/locations/global/keys/0ab25c93-2d58-40ac-8c3e-b20e167c72f0` has five browser referrers: the three base Partner domains, the actual preview hostname, and `https://treep-c0e36.firebaseapp.com/*`. The final Auth-domain referrer was appended after explicit owner approval; all 26 allowed API services, including `identitytoolkit.googleapis.com`, remain unchanged, with no method-level restrictions.
- The reCAPTCHA Enterprise key matches the live-development Partner SDK site key and project. Its four allowed domains are the three base Partner domains plus the actual preview hostname. Unrestricted access remains disabled, and required Identity Toolkit, App Check, and reCAPTCHA Enterprise services are enabled.
- A CSP correction was required to make the authenticated paths testable. The final Partner-only preview release is version `b5601df74da8b6eb` at `https://treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app`, released 2026-12-08 00:40:33 +08:00 and expiring 2026-12-15 00:40:20 +08:00. It adds only the exact Google helper script, regional Functions callable, and project Auth iframe origins. It does not change application source or the verified artifact manifest.
- Playwright Chromium verified Firebase initialization, Google entry, phone entry, and the Google popup opening at the Firebase Auth handler; Google helper requests returned HTTP 200. The popup was intentionally closed without entering credentials. A later Identity Toolkit `getProjectConfig` request through `www.googleapis.com` returned HTTP 403 `PERMISSION_DENIED` with “Permission denied on the service”; the Auth helper then reported it could not verify the app domain. The owner-approved exact Auth-domain referrer has since been appended to the Partner key. The denied SDK read was not retried under the same principal, so whether this correction resolves OAuth remains unknown. Google sign-in is not accepted.
- App Check token generation/exchange succeeded (HTTP 200). With that token attached, an unauthenticated `getPolicyDocuments` call returned HTTP 401 / `functions/unauthenticated`, consistent with reaching the server Auth guard after App Check validation. Callable source sets `enforceAppCheck: !isEmulator`; this does not change or establish project-wide Auth/Firestore/Storage enforcement. The endpoint checks identity before reading policy and has no rate-limit or business-record write on the unauthenticated path. No Auth sign-in or authenticated read had been attempted at this checkpoint; the later controlled test is recorded below.
- Before sign-in, source review found automatic live side effects: `ensureUserProfile` merges `users/{uid}` and `publicProfiles/{uid}`, refreshing profile/provider data and timestamps or creating missing documents; it reads policy versions but does not record policy acceptance or create memberships. `_rateLimits` documents are also written for profile initialization and the two startup verification/membership read callables. The owner later explicitly approved these writes for one existing synthetic account.
- Read-only checks verified that the supplied operator/workspace reference and verification request map to an existing Firebase Auth account and profile, with an ACTIVE `INDEPENDENT_DRIVER` membership. The Auth UID matches the request's applicant UID and is distinct from the operator ID; the account has Google and Phone providers. The UID is omitted from this report.
- The prior form's startup-write selection was later explicitly confirmed by the owner for this one existing synthetic identity. No account was created. See the controlled phone-authentication follow-up below for the result.

M15 readiness matrix is expanded in the acceptance document. The existing synthetic identity is verified. Google OAuth remains gated pending redacted owner diagnostics. Preserve the Passenger discovery isolation, private document preview, malware-scanning, deployed Rules parity, and four high dependency findings as blockers.

## M14 controlled phone-authentication follow-up — 8 December 2026

- The owner explicitly approved one test after the fictional Auth test entry was verified, and approved the exact automatic profile/rate-limit writes for the existing synthetic account. Read-only Identity Toolkit checks confirmed Phone is enabled, a test entry is configured, and the existing account's phone matches a configured test entry. The comparison was performed in memory; no phone number or test code was printed or recorded.
- The owner entered the test number and code privately in the integrated browser. The existing Firebase Auth account signed in successfully; no account was created. The Partner preview restored the existing `INDEPENDENT_DRIVER` workspace, and its read-only operations dashboard loaded.
- Reloading the preview restored the authenticated workspace. Using the app's Sign out control returned to the welcome/authentication entry. This verifies session persistence through refresh and sign-out for the controlled test.
- Authenticated startup profile and `_rateLimits` writes were within the explicit approval. No trip, booking, passenger, membership, consent, vehicle, driver, route, or other operational data was intentionally mutated.
- The preview had a successful App Check token exchange (HTTP 200) and an authenticated dashboard load. The source configures callable enforcement with `enforceAppCheck: !isEmulator`; this is evidence for the tested callable path only, not project-wide Auth/Firestore/Storage enforcement. The earlier unauthenticated read-only callable returned HTTP 401 / `functions/unauthenticated`.
- The existing Auth UID was matched to the verification request applicant and active membership in memory; the UID and profile PII are omitted from this document. Membership remains `INDEPENDENT_DRIVER` / `ACTIVE`.
- The integrated browser logged `requestStorageAccess: Permission denied` and reCAPTCHA Enterprise `clr` POSTs canceled with `ERR_ABORTED` around sign-in/refresh. The test sign-in, dashboard load, refresh restoration, and sign-out succeeded; these events are retained as non-clean console/network evidence, not silently discarded.
- Google OAuth remains unverified after the owner-approved `https://treep-c0e36.firebaseapp.com/*` API-key referrer addition. The previously denied Identity Toolkit read was not retried under the same principal. The owner will provide redacted Console/API diagnostics before this gate is revisited.

M14 authenticated phone acceptance passed for the existing synthetic account. Google OAuth coverage remains pending; project-wide App Check service enforcement remains `UNENFORCED`. Preserve all existing M15/Phase 3 blockers.
