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
