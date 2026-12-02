# Deployment guide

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

## Phase 2.1 live-development execution record

The owner approved the live-development provisioning and deployment scope for project `treep-c0e36`. Existing Singapore Firestore and Storage resources and existing Admin/Public web registrations were reused. The default Hosting site is the Public target; one separate Admin Hosting site was created because no Admin site existed. No duplicate web app, project, database, or bucket was created. Staging and production remain independent and unprovisioned.

1. Registered/reused Android apps for `com.aedev.treep.dev` and `com.aedev.treep.partner.dev`; retrieved separate, ignored flavor-specific configurations and registered the current debug fingerprints. Existing Admin and Public web apps were reused. Google provider state and authorized Auth domains were inspected; Google live sign-in has not been performed. Two fictional phone numbers were configured without sending SMS.
2. Registered Android debug App Check tokens for both apps and verified their REST token exchange. Live callable probes rejected requests with absent or invalid App Check and reached the authentication guard with a valid token. Admin/Public web reCAPTCHA Enterprise keys are associated with the expected app registrations and authorized domains; both deployed pages loaded the Enterprise scripts without browser errors. A web token was not directly inspected. Firestore/Storage App Check enforcement remains off pending metrics review; callable enforcement remains on.
3. Deployed the reviewed Phase 2 Firestore and Storage Rules and index manifest. Firebase readback matched both source rule files; all 13 composite indexes are `READY`. No verification document was uploaded to live Storage. 26 callable Functions were deployed to `asia-southeast1` on Node.js 22 with zero minimum and two maximum instances; the emulator-only expiry function was not included. A 30-day Artifact Registry cleanup policy was set and read back.
4. Mapped the Public target to existing site `treep-c0e36`; created the separate Admin site `treep-c0e36-admin`. Both Admin and Public live-development Vite builds deployed. Live root/deep-link, response headers and immutable hashed-asset cache checks passed.
5. Admin and Public TypeScript checks and live-development builds passed. Local Functions domain, Firestore/Storage Rules, Firebase environment, Kotlin and emulator integration tests passed (see `PROGRESS.md` and `TESTING_STRATEGY.md`). Both Android apps built and launched; live authentication was not completed.

Before deployment, the prior deny-all Firestore and Storage rules were saved under `firebase/rollback/live-development/2026-12-02/`. These are rollback references, not a recommendation to restore deny-all access without review. The first Functions deploy created the functions but exited non-zero while trying to set up artifact cleanup; after configuring and reading back the 30-day cleanup policy, the deployment inventory confirmed all 26 functions active.

## Remaining authorization and integration gates

The owner has not supplied an authorized Firebase Auth UID for Super Admin. No privileged role was granted. Consequently, live policy/checklist documents have not been approved or seeded, and live Admin review, user profile completion, partner onboarding, private document upload, and verification workflows remain untested. The bootstrap procedure remains `node scripts/live-development/bootstrap-admin.mjs --project treep-c0e36 --uid UID`; preflight first, then apply only after the owner provides the exact UID and explicit grant approval. Never infer authorization from an email address.

The current fictional phone numbers use NANP format and do not pass the app's Philippine-only phone entry validation. No real SMS was sent. Google OAuth, live profile creation, upload validation, Firestore/Storage access from signed-in users, Admin review, and browser UI end-to-end tests remain pending. Production Play Integrity/App Check, final policy content, data retention, and malware scanning remain unresolved. No Security Rules are to be deployed again without review.

The live Functions runtime identity is the default Compute service account with project-level `roles/editor`. This is broader than least privilege; no IAM permissions were changed. Before live user data or production, create and test a dedicated runtime identity with only the Firebase Auth, Firestore, Storage, and logging permissions the functions require, then remove the Editor binding. The Storage bucket has uniform access disabled and public access prevention inherited. CORS metadata matches the Admin-origin GET config in `firebase/storage.cors.json`, but the XML API preflight returned no allow-origin header and Firebase Storage returned wildcard CORS for both site origins; effective Admin-only CORS is unverified, and Rules remain the authorization boundary. No verification objects were uploaded. The billing budgets API returned `PERMISSION_DENIED`, so existing alert thresholds could not be verified; the owner should review Cloud Billing > Budgets and grant read access if an automated inventory is needed.

Costs depend on usage. Functions, Storage, real SMS, reCAPTCHA assessments beyond allowance, Firestore operations, Hosting transfer and logs can incur charges. Set Cloud Billing budget alerts (alerts do not cap spending), review API quotas and SMS region controls, monitor Firestore read/write counts and Storage bytes, set appropriate log retention, and restrict any future Maps keys by app and API. Review the [Firebase pricing page](https://firebase.google.com/pricing/) and [Functions locations](https://firebase.google.com/docs/functions/locations) for current rates and tiers.
