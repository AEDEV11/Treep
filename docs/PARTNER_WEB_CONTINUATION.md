# Partner Web continuation

## Branch and baseline

- Branch: `feat/partner-web-pwa`
- Baseline: latest synchronized `main`
- Native Android application remains unchanged and retained.
- Untracked `core/common/bin/` is excluded.

## Current milestone

- M0 repository audit and parity analysis: complete and committed.
- M1 Partner workspace foundation: strict React/TypeScript/Vite build passes; shared branding and Firebase bootstrap are connected; PWA manifest/service worker shell is present.
- M2 application shell: desktop sidebar, compact mobile bottom navigation, responsive cards/forms, status states, approved brand assets, and reduced-motion support implemented.
- M3 authentication/identity: Google sign-in and Firebase phone OTP entry are integrated; Auth state, profile synchronization, and server-derived Partner access gate are implemented.
- M4 beginner setup: independent-driver/fleet-role selection and existing verification-status continuation are integrated behind server responses.
- M5–M10 operations: dashboard, vehicles, drivers, assignments, routes, guided trip drafts, manual bookings, manifests, profile language, notification preferences, and account-deletion request UI are implemented behind existing callables.
- M11 PWA: manifest, approved brand icons, static service-worker shell, and safe-update registration are implemented.
- M12 local quality: strict build passes and 3 Partner domain unit tests pass. Chrome runtime/visual/Axe validation is blocked because no Chrome executable is available.
- M13 CI: Partner build and unit test steps added to the existing web/emulator job; dependency audit thresholds remain unchanged.
- Existing live Phase 3 blockers remain retained.

## Exact next step

Complete M5 role-specific dashboard and the remaining guided operational workflows: vehicles, drivers, assignments, routes, trips, bookings, and manifests.
