# Project overview

**Product:** Treep, a Philippine passenger-to-operator booking marketplace developed by AeDev Software Development Services. **Implementation status:** Phase 1 foundation. **Brand reference:** assets/branding/treep_logo.png.

## Product purpose

Treep centralizes discovery and booking for verified provincial door-to-door van services. Operators publish routes, schedules, vehicles, passenger capacity, and fares. Passengers search by origin, destination, date, and party size; select supported pickup and drop-off locations; and pay a disclosed online booking fee. The balance of the advertised fare is paid directly to the operator or driver.

Treep is a marketplace, not a carrier. It does not own or operate vehicles, promise transport authority, or automatically settle operators’ remaining fares.

## Applications

| Application | Audience and responsibility | Proposed identifier |
|---|---|---|
| Treep | Passenger discovery, booking, payment, ticket, trip management | com.aedev.treep |
| Treep Partner | Operator, fleet, and assigned-driver operations | com.aedev.treep.partner |
| Treep Admin | Restricted verification, support, finance, and platform controls | Web application |
| Treep Public | Product, legal/support pages, public trip pages and share links | Web application |

The Android clients are native Kotlin and Jetpack Compose. The two web applications use React, TypeScript, and Vite and deploy to Firebase Hosting. All environments use the shared Firebase backend architecture documented here.

## Confirmed business rules

- No subscriptions, driver wallets, driver top-ups, registration/posting fees, mandatory operator payouts, or commission on manual external bookings.
- The initial configurable commission is 500 basis points. A booking snapshots the effective rule; later changes do not alter it.
- Money uses integer PHP centavos. Gateway processing costs are platform expenses and are not added as a payment-method surcharge.
- Online and manual reservations share authoritative trip inventory. MVP reserves seats for the entire trip; no segment seat reuse.
- No continuous background location tracking, iOS app, parcel delivery, dynamic pricing, or AI chatbot in the MVP.

## MVP outcome

The MVP supports verified partner onboarding, vehicles/drivers/routes, bookable trips, passenger search and location coverage validation, seat holds and online booking fees, manual bookings, manifests and boarding credentials, trip status, notifications, cancellation/refunds, basic reports, essential admin review/support, and shareable public trip links.

## Launch gates

Live booking requires payment merchant approval, owner-approved cancellation terms, verified operator and vehicle authority, privacy/legal review, production Firebase and Maps configuration, monitored billing, closed-beta evidence, and explicit owner launch approval. A feature is not complete merely because its document exists.
