# Firestore index plan

Indexes support bounded, paginated queries only. Use explicit query cursors, stable tie-breaker document IDs, and limits. Build indexes from query fixtures in the Emulator Suite and retain the generated index manifest in firebase/firestore.indexes.json when implementation begins. This planning document is the query inventory; it is not an index manifest.

## Trip search projections

Search on tripSearchIndex by pairId equality, PUBLISHED/bookable status equality, and departureAt time range. Index each supported order mode with pairId and status first and a stable final tripId/document ID:

- Departure: pairId ASC, status ASC, departureAt ASC.
- Fare: pairId ASC, status ASC, baseFareMinor ASC, departureAt ASC.
- Availability: pairId ASC, status ASC, availableSeats DESC, departureAt ASC.
- Rating: pairId ASC, status ASC, ratingAverage DESC, departureAt ASC; only actual moderated reviews contribute.
- Date/time filter plus seats: pairId ASC, status ASC, departureAt ASC, availableSeats ASC where the query engine requires a composite index. Re-check Firestore’s inequality/order constraints when this query is implemented.

Availability is a projection and can lag. Search results are advisory; createBookingHold revalidates live trip capacity and eligibility transactionally. Filters on service flags should be represented as bounded discrete query modes or applied within a capped page. Do not build arbitrary unbounded filter combinations.

## Partner and operations

- trips: operatorId ASC, departureAt ASC, status ASC.
- trips: driverId ASC, departureAt ASC, status ASC for assigned-driver schedule checks.
- trips: vehicleId ASC, departureAt ASC, status ASC for overlap checks.
- bookings: passengerId ASC, departureAt ASC, bookingStatus ASC.
- bookings: operatorId ASC, departureAt ASC, bookingStatus ASC.
- bookings: tripId ASC, createdAt ASC, bookingStatus ASC for manifest ordering.
- bookings: driverId/assignedTrip scope only if denormalized for authorized manifests; otherwise derive through assigned trip IDs.
- seatHolds: tripId ASC, holdStatus ASC, expiresAt ASC for expiry/reconciliation workers.

## Payment, review and admin

- payments: paymentStatus ASC, updatedAt ASC.
- refunds: refundStatus ASC, updatedAt ASC; bookingId ASC, createdAt DESC.
- paymentEvents: processedStatus ASC, receivedAt ASC.
- verificationRequests: status ASC, submittedAt ASC; assignedReviewerId ASC, status ASC, submittedAt ASC.
- supportTickets: status ASC, priority DESC, updatedAt ASC; assignedStaffId ASC, status ASC, updatedAt ASC; requesterUid ASC, createdAt DESC.
- notifications: recipientUid ASC, createdAt DESC; recipientUid ASC, isRead ASC, createdAt DESC.
- reviews: operatorId ASC, moderationStatus ASC, createdAt DESC.
- commissionRules: active ASC, effectiveFrom ASC, priority DESC.
- auditLogs: targetType ASC, targetId ASC, eventAt DESC; actorUid ASC, eventAt DESC.
- dailyMetrics uses date document IDs and does not need collection scans.

## Query controls

Use composite indexes only for observed product queries. Exempt large maps, descriptions, private documents, event payload digests, and fields never queried from automatic indexing when safe. Review index storage and write amplification in cost analysis. Every new query must document security-rule compatibility and a bounded page size. Do not read an entire collection to compute a dashboard or route match.
