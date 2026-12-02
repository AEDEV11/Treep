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
