# Implementation plan

This plan follows the approved owner phase sequence. Phase 0 planning and the Phase 1 foundation are recorded in the baseline. The owner conditionally approved Phase 1 and explicitly authorized Phase 2 on 2 December 2026. Phase 2 is implemented and awaiting review. **Do not start Phase 3 until the owner explicitly approves the Phase 2 report.** Production resource creation, paid billing, and deployment remain separate authorization gates.

| Phase | Deliverable and exit condition | Status |
|---|---|---|
| 0 — Discovery and architecture | Requirements and unresolved business, legal, provider, region and cost questions documented. | Complete |
| 1 — Foundation | Monorepo, two native apps, shared modules/design system, web apps, dev/staging configuration, emulators and CI foundation. | Conditionally approved; baseline `876f153` |
| 2 — Identity and verification | Shared authentication, profile/consent, roles, onboarding, private uploads, Admin review, access rules and local emulator tests. | Implemented; service-level builds/tests pass; Android device UI execution and owner review pending |
| 3 — Partner operations | Vehicles, full fleet/driver management, routes, fare matrices, schedules, availability, manual bookings and trip publication. | Not started; owner approval required |
| 4 — Passenger discovery | Search, filters, trip details, address selection, coverage, passenger details and checkout summary. | Not started |
| 5 — Booking and payments | Transactional holds, hosted checkout, webhooks, reconciliation, expiry and refunds. | Not started; merchant approval required |
| 6 — Trip operations | Manifest, boarding, validated pickup/transit/drop-off/completion, FCM and offline read-only manifest. | Not started |
| 7 — Admin and Public web | Full operational/admin reporting, support, policy pages and public trip pages beyond Phase 2 verification. | Not started |
| 8 — Quality assurance | End-to-end concurrency, payments, accessibility, privacy, Maps and cost review. | Not started |
| 9 — Production readiness | Legal/operator/payment approvals, production environments, monitoring, budgets, beta and launch authorization. | Not started |

## Required working practice

For each phase: inspect existing files; make focused compatible changes; add tests for changed behavior; run applicable builds and tests; update architecture/security/UX docs, decisions, changelog and progress; report actual local evidence and blockers. Do not rewrite completed modules or overwrite owner changes. Use synthetic emulator-only test data. Do not provision or deploy cloud resources without owner approval.

## Phase gates

- [x] Phase 1 baseline implemented; conditionally approved by owner.
- [x] Owner explicitly authorized Phase 2 — identity and verification.
- [ ] Phase 2 local verification report reviewed and approved by owner.
- [ ] Phase 3 authorization received. No Phase 3 work may begin before this approval.

## Cross-phase owner/legal gates

- [ ] Confirm business entity and payment merchant onboarding path.
- [ ] Counsel reviews marketplace/carrier responsibilities, operator authority, consumer terms, privacy, identity-document requirements, retention and deletion.
- [ ] Owner approves Firebase region, unique project IDs, billing and provisioning.
- [ ] Owner supplies pilot geography, operators, support contact, final policy content and reviewed translations.
- [ ] Payment provider confirms the Treep booking-fee collection model and enabled payment methods.
- [ ] Supply traffic, booking and support assumptions for numerical cost forecasts.

## Phase 2.1

Phase 2.1 is the live Firebase validation gate between Phase 2 and Phase 3. Complete registered-app configuration, approved deployment and synthetic live validation before requesting Phase 3 approval.
