# Partner Web screenshot manifest

## Baseline

`before/desktop/` and `before/mobile/` contain the 17-screen pre-modernization baseline captured with isolated development fixtures.

## Modernized UI

Final evidence captured 8 December 2026 by `apps/partner-web/test/e2e/visual-evidence.spec.ts` after the dashboard, sidebar, route-title and heading-focus polish:

| Directory | Viewport | Screens |
|---|---:|---|
| `after/desktop/` | 1440x900 | All screens listed below |
| `after/mobile/` | 390x844 | All screens listed below |

| Screenshot | Screen |
|---|---|
| `login.png` | Sign-in |
| `onboarding-account.png` | New applicant onboarding |
| `verification.png` | Applicant verification |
| `operator-dashboard.png` | Operator owner dashboard |
| `independent-driver-dashboard.png` | Independent driver dashboard |
| `assigned-driver-dashboard.png` | Assigned driver dashboard |
| `trips.png` | Trip schedule |
| `create-trip.png` | Trip creation wizard |
| `vehicles.png` | Fleet |
| `drivers.png` | Drivers |
| `assignments.png` | Driver assignments |
| `routes-and-fares.png` | Routes and fares |
| `bookings.png` | Manual bookings |
| `manifest.png` | Passenger manifest |
| `profile-settings.png` | Profile and settings |
| `suspended-account.png` | Suspended account |
| `revoked-account.png` | Revoked account |

All protected screenshots use synthetic development fixtures; they contain no live operational or passenger data and are not evidence of live operational acceptance. `login.png` in the local and fixture captures shows configuration state only, while the live-development build verifies the registered Firebase project and app settings in memory. Live Firebase authentication, owner visual sign-off, and PWA installation on a device remain unverified. The existing isolated preview was not updated in this pass.
