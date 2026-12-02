# Legal and regulatory launch requirements

**Status:** launch checklist for owner and Philippine counsel, not legal advice or a determination that Treep or any operator is authorized. Confirm current laws, implementing rules, agency guidance, and the legal classification of each party before launch.

## Data privacy

Review the Data Privacy Act, its IRR, and current NPC circulars. Assign the personal information controller/processor roles for Treep, operators, Firebase/Google, payment provider, support vendors and notification delivery; identify lawful basis and purpose for each data category; publish bilingual privacy notice and consent records; minimize government IDs, licenses, phone numbers, exact addresses and trip history; set retention/deletion/anonymization schedules; implement data-subject access/correction/objection/deletion request handling; assess DPO, registration, privacy impact assessment, cross-border processing, processor contracts, access logs, and breach response/notification duties. Confirm whether data location, foreign subprocessors, or a transfer assessment impose additional requirements.

Primary references: [Data Privacy Act, RA 10173](https://officialgazette.gov.ph/2012/08/15/republic-act-no-10173/), [NPC implementing rules and regulations](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-2012/), [NPC data subject rights](https://privacy.gov.ph/data-subject-rights/), [NPC advisories and circulars](https://privacy.gov.ph/pips-and-pics/advisories-circulars/).

## Transportation and operator eligibility

Counsel and the operator-verification owner must establish which authority applies to each route, service type, entity, vehicle and driver before making a listing bookable. Validate official transport authority/Certificate of Public Convenience or applicable permit, vehicle registration and inspection, driver license/class, insurance, business registration, local permits, and applicable fare/route restrictions. Track document issuer, scope, number, validity and expiry; block publishing when required proof is absent/expired. Never state that Treep or an operator is authorized solely because a document was uploaded.

Reference for services covered by LTFRB processes: [LTFRB Citizen’s Charter, CPC issuance](https://ltfrb.gov.ph/wp-content/uploads/2024/04/LTFRB_Citizens-Charter_Central_FINAL-July2022.pdf). Confirm the currently effective process and applicability directly with LTFRB/LTO or counsel; this reference is not an eligibility ruling for every van service.

## Consumer, marketplace and contract terms

Counsel must decide Treep’s role under online transaction and consumer rules, including whether and how platform/e-marketplace provisions apply; identify the operator on whose behalf each transaction occurs; define responsibility for service fulfillment, fare, booking fee, support, incident handling, complaint escalation, cancellation, refund and safety; and review advertising, ratings, reviews, price display, promotions, refunds and account deletion. Publish current, versioned passenger terms, operator agreement, privacy policy, fare/fee disclosure, cancellation/refund policy, customer support details and trip-specific service/cancellation restrictions. Do not represent provisional policy as legally approved.

Primary references: [Internet Transactions Act, RA 11967](https://lawphil.net/statutes/repacts/ra2023/ra_11967_2023.html), [Consumer Act, RA 7394](https://lawphil.net/statutes/repacts/ra1992/ra_7394_1992.html). Confirm implementing guidance and current agency registration/recordkeeping obligations with DTI and counsel.

## Payments, tax and corporate readiness

Confirm AeDev’s registered entity, tax registrations, invoicing/receipts, treatment of gross booking-fee collections, provider settlement and retained fees, refunds/chargebacks, withholding/VAT applicability, accounting ledger, and whether Treep is merchant, agent, or other regulated participant. Obtain written gateway underwriting approval for the exact booking-fee-only marketplace model, methods, refund process, settlement and restricted business categories. Confirm BSP/provider status and current contract terms through authoritative sources. Do not hold or route operator funds in an MVP wallet/payout system.

## Launch approvals and evidence

Before accepting production bookings: counsel signs off on entity/marketplace role, transportation verification checklist, privacy/DPIA and retention, terms/refund/complaint handling, payment/tax treatment, document security and breach process; provider confirms account/method eligibility; pilot operators submit valid documentation; support and emergency contacts are staffed; and owner gives explicit launch approval. Record approver, date, policy version and evidence links without copying sensitive identity documents into this checklist.

## Phase 2.2 public legal drafts

`apps/public-web/src/content/legalDocuments.ts` contains separate structured Privacy Policy and Terms of Service Draft 0.1 content. The documents are dated 3 December 2026 as drafts, have no effective date, state that they are not approved or in effect, and are served with `noindex`. The content references Philippine primary sources for RA 10173 and its IRR, NPC data-subject rights and complaints, RA 11967 and DTI's IRR, RA 7394 and RA 8792. The references guide owner/counsel review; they are not a legal opinion or a claim that Treep complies with every requirement. See the official [Data Privacy Act](https://privacy.gov.ph/data-privacy-act/), [NPC data-subject rights](https://privacy.gov.ph/data-subject-rights/), [NPC complaint process](https://privacy.gov.ph/filing-a-complaint/), [Internet Transactions Act](https://lawphil.net/statutes/repacts/ra2023/ra_11967_2023.html), [DTI IRR](https://ecommerce.dti.gov.ph/implementing-rules-and-regulations/), [Consumer Act](https://lawphil.net/statutes/repacts/ra1992/ra_7394_1992.html), and [Electronic Commerce Act](https://lawphil.net/statutes/repacts/ra2000/ra_8792_2000.html).

### Legal review checklist before approval or publication

- [ ] Identify the registered responsible legal entity, controller for each processing activity, principal address, DPO/privacy-request contact, support channel and complaint escalation contact.
- [ ] Confirm Treep, each transportation partner, Firebase/Google and any future payment/communications vendor's controller, joint-controller or processor role and contract obligations.
- [ ] Reconcile the text to a signed-off, versioned inventory of Android, Admin, Public, Functions, Firestore, Storage, Auth, App Check and provider data, logs, access, locations and disclosures.
- [ ] Confirm lawful basis, purpose limitation, notices, consent design, children's/age eligibility and any required parental consent or age gating.
- [ ] Approve identity-document categories per route/operator/driver/vehicle/service type with counsel and relevant authorities; synthetic development checklists are not final regulatory requirements.
- [ ] Confirm cross-border data processing, subprocessors, transfer safeguards, registrations, privacy impact assessment, DPO requirements and breach notification obligations.
- [ ] Set retention, archival, deletion and anonymization periods for accounts, identity documents, audit records, disputes, financial/tax records, logs, backups and deletion requests.
- [ ] Define the request process and timelines for access, correction, objection, erasure/blocking, portability, complaints, account deactivation, Firebase Auth deletion and personal-data deletion.
- [ ] Confirm the Transportation Act/consumer/e-commerce classification and Treep's role, partner role, service fulfillment responsibility and terms for each transaction.
- [ ] Approve the booking-fee amount, display, collection and treatment; no percentage or amount is approved by these drafts.
- [ ] Set cancellation, refund, rescheduling, no-show, failed-payment and complaint handling terms; no deadline, penalty or refund condition is approved by these drafts.
- [ ] Confirm the payment provider, what payment data it receives, what Treep receives/stores, settlement arrangement, receipts, tax, chargebacks and provider disclosure.
- [ ] Approve actual partner verification, insurance, safety, pickup/drop-off, support and incident-reporting standards without implying certification or guaranteed safety.
- [ ] Add approved effective date, document version, approver, owner contact and publication record after legal review.
- [ ] Review English and Filipino versions together and ensure Android consent records reference the approved matching version.
- [ ] Confirm no synthetic Firebase policy/checklist document is overwritten or activated by publication; define the reviewed production policy synchronization procedure.

Approved facts in the drafts are limited to implementation/business rules documented in this repository (for example, a request-only account-deletion workflow and the no-wallet/no-subscription model). Future trip, payment and location-processing descriptions are proposals. Entity/contact details, retention, age eligibility, legal roles and policy dates remain unresolved. Replace this checklist as each decision is approved and record the evidence; do not publish the draft as final text.

## Account deletion and Google Play release gate

The in-app `requestAccountDeletion` callable requires an active authenticated UID, explicit confirmation, and recent authentication (`auth_time` within ten minutes). It is rate limited, idempotently creates `accountDeletionRequests/{uid}` with status `REQUESTED` and server timestamps, and appends an audit event. It does not deactivate or sign out the account, delete the Firebase Authentication user, remove/anonymize profile or verification data, process a completion status, or notify the user of a completed deletion. There is no deletion worker or approved processing deadline. Keep the public route informational; it is not an external request mechanism.

Current Google Play User Data policy requires a readily discoverable in-app option and an external web resource through which a user can initiate account deletion without reinstalling/reopening the app; the external URL must be supplied in Play Console. A request must lead to deletion of associated account data, subject to clearly disclosed legitimate retention (for example, security, fraud-prevention or regulatory needs). Temporary suspension/freezing is not account deletion. See the [Google Play User Data policy](https://support.google.com/googleplay/android-developer/answer/10144311) and [account-deletion requirements](https://support.google.com/googleplay/android-developer/answer/13327111). This implementation is not sufficient to claim Google Play compliance.

Before either Android app is submitted for public distribution, owner and counsel must:

- [ ] Approve the responsible legal entity, monitored external request URL/contact, accessibility and no-app/no-login initiation path; publish the channel and verify it works from an unauthenticated browser.
- [ ] Implement a tracked request workflow with authorized review, statuses, completion and retention outcomes, audit evidence, error recovery, and user-facing acknowledgement/status communications. The current callable only records `REQUESTED`.
- [ ] Decide whether one request removes both Passenger and Partner capabilities for the shared Firebase UID; handle linked Google/phone credentials, active partner applications, suspended users, verification review, legal holds, disputes, and any future transactions.
- [ ] Build and test secure, idempotent deletion or anonymization across Firebase Authentication, `users`, `publicProfiles`, partner/onboarding data, profile-photo and private verification objects, consent/audit records as legally allowed, logs/backups, and relevant Google/Firebase or future service-provider copies.
- [ ] Approve the necessity, lawful basis, access limitation, and retention period for each record retained after deletion; disclose categories, reasons, and how long they may remain. Avoid asserting that a request is complete until downstream cleanup is verified.
- [ ] Align an accessible in-app path in both Passenger and Partner apps with the approved external web request route; confirm the same account and deletion scope are clear.
- [ ] Complete accurate Play Console Data safety / account-deletion declarations and enter the functional deletion resource URL for each applicable app listing. Test the published URL, app name, discoverable request path, and submitted deletion process.
- [ ] Obtain owner and Philippine counsel approval for final deletion copy, privacy policy, legal basis, request handling, disclosures and retention; do not activate the separate synthetic Firestore policy records as public consent text.

The public Account Deletion draft and its Play references are maintained in `apps/public-web/src/content/legalDocuments.ts`; generated complete review copies are in `docs/legal-drafts/`. These documents neither modify nor replace the create-only synthetic development Firestore policy records. The external web request flow, full backend deletion, approved contact, retention schedule, and Google Play declarations remain unimplemented/unverified.
