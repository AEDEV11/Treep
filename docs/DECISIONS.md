# Decision log

| ID | Decision | Status | Rationale / constraint |
|---|---|---|---|
| D-001 | Native Kotlin/Compose Passenger and Partner apps; React/TypeScript/Vite Admin and Public applications | Confirmed | Keep the approved stack and separate mobile applications. |
| D-002 | Firebase/Google Cloud backend; Firestore is authoritative | Confirmed | No external database or independently hosted backend. |
| D-003 | Whole-trip seat inventory for MVP | Confirmed | No seat reuse across intermediate route segments. |
| D-004 | Separate public projections from private account, verification, operational and financial data | Confirmed architecture | Public data must not expose PII or grant mutation authority. |
| D-005 | Trip inventory is server-authoritative and transactionally maintained | Confirmed architecture | Protect capacity and avoid client-side state authority. |
| D-006 | Commission starts at 500 bps; centavo integer math and booking snapshot | Confirmed rate; rounding proposed | Rate remains configurable; no retroactive booking changes. |
| D-007 | Online collection is limited to the Treep booking fee; remaining fare is paid directly to operator/driver | Confirmed business model | No surcharge, wallet, split/payout, or manual-booking commission. |
| D-008 | PayMongo v2 Hosted Checkout provisional; Xendit contingency | Proposed, provider approval pending | Confirm merchant model and current provider eligibility before live use. |
| D-009 | Payment hold release waits for provider terminal state/reconciliation | Proposed operational rule | Do not release inventory while payment outcome is unresolved. |
| D-010 | Singapore regional Firestore; no strict Philippines-only residency rule was selected | Confirmed for live development | Reused the owner-provisioned `treep-c0e36` Singapore database. Staging and production regions remain undecided. |
| D-011 | English and Filipino localization | Confirmed owner preference | Legal and user-facing translations require review. |
| D-012 | Cancellation schedule remains provisional | Confirmed provisional status | Counsel/owner approval required before production. |
| D-013 | Proposed Firebase project IDs: treep-dev, treep-staging, treep-prod | Proposed | IDs must be checked and approved; no projects were created. |
| D-014 | Use the supplied Treep logo unchanged | Confirmed | Original `assets/branding/treep_logo.png` remains unmodified. |
| D-015 | Cost total is not a forecast until pilot inputs exist | Confirmed evidence rule | Costs depend on traffic, Maps and retention assumptions. |
| D-016 | Local clients use `demo-treep` and Firebase emulators | Implemented | Emulator routing is dev-only; no silent prod/staging fallback. |
| D-017 | Initial Firestore and Storage rules denied access; Phase 2 adds narrow authorization rules | Implemented | Every client write to protected identity/verification state remains callable-only. |
| D-018 | Pin Gradle, Android, Kotlin, Node and npm versions/lockfiles | Implemented | Reproducible development and CI. |
| D-019 | No Firebase project/resource creation or deployment without explicit owner approval | Applied | Owner approved a limited live-development scope for existing project `treep-c0e36`; no staging/production provisioning, unreviewed Rules deployment, or unapproved privileged grant. |
| D-020 | One Firebase UID is canonical; passenger and partner are capabilities, not separate accounts | Implemented | Signing into Partner does not grant partner or fleet authorization. |
| D-021 | Platform roles use versioned Firebase custom claims plus current profile checks; operator scopes use server-managed Firestore membership | Implemented | Avoid stale-claim authorization and claims containing every fleet membership. |
| D-022 | Profile/consent/verification/admin mutations are callable-backed; client rules deny direct writes | Implemented | Cloud Functions re-check identity, account status, ownership, role and state. |
| D-023 | Verification checklist is environment-configurable, revisioned, and blocked outside emulators until explicitly approved | Implemented safeguard | No legal/regulatory checklist was invented as an approved policy. |
| D-024 | Administrator bootstrap is local-emulator-only and requires an existing UID; no public or email-based promotion | Implemented | Production administrator creation requires a trusted owner-authorized process. |
| D-025 | Account deletion is a request workflow until retention/deletion policy is approved | Implemented, policy unresolved | Deactivation, Auth deletion, personal-data deletion/anonymization, and legal record retention are distinct actions. |
| D-026 | Verification files remain private and are recorded `NOT_SCANNED` until an approved malware-scanning service exists | Implemented | Signature/size checks do not establish malware safety. |
| D-027 | Cloud Functions runtime identity must be least-privilege | Open security gate | Live development currently uses the default Compute service account with project-level `roles/editor`; migrate and test a dedicated runtime identity before production or sensitive live identity data. |
| D-028 | Public website uses statically prerendered informational routes and development-draft legal text | Implemented; deployed to permanent live channel of development site | Keep public pages fast and directly readable, ensure per-route metadata is present without JavaScript, and mark draft policies noindex. Do not initialize Firebase on static informational pages. Existing Admin hosting configuration is untouched. |
| D-029 | Use self-hosted Plus Jakarta Sans for the Public web brand | Implemented | Variable WOFF2 subsets and the OFL notice are committed with the site; the supplied official Treep logo remains the authoritative mark and is unchanged. The header uses a 144px WebP derivative for smaller transfers. |
| D-030 | Publish Public web copy in English while reserving a Filipino locale catalog | Implemented; translation pending | Do not expose partially translated UI or legal text. Filipino copy falls back to English until a complete human-reviewed translation is approved. |
| D-031 | Defer offscreen home sections with browser-native content visibility | Implemented locally | Reserve section sizes to avoid layout shifts, preserve direct anchor navigation, and restore all content for print. Measure on the mobile profile before tuning. |
| D-032 | Publish Account Deletion as an informational development draft until external request and deletion completion exist | Implemented locally; Google Play release gate open | The app callable only creates an idempotent `REQUESTED` record. The public page accurately documents its limits; an external request route, deletion processing, approved contacts, and retention schedule remain required. Do not claim Google Play compliance. |
| D-033 | Use a seven-day Public Firebase Hosting preview for owner review of the website | Applied to `phase-2-2-review-2026-12-03`; retained until expiry | Preview URLs are publicly accessible to anyone who knows the URL; noindex is not an access control. The owner explicitly authorized this development preview with visible legal-draft labels. Do not use it for confidential content or interpret the preview approval as production/legal approval. |
| D-034 | Promote the reviewed Public preview version to the permanent development live channel after owner review | Applied to version `603c03c3a6ef18c2`; prior live version recorded for rollback | Clone only the verified version to Public `live`; preserve the separate Admin site and backend resources. Development deployment approval does not authorize a commercial production launch or legal approval. |

## Open decisions and gates

1. Live-development project `treep-c0e36`, `asia-southeast1`, and current Blaze billing are approved and provisioned. Staging/production projects, regions and billing remain unprovisioned.
2. Counsel/owner approves marketplace and operator authority, the legally applicable document checklist, consent text, privacy/retention schedule and deletion procedure.
3. Firebase project owners configure/approve Google OAuth, phone authentication, authorized app IDs, Play Integrity, web reCAPTCHA/App Check and public policy versions for each environment. Live dev App Check is configured for callable Functions; Firestore/Storage enforcement awaits metrics review.
4. The owner confirmed the intended existing live-development account and explicitly authorized its Super Admin grant. The trusted bootstrap remains unapplied because it requires ADC and an initialized active Treep profile; the owner deferred those prerequisites. No Super Admin has been granted. Development-only synthetic policy/checklist records were seeded separately under the explicit Phase 2.1 authorization; no live user or verification records were created.
5. A billing account administrator must enable the Billing Budgets API for the request's API consumer project before a read can be retried. No budget was created or changed. Ask a Billing Account Viewer to inspect alerts; obtain Billing Account Costs Manager only if the owner separately wants budget changes. Suggested PHP 500/1,000/2,000 values are notification thresholds, not spending limits.
6. Confirm merchant legal structure and obtain PayMongo/Xendit underwriting approval before any payment work.
7. Confirm pilot province/routes/operators, support contacts, service targets, traffic assumptions and final translations.
8. Confirm logo usage rights for any future app-store exports; the supplied repository logo remains unchanged.

## Phase 2.1

Phase 2.1 reuses `treep-c0e36` and its existing Singapore data resources. Development Android and Admin/Public web registrations are in place; reviewed Rules/indexes, 26 callable Functions, both Hosting sites, and clearly marked live-development synthetic policy/checklist settings are present. Builds, emulator tests, app configuration readback, and callable App Check rejection probes passed as recorded in `PROGRESS.md`. The Super Admin bootstrap and signed-in workflows await the owner's deferred device sign-in and ADC setup. Runtime IAM and bucket-level Storage hardening require a separately reviewed plan and owner approval. Phase 3 has not started.

## Phase 2.2 Public website

The Public site is an informational experience with statically rendered home and legal-draft routes. After review, the owner authorized promotion of exact preview version `603c03c3a6ef18c2` to the live channel of the existing `treep-c0e36` development site. The previous live version `b465da79a10db282` is retained for rollback. The separate Admin site and backend resources were not changed. The preview is public to anyone who knows its URL and expires after seven days. Legal pages remain development drafts, use no effective date and `noindex`, and must not overwrite the development-only consent/checklist records or be treated as final policies. `treep-c0e36.web.app` remains the live-development URL; confirm a production domain and obtain separate production approval before launch.
