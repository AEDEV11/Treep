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
| M14 preview | Separate isolated Hosting preview approved and deployed | Passed: isolated preview deployed and 390/768/1440/1920px browser smoke, PWA, service worker, and Axe checks completed. Preview-host Auth/App Check/API-key additions await owner approval before authenticated requests |
| M15 live Firebase | Owner-authorized identities and synthetic controlled data | Blocked; controlled scenarios prepared below, no live mutations performed |
| M16 visual acceptance | Explicit owner desktop/mobile/role sign-off | Pending |
| M17 production | Legal, security, accessibility and deployment approval | Blocked |
| M18 Android retirement | Separate owner decision after parity proof | Not applicable until acceptance |

No milestone is complete only because it builds. Existing Phase 3 blockers remain documented until independently resolved.

## M15 prepared controlled acceptance scenarios

These are test plans only. No live authentication challenge, record read outside the authorized infrastructure checks, or operational mutation was performed. Before each scenario, record the owner-approved synthetic UID and exact records, confirm cost and cleanup/retention, and obtain separate approval for the specific live action.

| Scenario | Safe acceptance evidence | Guard |
|---|---|---|
| Google sign-in and existing-account restoration | Existing synthetic UID, profile, and authorized Partner membership restore without duplicate registration | No account creation or credential changes without approval |
| Phone verification and App Check | Approved fictional test entry, valid App Check token, and protected callable rejection when the token is absent/invalid | Verify the exact test entry and persona first; owner privately enters each OTP; never bypass App Check |
| Profile and policy | Current policy versions and own-profile updates persist and reload | Use only the approved synthetic account |
| Verification workflow | Draft, required-document checklist, submission, and actual status are read back | Preserve the quarantined document; do not upload, preview, or submit new documents until malware scanning and preview blockers are resolved |
| Dashboard and operations | Dashboard, vehicles, drivers, assignments, routes/fares, and a trip draft obey the approved operator scope | Use only approved synthetic records; keep trips in DRAFT |
| Bookings and manifest | Capacity validation and manifest scope are checked against approved synthetic trip data | No real passenger data; separate approval required before creating a booking |
| Profile settings | Language and notification preferences persist for the synthetic account | No real notification or SMS delivery |
| Authorization rejection | Cross-operator, assigned-driver, revoked, and suspended identities are denied out-of-scope operations | Use pre-approved synthetic identities; do not alter real memberships |
| Session and direct navigation | Session restoration, sign-out, refresh, and protected deep links preserve server-authoritative authorization | No URL or client-state bypass is accepted as evidence |

Do not publish any trip until Passenger discovery isolation is independently proven. Keep private document preview, malware-scanning status, and deployed Rules parity as explicit blockers.
