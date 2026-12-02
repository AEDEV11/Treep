# Firebase setup

## Environment plan

Create separate projects after owner approval. Proposed IDs are treep-dev, treep-staging, treep-prod; each must be checked for global uniqueness and correct owner/billing account. Register Passenger Android, Partner Android, Admin web, and Public web apps in each applicable environment. Production has no development/test users or permissive rules.

Use Android product flavors/build variants with non-production application ID suffixes and environment-specific resources. Base production package IDs are com.aedev.treep and com.aedev.treep.partner. Separate web config per environment; no production config in local or preview builds.

## Region and billing

Proposed Firestore region is asia-southeast1 (Singapore), with Functions/Storage co-located where the products support it. No strict Philippines-only residency requirement was stated. Obtain owner approval and legal/privacy review before creating the production database; Firestore region is a creation-time choice. Current official docs list Singapore and regional location/SLA/pricing tradeoffs: [Firestore locations](https://firebase.google.com/docs/firestore/locations).

Functions, scheduled work, Storage, payment, phone verification, and related Google Cloud use require Blaze/Google Cloud billing or have per-use charges. Do not describe the system as entirely free. Set budgets and alerts, check quotas and Maps billing, restrict service accounts, and verify storage bucket location/plan terms before uploading sensitive documents.

## Services and safeguards

Enable Auth phone and Google providers only after consent/legal copy and abuse controls are reviewed. Enable Firestore, Functions v2, Storage, Hosting sites, FCM, App Check, Crashlytics, Analytics, Performance, Remote Config and Emulator Suite as the relevant phase reaches them. Use Play Integrity for production Android and suitable App Check protection for web. Keep development App Check debug tokens out of production.

Use Secret Manager for provider credentials and webhook secrets. Restrict Maps API keys independently by package/signing certificate/API and web origin/API. Never commit google-services files containing environment identifiers when they are intended to be generated/managed separately, service-account JSON, secret values, or live keys.

## Local environment

Document Java/Android Studio/SDK, Node and Firebase CLI versions in the implementation repository at Phase 1. Use Firebase Emulator Suite for Auth, Firestore, Functions, Storage, and Hosting where supported. Maintain seed fixtures clearly marked test-only and reset data between cases. Test rules against emulators before any deployment. Use explicit project aliases and deployment checks that refuse production when environment variables/branch approval do not match.

### Phase 1 implementation

The repository provides `dev`, `staging`, and `prod` aliases in `.firebaserc`; these are proposed IDs only and do not create or register projects. Local emulators run under the separate `demo-treep` ID. `firebase.json` configures Auth (9099), Firestore (8080), Functions (5001), Hosting (5000), Storage (9199), and Emulator UI (4000). The baseline rules deny all Firestore and Storage reads/writes until reviewed rules and role tests are added in a later phase.

Passenger/Partner `devDebug` variants use a nonfunctional `demo-treep` Firebase configuration and connect to the Android Emulator host `10.0.2.2`. Their `devDebug`-only manifest permits local HTTP emulator traffic. Staging variants read app config from user/CI Gradle properties; if those values are incomplete, startup skips Firebase initialization. Production variant fields remain blank throughout Phase 1. No `google-services.json`, live Firebase configuration, or service-account file is committed. Setup instructions and property names are in `config/firebase/README.md`.

Both Vite applications share the web development environment file under `config/firebase/`; Firebase initialization is loaded only when the full environment configuration is present. With emulators enabled, client bootstraps require a `demo-*` project ID and connect to local emulator ports. `npm run test:rules` starts the configured local suite and runs the deny-by-default tests.

## Resource creation checklist

Before provisioning: confirm owner, project IDs, region, billing account, support email/domain, legal links, API owners, IAM roles, data retention, backup/restore needs, budgets, and production change approver. Phase 1 created local emulator configuration only; no Firebase or Google Cloud project/resource was provisioned.
