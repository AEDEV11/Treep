# Account Deletion

Development draft explaining the current Treep Passenger and Treep Partner account-deletion request flow, what it does, and the work still required before deletion can be completed.

**Status:** DEVELOPMENT DRAFT — NOT APPROVED
**Version:** Draft 0.1
**Last updated:** 3 December 2026
**Effective date:** None assigned
**Public route:** /account-deletion

> This generated review copy is rendered from apps/public-web/src/content/legalDocuments.ts. It is a development draft only. Do not publish it as approved legal text or activate it as a consent document.

## 1. Overview and scope
<!-- section-id: deletion-overview -->
This development draft applies to accounts used with Treep Passenger and Treep Partner. Treep uses one Firebase Authentication UID as the canonical identity, so a person who uses both apps has one account and one account-deletion request. The request is not limited to one app or partner profile.

Treep's current Android applications let an authenticated account holder submit an account-deletion request. The backend records the request only; it does not route it to a review queue today. It does not immediately or automatically delete an account, sign the user out, suspend access, or erase personal information.

> **Development draft — not an active service commitment**
>
> This page is not an approved deletion policy and does not promise an outcome, processing time, or retention period. The completion process, accountable entity, external request channel, and retention schedule still require owner and Philippine counsel review.


## 2. Request deletion in Treep Passenger or Treep Partner
<!-- section-id: deletion-in-app -->
- Sign in to the Treep account for which you want to request deletion in either Treep Passenger or Treep Partner.
- Open the account profile, then choose Account settings.
- Choose Request account deletion and review the confirmation message.
- Confirm the request. If the most recent authentication is older than ten minutes, the app asks you to reauthenticate with a linked Google or verified phone credential before it submits the request.

The request is submitted to a protected Firebase callable function for the signed-in account. The server checks that the account is active, that the request is explicitly confirmed, and that recent authentication is present. It rate-limits submissions, writes a server-timestamped REQUESTED record keyed by the account UID, and appends an audit event. Repeating a successful request for that UID does not create a second request record.

After submission, the app can confirm only that a request was recorded. The current implementation has no deletion-review queue, completion status, automatic processor, approved response timeline, or user-facing way to check progress. Submitting a request does not delete the Firebase Authentication account or data.

> **Keep access until a separate outcome is communicated**
>
> A request does not sign you out or prevent you from using the account. Do not assume the request has been completed because the confirmation appeared in the app.


## 3. Request deletion outside the apps
<!-- section-id: deletion-outside-app -->
There is currently no approved external deletion-request form, email address, postal address, or other public contact channel for Treep. This informational page does not submit a request. Do not send identity documents or account credentials to an address found elsewhere or through an unofficial channel.

Before public app-store release, Treep must provide an accessible external web resource with a functional way for users who no longer have the apps to request deletion. The owner must approve and publish a monitored submission channel, identity-verification procedure, request handling process, status/response process, and clear disclosure of any information retained for legitimate purposes. The channel must not require reinstalling or signing into the app to start the request.

Google Play requires apps that allow account creation to provide a readily discoverable in-app deletion path and an external web resource where the account deletion can be requested. A link to that resource must be entered in the Play Console field. The current request-only backend and this page do not establish that Treep meets those requirements. See [Google Play's account deletion policy](https://support.google.com/googleplay/android-developer/answer/13327111) and review the [Privacy Policy draft](/privacy-policy).


## 4. Information that may be deleted
<!-- section-id: deletion-information -->
After a request process and retention schedule are approved, Treep expects to assess which information can be deleted or de-identified, including account profile and contact fields, notification preferences, profile-photo objects, public-profile projections, and personal information in incomplete partner applications. Account-level deletion may also require deletion of the Firebase Authentication identity and access credentials.

For Treep Partner, the review must cover operator profile information, onboarding details, uploaded verification documents, revisions, and related personal information. Deletion scope may differ for documents or records needed to resolve a dispute, investigate misuse, demonstrate a decision, or meet a legal obligation. A request alone does not currently trigger any of these deletions.

Treep does not currently have booking, payment, trip-history, or customer-support workflows in the public website. Any future account-deletion process must include data held by each service provider and service used by the account, and must explain the result for Passenger and Partner capabilities that share the same UID.


## 5. Information that may need to be retained
<!-- section-id: deletion-retention -->
Some information may need to be retained or restricted where there is a legitimate and documented reason, such as legal or regulatory obligations, financial or tax records, an active transaction, a complaint or dispute, fraud prevention, security investigations, protection of rights, or evidence needed to explain an account or verification decision. Retention should be limited to the information and period necessary for that reason.

Potential records include transaction and payment records if those features are introduced, partner-verification decisions and supporting evidence, consent records, security and audit events, deletion-request history, and information subject to a legal hold. Treep has not approved which categories must be retained, the applicable legal basis for each, access restrictions, or a retention duration. No retention period is promised here.

> **Retention schedule still required**
>
> Before deletion can be completed, the owner and counsel must approve a category-by-category schedule for active systems, private files, audit records, backups, and service providers, including when restricted information can be erased or anonymized.


## 6. Deletion is different from temporary suspension
<!-- section-id: deletion-vs-suspension -->
A temporary suspension or deactivation limits account access. It does not by itself remove the Firebase Authentication account or erase personal data. Conversely, submitting the current deletion request does not suspend or deactivate the account. Treep has not approved the relationship between suspension, an active partner review, an investigation, and a deletion request; each case needs an authorized review under a documented process.

Deletion should result in removal or de-identification of associated user data except for information that an approved retention rule permits or requires Treep to keep. A freeze or suspension alone is not a completed account deletion.


## 7. Privacy rights and request handling
<!-- section-id: deletion-rights -->
Depending on the circumstances and applicable Philippine law, a person may have rights to be informed, access or correct personal information, object to certain processing, request erasure or blocking, seek damages, complain to the National Privacy Commission, or exercise other applicable rights. Rights can be subject to legal conditions and exceptions. See the [Privacy Policy draft](/privacy-policy) and the National Privacy Commission's [data-subject rights information](https://privacy.gov.ph/data-subject-rights/).

Treep has not yet approved a public privacy-request contact, identity-check procedure, case owner, response timelines, escalation method, or appeal process. Until those details are approved and published, this page does not create a functional external route for deletion or other privacy requests.


## 8. Support and contact information
<!-- section-id: deletion-contact -->
> **No public contact channel is available yet**
>
> Treep has not approved a monitored support or privacy contact address, telephone number, postal address, or external request form. No contact details are published here. The owner must provide and test an appropriate channel before app-store release.

For other account conditions and the draft description of Treep's data handling, read the [Privacy Policy](/privacy-policy) and [Terms of Service](/terms-of-service). Both are development drafts and are not active notices or agreements.


## 9. Requirements before public release
<!-- section-id: deletion-release-requirements -->
- Approve a responsible legal entity, public support/privacy contacts, and an accountable owner for each deletion request.
- Build and verify a request workflow with review, status, completion, rejection/retention reason, audit history, and user notification; the current callable only creates REQUESTED records.
- Implement authorized removal or de-identification across Firebase Authentication, Firestore projections and profiles, Cloud Storage photos and verification files, logs and downstream providers, subject to documented legal retention and legal holds.
- Provide a public external request route that works without installing or signing in to either app, plus a readily discoverable in-app path in both apps.
- Publish approved eligibility, identity verification, processing and retention disclosures without inventing deadlines or promising immediate completion.
- Complete the Google Play Data safety account-deletion declarations and enter/test the public deletion URL in Play Console for each applicable listing.
- Test complete deletion, retained-record restrictions, repeat requests, account linking, suspended accounts, identity verification, provider cleanup, audit evidence, and recovery/error handling with synthetic accounts.

The checklist is a release gate, not a statement that the current product satisfies Google Play policy or any legal requirement. No production consent text or synthetic Firebase policy setting is changed by this development draft.


## 10. Draft status and updates
<!-- section-id: deletion-changes -->
This Account Deletion page is Draft 0.1, last updated 3 December 2026, and has no effective date. It is provided for owner and Philippine counsel review only. It must be revised to match the approved backend workflow, contact channel, retention schedule, applicable laws, Google Play requirements, and final Privacy Policy before publication as a service policy.
