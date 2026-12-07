# Partner Web acceptance matrix

| Gate | Required evidence | Status |
|---|---|---|
| M0 repository and feature audit | Source inventory and parity matrix | In progress |
| M1 foundation/build | Strict compilation and workspace integration | Pending |
| M2 responsive shell | Desktop/mobile screenshots and accessibility checks | Implemented locally; visual evidence pending |
| M3 identity | Emulator and live authorized sign-in evidence | Implemented locally; emulator/live evidence pending |
| M4 onboarding | Profile, policy, verification and invitation evidence | Implemented locally; emulator/live evidence pending |
| M5 dashboard | Role-correct live/operator evidence | Implemented locally; live evidence pending |
| M6–M10 operations | Every Phase 3 callable workflow and role boundary | Implemented locally; emulator/live evidence pending |
| M11 PWA | Install/update/offline static-state checks | Manifest/service worker implemented; browser install evidence blocked |
| M12 quality | Tests, Axe, security and performance evidence | Partner build, 7/7 unit tests, 12/12 desktop/mobile fixture and Axe tests, and 6/6 Firebase Rules emulator tests pass; live/performance evidence remains pending |
| M13 CI | Partner checks in required `ci-gate` | Partner build, unit, Playwright/Axe steps added; GitHub run pending |
| M14 preview | Separate isolated Hosting preview approved and deployed | Preview and unauthenticated checks passed. Current version `b5601df74da8b6eb` has a successful App Check token exchange and rejects an unauthenticated read callable. The existing synthetic Auth account and ACTIVE `INDEPENDENT_DRIVER` membership are verified read-only; no interactive sign-in was performed. Google OAuth remains unverified after the owner-approved key-referrer correction |
| M15 live Firebase | Owner-authorized identities and synthetic controlled data | Readiness matrix prepared below; blocked pending an approved path to verify Google Auth after the 403 and explicit confirmation of automatic profile/rate-limit writes |
| M16 visual acceptance | Explicit owner desktop/mobile/role sign-off | Pending |
| M17 production | Legal, security, accessibility and deployment approval | Blocked |
| M18 Android retirement | Separate owner decision after parity proof | Not applicable until acceptance |

No milestone is complete only because it builds. Existing Phase 3 blockers remain documented until independently resolved.

## M15 prepared controlled acceptance scenarios

These are test plans only. Read-only checks verified the existing synthetic Firebase Auth account and its ACTIVE `INDEPENDENT_DRIVER` membership. No live authentication challenge or operational record mutation was performed. Before authenticated scenarios, explicitly confirm the automatic profile and rate-limit writes described in the M14 continuation update. Do not send an SMS or create an account.

| Scenario | Safe acceptance evidence | Guard |
|---|---|---|
| Google authentication and UID restoration | Existing verified synthetic Google identity authenticates as its existing Firebase UID and restores its own workspace | Google provider is linked, but OAuth remains unverified after the approved key-referrer correction; do not retry the denied SDK read under the same principal |
| Phone verification | Existing approved synthetic identity verifies only after exact test persona/entry is confirmed | No SMS without separate owner approval; owner privately enters any OTP |
| App Check and callable access | Valid token reaches an authorized read-only callable; missing/invalid token and missing Auth are rejected | Use read-only callable only; do not change project enforcement or expose tokens |
| Partner onboarding and verification | Existing synthetic applicant can read policy, own profile, and existing verification status | Login automatically updates profile records; no draft, consent, document, or membership writes without separate approval |
| Independent-driver workspace | Existing independent-driver UID restores only its own application and workspace | Read-only first; no new application, consent, or verification submission |
| Fleet-operator workspace | Existing operator-owner UID restores the correct operator and role | Do not create or alter operator/workspace records |
| Assigned-driver workspace | Existing assigned-driver UID sees only permitted trips/manifests and no management controls | Do not alter assignments, memberships, or driver status |
| Vehicles and drivers | Existing vehicles/drivers load only within the approved operator scope | No create/update/status changes without explicit approval |
| Assignments | Existing assignments and assigned-driver scope restore correctly | No assignment creation/end/revocation |
| Routes and fares | Existing route/fare reads are scoped to the authorized operator | No route/fare writes without separate approval |
| Trip drafts | Existing draft reads and owner-scoped draft behavior are verified | Keep all trips in DRAFT; do not publish until Passenger discovery isolation is proven |
| Manual bookings and passenger manifests | Use only pre-existing synthetic trip/passenger fixtures to verify capacity and manifest isolation | No real passenger data; no booking or manifest writes |
| Account settings | Existing profile/settings display and sign-out work | Do not update language, notifications, consent, or account-deletion state without separate approval |
| Cross-operator access rejection | An identity cannot read or change another operator's records | Use approved synthetic identities only; do not change real memberships |
| Suspended and revoked memberships | Suspended/revoked access is denied and sign-out remains available | Use existing approved synthetic cases; do not suspend or revoke any live membership |
| Session and refresh | Existing UID/workspace restore after refresh; sign-out clears the local session | Validate only after Google OAuth is unblocked and an owner-approved identity is authenticated |

Do not publish any trip until Passenger discovery isolation is independently proven. Keep private document preview, malware-scanning status, deployed Rules parity, and four high repository dependency findings as explicit blockers. The previous form selected startup-write approval while its accompanying instruction requested separate approval; treat that as ambiguous and do not authenticate until clarified.
