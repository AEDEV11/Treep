# Implementation plan

## Current Phase 3 execution gate — 6 December 2026

Source work now exposes role-appropriate Routes and Assignments setup from the trip draft when prerequisites are missing and preserves draft fields across navigation. Role gates are unchanged; no backend authorization or data contract changed. Regression test source compiled, and Partner dev APK/test APK/lint tasks succeeded. App JVM tests are NO-SOURCE; Android instrumentation has not run.

Exact local Partner candidate: android/app-partner/build/outputs/apk/dev/debug/app-partner-dev-debug.apk, SHA-256 ec69d18a5a7053d9d77fd7270655f129e787f7bd322adf15a6b40ef99d3ec017, 23,441,040 bytes, package com.aedev.treep.partner.dev, version 1 / 0.1.0, signer SHA-256 82e2689d84d62bbbaa2176ecd1573e2b9c3cabbf29e295631490f3b58022c899. Built from dirty working tree rooted at 8e3f288; not installed. ADB cannot inspect work-profile user 150, and no profile restriction was bypassed. Exact-artifact approval is recorded; installation still requires the owner to use a permitted work-profile path because ADB cannot inspect or target user 150.

Continue live assignment, route, and draft acceptance only once the authorized work-profile app is accessible; preserve the existing approved synthetic operator and TSTVEH001. Keep publication blocked until live passenger-discovery isolation is proven. Admin preview remains unresolved: private SDK/MIME implementation is present, but the generic live failure has no sanitized status/root cause, and the synthetic document is quarantined/unscanned. Do not change Rules/App Check or deploy. Phase 3 is PARTIAL — BLOCKED; Phase 4 has not started. Keep the 9 December 2026 dependency security re-audit.


## 6 December 2026 continuation

Phase 3 remains blocked after a live synthetic independent-driver onboarding/document-submission slice. Fresh Console read shows Admin Hosting has advanced to version `06892f0128921c61` / release `1796528461597000`; it renders sign-in, but the Codex in-app sign-in hit App Check/reCAPTCHA HTTP 403 before protected reads. The approved local candidate is not deployed. Rules release verification, remaining operational workflows, passenger isolation, and session/UID checks remain open. Conditional progression to Phase 4 has not triggered.

This plan follows the approved phase sequence. Phase 2.1 is **COMPLETED BY OWNER ACCEPTANCE** as of 5 December 2026. The owner confirmed successful manual live authentication. This is owner-confirmed evidence. Provider-specific coverage and independent device evidence are recorded only where separately documented. Phase 3 local implementation, emulator testing, builds, documentation and local commits are authorized. Live deployment, live data mutations, IAM, billing, security enforcement, Git push and Google Play publishing require separate approval.

**Owner decision — 4 December 2026:** TalkBack-specific implementation, testing, and acceptance requirements are **REMOVED BY OWNER DECISION** from Phase 2.1 and the entire roadmap. They are not passed, deferred, or assigned to a future phase. Existing standard Android UI behavior, accessibility semantics, localization, and large-text support remain in scope.

| Phase | Deliverable and exit condition | Status |
|---|---|---|
| 0 — Discovery and architecture | Requirements and unresolved business, legal, provider, region and cost questions documented. | Complete |
| 1 — Foundation | Monorepo, two native apps, shared modules/design system, web apps, dev/staging configuration, emulators and CI foundation. | Conditionally approved; baseline `876f153` |
| 2 — Identity and verification | Shared authentication, profile/consent, roles, onboarding, private uploads, Admin review, access rules and local emulator tests. | Implemented and approved |
| 2.1 — Live Firebase integration | Integration and owner acceptance. | COMPLETED BY OWNER ACCEPTANCE |
| 3 — Partner operations | Operational contracts, vehicles, fleet, assignments, routes, trips, capacity, bookings, manifests and oversight. | Implemented locally with focused emulator validation. Browser and device validation and owner acceptance are pending. |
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
- [x] Phase 3 local implementation authorized on 5 December 2026.

## Cross-phase owner/legal gates

- [ ] Confirm business entity and payment merchant onboarding path.
- [ ] Counsel reviews marketplace/carrier responsibilities, operator authority, consumer terms, privacy, identity-document requirements, retention and deletion.
- [ ] Owner approves Firebase region, unique project IDs, billing and provisioning.
- [ ] Owner supplies pilot geography, operators, support contact, final policy content and reviewed translations.
- [ ] Payment provider confirms the Treep booking-fee collection model and enabled payment methods.
- [ ] Supply traffic, booking and support assumptions for numerical cost forecasts.

## Phase 2.1

Phase 2.1 is **COMPLETED BY OWNER ACCEPTANCE** as of 5 December 2026. The owner confirmed successful manual live authentication. This is owner-confirmed evidence. Provider-specific coverage and independent device evidence are recorded only where separately documented. Dependency advisories, App Check and infrastructure readiness, and legal, privacy and retention obligations remain open as separate production-readiness items. See [the acceptance matrix](PHASE_2_1_ACCEPTANCE_MATRIX.md).

## Phase 2.2 — Public website, branding and legal drafts

Phase 2.2 development website deployment is complete. The reviewed informational website and development-draft legal pages are live on the permanent development URL `https://treep-c0e36.web.app`, using the exact reviewed version `603c03c3a6ef18c2`; the previous live version `b465da79a10db282` is recorded for rollback. The review preview `https://treep-c0e36--phase-2-2-review-2026-12-03-serf0som.web.app` remains until its 10 December expiry and is public to anyone who knows its URL. The permanent URL returned 200 for all four public routes and 404 for an unknown path; Playwright passed 20/20, all routes preserve draft/noindex metadata, and configured security headers were verified. See `PROGRESS.md` for full results and the preview-specific `X-Robots-Tag` difference. Legal texts are not approved policies, production consent is not activated, and Google Play compliance is not claimed. Production gates remain open. Phase 3 is tracked in [the implementation checklist](PHASE_3_IMPLEMENTATION_CHECKLIST.md).
