# Booking, payment, and trip state machines

Status fields are separate. All transitions are server-validated, use server timestamps, record actor/reason/correlation ID, and produce append-only event/audit history. Unknown or stale transitions return a conflict and current safe state.

## Booking status

| From | To | Actor and checks | Side effects |
|---|---|---|---|
| PENDING_PAYMENT | CONFIRMED | Verified provider success; expected booking-fee amount/currency/reference; active booking and safe inventory | heldSeats decreases, confirmedOnlineSeats increases; ticket/boarding code; notification |
| PENDING_PAYMENT | EXPIRED | Expiry worker; provider session terminal unpaid/expired | Release held seats once; close booking attempt |
| PENDING_PAYMENT | CANCELLED | Passenger before confirmation or operator/platform cancellation under policy | Close checkout; release only after safe provider reconciliation; refund if a charge exists |
| CONFIRMED | PICKED_UP | Assigned driver/operator; valid trip assignment and boarding credential/status | Record pickup time/actor |
| PICKED_UP | DROPPED_OFF | Assigned driver/operator; prior pickup and valid ordered service | Record drop-off time/actor |
| DROPPED_OFF | COMPLETED | Assigned driver/operator; required service steps valid | Complete booking, allow review, aggregate/report event |
| CONFIRMED | CANCELLED | Passenger/operator/admin per policy and cutoff | Cancellation record; refund decision; release seats once if trip still bookable |
| CONFIRMED | NO_SHOW | Assigned driver/operator after the configured pickup grace period, with no valid boarding/pickup; reason/evidence recorded | Close booking, apply approved policy, release/reconcile seats only when operationally safe, audit |
| PICKED_UP / DROPPED_OFF | CANCELLED | Only explicit safety/admin correction with evidence; never routine client call | Incident/support workflow and audit; preserve prior state history |
| Any terminal state | No ordinary transition | Admin correction uses compensating record and reason; never erase history | Audit and support review |

Manual booking is created as CONFIRMED with source MANUAL and paymentStatus NOT_APPLICABLE (or separately recorded external collection status). It does not move into online checkout/payment. It may be cancelled only by its authorized operator or admin; seats release once.

## Payment status

Required online statuses: PENDING → PROCESSING → PAID or FAILED. PAID may move to REFUND_PENDING → PARTIALLY_REFUNDED or REFUNDED. Provider payment event order is not trusted as arrival order: fetch/verify provider state and apply only allowed monotonic transitions. FAILED is not overwritten by a stale event; a distinct retry is a new payment attempt under the same booking policy. For manual bookings use NOT_APPLICABLE, not a fabricated paid event.

Refund record statuses: REQUESTED → SUBMITTED → PROCESSING → SUCCEEDED or FAILED. A failed refund can be retried only after provider state is reconciled and with an idempotent new attempt. Partial refund totals cannot exceed the paid amount. The booking payment status is derived from confirmed refund outcomes, not from a client action.

## Trip status

| From | To | Authorized actor and validation |
|---|---|---|
| DRAFT | PUBLISHED | Operator scope; verified entities, valid coverage/fare/capacity, no assignment overlap |
| PUBLISHED | BOOKING_CLOSED | Operator, cutoff job, or admin; existing confirmed bookings retained |
| PUBLISHED / BOOKING_CLOSED | PICKUP_IN_PROGRESS | Assigned driver/operator; departure window and valid assignment |
| PICKUP_IN_PROGRESS | IN_TRANSIT | Assigned driver/operator; pickup operation valid |
| IN_TRANSIT | COMPLETED | Assigned driver/operator; required stop/completion checks |
| DRAFT / PUBLISHED / BOOKING_CLOSED | CANCELLED | Operator or admin with reason; prevent new sales and start affected booking/refund workflow |
| COMPLETED / CANCELLED | No ordinary transition | Corrections require explicit audited admin procedure |

## Cross-entity invariants

- CONFIRMED online booking requires PAID booking-fee state, except a specifically audited reconciliation hold while state is unresolved; it must not be shown as confirmed to the passenger during that hold.
- Booking fare, fee, commission snapshot, policy version, and source are immutable after confirmation. Correct errors with explicit cancellation/rebooking or financial adjustments.
- Trip cancellation blocks new holds before processing affected bookings. A payment/refund API call is never performed inside a Firestore transaction.
- Inventory release, confirmation, and cancellation side effects are idempotent and counted exactly once.
