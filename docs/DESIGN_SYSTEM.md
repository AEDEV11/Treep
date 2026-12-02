# Design system

## Brand reference and tokens

Use assets/branding/treep_logo.png as the official source. Preserve its blue rounded T and golden road mark; do not redraw or replace without owner approval. Export platform-specific adaptive icons and splash assets from the approved artwork while maintaining safe zones and transparency.

| Token | Default |
|---|---|
| Brand blue | #1455D9 |
| Deep blue | #004BE8 |
| Road gold | #FFB000 |
| Primary text | #0F172A |
| Muted text | #475569 |
| Light background | #F8FAFC |
| Surface | #FFFFFF |
| Success | #16A34A |
| Error | #DC2626 |
| Warning | #B45309 |
| Focus ring | Deep blue with visible offset |

Gold is decorative/illustrative and is not used as low-contrast body text on white. Check semantic color pairs in both themes before release. Values are proposed defaults; sample the logo asset in design tooling before token lock.

## Typography and layout

Use rounded, highly legible sans-serif text with full English/Filipino glyph support. Android default family is Roboto/system; web uses a matching system sans stack unless an approved licensed brand font is supplied. Establish named display/title/body/label styles; use tabular numerals for fares and seats. Do not use decorative display type for prices or instructions.

Spacing scale: 4, 8, 12, 16, 24, 32, 48 dp (web uses corresponding responsive rem tokens). Corner radii: 8 for controls, 12 for inputs, 16 for cards, 24 for sheets/large surfaces. Standard controls and touch targets are at least 48 dp. Use restrained tonal elevation and consistent 1 dp dividers; no glassmorphism or heavy gradients.

## Components

Shared components: primary/secondary/text/destructive buttons; text/phone/date/address inputs; trip and booking cards; fare breakdown; verified badge; status pill with text/icon; seat availability; list row; vehicle/photo tile; route stop timeline; manifest row; filter/sort chip; bottom navigation; responsive admin navigation; bottom sheet; dialog; snackbar; skeleton; empty/error/offline state; notification row; QR/boarding credential container.

Each component has enabled, disabled, loading, focused, error, and accessibility states where relevant. The two Android apps share brand tokens/components but retain distinct role navigation and operational hierarchy.

## Themes and adaptations

Support light and dark theme with semantic surface/text/status tokens. Android must handle edge-to-edge insets, gesture navigation, adaptive launcher icons, compact/expanded layouts, large font scale, and portrait-first flows. Web must support mobile through desktop widths, keyboard/focus, reduced motion, and accessible tables/forms. Use responsive tables or detail panels on narrow admin screens.

## Ownership and approval

Design tokens are proposed from owner-provided colors and visual description. Final color extraction, font licensing, icon artwork, and splash treatment need owner/design approval. Do not produce a replacement logo.
