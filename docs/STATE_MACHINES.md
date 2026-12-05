# Identity, verification, booking, payment, and trip state machines

The identity and verification machines below are implemented for Phase 2. The Phase 3 trip scheduling module implements draft editing, publication and cancellation before departure for trips without seat allocations. The remaining trip transitions and the booking and payment workflows below describe future work. Status fields are separate. Server-controlled transitions use server timestamps and append-only event/audit history. Unknown or stale transitions are rejected.

## Authentication and account session — implemented

`IdentitySessionManager` observes Firebase Auth state and resolves profile, consent and latest verification status without an arbitrary splash delay. Explicit client states are INITIALIZING, UNAUTHENTICATED, AUTHENTICATED, PROFILE_INCOMPLETE, PROFILE_COMPLETE, VERIFICATION_REQUIRED, VERIFICATION_PENDING, VERIFICATION_APPROVED, VERIFICATION_REJECTED, ACCOUNT_SUSPENDED and RECOVERABLE_ERROR. A missing Firebase environment produces a recoverable unavailable state; it does not fall back to another environment. Sign-out clears Firebase session and returns to UNAUTHENTICATED.

Profile precedence: suspended account → ACCOUNT_SUSPENDED; absent/incomplete profile or missing current policy consent → PROFILE_INCOMPLETE; complete profile without a partner application, DRAFT or EXPIRED → VERIFICATION_REQUIRED when the Partner flow asks for status, otherwise PROFILE_COMPLETE; SUBMITTED/UNDER_REVIEW → VERIFICATION_PENDING; APPROVED → VERIFICATION_APPROVED; REJECTED/ADDITIONAL_INFORMATION_REQUIRED → VERIFICATION_REJECTED with specific status and review message retained in `latestVerification`.

## Account and consent — implemented

| Event | Guard | Result |
|---|---|---|
| First Firebase Auth sign-in | Auth provider succeeds | `ensureUserProfile` idempotently initializes same-UID private/public projections and server timestamps; session remains incomplete until name and current policy acceptance are complete. |
| Complete/update profile | Active UID; allowlisted name and `en`/`fil` language | Callable updates canonical profile and public projection; role, account/verification status and timestamps are protected. |
| Accept Terms and Privacy | Submitted version IDs equal currently configured versions | Callable writes two immutable/versioned consent records and marks completion when required fields exist. |
| Request account deletion | Own active account; confirmation; Auth token has `auth_time` within 10 minutes | Idempotent `REQUESTED` record and audit event. Does not delete Auth, deactivate or erase records. |
| Suspend partner operator | Super admin; an allowed verification transition; reason supplied | Operator and verification request become SUSPENDED and history/audit are appended. This does not suspend the user's Passenger account or Firebase Auth identity. |

## Partner application and document revision — implemented

Partner type is INDEPENDENT_DRIVER or FLEET_OPERATOR for self-service onboarding. ASSIGNED_DRIVER is invitation-only and cannot be selected to self-join. One applicant pointer prevents duplicate active requests; `createVerificationDraft` additionally hashes an idempotency key. A new request records a configured requirements version. Applicant updates only allowlisted fields while draft or information-requested; reopening an eligible rejected/expired/additional-information application starts a higher revision and clears the prior review assignment/reason. Documents get new opaque IDs and paths for every replacement; old revisions remain traceable.

Submission requires current complete profile/consent, verified phone matching onboarding, required personal/address fields, operator details for a fleet, accepted declaration, and every current checklist category uploaded for the active revision. Concurrent/repeated submission preserves a single submitted result. The reviewer action and server-controlled status sequence are:

| From | To | Authorized actor and required information |
|---|---|---|
| DRAFT | SUBMITTED | Applicant; current checklist, complete data, declarations and documents. |
| DRAFT | EXPIRED | Emulator-only expiry test callable; production scheduled expiry is not deployed. |
| SUBMITTED | UNDER_REVIEW | Verification staff or super admin; assign to self; cannot take a case already assigned elsewhere. |
| SUBMITTED | EXPIRED | Emulator-only expiry test callable. |
| UNDER_REVIEW | ADDITIONAL_INFORMATION_REQUIRED | Assigned reviewer or super admin; non-empty information request and audit event. |
| UNDER_REVIEW | APPROVED | Assigned reviewer or super admin; required reason; activate operator and create owner membership. This approves only the operator. |
| UNDER_REVIEW | REJECTED | Assigned reviewer or super admin; required reason; partner may create an eligible new revision. |
| UNDER_REVIEW | SUSPENDED | Super admin; required reason. |
| UNDER_REVIEW | EXPIRED | Emulator-only expiry test callable. |
| ADDITIONAL_INFORMATION_REQUIRED | DRAFT | Applicant begins a new revision; prior reviewer assignment and request reason are cleared, history retained. |
| ADDITIONAL_INFORMATION_REQUIRED | SUBMITTED | Applicant may submit the current revision after requirements are met. |
| REJECTED | DRAFT | Applicant starts a new eligible revision. |
| APPROVED | SUSPENDED | Super admin with reason. |
| APPROVED | EXPIRED | Emulator-only expiry test callable if policy later enables it; expiry is not a live process. |
| EXPIRED | DRAFT | Applicant begins a new revision. |
| SUSPENDED | — | Terminal in the current state machine; reinstatement policy/workflow is unresolved. |

Functions validate transitions in a transaction, update operator status consistently, use server timestamps and append revisioned verification events/audits. Partners never mutate review state and cannot approve their own application. An assigned driver requires a short-lived, single-use invitation to a verified contact; expiry, reuse, unapproved operator and contact mismatch are rejected. Owner revocation changes the membership source record.

## Later phases (design only)

The booking, payment, and trip state machines below preserve the approved future product design. None of their associated collections, endpoints, screens, or operational workflows are implemented in Phase 2.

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
