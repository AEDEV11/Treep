# Implementation plan

This plan follows the approved owner phase sequence. Phase 0 planning and the Phase 1 foundation are recorded in the baseline. The owner approved Phase 2.1 live-development integration for the existing `treep-c0e36` project on 2 December 2026. Phase 2.1 is partially verified and awaits an owner-authorized Admin UID and signed-in integration testing. **Do not start Phase 3 until the owner explicitly approves it.** Staging/production deployment and privileged grants remain separate authorization gates.

| Phase | Deliverable and exit condition | Status |
|---|---|---|
| 0 — Discovery and architecture | Requirements and unresolved business, legal, provider, region and cost questions documented. | Complete |
| 1 — Foundation | Monorepo, two native apps, shared modules/design system, web apps, dev/staging configuration, emulators and CI foundation. | Conditionally approved; baseline `876f153` |
| 2 — Identity and verification | Shared authentication, profile/consent, roles, onboarding, private uploads, Admin review, access rules and local emulator tests. | Implemented and approved for Phase 2.1; live signed-in workflows remain pending |
| 2.1 — Live Firebase integration | Existing project/app integration, reviewed live deployment, App Check, Hosting and synthetic live validation. | Partially complete; infrastructure deployed and read back, but no Admin UID or live signed-in workflow |
| 3 — Partner operations | Vehicles, full fleet/driver management, routes, fare matrices, schedules, availability, manual bookings and trip publication. | Not started; owner approval required |
| 4 — Passenger discovery | Search, filters, trip details, address selection, coverage, passenger details and checkout summary. | Not started |
| 5 — Booking and payments | Transactional holds, hosted checkout, webhooks, reconciliation, expiry and refunds. | Not started; merchant approval required |
| 6 — Trip operations | Manifest, boarding, validated pickup/transit/drop-off/completion, FCM and offline read-only manifest. | Not started |
| 7 — Admin and Public web | Full operational/admin reporting, support, policy pages and public trip pages beyond Phase 2 verification. | Not started |
| 8 — Quality assurance | End-to-end concurrency, payments, accessibility, privacy, Maps and cost review. | Not started |
| 9 — Production readiness | Legal/operator/payment approvals, production environments, monitoring, budgets, beta and launch authorization. | Not started |

## Required working practice

For each phase: inspect existing files; make focused compatible changes; add tests for changed behavior; run applicable builds and tests; update architecture/security/UX docs, decisions, changelog and progress; report actual local evidence and blockers. Do not rewrite completed modules or overwrite owner changes. Use synthetic data only. Cloud provisioning/deployment requires explicit owner approval for the named environment and scope.

## Phase gates

- [x] Phase 1 baseline implemented; conditionally approved by owner.
- [x] Owner explicitly authorized Phase 2 — identity and verification.
- [x] Phase 2 local verification report reviewed; owner authorized Phase 2.1 live integration.
- [ ] Phase 3 authorization received. No Phase 3 work may begin before this approval.

## Cross-phase owner/legal gates

- [ ] Confirm business entity and payment merchant onboarding path.
- [ ] Counsel reviews marketplace/carrier responsibilities, operator authority, consumer terms, privacy, identity-document requirements, retention and deletion.
- [ ] Owner approves Firebase region, unique project IDs, billing and provisioning.
- [ ] Owner supplies pilot geography, operators, support contact, final policy content and reviewed translations.
- [ ] Payment provider confirms the Treep booking-fee collection model and enabled payment methods.
- [ ] Supply traffic, booking and support assumptions for numerical cost forecasts.

## Phase 2.1

Phase 2.1 has completed live-development Android/web registration, App Check setup, reviewed Rules/index deployment, 26 callable deployments, Hosting deployment, index readback and live callable App Check checks. Full signed-in validation remains blocked until the owner supplies the exact Admin UID and approves the grant, then approves/loads synthetic live policy/checklist documents. No real SMS, production deployment, or Phase 3 work has occurred.
