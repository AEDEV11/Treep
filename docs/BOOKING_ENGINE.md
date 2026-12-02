# Booking engine

## Authority and sequence

Only Cloud Functions may create or change a booking, hold, payment state, or trip inventory. Clients submit intent and display the server result. The trip document is the inventory serialization point for the MVP; all online and manual seat requests transact against it.

1. Passenger selects a published trip and a supported ordered route pair.
2. createBookingHold authenticates the passenger and validates trip state/cutoff, route pair, coverage, party size, fare, current commission rule, and available seats.
3. One Firestore transaction reserves seats and creates a pending booking plus hold, with immutable fare/commission/policy snapshots and an idempotency record.
4. createPaymentCheckout stores a payment-attempt intent, then calls the provider outside Firestore transaction callbacks. Repeated calls reuse the current active session rather than creating concurrent charge paths.
5. A signed webhook or reconciliation result is verified against booking reference, expected booking-fee amount, PHP currency, merchant/environment, provider payment status, and session ID.
6. A Firestore transaction converts held seats to confirmed online seats and sets the booking/payment statuses once. Generate a unique booking reference and one-time boarding credential; emit a durable notification task.
7. Operators use a separate manual-booking operation that competes for the same inventory and records source MANUAL with no online Treep fee.

## Inventory

For trip capacity C, maintain nonnegative counters A=available, H=held, O=confirmed online, M=manual confirmed, with C=A+H+O+M. Each transaction validates C, party size, eligibility, and counters; updates all affected fields and the booking/hold record atomically. No client writes these values. A reconciliation job compares active holds and bookings to counters and alerts before corrective writes.

No seat reuse across intermediate route segments. Capacity is reserved for the whole trip until completion/cancellation under approved rules. Vehicle capacity is capped at the verified approved passenger limit. Vehicle and driver assignment overlap checks are serialized through transactionally updated schedule reservation records or a deterministic assignment lock; validate time intervals including configured turnaround buffer before publish.

## Holds and external checkout

The initial 10-minute setting is a soft reservation deadline, configurable by the server. At expiry, a worker first queries/expires the provider session. A provider state that is paid confirms the booking if capacity is still safe; terminal unpaid/expired permits one-time seat release. A pending/processing payment cannot release seats until reconciled. An expired hold never proves a payment failed.

For PayMongo, Checkout Sessions do not expire automatically; expiring cancels the Payment Intent, but the expiry API rejects a paid or ongoing payment. Record successful expiry from the API response; handle errors by retrieving current state, waiting/reconciling, and do not create a replacement checkout until the old one is confirmed expired. A QR code expiry alone does not expire the whole checkout. [Checkout lifecycle](https://docs.paymongo.com/docs/payment-channels-key-concepts)

Late paid event after seat release: re-read provider status and trip inventory in a transaction. If a safe seat can still be confirmed, do so. If not, create a full appropriate refund workflow and flag support; never overbook to preserve a payment. Duplicate/reordered events are recorded and reconciled monotonically.

## Fare and commission

For party size n and fare per passenger F centavos, totalFare = n×F. Select one effective commission rule and snapshot rate r in basis points. Calculate bookingFee = floor((totalFare×r + 5,000)/10,000), i.e. integer half-up rounding for a 10,000 basis-point denominator. remainingFare = totalFare - bookingFee. Guard overflow and configured bounds. Gateway processing expense is accounted separately from gross platform commission; do not pass it on as a checkout surcharge. Manual bookings have no Treep fee.

## Idempotency and failure recovery

Require an unpredictable client idempotency key for booking, checkout, manual booking, cancellation, and refund requests. Persist a scoped key/hash and request fingerprint. A replay with identical parameters returns the original result; key reuse with different parameters returns a conflict. Store provider event IDs uniquely. Durable task/outbox records bridge Firestore commits and FCM/provider calls. Scheduled workers use bounded pages, leases, retry backoff, attempt counts, and dead-letter/manual review for exhausted cases.

## Boarding and trip completion

Use a random, one-time, high-entropy credential or signed opaque token bound to booking/trip, store only a hash, and verify only through an assigned-driver operation. Offline manifests may be read from a prior authorized sync, but offline scans/status do not become authoritative until server validation. No offline action can create, confirm, refund, or change inventory.
