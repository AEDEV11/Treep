# Phase 3 operational data contracts

## Navigation correction and live-data boundary — 6 December 2026

No callable, Firestore schema, Storage path, fare contract, or authorization rule changed in this continuation. Source role boundaries remain: active approved fleet owners and independent drivers can manage their own operator resources; an assigned driver can view membership-scoped Trips/Assignments but cannot manage routes, drivers, vehicles, or assignments.

Trip creation still requires an active route and active driver–vehicle assignment and still uses the existing saveOperatorTripDraft contract after both are selected. The local UI now links a permitted manager to route/assignment setup, refreshes options after returning, and saves draft fields across that navigation. This is source/build evidence only; the local candidate has not been installed and no live route, assignment, or draft was written. The approved synthetic operator and vehicle TSTVEH001 were not modified in this continuation.

Installed user-0 APK SHA-256: b3a9d3ee1facc3dd7b97b5df101a48627702ac8f7ae4871a00236e682a1c4025. Work-profile user 150 is inaccessible to ADB shell; its package/session and authoritative live records are unverified. Current local candidate is 23,441,040 bytes, SHA-256 ec69d18a5a7053d9d77fd7270655f129e787f7bd322adf15a6b40ef99d3ec017; built from dirty sources rooted at 8e3f288. The owner approved this exact hash; it remains uninstalled pending the normal managed-profile flow.

Passenger isolation is not established by local source inspection alone; do not publish. Admin preview implementation uses authenticated private Storage SDK reads and handles image/PDF MIME types, but the live failure has no sanitized HTTP/status evidence. The exact synthetic document remains QUARANTINED / NOT SCANNED; no Rules/App Check changes or additional reads were attempted.


## Partner operational continuation — 6 December 2026

After Super Admin approval, the installed Partner app restored the approved independent-driver workspace on refresh and after restart. Its Driver screen showed `Available for assignment`. The workspace exposed only Trips, Drivers, and Vehicles. The normal vehicle workflow created active synthetic 12-seat vehicle `TSTVEH001`, edited its label, rejected a duplicate identifier, and read back a single unchanged record after that rejection. No assignment, route, trip, booking, or publication was created. A trip draft could not be saved because both an active route and assignment are required; the UI disabled Save draft.

The UI evidence does not substitute for authoritative server-state, audit, or authorization checks. Vehicle canonicalization/capacity boundaries remain untested. The Dashboard snapshot was taken before the vehicle was created. The installed app is reported by the owner as the work-profile app, but ADB reports Android user `u0`; record this as an unresolved device-profile caveat. Preserve the synthetic vehicle and prior application/document/audit history pending owner disposition; do not perform destructive cleanup.

The current Passenger UI source labels trip discovery as unavailable/in development. Current Functions source contains only operator/assignment-scoped trip listing, and Firestore Rules source denies unmatched trip paths. These source checks are not deployed parity evidence: the deployed Rules release is still unreadable to the current principal, and the installed Passenger app was not inspected. Keep synthetic trip publication blocked until live exclusion can be proven.

## Current synthetic record disposition — 6 December 2026

The authorized Super Admin approved request `kqLi5K4r3VLuNdbdHyLV` at revision 1 through the Admin review UI with a synthetic-only reason; the review history records `Under review → Approved`. The operator record's post-approval status or membership was not independently read. Document `ec5aa642-082f-4046-92b1-b203cc5f9dff` remains `QUARANTINED`, and malware status is `NOT SCANNED`. Admin's authenticated private preview returned a generic error; the local watermarked synthetic PDF was visually reviewed. The approved synthetic operator now has one active 12-seat vehicle `TSTVEH001`; the live UI showed no assignment, route, trip or booking, and no corresponding direct backend/audit read was made. Keep the synthetic request, document, vehicle and audit history for owner disposition; no destructive cleanup occurred. Do not treat this acceptance approval as real identity verification or malware-scanning evidence.

## Firebase-domain Admin preflight checkpoint — 6 December 2026 (superseded by current disposition above)

This Firebase-domain sign-in preflight happened before the later custom-domain session restoration and Admin decision recorded above. At that checkpoint version `06892f0128921c61` / release `1796528461597000` rendered the sign-in page and Codex in-app sign-in failed at App Check/reCAPTCHA HTTP 403 before protected reads. No Admin action had yet been submitted at that point.

## Live synthetic record at submission — 6 December 2026 (checkpoint before review)

At the Partner submission checkpoint, request `kqLi5K4r3VLuNdbdHyLV` and operator `MZ9mzpkH3qgXojRJ1REz` were `SUBMITTED`; the authorized Super Admin later approved the request as described above. The operator post-approval state has not been independently checked. Document `ec5aa642-082f-4046-92b1-b203cc5f9dff` remains `QUARANTINED` (40,939-byte PDF at [output/pdf/treep-phase3-synthetic-drivers-license.pdf](../output/pdf/treep-phase3-synthetic-drivers-license.pdf)). No route, assignment, trip, booking, or other synthetic operational record exists. Keep the document and audit history for owner retention/deletion disposition; no destructive cleanup occurred.

At the earlier Firebase-hosted preflight, the in-app sign-in attempt failed before protected reads. A custom-domain Super Admin session later completed the approved synthetic review. The local Admin candidate remains undeployed pending exact artifact-risk acceptance and reconciliation of the current release. No alternate data-mutation path was used. Synthetic trip publication remains prohibited until passenger discovery exclusion is established.

## Current live configuration readback — 6 December 2026

An authorized read-only Firestore REST read found 11 `serviceLocalities` documents, all `ACTIVE`, with exactly the approved Occidental Mindoro municipality names. `platformSettings/tripOperations.turnaroundMinutes` read as `30`. No configuration or operational record was changed in this continuation.

## Android client refactoring boundary — 5 December 2026

Batches 3 and 5 moved identity and Partner client state behind repository/presentation boundaries; Firestore timestamps map to epoch milliseconds at the data adapter, and Partner verification/membership response fields map into app-owned models. Batch 6 moved Admin callable and private Storage access behind a web repository adapter without changing callable names, request/response shapes, validation rules, permission checks, or server-owned operational contracts. Batch 7 changed only static Public page composition and metadata ownership and added no data or Firebase boundary. Batch 8 split Admin startup loading and removed only the unused client-side Firebase debug App Check implementation/dependency. These internal refactors do not alter this document's backend contracts, callable behavior, or live App Check settings.

Treep uses native Partner and Passenger apps and the existing Super Admin web app. The local Firebase suite runs under `demo-treep` with Standard Native Firestore. The existing development inventory is recorded in [Firebase setup](FIREBASE_SETUP.md). Operations use callable Functions with the existing App Check policy. Firestore denies direct client access to operation documents. The Admin SDK bypasses those rules, so callable transactions must verify the actor and scope before reading or writing operational rows.

## Owner-assisted live acceptance continuation — 5 December 2026

This diagnosis began from Git HEAD `9c5be3918ba5add49f0bab265389c69141af209b` on `main`.

The owner confirmed successful Partner authentication with the approved synthetic Firebase test identity. The app then showed “We could not complete that request. This account is not allowed to perform that action.” The owner used Sign out and returned to the Welcome screen; no Retry or second sign-in was attempted.

The exact Partner Firebase Android app ID is `1:385697829243:android:ac8b353703052c6ecfadde`. App Check → Apps lists `com.aedev.treep.partner.dev` as Registered with Fraud Defense; its Fraud Defense/reCAPTCHA Enterprise card has a configured key and one-hour TTL (key omitted). The current live-development APK selects Play Integrity. The App Check PI form displays a SHA-256 value matching the installed ADB-sideloaded APK signer, but PI is not listed as the active provider. Firebase General has no SHA certificate entry. The Play Integrity API is disabled, and the available browser identity landed on Play Console account signup, so Play Console project linkage remains unverified. The form displayed PLAY_RECOGNIZED on, LICENSED off, and no explicit device-integrity requirement; because PI is not the listed provider, those values are not confirmed as effective saved settings.

Cloud Logs Explorer query used `labels."firebase-log-type"="callable-request-verification"`, `resource.type="cloud_run_revision"`, `resource.labels.service_name="ensureuserprofile"`, `resource.labels.location="asia-southeast1"`, and 5 December 2026 15:15–15:35 HKT. It returned ten callable verification summaries (seven rejected, three passed). The expanded `ensureUserProfile` verification event at 15:19:14.134 HKT recorded Auth `VALID` and App Check `INVALID`; nearby runtime output reported App Check token decoding failure `app-check/invalid-argument`. The broader request-log view showed HTTP 401 POSTs to `ensureUserProfile` in this window; a narrower request-log query timed out, so no exact 401-to-verification-event match is claimed. The callable verifier rejected the event before the handler; no handler-level Functions `HttpsError` exists for that invocation, and its `users/{uid}` / `publicProfiles/{uid}` transaction did not run. Since the client awaits `ensureUserProfile` before `getPolicyDocuments`, policy retrieval and its application authorization checks were not reached on this failed path. The identity-scoped profile documents were not independently read because the only available principal previously received HTTP 403 and the owner has no alternative authorized account; pre-existing or earlier-session records remain unknown.

The Android client wiring is consistent with Play Integrity: Firebase BoM 35.2.0, Play Integrity SDK resolved to 20.1.0, debug provider only in `debugImplementation`, and App Check installed before Firebase services. The generated live-development flags disable emulators and the debug provider. The installed signer matches the SHA shown in the PI form. The root failure is confirmed as invalid App Check verification; the active-provider mismatch and disabled Play Integrity API are strong configuration causes, while the exact reason the client token was malformed is not isolated. No Firebase settings changed, no sign-in/Retry was initiated during this diagnosis, and no operational workflow was reached.

The focused English/Filipino startup diagnostic correction is committed locally as `6852af7`; no build or tests were run.

Separate read-only audit note: Logs Explorer showed multiple `SetIamPolicy` entries between about 15:37 and 15:52 HKT. This investigation made no IAM changes. The owner is unsure whether they initiated those entries and will review; intent and effects remain unestablished.

The proposed correction is limited to this development Android app: register Play Integrity instead of its current Fraud Defense provider, link the existing Play Console app to `treep-c0e36`, enable the Play Integrity API, keep the matching signer fingerprint, and for the sideloaded build set PLAY_RECOGNIZED off, LICENSED off, and minimum device integrity to Device integrity. Preserve callable enforcement, one-hour TTL, Admin web Fraud Defense, Passenger/production registrations, IAM, and Rules. This requires separate explicit owner approval. See the [Play Integrity provider guidance](https://firebase.google.com/docs/app-check/android/play-integrity-provider) and [callable verification log guidance](https://firebase.google.com/docs/app-check/monitor-functions-metrics). Phase 3 remains blocked and is not ready for owner acceptance.

## Implemented vehicle contract

| Path | Contract | Authority |
|---|---|---|
| `operators/{operatorId}/vehicles/{plate}` | Canonical uppercase plate without spaces or hyphens, vehicle label, passenger seat capacity, ACTIVE or INACTIVE status, revision and server timestamps and actor. Plate is immutable within the registration. | An active account owning an approved, active operator with a matching active OWNER or INDEPENDENT_DRIVER membership. Each read or write checks the current records. |
| `auditLogs/{eventId}` | Vehicle registration or update, operator and target IDs, actor role and UID, and server time. | Created with the mutation. Existing Super Admin read permission applies. |

`listOperatorVehicles` accepts an operator ID and optional cursor. The response returns up to 25 vehicles ordered by plate and a cursor for the next page. `saveOperatorVehicle` creates at revision zero and updates at the current revision. A retry of the immediately previous successful request returns the existing revision if the values match. A competing edit with different values fails. Inactive vehicles remain available as historical references. Canonical plate uniqueness is scoped to the operator. An edit that supplies a different unregistered plate with a nonzero revision fails without creating another registration.

## Implemented driver contract

`operatorMembers/{operatorId}_{uid}` remains the canonical driver membership. The directory returns the driver's UID, canonical display name, membership status, operational status, revision and derived eligibility. It excludes contact information. The fleet owner sees assigned drivers in its own operation. An independent operator sees and manages their own driver status. Assigned drivers cannot open an operator directory or change driver status.

`driverStatus` defaults to ACTIVE and `driverRevision` defaults to zero for existing records. Eligibility requires an active membership, active account and active operational status. A revoked membership remains visible in the fleet directory and cannot be reactivated through the status callable. A new valid invitation can reinstate the same canonical membership and advances the revision. Assignment transactions must recheck these fields.

## Driver–vehicle assignments

`operators/{operatorId}/driverAssignments/{requestId}` is a server-owned, historical record containing the driver UID, driver display-name snapshot, canonical plate, status, revision and server timestamps. The client supplies a UUID v4 request ID. A replay with the same driver and plate returns the same assignment. Reusing the ID for a different pair fails.

Within an operator, a driver and a vehicle can each be linked to one current assignment. Creation reads and updates both participants' `activeAssignmentId` fields in the same transaction that creates the assignment and audit event. Ending an assignment clears both links and preserves the assignment at revision two. The active assignment must end before its driver or vehicle is deactivated or before that driver membership is revoked. Eligibility and account status are checked again when an assignment is used. Global schedule overlap will be enforced by trip publication using the driver UID and plate.

An approved owner lists its own operator's records and may create or end an assignment. An independent owner is restricted to their own driver membership. An active assigned driver lists only their own assignments under an active, approved operator and has no mutation authority.

## Route templates and fares

`serviceLocalities/{localityId}` is the server-owned canonical service-locality catalog. Its `name` and `status` fields name the locality and control whether it can be selected for an active route. The emulator suite creates synthetic entries. The approved pilot locality catalog is recorded below.

`operators/{operatorId}/routes/{routeId}` contains a route name, ordered stops, origin and destination snapshots, explicit supported fare pairs, status, revision and server timestamps. The first and last stops are the origin and destination. A stop contains a locality ID, canonical name snapshot and operator-entered label. The request bound is 30 stops. Each fare has zero-based `from` and `to` indexes in travel order and integer PHP `centavos`. A missing pair is unsupported. The server neither infers fares nor derives service area from a stop label. Published trips must snapshot the selected route and fares.

Approved owners manage routes through callables. A write reads current locality records, rejects duplicate or reversed pairs, and saves the new revision and audit event atomically. Inactive templates remain readable for reference. Only active catalog entries may back an active template.

## Trip scheduling and publication

`operators/{operatorId}/trips/{tripId}` holds the owner-scoped draft, published or cancelled trip, its revision and server timestamps. Drafts specify the active route and reviewed revision, an active driver–vehicle assignment, departure, estimated arrival, booking cutoff and passenger capacity. Time inputs use Asia/Manila in Partner and UTC epoch milliseconds at minute precision on the wire. The booked capacity is capped by the vehicle's registered passenger limit, per owner decision.

Publication rechecks the operator, participant records, route revision and active locality catalog. It snapshots the ordered stops and fare matrix, initializes whole-trip seat counters, and reserves the driver UID and canonical plate across operators. The configured `platformSettings/tripOperations.turnaroundMinutes` extends the exclusive end of the reservation. No default is assumed. Day-partitioned, server-only `tripCalendars` records and assignment `scheduledTrips` markers change atomically with publication and cancellation. Trip intervals and configured turnaround are each bounded to seven days for transactional calendar storage.

Only drafts can be edited in the scheduling UI. Replaying a successful draft, publish or cancellation request uses its revision and input to return the prior result. Publishing refuses stale route data and invalid resource or seat state. Cancelling a scheduled trip before departure releases both reservations. Cancellation with seat allocations is reserved for the booking workflow. Pending trips block assignment ending or vehicle seat-limit decreases.

## Whole-trip capacity and manual bookings

`operators/{operatorId}/trips/{tripId}/manualBookings/{bookingId}` holds the manual party's lead name, optional contact number, pickup/drop-off instructions, seat count, selected fare pair, integer-centavo fare snapshot, status, and revision. The platform fee is zero and payment status is `NOT_APPLICABLE`. Pickup/drop-off fare pairs come from the published trip snapshot. To change a confirmed booking's fare pair, cancel it and record a new booking.

The trip document serializes all seat mutations. It keeps capacity equal to available, held, confirmed online and manual confirmed seats combined. Booking writes and cancellation update the linked manual record, both affected seat counters, the passenger key, and the audit event in the same transaction. The client reuses its booking ID on create retries and supplies its latest revision on edits and cancellations. The same normalized lead name and supplied contact cannot own two active manual bookings on a trip. This key uses only already-entered data and is private.

Approved owners can list historical bookings and record, update or cancel confirmed manual bookings before departure on published or booking-closed trips. The list exposes only one authorized trip. Direct client reads and writes are denied. Trip cancellation currently requires the operator to cancel any active manual bookings first, so each seat release remains auditable.

## Passenger manifests

The manifest callable reads one trip at a time. Its summary contains departure time, route, assignment name and plate, and booked and available seats. It lists the party lead, seat count, booking state, and pickup/drop-off details needed to serve confirmed bookings. Contact numbers and financial fields are omitted. Owners see cancelled rows with their locations omitted. Assigned drivers see confirmed bookings for trips in their own current, active assignment under an approved operator. They cannot read drafts or cancelled trips.

## Partner operations summary

The owner-only dashboard returns registered vehicles, eligible active drivers, active routes, upcoming scheduled and published trips, confirmed manual bookings on those trips and seats available. It derives these numbers from current operator records without exposing booking details. The server also reports whether a valid turnaround buffer is configured.

## Super Admin operational oversight

The existing Super Admin role can page through the operator directory and a selected operator's vehicles, driver records, routes, trips and newest audit events. Callable projections omit private verification documents, passenger records, contact information, audit reasons and operational editing actions. The server validates the current role and claims on each request. Audit results are scoped by operator ID and sorted by server event time.

## Approved pilot configuration

The owner-approved locality catalog and turnaround are recorded in [`config/pilot/occidental-mindoro.json`](../config/pilot/occidental-mindoro.json). It defines exactly 11 active `serviceLocalities/{localityId}` records for Occidental Mindoro, using stable `occidental-mindoro-{slug}` identifiers and canonical names. `platformSettings/tripOperations.turnaroundMinutes` is set to `30`.

The artifact records `treep-c0e36` as its intended target and `demo-treep` as its validation project. [`scripts/pilot/apply-approved-config.mjs`](../scripts/pilot/apply-approved-config.mjs) defaults to a dry run. Apply mode requires the explicit `demo-treep` project and `127.0.0.1:8080` Firestore Emulator, rejects credential-bearing environment variables, and pins the Admin SDK to the emulator. The exact 11-record catalog and turnaround were written and read back twice in the local emulator to verify repeatability; this validation did not contact or change live Firebase.

This catalog defines eligible locations only. No commercial route, fare, travel time, ferry schedule, or operator coverage is approved by the locality list. The owner separately approved only the synthetic acceptance route and fares documented below; do not treat them as commercial service or infer another connection between these localities.

## Owner-approved synthetic acceptance route and fares

The owner approved this synthetic route for Phase 3 acceptance: Sablayan → Santa Cruz → Mamburao. Its forward fare pairs are Sablayan → Santa Cruz at PHP 150 (15,000 centavos), Santa Cruz → Mamburao at PHP 100 (10,000 centavos), and Sablayan → Mamburao at PHP 250 (25,000 centavos). These are test values, not commercial fares. They do not imply reverse service or any other operator coverage.

The expected booking assertions are three seats Sablayan → Mamburao for PHP 750 with PHP 0 platform fee, followed by two seats Santa Cruz → Mamburao for PHP 200 and PHP 0 fee. From an initial 12 seats, availability should change 12 → 9 → 7; cancelling the first booking should restore it to 10, and an additional eight-seat request should be rejected. These are acceptance expectations, not live test results.

## Live Phase 3 deployment record — 5 December 2026

Following the owner's live deployment instruction, Cloud Functions, Firestore Rules and indexes, Storage Rules, and both Hosting targets were deployed to `treep-c0e36`. The deployment completed successfully. The live function inventory contains 47 deployable functions; the extra local export is emulator-only. Both Hosting sites returned HTTP 200. The live Partner development APK also assembled successfully with Play Integrity App Check enabled.

No operational data was written. The authorized Identity Platform config read for the exact fictional test entry returned HTTP 403; do not retry under the same principal. The owner confirms the synthetic Auth entry is approved and will enter its current code privately. A signed-in live Partner dashboard has not yet been confirmed. The live UI-to-callable journey, fare snapshots, counters, schedule reservations, audit rows, manifest privacy, and assigned-driver restrictions remain unverified.

## Live configuration readback — 5 December 2026

Initial read-only access to `treep-c0e36` returned zero documents from `serviceLocalities` and HTTP 404 for `platformSettings/tripOperations`. After the owner separately approved a configuration-only write, 11 `serviceLocalities/{id}` documents from [`config/pilot/occidental-mindoro.json`](../config/pilot/occidental-mindoro.json) were merge-upserted with only their approved `name` and `status: "ACTIVE"`; `platformSettings/tripOperations` was merge-upserted with `turnaroundMinutes: 30`. All expected locality IDs/names/statuses and the turnaround field matched on readback: 12 writes and 12 reads. No deletes, Storage operations, Functions calls, or operational records were involved. The existing applier remains restricted to `demo-treep` and was not repointed to live.

Any operational record creation requires a separate exact owner approval after the signed-in account and operator status are checked read-only. No live operational records, role grants, verification approvals, or permission changes have been made.

Live metadata API reads for Firebase Rules releases and Hosting releases returned HTTP 403. The deployment itself completed successfully; public HEAD checks returned HTTP 200 for both Hosting sites. The Cloud Functions inventory readback showed 47 Gen 2 functions, all in `asia-southeast1`, on `nodejs22`, with 256 MiB memory, a 60-second timeout, and max two instances. Fourteen live composite indexes are `READY`.

The rebuilt Partner dev APK has the correct live project/package settings, emulator mode off, and debug App Check off, so it selects Play Integrity. Token issuance and protected callable access have not been exercised on the device.

## Live acceptance evidence — 5 December 2026

Fresh direct reads from treep-c0e36 confirmed every approved locality record and the 30-minute platformSettings/tripOperations value. This run made no configuration writes. All 14 live composite indexes were READY, and the live Functions inventory contained 47 active Gen 2 functions. Both Hosting URLs returned HTTP 200.

The actual checkout at validation start was 938c741e9361f97688370c3971f5a2794eb76645. The live Identity Platform config, Firebase Android app listing, Partner Play Integrity config, Admin reCAPTCHA Enterprise config and Firebase Rules release reads returned HTTP 403 for the available principal. No same-read retry or permission change occurred. Separate unauthenticated probes were denied by the admin callable (HTTP 401), Firestore user read (HTTP 403) and Storage read (HTTP 403); these behavioral probes do not verify the exact deployed Rules release.

The Partner live APK built and passed APK signature verification with emulator mode and the debug App Check provider disabled. The Android app was already installed on the connected SM-A366B / Android 17 and was updated without clearing its data. It launched, but the native UI hierarchy could not be captured; no sign-in or operational flow was verified. The existing authenticated Super Admin session loaded the Operations oversight page, which displayed no operators. Desktop and mobile widths of the empty page rendered; no sanitized screenshots were captured.

No operator, vehicle, driver, route, trip, booking, audit record or Storage object was intentionally created through a test flow in this run. The installed app was launched, but its restored account and any background identity/profile activity could not be inspected. The approved Sablayan–Santa Cruz–Mamburao fares, zero manual-booking fee, seat calculations and turnaround constraint remain acceptance expectations, not observed live results. No test route, active booking or reservation was created or cancelled. The current live test-data inventory beyond the empty Admin operator directory was not enumerated.

## Contracts for subsequent batches

| Data | Required invariant |
|---|---|
| Operator drivers and assignments | Link operator, driver UID, vehicle and authorized membership. Owners manage their operation. Assigned drivers access only their assignments. Inactive or revoked participants cannot receive new assignments. |
| Route templates and fares | Operator-owned stop sequences and fare data. Store PHP fares as integer centavos. Snapshot the published route and fare on each trip. |
| Trips and scheduling | Validate the selected active assignment, vehicle and driver in a transaction. Serialize concurrent overlapping schedule checks against shared calendar records for the driver UID and canonical vehicle plate. Intervals use UTC instants and an exclusive end. |
| Trip capacity and bookings | Snapshot available seats from the scheduled vehicle. Only server transactions mutate booked seats. Booking creation and cancellation commit the booking and the seat delta together. Reject duplicate passengers on a trip and retries that reuse an idempotency key with different data. Manual bookings carry zero platform fee. |
| Manifests | Keep passenger identity and contact fields private. Limit each result to a specific trip and its authorized operator or assigned driver. |
| Oversight | Verify the existing Super Admin role and current claims. Return bounded operational reads and record privileged mutations in the audit trail. |
