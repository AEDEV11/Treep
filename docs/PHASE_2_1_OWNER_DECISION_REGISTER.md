# Phase 2.1 Owner Decision Register

Updated: 2026-12-05

## Owner acceptance and Phase 3 authorization

Phase 2.1 is **COMPLETED BY OWNER ACCEPTANCE** as of 5 December 2026. The owner confirmed successful manual live authentication. This is owner-confirmed evidence. Provider-specific coverage and independent device evidence are recorded only where separately documented. Dependency advisories, App Check and infrastructure readiness, and legal, privacy and retention obligations remain open as separate production-readiness items.

Phase 3 local implementation, emulator testing, builds, documentation and local commits are authorized. Live deployment, live data mutations, IAM, billing, security enforcement, Git push and Google Play publishing require separate approval.

## Historical phone authentication approvals — 5 December 2026

The owner approved official Firebase Android phone app verification, including automatic reCAPTCHA fallback in both apps, and two scoped cloud corrections for `treep-c0e36`.

- **Approved** — On the distinct keys selected by the dev builds, apply only the verified package and signing SHA-1 corrections needed for that key. Preserve existing entries and API restrictions. Enable PH while preserving the SMS policy for every other region. The current CLI session needs project-authorized Firebase and Google Cloud accounts. The existing approvals cover these two scoped corrections.
- **Open decision** — If the existing Android key cannot satisfy the Firebase-hosted browser request, validate a supported restricted-key arrangement before provisioning or changing any key for that flow.
- **Separate approvals pending** — Obtain a current approval for each live fictional Passenger and Partner test after confirming the exact entries. Keep OTP entry private. A separate decision is also needed for any Identity Platform upgrade, billable service activation, IAM change or project-wide phone enforcement. See the [security architecture](SECURITY_ARCHITECTURE.md). The live development APKs are built. The next gate is authorized CLI access, followed by a connected Samsung and a separate approval for each verified fictional entry.

This register turns the remaining Phase 2.1 gates into concrete owner actions. It documents recommendations and read-only findings; the separately recorded phone-auth approvals are limited to the approved fictional identities and test steps. It does not authorize any verification record, deletion, cloud mutation, publication, or deployment.

## Owner actions and approvals

| Decision | Current finding | Owner action | Approval needed before execution |
|---|---|---|---|
| GCP read access | Read-only access to `treep-c0e36` is restored and project access was verified. Current assessment includes IAM, Functions, Storage, billing linkage, and Monitoring reads; findings are in the acceptance matrix and handover. | Continue only authorized read-only assessments. Do not repeat a denied read under the same principal. | No additional approval for the completed reads; any cloud change requires separate scope approval. |
| Fictional Philippine phone test | Both owner-designated entries are configured in `treep-c0e36` and were verified by an in-memory read-only membership check. Codes were neither read nor recorded. The validator accepts 10 national digits beginning with `9` and returns E.164 `+639XXXXXXXXX`. | Keep using the configured fictional entries. Do not change validation or expose codes. Passenger and Partner live auth tests have separate explicit owner approvals. | Approvals apply only to the named authentication/profile/onboarding scope; no verification record, deletion, or other cloud mutation is authorized. |
| Passenger phone-auth 403 | Sanitized device diagnostic shows the Firebase project-config and verification calls returning 403. Read-only API-key metadata allows only `com.aedev.treep.partner.dev` on the shared Android key, while Passenger uses `com.aedev.treep.dev`; Identity Toolkit and Secure Token are already allowlisted and enabled. This is the strongest identified cause. The Partner package and debug certificate match the current key restriction. A separate App Check token request was throttled and used a placeholder; App Check was not disabled. | Owner reviews the least-scope correction: add the Passenger development package with its registered debug SHA-1 to the Firebase Android key's app restrictions, or provision a separately scoped Firebase Android key and update the Passenger dev config. Preserve API restrictions, keep App Check enabled, and read the result back before retrying. The phone flow may then encounter the region policy below. | No key or project setting change is authorized by the live-auth test approvals. Obtain separate explicit approval before any key/configuration mutation. |
| Partner SMS-region rejection | The approved Partner request reached Firebase Auth and failed with status `17006`, which says the destination region must be enabled. The test entry uses the `PH` calling-code region; no code challenge or SMS was issued. | Review the project SMS-region policy using read-only access. Only the project owner can decide whether enabling that region fits the business and abuse-risk policy. | The existing phone-auth approval does not authorize an SMS-region policy change; obtain separate explicit approval before changing it. Do not test with a real number. |
| Live Partner phone/profile/onboarding test | The owner separately approved a test using the designated fictional Partner identity, a distinct Auth UID, synthetic profile/current-consent completion, and onboarding access only. No live verification request or role grant is included. | Complete phone authentication, profile completion, and onboarding access only after resolving the current phone-auth app behavior. Owner enters any configured code privately. | Approval is recorded; no verification submission, review record, document upload, or membership change is authorized. |
| App Check investigation/enforcement | On 2026-12-04, aggregate app listing still says “not configured” for six apps; a direct Super Admin provider read says reCAPTCHA Enterprise configured (1-hour TTL, score 0.5). The CLI uses distinct aggregate and per-app API paths. Auth/Firestore/Storage are Unenforced. | Reconcile aggregate `batchGet` with per-app `GET`; inspect key/API restrictions after authorized read-only access. Preserve provider/domain/enforcement settings while the 403 cause remains unknown. | Explicit approval for any provider, key, domain, enforcement, replay-protection or deployed-function setting change. |
| Runtime IAM | Fresh read found 23 IAM bindings / 24 members with zero public members; all 26 Functions use the default Compute service account. Per-function least-privilege needs remain to be assessed. | Map each Function's actual API calls before designing dedicated service accounts or proposing role changes. | Explicit approval for IAM bindings, account creation, function deployment or role changes. |
| Private verification Storage | Fresh read found three buckets: UBLA enabled on two; PAP inherited on all three; zero public IAM/ACL bindings; zero wildcard CORS entries. | Review the current posture and compatibility evidence before proposing any hardening. | Explicit approval for bucket, Rules, CORS, ACL, token or object changes. |
| Billing | Billing is linked. Budget inventory could not be read; Monitoring returned zero notification channels. | Obtain the exact read-only budget permission and complete budget/alert inventory. | Explicit approval to enable a Cloud API or create/change a budget or alert. Budgets notify; they do not cap spend. |
| Privacy, retention and deletion | Legal documents are drafts. Account deletion records a request only; there is no erasure worker or approved schedule. | Philippine counsel and the business owner settle the decisions below. | Legal decision before implementing retention/deletion behavior or processing the existing `REQUESTED` account-deletion record. |
| TalkBack-specific implementation, testing, and acceptance | Owner decision dated 2026-12-04 removes the requirement from Phase 2.1 and the entire roadmap. | **REMOVED BY OWNER DECISION.** Do not test, defer, or schedule it in any future phase. Preserve standard Android UI behavior, accessibility semantics, localization, and large-text support. | No further action. |
| Dependency re-audit | Last audit was 2026-12-03; advisories remain recorded in `SECURITY_DEPENDENCY_AUDIT.md`. | Re-run npm audits on or after 2026-12-09 and review supported upstream releases. | Approval before accepting risk changes or changing dependency versions. |

## Owner hand-back checklist

| Action and why | Exact steps | Expected result | What to report afterward | Separate authorization |
|---|---|---|---|---|
| Verify configured fictional phone entries | Completed by authorized read-only membership check in `treep-c0e36`; no values or codes were emitted. | Both designated persona entries are present and use Firebase's no-SMS test path. | Keep codes private. Re-check only if the owner changes the entries. | Passenger and Partner test approvals are separately recorded and limited to the scopes above. |
| Continue authorized read-only GCP assessment | Project access and the core IAM/Functions/Storage readbacks are complete. Billing is linked, but budget inventory remains unavailable. | Request only the exact read permission needed for remaining budget and key/API-restriction evidence; use `treep-c0e36` explicitly. | Report sanitized resource counts/status and exact denied permission names. Never share tokens or credential files. | No write role or cloud mutation; any infrastructure change requires separate approval. |
| Reconcile App Check provider/config/browser evidence before enforcement decisions. | Firebase Console → **Security → App Check → Apps** and **APIs**. In Google Cloud Console with `treep-c0e36` selected, open **Fraud Defense → Keys** and **APIs & Services → Credentials**. Read only; compare with `firebase appcheck:apps:list --project treep-c0e36` and `firebase appcheck:providers:list --app 1:385697829243:web:436edd4f97127e78cfadde --project treep-c0e36`. | Provider status, allowed domains, API restrictions and service metrics are documented without setting changes; the aggregate/direct discrepancy is either reproduced or resolved by evidence. | Report provider configured state, TTL/score, exact domain/API restriction state, and metrics categories only. Redact any key value; never share debug tokens. | Yes for any provider/key/domain/API/enforcement change. Read-only checks need GCP/Firebase read access only. |
| Approve a synthetic Partner verification test only after OTP setup and a retention owner are ready. | Review the proposed request below. If approved, provide an explicit written scope naming project, app, dedicated Auth identity, `INDEPENDENT_DRIVER` precondition, fixtures, lifecycle/final rejection, cost, and private-ledger owner. | One controlled synthetic lifecycle can be run with expected Auth/Firestore/private Storage/audit records; final rejection grants no membership. | Provide explicit approval or decline, the authorized identity reference, current requirements confirmation, and retention-ledger owner. Keep the OTP code private. | Yes, separate from phone configuration and authentication. An `APPROVED` membership is a further separate approval. |
| Decide the outstanding deletion request and retention policy with qualified Philippine counsel. | Review the existing request privately; use the decision table below to settle acknowledgement, identity confirmation, deactivation/session effects, holds, data-class retention, audit/financial records, notice and verification evidence. | A signed owner/counsel policy and data-class schedule exist before any account-processing design or execution. | Provide policy decisions and counsel review status; do not share the person's UID or personal data here. | Yes, separate approval before processing, deactivation, or permanent deletion. |
| Re-audit dependency advisories on/after 9 December 2026. | Run `env OPENSSL_CONF=/dev/null npm audit --json`, `env OPENSSL_CONF=/dev/null npm audit --omit=dev --json`, and `env OPENSSL_CONF=/dev/null npm audit --prefix firebase/functions --json`; verify supported upstream releases for Firebase gRPC and `tar`. | Fresh counts and upstream-compatible fixes (if any) are recorded; no forced override is introduced. | Provide audit date, counts, locked/upstream versions and supported fix evidence. | No approval for read-only audits; explicit approval before dependency changes or a new risk acceptance. |

## Fictional Philippine phone-number setup

Firebase's phone-auth test numbers are fictional provider-side test configuration; Firebase documents that a matching configured number/code avoids sending an SMS. The documented list is limited to 10 entries. See [Firebase Android phone authentication](https://firebase.google.com/docs/auth/android/phone-auth).

The local normalizer at `core/identity/src/main/java/com/aedev/treep/core/identity/model/PhilippinePhoneNumber.kt` accepts a national part of exactly 10 digits whose first digit is `9`, then returns `+63` plus those digits. The canonical form is `+639XXXXXXXXX`; the code also normalizes local `09XXXXXXXXX`, bare `9XXXXXXXXX`, and `639XXXXXXXXX` inputs. It does not verify assignment, carrier range, or whether a number belongs to a real person. Firebase applies its own number validation, and only Firebase's saved fictional-number entry prevents an SMS from being sent. This repository establishes no unassigned Filipino mobile range.

Owner steps:

1. In Firebase Console, select project `treep-c0e36`, then open **Security → Authentication → Sign-in method → Phone numbers for testing** (the console may group Authentication under Build). Confirm the Phone provider is enabled; the last recorded provider read is historical, not a fresh check. Do not change the provider or SMS-region policy under this read-only setup request.
2. Choose a confirmed-unused, non-real Philippine test number that passes the normalizer, canonically formatted `+639XXXXXXXXX`. Do not infer a number is fictional from its syntax or invent an unassigned range. If Firebase rejects it as invalid or already used, stop and select another owner-verified fictional value.
3. Choose a hard-to-guess six-digit code, add the exact number/code pair, save, and read back the entry. Do not put the code in source, logs, screenshots, or chat.
4. Use a separate Firebase Auth UID and separate configured test number for each Passenger and Partner test account. Do not reuse the Passenger UID with the historical deletion request. Complete only the synthetic profile and current terms/privacy consent needed by the flow; these create `users/{uid}` and two `consentRecords` entries. A Partner actor additionally needs a verified linked phone, an active complete profile, current consent, a currently enabled partner type, and environment-approved verification requirements. Do not use real identity details.
5. Before any live sign-in/link, wait for the owner's explicit approval naming the app, test UID/account, number, and session. Use the approved `devDebug` build against `treep-c0e36`. Stop if Firebase indicates a real-SMS route, the exact entry cannot be confirmed, or an actual SMS is sent. Do not retry with an unconfigured number.

Do not weaken `PhilippinePhoneNumber.normalize` or use a permissive test-only validator to make the existing NANP records pass.

## GCP read-only reauthentication and minimum access

Current-session check: `gcloud config list --format='get(core.account,core.project)'` returned `adriel.dev.123@gmail.com` and `queueease-6f749`. A previous `gcloud projects describe treep-c0e36` under that identity was denied; it was not retried. `firebase:whoami` reports `aedev98@gmail.com`, but Firebase CLI visibility does not grant Google Cloud IAM access.

Use a terminal where the owner-authorized Google account is available. These commands authenticate and set only local gcloud configuration, then perform read-only project reads; they do not grant permissions or mutate Firebase/GCP resources:

```sh
gcloud auth login
gcloud config set project treep-c0e36
gcloud auth list --filter=status:ACTIVE --format='value(account)'
gcloud config list --format='get(core.account,core.project)'
gcloud projects describe treep-c0e36 --format='value(projectId)'
```

Request a custom read-only role scoped to the project and individual bucket/billing account where possible. These are the permissions needed for the requested views; omit optional rows when the corresponding view is not needed. Do not grant Owner, Editor, `iam.serviceAccountUser`, impersonation, token-minting, or key-creation permissions.

| Read-only task | Minimum permissions |
|---|---|
| Project details and project IAM policy | `resourcemanager.projects.get`, `resourcemanager.projects.getIamPolicy`. Add `iam.roles.get` / `iam.roles.list` only when custom role definitions must be expanded. Predefined `roles/iam.securityReviewer` is a read-only alternative but includes broader policy-read permissions. |
| Gen 2 Cloud Functions / Cloud Run runtime service-account fields | `cloudfunctions.functions.get`, `cloudfunctions.functions.list`, `run.services.get`, `run.services.list`, `iam.serviceAccounts.get`, `iam.serviceAccounts.list`, and `iam.serviceAccounts.getIamPolicy` on named runtime accounts. No source-code download, `actAs`, impersonation, token minting, or key access is needed. |
| Storage bucket configuration and bucket IAM policy | `storage.buckets.get`, `storage.buckets.getIamPolicy`; add `storage.buckets.list` only for bucket discovery/console listing. These read bucket metadata and policy without object-content access. `roles/storage.bucketViewer` alone does not include IAM-policy read. |
| Firebase App Check app/provider/service configuration | Firebase project/app read (`firebase.projects.get`, `firebase.clients.get`, `firebase.clients.list`); the aggregate CLI preflight checks provider reads `firebaseappcheck.appAttestConfig.get`, `firebaseappcheck.deviceCheckConfig.get`, `firebaseappcheck.playIntegrityConfig.get`, `firebaseappcheck.recaptchaEnterpriseConfig.get`, and `firebaseappcheck.recaptchaV3Config.get`; service state uses `firebaseappcheck.services.get`. The direct current Admin provider read needs only `firebaseappcheck.recaptchaEnterpriseConfig.get`. Predefined `roles/firebaseappcheck.viewer` is read-only for these App Check resources. For App Check request metrics, add `monitoring.timeSeries.list` only if required; for reCAPTCHA Enterprise score metrics, add `recaptchaenterprise.metrics.get` only if required. |
| reCAPTCHA Enterprise key restrictions/domain settings | `recaptchaenterprise.keys.get`, `recaptchaenterprise.keys.list`. Read key metadata only; do not log or share key values. |
| Firebase Web API-key restrictions | `apikeys.keys.get`, `apikeys.keys.list` only. Do not grant `apikeys.keys.getKeyString`, `apikeys.keys.update`, or a predefined API Keys Viewer role that includes key-string retrieval. |
| Project billing linkage | `resourcemanager.projects.get` on `treep-c0e36`; `billing.accounts.get` and `billing.resourceAssociations.list` on the linked billing account for its basic status and project association. |
| Existing billing budgets, cost view, and project notification channels | `billing.accounts.get`, `billing.accounts.getIamPolicy`, `billing.accounts.getSpendingInformation`, `billing.budgets.get`, `billing.budgets.list` (billing-account scope), plus `monitoring.notificationChannels.get`, `monitoring.notificationChannels.list` (project scope). For project-only budgets, Google documents `resourcemanager.projects.get` plus `billing.resourcebudgets.read`. Do not grant budget create/update/delete. |

If the Cloud Billing Budgets API is disabled, enabling it is a cloud change and requires separate approval. A budget is an alert threshold, not a spending cap. Google documents these permissions for [project IAM](https://docs.cloud.google.com/iam/docs/viewing-grantable-roles), [Cloud Functions](https://docs.cloud.google.com/functions/docs/reference/iam/permissions), [Storage](https://docs.cloud.google.com/storage/docs/access-control/iam-permissions), [App Check](https://firebase.google.com/docs/projects/iam/roles-predefined-product), [reCAPTCHA Enterprise](https://docs.cloud.google.com/recaptcha/docs/access-control), [API Keys](https://docs.cloud.google.com/api-keys/docs/access-control), and [Cloud Billing](https://docs.cloud.google.com/billing/docs/access-control).

Record principal, project, read timestamp, exact denied permission and result. Do not retry a known-denied call until the identity or grant changes. Never paste access tokens, credential files or private key material into chat or the repository.

## App Check readiness

An app's provider registration, SDK/key wiring, token exchange and service enforcement are separate facts. Readiness is incomplete until all four agree.

| Firebase app | App ID | Read-only provider finding | Local/runtime finding | Next check |
|---|---|---|---|---|
| Admin Web | `1:385697829243:web:436edd4f97127e78cfadde` | Direct provider read on 2026-12-04 reports reCAPTCHA Enterprise configured, TTL 3600s, minimum score 0.5. Aggregate listing reports not configured. | Live-development source selects the Admin site-key variable and initializes App Check before Auth/Firestore/Functions/Storage; prior readback matched the provider site key. | Compare aggregate `batchGet` with direct per-app `GET`; refresh key/API restrictions after read-only access is granted; inspect genuine metrics. |
| Public Web | `1:385697829243:web:dc3cdc73cab0ce0ecfadde` | App-specific provider read reports reCAPTCHA Enterprise configured, TTL 3600s. | Public source currently has no Firebase SDK `initializeAppCheck` call; provider registration alone does not establish a token-producing client. | Confirm whether Public needs Firebase/App Check at all; validate wiring only if a protected Firebase request is intended. |
| Passenger dev | `1:385697829243:android:617002668c764846cfadde` | App-specific provider read reports reCAPTCHA Enterprise; Play Integrity reports `n/a` / `NO_INTEGRITY`. | Dev build can select live project and debug App Check; do not confuse debug-token exchange with production device attestation. | Validate real Play Integrity verdict on a supported, genuine device and confirm package/signing linkage. |
| Partner dev | `1:385697829243:android:ac8b353703052c6ecfadde` | Same provider status; Play Integrity not validated. | Live-development wiring exists; no live verification flow was exercised here. | Same device-verdict check, then validate protected calls with a synthetic actor only after approval. |
| Passenger prod | `1:385697829243:android:edeefbe23e005bd9cfadde` | Same provider status; Play Integrity not validated. | Production-config test APK intentionally has empty Firebase settings. | Verify release signing/certification and genuine production token exchange without changing enforcement. |
| Partner prod | `1:385697829243:android:b4f44ef0c4efa9b3cfadde` | Same provider status; Play Integrity not validated. | Production-config test APK intentionally has empty Firebase settings. | Verify release signing/certification and genuine production token exchange without live Partner writes. |

The 2026-12-04 read-only checks reproduced the conflict: active `firebase --version` is 15.34.1; `firebase appcheck:apps:list --project treep-c0e36` reports all six as “not configured,” while `firebase appcheck:providers:list --app 1:385697829243:web:436edd4f97127e78cfadde --project treep-c0e36` reports the Super Admin's reCAPTCHA Enterprise provider configured, with 1-hour TTL and minimum score 0.5. Inspection of that active Firebase CLI implementation shows it uses the App Check `:batchGet` endpoint for the aggregate list and a per-app `GET` endpoint for the provider list. This narrows the mismatch to the aggregate/per-app response paths; it does not prove whether the batch endpoint, backend data, or CLI interpretation is wrong. Do not use the aggregate label alone as a reason to remove or reconfigure the provider.

Local Admin source selects the live-development site-key variable and initializes its reCAPTCHA Enterprise provider before Firebase Auth, Firestore, Functions, and Storage. Prior readback matched the local key to the registered provider. Both Admin domains (`treep-c0e36-admin.web.app` and `treep-admin.aesprt.com`) were previously confirmed on the key's allowed-domain list, and interactive protected Admin reads succeeded on both. Fresh automated Chromium contexts, headed and headless, previously returned HTTP 403 `PERMISSION_DENIED: App attestation failed`. The evidence is consistent with an automation/browser attestation or risk-assessment difference, but does not establish that as the cause. Current GCP access does not permit a fresh read of reCAPTCHA/API-key restrictions, so those cannot be ruled out.

Read-only owner inspection: Firebase Console → **Security → App Check → Apps** for app provider registration; **Security → App Check → APIs** for service status and metrics; Google Cloud Console with project `treep-c0e36` selected → **Fraud Defense → Keys** to read the allowed-domain list (confirm `treep-c0e36-admin.web.app` and `treep-admin.aesprt.com`); **APIs & Services → Credentials** for Firebase Web API-key restrictions. Do not change a provider, domain, API restriction, score, TTL, or enforcement setting to make automation pass. The provider-list command can print the public site key; omit the value from notes and never copy any debug token into chat or source.

A prior headless Admin SDK `getToken` was throttled after a 403 (`appCheck/initial-throttle`) with a one-day retry delay. Do not attempt another token exchange until the full retry interval from that attempt has elapsed. Firebase CLI configuration reads do not exchange an App Check token.

Fresh service listing on 2026-12-04:

| Service | Current state |
|---|---|
| Firebase Authentication | Unenforced |
| Cloud Firestore | Unenforced |
| Firebase Storage | Unenforced |
| Firebase AI Logic | Off |
| Realtime Database | Off |
| SQL Connect | Off |
| Replay protection | Off |
| Callable Functions | Source sets `enforceAppCheck: !isEmulator`; deployed configuration not freshly read |

Suggested staged sequence: (1) reconcile app/provider API views; (2) check client SDK wiring, key domains and signing/project linkage; (3) gather genuine compatible-client metrics and verify Play Integrity on supported devices; (4) review expected failures by app and service; (5) propose one service at a time with a rollback trigger and observation window. No enforcement change is authorized by this plan. Firebase's [App Check metrics guidance](https://firebase.google.com/docs/app-check/monitor-metrics) supports checking service traffic before enforcement; [reCAPTCHA Enterprise provider guidance](https://firebase.google.com/docs/app-check/web/recaptcha-enterprise-provider) describes web provider configuration.

## Live synthetic Partner lifecycle: write inventory and limits

No live lifecycle was run. The following is the expected surface from the current Functions implementation and must be rechecked against the chosen actor and current requirements before approval.

| Step | Expected writes / effects | Preconditions and evidence |
|---|---|---|
| Test actor setup (only if needed) | Firebase Auth user; `users/{uid}` profile; `consentRecords`; verified phone link. | Use a separate owner-approved actor. Phone must be verified by the configured fictional test path. Do not reuse the Passenger account or add real identity data. |
| `createVerificationDraft` | Hashed `_rateLimits` records; `operators/{operatorId}` in DRAFT; `verificationRequests/{requestId}` revision 1; `verificationApplicants/{uid}` pointer; hashed `_idempotency` mapping; `verificationEvents` with `DRAFT_CREATED`. | Active complete profile, current consent, verified Auth phone, allowed partner type, and `verificationRequirements.policyState === APPROVED_FOR_ENVIRONMENT`. Do not alter policy state to bypass a block. |
| `updateVerificationDraft` | Updates request/operator onboarding; writes rate-limit and `verificationEvents` (`DRAFT_UPDATED` or `RESUBMISSION_DRAFT_CREATED`). | Data must match verified phone and Auth email. |
| Upload and `registerVerificationDocument` | Private Storage object at `verification/{uid}/{requestId}/{documentId}/{fileId}`; `verificationDocuments/{documentId}` metadata marked `QUARANTINED` / `NOT_SCANNED`; request document count; verification event. Replacement marks prior metadata `REPLACED`; old object is not automatically deleted. | Synthetic, watermarked files only. Malware scanning is not implemented; never upload real identity documents. Verify file size/type and private read boundary. |
| `submitVerification` | Request/operator transition to `SUBMITTED`; `verificationEvents`; `auditLogs` action `VERIFICATION_SUBMITTED`; rate-limit record. | Required declarations, documents and verified phone must be current. |
| Admin `startVerificationReview` | Request becomes `UNDER_REVIEW`, reviewer assigned; operator verification status updated; `verificationEvents` and `auditLogs`. | Authorized reviewer and explicitly approved request ID. |
| Admin additional-information decision | Request becomes `ADDITIONAL_INFORMATION_REQUIRED`; reason/reviewer/decision timestamps; operator status updated; `verificationEvents` and `auditLogs`. | Owner approves exact review decision. |
| Resubmission | Revision increments; request/operator return to DRAFT; reviewer/decision fields cleared; onboarding updated; replacement object/metadata/events as applicable. Old Storage object remains unless a separately approved cleanup occurs. | Use only server-supported statuses and a retention ledger. |
| Final approval | Request/operator update; operator may become ACTIVE/APPROVED; `operatorMembers/{operatorId}_{uid}` created with role `INDEPENDENT_DRIVER` or `OPERATOR_OWNER`, scope `profile:view`. | Approval creates a real membership record, even though this scope does not grant trip publishing. Requires separate approval. |

Every callable also writes `_rateLimits`. Live Auth/profile/consent setup adds further persistent records. Maintain a private owner-controlled ledger of UIDs, request IDs, document IDs, timestamps, decisions and retention owner. Do not delete records or Storage objects until an approved retention policy and cleanup operation exist. Expected costs include callable invocations, Firestore reads/writes, Storage upload/download and retained objects. A configured Firebase fictional phone test number avoids a real SMS; stop if configuration cannot be confirmed.

### Owner approval request — proposed scope only

This is the precise scope to approve for a future live test; recording it here does not authorize execution. Target Firebase project `treep-c0e36`, existing **Treep Partner Development** app, one newly created dedicated Firebase Auth UID, and proposed type `INDEPENDENT_DRIVER` only if the current `platformSettings/verificationRequirements` is already `APPROVED_FOR_ENVIRONMENT` and includes that type. If the requirement is absent or not approved, stop without changing policy. Use one owner-selected configured fictional Philippine number, a synthetic profile and current consent, and watermarked synthetic documents only. Do not reuse the Passenger UID with the historical deletion request. Do not create a new Admin account or grant reviewer access.

Proposed steps: (1) create/verify the dedicated test identity after separate OTP approval; (2) complete synthetic profile and current consent; (3) create one draft; (4) save required onboarding fields; (5) upload one synthetic file per currently required category, each under 1 MiB, to private Storage; (6) submit; (7) an existing owner-authorized Admin reviewer reads the queue/details and requests additional information; (8) revise the draft, increment revision, replace only approved synthetic fixtures, and resubmit; (9) finish with **REJECTED**.

Expected effects: one Firebase Auth test user; `users/{uid}` and two current-version `consentRecords`; one `operators/{operatorId}`, `verificationRequests/{requestId}`, `verificationApplicants/{uid}`, `_idempotency` mapping and `DRAFT_CREATED` event; request/operator updates and `DRAFT_UPDATED` / `RESUBMISSION_DRAFT_CREATED` events; private objects at `verification/{uid}/{requestId}/{documentId}/{fileId}` and `verificationDocuments/{documentId}` metadata marked `QUARANTINED` / `NOT_SCANNED`; document counts; `SUBMITTED`, `UNDER_REVIEW`, and `ADDITIONAL_INFORMATION_REQUIRED` request/operator states; `REVIEW_STARTED`, `ADDITIONAL_INFORMATION_REQUIRED`, and `VERIFICATION_SUBMITTED` events/audit records; then `REJECTED` request/operator state and matching event/audit records. Each callable also writes a rate-limit record. Replaced Storage objects remain until separately cleaned up.

With the proposed rejection finish, no `operatorMembers` record or partner permission is granted; the operator remains rejected. An `APPROVED` finish is outside this request: it changes the operator to `ACTIVE` / `APPROVED` and creates an active `operatorMembers/{operatorId}_{uid}` membership with role `INDEPENDENT_DRIVER` and scope `profile:view`. It does not grant trip publishing, but it is a real permission change; require a separate request-ID-specific owner approval after the submitted record is reviewed.

Expected cost is limited but nonzero: one Auth user; one draft and one revision; callable invocations/compute; Firestore reads/writes for profile, consent, rate limits, request/operator, idempotency, events and audit logs; private Storage writes and retained bytes for original/replacement fixtures; Admin reads/downloads; and applicable logging, network, and existing project usage. Exact currency cost depends on document count/size, region, current plan/pricing, data transfer and concurrent project usage. No fresh budget read is available, so no dollar estimate is asserted. Before approval, record maximum expected bytes and confirm the current budget.

Cleanup/retention: keep a private owner-controlled ledger of test UID, operator/request/document IDs, object paths, revisions, decisions, timestamps, reviewer and retention owner. No automatic or immediate deletion is included. After an approved retention policy, separately authorize cleanup of test Auth/profile/consent/request/operator/applicant/idempotency/rate-limit and Storage data as technically appropriate; retain or anonymize only events/audit/financial records counsel and the owner determine must remain, and preserve legal holds. The current system has no end-to-end cleanup worker, and replacing a document does not remove its old object.

**Owner approval text to return after the phone setup is read back:** “I approve one live synthetic Partner test in `treep-c0e36` using the existing Treep Partner Development app, one dedicated test Auth UID, type `INDEPENDENT_DRIVER` only if already enabled by the current approved requirements, an owner-configured fictional Philippine test number, approved synthetic watermarked files, the additional-information/revision/resubmission steps, and final `REJECTED` decision. I approve the listed Auth/Firestore/Storage writes and costs, and assign [owner] to the private retention ledger. I do not approve an `APPROVED` membership grant, cleanup/deletion, policy change, real SMS, or production action.” The owner must fill the retention owner and explicitly confirm each scope. This template is not itself approval; authorization for the test-account OTP session remains separate.

## Separate infrastructure proposals

Each proposal below is independent. The findings are historical unless the preceding read-access work refreshes them. None authorizes a change.

### A. Runtime service-account least privilege

- **Current config:** historical read found 26 callables using the default Compute service account with project-wide `roles/editor`; fresh bindings are unavailable.
- **Risk:** broad credentials increase the impact of a compromised function and obscure which function needs which data permissions.
- **Recommendation:** map function call graphs and required Google APIs; create one or more dedicated runtime service accounts split by trust/data class where useful; grant only exact roles/permissions at the narrowest project, database or bucket scope. Keep required logging and platform runtime permissions.
- **Permissions/services:** owner-approved IAM read first; later IAM service-account create/bind and Cloud Functions/Run deploy rights. Touches IAM, Functions/Run, Auth, Firestore, Storage and logging only as mapped.
- **Expected app impact:** none if permissions match behavior; a missing permission can break the affected callable. Client rules and user-visible workflows remain the acceptance surface.
- **Migration:** canary one low-risk function with a dedicated identity; exercise its real read/write paths in a synthetic environment; roll out function-by-function; remove Editor only after full call-graph coverage.
- **Validation:** inspect deployed service account per function; test allowed and denied data operations; check Cloud logs for permission errors; rerun emulator and relevant integration checks.
- **Rollback:** rebind the prior identity to the canary function and redeploy the prior known-good revision; retain a change log and exact role diff.
- **Owner approval:** explicit approval for account creation, IAM changes, deployment and any removal of existing bindings.

### B. Verification Storage privacy hardening

- **Current config:** historical read: UBLA disabled, PAP inherited, no public bucket IAM/ACL binding; Firebase JSON endpoint wildcard CORS; anonymous object reads denied by Rules. Refresh all facts, token metadata and ACLs first.
- **Risk:** ACL complexity, bearer download-token URLs, excess browser origins or accidental public access can undermine private verification-document handling. CORS alone is not authorization; Rules remain the access boundary.
- **Recommendation:** inventory all object ACLs and download tokens; confirm every legitimate access path; evaluate UBLA enablement, enforced PAP, least-privilege bucket IAM and Admin-only CORS origins. Avoid placing tokenized object URLs in logs or UI.
- **Permissions/services:** read needs `storage.buckets.get`, `storage.buckets.getIamPolicy`, and specific metadata reads; future changes require bucket/Rules deployment permissions. Touches Cloud Storage and Firebase Storage Rules.
- **Expected app impact:** SDK reads/uploads should remain authenticated through Rules; changing CORS may affect browser uploads. UBLA may break any legacy ACL-dependent flow.
- **Migration:** test signed-in upload/read and cross-account/anonymous denied access in emulator/staging; inventory ACL/token use; stage CORS separately. Enable UBLA only after compatibility review because reverting to fine-grained ACLs is time-limited/irreversible after the provider's recovery window.
- **Validation:** test same-account authorized access, cross-account denial, unauthenticated denial, allowed Admin origin preflight, and rejected unapproved origin; verify no public IAM/ACL grants and inspect object token use.
- **Rollback:** restore prior CORS or bucket policy if an approved change breaks a known client. Treat UBLA as a one-way migration after its recovery window; do not plan a rollback that depends on re-enabling object ACLs.
- **Owner approval:** explicit approval per CORS, bucket IAM, Rules, token/ACL, or UBLA/PAP change.

### C. App Check service enforcement

- **Current config:** Auth/Firestore/Storage Unenforced; several App Check listing/provider findings conflict; Android Play Integrity is not validated. Callable source enforces outside the emulator.
- **Risk:** enforcing before genuine clients can obtain valid tokens can block sign-in, data access, uploads or Admin operations. Weakening provider restrictions to satisfy automation would admit less trustworthy clients.
- **Recommendation:** reconcile provider views, verify app wiring and legitimate device verdicts, gather per-app/service metrics, then propose staged service changes with explicit failure thresholds.
- **Permissions/services:** App Check Admin; observe Auth, Firestore, Storage, Functions and client diagnostics. Any API/key/domain/enforcement changes require separate permission/approval.
- **Expected app impact:** valid clients should continue; stale, unsupported or unconfigured clients may be rejected. Debug tokens are development-only and do not prove production integrity.
- **Migration:** verify metrics and device coverage; stage one service; observe an agreed window; proceed separately for each service.
- **Validation:** compare allowed/invalid client outcomes, monitor error rates and callable/upload flows, confirm rollback instructions before enabling.
- **Rollback:** return only the affected service to its previously recorded enforcement state if approved thresholds are exceeded; preserve evidence and investigate the provider decision.
- **Owner approval:** explicit approval for each service and provider-setting change. No change is authorized by this register.

### D. Billing visibility and alerts

- **Current config:** project linkage was historically observed; budget listing and notification coverage are not freshly verified. Billing Budgets API was unavailable to the earlier request consumer.
- **Risk:** unobserved spend and missing alert recipients can delay response. A budget is an alerting threshold, not a hard spend cap.
- **Recommendation:** first read linkage, existing budgets, thresholds, forecast settings and notification recipients; then propose budgets and route notifications to owner-approved recipients.
- **Permissions/services:** Billing Account viewer/budget read access; API enablement and budget writes require Billing permissions. Touches Cloud Billing and Cloud Billing Budgets API.
- **Expected app impact:** read-only inspection none; budget alerts add notifications but do not change app behavior or stop service usage.
- **Migration:** capture current configuration, owner-selected thresholds and recipient list; add one alert only after approval; send a controlled test notification if supported.
- **Validation:** verify project/account linkage, budget filters, actual/forecast thresholds, recipients and successful notification delivery.
- **Rollback:** remove or disable only the newly approved alert if it misroutes; retain any pre-existing budget and notification configuration.
- **Owner approval:** explicit approval to enable an API or create/change notification/budget resources.

## Account deletion and legal/business decisions

### Implemented behavior versus required policy

`requestAccountDeletion` requires `confirmed=true` and recent authentication (within 600 seconds). It idempotently records `accountDeletionRequests/{uid}` with status `REQUESTED` and an `auditLogs` event `ACCOUNT_DELETION_REQUESTED`. It does not acknowledge the user, deactivate the account, revoke sessions, erase or anonymize data, delete Storage objects, or run a worker. The last live read (2026-12-03) showed `REQUESTED`, Auth enabled, and profile `ACTIVE`; this was not refreshed on 2026-12-04 or in the current continuation. Do not read, process, deactivate, or erase this account until the owner/counsel decisions and separate execution approval are recorded.

Proposed decision and execution record, pending qualified Philippine legal review:

| Step | Decision/action to settle | Current implementation |
|---|---|---|
| Acknowledge | Set owner-selected acknowledgement SLA/channel; explain that request receipt does not mean deletion is complete. | No acknowledgement workflow. |
| Confirm identity | Decide proportional identity/re-authentication checks and a safe contact channel; do not collect another identity document by default. | Recent login was required when the request was submitted; no processing confirmation step exists. |
| Deactivate and revoke sessions | Decide if/when to block sign-in, revoke refresh tokens, and preserve support/appeal access. | Request submission leaves Auth enabled and profile `ACTIVE`; no deactivation/session revocation. |
| Inventory and hold | Identify Auth, profile, phone, consent, verification metadata/documents, operator membership, trip/booking, payment, support, security, audit, exports and backups. Decide legal/financial/dispute holds and access restrictions. | No deletion inventory, hold workflow or erasure worker. Source confirms the request record and audit event only. |
| Delete or anonymize | Counsel and owner set purpose- and data-class-specific triggers/periods, methods, backup expiry, processors and completion evidence. | Not implemented. No period is assumed here. |
| Retain | Identify financial/accounting, fraud/safety, legal-claim and security/audit records that may or must remain; document basis, minimal fields, access and schedule. | The request event remains in audit; no policy determines other records. |
| Notify and close | Choose completion/partial completion/denial wording, timing, appeal route, and retry/failure evidence without falsely reporting completion. | No completion notification or close-out state. |

The Philippine National Privacy Commission's [Data Privacy Act text](https://privacy.gov.ph/data-privacy-act/) and [Implementing Rules and Regulations](https://privacy.gov.ph/implementing-rules%20regulations-data-privacy-act-2012/) describe purpose-limited retention, including fulfillment of the declared purpose, legal claims, legitimate business purposes consistent with applicable standards, or periods provided by law. The Act's erasure/blocking right has conditions; it does not provide one universal retention period for all data. This is an issue list for counsel, not a legal conclusion. Qualified Philippine counsel must identify applicable transport, tax, consumer, financial, privacy, and litigation requirements for each data class.

Before implementation, owner and counsel should record: responsible personal information controller/processor and privacy contact; purpose/lawful basis by data class; acknowledgement and completion SLAs; identity confirmation; immediate restrictions and session effects; legal-hold trigger/release; retention/deletion/anonymization schedule by class including backups and vendors; financial/audit/security records to retain and basis; user notice and appeal path; deletion verification evidence; and approval owners. After those decisions, prepare a separate implementation and cleanup plan. No existing account or record is to be processed or permanently deleted under this document.

### Decisions for the owner and Philippine counsel

| Topic | Decision required |
|---|---|
| Business roles and responsibility | Legal entity/operator identity; marketplace versus carrier/operator responsibilities; contracting parties; payment/booking-fee and direct-fare relationship; who handles transport incidents. |
| Eligibility and verification | Supported partner categories, minimum age/eligibility, documents by category, reviewer criteria, appeal and resubmission policy, and when privileges become active. |
| Privacy purposes and legal basis | Purposes and legal basis for profile, phone, location, identity documents, trip and payment data; access roles; consent wording/versioning and withdrawal impact. |
| Retention and deletion | Retention schedule by data class, deletion SLA, legal/financial hold rules, backup/export behavior, anonymization criteria, and audit records allowed to remain. No period is assumed here. |
| User terms and service | Terms, booking/cancellation/refund rules, fare flow, operator responsibilities, prohibited conduct and limitations. |
| Safety and support | Incident handling, complaints/escalation, emergency/support contacts, response expectations and document review contact. |
| Jurisdiction and regulatory review | Operating jurisdictions, required permits/registrations, applicable Philippine transport, consumer, privacy and tax requirements, and regulator/agency obligations as advised by counsel. |
| Document safety | Malware scanning provider/SLA, quarantine and access policy, file retention, breach response and deletion of replaced objects. Current metadata marks uploads `NOT_SCANNED`; do not present this as scanned. |

## State protected during this continuation

No cloud provider/configuration, IAM, Storage, billing, Rules, Hosting, Functions, Auth, App Check enforcement, live account, verification record, deletion request, or SMS route was mutated. No Git push, publication, or Phase 3 work occurred. Local Android source/tests, screenshots and records are intended for review and local commits only.
