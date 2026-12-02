export type LegalBlock =
  | { kind: "paragraph"; text: string }
  | { kind: "list"; items: string[] }
  | { kind: "notice"; title: string; text: string };

export type LegalSection = {
  id: string;
  title: string;
  blocks: LegalBlock[];
};

export type LegalReference = {
  label: string;
  href: string;
};

export type LegalDocument = {
  id: string;
  locale: "en";
  path: string;
  title: string;
  shortTitle: string;
  description: string;
  version: string;
  status: "development-draft";
  effectiveDate: null;
  lastUpdated: string;
  sections: LegalSection[];
  references: LegalReference[];
};

const privacyReferences: LegalReference[] = [
  { label: "Republic Act No. 10173, Data Privacy Act of 2012", href: "https://privacy.gov.ph/data-privacy-act/" },
  { label: "Implementing Rules and Regulations of the Data Privacy Act", href: "https://privacy.gov.ph/implementing-rules-regulations-data-privacy-act-%202012/" },
  { label: "National Privacy Commission: Data Subject Rights", href: "https://privacy.gov.ph/data-subject-rights/" },
  { label: "NPC Advisory No. 2021-01: Data Subject Rights", href: "https://privacy.gov.ph/wp-content/uploads/2021/02/NPC-Advisory-2021-01-FINAL.pdf" },
  { label: "NPC: Filing a complaint", href: "https://privacy.gov.ph/filing-a-complaint/" },
];

const termsReferences: LegalReference[] = [
  { label: "Republic Act No. 11967, Internet Transactions Act of 2023", href: "https://lawphil.net/statutes/repacts/ra2023/ra_11967_2023.html" },
  { label: "DTI and partner agencies: Implementing Rules and Regulations of RA 11967", href: "https://ecommerce.dti.gov.ph/implementing-rules-and-regulations/" },
  { label: "Republic Act No. 7394, Consumer Act of the Philippines", href: "https://lawphil.net/statutes/repacts/ra1992/ra_7394_1992.html" },
  { label: "Republic Act No. 8792, Electronic Commerce Act of 2000", href: "https://lawphil.net/statutes/repacts/ra2000/ra_8792_2000.html" },
  { label: "Republic Act No. 10173, Data Privacy Act of 2012", href: "https://privacy.gov.ph/data-privacy-act/" },
];

export const privacyPolicy: LegalDocument = {
  id: "treep-privacy",
  locale: "en",
  path: "/privacy-policy",
  title: "Privacy Policy",
  shortTitle: "Privacy",
  description: "Development draft describing the information Treep's current account and partner-verification features handle, and the data planned for future trip services.",
  version: "Draft 0.1",
  status: "development-draft",
  effectiveDate: null,
  lastUpdated: "3 December 2026",
  references: privacyReferences,
  sections: [
    {
      id: "privacy-introduction",
      title: "1. Introduction and scope",
      blocks: [
        { kind: "paragraph", text: "This development draft explains how Treep expects to handle personal information for its passenger-to-operator van transportation platform. It covers the Treep Android applications, public website, and planned trip services. It is not an approved privacy notice, does not take effect as a user agreement, and must be replaced or approved before public launch." },
        { kind: "paragraph", text: "The Public website currently provides information only. It does not accept trip searches, bookings, account registrations, payments, contact forms, or waitlist submissions. Account and partner-verification features exist in the Android applications and Firebase backend, but live sign-in and verification workflows have not been validated." },
      ],
    },
    {
      id: "privacy-controller",
      title: "2. Who is responsible",
      blocks: [
        { kind: "notice", title: "Owner completion required", text: "The responsible registered legal entity, principal business address, Data Protection Officer or privacy contact, and privacy-request email have not been confirmed. The placeholder operator must not be published as final controller information." },
        { kind: "paragraph", text: "Before launch, Treep's owner must identify the personal information controller for each processing activity and determine whether any transportation partner or service provider acts as a separate controller, joint controller, or personal information processor. This draft does not make that legal determination." },
      ],
    },
    {
      id: "privacy-passengers",
      title: "3. Passenger information",
      blocks: [
        { kind: "paragraph", text: "The account implementation can hold a display name, email address and verification state, phone number and verification state, profile photo path, preferred language, notification preferences, account status, accepted policy versions, and account timestamps. The current Public website collects none of those fields." },
        { kind: "paragraph", text: "If trip discovery and booking are released, Treep is expected to process the origin and destination a passenger selects, travel date, party size, pickup instructions, booking and payment references, trip status, and support information needed for the particular reservation. Those trip services are not available in the current Public website and are not represented here as live." },
      ],
    },
    {
      id: "privacy-partners",
      title: "4. Driver and operator information",
      blocks: [
        { kind: "paragraph", text: "Partner onboarding can request a person's legal name, verified phone number, email address where supplied, and address fields such as street, barangay, city or municipality, province, and postal code. A fleet-operator application may also contain an operator or business name, contact details, operating address, and registration details." },
        { kind: "paragraph", text: "Assigned drivers must join through an authorized invitation workflow; users cannot add themselves to a fleet. Vehicle, driver scheduling, fleet-management, route-publishing, and trip-management features are planned for later work and are not available through this website." },
      ],
    },
    {
      id: "privacy-authentication",
      title: "5. Account and authentication information",
      blocks: [
        { kind: "paragraph", text: "The Android apps use Firebase Authentication with Google sign-in and Firebase phone verification. Authentication records can include a Firebase user identifier, provider identifiers, email and verified state, and phone number and verified state. Treep uses one Firebase user identifier for a person's passenger and partner capabilities; choosing the Partner app does not grant partner privileges." },
        { kind: "paragraph", text: "Google and Firebase process authentication requests under their own service terms and privacy notices. Treep does not receive a Google account password. The Public website does not currently offer sign-in." },
      ],
    },
    {
      id: "privacy-verification",
      title: "6. Identity and verification documents",
      blocks: [
        { kind: "paragraph", text: "A partner applicant may submit document images or PDFs for manual verification. Development configuration supports categories such as driver's license, authority-to-operate material, vehicle registration, insurance, and business registration. The current checklist is synthetic test configuration, not an authoritative statement of Philippine transportation requirements." },
        { kind: "paragraph", text: "Verification metadata can include document category, storage path, file size, detected media type, file digest, revision, status, and review events. Uploaded identity or licensing information may qualify for heightened protection under applicable privacy law. Access is intended to be limited to the applicant and authorized reviewers. The implementation checks format, size, and file signatures; malware scanning is not implemented." },
      ],
    },
    {
      id: "privacy-location",
      title: "7. Location and trip information",
      blocks: [
        { kind: "paragraph", text: "The current Public website does not request device location or use a map. Partner onboarding may collect a business or applicant address. Planned passenger services may process a location a passenger enters or chooses for a specific trip, plus pickup and drop-off instructions." },
        { kind: "paragraph", text: "Continuous background GPS tracking is not implemented and is not part of the stated MVP. Treep should request device location only if a future feature requires it and the passenger chooses that feature; manual location entry should remain available." },
      ],
    },
    {
      id: "privacy-technical",
      title: "8. Device and technical information",
      blocks: [
        { kind: "paragraph", text: "Firebase Authentication, Hosting, Cloud Functions, Firestore, and Cloud Storage may process technical information needed to deliver and protect those services, such as request metadata, authentication events, security events, and operational logs. The exact data fields, logging access, retention, and provider roles need an owner-approved inventory before launch." },
        { kind: "paragraph", text: "The Public website does not currently include analytics, advertising pixels, session recording, or a marketing form. No claim is made here about every diagnostic record processed by a user's device, browser, network provider, or Google service." },
      ],
    },
    {
      id: "privacy-cookies",
      title: "9. Cookies and similar technologies",
      blocks: [
        { kind: "paragraph", text: "The current informational Public website does not intentionally set analytics or advertising cookies and does not load analytics or marketing trackers. Hosting and security infrastructure may use strictly necessary technical mechanisms; their exact behavior must be checked for each release. If a future feature introduces non-essential cookies or similar storage, the notice and any required choices must be updated before use." },
      ],
    },
    {
      id: "privacy-purposes",
      title: "10. Purposes of processing",
      blocks: [
        { kind: "list", items: [
          "Create and secure an account, verify contact methods, and maintain a user profile.",
          "Receive and review partner onboarding information and documents, record verification decisions, and prevent unauthorized access.",
          "If and when released, find and book a trip, coordinate pickup, communicate booking status, take the disclosed online booking fee, and provide customer support.",
          "Record consent and policy versions, respond to privacy requests, investigate security events, and meet legal obligations.",
        ] },
        { kind: "paragraph", text: "Trip discovery, reservations, payments, trip updates, and customer-support workflows described above are planned and are not currently available on the Public website." },
      ],
    },
    {
      id: "privacy-lawful-basis",
      title: "11. Lawful basis",
      blocks: [
        { kind: "paragraph", text: "The Data Privacy Act and its implementing rules require a lawful basis and transparent, legitimate, proportionate processing. The appropriate basis must be assessed separately for each data category and purpose. Possible bases for review include consent, steps requested before a contract or performance of a contract, compliance with a legal obligation, and a properly assessed legitimate interest where permitted." },
        { kind: "paragraph", text: "Where sensitive personal information is involved, a basis permitted for that category must be identified. Treep has not completed a category-by-category lawful-basis assessment. This draft does not treat consent as the only basis or claim that consent alone resolves every processing activity." },
      ],
    },
    {
      id: "privacy-sharing",
      title: "12. Sharing with transportation partners",
      blocks: [
        { kind: "paragraph", text: "If bookings are introduced, the assigned transportation partner may need limited passenger and trip details to provide the booked service, such as a passenger name, contact method, party size, pickup instructions, and reservation status. Which party receives which fields, when they receive them, and their controller or processor roles must be defined before launch." },
        { kind: "paragraph", text: "Partner verification documents are for authorized verification review. A person does not gain access to applicant documents simply by being a transportation partner. Treep does not currently facilitate public trip bookings through this website." },
      ],
    },
    {
      id: "privacy-service-providers",
      title: "13. Service providers",
      blocks: [
        { kind: "paragraph", text: "The current architecture uses Google Firebase services for authentication, hosting, database, server functions, and private file storage. Google identity services support sign-in. Future payment processing is intended to use an approved hosted-checkout provider, but no payment provider integration or live merchant approval is in place." },
        { kind: "paragraph", text: "Before launch, Treep must publish the relevant provider identities, purposes, contractual roles, subprocessors, and any required disclosures. Service providers may process information under their own service terms and applicable agreements." },
      ],
    },
    {
      id: "privacy-payments",
      title: "14. Payment information",
      blocks: [
        { kind: "paragraph", text: "Treep does not currently accept payments or store payment-card details. The approved business model intends for an online booking fee to be paid through a future hosted checkout, with the remaining fare paid directly to the transportation partner under the applicable booking arrangement. Provider selection, merchant eligibility, payment methods, and disclosures remain unresolved. Do not send payment information to Treep through this website." },
      ],
    },
    {
      id: "privacy-international",
      title: "15. International processing",
      blocks: [
        { kind: "paragraph", text: "The live-development Firestore database is located in Singapore. This fact does not establish where every Firebase or Google service stores or accesses information. Before production, the owner must identify service locations, subprocessors, international access or transfer arrangements, safeguards, and the disclosures or assessments that apply." },
      ],
    },
    {
      id: "privacy-security",
      title: "16. Data security",
      blocks: [
        { kind: "paragraph", text: "The application is designed to use authenticated access, restricted Firestore and Storage rules, server-side authorization for sensitive operations, and private verification-document paths. Security controls are still undergoing live validation. The current Functions runtime uses a project-wide Editor role and requires a least-privilege migration before production. No security certification or guarantee is claimed." },
        { kind: "paragraph", text: "Verification documents are checked for supported format, size, and signature. Malware scanning is not implemented. Applicants should submit only documents requested for the relevant application and should not send identity documents through this public website." },
      ],
    },
    {
      id: "privacy-retention",
      title: "17. Data retention",
      blocks: [
        { kind: "paragraph", text: "Treep has not approved retention periods for accounts, identity documents, verification events, consent evidence, support records, trip data, or financial records. A category-specific schedule, deletion process, and legally required retention exceptions must be approved before launch. Records will not be described as automatically erased while that process is not implemented." },
      ],
    },
    {
      id: "privacy-rights",
      title: "18. Your privacy rights",
      blocks: [
        { kind: "paragraph", text: "Depending on the circumstances and applicable law, a data subject may have rights to be informed, access, object, correct inaccurate information, request erasure or blocking, seek damages, file a complaint, and data portability. Rights may have statutory conditions or exceptions. Treep must verify the requester reasonably and respond through a clear process before this draft can be published as a notice." },
        { kind: "paragraph", text: "The National Privacy Commission publishes information about [data subject rights](https://privacy.gov.ph/data-subject-rights/) and [filing a complaint](https://privacy.gov.ph/filing-a-complaint/)." },
      ],
    },
    {
      id: "privacy-deletion",
      title: "19. Account deletion and privacy requests",
      blocks: [
        { kind: "paragraph", text: "The Android apps can submit an account-deletion request. The current backend records the request; it does not automatically delete the Firebase Authentication account or erase, anonymize, or remove legally retained records. Account deactivation, authentication-account deletion, personal-data erasure, and retention of verification, audit, or financial records are separate decisions." },
        { kind: "notice", title: "Contact channel not published", text: "A Treep privacy request email or postal address has not been approved. Add a monitored channel, identity-verification steps, response process, and escalation owner before publishing this policy as final." },
      ],
    },
    {
      id: "privacy-children",
      title: "20. Children's privacy",
      blocks: [
        { kind: "paragraph", text: "Treep has not set an approved minimum user age or a process for users under 18. The service must not publish an age threshold or a guardian-consent process until the owner and counsel decide eligibility, verification, and how any data relating to children will be handled." },
      ],
    },
    {
      id: "privacy-changes",
      title: "21. Changes to this policy",
      blocks: [
        { kind: "paragraph", text: "This page is a development draft, version Draft 0.1, and has no effective date. Any approved version must identify its version and effective date, explain material changes, and be synchronized with the policy version shown in both Android apps and the backend consent records. This draft is not synchronized with or activated as the synthetic Firebase policy setting." },
      ],
    },
    {
      id: "privacy-contact",
      title: "22. Privacy contact",
      blocks: [
        { kind: "notice", title: "Owner completion required", text: "Insert the confirmed controller name, privacy contact or Data Protection Officer designation, business address, and monitored email before approval. No Treep privacy contact channel is currently published." },
      ],
    },
    {
      id: "privacy-complaints",
      title: "23. Complaints and regulatory contact",
      blocks: [
        { kind: "paragraph", text: "A person may contact the National Privacy Commission using the Commission's current complaint process. The Commission's [official complaint information](https://privacy.gov.ph/filing-a-complaint/) is provided for reference. This does not replace the need for Treep to publish a responsible contact and usable internal request process." },
      ],
    },
  ],
};

export const termsOfService: LegalDocument = {
  id: "treep-terms",
  locale: "en",
  path: "/terms-of-service",
  title: "Terms of Service",
  shortTitle: "Terms",
  description: "Development draft for Treep's planned passenger-to-operator van booking platform. It does not create a booking or take effect as a user agreement.",
  version: "Draft 0.1",
  status: "development-draft",
  effectiveDate: null,
  lastUpdated: "3 December 2026",
  references: termsReferences,
  sections: [
    {
      id: "terms-introduction",
      title: "1. Introduction and acceptance",
      blocks: [
        { kind: "paragraph", text: "This document is a development draft for the planned Treep transportation platform. It is not an approved or effective contract, and visiting this website does not accept these terms. Treep is not accepting trip bookings or payments through this website." },
        { kind: "paragraph", text: "Before launch, Treep must identify the contracting legal entity, confirm its role in each transaction, publish an effective version and ensure users can review the applicable terms before any booking." },
      ],
    },
    {
      id: "terms-definitions",
      title: "2. Definitions",
      blocks: [
        { kind: "list", items: [
          "“Treep” means the platform name and the legal operator that the owner must identify before these terms are approved.",
          "“Passenger” means a person who uses a future Treep service to find or request transportation.",
          "“Transportation Partner” means an independent driver or fleet operator that offers transportation services through a future Treep feature.",
          "“Assigned Driver” means a driver associated with an operator through an authorized invitation and membership workflow.",
          "“Trip Listing” means a transportation service description that a partner may publish if and when trip operations are released.",
        ] },
      ],
    },
    {
      id: "terms-eligibility",
      title: "3. Eligibility",
      blocks: [
        { kind: "paragraph", text: "The minimum age, guardian rules, geographic availability, and any additional eligibility criteria have not been decided. The owner and counsel must set these requirements before account registration or booking is opened to the public." },
      ],
    },
    {
      id: "terms-accounts",
      title: "4. User accounts",
      blocks: [
        { kind: "paragraph", text: "The implemented Android account foundation uses Firebase Authentication and one Treep user identity for passenger and partner capabilities. A user may not impersonate another person or provide materially inaccurate information. Partner access requires an application and appropriate authorization; signing into Treep Partner or selecting an account type does not itself grant partner or fleet membership." },
        { kind: "paragraph", text: "Users should protect access to their authentication methods and notify Treep through an approved support channel if they believe an account is compromised. Treep has not yet published that support channel." },
      ],
    },
    {
      id: "terms-passenger",
      title: "5. Passenger responsibilities",
      blocks: [
        { kind: "paragraph", text: "When booking becomes available, passengers will need to provide accurate passenger-count and contact details, review the trip's stated service area and pickup instructions, arrive at the agreed pickup point, and follow reasonable instructions related to the booked trip. These are proposed responsibilities for owner and counsel review, not current booking conditions." },
      ],
    },
    {
      id: "terms-partner",
      title: "6. Transportation Partner responsibilities",
      blocks: [
        { kind: "paragraph", text: "A partner applying to use future operational features is expected to provide accurate personal and operator information, submit the documents applicable to the partner's service, maintain required authorizations, and keep trip information current. The exact documentary, insurance, licensing, vehicle, and service obligations depend on the partner type and applicable law and remain for owner and counsel approval." },
        { kind: "paragraph", text: "Partners must not publish a trip unless they are authorized to provide it, have the required driver and vehicle available, and can meet the disclosed pickup and drop-off arrangements. Trip and vehicle management are not currently available." },
      ],
    },
    {
      id: "terms-platform-role",
      title: "7. Treep's role",
      blocks: [
        { kind: "paragraph", text: "Treep is being developed as a platform to help passengers discover transportation offered by independent van drivers and fleet operators. Treep does not own or operate the transportation vehicles in the approved product plan. The legal classification of Treep and the duties of each party under transportation, consumer, and internet-transaction laws have not been determined by counsel. This draft does not resolve those questions or disclaim any responsibility imposed by law." },
      ],
    },
    {
      id: "terms-verification",
      title: "8. Partner verification",
      blocks: [
        { kind: "paragraph", text: "The partner onboarding and verification workflow is implemented in the application and backend, but its live operation has not been validated. Development checklist categories are synthetic test configuration. An approval decision, if later issued, would describe only the scope and status recorded by Treep; it would not guarantee a partner's conduct, safety, service quality, punctuality, or regulatory authority." },
      ],
    },
    {
      id: "terms-listings",
      title: "9. Trip listings and availability",
      blocks: [
        { kind: "paragraph", text: "Trip publishing, route management, schedule management, fares, vehicle management, and availability are planned for later implementation. No live trip listing, route, schedule, fare, seat count, or passenger count is offered on this website. Any future listing will depend on the partner's declared service, available seats, and supported coverage." },
      ],
    },
    {
      id: "terms-pickup",
      title: "10. Pickup and drop-off arrangements",
      blocks: [
        { kind: "paragraph", text: "Door-to-door service is an intended product experience, not a promise that every address or route is supported. If trips are introduced, pickup and drop-off availability will depend on the particular partner's service area, route, arrangements, and any trip-specific instructions shown before booking." },
      ],
    },
    {
      id: "terms-booking",
      title: "11. Booking process",
      blocks: [
        { kind: "paragraph", text: "No booking can currently be made on the Public website or through the placeholder Passenger app experience. A future booking flow is planned to show the trip, passenger count, full fare, online booking fee, amount payable directly to the partner, and applicable trip conditions before confirmation. A browser button or page visit does not reserve a seat." },
      ],
    },
    {
      id: "terms-fees",
      title: "12. Fares and booking fees",
      blocks: [
        { kind: "paragraph", text: "The approved business model has no monthly subscription, driver wallet, mandatory wallet top-up, registration fee, or listing fee. Treep's intended revenue is an applicable fee on online bookings. No fee percentage or fixed amount is published in this draft." },
        { kind: "paragraph", text: "For an online booking, the applicable booking fee is intended to be disclosed before confirmation; the remaining fare is paid directly to the transportation partner under the applicable arrangement. Manual bookings are not subject to Treep's online booking commission. Exact fee presentation and commercial terms require owner, provider, and legal review." },
      ],
    },
    {
      id: "terms-payment",
      title: "13. Payment arrangements",
      blocks: [
        { kind: "paragraph", text: "Treep does not currently process payments. A future online booking-fee payment may use an approved hosted-checkout provider. No provider has been approved for live transactions, and this draft does not identify payment methods, settlement timing, receipt details, or charge handling. The remaining fare is intended to be paid directly to the transportation partner, not through a Treep wallet." },
      ],
    },
    {
      id: "terms-cancellations",
      title: "14. Cancellations and refunds",
      blocks: [
        { kind: "paragraph", text: "No cancellation deadline, cancellation fee, refund amount, refund timing, or exception schedule is approved. A future booking must show its trip-specific cancellation and refund conditions before the passenger confirms. Treep will not use this draft to promise or deny a refund, and mandatory consumer rights remain subject to applicable law." },
      ],
    },
    {
      id: "terms-no-show",
      title: "15. No-show situations",
      blocks: [
        { kind: "paragraph", text: "Treep has not approved a no-show definition, waiting period, passenger charge, partner remedy, or refund result. Any such conditions must be disclosed for the particular trip and reviewed by the owner and counsel before bookings begin." },
      ],
    },
    {
      id: "terms-prohibited",
      title: "16. Prohibited conduct",
      blocks: [
        { kind: "list", items: [
          "Impersonating another person or submitting forged, altered, or misleading information or documents.",
          "Attempting to bypass account, invitation, verification, privacy, or security controls.",
          "Using the platform to threaten, harass, discriminate against, exploit, or unlawfully harm another person.",
          "Offering transportation without authority required for the particular service or misrepresenting a trip's scope.",
          "Interfering with the platform or using it for unlawful purposes.",
        ] },
      ],
    },
    {
      id: "terms-safety",
      title: "17. Safety and trip concerns",
      blocks: [
        { kind: "paragraph", text: "Treep intends to support partner onboarding, document review, clear trip information, and a future passenger-support process. These controls are still under development and do not guarantee safe travel or a particular outcome. Emergency contacts and incident procedures have not been approved or published. In an immediate emergency, use the appropriate local emergency service." },
      ],
    },
    {
      id: "terms-content",
      title: "18. Reviews and user content",
      blocks: [
        { kind: "paragraph", text: "Public reviews and user-generated trip content are not currently implemented. If introduced, rules for accuracy, moderation, removal, intellectual property, and response rights must be published before users can submit that content." },
      ],
    },
    {
      id: "terms-restrictions",
      title: "19. Account restrictions and suspension",
      blocks: [
        { kind: "paragraph", text: "The application supports account-status checks and server-controlled partner verification states. Reasons, notice, review, appeal, and restoration procedures for suspensions have not been approved for these public terms. Any restriction process must comply with applicable consumer, privacy, and due-process requirements." },
      ],
    },
    {
      id: "terms-ip",
      title: "20. Intellectual property",
      blocks: [
        { kind: "paragraph", text: "The Treep name, supplied logo, software, and website presentation may be protected by intellectual-property rights. The owner must confirm the rights holder and permitted third-party assets before publication. Users receive no ownership of Treep materials by viewing this website." },
      ],
    },
    {
      id: "terms-privacy",
      title: "21. Privacy",
      blocks: [
        { kind: "paragraph", text: "The companion [Privacy Policy draft](/privacy-policy) describes current account and verification data handling, future trip data, provider roles, user rights, and unresolved retention and contact details. It is also a development draft and is not active consent or final notice." },
      ],
    },
    {
      id: "terms-availability",
      title: "22. Service availability and changes",
      blocks: [
        { kind: "paragraph", text: "The Public website is an informational pre-launch experience. Future app and platform availability may change during development or maintenance. No launch date, trip availability, service area, or uptime commitment is offered. Applicable legal obligations are not reduced by this statement." },
      ],
    },
    {
      id: "terms-liability",
      title: "23. Responsibility and consumer rights",
      blocks: [
        { kind: "paragraph", text: "The allocation of responsibilities among Treep, a transportation partner, and a passenger has not been finalized. This draft does not waive mandatory consumer protections, exclude responsibility that cannot legally be excluded, or decide whether a party is a carrier, merchant, e-marketplace, or digital platform for a particular transaction." },
      ],
    },
    {
      id: "terms-disputes",
      title: "24. Dispute resolution",
      blocks: [
        { kind: "paragraph", text: "A complaint channel, escalation sequence, response periods, mediation or other process, and allocation of responsibility for transport incidents have not been approved. Users must retain any rights to contact the appropriate Philippine regulator or pursue remedies provided by law." },
      ],
    },
    {
      id: "terms-governing-law",
      title: "25. Governing law",
      blocks: [
        { kind: "paragraph", text: "Philippine law is the proposed governing-law reference because Treep is designed for the Philippine market. The responsible legal entity, venue, dispute procedure, and mandatory consumer protections must be reviewed by Philippine counsel before this clause is approved." },
      ],
    },
    {
      id: "terms-changes",
      title: "26. Changes to these terms",
      blocks: [
        { kind: "paragraph", text: "This page is development draft version Draft 0.1, last updated 3 December 2026, and has no effective date. An approved release must carry a unique version, approved status and effective date, be presented before applicable use, and be synchronized with Android consent records and backend policy versions. This website draft has not been placed into the live synthetic consent configuration." },
      ],
    },
    {
      id: "terms-contact",
      title: "27. Contact information",
      blocks: [
        { kind: "notice", title: "Owner completion required", text: "Insert the confirmed registered legal name, business address, and monitored support contact before approval. No Treep public support channel is currently published." },
      ],
    },
  ],
};

export const legalDocuments = [privacyPolicy, termsOfService] as const;

export function getLegalDocument(pathname: string): LegalDocument | undefined {
  const normalizedPath = pathname.replace(/\/+$/, "") || "/";
  return legalDocuments.find((document) => document.path === normalizedPath);
}
