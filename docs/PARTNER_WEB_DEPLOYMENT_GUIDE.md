# Partner Web deployment guide

The owner authorizes only the isolated Partner Hosting preview. Production Hosting, Cloud Functions, Rules, and live operational mutations remain unauthorized.

Before any future preview:

1. Confirm a registered Partner web app and its `treep-c0e36` configuration.
2. Confirm a dedicated App Check reCAPTCHA Enterprise site key and allowed Partner domain.
3. Confirm a distinct Firebase Hosting site and explicit preview target.
4. Confirm Authentication authorized domains.
5. Build exact `apps/partner-web/dist` for emulator/live-development modes.
6. Run CI and dependency review.
7. Obtain explicit owner approval for the preview deployment.
8. Verify routes, Auth, App Check, role guards, PWA installability, and sensitive-data caching.
9. Preserve rollback and do not promote automatically.

## Verified M14 preparation

- Existing web app: `Treep: Partner Web` (`1:385697829243:web:0d78dabccb382b81cfadde`).
- Existing site: `treep-c0e36-partner` (`https://treep-c0e36-partner.web.app`).
- Repository target: `partner`, resolved by Firebase CLI to `treep-c0e36-partner`.
- Proposed custom domain: `treep-partner.aesprt.com`.
- Public SPA entry: `apps/partner-web/dist`.
- Preview channel ID: `partner-web-migration`.
- Firebase CLI 15.37.0 supports `--only partner`, `--expires 7d`, and `--no-authorized-domains`.
- The isolated preview command is:
  `npx firebase hosting:channel:deploy partner-web-migration --project treep-c0e36 --only partner --expires 7d --no-authorized-domains`
- Rollback: Firebase Hosting channel/live previous release can be restored by redeploying the last approved verified artifact through the same target.

## M14 preflight checkpoint — 7 December 2026

- Firebase CLI readback confirms the registered Partner Web app, project, SDK config, and `recaptcha-enterprise` App Check provider. The provider is configured with a 3600-second token TTL; its site key matches a project reCAPTCHA key whose allowlist includes `treep-c0e36-partner.web.app`, `treep-c0e36-partner.firebaseapp.com`, and `treep-partner.aesprt.com`. The app-to-key binding is confirmed; do not broaden the key's domain allowlist.
- The ignored local file `config/firebase/.env.live-development.local` was populated from the registered SDK/App Check config with file mode `0600`. No environment values are committed or recorded here. The exact `live-development` Partner build passed with the expected project and app configuration, emulators off, and fixture activation disabled.
- Firebase App Check service readback reports `UNENFORCED` for Identity Toolkit, Cloud Firestore, and Cloud Storage. No enforcement settings were changed. The readback does not establish per-callable Cloud Functions enforcement.
- Identity Toolkit Admin API readback returned nine authorized domains; all three requested Partner domains are already present:
  - `treep-c0e36-partner.web.app`
  - `treep-c0e36-partner.firebaseapp.com`
  - `treep-partner.aesprt.com`
  No Auth domain change is required. Google and Phone are enabled. Email/Password is also enabled, differing from the original architecture; preserve it unless separately approved. Add the actual preview hostname only after deployment and owner review.
- The owner reports completing the Partner API key configuration in Google Cloud Console. This is owner-confirmed, not independently verified: API Keys API list and the documented key-string lookup previously returned HTTP 403 `PERMISSION_DENIED`. Do not retry those reads, modify IAM, rotate keys, or change the shared Public/Admin keys. Deployment remains gated on a redacted Console readback containing the matching resource identity, project association, exact website referrers, and allowed API services. Any correction must be Partner-only and owner-approved.
- App Check's `recaptcha-enterprise` binding, 3600-second TTL, and allowed Partner domains are verified. No reCAPTCHA change is required. Service-level enforcement remains `UNENFORCED` for Identity Toolkit, Firestore, and Storage; no product-level enforcement was changed. Callable Functions use shared source options with `enforceAppCheck: !isEmulator` (`firebase/functions/src/phase2.ts:32`), passed to the operations callable factories. This is source evidence only; deployed callable behavior was not tested.
- The production npm audit still reports four high findings (`firebase` 12.19.0, `@firebase/firestore` 4.17.2, `@firebase/firestore-compat` 0.4.14, and `@grpc/grpc-js` 1.9.16). The npm advisory chain traces these parent findings to `@grpc/grpc-js`. The final Partner bundle's Rollup module graph includes 2 Firestore browser modules but zero Firestore Compat, `@grpc/grpc-js`, or `@grpc/proto-loader` modules; the fixture repository module is also absent. Firestore's browser export (`dist/index.esm.js`) excludes gRPC; its Node export (`dist/index.node.mjs`) includes it. The published gRPC advisories target Node gRPC server/TLS handling and are not reachable from this browser artifact. Repository audit findings remain present and are not remediated.
- The final build command `npm --workspace @treep/partner-web run build -- --mode live-development` passed TypeScript and Vite. Its 12-file artifact is 966,971 bytes; deterministic sorted-file SHA-256 manifest: `175338f74d0f0d52211a56334640e938662849dc0e43bc3664260f9e4a1a5e14`. In-memory checks confirmed project `treep-c0e36`, Partner App ID, Partner API key, and reCAPTCHA site key match the registered local config; emulator connections are disabled; fixture values, debug-token values, placeholder config, and source maps are absent.
- A focused approved-owner Playwright test passed 2/2 on desktop and mobile after the development-only fixture guard change. Full previously accepted regression results were not repeated.
- Pre-deployment service-worker source review: registration is production-build-only; the worker handles same-origin GETs, uses network-first navigation with the cached root as the offline fallback, and cache-first for versioned `/assets/` files and the manifest. It does not intercept Firebase/API or cross-origin requests. Hosting applies `no-cache` to the worker and non-asset files and one-year immutable caching only to `/assets/**`. Deployed browser behavior was validated as recorded below.
- Pre-deployment live Hosting baseline: Public release `1796632531422000` / version `72e237ed9e97c589`; Admin release `1796528461597000` / version `06892f0128921c61`; Partner live channel has no current release and was last updated `2026-12-07T09:26:07.723708967Z`. The Partner channel list showed only `live`.
- At this checkpoint, the preview had not yet been deployed; final deployment evidence follows.

## Final M14 preview deployment — 8 December 2026

- The owner-provided redacted Google Cloud readback identifies resource `projects/385697829243/locations/global/keys/0ab25c93-2d58-40ac-8c3e-b20e167c72f0` in project `treep-c0e36` / `385697829243`. The owner previously confirmed this resource corresponds to the registered Partner SDK key; the display name is generic and was not used as the identity match. Its website restrictions are exactly:
  - `https://treep-c0e36-partner.web.app/*`
  - `https://treep-c0e36-partner.firebaseapp.com/*`
  - `https://treep-partner.aesprt.com/*`
- The 26-service API allowlist includes the required `identitytoolkit.googleapis.com`, `securetoken.googleapis.com`, `firestore.googleapis.com`, `firebasestorage.googleapis.com`, `firebaseappcheck.googleapis.com`, and `recaptchaenterprise.googleapis.com`. No API key, IAM, Authentication, or reCAPTCHA project configuration was changed.
- The final isolated preview is `https://treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app`. Final release `1796660415736000`, version `83fae1c508f3b3a9`, release time `2026-12-07T16:20:15.736Z`; expiration `2026-12-14T16:20:02.046646326Z` (2026-12-15 00:20:02 +08:00). The same preview channel was redeployed once to correct the Partner CSP `connect-src` for the reCAPTCHA Enterprise bootstrap.
- The final 12-file, 966,971-byte artifact retains manifest SHA-256 `175338f74d0f0d52211a56334640e938662849dc0e43bc3664260f9e4a1a5e14`. All 12 deployed files were fetched from the preview and byte-hash matched to the local artifact.
- Actual browser screenshots:
  - [390 × 844](./screenshots/partner-web/preview/preview-390x844.png)
  - [768 × 1024](./screenshots/partner-web/preview/preview-768x1024.png)
  - [1440 × 900](./screenshots/partner-web/preview/preview-1440x900.png)
  - [1920 × 1080](./screenshots/partner-web/preview/preview-1920x1080.png)
- Playwright Chromium validation: all four viewport responses returned HTTP 200 with no horizontal overflow; welcome screen, Google sign-in entry, and phone entry were present; no fixture text was visible. PWA manifest returned 200 with two icons; the service worker was active and controlling the page. Direct `/vehicles` navigation and refresh returned the SPA shell and retained the path. Axe reported zero violations on mobile and desktop. After the CSP correction there were zero browser console or page errors. No sign-in, OTP, authenticated request, or operational mutation was attempted.
- Firebase initialization completed without a configuration error and the Google sign-in control was enabled. reCAPTCHA Enterprise `enterprise.js`, `anchor`, and `clr` requests returned HTTP 200. No Firebase Auth sign-in or App Check token exchange was triggered, so protected-request acceptance is not claimed.
- The actual preview hostname is not in the existing Authentication, reCAPTCHA Enterprise, or API-key referrer allowlists. Before sign-in or protected App Check-backed requests, obtain owner approval for these exact Partner-only additions:
  - Authentication authorized domain: `treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app`
  - reCAPTCHA Enterprise allowed domain: `treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app`
  - Partner API key HTTP referrer: `https://treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app/*`
  No Firebase infrastructure changes were made; no wildcard domain was added.
- Post-deployment readback confirmed Public release `1796632531422000` / version `72e237ed9e97c589` and Admin release `1796528461597000` / version `06892f0128921c61` remain unchanged. The Partner live channel still has no current release and its update time is unchanged.

M14 isolated preview deployment and unauthenticated browser acceptance passed. Authentication and protected App Check flows remain owner-approval follow-ups for the exact preview-host entries above. Production Hosting, Functions, Rules, indexes, and live operational data were not deployed or mutated.

## Separate App Check enforcement plan

The current service-level states are not a preview prerequisite and must not be changed automatically:

1. Keep the current Auth, Firestore, and Storage enforcement modes unchanged during M14.
2. Verify deployed callable versions and their App Check configuration; source currently sets `enforceAppCheck: !isEmulator` and passes the shared options to Partner operation factories.
3. Use a staging project or owner-approved non-mutating test to confirm valid tokens are accepted and missing/invalid tokens are rejected by representative callables.
4. Review App Check metrics and client readiness separately for Auth, Firestore, and Storage. Propose one service at a time, with an owner-approved window and a recorded previous mode.
5. After each separately approved enforcement change, verify expected rejection/acceptance behavior and retain a rollback to that service's recorded prior mode.

Do not enable project-wide enforcement as part of M14. Never deploy to the live Hosting channel or change shared Firebase configuration as part of the preview.

## M14 authenticated-acceptance readiness — 8 December 2026

- After explicit owner authorization, current readbacks show the preview hostname is already present in the 10-domain Firebase Authentication allowlist, the Partner key's HTTP referrers, and the Partner reCAPTCHA Enterprise key's allowed domains. The SDK Auth domain `treep-c0e36.firebaseapp.com` is also present in Authentication. The current Admin config readback confirms Phone and Email/Password enabled but does not expose Google's provider flag. Google was previously reported enabled; the browser OAuth flow remains unaccepted due the documented Identity Toolkit 403.
- Partner API key `projects/385697829243/locations/global/keys/0ab25c93-2d58-40ac-8c3e-b20e167c72f0` remains browser-referrer restricted. The 26-service allowlist includes `identitytoolkit.googleapis.com` with no method-level restrictions. The project's Identity Toolkit, App Check, and reCAPTCHA Enterprise APIs are enabled.
- The five API-key HTTP referrers are `https://treep-c0e36-partner.web.app/*`, `https://treep-c0e36-partner.firebaseapp.com/*`, `https://treep-partner.aesprt.com/*`, `https://treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app/*`, and `https://treep-c0e36.firebaseapp.com/*`. The final Auth-domain entry was added to the existing Partner key only after explicit owner approval, using append semantics; all previous referrers and API services were preserved.
- The Partner reCAPTCHA Enterprise key matches the local live-development SDK site key and project. Its four allowed domains are `treep-c0e36-partner.firebaseapp.com`, `treep-partner.aesprt.com`, `treep-c0e36-partner.web.app`, and the actual preview hostname. Unrestricted-domain access is false, and the App Check provider remains registered to the Partner Web app.
- The Hosting CSP required three preview-only adjustments for actual browser behavior: allow `apis.google.com` scripts, the exact regional callable host `asia-southeast1-treep-c0e36.cloudfunctions.net`, and the exact Firebase Auth iframe host `treep-c0e36.firebaseapp.com`. These were applied in `firebase.json` and deployed only to the existing Partner preview channel with `--no-authorized-domains`. No CSP violations were observed after the final correction.
- Final preview version is `b5601df74da8b6eb`, released at `2026-12-08 00:40:33 +08:00`, expiring `2026-12-15 00:40:20 +08:00`. The URL remains `https://treep-c0e36-partner--partner-web-migration-s5wt2s4w.web.app`. The exact 12-file artifact was rebuilt and verified against the existing manifest `175338f74d0f0d52211a56334640e938662849dc0e43bc3664260f9e4a1a5e14`; the Hosting API release-resource lookup returned 403, so no release resource ID is claimed.
- Playwright Chromium `chromium-1255` verified the welcome screen, Firebase bootstrap, enabled Google entry, phone-number entry, preview origin, and HTTP 200 response. The Google popup opens at `treep-c0e36.firebaseapp.com`; Google helper requests return HTTP 200. No credentials were entered and the popup was closed.
- Before the Auth-domain referrer addition, the Google Auth flow's legacy `www.googleapis.com/identitytoolkit/v3/relyingparty/getProjectConfig` request returned HTTP 403 `PERMISSION_DENIED` (`Permission denied on the service`), and the Firebase Auth helper reported it could not verify the app domain. This occurred despite the preview Auth domain, preview key referrer, enabled Identity Toolkit API service, and method-unrestricted key target. The owner then authorized and the Partner key received the exact Auth-domain referrer above. The denied SDK read was not retried under the same principal, so whether the addition resolves OAuth remains unverified.
- App Check `getToken` obtained a token; the token exchange returned HTTP 200. With that token attached, a no-auth `getPolicyDocuments` callable returned HTTP 401 / `functions/unauthenticated`, consistent with the request reaching the server Auth guard after App Check validation. Callable source sets `enforceAppCheck: !isEmulator`; this probe does not establish project-wide Auth/Firestore/Storage enforcement. The callable checks identity before its policy read and does not write business records. At this readiness checkpoint, no authenticated call, UID restoration, or phone verification had been attempted; the controlled test is recorded below.
- On the first authenticated state change, the app automatically invokes `ensureUserProfile`: a Firestore transaction merges `users/{uid}` and `publicProfiles/{uid}`, refreshing profile/provider fields and `updatedAt`/`lastLoginAt`, and creating those documents if absent. It reads policy versions but does not write policy acceptance or memberships. The callable also writes `_rateLimits` control records; the startup verification-request and membership reads each write their own rate-limit record. The owner later explicitly approved these exact writes for one existing synthetic account.
- Read-only checks linked the supplied operator/workspace reference and verification request to an existing Firebase Auth account, existing user profile, and ACTIVE `INDEPENDENT_DRIVER` membership. The account has Google and Phone providers; the Firebase UID was verified against the request applicant UID but is not repeated in this report.
- At this readiness checkpoint, phone verification, session persistence, existing UID/workspace restoration, and authenticated sign-out were untested. The controlled phone-authentication follow-up below supersedes this status. M15 remains blocked by Google OAuth uncertainty and the existing Phase 3 blockers.

## M14 controlled phone-authentication follow-up — 8 December 2026

- The owner explicitly approved one phone test after exact test-entry verification and authorized the startup profile/rate-limit writes for the existing synthetic account. Read-only config checks confirmed Phone is enabled, a fictional test entry is configured, and the existing account phone exactly matches a configured test entry. The comparison occurred in memory; no phone number, OTP, or Auth UID was recorded.
- The owner entered the test number and code privately in the integrated browser. Firebase Authentication completed sign-in for the existing account; no account was created. The Partner preview restored the `INDEPENDENT_DRIVER` workspace and loaded its read-only operations dashboard.
- Refresh restored the authenticated workspace; app sign-out returned to the welcome/authentication entry. No trip, booking, passenger, membership, consent, vehicle, driver, route, or other operational data was intentionally mutated.
- An App Check token exchange had returned HTTP 200; the authenticated dashboard loaded with callable source enforcement `enforceAppCheck: !isEmulator`. This is evidence for the tested callable path, not project-wide Auth/Firestore/Storage enforcement, which remains `UNENFORCED`.
- The existing Auth UID was verified against the request applicant and ACTIVE `INDEPENDENT_DRIVER` membership. The UID and profile data are omitted. An unauthenticated read-only callable remains rejected with HTTP 401 / `functions/unauthenticated`.
- The integrated browser logged `requestStorageAccess: Permission denied` and reCAPTCHA `clr` POSTs canceled with `ERR_ABORTED` around sign-in/refresh. Auth, dashboard loading, refresh, and sign-out succeeded; these events are retained as non-clean console/network evidence.
- Google OAuth remains unverified after the owner-approved `https://treep-c0e36.firebaseapp.com/*` API-key referrer addition. The previously denied Identity Toolkit read was not retried under the same principal; the owner will provide redacted Console/API diagnostics before that gate is revisited.

M14 controlled phone-authentication acceptance passed for the existing synthetic account. Google OAuth remains pending; preserve the M15/Phase 3 blockers and do not change project-wide App Check enforcement.
