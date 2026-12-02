# Implementation plan

This plan follows the owner’s phase sequence. The owner approved the architecture and Phase 1 implementation on 2 December 2026. Phase 1 foundation code and verification are complete and await owner review. Phase 2 must not start until the owner approves this Phase 1 review. Production resource creation, paid billing activation, and public launch each remain separate explicit gates.

| Phase | Deliverable and exit condition |
|---|---|
| 0 — Discovery and architecture | This document set reviewed; unresolved business, legal, provider, region, and cost questions assigned and recorded. Owner approves baseline. |
| 1 — Foundation | Monorepo, two native Android apps, shared core libraries, two web apps, version catalog, Firebase dev/staging config, emulators, CI, design tokens, and restricted environment setup. Builds and baseline emulator checks pass. |
| 2 — Identity and verification | Passenger/partner auth, role and membership model, onboarding, private uploads, verification queue, and access-rule tests pass. |
| 3 — Partner operations | Vehicles, drivers, routes, fare matrices, schedules, availability, manual bookings, and trip publication with overlap/capacity protections. |
| 4 — Passenger discovery | Home/search, route-pair search, filters, trip details, address picker, coverage validation, passenger details, and checkout summary. |
| 5 — Booking and payments | Transactional holds, provider adapter, hosted checkout, webhook verification/deduplication, payment reconciliation, expiry, confirmation, cancellation/refund handling. No live key until merchant approval. |
| 6 — Trip operations | Manifest, boarding credential, server-validated pickup/transit/drop-off/completion, FCM, reports, and limited offline viewing of synchronized manifest data. |
| 7 — Admin and public web | Secure admin overview and workflows, commission/audit/reporting, support, public policy pages and shareable trip pages. |
| 8 — Quality assurance | Emulator rules, concurrency, webhook/refund, end-to-end, accessibility, privacy, Maps and cost review; defects closed or explicitly accepted. |
| 9 — Production readiness | Legal and operator approvals, account and payment approval, production environments, monitoring/billing alerts, disclosures, beta sign-off, and owner authorization to launch. |

## Required working practice

For each implementation issue: inspect current files; identify modules and risks; make a focused change; add/update the relevant tests; run applicable builds/tests; update docs, progress, decisions, and changelog; report actual results and blockers. Do not rewrite working modules or overwrite owner changes. Keep test fixtures and sample data isolated from production.

## Phase 1 review gate

- [x] Phase 1 foundation implementation and applicable builds/tests completed.
- [ ] Owner reviews and approves the Phase 1 implementation.
- [ ] Begin Phase 2 only after explicit approval of this review.

## Initial checklist

- [x] Owner approves the Phase 0 architecture baseline and authorizes Phase 1 implementation.
- [ ] AeDev confirms business entity and payment merchant onboarding path.
- [ ] Counsel reviews marketplace, operator authority, consumer, privacy, tax, and cancellation treatment.
- [ ] Owner approves Firebase region and globally unique project IDs before provisioning.
- [ ] Product owner supplies pilot geography, real operators/routes, support contact, privacy/legal text, and content translations.
- [ ] Payment provider confirms Treep booking-fee collection model and enabled payment methods.
- [ ] Traffic, booking and support assumptions are supplied for numeric cost estimates.
- [ ] Logo source and usage rights are confirmed for app icons/splash and public site.
