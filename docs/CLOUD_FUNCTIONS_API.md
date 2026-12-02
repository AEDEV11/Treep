# Cloud Functions API

## Contract conventions

Use callable Functions v2 for authenticated app/admin commands and HTTPS Functions v2 for payment webhooks. Scheduled and task workers use service identity and have no client principal. Requests are versioned, strongly validated, size-limited, and contain an idempotency key for financial/inventory mutations. Responses return a stable resource ID, status/version, server timestamp, and safe display data. Errors use a stable code, user-safe message, retryability flag, and correlation ID; never include secrets or sensitive provider payloads.

Every function authorizes against Firebase Auth plus server-managed platform role or active operator membership/scope. Every function writes structured logs with correlation ID, actor, action, target IDs, outcome and duration. Logs exclude OTP, secret, exact address, identity image, and full payment payload. Apply per-UID/IP rate limits where public or high-risk. No provider call occurs inside a Firestore transaction callback.

## Function catalogue

| Function | Principal / authorization | Request → response | Transaction, idempotency, and side effects |
|---|---|---|---|
| createUserProfile | Authenticated UID; self only or auth-create trigger | allowlisted profile/consent → profile ID/version | Create-if-absent; UID is idempotency key. No client role assignment. |
| updateUserProfile | Authenticated owner | allowlisted changed profile/preferences → current version | Validate field ownership; version check; audit consent changes. |
| requestAccountDeletion | Authenticated owner; recent reauthentication for sensitive session | reason/confirmation → request status | Idempotent request; schedule deletion/anonymization under approved retention policy; notify. |
| inviteOperatorMember | Active operator owner/admin with invite scope | operator, email/phone, role/scopes, expiry → invitation ID | Transactional unique pending invitation; idempotency key; send expiring invite. |
| acceptOperatorInvitation | Authenticated invitee, verified matching contact | invitation token → membership ID/role | Consume token once; create membership and audit event atomically. |
| revokeOperatorMembership | Operator owner/admin with member-management scope | membership ID/reason → revoked status | Revoke atomically; invalidate access; audit. |
| createVerificationRequest | Authenticated applicant; subject ownership | subject type/ID → draft request ID | Create draft; request ID idempotency; no approval. |
| submitVerification | Applicant for own subject/operator | request ID, document metadata/storage refs, attestations → submitted status | Validate checklist and private file refs; transaction status change; audit. |
| reviewVerification | Assigned verification staff or super admin | request ID, notes/additional-info checklist → updated status | Transaction with assigned case/status version; audit every decision. |
| approveVerification | Assigned staff permission per policy; separation of duties where configured | request ID/reason → approved version | Atomic status, eligibility projection and audit; idempotent decision key. |
| rejectVerification | Assigned staff permission | request ID/reason → rejected status | Atomic transition and notification; reason required; audit. |
| suspendOperator | Super admin or explicit safety permission | operator ID, reason/evidence → suspended status | Atomically suspend publishing/booking policy, notify, audit; no silent edits. |
| checkExpiredDocuments | Scheduler/service identity | cutoff time → counts and run ID | Query bounded due docs; mark expired; idempotent per document/version; alert owners. |
| createTrip | Active operator member with trip scope | route/vehicle/driver/date/time/fares/capacity → trip ID/version | Validate eligibility/overlap and inventory in transaction; idempotent request. |
| updateTrip | Authorized operator member | trip ID, allowed patch, expected version → updated trip | Reject retroactive confirmed fare/material changes; transaction and audit. |
| publishTrip | Authorized member; operator/vehicle/driver approved | trip ID/version → public status | Validate complete route, coverage, fare, seats, verification, overlap; write search projections atomically or via durable outbox. |
| pauseTripBookings | Authorized operator member | trip ID/reason → closed-to-new-bookings status | Versioned transition; existing confirmed bookings retained; audit/notify if needed. |
| cancelTrip | Authorized operator or admin safety role | trip ID/reason → cancellation/refund work summary | Close holds/new sales; transition all affected bookings through queued idempotent refund workflow; inventory reconciliation and audit. |
| generateRecurringTrips | Scheduler or operator with schedule scope | template ID/date range/key → generated IDs/count | Deterministic template+departure IDs prevent duplicates; validate assignment conflicts. |
| updateTripSearchIndex | Trigger/service identity | trip ID/version → projection version | Idempotent projection; publish only approved public fields; remove/unpublish stale entries. |
| searchTrips (added) | Public or authenticated; bounded input | pair/date/passenger count/filters/sort/page cursor → safe page/cursor | Indexed query only; cap page; no PII; availability is advisory. |
| createBookingHold | Authenticated passenger; own request | trip/pair/passenger count/addresses/idempotency key → hold ID, booking ID, authoritative fee, expiry | Firestore transaction validates trip, coverage, fare, limits and inventory; atomically increments held seats and writes hold/booking. |
| createPaymentCheckout | Authenticated booking owner; booking still payable | booking ID/idempotency key → provider, session ref, hosted URL, expiry/status | Create durable attempt before external call; call provider outside txn; persist result; reuse active attempt on retry. |
| getBookingStatus | Passenger owner, scoped operator/driver, or authorized support/admin | booking ID → safe status/payment/refund/ticket view | Read only; redact fields by role. |
| expireBookingHold | Scheduler/Task service; internal authenticated call | hold ID/expected version → expiry/reconcile result | Query provider before release; expire checkout where safe; transaction releases seats exactly once only after payment terminal/session expired. |
| addManualBooking | Authorized operator member with booking scope | trip, party size, passenger/contact/locations, source note, idempotency key → booking ref | Transaction competes with online holds against same inventory; source MANUAL, no Treep fee, audit actor. |
| cancelManualBooking | Booking owner/operator scope | booking ID/reason → cancelled status | Transaction releases seats once; no provider refund; audit. |
| cancelBooking | Passenger owner, operator-authorized cancellation, or admin | booking ID/reason → cancellation and refund state | Evaluate snapshotted policy/version; release seats safely; create idempotent refund work. |
| verifyBoardingCode | Assigned driver/operator staff for active trip | trip ID, one-time code → boarding result | Hash/constant-time validation, scope/time/status check, consume once; audit. |
| markPassengerPickedUp | Assigned driver or authorized operator | booking/trip ID, status version → updated booking | Validate allowed transition and trip assignment; transaction, server time, notification. |
| markPassengerDroppedOff | Assigned driver or authorized operator | booking/trip ID, status version → updated booking | Validate pickup/route order and transition; transaction and event. |
| completeBooking | Assigned driver/operator, or automated policy job | booking ID/version → completed result | Check required state and completion evidence; idempotent completion, review eligibility, ledger/report event. |
| paymentWebhook | Provider HTTPS caller, authenticated by raw-body signature | provider event → 2xx receipt/correlation ID | Verify signature, merchant, mode, amount, currency, reference/status; deduplicate event; persist first, then transactionally reconcile. |
| reconcilePendingPayments | Scheduler/Task service | time window/batch cursor → counts and exceptions | Provider API reconciliation with bounded batches; idempotent state update; alert unresolved late/duplicate payments. |
| initiateRefund | Authorized cancellation/support/finance function | booking/payment, amount/reason, policy decision, idempotency key → refund ID/state | Create refund record/outbox transaction first; provider API outside transaction; persist provider ref; never claim complete until provider state confirms. |
| reconcileRefunds | Scheduler/Task service | batch cursor → state counts/exceptions | Query provider for pending refunds; idempotent update, ledger reversal/expense entries, notifications. |
| sendBookingConfirmation | Internal event/task service | booking ID/event version → delivery counts | Idempotent per event/device; generic payload and authenticated deep link. |
| sendTripReminder | Scheduler/service identity | trip/time window/page cursor → delivery counts | Idempotent reminder key; respect preferences and current status. |
| sendCancellationNotification | Internal service | booking/trip/event ID → delivery counts | Idempotent; no sensitive address/payment data in push. |
| sendRefundNotification | Internal service | refund ID/version → delivery counts | Notify only on meaningful state change; deep link fetch. |
| sendPickupUpdate | Authorized trip operation event | trip/booking/status version → delivery counts | Recipient scope check; safe, minimal payload. |
| updateCommissionSettings | Super admin with finance config permission | rate/scope/effective dates/reason → rule ID/version | Validate non-overlap/priority, transaction and audit; no existing booking mutation. |
| createPromotion | Super admin with promotion permission | eligibility, rate, dates, limits → promotion/rule ID | Validate caps/eligibility; transactional creation and audit. |
| resolveSupportTicket | Assigned support staff or super admin | ticket ID, status/resolution note → updated ticket | Scope and valid transition check; audit PII-safe notes. |
| generateDailyMetrics | Scheduler/service identity | date range/run ID → metrics versions | Bounded idempotent aggregation; not a substitute for ledger and no sensitive raw export. |
| generateFinancialReports | Finance admin | time range/filters → report job ID/signed export reference | Authorization, immutable-source query, audit, expiring export link. |

## Webhook-specific response

Return 2xx only after a valid event is durably recorded for processing. Invalid signatures receive 4xx and are never processed. A duplicate valid event returns 2xx with the original event result. If downstream reconciliation is pending, enqueue a durable task before acknowledging.
