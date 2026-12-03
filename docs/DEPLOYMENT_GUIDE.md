# Deployment guide

## Phase 2.2 Public site local review

The Public app builds static HTML for `/`, `/privacy-policy`, `/terms-of-service`, `/account-deletion`, and a 404 page, with route-specific titles and descriptions. `npm run build:web:public` builds and prerenders the production-mode local artifact; `npm --workspace @treep/public-web run build:live-development` runs the existing live-development config guard and builds the same pages for the current dev environment. Neither command deploys. Start a local static preview with `npm --workspace @treep/public-web run preview -- --host 127.0.0.1` (Vite serves on port 4173 by default). For Firebase Hosting route/header validation, run `npm --workspace @treep/public-web run test:hosting`; it starts a local demo-project Hosting Emulator and tests the Public output on port 5005. Browser authoring checks run with `npm --workspace @treep/public-web run test:e2e`. Complete legal review copies can be regenerated with `npm --workspace @treep/public-web run export:legal-review`. Lighthouse results are local mobile-emulation measurements, not live traffic data.

The Firebase Hosting `public` target serves the prerendered legal files through exact route rewrites and the static 404 page. Public CSP/security headers are scoped only to this target; Admin Hosting settings are unchanged. Draft legal pages are `noindex`, have no effective date, and must not be treated as production policies. The Account Deletion page is informational only; it does not provide an external deletion request flow or meet Google Play account-deletion requirements by itself. The existing canonical base `https://treep-c0e36.web.app` is the live-development Public URL; no production domain has been approved. A `robots.txt` Allow directive lets crawlers read the `noindex` metadata. There is no sitemap until a production domain is confirmed.

## Owner-approved Phase 2.2 development preview

The completed Public build was deployed to project `treep-c0e36`, existing Public site/target `treep-c0e36` / `public`, using this command:

```sh
firebase hosting:channel:deploy phase-2-2-review-2026-12-03 --project treep-c0e36 --only public --expires 7d --no-authorized-domains
```

- Preview URL: <https://treep-c0e36--phase-2-2-review-2026-12-03-serf0som.web.app>
- Channel: `phase-2-2-review-2026-12-03`
- Release/version: `603c03c3a6ef18c2`
- Deployed: 2026-12-03 02:51:26 Asia/Manila; channel expires 2026-12-10 02:51:20 Asia/Manila.
- Site mapping: Public `treep-c0e36`; Admin remains the separate `treep-c0e36-admin` site. The existing live Public release (`treep-c0e36.web.app`, channel release timestamp 2026-12-02 22:27:08) was not replaced. `--no-authorized-domains` avoided Authentication authorized-domain synchronization.
- Scope was limited to the Public Hosting preview. No Admin Hosting, Functions, Firestore Rules/indexes, Storage Rules, Authentication, or IAM resource was deployed or modified.

Preview URLs are publicly accessible to anyone who knows the URL; Firebase Hosting preview channels do not provide URL-level access restriction. `noindex`/`nofollow` signals to crawlers but is not access control. The seven-day expiration limits preview duration, not who can access it. Do not place confidential material on this preview. The owner authorized its use for review while the legal pages retain conspicuous development-draft labels.

The live preview test command is:

```sh
TREEP_PUBLIC_PREVIEW_URL=https://treep-c0e36--phase-2-2-review-2026-12-03-serf0som.web.app npm --workspace @treep/public-web run test:preview
```

At deployment, `build:live-development` (including `tsc --noEmit` and four-route prerender), preview Playwright, the local Firebase Hosting Emulator Playwright suite, response/security headers, hashed-asset caching, route metadata, and generated artifact credential scans all passed. The eight deployed screenshots are stored at `docs/screenshots/phase-2.2/development-preview/`; deployed mobile-emulation Lighthouse results are in `PROGRESS.md`.

To remove the review preview without affecting the live site:

```sh
firebase hosting:channel:delete phase-2-2-review-2026-12-03 --project treep-c0e36 --site treep-c0e36
```

The channel also has the seven-day expiry above. For a future replacement of the live Public channel or a production launch, obtain separate explicit owner approval, build and inspect the Public artifact, obtain legal review/approval for policy text, and deploy only `hosting:public`. Do not activate these draft pages as production consent documents or deploy Admin/backend resources with the website change.

## Phase 2.2 permanent development release

After reviewing the preview, the owner authorized promotion of the exact verified version to the permanent development channel. The deployed command was:

```sh
firebase hosting:clone treep-c0e36@603c03c3a6ef18c2 treep-c0e36:live --project treep-c0e36
```

Firebase readback confirms Public site `treep-c0e36`, channel `live`, now references finalized version `603c03c3a6ef18c2` (22 files, 367,896 bytes). Live release record `1796249147773000` finalized at `2026-12-02T22:05:47.773Z` (2026-12-03 06:05:47 Asia/Manila). The permanent development URL is <https://treep-c0e36.web.app>. The temporary preview is unchanged and expires on 10 December 2026. Admin Hosting and Firebase backend resources were not part of the promotion.

Previous live Public version captured before promotion: `b465da79a10db282`, release `1796221628493000`, finalized at `2026-12-02T14:27:08.288Z`. To roll back the live Public channel to that version:

```sh
firebase hosting:clone treep-c0e36@b465da79a10db282 treep-c0e36:live --project treep-c0e36
```

Post-promotion verification returned HTTP 200 for `/`, `/privacy-policy`, `/terms-of-service`, and `/account-deletion`, and HTTP 404 for an unknown route. The preview browser suite was rerun against the permanent URL and passed 20/20, including direct route refresh, mobile/desktop interactions, route metadata, legal draft/noindex labels, accessible controls and browser error checks. The permanent HTML pages retain `noindex, nofollow`. Firebase's `X-Robots-Tag: noindex` response header is injected for preview channels and is not present on the permanent live channel; the HTML metadata remains. CSP, HSTS, frame/content-type/referrer/permissions headers and branding assets were read back from each route. The operation cloned the finalized preview version; it did not rebuild or change the reviewed site assets.

This live channel is the owner's development deployment only. Legal drafts remain unapproved and inactive as consent policies; no effective date was added. This is not a commercial production launch or legal approval. Phase 2.1 live validation and Phase 3 authorization remain outstanding.

## Environments

Development and staging use independent Firebase project aliases, app configs, payment test keys, Maps keys, Storage documents, and test identities. Production config is protected and cannot be loaded by local debug variants. Keep the project ID/region and app ID visible in build metadata and admin environment banner.

## Continuous integration

On pull request: static checks, dependency/security checks, Kotlin unit tests/builds, TypeScript lint/typecheck/build, Functions tests, Firebase Rules/Storage Emulator tests, and web tests. Deploy previews only to isolated non-production projects/Hosting channels. Require reviewed approval and protected environment for staging and production.

Phase 1 provides `.github/workflows/ci.yml`. It builds Passenger and Partner `devDebug` and `stagingDebug` variants, runs shared Kotlin unit tests, type-checks/builds the Admin and Public Vite workspaces, and runs Firestore/Storage rules tests against the local Emulator Suite. The workflow has no deploy steps and does not access Firebase cloud projects. Release signing, dependency scanning policy, web feature tests, Functions behavior tests, and deploy previews are later work.

## Release sequence

1. Build signed release artifacts from a tagged commit using protected signing secrets.
2. Deploy Functions and rules/indexes to staging; run Emulator/contract smoke tests before deployment and staging end-to-end after it.
3. Deploy admin/public Hosting to staging preview sites and validate locale, deep links, legal links, permissions, and share pages.
4. Confirm provider test/live mode and payment webhook endpoint/secrets are environment-correct. Run test-mode payment/refund cases.
5. For production, obtain owner approval, legal/payment/operator gates, backup/rollback plan, migration compatibility review, and change window.
6. Deploy compatible rules/indexes/functions first as required by migration order, then web assets and staged Android release. Monitor errors, latency, inventory reconciliation, webhook backlog, refund state and budget alerts.

## Web and backend

Use separate Firebase Hosting targets for Admin and Public. Admin requires allowlisted platform role and audited functions; public Hosting contains only approved public content. Functions are second-generation, region-aligned where available, Node 22 baseline subject to current Firebase support, with per-function limits, concurrency, timeouts and least-privilege service identity. Secrets are bound only to functions that need them.

## Rollback and recovery

Use immutable release tags and retain prior web assets. Rollback code/config when compatible; never roll back a payment or ledger event by deleting history. Rules rollback is reviewed carefully because permissive changes can expose data. Firestore schema changes are additive/versioned before readers depend on them; do not assume database-region rollback is possible. Test backup/restore and emergency access procedures in non-production before launch.

## Monitoring and incident response

Set alerts for function errors/latency, webhook failures/backlog, expired holds, inventory invariant mismatch, payment reconciliation lag, refund failures, auth abuse, denied-rule spikes, storage access anomalies, Maps quota, crash-free sessions, Hosting errors, and budget thresholds. Define on-call owner, provider contacts, customer messaging, privacy incident escalation, audit preservation, and rollback authority before pilot.

## Super Admin redesign — Admin-only deployment plan

No deployment was made during the 3 December 2026 final validation. The verified Admin target is `admin`, mapped in `.firebaserc` to Hosting site `treep-c0e36-admin` in project `treep-c0e36`. `firebase hosting:sites:list` confirmed the site, and the read-only live channel lookup confirmed that `live` currently serves finalized version `f43ef12088863eaa`, release `1796251639087000`. Preserve that active version as the rollback target for the next Admin-only release:

```sh
firebase hosting:clone treep-c0e36-admin@f43ef12088863eaa treep-c0e36-admin:live --project treep-c0e36
```

After owner approval, build the live-development configuration from the reviewed commit, then deploy only the Admin target:

```sh
npm --workspace @treep/admin-web run build -- --mode live-development
firebase deploy --only hosting:admin --project treep-c0e36
```

This target serves `apps/admin-web/dist` with the SPA rewrite and existing Admin security/cache headers. Do not include `hosting:public`, Functions, Firestore indexes/Rules, Storage Rules, IAM, Authentication, or App Check in the deployment. The project configuration and `.firebaserc` were not changed in this validation.

Both supported Admin domains, `https://treep-c0e36-admin.web.app/` and `https://treep-admin.aesprt.com/`, returned HTTP 200 during the read-only check and showed the current Admin release timestamp/security headers. They map to the same Admin Hosting site, so one Admin-only deployment updates both. After an approved release, smoke-test root and deep links on both domains, Google account selection, App Check-backed authenticated dashboard/queue reads, unprivileged-account denial, private-document access, review transitions/audit history, sign-out/session restoration, response headers and hashed asset caching. If the smoke test fails, clone the recorded `f43ef12088863eaa` version back to `live` with the command above. No deploy or rollback command was executed.

This is a live-development Hosting plan, not production launch approval. Dependency findings remain documented in [SECURITY_DEPENDENCY_AUDIT.md](SECURITY_DEPENDENCY_AUDIT.md); review them before a production promotion.

## Phase 2.1 live-development execution record

The owner approved the live-development provisioning and deployment scope for project `treep-c0e36`. Existing Singapore Firestore and Storage resources and existing Admin/Public web registrations were reused. The default Hosting site is the Public target; one separate Admin Hosting site was created because no Admin site existed. No duplicate web app, project, database, or bucket was created. Staging and production remain independent and unprovisioned.

1. Registered/reused Android apps for `com.aedev.treep.dev` and `com.aedev.treep.partner.dev`; retrieved separate, ignored flavor-specific configurations and registered the current debug fingerprints. Existing Admin and Public web apps were reused. Google provider state and authorized Auth domains were inspected; Google live sign-in has not been performed. Two fictional phone numbers were configured without sending SMS.
2. Registered Android debug App Check tokens for both apps and verified their REST token exchange. Live callable probes rejected requests with absent or invalid App Check and reached the authentication guard with a valid token. Admin/Public web reCAPTCHA Enterprise keys are associated with the expected app registrations and authorized domains; both deployed pages loaded the Enterprise scripts without browser errors. A web token was not directly inspected. Firestore/Storage App Check enforcement remains off pending metrics review; callable enforcement remains on.
3. Deployed the reviewed Phase 2 Firestore and Storage Rules and index manifest. Firebase readback matched both source rule files; all 13 composite indexes are `READY`. No verification document was uploaded to live Storage. 26 callable Functions were deployed to `asia-southeast1` on Node.js 22 with zero minimum and two maximum instances; the emulator-only expiry function was not included. A 30-day Artifact Registry cleanup policy was set and read back.
4. Mapped the Public target to existing site `treep-c0e36`; created the separate Admin site `treep-c0e36-admin`. Both Admin and Public live-development Vite builds deployed. Live root/deep-link, response headers and immutable hashed-asset cache checks passed.
5. Admin and Public TypeScript checks and live-development builds passed. Local Functions domain, Firestore/Storage Rules, Firebase environment, Kotlin and emulator integration tests passed (see `PROGRESS.md` and `TESTING_STRATEGY.md`). Both Android apps built and launched; live authentication was not completed.

Before deployment, the prior deny-all Firestore and Storage rules were saved under `firebase/rollback/live-development/2026-12-02/`. These are rollback references, not a recommendation to restore deny-all access without review. The first Functions deploy created the functions but exited non-zero while trying to set up artifact cleanup; after configuring and reading back the 30-day cleanup policy, the deployment inventory confirmed all 26 functions active.

## Remaining authorization and integration gates

The explicitly authorized Super Admin grant is now applied and read-back verified. Live Admin authentication, protected dashboard reads, refresh/session restoration, logout/relogin, and denial of an unprivileged account passed on `treep-c0e36-admin.web.app`. The custom Admin domain's restricted reCAPTCHA Enterprise allowlist was updated by the owner; subsequent sign-in, App Check-backed protected reads, session restoration and logout/relogin passed.

Passenger and Partner signed-in workflows, live Philippine phone verification, profile/onboarding, document upload, Admin verification review actions, and signed-in cross-account access tests remain open. The current fictional phone numbers use NANP format and do not pass the app's Philippine-only phone validation; no safe fictional Philippine number range was established and no real SMS was sent. Production Play Integrity/App Check, final policy content, data retention, and malware scanning remain unresolved. Do not deploy Security Rules without review.

The live Functions runtime identity is the default Compute service account with project-level `roles/editor`. This is broader than least privilege; no IAM permissions were changed. The specific proposed identities, permission set, scopes, and staged migration are recorded below and require owner approval before implementation. Do not remove the existing Editor binding until other workloads and service dependencies are inventoried and the migrated callables are tested. The deployed limits remain zero minimum/two maximum instances per function.

The Storage bucket currently has Uniform bucket-level access disabled and Public Access Prevention inherited. Bucket IAM and ACL inventories showed no public principal; the bucket had no objects to inspect for object ACLs or Firebase download-token metadata. No live verification document was uploaded. The Admin client uses authenticated Firebase Storage SDK `getBytes()` and creates a local object URL for preview. Anonymous reads of a nonexistent verification path returned 403. Firebase Storage JSON API responses supplied wildcard CORS for Admin, Public, and unrelated origins, while the tested XML endpoint supplied no allow-origin header; therefore Admin-only CORS is not enforced by the observed JSON retrieval path. Keep Firebase Storage Rules and authentication as the access control. No bucket setting was changed.

Before enabling Uniform bucket-level access (UBLA), inspect actual ACL/object access dependencies, test authenticated SDK upload/read/delete behavior using synthetic documents, and stage the migration. UBLA disables object ACL use and cannot be disabled after 90 consecutive days. Review effective inherited Public Access Prevention (PAP), bucket IAM, and tokenized download URL exposure separately; PAP does not replace Rules or revoke bearer download tokens. Obtain owner approval before applying UBLA/PAP or changing CORS. Keep cross-account and anonymous denial tests in the rollout checklist.

The Billing Budgets API list request returned `PERMISSION_DENIED` with an API-consumer error indicating the API had not been used or was disabled; no budget settings were read or changed. Ask a billing administrator to enable `billingbudgets.googleapis.com` for that API consumer project, then grant Billing Account Viewer for read-only review. Billing Account Costs Manager is needed only if the owner authorizes budget changes. Suggested notification thresholds are PHP 500, PHP 1,000, PHP 2,000. Budget alerts and the Functions 0/2 instance limits are not hard spending caps.

The owner-authorized account identity and grant were confirmed, but the owner deferred device sign-in and ADC setup. Resume the trusted bootstrap only after those prerequisites are complete. The completion URLs are [Treep Admin](https://treep-c0e36-admin.web.app) and [Treep Public](https://treep-c0e36.web.app); both were previously deployed and inspected, with no Hosting deployment during final validation.

Costs depend on usage. Functions, Storage, real SMS, reCAPTCHA assessments beyond allowance, Firestore operations, Hosting transfer and logs can incur charges. Set Cloud Billing budget alerts (alerts do not cap spending), review API quotas and SMS region controls, monitor Firestore read/write counts and Storage bytes, set appropriate log retention, and restrict any future Maps keys by app and API. Review the [Firebase pricing page](https://firebase.google.com/pricing/) and [Functions locations](https://firebase.google.com/docs/functions/locations) for current rates and tiers.

### Proposed Cloud Functions runtime IAM migration (approval required)

Inspection of the 26 deployed callable sources found Auth user reads throughout the workflows; custom-claim update and token revocation only in the platform-role mutation; object existence/metadata/download reads for server-side verification-file checks; Firestore reads/writes; structured platform logs; and no task queue, Pub/Sub, email, or other task/service integration.

| Function group | Proposed runtime identity | Proposed permissions and scope |
|---|---|---|
| 25 ordinary profile, onboarding, invitation, verification, and account-request callables | `treep-fn-runtime-live-dev@treep-c0e36.iam.gserviceaccount.com` | `roles/datastore.user` with a database-resource IAM condition limited to `projects/treep-c0e36/databases/(default)`; `roles/firebaseauth.viewer` at the project for `getUser`; custom bucket-scoped role containing `storage.objects.get` only. |
| `setPlatformRole` callable | `treep-fn-platform-role-live-dev@treep-c0e36.iam.gserviceaccount.com` | Same Firestore and Storage scope; custom project role limited to Firebase Auth `users.get` and `users.update` for role claims/token revocation. Keep this identity limited to this privileged callable. |

Neither identity should receive Owner or Editor. Function request App Check verification is handled by the callable platform; runtime code has no separate App Check IAM call. Functions logger output goes to the platform log stream and no direct Cloud Logging API call was found, so do not add a log-writer role unless implementation changes. The Firestore database condition and custom roles must be validated with Policy Simulator and canary calls; retain Admin SDK server-side checks because Admin SDK bypasses Security Rules. Keep the managed Cloud Functions/Cloud Run service-agent bindings and grant deployer `iam.serviceAccountUser` only to the deployment principal as needed. First inventory every other workload using the default Compute service account, create/test the identities, deploy representative normal and privileged canaries, migrate all 26 in staged batches, rerun integration/authorization tests, monitor failures, and only then seek separate approval before removing the old project-wide Editor binding. No IAM changes have been applied.


## Super Admin login fix — live execution status

The initial message `This account does not have Treep Admin access` was caused by absent/unrecognized role claims on the intended Google account; its canonical private profile was also missing. An earlier popup selected another Google identity, which was correctly denied. The Admin UI now forces explicit Google account selection, refreshes claims once on restored sessions when needed, clears privileged state on denial, and reports App Check, domain, stale-session, and backend permission failures distinctly. Server guards and Rules remain enabled.

The existing, previously authorized UID was verified against its exact enabled Google Auth record and bootstrapped with owner ADC. The trusted script created only a minimal private active `users/{uid}` profile, set matching `SUPER_ADMIN` and role-version records in Auth custom claims/Firestore, recorded a deterministic audit event, revoked refresh tokens, and verified readback. Idempotent replay passed. No passenger/partner enrollment, public profile, consent record, client-side role write, or other privileged user was involved. Do not paste credentials or tokens into chat or source files. Previously cached CLI grants were revoked after token material appeared in diagnostic output; the owner reauthenticated.

Admin production and live-development builds passed. Trusted bootstrap tests passed 2/2; Functions domain tests 2/2; Firestore/Storage Rules tests 6/6. The existing Admin bundle-size advisory and Java `sun.misc.Unsafe` warning from the Rules Emulator are non-blocking. The Admin UI changes deployed only to Hosting site `treep-c0e36-admin`: version `f43ef12088863eaa`, release `1796251639087000`. The Firebase-hosted Admin domain passed live Google sign-in, dashboard/navigation, protected dashboard reads, refresh/session restoration, logout/relogin, and denial for an unprivileged account. No unexpected browser console errors occurred on this host. No backend, Rules, IAM, Authentication configuration, Public Hosting, or Android resource was deployed/changed. Afterward, the owner updated only the existing restricted reCAPTCHA key's allowed-domain list in console; App Check enforcement and the rest of the key configuration were not changed.

Both `treep-c0e36-admin.web.app` and `treep-admin.aesprt.com` are Firebase Auth authorized domains and Google sign-in is enabled. The owner added the custom host to the existing Treep: Super Admin reCAPTCHA Enterprise key's allowed domains. Live validation after the console change confirmed custom-domain sign-in, App Check-backed protected queue reads, refresh/session restoration, logout/relogin, and a clean browser console. The active gcloud identity cannot independently read back Enterprise key domains; the restricted configuration was verified by successful token-backed callable behavior. Two-domain Admin login acceptance passed.

Previous Admin Hosting version `6d4f58ff87ecb5f0` / release `1796221628454000` is retained for rollback:

```sh
firebase hosting:clone treep-c0e36-admin@6d4f58ff87ecb5f0 treep-c0e36-admin:live --project treep-c0e36
```

The live Public website was not changed. Phase 2.1 remains open for the custom-domain App Check test and unrelated Passenger/Partner/phone, IAM, Storage, billing and legal/retention gates. Phase 3 has not started.
