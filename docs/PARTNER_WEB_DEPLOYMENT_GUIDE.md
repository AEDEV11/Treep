# Partner Web deployment guide

No Firebase resource or Hosting deployment is authorized by source implementation.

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
- Proposed repository target: `partner`.
- Proposed custom domain: `treep-partner.aesprt.com`.
- Public SPA entry: `apps/partner-web/dist`.
- Preview channel ID: `partner-web-migration`.
- Preview target command (after owner approval):
  `npx firebase deploy --project treep-c0e36 --only hosting:partner --config firebase.json`
- Preview channel command:
  `npx firebase hosting:channel:deploy partner-web-migration --project treep-c0e36 --only partner`
- Rollback: Firebase Hosting channel/live previous release can be restored by redeploying the last approved verified artifact through the same target.

Do not deploy until dedicated Partner App Check, authorized domains, and live web configuration are explicitly verified.
