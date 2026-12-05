# Phase 3 implementation checklist

Authorized by the owner on 5 December 2026. Phase 3 local implementation, emulator testing, builds, documentation and local commits are authorized. Live deployment, live data mutations, IAM, billing, security enforcement, Git push and Google Play publishing require separate approval.

- [x] Initial operational architecture and Firestore data contracts published in [the data contract](PHASE_3_DATA_CONTRACTS.md)
- [x] Vehicle registration and management implemented and validated in the emulator. English and Filipino resources compile.
- [x] Driver directory, operational status and fleet membership safeguards implemented. Driver operations passed emulator validation.
- [x] Driver–vehicle assignment lifecycle implemented. Concurrency, idempotency, history and role isolation passed emulator validation.
- [x] Route templates and centavo fares implemented and validated with synthetic canonical localities. Pilot locality catalog remains an owner input.
- [x] Trip creation, scheduling, publication and cancellation implemented. Driver and vehicle calendar conflicts, registered capacity and turnaround configuration passed emulator validation.
- [x] Transactional whole-trip capacity management implemented and validated under concurrent manual booking requests.
- [x] Manual passenger bookings without platform booking fees validated in the emulator.
- [x] Passenger manifests implemented and emulator-validated for approved owners and eligible assigned drivers.
- [x] Partner operational dashboard implemented with scoped, emulator-validated metrics and configuration alerts.
- [ ] Super Admin operational oversight implemented and emulator-validated. Compiled browser validation is pending.
- [ ] Phase 3 emulator security and concurrency scenarios passed. Browser, connected Android and final cross-suite regression validation remain open.

## Historical vehicle validation checkpoint

Vehicle save confirmation is localized in English and Filipino. The integration suite now covers canonical duplicate plates, identifier changes, explicit deactivation and unverified or suspended owners. Partner dev debug assembly, Identity and Firebase JVM test tasks, Functions compilation and both domain tests passed. The emulator suite stopped before executing tests. Firebase CLI 15.37.0 requires Firestore v1.22.0. The IDE sees that JAR in the owner cache, but the shell cannot access the file or resolve Google Storage. The IDE Gradle runner subsequently passed the vehicle, driver and assignment suite against `demo-treep`.

## Historical first batch — vehicles

- Callable vehicle registration, edits, status changes and paginated lists use existing approved operator ownership and auditable, revision-checked Firestore transactions. The Partner app exposes the localized flow through its workspace.
- Passenger and Partner `assembleDevDebug` passed. Functions TypeScript compilation and 2 existing domain tests passed. The new vehicle integration test passes syntax checking.
- The `demo-treep` smoke test stopped before executing any tests. This shell cannot resolve `storage.googleapis.com` to fetch Firestore emulator v1.22.0. Run the vehicle integration test with Auth, Firestore and Functions emulators once the JAR is available to the runner.
- Vehicle plates are immutable registration identifiers. The initial Android workspace uses the approved owner membership returned by the existing membership lookup.

For each batch, record domain and UI changes, actual verification, unresolved issues and a local commit. Phase 4 requires separate direction.
