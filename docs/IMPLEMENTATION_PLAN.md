# Implementation plan

This plan follows the approved owner phase sequence. Phase 0 planning and the Phase 1 foundation are recorded in the baseline. The owner approved Phase 2.1 live-development integration for the existing `treep-c0e36` project on 2 December 2026. Live development configuration, deployment readback, synthetic policy/checklist setup, and local regression checks are complete. Signed-in live validation and the trusted Super Admin grant remain pending the owner's deferred device profile and ADC setup. **Do not start Phase 3 until the owner explicitly approves it.** Staging/production deployment and security-hardening changes remain separate authorization gates.

| Phase | Deliverable and exit condition | Status |
|---|---|---|
| 0 — Discovery and architecture | Requirements and unresolved business, legal, provider, region and cost questions documented. | Complete |
| 1 — Foundation | Monorepo, two native apps, shared modules/design system, web apps, dev/staging configuration, emulators and CI foundation. | Conditionally approved; baseline `876f153` |
| 2 — Identity and verification | Shared authentication, profile/consent, roles, onboarding, private uploads, Admin review, access rules and local emulator tests. | Implemented and approved for Phase 2.1; live signed-in workflows remain pending |
| 2.1 — Live Firebase integration | Existing project/app integration, reviewed live deployment, App Check, Hosting and synthetic live validation. | Partially complete; synthetic settings and infrastructure verified, live signed-in workflows and approved IAM/Storage hardening remain pending |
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
- [x] Owner prioritized Phase 2.2 Public website and legal drafts before Phase 3; local implementation, build, browser, and screenshot checks are complete and awaiting owner review. Do not deploy the redesigned Public Hosting site until separately approved.
- [ ] Phase 3 authorization received. No Phase 3 work may begin before this approval.

## Cross-phase owner/legal gates

- [ ] Confirm business entity and payment merchant onboarding path.
- [ ] Counsel reviews marketplace/carrier responsibilities, operator authority, consumer terms, privacy, identity-document requirements, retention and deletion.
- [ ] Owner approves Firebase region, unique project IDs, billing and provisioning.
- [ ] Owner supplies pilot geography, operators, support contact, final policy content and reviewed translations.
- [ ] Payment provider confirms the Treep booking-fee collection model and enabled payment methods.
- [ ] Supply traffic, booking and support assumptions for numerical cost forecasts.

## Phase 2.1

Phase 2.1 has completed live-development Android/web registration, App Check setup, reviewed Rules/index deployment, 26 callable deployments, Hosting deployment, index readback, callable App Check checks, and create-only synthetic policy/checklist seeding. Admin/Public and Android builds plus local emulator/security tests passed. The owner confirmed and authorized the existing Super Admin target, but deferred the required device sign-in/profile setup and ADC login; the trusted bootstrap has not run. No live identity document, SMS, IAM change, bucket hardening, budget, unreviewed Rules deployment, production deployment, or Phase 3 work occurred. See `PROGRESS.md` for exact evidence and remaining gates.

## Phase 2.2 — Public website, branding and legal drafts

Owner-authorized before Phase 3. The responsive informational home page, unapproved Privacy Policy/Terms of Service/Account Deletion drafts, static route rendering/metadata, brand assets, accessibility/browser coverage, and eight review screenshots are complete locally. The Account Deletion page documents the current in-app request-only workflow and unimplemented external deletion/backend completion gates. Production and guarded live-development builds pass; dev E2E is 19/20 (one Hosting-only test skipped) and Hosting Emulator E2E is 20/20; automated WCAG 2.2 AA scans reported no violations. See `PROGRESS.md` for responsive, Lighthouse, and per-route measurements. The live-development Public site is already deployed at `treep-c0e36.web.app`, but this redesign has not been deployed. Await owner review, legal review, production domain confirmation and explicit Hosting deployment approval. Do not activate legal consent versions or begin Phase 3 here.
