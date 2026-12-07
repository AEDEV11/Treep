# Public Website Journey Continuation

## Recovered state

- The existing feature branch is `feat/public-web-journey-experience`.
- Codex had implemented the continuous homepage road, branded van, React enhancement, prerender enhancement, responsive road styling, and initial journey Playwright coverage.
- The implementation remains on the Public Website only. Passenger, Partner, Admin, Firebase, and CI configurations were not modified.
- The worktree already contained implementation changes and visual QA screenshots when continuation began.

## Completed

- Recovered the branch, modified files, untracked files, and existing visual screenshots.
- Built and prerendered the Public Website successfully.
- Verified 22 public-site Playwright tests pass and 1 Hosting-only test is skipped in the local dev configuration.
- Verified the journey unit and browser tests pass, including reverse scroll, layout resize, FAQ height changes, refresh, and reduced motion.
- Added duplicate-init protection so repeated journey enhancement calls clean up existing listeners and observers before creating another lifecycle.
- Added geometry assertions covering left and right road control regions.
- Preserved the existing static HTML, legal routes, SEO metadata, and no-JavaScript homepage behavior.

## Architecture decisions

- The road is an absolutely positioned SVG centered over the complete homepage.
- All road strokes and the van share a measured SVG centerline.
- Vanilla scroll listeners and `requestAnimationFrame` update van position without React rerenders.
- `ResizeObserver` recalculates measured geometry for section and FAQ height changes.
- React development mode and prerendered production mode share the same `enhanceJourney` lifecycle.
- Reduced-motion mode keeps the van stationary at the start point.

## Validation

- Public Website production build: pass.
- Prerendering: pass for `/`, privacy, terms, account deletion, and 404.
- Public Website Playwright suite: 22 pass, 1 local-only skip.
- TypeScript compilation: pass as part of the production build.
- Automated accessibility scans: pass for public and legal routes in the existing suite.
- Representative widths: 1920, 1440, 1280, 1024, 768, 430, 390, and 320 px reported no horizontal overflow.
- Browser console validation: pass.
- JavaScript-disabled homepage: pass.

## Remaining work

- Firebase Hosting preview is deployed for visual owner review.
- Visual acceptance of the generated desktop and mobile screenshots remains with the owner.
- Live route, pricing, app-store, and coverage claims remain intentionally excluded.

## Preview deployment

- Project: `treep-c0e36`
- Public Hosting site/target: `treep-c0e36` / `public`
- Channel: `journey-experience`
- Preview URL: https://treep-c0e36--journey-experience-uzsdl35g.web.app
- Preview expiry: 2026-12-14 15:09:15
- Release/version: `37e822f482841f8f`
- Deployment scope: Public Hosting preview only. No production promotion or backend resources were deployed.
- Preview route responses: `/`, privacy, terms, and account deletion returned HTTP 200; unknown route behavior remained HTTP 404.
- Preview Playwright suite: 23 tests passed.
- Fresh deployed screenshots: `docs/screenshots/journey-experience/preview/`

## Key files

- `apps/public-web/src/components/journey/JourneyRoad.tsx`
- `apps/public-web/src/journey/enhanceJourney.ts`
- `apps/public-web/src/journey/journeyGeometry.ts`
- `apps/public-web/src/journey/journeyProgress.ts`
- `apps/public-web/src/journey.css`
- `apps/public-web/tests/e2e/journey.spec.ts`
- `docs/screenshots/journey-experience/`

## Public Website 2.1 visual upgrade

- Preserved the existing 2.0 road geometry and scroll animation architecture.
- Redesigned the hero headline as “Your destination. Your journey. Your Treep.”
- Added a provincial-road vector landscape and richer pickup scene.
- Enhanced the road with shoulder, shadow, asphalt, completed-route, and checkpoint layers.
- Replaced the van with a more detailed top-down passenger van illustration.
- Added a fixed journey tracker with current stop, percentage, progress bar, and checkpoint navigation.
- Added 10 SVG stop checkpoints synchronized to the homepage sections.
- Redesigned the closing section as a destination-arrival state.
- Added restrained app-preview depth and section-active styling.
- Added a mobile 3px journey progress bar below the fixed header to avoid content overlay.
- Captured 2.1 before and after desktop/mobile screenshots at 1440, 768, 390, and 320 px.

Validation:
- Production build is required after the final 2.1 source changes.
- Full local Playwright suite: 23 passed and 1 Hosting-only test skipped.
- Journey tracker test, road geometry test, reverse scroll test, reduced motion test, accessibility tests, and overflow tests pass.

Preview status:
- Public preview URL: https://treep-c0e36--journey-experience-uzsdl35g.web.app
- Channel: `journey-experience`
- Approved owner-accepted version: `72e237ed9e97c589`
- Preview expiry: 2026-12-14 16:16:45
- Scope: Public Hosting target only.
- Deployed preview Playwright suite: 24 passed.

## Final 2.1 acceptance closeout

- Owner visual acceptance: approved.
- Production deployment: not approved.
- Source/deployed correspondence: the deployed homepage index and entry assets matched local build artifact SHA-256 hashes.
- Live `index.html` SHA-256: `7ede218031a9387bee54e1c96c404ab3df68cfd5f1321b68180384943751282c`
- Live entry JS SHA-256: `727463dff9d3088dd6d0f1fe021e3aebe263db6b8f8b82a8f5c383decb0fa485`
- Live stylesheet SHA-256: `b9bfb020ea3a3efd1ad846cf1518b24082c6fb061276d71416f0508c426b95fa`
- Journey enhancement SHA-256: `930e83558b0581675d869b344ea7e50cf6ea0a188f3702b0016eff1b9f6f5936`
- React application SHA-256: `2b3330e0d16edb98ae63b9467e0fd5fea805d301d071ce18abfd06ab25527dd1`
- Final production build: TypeScript and Vite prerender passed.
- Final local CI Playwright suite: 23 passed, 1 Hosting-only test skipped.
- Final deployed Playwright suite: 24 passed.
- Automated accessibility: passed for the homepage and all legal routes.
- No unresolved source TODO/FIXME or ad-hoc debug logging found in Public Website source/tests.
- No new dependencies or dependency manifest changes were introduced.
