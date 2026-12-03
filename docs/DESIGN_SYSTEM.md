# Design system

## Brand reference and tokens

Use assets/branding/treep_logo.png as the official source. Preserve its blue rounded T and golden road mark; do not redraw or replace without owner approval. Export platform-specific adaptive icons and splash assets from the approved artwork while maintaining safe zones and transparency.

| Token | Default |
|---|---|
| Brand blue | #1455D9 |
| Deep blue | #004BE8 |
| Road gold | #FFB000 |
| Primary text | #0F172A |
| Muted text | #65748A (Admin contrast-safe light token) |
| Light background | #F8FAFC |
| Surface | #FFFFFF |
| Success | #166534 |
| Error | #B42318 |
| Warning | #92400E |
| Information | #1E40AF |
| Focus ring | Deep blue with visible offset |

Gold is decorative/illustrative and is not used as low-contrast body text on white. These web colors and the Plus Jakarta Sans family match the current Public site tokens.

## Typography and layout

Use rounded, highly legible sans-serif text with full English/Filipino glyph support. Android and Public web use Plus Jakarta Sans; Android bundles the variable font with its SIL Open Font License notice in `core/designsystem/src/main/OFL-Plus-Jakarta-Sans.txt`, and the web license notice is `apps/public-web/public/fonts/OFL-Plus-Jakarta-Sans.txt`. Android defines named Material display/title/body/label styles and a tabular-numeral helper for amounts and counts. Do not use decorative display type for prices or instructions.

Spacing scale: 4, 8, 12, 16, 24, 32, 48 dp (web uses corresponding responsive rem tokens). Android also defines 2 dp and 20 dp layout steps. Corner radii: 10 for controls, 12 for inputs/buttons, 16 for cards, 24 for sheets/large surfaces. Standard controls and touch targets are at least 48 dp. Use restrained tonal elevation and consistent 1 dp dividers; no glassmorphism or heavy gradients.

## Components

Shared components: primary/secondary/text/destructive buttons; text/phone/date/address inputs; trip and booking cards; fare breakdown; verified badge; status pill with text/icon; seat availability; list row; vehicle/photo tile; route stop timeline; manifest row; filter/sort chip; bottom navigation; responsive admin navigation; bottom sheet; dialog; snackbar; skeleton; empty/error/offline state; notification row; QR/boarding credential container.

Each component has enabled, disabled, loading, focused, error, and accessibility states where relevant. The two Android apps share brand tokens/components but retain distinct role navigation and operational hierarchy.

## Themes and adaptations

Android must handle light and dark themes with semantic surface/text/status tokens, edge-to-edge insets, gesture navigation, adaptive launcher icons, compact/expanded layouts, large font scale, and portrait-first flows. The current Public and Admin web experiences use the Public site's light palette. Web must support mobile through desktop widths, keyboard/focus, reduced motion, and accessible tables/forms. Use responsive tables or detail panels on narrow admin screens.

## Ownership and approval

The Public site is the visual source of truth for the Admin web tokens. The supplied logo source remains unchanged. Android palette adaptations and any new icon artwork still need owner/design approval.

## Public web tokens

`apps/public-web/src/styles.css` defines semantic public-site tokens for Treep blue, deep blue, road gold, ink, muted text, cloud, surface, borders, status colors, font, container width, radii, shadows, and motion timing. The Admin imports the shared branding package for locally hosted Plus Jakarta Sans and Treep semantic colors, then adds admin-specific layout and workflow styles. Both web apps use the same approved Treep blue/gold mark and color direction.

Treep blue is the primary action color; golden yellow is a limited accent and is not used for small text on white. Body text and status labels meet contrast requirements tested with axe on the Public routes. The official logo source remains unchanged; header/footer WebP, favicon, touch icon, and social card are derived exports.

The static Public pages use browser-native progressive enhancement: the HTML is complete before JavaScript, and below-the-fold home sections use `content-visibility` with reserved intrinsic sizes. Print styles reveal all sections and remove navigation-only controls. Keep visible content and anchor behavior intact when changing these optimizations.

## Super Admin workspace validation

The Admin workspace uses the shared Treep blue/gold mark and Plus Jakarta Sans while keeping the Public light palette. Muted Admin text uses `--treep-muted-light: #65748A` so small labels meet readable contrast on white. Status is always communicated with text and icon as well as color. Keyboard focus is visible; dialogs and drawers manage Escape behavior and restore focus to their opener.

Responsive queue filters reflow before they collide, and the narrow queue layout prioritizes applicant, status and action information. Queue and application details were checked at 1920×1080, 1440×900, 1280×800, 1024×768, 768×1024 and 390×844. No horizontal overflow or clipped content was found. Axe returned zero WCAG 2.2 AA violations on the tested Admin states; see the synthetic screenshots in `screenshots/super-admin-emulator-validation/`.

## Android Compose implementation

The shared `:core:designsystem` module maps the current `packages/branding/tokens.css` palette into semantic light and dark Material 3 and Treep extended color schemes. Plus Jakarta Sans, tabular numerals, spacing, radii, border, elevation, motion, minimum touch-target, and system bar icon-appearance tokens are defined in `TreepTheme.kt`. Reusable Compose controls, forms, layout, domain, and feedback components are grouped in the same module; app and identity behavior remains in their owning modules.

`TreepIcons.kt` contains 24 dp rounded-stroke vectors with 2 dp strokes and no icon dependency. Keep the Google sign-in mark isolated from Treep icon styling and preserve Google's official multicolor treatment. The original logo copy in the design-system resources must match the approved artwork hash.

On 3 December 2026, `:core:designsystem:assembleDebug` succeeded and `:core:designsystem:testDebugUnitTest` passed 3/3. The component catalog preview rendered in light and dark themes, and both app workspace previews rendered in light and dark themes for visual review. These previews do not replace connected-device validation.
