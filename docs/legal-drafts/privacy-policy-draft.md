# Privacy Policy

Development draft describing the information Treep's current account and partner-verification features handle, and the data planned for future trip services.

**Status:** DEVELOPMENT DRAFT — NOT APPROVED
**Version:** Draft 0.1
**Last updated:** 3 December 2026
**Effective date:** None assigned
**Public route:** /privacy-policy

> This generated review copy is rendered from apps/public-web/src/content/legalDocuments.ts. It is a development draft only. Do not publish it as approved legal text or activate it as a consent document.

## 1. Introduction and scope
<!-- section-id: privacy-introduction -->
This development draft explains how Treep expects to handle personal information for its passenger-to-operator van transportation platform. It covers the Treep Android applications, public website, and planned trip services. It is not an approved privacy notice, does not take effect as a user agreement, and must be replaced or approved before public launch.

The Public website currently provides information only. It does not accept trip searches, bookings, account registrations, payments, contact forms, or waitlist submissions. Account and partner-verification features exist in the Android applications and Firebase backend, but live sign-in and verification workflows have not been validated.


## 2. Who is responsible
<!-- section-id: privacy-controller -->
> **Owner completion required**
>
> The responsible registered legal entity, principal business address, Data Protection Officer or privacy contact, and privacy-request email have not been confirmed. The placeholder operator must not be published as final controller information.

Before launch, Treep's owner must identify the personal information controller for each processing activity and determine whether any transportation partner or service provider acts as a separate controller, joint controller, or personal information processor. This draft does not make that legal determination.


## 3. Passenger information
<!-- section-id: privacy-passengers -->
The account implementation can hold a display name, email address and verification state, phone number and verification state, profile photo path, preferred language, notification preferences, account status, accepted policy versions, and account timestamps. The current Public website collects none of those fields.

If trip discovery and booking are released, Treep is expected to process the origin and destination a passenger selects, travel date, party size, pickup instructions, booking and payment references, trip status, and support information needed for the particular reservation. Those trip services are not available in the current Public website and are not represented here as live.


## 4. Driver and operator information
<!-- section-id: privacy-partners -->
Partner onboarding can request a person's legal name, verified phone number, email address where supplied, and address fields such as street, barangay, city or municipality, province, and postal code. A fleet-operator application may also contain an operator or business name, contact details, operating address, and registration details.

Assigned drivers must join through an authorized invitation workflow; users cannot add themselves to a fleet. Vehicle, driver scheduling, fleet-management, route-publishing, and trip-management features are planned for later work and are not available through this website.


## 5. Account and authentication information
<!-- section-id: privacy-authentication -->
The Android apps use Firebase Authentication with Google sign-in and Firebase phone verification. Authentication records can include a Firebase user identifier, provider identifiers, email and verified state, and phone number and verified state. Treep uses one Firebase user identifier for a person's passenger and partner capabilities; choosing the Partner app does not grant partner privileges.

Google and Firebase process authentication requests under their own service terms and privacy notices. Treep does not receive a Google account password. The Public website does not currently offer sign-in.


## 6. Identity and verification documents
<!-- section-id: privacy-verification -->
A partner applicant may submit document images or PDFs for manual verification. Development configuration supports categories such as driver's license, authority-to-operate material, vehicle registration, insurance, and business registration. The current checklist is synthetic test configuration, not an authoritative statement of Philippine transportation requirements.

Verification metadata can include document category, storage path, file size, detected media type, file digest, revision, status, and review events. Uploaded identity or licensing information may qualify for heightened protection under applicable privacy law. Access is intended to be limited to the applicant and authorized reviewers. The implementation checks format, size, and file signatures; malware scanning is not implemented.


## 7. Location and trip information
<!-- section-id: privacy-location -->
The current Public website does not request device location or use a map. Partner onboarding may collect a business or applicant address. Planned passenger services may process a location a passenger enters or chooses for a specific trip, plus pickup and drop-off instructions.

Continuous background GPS tracking is not implemented and is not part of the stated MVP. Treep should request device location only if a future feature requires it and the passenger chooses that feature; manual location entry should remain available.


## 8. Device and technical information
<!-- section-id: privacy-technical -->
Firebase Authentication, Hosting, Cloud Functions, Firestore, and Cloud Storage may process technical information needed to deliver and protect those services, such as request metadata, authentication events, security events, and operational logs. The exact data fields, logging access, retention, and provider roles need an owner-approved inventory before launch.

The Public website does not currently include analytics, advertising pixels, session recording, or a marketing form. No claim is made here about every diagnostic record processed by a user's device, browser, network provider, or Google service.


## 9. Cookies and similar technologies
<!-- section-id: privacy-cookies -->
The current informational Public website does not intentionally set analytics or advertising cookies and does not load analytics or marketing trackers. Hosting and security infrastructure may use strictly necessary technical mechanisms; their exact behavior must be checked for each release. If a future feature introduces non-essential cookies or similar storage, the notice and any required choices must be updated before use.


## 10. Purposes of processing
<!-- section-id: privacy-purposes -->
- Create and secure an account, verify contact methods, and maintain a user profile.
- Receive and review partner onboarding information and documents, record verification decisions, and prevent unauthorized access.
- If and when released, find and book a trip, coordinate pickup, communicate booking status, take the disclosed online booking fee, and provide customer support.
- Record consent and policy versions, respond to privacy requests, investigate security events, and meet legal obligations.

Trip discovery, reservations, payments, trip updates, and customer-support workflows described above are planned and are not currently available on the Public website.


## 11. Lawful basis
<!-- section-id: privacy-lawful-basis -->
The Data Privacy Act and its implementing rules require a lawful basis and transparent, legitimate, proportionate processing. The appropriate basis must be assessed separately for each data category and purpose. Possible bases for review include consent, steps requested before a contract or performance of a contract, compliance with a legal obligation, and a properly assessed legitimate interest where permitted.

Where sensitive personal information is involved, a basis permitted for that category must be identified. Treep has not completed a category-by-category lawful-basis assessment. This draft does not treat consent as the only basis or claim that consent alone resolves every processing activity.


## 12. Sharing with transportation partners
<!-- section-id: privacy-sharing -->
If bookings are introduced, the assigned transportation partner may need limited passenger and trip details to provide the booked service, such as a passenger name, contact method, party size, pickup instructions, and reservation status. Which party receives which fields, when they receive them, and their controller or processor roles must be defined before launch.

Partner verification documents are for authorized verification review. A person does not gain access to applicant documents simply by being a transportation partner. Treep does not currently facilitate public trip bookings through this website.


## 13. Service providers
<!-- section-id: privacy-service-providers -->
The current architecture uses Google Firebase services for authentication, hosting, database, server functions, and private file storage. Google identity services support sign-in. Future payment processing is intended to use an approved hosted-checkout provider, but no payment provider integration or live merchant approval is in place.

Before launch, Treep must publish the relevant provider identities, purposes, contractual roles, subprocessors, and any required disclosures. Service providers may process information under their own service terms and applicable agreements.


## 14. Payment information
<!-- section-id: privacy-payments -->
Treep does not currently accept payments or store payment-card details. The approved business model intends for an online booking fee to be paid through a future hosted checkout, with the remaining fare paid directly to the transportation partner under the applicable booking arrangement. Provider selection, merchant eligibility, payment methods, and disclosures remain unresolved. Do not send payment information to Treep through this website.


## 15. International processing
<!-- section-id: privacy-international -->
The live-development Firestore database is located in Singapore. This fact does not establish where every Firebase or Google service stores or accesses information. Before production, the owner must identify service locations, subprocessors, international access or transfer arrangements, safeguards, and the disclosures or assessments that apply.


## 16. Data security
<!-- section-id: privacy-security -->
The application is designed to use authenticated access, restricted Firestore and Storage rules, server-side authorization for sensitive operations, and private verification-document paths. Security controls are still undergoing live validation. The current Functions runtime uses a project-wide Editor role and requires a least-privilege migration before production. No security certification or guarantee is claimed.

Verification documents are checked for supported format, size, and signature. Malware scanning is not implemented. Applicants should submit only documents requested for the relevant application and should not send identity documents through this public website.


## 17. Data retention
<!-- section-id: privacy-retention -->
Treep has not approved retention periods for accounts, identity documents, verification events, consent evidence, support records, trip data, or financial records. A category-specific schedule, deletion process, and legally required retention exceptions must be approved before launch. Records will not be described as automatically erased while that process is not implemented.


## 18. Your privacy rights
<!-- section-id: privacy-rights -->
Depending on the circumstances and applicable law, a data subject may have rights to be informed, access, object, correct inaccurate information, request erasure or blocking, seek damages, file a complaint, and data portability. Rights may have statutory conditions or exceptions. Treep must verify the requester reasonably and respond through a clear process before this draft can be published as a notice.

The National Privacy Commission publishes information about [data subject rights](https://privacy.gov.ph/data-subject-rights/) and [filing a complaint](https://privacy.gov.ph/filing-a-complaint/).


## 19. Account deletion and privacy requests
<!-- section-id: privacy-deletion -->
The Treep Passenger and Treep Partner Android apps can submit an account-deletion request from Account settings. The current backend records the request; it does not automatically delete the Firebase Authentication account or erase, anonymize, or remove legally retained records. Account deactivation, authentication-account deletion, personal-data erasure, and retention of verification, audit, or financial records are separate decisions. Read the [Account Deletion draft](/account-deletion) for the current request flow and its limits.

> **Contact channel not published**
>
> A Treep privacy request email or postal address has not been approved. Add a monitored channel, identity-verification steps, response process, and escalation owner before publishing this policy as final.


## 20. Children's privacy
<!-- section-id: privacy-children -->
Treep has not set an approved minimum user age or a process for users under 18. The service must not publish an age threshold or a guardian-consent process until the owner and counsel decide eligibility, verification, and how any data relating to children will be handled.


## 21. Changes to this policy
<!-- section-id: privacy-changes -->
This page is a development draft, version Draft 0.1, and has no effective date. Any approved version must identify its version and effective date, explain material changes, and be synchronized with the policy version shown in both Android apps and the backend consent records. This draft is not synchronized with or activated as the synthetic Firebase policy setting.


## 22. Privacy contact
<!-- section-id: privacy-contact -->
> **Owner completion required**
>
> Insert the confirmed controller name, privacy contact or Data Protection Officer designation, business address, and monitored email before approval. No Treep privacy contact channel is currently published.


## 23. Complaints and regulatory contact
<!-- section-id: privacy-complaints -->
A person may contact the National Privacy Commission using the Commission's current complaint process. The Commission's [official complaint information](https://privacy.gov.ph/filing-a-complaint/) is provided for reference. This does not replace the need for Treep to publish a responsible contact and usable internal request process.


## Reference materials

These sources are provided for review and do not establish that Treep complies with every applicable requirement.

- [Republic Act No. 10173, Data Privacy Act of 2012](https://privacy.gov.ph/data-privacy-act/)
- [Implementing Rules and Regulations of the Data Privacy Act](https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-%202012/)
- [National Privacy Commission: Data Subject Rights](https://privacy.gov.ph/data-subject-rights/)
- [NPC Advisory No. 2021-01: Data Subject Rights](https://privacy.gov.ph/wp-content/uploads/2021/02/NPC-Advisory-2021-01-FINAL.pdf)
- [NPC: Filing a complaint](https://privacy.gov.ph/filing-a-complaint/)
