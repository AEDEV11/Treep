# Screen specifications

Every screen supports loading, empty, error/retry, and appropriate offline/stale states. Route/date/price truth comes from server data; never use fixture values in production.

## Treep passenger app

| Screen | Required content and actions |
|---|---|
| Splash/initialization | Brand mark, config/session loading, recoverable network/config error. |
| Onboarding | Optional value proposition and permission rationale; skip available. |
| Sign in/register | Phone OTP, supported Google sign-in, account linking, terms/privacy acceptance, profile completion, duplicate-account recovery. |
| Home | Greeting, origin/destination locality pickers, travel date, passenger count, search; upcoming booking/recent searches only when actual data exists. |
| Location search | Places suggestions and canonical locality, current location after consent, map/manual address, barangay/municipality/province, landmark and instructions, save address, service coverage validation. |
| Search results | Paginated trip cards, real operator verification, vehicle, time/pickup window, stop pair, seats, fare/booking fee, genuine rating; sort/filter by price, departure, seats, rating, service. |
| Trip details | Operator, approved vehicle photos/type/capacity, ordered route and service areas, fare/cancellation, baggage, amenities, verified reviews, select action. |
| Passenger details | Party size, names/contact as required, travel/baggage instructions; minimum collection. |
| Checkout | Trip, passenger count, pickup/drop-off, fare breakdown, booking fee, direct-pay balance, policy version/text, soft hold expiry, explicit confirm. |
| Payment handoff/status | Hosted checkout launch, GCash deep-link return handling, pending verification, failure and safe retry; never infer PAID from redirect. |
| Confirmation/ticket | Unique reference, verified trip details, passenger subset, pickup instructions, operator contact, fee/balance breakdown, one-time boarding code/QR, status. |
| My bookings | Upcoming/in-progress/completed/cancelled tabs, status and payment/refund label, details, cancellation/support/review actions by eligibility. |
| Booking details | Ticket, status history, policy, safe operator contact, cancel/request support, refund state/timing caveat, submit one review after completion. |
| Notifications | Read/unread list with authenticated deep links and preferences respected. |
| Profile/settings | Profile, saved addresses, locale and language, notification preferences, legal pages, help, deletion request, logout. |

Bottom navigation: Home, My Bookings, Notifications, Profile.

## Treep Partner app

| Screen | Required content and actions |
|---|---|
| Partner sign-in/account type | Independent driver, fleet operator, assigned driver; account linking and role-safe routing. |
| Onboarding/verification | Person/business/contact, role-appropriate license/vehicle/insurance/authority files and expiry dates; draft, submitted, review, more-info, approved, rejected, suspended, expired states. |
| Dashboard | Today/upcoming trips, confirmed passengers, seats, pickup tasks, completed count, estimated direct fare balance, Treep fee deductions, alerts. No driver wallet. |
| Vehicles | Registration, make/model, plate, approved capacity, amenities/luggage, photos, active and verification status, assigned drivers. |
| Drivers/membership | Invite, verify status, vehicle/trip assignment, scopes, suspend/remove membership with confirmation and audit. |
| Routes/service areas | Ordered stops, pickup/drop-off locality coverage, fare matrix, duration, restrictions, baggage and amenities. Validate stop order. |
| Trip list/detail | Status tabs, schedule, cutoff, vehicle/driver assignments, seats by category, publication state, allowed edits, duplicate/cancel. |
| Trip create/edit/recurrence | Route, local departure time, vehicle/driver, approved capacity, fare, cutoff, service conditions; conflict and confirmed-booking protections before publish. |
| Bookings/manual booking | Treep-paid booking vs external manual source, seat count, reference, pickup/drop-off, contact needed for operation, fee payment status and direct balance. Manual flow has no commission. |
| Manifest/boarding | Assigned trip only; passenger list, pickup/drop-off sequence, contact, boarding status, remaining fare, one-time scan/code check. |
| Trip operations | Preparing, pickup, in transit, drop-off, complete, cancel, incident; only server-confirmed transitions. Offline mode is read-only for a previously authorized manifest. |
| Earnings/reports | Gross fares, Treep booking fees, estimated direct fare balances, manual fares, completed trips; clearly distinguish estimates from collected cash. No wallet or withdrawal. |
| More/support | Account, membership, notification settings, help, policies, support, logout. |

Bottom navigation: Dashboard, Trips, Bookings, Earnings, More.

## Treep Admin web

Responsive restricted console with sidebar: Overview, Operators, Drivers, Vehicles, Verification, Passengers, Trips, Bookings, Payments, Refunds, Commission, Locations, Promotions, Support, Reports, Audit Logs, Settings. Overview uses real aggregates and definitions. Detail views show permission scope, timestamps, status history, audit trail, and only necessary PII. Sensitive actions require confirmation/reason and server authorization. Financial exports are scoped and audited.

## Public website

Responsive home/product page, passenger/partner information, app download links, real public trip details and shareable booking deep links, Privacy, Terms, operator/passenger agreements as approved, cancellation/refund policy, account deletion instructions, and contact/support. Do not expose booking IDs, exact addresses, manifest, private documents, or unapproved claims. Provide a clear unavailable/expired trip page.
