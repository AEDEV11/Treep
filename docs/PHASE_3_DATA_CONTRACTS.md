# Phase 3 operational data contracts

Treep uses native Partner and Passenger apps and the existing Super Admin web app. The local Firebase suite runs under `demo-treep` with Standard Native Firestore. The existing development inventory is recorded in [Firebase setup](FIREBASE_SETUP.md). Operations use callable Functions with the existing App Check policy. Firestore denies direct client access to operation documents. The Admin SDK bypasses those rules, so callable transactions must verify the actor and scope before reading or writing operational rows.

## Implemented vehicle contract

| Path | Contract | Authority |
|---|---|---|
| `operators/{operatorId}/vehicles/{plate}` | Canonical uppercase plate without spaces or hyphens, vehicle label, passenger seat capacity, ACTIVE or INACTIVE status, revision and server timestamps and actor. Plate is immutable within the registration. | An active account owning an approved, active operator with a matching active OWNER or INDEPENDENT_DRIVER membership. Each read or write checks the current records. |
| `auditLogs/{eventId}` | Vehicle registration or update, operator and target IDs, actor role and UID, and server time. | Created with the mutation. Existing Super Admin read permission applies. |

`listOperatorVehicles` accepts an operator ID and optional cursor. The response returns up to 25 vehicles ordered by plate and a cursor for the next page. `saveOperatorVehicle` creates at revision zero and updates at the current revision. A retry of the immediately previous successful request returns the existing revision if the values match. A competing edit with different values fails. Inactive vehicles remain available as historical references. Canonical plate uniqueness is scoped to the operator. An edit that supplies a different unregistered plate with a nonzero revision fails without creating another registration.

## Contracts for subsequent batches

| Data | Required invariant |
|---|---|
| Operator drivers and assignments | Link operator, driver UID, vehicle and authorized membership. Owners manage their operation. Assigned drivers access only their assignments. Inactive or revoked participants cannot receive new assignments. |
| Route templates and fares | Operator-owned stop sequences and fare data. Store PHP fares as integer centavos. Snapshot the published route and fare on each trip. |
| Trips and scheduling | Validate the selected active assignment, vehicle and driver in a transaction. Serialize concurrent overlapping schedule checks against shared calendar records for the driver UID and canonical vehicle plate. Intervals use UTC instants and an exclusive end. |
| Trip capacity and bookings | Snapshot available seats from the scheduled vehicle. Only server transactions mutate booked seats. Booking creation and cancellation commit the booking and the seat delta together. Reject duplicate passengers on a trip and retries that reuse an idempotency key with different data. Manual bookings carry zero platform fee. |
| Manifests | Keep passenger identity and contact fields private. Limit each result to a specific trip and its authorized operator or assigned driver. |
| Oversight | Verify the existing Super Admin role and current claims. Return bounded operational reads and record privileged mutations in the audit trail. |
