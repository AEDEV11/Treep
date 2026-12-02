# Product requirements

**Audience:** passengers, independent drivers, fleet operators, assigned drivers, support, verification, and platform administrators. Currency is PHP; travel schedules display Asia/Manila time. Launch languages are English and Filipino.

## MVP requirements

| ID | Requirement | Acceptance summary |
|---|---|---|
| PR-01 | Passenger identity | Browse public trips without login; authenticate and accept current terms/privacy before booking. Link phone and Google identity where supported; avoid duplicate identities. |
| PR-02 | Partner eligibility | Partner onboarding collects only relevant identity, operator, driver, vehicle, and authority documents. Only approved, active entities can publish. |
| PR-03 | Service catalog | Operators define ordered route stops, service areas, fare matrix, vehicle, capacity, schedule, and booking cutoff. Do not overstate availability or ratings. |
| PR-04 | Search | Search canonical origin/destination, date, and passenger count. A trip matches an ordered pickup/drop-off pair it serves; filters and sorting use indexed, paginated results. |
| PR-05 | Location coverage | Address includes structured locality, landmark/instructions, coordinates, and source. Validate selected pickup and drop-off against published operator coverage before checkout. |
| PR-06 | Booking and price | Show full fare, online booking fee, balance payable directly, passenger count, policy, and hold timer before confirmation. Server validates and snapshots fare/commission. |
| PR-07 | Inventory | Online holds, confirmed online seats, and manual bookings update one authoritative inventory atomically; capacity cannot go negative or be exceeded. |
| PR-08 | Payment | Hosted payment is initiated only by trusted backend code. Confirmation comes from verified provider events/reconciliation, never a client redirect. Retry and duplicate events are safe. |
| PR-09 | Trip operations | Partners see authorized manifests and perform allowed boarding, pickup, transit, drop-off, completion, cancellation, and incident transitions. |
| PR-10 | Support and finance | Admin can review verification, bookings, payment/refund states, support cases, commission history, aggregate reports, and append-only audit history. |
| PR-11 | Privacy controls | Users can view policy, update preferences, request account deletion, and contact support. Sensitive documents and exact addresses are private. |
| PR-12 | Share and public info | Public trip pages expose only approved trip details and provide app links, support, policy, and account deletion information. |

## MVP exclusions

No iOS, live continuous GPS, route optimization, segment inventory, parcel delivery, loyalty/referral programs, AI chat, dynamic prices, subscription billing, driver wallet, payout automation, or fabricated demo availability/ratings. Keep data boundaries extensible for later additions.

## Product rules requiring configuration

Commission defaults to 500 basis points, configurable with effective dates and history. The proposed cancellation schedule in the master specification is a development default only. It must remain configurable and must not ship as a legal promise until owner and counsel approve it. Operator cancellation and validated operator-caused failure default to full booking-fee refund subject to policy approval.

## Success measures

Track actual search-to-booking conversion, hold expiry, payment success/failure, cancellations/refunds, operator fulfillment, support resolution, and repeat use. Establish numerical targets after pilot baselines; do not seed public dashboards with invented metrics.
