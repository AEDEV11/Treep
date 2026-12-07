# Partner Web feature parity matrix

**Audit date:** 7 December 2026
**Baseline:** `main` after repository synchronization; implementation branch `feat/partner-web-pwa`.

## Current evidence

The matrix is source-first. Live acceptance status is not inferred from local compilation or emulator execution.

| Feature | Native surface | Domain logic / existing contract | Permission | Web equivalent | Implementation status | Test status | Live acceptance | Blockers |
|---|---|---|---|---|---|---|---|---|
| Google sign-in and existing account continuity | Partner welcome | Firebase Auth UID/profile | Authenticated user | Partner sign-in | Implemented locally incrementally | Deployed entry UI and popup opening verified; existing synthetic Auth account and workspace mapping verified read-only | Blocked | Identity Toolkit `getProjectConfig` returned HTTP 403 before the owner-approved key-referrer correction; no retry under the same principal |
| Phone sign-in | Partner welcome | Firebase Auth phone verification | Authenticated user | Phone/OTP sign-in | Implemented locally | Strict build and fixture browser tests passed; one owner-approved test-entry sign-in succeeded | Partial | Actual SMS flow not tested; configured fictional test entry only |
| Profile and policy consent | Partner onboarding/profile | `ensureUserProfile`, `updateUserProfile`, `getPolicyDocuments`, `recordUserConsent` | Own active account | Profile/setup flow | Implemented locally incrementally | Unit/emulator pending | Blocked | Approved production policy not configured |
| Partner verification draft | Account type/onboarding | `createVerificationDraft`, `updateVerificationDraft`, `submitVerification` | Applicant/owner | Guided onboarding | Implemented locally incrementally | Emulator pending | Blocked | Live synthetic identity/document acceptance separately gated |
| Verification document upload | Requirements screen | `registerVerificationDocument`, Firebase Storage rules | Applicant on editable request | Secure document upload | Backend available, client pending | Not live accepted | Blocked | Storage preview and malware status unresolved |
| Operator memberships | Access repository/navigation | `getMyOperatorMemberships`, `acceptOperatorInvitation`, `revokeOperatorMembership` | Server membership/scopes | Role-aware workspace | Backend available, client pending | Emulator pending | Phase 3 partial | Live membership identity evidence |
| Invitation-based assigned drivers | Invitation screen | `inviteOperatorMember`, `acceptOperatorInvitation` | Owner / matching invited contact | Invitation workflow | Backend available, client pending | Emulator pending | Blocked | Real contact and assigned-driver identity approval |
| Operations dashboard | Partner workspace | `getOperatorOperationsDashboard` | Owner or approved operator scope | Role-aware dashboard | Backend available, client pending | Source only | Blocked | Callable/live evidence incomplete |
| Vehicles | Vehicle management | `listOperatorVehicles`, `saveOperatorVehicle` | Approved owner | Vehicle workspace | Implemented locally; not live verified | Unit/build passed; emulator pending | Partial owner UI evidence | Direct backend/audit readback incomplete |
| Driver directory/status | Driver management | `listOperatorDrivers`, `setOperatorDriverStatus` | Approved owner/independent | Driver workspace | Implemented locally; not live verified | Unit/build passed; emulator pending | Partial | Live assignment chain pending |
| Driver-vehicle assignments | Assignment screen | assignment callables | Approved owner; assigned-driver scoped read | Assignment workflow | Implemented locally; not live verified | Unit/build passed; emulator pending | Blocked | Live assignment/candidate evidence |
| Routes and fares | Route management | `listRouteLocalities`, `listOperatorRoutes`, `saveOperatorRoute` | Approved owner | Guided route editor | Implemented locally; not live verified | Unit/build passed; emulator pending | Partial | Locality/route live evidence incomplete |
| Trip scheduling | Trip management | trip draft/publish/cancel callables | Approved owner; assigned-driver scoped read | Guided trip workflow | Implemented locally; publication guarded | Unit/build passed; emulator pending | Blocked | Passenger-discovery isolation unproven |
| Manual bookings | Manual booking screen | manual booking list/save/cancel | Approved owner | Guided booking workflow | Implemented locally; not live verified | Unit/build passed; emulator pending | Blocked | Live inventory and isolation unverified |
| Passenger manifests | Manifest screen | `getOperatorTripManifest` | Owner or assigned scope | Manifest view | Implemented locally; not live verified | Unit/build passed; emulator pending | Blocked | Personal passenger data live evidence restricted |
| Profile/settings | Profile workspace | existing identity callables | Own active account | Profile/settings | Implemented locally incrementally | Unit/build pending | Blocked | Language and policy acceptance evidence |
| Notifications | Profile/settings | `updateNotificationPreferences` | Own active account | Preference controls | Backend available, client pending | Emulator pending | Planned | Browser notification support and legal approval |
| PWA install/update | Not applicable natively | Native browser APIs | User/device | Manifest/service worker | Implemented locally | Manifest/icon and responsive Playwright checks passed; install/update behavior not verified | Blocked | Deployed preview and browser install validation |
| Background tracking/navigation | Not reproduced natively | Not available | Not applicable | Not promised | Not applicable | Not applicable | Not applicable | Explicitly unsupported in MVP |

## Existing acceptance blockers preserved

- Phase 3 remains PARTIAL/BLOCKED.
- Passenger-discovery isolation is unproven; trip publication remains blocked.
- Live assignment/candidate loading and trip draft evidence remains incomplete.
- Private document preview and malware-scan status remain unresolved.
- Live deployed Rules parity and required negative authorization tests remain incomplete.
- Partner app registration and reCAPTCHA Enterprise provider are verified. App Check service enforcement is `UNENFORCED` for Identity Toolkit, Firestore, and Storage; callable source enables enforcement outside emulator mode, but deployed behavior remains unverified.
- All three base Partner Authentication domains and the actual preview Auth domain are present; Phone and Email/Password are independently verified, while Google's provider flag is not exposed by the current Admin config readback. The existing synthetic Auth account has Google and Phone providers and an ACTIVE `INDEPENDENT_DRIVER` membership. The owner-approved Auth-domain referrer was appended to the Partner API key; all 26 API services were preserved.
- Four high production dependency findings remain in npm audit. The final Partner browser module graph contains no affected gRPC implementation; findings are not fixed or suppressed.
- The final live-development artifact contains no fixture repository or synthetic fixture values. A focused desktop/mobile approved-owner Playwright test confirms development fixtures remain functional.
- The M14 preview welcome screen, Google/Phone entry, PWA manifest, active service worker, direct SPA fallback/refresh, responsive widths, and desktop/mobile Axe scans were validated. Auth, reCAPTCHA, and Partner API-key preview-host entries are present. App Check token exchange succeeds and an unauthenticated callable is rejected. One controlled phone test sign-in restored the existing synthetic `INDEPENDENT_DRIVER` workspace through refresh and sign-out; Google OAuth remains unverified after the approved key-referrer correction.
- Auth initialization calls `ensureUserProfile`, which merges `users/{uid}` and `publicProfiles/{uid}` and updates login timestamps. It also writes `_rateLimits` documents; the startup verification-request and membership read callables write additional rate-limit records. These writes were explicitly approved for the one existing synthetic account used in the controlled test; no operational records were intentionally mutated.
