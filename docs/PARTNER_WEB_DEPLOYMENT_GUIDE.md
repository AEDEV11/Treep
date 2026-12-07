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

- Firebase CLI readback confirms the registered Partner Web app, project, SDK config, and `recaptcha-enterprise` App Check provider. The provider is configured with a 3600-second token TTL; its site key matches a project reCAPTCHA key whose allowlist includes `treep-c0e36-partner.web.app`, `treep-c0e36-partner.firebaseapp.com`, and `treep-partner.aesprt.com`. The earlier audit saying `.web.app` was missing conflicts with this current key inventory. The app-to-key binding is confirmed; do not broaden the key's domain allowlist.
- The ignored local file `config/firebase/.env.live-development.local` was populated from the registered SDK/App Check config with file mode `0600`. No environment values are committed or recorded here. The exact `live-development` Partner build passed with the expected project and app configuration, emulators off, and fixture activation disabled.
- Firebase App Check service readback reports `UNENFORCED` for Identity Toolkit, Cloud Firestore, and Cloud Storage. No enforcement settings were changed. The readback does not establish per-callable Cloud Functions enforcement.
- Current Authentication authorized domains could not be independently read with the installed Google Cloud CLI. The owner's latest audit reported these missing and they remain the proposed additions, subject to owner approval:
  - `treep-c0e36-partner.web.app`
  - `treep-c0e36-partner.firebaseapp.com`
  - `treep-partner.aesprt.com`
  Add the actual preview hostname only after deployment and owner review. Existing Public and Admin domains must remain unchanged.
- The owner's audit reports Email/Password authentication is enabled in addition to Google and Phone. This differs from the original Partner architecture; current provider state could not be independently read. Preserve the existing setting and do not disable it without separate approval.
- The Partner API key is present in the registered SDK config but absent from the previous local environment. Its Google Cloud application/API restrictions could not be verified; do not rotate or edit it. Proposed HTTP-referrer scope, if confirmed necessary, is restricted to the three exact Partner origins above and the actual preview hostname after it exists. Confirm required Firebase APIs from SDK/network evidence before changing API restrictions.
- The production dependency audit still reports four high findings. The Partner browser artifact includes Firestore code (`@firebase/firestore` 4.17.2); the affected advisory's browser reachability is not cleared. `@grpc/grpc-js` 1.9.16 is in the npm graph but its Node gRPC implementation markers were absent from the generated browser chunks. No downgrade, override, suppression, or risk exception was applied.
- Artifact manifest SHA-256: `09f1dcb58a4f4f9307bf72ad9ab621d32aeeaac9ea475254fbf95636e249ede9` (12 files, 969,697 bytes; largest JavaScript chunk 387,493 bytes). This identifies the local build only; it has not been deployed.
- No preview was deployed: Authentication domain status, API key restrictions, App Check enforcement posture, and exact artifact security acceptance remain unresolved. Therefore no preview URL, release ID, or expiration exists, and no deployed screenshots or browser checks are claimed.

Do not deploy until the owner has reviewed the exact Authentication-domain changes, the Partner API key restrictions are verified, and the remaining browser-artifact security risk and App Check enforcement posture have explicit disposition. Never deploy to the live channel or change shared Firebase configuration as part of this preview.
