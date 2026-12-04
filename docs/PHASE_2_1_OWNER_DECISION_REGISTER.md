# Phase 2.1 Owner Decision Register

Updated: 2026-12-04

This register turns the remaining Phase 2.1 gates into concrete owner actions. It documents recommendations and read-only findings; it does not authorize any cloud mutation, live test record, SMS, deletion, publication, or deployment.

## Owner actions and approvals

| Decision | Current finding | Owner action | Approval needed before execution |
|---|---|---|---|
| GCP read access | Active gcloud account `adriel.dev.123@gmail.com` targets `queueease-6f749`; project read for `treep-c0e36` was denied. Firebase CLI authentication is separate. | Reauthenticate gcloud as an account authorized for `treep-c0e36`, verify active account/project, then refresh IAM, runtime service account, Storage and billing readbacks. Exact commands are below. | Owner supplies/authorizes the account and grants read-only access. Do not share credentials or tokens in chat. |
| Fictional Philippine phone test | Existing Firebase fictional numbers are NANP and are rejected by Treep's Philippine mobile-number validation. | Select a confirmed-unused, non-real supported Philippine mobile number in E.164 and a six-digit code; configure and read back in Firebase Console. | Owner approval for the selected test number/code and live test session. Never use a real person's number as a fictional test. |
| Live Partner lifecycle | No live request, document, review decision or role grant was created in this continuation. One test can touch Auth, Firestore, private Storage and audit/event collections. | Approve the exact test actor(s), test number, synthetic watermarked documents, lifecycle steps and private retention ledger. | Separate explicit approval for each live test, upload, submission, reviewer decision and resulting role grant. |
| App Check investigation/enforcement | Provider listing and aggregate app listing conflict; fresh service list shows Auth/Firestore/Storage Unenforced. | Resolve registration/runtime discrepancies, validate genuine client tokens/metrics, then propose service-by-service enforcement. | Explicit approval for any provider, key, domain, enforcement, replay-protection or deployed-function setting change. |
| Runtime IAM | Historical read found 26 callables using the default Compute service account with project `roles/editor`; no current read was possible. | Re-read bindings and map each Function's actual API calls before designing dedicated service accounts. | Explicit approval for IAM bindings, account creation, function deployment or removal of Editor. |
| Private verification Storage | Historical read found UBLA disabled and PAP inherited; no public bucket IAM/ACL binding; wildcard CORS on JSON endpoint, while anonymous object reads were denied by Rules. | Refresh bucket policy, ACL, CORS, object-token and Rule evidence; assess compatibility before any hardening. | Explicit approval for bucket, Rules, CORS, ACL, token or object changes. |
| Billing | Budget/alert coverage remains unknown; earlier budget listing lacked API access. | Enable read-only visibility and inventory linkage, budgets, notification channels and owners. | Explicit approval to enable a Cloud API or create/change a budget or alert. Budgets notify; they do not cap spend. |
| Privacy, retention and deletion | Legal documents are drafts. Account deletion records a request only; there is no erasure worker or approved schedule. | Philippine counsel and the business owner settle the decisions below. | Legal decision before implementing retention/deletion behavior or processing the existing `REQUESTED` account-deletion record. |
| TalkBack | Installed but disabled on the test phone; only semantics/touch-target assertions were exercised. | Run and document the focused screen-reader check with original device settings. | Owner to enable it for the test and restore its prior state afterward. |
| Dependency re-audit | Last audit was 2026-12-03; advisories remain recorded in `SECURITY_DEPENDENCY_AUDIT.md`. | Re-run npm audits on or after 2026-12-09 and review supported upstream releases. | Approval before accepting risk changes or changing dependency versions. |

## Fictional Philippine phone-number setup

Firebase's phone-auth test numbers are fictional provider-side test configuration; Firebase documents that they avoid sending an SMS when the configured number is used. The configured number and code must match exactly, and the documented list is limited to 10 test numbers. See [Firebase Android phone authentication](https://firebase.google.com/docs/auth/android/phone-auth).

Owner steps:

1. In Firebase Console, open project `treep-c0e36` → **Authentication** → **Sign-in method** → **Phone numbers for testing**.
2. Choose a confirmed-unused, non-real Philippine mobile test number that Treep accepts, formatted canonically as `+639XXXXXXXXX`. Confirm the carrier/prefix is within the app's supported mobile plan; do not invent an unassigned-number range.
3. Choose an owner-controlled six-digit test code, add the number/code, save, then read back the exact configuration.
4. Only after owner approval, use that exact number/code from the approved development build. Stop if Firebase indicates a real SMS route, if the number is not configured, or if a live OTP is sent unexpectedly.
5. Do not put real identity data or a real person's phone number in the test account. Existing Firebase NANP test entries are incompatible with the app's Philippine-only normalizer and must not be used to bypass validation.

Do not weaken `PhilippinePhoneNumber.normalize` or use a permissive test-only validator to make the existing NANP records pass.

## GCP read-only reauthentication and minimum access

Use a terminal where the project-authorized account is available. The commands below authenticate and read state only; they do not mutate Firebase/GCP resources:

```sh
gcloud auth login aedev98@gmail.com
gcloud config set account aedev98@gmail.com
gcloud config set project treep-c0e36
gcloud auth list --filter=status:ACTIVE --format='value(account)'
gcloud config get-value project
gcloud projects describe treep-c0e36 --format='value(projectId)'
```

If project IAM policy reads are denied, request `roles/iam.securityReviewer` or a custom role limited to the exact read permissions. Google's [Security Reviewer role guidance](https://docs.cloud.google.com/iam/docs/viewing-grantable-roles) identifies project IAM policy viewing as a supported review use case. For function/runtime inspection, request only the needed Cloud Functions/Cloud Run get/list and service-account get/list permissions. Do not grant `roles/editor` for assessment.

For Storage, `roles/storage.bucketViewer` covers bucket metadata but does not grant bucket IAM-policy viewing; Google's [Cloud Storage IAM role reference](https://docs.cloud.google.com/storage/docs/access-control/iam-roles) distinguishes these permissions. Request `storage.buckets.get` for metadata/CORS and `storage.buckets.getIamPolicy` for policy readback. Add object metadata read only if a specific token inventory requires it; do not grant object-content reads or write/delete permissions for this assessment.

For billing, request the minimum Billing Account / budgets read role that can list project billing linkage, budgets and notification channels. If the Billing Budgets API is disabled, enabling it is a cloud change and requires separate approval. Google's [Cloud Billing budget guidance](https://docs.cloud.google.com/billing/docs/how-to/budgets) explains that budgets notify; they are not spend caps.

Record principal, project, read timestamp, exact denied permission and result. Do not retry a known-denied call until the identity or grant changes. Never paste access tokens, credential files or private key material into chat or the repository.

## App Check readiness

An app's provider registration, SDK/key wiring, token exchange and service enforcement are separate facts. Readiness is incomplete until all four agree.

| Firebase app | App ID | Read-only provider finding | Local/runtime finding | Next check |
|---|---|---|---|---|
| Admin Web | `1:385697829243:web:436edd4f97127e78cfadde` | App-specific reCAPTCHA Enterprise provider reports configured, TTL 3600s, minimum score 0.5. | Live-development site key is present and matches the provider site key. Admin initializes App Check before Auth/Firestore/Functions/Storage. | Resolve aggregate-list conflict, verify allowed origins/key restrictions and inspect genuine browser metrics. |
| Public Web | `1:385697829243:web:dc3cdc73cab0ce0ecfadde` | App-specific provider read reports reCAPTCHA Enterprise configured, TTL 3600s. | Public source currently has no Firebase SDK `initializeAppCheck` call; provider registration alone does not establish a token-producing client. | Confirm whether Public needs Firebase/App Check at all; validate wiring only if a protected Firebase request is intended. |
| Passenger dev | `1:385697829243:android:617002668c764846cfadde` | App-specific provider read reports reCAPTCHA Enterprise; Play Integrity reports `n/a` / `NO_INTEGRITY`. | Dev build can select live project and debug App Check; do not confuse debug-token exchange with production device attestation. | Validate real Play Integrity verdict on a supported, genuine device and confirm package/signing linkage. |
| Partner dev | `1:385697829243:android:ac8b353703052c6ecfadde` | Same provider status; Play Integrity not validated. | Live-development wiring exists; no live verification flow was exercised here. | Same device-verdict check, then validate protected calls with a synthetic actor only after approval. |
| Passenger prod | `1:385697829243:android:edeefbe23e005bd9cfadde` | Same provider status; Play Integrity not validated. | Production-config test APK intentionally has empty Firebase settings. | Verify release signing/certification and genuine production token exchange without changing enforcement. |
| Partner prod | `1:385697829243:android:b4f44ef0c4efa9b3cfadde` | Same provider status; Play Integrity not validated. | Production-config test APK intentionally has empty Firebase settings. | Verify release signing/certification and genuine production token exchange without live Partner writes. |

The aggregate `firebase appcheck:apps:list` reported all six as “not configured,” conflicting with the direct provider reads. Do not assume the direct provider result explains the aggregate discrepancy. A prior headless Admin SDK `getToken` was throttled after a 403 (`appCheck/initial-throttle`) with a one-day retry delay; do not retry before that delay expires. No site key was printed in logs or committed.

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

`requestAccountDeletion` requires `confirmed=true` and recent authentication (within 600 seconds). It idempotently records `accountDeletionRequests/{uid}` with status `REQUESTED` and an `auditLogs` event `ACCOUNT_DELETION_REQUESTED`. It does not deactivate the account, revoke sessions, erase or anonymize data, delete Storage objects, or run a worker. Historical live read showed the request still `REQUESTED`, Auth enabled, and profile `ACTIVE`; it was not refreshed on 2026-12-04. Do not process it until the owner/counsel decisions are recorded.

Proposed state machine, pending legal review: acknowledge receipt; verify identity/recent authentication; define temporary deactivation/session revocation; identify active bookings, disputes and financial obligations; restrict data while applying approved legal holds; delete or anonymize each class at its approved schedule; retain only approved legally required audit records; notify the user; make retries/idempotency and failure recovery explicit. The implementation must not invent retention periods or silently conflate a request with completed deletion.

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
