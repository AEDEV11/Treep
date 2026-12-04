# Implementation plan

This plan follows the approved owner phase sequence. Phase 0 planning and the Phase 1 foundation are recorded in the baseline. The owner approved Phase 2.1 live-development integration for the existing `treep-c0e36` project on 2 December 2026. Live development configuration, deployment readback, synthetic policy/checklist setup, and local regression checks are complete. The previously authorized Super Admin grant and live Admin sign-in/protected reads are complete. The redesign candidate from commit `aeb84df` was rolled back after a compiled-bundle crash. The corrected artifact from `9749d90` was explicitly approved, deployed only to Admin Hosting and passed live interactive checks on both domains; rollback version `f43ef12088863eaa` remains available. Phase 2.1 remains open for Passenger/Partner workflows and security-hardening decisions. **Do not start Phase 3 until the owner explicitly approves it.** Staging/production deployment and security-hardening changes remain separate authorization gates.

**Owner decision — 4 December 2026:** TalkBack-specific implementation, testing, and acceptance requirements are **REMOVED BY OWNER DECISION** from Phase 2.1 and the entire roadmap. They are not passed, deferred, or assigned to a future phase. Existing standard Android UI behavior, accessibility semantics, localization, and large-text support remain in scope.

| Phase | Deliverable and exit condition | Status |
|---|---|---|
| 0 — Discovery and architecture | Requirements and unresolved business, legal, provider, region and cost questions documented. | Complete |
| 1 — Foundation | Monorepo, two native apps, shared modules/design system, web apps, dev/staging configuration, emulators and CI foundation. | Conditionally approved; baseline `876f153` |
| 2 — Identity and verification | Shared authentication, profile/consent, roles, onboarding, private uploads, Admin review, access rules and local emulator tests. | Implemented and approved for Phase 2.1; live signed-in workflows remain pending |
| 2.1 — Live Firebase integration | Existing project/app integration, reviewed live deployment, App Check, Hosting and synthetic live validation. | Partially complete; corrected Super Admin redesign is live and verified on both domains, while Passenger/Partner/phone flows, verification submission/review, IAM/Storage/App Check review, billing, legal/retention, and dependency gates remain open |
| 3 — Partner operations | Vehicles, full fleet/driver management, routes, fare matrices, schedules, availability, manual bookings and trip publication. | Not started; owner approval required |
| 4 — Passenger discovery | Search, filters, trip details, address selection, coverage, passenger details and checkout summary. | Not started |
| 5 — Booking and payments | Transactional holds, hosted checkout, webhooks, reconciliation, expiry and refunds. | Not started; merchant approval required |
| 6 — Trip operations | Manifest, boarding, validated pickup/transit/drop-off/completion, FCM and offline read-only manifest. | Not started |
| 7 — Admin and Public web | Full operational/admin reporting, support, policy pages and public trip pages beyond Phase 2 verification. | Not started |
| 8 — Quality assurance | End-to-end concurrency, payments, existing accessibility requirements, privacy, Maps and cost review. | Not started |
| 9 — Production readiness | Legal/operator/payment approvals, production environments, monitoring, budgets, beta and launch authorization. | Not started |

## Required working practice

For each phase: inspect existing files; make focused compatible changes; add tests for changed behavior; run applicable builds and tests; update architecture/security/UX docs, decisions, changelog and progress; report actual local evidence and blockers. Do not rewrite completed modules or overwrite owner changes. Use synthetic data only. Cloud provisioning/deployment requires explicit owner approval for the named environment and scope.

## Phase gates

- [x] Phase 1 baseline implemented; conditionally approved by owner.
- [x] Owner explicitly authorized Phase 2 — identity and verification.
- [x] Phase 2 local verification report reviewed; owner authorized Phase 2.1 live integration.
- [x] Phase 2.2 Public website reviewed, deployed to a temporary preview, then promoted by owner authorization to the permanent development Public Hosting live channel. Post-release verification passed. Production Hosting, commercial launch, and legal-document approval remain separate gates.
- [ ] Phase 3 authorization received. No Phase 3 work may begin before this approval.

## Cross-phase owner/legal gates

- [ ] Confirm business entity and payment merchant onboarding path.
- [ ] Counsel reviews marketplace/carrier responsibilities, operator authority, consumer terms, privacy, identity-document requirements, retention and deletion.
- [ ] Owner approves Firebase region, unique project IDs, billing and provisioning.
- [ ] Owner supplies pilot geography, operators, support contact, final policy content and reviewed translations.
- [ ] Payment provider confirms the Treep booking-fee collection model and enabled payment methods.
- [ ] Supply traffic, booking and support assumptions for numerical cost forecasts.

## Phase 2.1

Phase 2.1 has completed live-development Android/web registration, App Check setup, reviewed Rules/index deployment, 26 callable deployments, Hosting deployment, index readback, callable App Check checks, and create-only synthetic policy/checklist seeding. Admin/Public and Android builds plus local emulator/security tests passed. The previously authorized Super Admin grant, trusted bootstrap, live Admin sign-in and protected reads are complete. The redesigned Admin artifact from `aeb84df` failed live runtime validation and was rolled back; corrected artifact `9749d90` was then approved, deployed to Admin Hosting, and verified on both domains. This completes only the Super Admin redesign milestone, not Phase 2.1. Passenger/Partner authentication/profile/onboarding, safe Philippine phone authentication, live verification submission/review, IAM least privilege, Storage hardening, Firestore/Storage App Check enforcement review, billing alerts, legal/privacy/retention/deletion, and dependency remediation remain open. No new live identity document, SMS, IAM change, bucket hardening, budget, unreviewed Rules deployment, or Phase 3 work occurred. See `PROGRESS.md` for exact evidence and remaining gates.

## Phase 2.2 — Public website, branding and legal drafts

Phase 2.2 development website deployment is complete. The reviewed informational website and development-draft legal pages are live on the permanent development URL `https://treep-c0e36.web.app`, using the exact reviewed version `603c03c3a6ef18c2`; the previous live version `b465da79a10db282` is recorded for rollback. The review preview `https://treep-c0e36--phase-2-2-review-2026-12-03-serf0som.web.app` remains until its 10 December expiry and is public to anyone who knows its URL. The permanent URL returned 200 for all four public routes and 404 for an unknown path; Playwright passed 20/20, all routes preserve draft/noindex metadata, and configured security headers were verified. See `PROGRESS.md` for full results and the preview-specific `X-Robots-Tag` difference. Legal texts are not approved policies, production consent is not activated, and Google Play compliance is not claimed. Phase 2.1 live validation and all production gates remain open. Phase 3 has not begun and remains unauthorized.
