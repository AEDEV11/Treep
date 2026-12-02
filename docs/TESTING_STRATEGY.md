# Testing strategy

Phase 1 adds a design-token unit test and Firebase Emulator rules tests for the default-deny Firestore and Storage baseline. Android app build, web build, Functions TypeScript build, and emulator command results are recorded in PROGRESS.md. The feature-level tests below remain future release evidence, not claims of completed verification.

## Test layers

- Kotlin: pure pricing/state/validation unit tests; Repository and ViewModel tests using coroutine test tools and fakes; Compose UI tests for navigation, accessible controls, loading/error/empty states, forms and booking summaries.
- Cloud Functions: unit tests for authorization, input, rate math, transitions, idempotency, webhook signatures and ledger mapping; emulator integration tests for Firestore transaction and task flows.
- Firebase Rules: Emulator Suite tests for every role, collection and Storage path; default-deny and query-shape tests.
- Web: component/unit tests for routes, role guards, tables, forms, error/permission states, locale, accessible keyboard flows and export scope.
- End-to-end: passenger search→hold→checkout→webhook→ticket; partner manual booking and manifest; verification review; cancellation/refund; operator trip cancellation; public share link.
- Provider: test mode for redirect/deep links, payment methods, webhook retries/signatures, expiry, duplicate/out-of-order events, reconciliation and refunds.

## Phase 1 baseline

- Kotlin unit test checks the approved brand color token values.
- Firebase Emulator Suite tests verify authenticated and unauthenticated Firestore reads/writes and Storage uploads are denied by the initial rules.
- CI builds Passenger and Partner dev/staging debug variants, runs shared Kotlin unit tests, builds both web workspaces, compiles the Functions scaffold, and runs Firebase Emulator Suite rules checks.
- The emulator test command uses the `demo-treep` project ID and does not contact a Firebase cloud project.

## Critical scenarios

1. Two passengers race for the last seat; exactly one valid reservation wins and counters remain invariant.
2. Manual and online reservations contend for capacity; neither can oversell; manual source has zero Treep commission.
3. Client retries the same hold/checkout request; one booking and one active payment attempt result.
4. Payment fails, customer leaves checkout, network returns, and customer retries without duplicate charges.
5. Payment succeeds after the application closes; signed event/reconciliation confirms once.
6. Payment is pending at hold expiry; seat is not released until checkout/payment is terminal.
7. Payment arrives after confirmed expiry or seat release; safe capacity may be confirmed, otherwise refund and support path runs without overbooking.
8. Duplicate, malformed, invalid-signature, wrong-amount, wrong-currency, wrong-merchant, test/live-mismatched, and out-of-order webhook events.
9. Operator cancels trip during checkout or after confirmation; affected bookings, inventory, notification and refunds reconcile correctly.
10. Refund request fails or is delayed; status remains pending/failed truthfully, duplicate calls do not over-refund, ledger uses reversals.
11. Commission changes after booking; the saved booking amounts remain unchanged.
12. Passenger reads or edits another passenger’s booking; denied. Passenger cannot alter payment, refund, role, verification, ledger, audit, or inventory fields.
13. Driver reads another operator/unassigned manifest or finance; denied. Unverified entities cannot publish.
14. Vehicle/driver overlapping trips, invalid coverage, reverse route pair, capacity above approval, invalid boarding code, and invalid trip transition are rejected.
15. Token refresh/invalid FCM token, localized notification preferences, offline manifest read, and stale data are handled without offline authority.

## Exit criteria

Critical tests pass in CI and emulators; no unresolved severity-1 security or financial defect; payment/Maps enabled test flows work; accessibility and privacy review findings are resolved or explicitly accepted; evidence and version/environment are recorded in PROGRESS.md. Production testing requires separate authorization and live merchant configuration.
