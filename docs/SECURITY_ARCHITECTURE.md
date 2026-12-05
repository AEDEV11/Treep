# Security architecture — Phase 2

## Refactoring checkpoint — 5 December 2026

Batches 3 and 5 moved Android identity and Partner access state behind client-side domain/data/presentation boundaries. Batch 6 moved Admin callable and private Storage access behind a repository adapter, with authorization gates and stale-session handling in the client application. Batch 7 reorganized static Public pages and shared presentation, with no Firebase dependency. Partner reads still use the existing authenticated callable path, and server authorization remains authoritative. No authentication intent, App Check setup/enforcement, callable contract, server permission, or Firebase configuration changed. Batch 8 only split Admin startup loading and did not change security boundaries. The Partner App Check startup rejection remains a separate blocker; Phase 3 is not accepted.

## Android phone app verification and Enterprise readiness

Firebase Auth uses Play Integrity with the app registration's SHA-256 and falls back automatically to Firebase-hosted reCAPTCHA when needed. The fallback requires the app's SHA-1, an Activity, and an API key usable by `treep-c0e36.firebaseapp.com`. Verify that domain is authorized and the SDK's merged browser callback activity handles the return. Verify both actual APK certificates against the matching Firebase Android app registrations. The SDK owns the challenge and return, while Compose owns the loading, retry, and cancellation state. Activity recreation cancels the local attempt and asks the user to request a new code. OTP text is held only in memory. The resend cooldown complements Firebase server throttling. [Firebase Android phone verification](https://firebase.google.com/docs/auth/android/phone-auth)

Fresh dev APK manifests include Firebase Auth 25.0.0's browsable `RecaptchaActivity`. Both binaries use live Firebase routing. Registration readback, provider behavior and browser callback delivery are separate device and cloud checks.

Cloud API keys support one application restriction type per key. An Android-restricted key cannot also carry a browser referrer restriction. A separate referrer-restricted key is relevant only if Firebase officially supports selecting it for the hosted fallback flow. The shared Android SDK path has no configured second-key selector. Keep the existing Android key restricted and validate the supported arrangement for the hosted Firebase origin before changing key architecture. Confirm enabled and allowed `identitytoolkit.googleapis.com` and `securetoken.googleapis.com`. Firebase App Check uses its own token flow, and the Super Admin App Check key is separate. [Google Cloud API key restrictions](https://docs.cloud.google.com/api-keys/docs/add-restrictions-api-keys)

Phone bot protection and SMS toll fraud defense are both Preview. Current Identity Platform upgrade status is unverified. Confirm the project subtype through an authorized, in-memory read and report only the upgrade boolean. Firebase Auth handles native Play Integrity and the hosted browser fallback. The separate reCAPTCHA SDK is for a future approved Enterprise rollout, which requires Firebase Auth 23.1.0 or later, reCAPTCHA Android 18.5.1 or later, and API 23 or later. Treep uses minimum API 26 and Firebase BoM 35.2.0. Evaluate reCAPTCHA Android 18.9.4 against the resolved release dependencies if that rollout is approved. [Identity Platform integration](https://docs.cloud.google.com/identity-platform/docs/recaptcha-enterprise)

Enabling project-wide phone protection requires Identity Platform, the Identity Toolkit and reCAPTCHA Enterprise APIs, and the Google-managed `service-PROJECT_NUMBER@gcp-sa-identitytoolkit.iam.gserviceaccount.com` identity with `roles/identitytoolkit.serviceAgent`. Confirm existing services, IAM and billing before requesting owner approval for any changes. This applies to phone sign-in, sign-up and SMS MFA clients across the project. With both defenses enforced, a request must pass both assessments before an SMS is sent. Phone rollout planning assumes enforcement only. Inventory and verify all existing Android, web and other SMS clients, including older releases, before switching it on. [SMS defense](https://docs.cloud.google.com/identity-platform/docs/recaptcha-sms)

For an approved isolated pilot, propose a bot threshold of 0.3 and toll-fraud threshold of 0.5, then tune against legitimate request success and carrier impact. Track reCAPTCHA token count, verdict count and SMS toll-fraud score distribution in Cloud Monitoring alongside phone request failures, OTP completion, spend and false positives. Establish a baseline and budget alerts before a project-wide rollout. For rollback, remove the affected protection using the provider-specific flags. To revert both, set phone enforcement to OFF and both SMS scoring flags to false while preserving ordinary Firebase app verification and unrelated provider settings. [Troubleshooting and rollback](https://docs.cloud.google.com/identity-platform/docs/recaptcha-troubleshooting)

Budget for Identity Platform applicable usage and per-SMS charges, plus reCAPTCHA assessment volume. SMS defense can add an assessment. Billing linkage was observed previously, while the current tier, usage and budget remain unverified. Estimate cost using actual SMS destinations and assessment volume before requesting activation approval. [Identity Platform pricing](https://cloud.google.com/identity-platform/pricing), [reCAPTCHA pricing](https://cloud.google.com/security/products/recaptcha#pricing)

The final Admin dependency review and security boundaries are recorded in [SECURITY_DEPENDENCY_AUDIT.md](SECURITY_DEPENDENCY_AUDIT.md). Admin UI validation used synthetic Emulator Suite data only; it did not change live roles, App Check, Authentication, IAM, Functions or Rules.

## Trust boundaries

Firebase Auth supplies identity and verified contact factors. Firebase UID is the canonical person identifier shared by both Android apps. Authentication is separate from authorization: an authenticated user does not gain Partner, operator-member or Admin rights by choosing the Partner app or a partner account type.

Android clients use Firebase Auth, Firestore, Functions and Storage SDKs. Admin SDK callable Functions are the only writers for profile, consent, partner, verification and role data. Admin SDK bypasses Firebase Rules, so each function repeats authentication, active-account, ownership, role, membership, input and state validation. React Admin calls callable functions for protected queue/review data; the web UI is not an authorization boundary.

## Identity and platform authorization

- One UID supports multiple capabilities; linking Google/phone credentials is available where Firebase supports it. Credential conflicts map to recoverable linking errors.
- `ensureUserProfile` initializes idempotently from Auth and server timestamps. It never promotes roles. Profile completion requires current policy acceptance.
- Platform claims contain `platformRole` and `roleVersion`, not fleet memberships. The profile stores the same version/role. Functions compare token claims, current Auth custom claims and Firestore profile; role changes increment the version and revoke refresh tokens. Rules also compare claim version to the current profile.
- Account status is read server-side before protected operations. A stale client claim alone cannot keep a suspended account authorized.
- Operator-specific membership and scopes live in `operatorMembers`; an active owner creates invitations, and acceptance validates the invited verified contact, expiry and single use. Membership revocation updates the source record used for future privileged authorization.

## Administrative bootstrap

There is no public Admin registration, email-based auto-promotion, hardcoded password or production bootstrap. `scripts/emulator/bootstrap.mjs` refuses to run unless `GCLOUD_PROJECT=demo-treep` and Auth/Firestore emulator hosts are loopback addresses. It may seed local draft policies or grant a role to an existing emulator UID and writes an audit event. For the existing owner-authorized live-development UID only, `scripts/live-development/bootstrap-admin.mjs` requires explicit project, UID, verified email, and owner authorization reference; it refuses emulator configuration or a mismatched/disabled account. If and only if that exact Auth account has no canonical profile, it seeds a minimal private active `users/{uid}` record without a `publicProfiles` record, consent, or Passenger/Partner enrollment. It merges only the platform role/version into current Auth claims, records a deterministic audit event, revokes refresh tokens, and verifies profile/claim consistency. It was applied on 2026-12-03 only to the previously owner-authorized live-development UID and passed an idempotent replay. This script does not provision production. All other role assignments remain through protected administrative functions after an active profile exists.

## Firestore and Storage

- Rules deny all writes to product documents. Reads are limited by collection to own profile, completed public profile, own operator membership, own or assigned verification request, reviewer/auditor scopes, and current active status. Unknown collections are default-denied.
- Public user profile is an allowlisted projection. Operator records containing onboarding data are private, including approved operators. Contact details, verification metadata and review reasons are not made public.
- Storage uses generated object IDs under `verification/{uid}/{requestId}/{documentId}/{fileId}`. Rules cap files at 10 MiB, restrict declared type to JPEG/PNG/PDF, require an active owner and an editable application for create, deny overwrite/delete, and restrict reads to applicant/assigned reviewer/current super admin. Profile-photo access is private and owner-only.
- Functions check Cloud Storage metadata and file signatures (PDF markers, JPEG markers or PNG signature) and size before registering a document. These are format checks, not full decoder/content sanitization. No malware scanner is implemented; `malwareScanStatus` remains `NOT_SCANNED`. Do not upload real identity documents to local fixtures or source control.
- No public download URL is returned by application code. Admin downloads with authenticated Firebase Storage access. Do not call `getDownloadURL` for verification files or distribute token URLs.
- Replacements use a new path and revision; old object cleanup/retention is not automated yet. The owner/counsel must set document retention and malware-scanning requirements before production.

## App Check and environment separation

Callable Functions enforce App Check outside emulators. Current configured Android dev builds install Play Integrity; the unused Firebase debug-provider source and dependency have been removed. Historical debug-token exchange checks from 2 December 2026 remain in dated validation records and do not describe the current client build. A valid token previously reached a callable's Auth guard, while missing and invalid tokens were rejected. Web uses separate reCAPTCHA Enterprise score keys associated with the Admin and Public app registrations. Admin sign-in and App Check-backed protected calls passed on both authorized Admin hosts after the owner added the custom domain to the existing restricted key. Tokens were not exposed or logged. Production Play Integrity attestation and Passenger/Partner live sign-in remain unverified.

App Check enforcement is currently enabled for live callable Functions. Firestore and Storage App Check enforcement remain disabled until request metrics are reviewed, as required by the Phase 2.1 deployment plan. Firestore and Storage Security Rules are deployed and read back as matching the checked-in files; all 13 composite indexes are ready. The live Admin SDK Functions deployment does not itself depend on client Rules, so every callable keeps server-side auth/role/ownership/state checks. One explicitly owner-authorized Super Admin UID is active in live development; no verification staff UID has been granted.

The live Functions runtime currently uses the default Compute service account with project-wide `roles/editor`. That is broader than the approved least-privilege design. It has not been narrowed because changing a deployed service identity and its permissions needs a separate, reviewed migration and runtime test. Treat the current live-dev functions as a constrained development environment, not production-ready. The bucket has uniform access disabled and public access prevention inherited. Bucket CORS metadata matches `firebase/storage.cors.json`, but the XML API preflight returned no `Access-Control-Allow-Origin` header and the Firebase Storage endpoint responded with wildcard CORS for both tested sites. Effective Admin-only CORS is unverified; CORS does not replace Firebase Storage Rules or authenticated reads. No live verification objects were created.

Emulators bypass App Check only under Firebase emulator detection. Dev Android defaults to `demo-treep` and `10.0.2.2`; live dev requires explicit `-PtreepFirebaseDevMode=live`; staging has no emulator fallback; production values are blank and the app returns a safe unavailable state. The Admin/Public Vite environment is selected explicitly with `--mode live-development`; staging and production are not provisioned. The ignored live config and flavor-specific Android JSON files are local-only, not committed.

## Abuse, audit and privacy

Functions use per-UID/per-operation rate buckets stored under hashed internal IDs and idempotency keys for draft creation. Role changes, verification transitions, invitations, membership changes and deletion requests write audit/event records with server timestamps. Logs contain operation and opaque UID/target identifiers, not file bytes or document contents. Review reasons are persisted for audit and must not contain unnecessary sensitive details. Raw invitation tokens are returned only on creation; token hashes are used for acceptance.

## Decisions still required

Owner/counsel must approve: applicable Philippine licensing document matrix by partner type/vehicle, privacy/legal texts and versioning, retention and deletion behavior, malware scanning, production App Check providers/IDs, staff authorization/on-call, region/project/billing, and production administrator provisioning. No production resource or legal policy is provisioned by this Phase 2 implementation.

## Phase 2.1

Live dev targets only `treep-c0e36`. Android debug attestation requires explicit opt-in and a registered token. Vite live builds require a separate app registration and Enterprise site key per app. Use the owner-approved trusted bootstrap in DEPLOYMENT_GUIDE.md. Client configuration contains public identifiers only.

## Phase 2.1 final live review — 2 December 2026

The owner confirmed the existing account intended for Super Admin and explicitly authorized the grant. The trusted bootstrap was not executed because its preflight requires an initialized active Treep profile and Application Default Credentials; the owner deferred device sign-in and ADC setup. No claim, role record, token revocation, or audit grant was written. Two create-only live-development settings records were seeded under explicit authorization. Their terms and checklist values are marked synthetic and must not be treated as legal text, regulatory requirements, or production approval.

### Runtime IAM proposal — approval required

All 26 deployed callable functions currently use the default Compute service account, which has project-level `roles/editor`. No IAM changes were made. Source inspection found Firestore reads/writes, Firebase Auth `getUser` in regular flows, Firebase Auth claim update/token revocation in the privileged role mutation, Cloud Storage object existence/metadata/download reads for server-side validation, structured logger output, and no direct task/Pub/Sub/email integration.

| Callable scope | Proposed service account | Minimum planned access |
|---|---|---|
| 25 regular profile, consent, onboarding, invitation, verification and deletion-request functions | `treep-fn-runtime-live-dev@treep-c0e36.iam.gserviceaccount.com` | `roles/datastore.user` conditioned on `projects/treep-c0e36/databases/(default)`; `roles/firebaseauth.viewer` project scope for user lookup; custom role with `storage.objects.get` only, bound to `treep-c0e36.firebasestorage.app`. |
| `setPlatformRole` only | `treep-fn-platform-role-live-dev@treep-c0e36.iam.gserviceaccount.com` | Same conditional Firestore and bucket object-read access; separate custom role with Firebase Auth `users.get` and `users.update` needed for role claims and refresh-token revocation. |

Do not assign Owner or Editor. Callable App Check is verified by the platform; source inspection found no runtime App Check IAM call. `functions.logger` writes to the managed runtime log stream; no direct Cloud Logging API operation was found, so no log-writer grant is proposed. The Firestore database IAM condition and custom role permissions require Policy Simulator validation and canary testing. Keep Admin SDK authorization checks because Admin SDK bypasses Rules. Preserve managed Functions/Run service-agent roles; grant `iam.serviceAccountUser` only to the deployer for these runtime identities if deployment requires it.

Migration plan: inventory all workloads and dependencies using the default Compute service account; create the two identities and narrow custom roles; test database condition and object access; deploy a normal callable and the role mutation as separate canaries; migrate ordinary functions and privileged function in staged groups; run the full emulator and signed-in integration/authorization suite, then monitor. Do not remove the existing project Editor binding until the impact analysis is complete and the owner separately approves its removal.

### Storage access and CORS findings

Bucket inventory found Uniform bucket-level access disabled, Public Access Prevention inherited, no public bucket IAM/ACL principal, and no stored objects. Since the bucket was empty, object ACL and Firebase download-token exposure could not be evaluated. No source use of download-token URLs was found. Admin retrieves file bytes through authenticated Firebase Storage SDK `getBytes()` and previews through a local object URL. Anonymous reads of a synthetic nonexistent path returned 403.

The JSON API retrieval endpoint returned wildcard `Access-Control-Allow-Origin` for Admin, Public and an unrelated origin; anonymous GETs still returned 403. The tested XML endpoint did not return an allow-origin header for these origins. Therefore browser CORS does not enforce Admin-only retrieval for the observed JSON endpoint; authorization continues to depend on Firebase Auth and Storage Rules. CORS is not an access control.

No bucket or Rules changes were applied. Before owner-approved UBLA/PAP hardening, inspect ACL usage and effective inherited PAP, inventory any tokenized download URLs, then test authenticated SDK upload/read and cross-account denial with synthetic objects. UBLA disables ACL-based access and becomes irreversible after 90 continuous days. Stage and monitor the change; evaluate bearer download tokens separately because bucket IAM protections do not revoke them.

### Remaining live checks

Firebase app registration and App Check API readback matched the separate Admin/Public local configurations and restricted Enterprise site keys; both hosted pages loaded the script. Direct web App Check token acquisition and a protected callable using a web token remain unverified. Callable App Check enforcement remains enabled; Firestore/Storage App Check enforcement remains off pending metrics and owner approval. No live sign-in, SMS, profile, partner application, verification upload, Admin review, or signed-in cross-account test was run.

The Billing Budgets API list request returned `PERMISSION_DENIED` because the API consumer error indicated that API was unused or disabled; no budget was read or changed. A billing administrator must enable `billingbudgets.googleapis.com` for the consumer project. Viewer role is sufficient for read-only inspection; Costs Manager is only needed for an owner-authorized write. Proposed PHP 500, PHP 1,000 and PHP 2,000 alerts are notifications, not spending caps. Zero minimum/two maximum Functions instances are retained and also do not cap total project spend.


## Super Admin login blocker — 3 December 2026

The initial Admin denial was produced after Google authentication when the ID token had no recognized `platformRole` and the intended account lacked a canonical active `users/{uid}` profile. The first browser attempt also silently selected a different Google account. The Admin UI now requests account selection, observes ID-token changes, forces a single role refresh on restored sessions, clears role-gated state on denial, and distinguishes authentication, unauthorized-domain, App Check and backend authorization errors. No server authorization guard or Security Rule was weakened.

The owner reconfirmed the previously authorized Firebase Auth UID. The trusted bootstrap was applied to that existing enabled Google account in `treep-c0e36` using its exact verified email and authorization reference. It initialized only a minimal private active profile, merged the `SUPER_ADMIN` claim and matching role version, wrote the authoritative private profile role/version and an audit event, revoked refresh tokens, and verified Auth/Firestore/audit readback. A repeated apply was idempotent. No public profile, passenger/partner record or role was added to any other identity. The active Google account's email is intentionally not recorded in this document.

Google is enabled and Firebase Auth readback authorizes both Admin hosts. The Firebase-hosted Admin domain passed live sign-in, dashboard/protected callable reads, session refresh, logout/relogin, and an unauthorized-account denial. The owner added `treep-admin.aesprt.com` to the existing restricted Super Admin key's allowed domains. On the custom domain, live sign-in, App Check-backed protected queue reads, refresh/session restoration, logout/relogin and browser-console checks passed after the change. The key configuration could not be independently read back with the active gcloud identity; the live token-backed callable test confirms that the custom domain is accepted without allowing all domains.

Admin-only Hosting deployment: site `treep-c0e36-admin`, version `f43ef12088863eaa`, release `1796251639087000` (3 December 2026 Asia/Manila). Previous version `6d4f58ff87ecb5f0` / release `1796221628454000` is the rollback target. Roll back with:

```sh
firebase hosting:clone treep-c0e36-admin@6d4f58ff87ecb5f0 treep-c0e36-admin:live --project treep-c0e36
```

The trusted script requires the exact UID, exact expected Auth email for `--apply`, project `treep-c0e36`, and a recorded owner authorization reference; it refuses emulator variables and inactive accounts. Dry-run and apply usage are in `DEPLOYMENT_GUIDE.md`. No Auth provider/domain, App Check enforcement, IAM, Functions, Rules, Storage, or Public Hosting setting was changed by this deployment. Afterward, the owner updated the existing restricted reCAPTCHA key's allowed-domain list in console; no broad-domain setting was enabled. Phase 2.1 remains open for Passenger/Partner and phone workflows, IAM/Storage review and remaining legal/retention gates. Phase 3 remains unstarted.

## Fresh Phase 2.1 read-only review — 4 December 2026

This section supersedes earlier statements in this file when describing current App Check, GCP identity access, or today's read freshness. The more detailed evidence and staged proposals are in [PHASE_2_1_OWNER_DECISION_REGISTER.md](PHASE_2_1_OWNER_DECISION_REGISTER.md); the full gate list is in [PHASE_2_1_ACCEPTANCE_MATRIX.md](PHASE_2_1_ACCEPTANCE_MATRIX.md).

- Firebase lists six existing App Check apps. Aggregate `appcheck:apps:list` says all six are not configured, while direct per-app provider reads report reCAPTCHA Enterprise configured with 3600-second TTL. Android additionally reports Play Integrity `n/a` / `NO_INTEGRITY`. The local Admin live-development site key matches the Admin app provider readback; its minimum score is 0.5. Reconciliation and real Android attestation remain open.
- Fresh enforcement listing: Authentication, Firestore and Storage are Unenforced; AI Logic and Realtime Database are Off; SQL Connect and replay protection are Off. The callable Functions source sets `enforceAppCheck: !isEmulator`; deployed settings were not freshly read, so treat that as source configuration only.
- A previous headless Admin SDK token request returned HTTP 403 and a one-day `appCheck/initial-throttle`; no retry occurred inside that window. No provider, key, allowed domain or enforcement setting changed. Do not weaken reCAPTCHA restrictions or enforcement to make automation pass.
- The current gcloud principal does not have access to project `treep-c0e36`; one read-only project description was denied and was not retried. The earlier runtime IAM, Storage and billing readbacks in this file are historical and require refresh under a project-authorized, read-only principal before they are used for a migration decision.
- No GCP/Firebase resource or live record was changed. The dependency graph was not re-audited on 4 December; the next scheduled review remains on or after 9 December 2026.
