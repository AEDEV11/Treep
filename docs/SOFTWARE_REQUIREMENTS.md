# Software requirements

## Platform constraints

- Passenger and Partner: native Android, Kotlin, Jetpack Compose, Material 3, Gradle Kotlin DSL and version catalog, coroutines/Flow, ViewModel, Hilt, Navigation Compose, DataStore, WorkManager only for appropriate deferred work, Coil, Google Maps Compose, and Firebase Android BoM.
- Backend: Firebase Authentication, Firestore, second-generation Cloud Functions in TypeScript, Cloud Storage, FCM, Hosting, App Check, Crashlytics, Analytics, Performance Monitoring, Remote Config, and Emulator Suite. Use Scheduler/Tasks/Secret Manager/Logging/Monitoring where justified.
- Admin and public web: React, TypeScript, Vite, Firebase Web SDK, responsive accessible styling, Firebase Hosting. No independent backend or database.
- Maps: Maps SDK, Places, Geocoding, and Routes APIs with separate restricted credentials for each platform and environment.
- Gateway: one approved Philippine-compatible hosted-checkout provider through an adapter; no card data in Treep systems.

## Quality attributes

**Security:** deny by default; server validates all privileged writes; enforce least privilege, App Check, scoped membership, webhook signatures, idempotency, audit records, secret isolation, and private document paths.

**Correctness:** authoritative financial amounts are integer centavos and rates basis points. Inventory and booking transitions are transactional and server-timestamped. Clients render state; they do not author payment, refund, approval, or inventory truth.

**Reliability:** public search may be read-only and paginated. Checkout and booking mutations must be retry-safe. Scheduled expiration/reconciliation must recover missed events. Temporary connectivity must not permit offline confirmation or payment decisions.

**Privacy:** minimize passenger data, restrict manifests to assigned operations, avoid sensitive notification payloads, and never expose verification files through public search or public URLs.

**Accessibility and localization:** bilingual strings, large touch targets, screen-reader labels, contrast checks, dynamic text, responsive web layouts, and Android adaptive layouts.

**Performance and cost:** cap query pages, avoid collection scans and unnecessary listeners, compress/cache images, debounce location searches, pre-aggregate admin metrics, budget Maps calls, and configure billing alerts before beta.

## Operational constraints

Store UTC Firestore timestamps and interpret schedule/local display using Asia/Manila. Environment configuration must prevent dev/staging clients from touching production. No secrets or service-account files are committed. No production rule permits broad unauthenticated reads/writes.

No numerical SLO, retention duration, or volume target is asserted before pilot and legal review. Record owner decisions and measure first, then set service targets and retention schedules.
