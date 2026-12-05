# Cloud Functions API — Phase 2

All Phase 2 endpoints are Firebase Functions v2 callable functions in `asia-southeast1`. They require Firebase Auth unless explicitly restricted further; App Check is enforced outside emulators. Client code must use Firebase callable APIs and treat structured `HttpsError` codes as the contract. No request accepts a caller-supplied UID as the authenticated actor.

## Live-development deployment

On 2 December 2026, 26 callable functions were deployed to `treep-c0e36` in `asia-southeast1` on Node.js 22. They use `minInstances: 0` and `maxInstances: 2`. The scheduled expiry test callable is emulator-only and was not deployed. A 30-day cleanup policy was read back for the Functions Artifact Registry repository. Android debug App Check exchanges succeeded separately for Passenger and Partner. Live callable probes rejected missing and invalid App Check tokens; a valid token reached the handler's authentication check. No live user authentication or privileged Admin workflow was completed, and no Super Admin UID was assigned.

| Callable | Authorization | Purpose and safety behavior |
|---|---|---|
| `ensureUserProfile` | Authenticated UID | Idempotently initialize/update own profile from Auth; server timestamps; never grants roles. |
| `updateUserProfile` | Active own account | Update allowlisted display name/language; refresh profile-completion state against configured policy versions. |
| `getPolicyDocuments` | Active account | Return configured terms/privacy versions, text and environment state; non-emulator use requires approved policy state. |
| `recordUserConsent` | Active own account | Require current version IDs; transactionally record versioned acceptance and profile timestamps/status. |
| `updateNotificationPreferences` | Active own account | Validate known preference booleans and update server-side. |
| `requestAccountDeletion` | Active own account, Auth token `auth_time` within 10 minutes | Idempotently create a deletion request and audit event. It does not deactivate or delete Auth/data. |
| `getVerificationRequirements` | Active account | Return configured version, partner categories and limits; non-emulator use is blocked until approved. |
| `createVerificationDraft` | Active, completed profile, current terms/privacy, verified phone | Create an idempotent operator + DRAFT request; only Independent Driver/Fleet Operator can self-apply. |
| `getMyVerificationRequest` | Active own account | Return own request/status, allowed onboarding summary and document metadata, not file bytes. |
| `updateVerificationDraft` | Active applicant/owner | Allowlist onboarding fields; edit draft or open a new revision from eligible states; clears old review assignment when reopened. |
| `registerVerificationDocument` | Active applicant/owner, editable request | Verify required category, storage object, metadata, file size and basic file signature; records private path/hash; marks `NOT_SCANNED`; revision history is retained. |
| `submitVerification` | Active owner, complete profile/contact, complete checklist and declaration | Validate current requirements and verified phone; idempotently transition to submitted; server timestamps and audit/event append. |
| `startVerificationReview` | Active `VERIFICATION_STAFF` or `SUPER_ADMIN` | Assign a submitted request to the caller; cannot take another reviewer's assigned case. |
| `requestAdditionalInformation` | Assigned reviewer or super admin | Require reason; transition UNDER_REVIEW to ADDITIONAL_INFORMATION_REQUIRED; record reviewer/time/event/audit. |
| `approveVerification` | Assigned reviewer or super admin | Require reason; approve operator only and create owner membership. Does not approve vehicles/drivers or permit Phase 3 trip actions. |
| `rejectVerification` | Assigned reviewer or super admin | Require reason; reject request/operator and append event/audit. Applicant may start eligible new revision. |
| `suspendOperator` | Super admin | Require reason; suspend eligible verification/operator state and audit. |
| `listVerificationRequests` | Active verification staff/super admin | Bounded (max 50) cursor-paginated list with status/type/date/name-prefix filters. Queue fields only; names/contact are still private Admin data. |
| `getVerificationDashboard` | Active verification staff/super admin | Status aggregate counts from current emulator/configured backend; no fixture metrics. |
| `getVerificationDetail` | Super admin, or assigned reviewer only | Return necessary applicant, onboarding, document metadata and history; staff cannot read unassigned case details. File bytes require separate Storage rule access. |
| `inviteOperatorMember` | Active operator owner | Create short-lived random single-use invitation; store token hash; return token once. |
| `acceptOperatorInvitation` | Active invited user | Require matching verified phone/email, pending/unexpired token and approved active operator; transaction consumes invite and creates ASSIGNED_DRIVER membership. |
| `revokeOperatorMembership` | Active operator owner | Revoke non-owner membership with required reason and audit. |
| `getMyOperatorMemberships` | Active own account | Return current active memberships and minimal operator status. |
| `setPlatformRole` | Active super admin | Grant/revoke allowed platform role on another active profile; validate role version, reject self-change, revoke refresh tokens, audit. |
| `setProfilePhotoPath` | Active own account | Verify uploaded JPEG/PNG metadata, size and signature, then store private photo path on own canonical profile. |
| `expireVerificationRequests` | Emulator-only active super admin | Test maintenance operation; refuses to run outside emulator. It is not a deployed production schedule. |

## Common validation and errors

Inputs are object/schema validated, strings bounded, IDs format-checked, user input allowlisted, transitions asserted, ownership re-read within transactions where state may change, and event timestamps use server timestamp. Operations use per-UID/per-callable rate limits; draft creation uses a hashed idempotency key. Sensitive operations write event/audit records. Expected codes include `unauthenticated`, `permission-denied`, `invalid-argument`, `failed-precondition`, `not-found`, `already-exists`, `deadline-exceeded`, `resource-exhausted`, `aborted`, `data-loss`, and `internal`.

| Phase 3 callable | Authorization | Request and result |
|---|---|---|
| `listOperatorDrivers` | Current approved fleet owner or independent operator | `operatorId`, optional `after`. Returns `drivers` and `next`. The independent operator sees their own row. |
| `setOperatorDriverStatus` | Current approved fleet owner for assigned drivers, or independent operator for their own driver row | `operatorId`, `driverUid`, `status`, `expectedRevision`. Returns `revision`. An out-of-date conflicting change is rejected. |

| `listOperatorDriverAssignments` | Approved owner or active assigned driver | `operatorId`, optional `after`. Returns a page of assignments scoped to the actor. |
| `createOperatorDriverAssignment` | Approved owner | `operatorId`, UUID v4 `requestId`, `driverUid`, canonical `plate`. Returns assignment ID, revision and status. |
| `endOperatorDriverAssignment` | Approved owner | `operatorId`, `assignmentId`, `expectedRevision`. Ends the link and retains history. |

| `listRouteLocalities` | Approved owner | `operatorId`, optional `after`. Returns active canonical locality IDs and names. |
| `listOperatorRoutes` | Approved owner | `operatorId`, optional `after`. Returns a page of route templates and fare pairs. |
| `saveOperatorRoute` | Approved owner | `operatorId`, `routeId`, `name`, `stops`, `fares`, `status`, `expectedRevision`. Returns the ID and committed revision. |

| `listOperatorTrips` | Approved owner | `operatorId`, optional `after`. Lists scoped trips with revision and scheduling metadata. |
| `saveOperatorTripDraft` | Approved owner | `operatorId`, `tripId`, `expectedRevision`, `routeId`, `routeRevision`, `assignmentId`, `departureAt`, `arrivalAt`, `cutoffAt`, `capacity`. Creates or updates a draft. |
| `publishOperatorTrip` | Approved owner | `operatorId`, `tripId`, `expectedRevision`. Requires explicit turnaround configuration and reserves schedule resources transactionally. |
| `cancelOperatorTrip` | Approved owner | `operatorId`, `tripId`, `expectedRevision`, `reason`. Cancels eligible trips and releases the schedule reservation. |

| `listOperatorManualBookings` | Approved owner | `operatorId`, `tripId`, optional `after`. Returns private booking rows, availability, and the published route fare matrix. |
| `saveOperatorManualBooking` | Approved owner | `operatorId`, `tripId`, `bookingId`, `expectedRevision`, `passengerName`, optional `contact`, `pickup`, `dropoff`, `from`, `to`, `seats`. Returns committed ID, revision and status. |
| `cancelOperatorManualBooking` | Approved owner | `operatorId`, `tripId`, `bookingId`, `expectedRevision`. Releases seats once and retains the cancelled record. |

| `getOperatorTripManifest` | Approved owner or active assigned driver for the current assignment | `operatorId`, `tripId`, optional `after`. Returns the trip summary and a bounded list of operational passenger fields. |

`listOperatorTrips` also supports an active assigned driver with `assigned_trips:view`. The driver's list is restricted to their own current assignment and operational trip states.

| `getOperatorOperationsDashboard` | Approved owner | `operatorId`. Returns current operator counters and turnaround readiness from a read-only transaction. |

| `listAdminOperators` | Current Super Admin | Optional `after`. Returns a bounded operator directory page with identifiers, display names and status. |
| `listAdminOperatorRecords` | Current Super Admin | `operatorId`, `section` and optional `after`. Sections are vehicles, drivers, routes, trips and audit. Returns only the selected operator's allowlisted summary fields. |

See [Phase 3 operational data contracts](PHASE_3_DATA_CONTRACTS.md) for the vehicle callable request and response contracts.
