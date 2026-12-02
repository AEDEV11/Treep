# Screen specifications — implemented Phase 2

The shared Treep Compose design system and original supplied logo are retained. Screens support clear loading/configuration/error states and English/Filipino string resources. Product modules from later phases remain clearly identified as unavailable placeholders; no trip search, booking or fleet/vehicle management is implemented here.

## Passenger Android

| Screen | Phase 2 behavior |
|---|---|
| Branded initialization/splash | Resolve Firebase configuration/session promptly; show recoverable configuration/network error and retry rather than a navigation loop. |
| Welcome | Sign in/create account or browse the public placeholder without creating an account. Public browsing remains available before authentication. |
| Sign-in options | Firebase Credential Manager Google sign-in and phone number. Report cancellation, missing credential, provider configuration, network, credential conflict and rate-limit errors distinctly. |
| Phone entry / OTP | Philippine mobile input normalized to E.164; six digit OTP; resend cooldown, loading, retry and invalid/expired/rate-limit feedback; Firebase performs the verification. |
| Profile completion | Display name, language, verified email/phone state and versioned terms/privacy acceptance. No role/status fields are editable. |
| Passenger shell placeholder | Public Treep information plus a clear notice that trip browsing/booking is planned for a later phase. |
| Account profile/settings | Own profile, notification preferences, locale, policy links, account deletion request, logout. |
| Delete request | Explain that this submits a request and does not immediately delete Auth or retained records; recent authentication is required; confirmation shown. |
| Logout | Confirmation then Firebase sign-out and session reset. |

## Partner Android

| Screen | Phase 2 behavior |
|---|---|
| Partner welcome/sign-in | Google Credential Manager or phone OTP. Partner app entry does not grant partner privileges. |
| Account type | Independent Driver or Fleet Operator self-application; Assigned Driver proceeds only with an operator invitation. User cannot self-assign fleet membership. |
| Profile completion | Same canonical UID/profile/legal acceptance as Passenger. |
| Onboarding steps | Draft profile, required person/address contact fields and, for fleet operators, operator/contact/address/registration fields. Save draft and restore current request. |
| Requirements/documents | Show environment version and configured document categories; Android Photo Picker or SAF; JPEG, PNG, PDF up to 10 MiB; progress/retry/cancel; no broad storage permission. The test checklist is provisional. |
| Review/submit | Show submitted information, required declarations and explicit submission confirmation; prevent duplicate open requests through callable idempotency. |
| Verification status | DRAFT, submitted/under review, more information, approved, rejected, suspended and expired states; display reviewer reason/instructions and eligible revision/resubmission action. |
| Invitation acceptance | Verify authenticated contact, time-limited single-use invitation and operator status; show membership/revocation state. |
| Approved landing | Verification-approved Partner shell with Phase 3 operations clearly marked not yet available. |

## Treep Admin web

The existing Vite SPA now has email/password Firebase sign-in, auth/session loading, role validation and sign-out. Verification navigation/data/actions are available only to `SUPER_ADMIN` and `VERIFICATION_STAFF`; `SUPPORT_STAFF` cannot enter review workflows. Without complete Firebase config, it shows an unavailable state, not demo metrics.

Admin views current emulator/configured data: status counts, bounded 20-row cursor pages, status/type/submission-date/name-prefix filters, selected request and applicant profile, requirements, onboarding details, document metadata, revision and event history. Private documents are fetched through authenticated Storage access; no public download URL is used. Selecting a new submitted case starts review assignment; an unassigned staff member cannot retrieve full detail. Request-more-info, approve and reject actions require a non-empty reason and confirmation; suspension is super-admin-only with a reason. Dashboard values are actual callable results, never fabricated production metrics.

## Public website — Phase 2.2

The Public Vite app provides informational routes `/`, `/privacy-policy`, `/terms-of-service`, and `/account-deletion`, plus an accessible not-found page. It uses the official Treep mark, Plus Jakarta Sans, responsive desktop/mobile navigation, pre-launch passenger/partner content, concept-only route and app previews, the approved no-subscription/no-wallet/no-registration-or-listing-fee model, and an accessible FAQ. There is no public account form, waitlist, support contact form, app-store link, live trip route, booking, fare or availability claim.

The Privacy Policy and Terms of Service are long-form Draft 0.1 documents. Account Deletion is a third Draft 0.1 page explaining the actual request-only callable, the unavailable external request route, possible removal/retention categories, and Google Play release gates. Each draft shows its status and absent effective date. Desktop uses a sticky section table of contents; mobile uses a collapsible but fully readable table of contents. Copy-section links, reading progress, browser print styling, back-to-top and unique noindex route metadata are provided. The drafts are not approved, active consent documents, or synchronized to Android policy records.

Account Deletion reflects `requestAccountDeletion`: active authenticated user, explicit confirmation, recent sign-in, one idempotent `REQUESTED` record per UID and audit event. It does not delete, anonymize, suspend or sign out the account and has no completion workflow. No external request form or support address is currently available, so the page is not a Google Play deletion-request URL and policy compliance is not claimed. Complete legal review copies are generated under `docs/legal-drafts/` from the structured source.

English is the published UI locale (`en`). Locale message types and structured legal content have an English catalog plus a Filipino (`fil`) translation slot that falls back to English; no Filipino switch or partial translation is displayed. Filipino localization remains pending complete human and legal review.

Public static HTML is prerendered so title, description, document text and canonical metadata are present on direct requests. The informational routes do not initialize Firebase or App Check and make no backend requests. Firebase Hosting route rewrites and CSP are scoped to the Public target; only the local preview is part of Phase 2.2. The live site must not be updated until owner approval.

Trip search, detail, reservation, payment, full fleet/vehicle, route or trip management, support operations, finance and wallet remain outside this phase. Planned features are named as planned and are not interactive product functionality.
