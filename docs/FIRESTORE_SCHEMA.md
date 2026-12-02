# Firestore schema

## Conventions and invariants

All document IDs are immutable opaque IDs unless a deterministic ID is specified. Store timestamps as Firestore Timestamp in UTC; business schedules are interpreted in Asia/Manila. Store money as integer centavos with currency PHP and rates as basis points. Do not store monetary values as floating point. Use server timestamps for authoritative events. References are IDs, not growing embedded objects.

Private passenger and partner data is separated from public trip projections. No unbounded arrays. Route stops and fare bands are bounded at route creation; travellers, audit entries, payment events, notifications, ledger lines, and reviews are separate documents/subcollections. Retention periods are marked pending privacy/legal schedule.

Inventory invariant for every trip: totalSeats = availableSeats + heldSeats + confirmedOnlineSeats + manualBookedSeats. The four inventory values and trip publication state are server-authoritative. Confirmed bookings snapshot fare, fee, commission basis points, currency, provider/payment reference, route pair, cancellation policy version, and all relevant user/partner IDs.

## Collections

| Collection / ID | Purpose and key fields | Access and mutation |
|---|---|---|
| users/{uid} | Auth-linked profile: display name, phone/email verification, locale, consent versions/timestamps, created/updated/deletion state. | Owner reads/updates allowlisted profile/preferences. Server creates; admin functions only read support fields. |
| operators/{operatorId} | Legal/business profile, display profile, contact, verification and suspension status, service settings. | Public projection only for approved fields; members read their operator; server/admin owns status and finance. |
| operatorMembers/{operatorId_uid} | Operator ID, UID, membership role, scopes, invitation/status, created/revoked timestamps. | Member reads own membership; operator owner/admin functions manage; client cannot grant roles. |
| drivers/{driverId} | UID link, operator ID, driver profile, license verification/expiry state, active status. | Driver and authorized operator read operational fields; review staff see verification metadata; documents stay private. |
| vehicles/{vehicleId} | Operator ID, make/model, plate, capacity, amenities, luggage, photos, active/verification states. | Operator members read/write through functions; public search gets safe vehicle summary only. Capacity/approval server-controlled. |
| locations/{locationId} | Canonical Philippine geography: stable provider/government code where available, name, type, parent IDs, centroid, active flag. | Public read; platform-controlled write. User-entered exact addresses are not canonical location records. |
| serviceAreas/{areaId} | Operator ID, locality IDs, supported pickup/drop-off types, optional coverage geometry/ref, active state. | Public safe coverage read; operator functions edit; booking server validates coverage. |
| routes/{routeId} | Operator ID, ordered stops with locality IDs, pickup/drop-off eligibility, fare matrix, duration, baggage/policy/amenity refs, active state. | Public safe route read when attached to a published trip; operator functions own edits. |
| routePairs/{pairId} | Deterministic pair projection: route ID, pickup and drop-off stop indexes/locality IDs, service-area refs, fare rule, active flag. Pair exists only where pickup precedes drop-off. | Public read of active pairs; server/operator functions maintain. |
| tripTemplates/{templateId} | Operator route, vehicle/driver defaults, recurrence rule, local departure time, date bounds, cutoff, fare rule, active state. | Operator members through functions; generated trips are separate immutable instances. |
| trips/{tripId} | Operator, route, vehicle, assigned driver, departureAt UTC, local timezone, capacity/inventory counters, fare snapshot, booking cutoff, status, service flags, publishedAt/version. | Public reads only safe published fields; authorized members read full ops fields. All inventory/status writes through functions. |
| tripSearchIndex/{tripId_pairId} | Public denormalized trip/pair projection: pairId, tripId, date, departureAt, fare, availability snapshot, operator/vehicle summary, rating aggregate if real, service flags, status, version. No PII. | Public read only while published/bookable; server projection writes. Never booking authority. |
| bookings/{bookingId} | Unique reference, passenger UID, operator/trip/route/pair IDs, TREEP or MANUAL source, party size, fare/commission/fee/balance snapshots, pickup/drop-off private structured address, policy version, booking/payment/refund status, creation/cancellation timestamps. | Passenger reads own; authorized operator/assigned driver reads only needed trip manifest fields; admin functions by scope. State/finance fields server-only. |
| bookings/{bookingId}/travellers/{travellerId} | Required passenger names and only operationally necessary contact/accessibility/travel fields; parent booking ID. | Passenger and authorized manifest roles only; no public queries. Delete/anonymize under approved retention rules. |
| seatHolds/{holdId} | Trip/booking/passenger IDs, seats, idempotency key hash, state, created/expiry/last reconciliation times, provider session ref. | Passenger can read own status; server only mutates. TTL may clean terminal records after retention, never releases inventory. |
| payments/{paymentId} | Booking ID, provider, provider checkout/payment refs, expected and received centavos, currency, status, created/updated/paid timestamps, provider fee/net if supplied. | Passenger reads own summarized status; finance/admin functions read full; server only writes. |
| paymentEvents/{provider_event_id} | Provider/event ID, signature validation result, received/processed times, payment/booking refs, event type, safe payload digest and reconciliation outcome. | Server-only; immutable event history, redact payload secrets/PII. |
| refunds/{refundId} | Payment/booking IDs, requested amount, reason, policy decision, initiator, provider refund ref, status, timestamps, history ref. | Passenger reads own state; operator/admin scoped view; server only changes status/amount. |
| financialLedger/{entryId} | Immutable double-entry-style signed centavo amount, currency, account code, booking/payment/refund reference, category, event time, source ID, reversal reference. | Admin finance read by permission; append-only server writes; corrections are compensating entries. |
| reviews/{reviewId} | Passenger, booking, trip/operator IDs, rating, text/moderation status, timestamps. One review per eligible completed booking. | Public sees moderated published review only; author reads own; server validates booking eligibility. |
| notifications/{notificationId} | Recipient UID, type, related opaque IDs, locale, created/read/expiry timestamps, safe generic text key. | Recipient reads/updates read state only; server creates. Avoid exact address and payment detail payloads. |
| verificationRequests/{requestId} | Subject/operator/driver/vehicle IDs, submitted checklist and private Storage paths, status, reviewer, decision/reason, document expiry dates, timestamps. | Applicant sees own status; assigned verification staff and super admin review. Client cannot approve. |
| supportTickets/{ticketId} | Requester, booking/operator refs, category, priority, assigned staff, status, redacted notes, timestamps. Messages stored as bounded subcollection. | Requester reads own; scoped support staff read assigned/queue; only authorized functions change status/assignment. |
| platformSettings/{key} | Versioned non-secret config: locale defaults, booking hold policy, feature flags, support policy refs. | Public-safe settings only from explicitly allowlisted documents; admin write via audited function. Never store secrets. |
| commissionRules/{ruleId} | Rate basis points, scope, effective start/end, priority, promotion ref, createdBy, immutable version/status. | Public read not required; admin finance configuration only. Booking function selects and snapshots. |
| auditLogs/{eventId} | Actor, role/scope, action, target, before/after digest, reason, correlation ID, event time. | Append-only server write; restricted auditor/admin read. No client write/delete. |
| deviceTokens/{tokenId} | UID, app type, device ID, FCM token, enabled, locale, updatedAt. | User can register/remove own token through callable function; never public. Clean invalid tokens. |
| dailyMetrics/{yyyyMMdd} | Aggregated counts and centavo totals by day, definitions/version, generatedAt. | Admin/report roles read; scheduled aggregation writes. No direct transaction ledger substitute. |

## Important document shapes

Trip documents hold the inventory counters above, route/vehicle/driver IDs, departureAt, total fare configuration, status, booking cutoff, published version, and server timestamps. Booking documents hold the complete immutable fare calculation and explicit status fields. Passenger-identifying data and addresses are available only through protected booking/manifest rules.

## Retention and deletion

Retention duration is not yet set. Before production, counsel and the owner must approve schedules for identity and verification files, exact pickup/drop-off data, support records, payment events, ledger/audit evidence, and account deletion. Preserve legally required financial/audit evidence while deleting or anonymizing data no longer needed for transport or legal purposes. Never let account deletion erase the audit trail or alter immutable financial history.
