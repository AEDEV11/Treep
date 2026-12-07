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
- M12 local quality: strict build passes and 3 Partner domain unit tests pass. Chrome runtime/visual/Axe validation is blocked because no Chrome executable is available.
- M13 CI: Partner build and unit test steps added to the existing web/emulator job; dependency audit thresholds remain unchanged.
- Existing live Phase 3 blockers remain retained.
- M14 isolated Hosting preview: owner-authorized; project/app/site/Auth/App Check verified; deployment awaits redacted API-key restriction evidence.
- M15 live Firebase acceptance: blocked pending M14 preview acceptance and separately authorized synthetic identities/scenarios.
- M16 visual/feature acceptance: blocked pending desktop/mobile Chrome evidence and explicit owner sign-off.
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
- The Partner SDK's API key could not be matched to a Google Cloud API key resource: API Keys API list and the documented key-string lookup returned HTTP 403 `PERMISSION_DENIED`. No key was changed. This is the remaining M14 infrastructure readback blocker.
- Current App Check service states remain `UNENFORCED` for Identity Toolkit, Firestore, and Storage. Source uses `enforceAppCheck: !isEmulator` for the shared callable options, but no deployed behavior probe was run. No project-level enforcement changed.
- The owner reports completing Partner API key restrictions in Cloud Console. This is owner-confirmed, not independently verified; previous API Keys API reads returned `PERMISSION_DENIED`. No further denied API calls were attempted. A redacted Console readback of resource identity, project, website referrers, and allowed API services is still required before deployment.
- Rebuilt with `npm --workspace @treep/partner-web run build -- --mode live-development`; type-check and Vite build passed. The 12-file artifact is 966,971 bytes with sorted-file SHA-256 manifest `175338f74d0f0d52211a56334640e938662849dc0e43bc3664260f9e4a1a5e14`. Its project, Partner App ID, API key, and App Check site key match the registered local config. Emulator connections are disabled; no fixture values, debug token values, placeholders, or source maps are present.
- After tightening fixture guards, the Rollup graph contains 2 Firestore browser modules, 0 Firestore Compat modules, 0 `@grpc/grpc-js`, 0 `@grpc/proto-loader`, and 0 fixture repository modules. The existing four npm dependency findings remain documented and unsuppressed.
- The focused approved-owner Playwright test passed 2/2 across desktop and mobile, confirming development fixtures still work. Existing full regression evidence remains accepted; it was not repeated.
- Local service-worker review confirms production-only registration, same-origin GET handling, network-first navigation with cached-root fallback, and caching limited to same-origin assets/manifest. Firebase/API and cross-origin requests are not intercepted. Hosting keeps the worker/non-assets `no-cache` and hashed assets immutable; deployed browser behavior remains untested.
- Pre-deployment Hosting baseline: Public release `1796632531422000` / version `72e237ed9e97c589`; Admin release `1796528461597000` / version `06892f0128921c61`; Partner live channel has no current release and was last updated `2026-12-07T09:26:07.723708967Z`. No Partner preview channel was listed. This baseline will be checked again after preview deployment.
- M14 preview remains blocked pending the redacted API-key Console readback. No preview URL, release ID, expiry, or deployed screenshots exist.

Exact next step: verify the owner's redacted API-key Console readback against the Partner SDK key and required Firebase API services. If correct, deploy only the isolated preview with `--no-authorized-domains`; then verify the generated hostname, request approval for any exact domain additions, and capture deployed evidence at the required viewports. M15 remains blocked until preview acceptance, approved synthetic identities/actions, and the existing Phase 3 blockers are addressed. Product-level App Check enforcement remains a separate staged plan requiring owner approval.
