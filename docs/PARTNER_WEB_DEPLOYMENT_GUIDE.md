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

## M14 verification checkpoint — 7 December 2026

- Firebase CLI readback confirms the registered Partner Web app, project, SDK config, and `recaptcha-enterprise` App Check provider. The provider is configured with a 3600-second token TTL; its site key matches a project reCAPTCHA key whose allowlist includes `treep-c0e36-partner.web.app`, `treep-c0e36-partner.firebaseapp.com`, and `treep-partner.aesprt.com`. The app-to-key binding is confirmed; do not broaden the key's domain allowlist.
- The ignored local file `config/firebase/.env.live-development.local` was populated from the registered SDK/App Check config with file mode `0600`. No environment values are committed or recorded here. The exact `live-development` Partner build passed with the expected project and app configuration, emulators off, and fixture activation disabled.
- Firebase App Check service readback reports `UNENFORCED` for Identity Toolkit, Cloud Firestore, and Cloud Storage. No enforcement settings were changed. The readback does not establish per-callable Cloud Functions enforcement.
- Identity Toolkit Admin API readback returned nine authorized domains; all three requested Partner domains are already present:
  - `treep-c0e36-partner.web.app`
  - `treep-c0e36-partner.firebaseapp.com`
  - `treep-partner.aesprt.com`
  No Auth domain change is required. Google and Phone are enabled. Email/Password is also enabled, differing from the original architecture; preserve it unless separately approved. Add the actual preview hostname only after deployment and owner review.
- The Partner API key is available in the registered SDK config, but API Keys API list and the documented key-string lookup both returned HTTP 403 `PERMISSION_DENIED`. The exact key resource and its restrictions therefore remain unverified. No key was rotated or edited. Do not change the shared Public/Admin key. If a correction is required, scope browser referrers to the exact Partner domains and actual preview hostname; confirm required APIs from verified SDK/network evidence before editing.
- App Check's `recaptcha-enterprise` binding, 3600-second TTL, and allowed Partner domains are verified. No reCAPTCHA change is required. Service-level enforcement remains `UNENFORCED` for Identity Toolkit, Firestore, and Storage; no product-level enforcement was changed. Callable Functions use shared source options with `enforceAppCheck: !isEmulator` (`firebase/functions/src/phase2.ts:32`), passed to the operations callable factories. This is source evidence only; deployed callable behavior was not tested.
- The production npm audit still reports four high findings (`firebase` 12.19.0, `@firebase/firestore` 4.17.2, `@firebase/firestore-compat` 0.4.14, and `@grpc/grpc-js` 1.9.16). The npm advisory chain traces these parent findings to `@grpc/grpc-js`. The Partner bundle's Rollup module graph includes Firestore browser modules but includes zero `@grpc/grpc-js` or `@grpc/proto-loader` modules. Firestore's browser export (`dist/index.esm.js`) does not import gRPC; its Node export (`dist/index.node.mjs`) does. The two published gRPC advisories target Node gRPC server/TLS handling and are not reachable from this browser artifact. The repository audit findings remain present and are not remediated.
- Local service-worker source review: registration is production-build-only; the worker handles same-origin GETs, uses network-first navigation with the cached root as the offline fallback, and cache-first for versioned `/assets/` files and the manifest. It does not intercept Firebase/API or cross-origin requests. Hosting applies `no-cache` to the worker and non-asset files and one-year immutable caching only to `/assets/**`. This is source/configuration evidence, not deployed browser validation.
- Artifact manifest SHA-256: `09f1dcb58a4f4f9307bf72ad9ab621d32aeeaac9ea475254fbf95636e249ede9` (12 files, 969,697 bytes; largest JavaScript chunk 387,493 bytes). This identifies the local build only; it has not been deployed.
- No preview was deployed because API-key restrictions could not be verified. No preview URL, release ID, or expiration exists, and no deployed screenshots or browser checks are claimed. No Auth or reCAPTCHA changes are pending.

## Separate App Check enforcement plan

The current service-level states are not a preview prerequisite and must not be changed automatically:

1. Keep the current Auth, Firestore, and Storage enforcement modes unchanged during M14.
2. Verify deployed callable versions and their App Check configuration; source currently sets `enforceAppCheck: !isEmulator` and passes the shared options to Partner operation factories.
3. Use a staging project or owner-approved non-mutating test to confirm valid tokens are accepted and missing/invalid tokens are rejected by representative callables.
4. Review App Check metrics and client readiness separately for Auth, Firestore, and Storage. Propose one service at a time, with an owner-approved window and a recorded previous mode.
5. After each separately approved enforcement change, verify expected rejection/acceptance behavior and retain a rollback to that service's recorded prior mode.

Do not enable project-wide enforcement as part of M14. Never deploy to the live Hosting channel or change shared Firebase configuration as part of the preview.
