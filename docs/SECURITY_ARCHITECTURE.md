# Security architecture — Phase 2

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

There is no public Admin registration, email-based auto-promotion, hardcoded password or production bootstrap. `scripts/emulator/bootstrap.mjs` refuses to run unless `GCLOUD_PROJECT=demo-treep` and Auth/Firestore emulator hosts are loopback addresses. It may seed local draft policies or grant a role to an existing emulator UID and writes an audit event. Production administrator setup requires a trusted, owner-authorized process that is not part of this repository workflow.

## Firestore and Storage

- Rules deny all writes to product documents. Reads are limited by collection to own profile, completed public profile, own operator membership, own or assigned verification request, reviewer/auditor scopes, and current active status. Unknown collections are default-denied.
- Public user profile is an allowlisted projection. Operator records containing onboarding data are private, including approved operators. Contact details, verification metadata and review reasons are not made public.
- Storage uses generated object IDs under `verification/{uid}/{requestId}/{documentId}/{fileId}`. Rules cap files at 10 MiB, restrict declared type to JPEG/PNG/PDF, require an active owner and an editable application for create, deny overwrite/delete, and restrict reads to applicant/assigned reviewer/current super admin. Profile-photo access is private and owner-only.
- Functions check Cloud Storage metadata and file signatures (PDF markers, JPEG markers or PNG signature) and size before registering a document. These are format checks, not full decoder/content sanitization. No malware scanner is implemented; `malwareScanStatus` remains `NOT_SCANNED`. Do not upload real identity documents to local fixtures or source control.
- No public download URL is returned by application code. Admin downloads with authenticated Firebase Storage access. Do not call `getDownloadURL` for verification files or distribute token URLs.
- Replacements use a new path and revision; old object cleanup/retention is not automated yet. The owner/counsel must set document retention and malware-scanning requirements before production.

## App Check and environment separation

Callable Functions enforce App Check outside emulators. Live development uses a registered Android debug provider only in explicitly opted-in `devDebug` builds and Play Integrity for other live Android variants. The Passenger and Partner debug tokens are registered separately and remain private; both token exchanges were verified. A valid token reached a callable's Auth guard, while missing and invalid tokens were rejected. Web uses separate reCAPTCHA Enterprise score keys associated with the Admin and Public app registrations and authorized Hosting domains. Both live pages loaded the Enterprise scripts without console errors; direct web token inspection was not performed. Production Play Integrity attestation and live sign-in remain unverified.

App Check enforcement is currently enabled for live callable Functions. Firestore and Storage App Check enforcement remain disabled until request metrics are reviewed, as required by the Phase 2.1 deployment plan. Firestore and Storage Security Rules are deployed and read back as matching the checked-in files; all 13 composite indexes are ready. The live Admin SDK Functions deployment does not itself depend on client Rules, so every callable keeps server-side auth/role/ownership/state checks. No Super Admin or verification staff UID has been granted.

The live Functions runtime currently uses the default Compute service account with project-wide `roles/editor`. That is broader than the approved least-privilege design. It has not been narrowed because changing a deployed service identity and its permissions needs a separate, reviewed migration and runtime test. Treat the current live-dev functions as a constrained development environment, not production-ready. The bucket has uniform access disabled and public access prevention inherited. Bucket CORS metadata matches `firebase/storage.cors.json`, but the XML API preflight returned no `Access-Control-Allow-Origin` header and the Firebase Storage endpoint responded with wildcard CORS for both tested sites. Effective Admin-only CORS is unverified; CORS does not replace Firebase Storage Rules or authenticated reads. No live verification objects were created.

Emulators bypass App Check only under Firebase emulator detection. Dev Android defaults to `demo-treep` and `10.0.2.2`; live dev requires explicit `-PtreepFirebaseDevMode=live`; staging has no emulator fallback; production values are blank and the app returns a safe unavailable state. The Admin/Public Vite environment is selected explicitly with `--mode live-development`; staging and production are not provisioned. The ignored live config and flavor-specific Android JSON files are local-only, not committed.

## Abuse, audit and privacy

Functions use per-UID/per-operation rate buckets stored under hashed internal IDs and idempotency keys for draft creation. Role changes, verification transitions, invitations, membership changes and deletion requests write audit/event records with server timestamps. Logs contain operation and opaque UID/target identifiers, not file bytes or document contents. Review reasons are persisted for audit and must not contain unnecessary sensitive details. Raw invitation tokens are returned only on creation; token hashes are used for acceptance.

## Decisions still required

Owner/counsel must approve: applicable Philippine licensing document matrix by partner type/vehicle, privacy/legal texts and versioning, retention and deletion behavior, malware scanning, production App Check providers/IDs, staff authorization/on-call, region/project/billing, and production administrator provisioning. No production resource or legal policy is provisioned by this Phase 2 implementation.

## Phase 2.1

Live dev targets only `treep-c0e36`. Android debug attestation requires explicit opt-in and a registered token. Vite live builds require a separate app registration and Enterprise site key per app. Use the owner-approved trusted bootstrap in DEPLOYMENT_GUIDE.md. Client configuration contains public identifiers only.
