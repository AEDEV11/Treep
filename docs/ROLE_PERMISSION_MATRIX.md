# Role and permission matrix

Authentication establishes UID, not authorization. Roles and scopes are server-managed. A user may have multiple legitimate roles on one identity. Operator access is based on an active operatorMembers record. Assigned-driver access is limited to trips explicitly assigned to that driver. Platform staff roles use controlled claims/membership and stronger account protections; never trust a role or operator ID from a client request.

| Capability | Passenger | Independent driver / fleet owner | Fleet member | Assigned driver | Verification staff | Support staff | Super admin |
|---|---|---|---|---|---|---|---|
| Read public trip search/details | Yes | Yes | Yes | Yes | Yes | Yes | Yes |
| Read own profile/bookings/notifications | Own only | Own only | Own only | Own only | Own only | Own only | Own only |
| Create online booking/payment | Own authenticated booking | No | No | No | No | No | Support-assisted only by audited procedure |
| Read operator records | No | Own operator | Member scopes | Assigned operational fields only | Assigned review data | Ticket-required minimum | Authorized all |
| Manage routes/vehicles/trips | No | Own operator scope | Explicit manager scope | No | No | No | Authorized audited function |
| Add/cancel manual booking | No | Own operator | Explicit booking scope | No | No | No | Exceptional audited support only |
| Read trip manifest | Own booking subset | Own operator | Explicit operations scope | Assigned trip only | No | Ticket and minimum fields | Authorized audited all |
| Change trip operation state | No | Own operator authorized transitions | Explicit scope | Assigned trip allowed transitions | No | No | Emergency audited override only |
| Review verification documents | No | Own submission status only | Own operator status only | No | Assigned cases | No | Authorized all |
| Configure commission/payment/refund | No | No | No | No | No | No | Explicit finance permission; audited |
| Read/write support tickets | Own ticket | Own ticket | Own ticket | Own ticket | No | Assigned/queue scope | Authorized all |
| Assign platform roles / edit audit log | No | No | No | No | No | No | Separate controlled super-admin function; audit remains append-only |

## Enforcement

Firestore/Storage Rules deny by default and enforce ownership/membership for client reads. Rules do not grant access to financial fields or privileged mutations. Every Admin SDK function repeats authentication, authorization, input and state validation. Verification and support staff permissions are scoped by assigned case and field. An assigned driver is not automatically an operator finance user. Use audited Cloud Functions for role changes and sensitive overrides; privileged accounts must not self-register.
