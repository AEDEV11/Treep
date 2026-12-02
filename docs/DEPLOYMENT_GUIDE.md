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

## Phase 2.1 development approval plan

Reuse the existing Singapore Firestore database, Singapore Firebase bucket, and default Hosting site on `treep-c0e36`. Map the default site to `public` after confirming its content and create one separate `admin` site after approval. Confirm site ID availability before creating it. Keep staging and production independent.

1. Register the exact two dev Android packages and separate Admin and Public web apps. Add the debug certificate fingerprints, confirm OAuth exchange and authorized Hosting domains, and configure fictional phone numbers. The existing registrations remain available for inventory.
2. Configure Android debug and web reCAPTCHA Enterprise App Check. Validate attestation and inspect metrics before enabling product enforcement on Firestore or Storage. Live callables require App Check.
3. Confirm billing ownership and approve first deployment. Billing is already linked. Review current Rules releases, IAM, bucket public access prevention and uniform access before uploading synthetic files. Verify Storage Rules cross-service access to Firestore and scope browser CORS for authenticated Admin document reads to approved Admin origins. Review the Cloud Run, build, artifact registry and other API requirements for Functions deployment.
4. Deploy reviewed Phase 2 Rules and indexes, then 26 live callables in Singapore using Node 22. Each callable is configured for zero minimum and two maximum instances. The expiry callable is exported only under the demo Functions emulator. Use explicit project selection on each reviewed Firebase CLI command.
5. Map both Hosting targets to the reviewed site IDs with `firebase target:apply hosting TARGET SITE --project treep-c0e36`. Build both workspace apps with `npm --workspace @treep/admin-web run build -- --mode live-development` and the equivalent Public command. Deploy only the approved targets with `--project treep-c0e36`. The Hosting config uses SPA rewrites, safe response headers and separate HTML and hashed-asset cache policies.
6. After the owner confirms the existing administrator UID and approves the grant, use trusted Application Default Credentials and run `node scripts/live-development/bootstrap-admin.mjs --project treep-c0e36 --uid UID` to preflight. Apply using `--apply --owner-approval REFERENCE` under an auditable IAM identity. The script requires an initialized active profile and supports a retry using the same approval reference. Sign in again to refresh claims.
7. Run synthetic Passenger, Partner, Admin and security walkthroughs on the deployed environment. Validate valid and missing App Check tokens and confirm rejected cross-account reads and protected actions. Use no customer documents.

Costs depend on usage. Functions, Storage, real SMS, reCAPTCHA assessments beyond allowance, Firestore operations, Hosting transfer and logs can incur charges. Set Cloud Billing budget alerts (alerts do not cap spending), review API quotas and SMS region controls, monitor Firestore read/write counts and Storage bytes, set appropriate log retention, and restrict any future Maps keys by app and API. Review the [Firebase pricing page](https://firebase.google.com/pricing/) and [Functions locations](https://firebase.google.com/docs/functions/locations) for current rates and tiers.
