# System architecture

## Refactoring closeout — 5 December 2026

The unused Android Firebase debug App Check provider sources and dependency were removed. Configured dev apps continue to install Play Integrity through the default Firebase app bootstrapper. Client architecture boundaries remain as described below; backend contracts, authorization, and Firebase configuration are unchanged.

## Android client boundaries — 5 December 2026

Shared Android identity orchestration depends on repository and provider contracts owned by `core:identity`'s domain package. Firebase Authentication, Firestore, Functions, Storage, and Credential Manager access stays in the auth/data adapters and Hilt composition module. Identity models expose Firebase-neutral epoch-millisecond timestamps; Firestore timestamps are converted at the data boundary. The session manager receives service availability and error classification through injected ports. Passenger and Partner activities now host their apps, while navigation/auth orchestration and workspace/profile presentations have separate owners. Partner verification and membership reads use a typed repository and immutable `StateFlow` UI state holder over the existing identity callable boundary. Admin web composes session/auth, dashboard, queue, review, and operations features over a Firebase repository adapter. Public web separates route metadata, static page content, home sections, and shared layout components; it remains Firebase-independent. These client implementation boundaries leave callable names, payloads, authorization, and server ownership unchanged. Batch 8 also makes the Admin entrypoint load its application and Firebase runtime asynchronously to keep the initial Vite chunk below the existing warning threshold, without changing auth or data ownership.

## Context and trust boundaries

Passenger Android, Partner Android, Admin web, and Public web are separate clients. They use Firebase Authentication and App Check. Client SDK reads are limited to explicitly public search data and the caller’s authorized private records. Every authoritative mutation goes through an authenticated Cloud Function that validates roles/membership, input, state, and idempotency before using the Admin SDK.

Booking request flow: Passenger client → callable booking function → Firestore transaction creates a hold and pending booking → payment function creates a hosted checkout → provider redirects the customer → signed provider webhook reaches an HTTPS function → provider event is deduplicated and verified → Firestore transaction confirms or reconciles the booking → FCM notifies authorized users.

Operator flow: Partner client → authorized function → transactional trip/inventory update → private operator/booking records and safe public trip search projection are updated. Admin functions perform explicit permission checks and append audit events.

## Firebase services

- Authentication: phone OTP and supported Google sign-in; one UID may hold passenger and partner roles.
- Firestore: transactional source of truth for identity profile, memberships, trips, booking state, payment references, commission snapshots, and append-only finance/audit data.
- Cloud Functions v2: callable APIs, provider webhook, scheduled/queued expiry and reconciliation, notification orchestration, and derived search/metrics projections.
- Cloud Storage: private verification uploads and restricted vehicle media. Publicly shareable media is a separate reviewed derivative, never a verification source document.
- FCM: multiple device tokens per user; generic notifications with authenticated deep-link fetch for private details.
- Hosting: separate targets for Admin and Public Vite builds; public pages expose no private user/booking data.
- App Check, Crashlytics, Analytics, Performance, Remote Config, Emulator Suite, Cloud Logging/Monitoring, Scheduler/Tasks, and Secret Manager are enabled only with environment-appropriate configuration.

## Search and data projection

Canonical Philippine locality records and ordered route stops define route order and coverage. A trip publication creates one search projection per supported ordered pickup/drop-off pair. Each projection contains only public trip facts, fare snapshot, departure time, service flags, and an availability snapshot. It contains no names, exact passenger addresses, phone numbers, or verification data. Booking functions re-read authoritative trip inventory and fare; the projection is never a reservation authority.

## Deployment and failure boundaries

Use separate Firebase projects for dev, staging, production. Region proposal is asia-southeast1 (Singapore), pending owner approval before resource creation and confirmation that dependent products are available there. Functions and Storage should be co-located where available. External payment calls happen outside Firestore transaction callbacks; durable state and idempotency keys bridge the external call. Scheduled reconciliation repairs missed/out-of-order events.

## Architecture decisions

No independent server, SQL database, third-party database, AWS backend, wallet, or payout service. Keep APIs and vendor adapter boundaries so gateway or search implementation can be changed without changing booking rules. See DECISIONS.md for status and gates.
