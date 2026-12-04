# Phase 3 implementation checklist

Authorized by the owner on 5 December 2026. Phase 3 local implementation, emulator testing, builds, documentation and local commits are authorized. Live deployment, live data mutations, IAM, billing, security enforcement, Git push and Google Play publishing require separate approval.

- [x] Initial operational architecture and Firestore data contracts published in [the data contract](PHASE_3_DATA_CONTRACTS.md)
- [ ] Vehicle registration and management implemented. Emulator validation pending.
- [ ] Independent driver and fleet operator management
- [ ] Driver and vehicle assignments
- [ ] Route templates and centavo fare configuration
- [ ] Trip creation, scheduling and publishing
- [ ] Transactional seat capacity management
- [ ] Manual passenger bookings without platform booking fees
- [ ] Passenger manifests
- [ ] Partner operational dashboard
- [ ] Super Admin operational oversight
- [ ] Security, concurrency and regression testing

## First batch — vehicles

- Callable vehicle registration, edits, status changes and paginated lists use existing approved operator ownership and auditable, revision-checked Firestore transactions. The Partner app exposes the localized flow through its workspace.
- Passenger and Partner `assembleDevDebug` passed. Functions TypeScript compilation and 2 existing domain tests passed. The new vehicle integration test passes syntax checking.
- The `demo-treep` smoke test stopped before executing any tests. This shell cannot resolve `storage.googleapis.com` to fetch Firestore emulator v1.22.0. Run the vehicle integration test with Auth, Firestore and Functions emulators once the JAR is available to the runner.
- Vehicle plates are immutable registration identifiers. The initial Android workspace uses the approved owner membership returned by the existing membership lookup.

For each batch, record domain and UI changes, actual verification, unresolved issues and a local commit. Phase 4 requires separate direction.
