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
| M14 preview | Separate isolated Hosting preview approved and deployed | Pending/approval required |
| M15 live Firebase | Owner-authorized identities and synthetic controlled data | Blocked |
| M16 visual acceptance | Explicit owner desktop/mobile/role sign-off | Pending |
| M17 production | Legal, security, accessibility and deployment approval | Blocked |
| M18 Android retirement | Separate owner decision after parity proof | Not applicable until acceptance |

No milestone is complete only because it builds. Existing Phase 3 blockers remain documented until independently resolved.
