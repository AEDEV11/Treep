# UI/UX guidelines

## Experience principles

Make route, date, availability, total fare, online booking fee, and remaining amount immediately understandable. Keep one clear primary action per screen. Use original Treep layouts with the supplied logo; inspiration may inform clarity, never copy another transport product’s identity. Do not show fabricated availability, star ratings, reviews, popular-route counts, or promotional claims.

Passenger flows minimize steps and explain pickup/drop-off coverage before payment. Partner flows prioritize today’s trip, manifest and next operational task. Admin screens make current record state, actor, reason, money movement, and audit trail visible before sensitive actions.

The current Super Admin web navigation exposes only the implemented Dashboard and Verification requests workflows. Use the Public site's Plus Jakarta Sans, blue/gold identity, light surfaces, restrained radii and simple icons. Dashboard values must come from existing count and list callables; do not present a total that the backend does not return. Verification tables preserve callable filters and cursor pagination, and private files are read through authenticated Storage access. Sensitive review actions show the consequence and the submitted reason before they are sent.

## Visual and content rules

Use the logo’s blue and gold road mark as the official brand reference. Default colors and tokens live in DESIGN_SYSTEM.md. Use gold as an accent, not small text on white. Keep labels concise and human; define booking fee and amount payable directly to driver plainly. Display dates in Asia/Manila locale, PHP with centavo precision where relevant, and clear status text plus icon/color.

Android strings remain resource-driven for English and Filipino. The Public website currently publishes English (`en`) and has a typed Filipino (`fil`) copy catalog with English fallback; no partial Filipino toggle is exposed while translation is pending. Never concatenate translated sentences from fragments. Review legal and consent translations as complete documents before use; unreviewed translations are drafts, not approved legal text.

## Interaction and state

Every data view has loading, empty, retryable error, and stale/offline states. Distinguish no results from a failed query. Preserve safe search form input across retry. Explain why a location is outside coverage and offer correction. Checkout presents a confirm summary and current hold deadline. A redirect return says payment is being verified until backend state is authoritative.

Use confirmation dialogs for cancellation, trip cancellation, irreversible verification decisions, refunds, commission changes, membership revocation, and sensitive admin actions. Show the consequences and require a reason where policy requires one. Use snackbars for short non-critical feedback, not to represent payment/booking truth.

## Accessibility and motion

Meet WCAG 2.2 AA for web and Android accessibility practices: contrast, scalable text, semantic labels, keyboard navigation/focus, screen-reader order, non-color status, minimum 48 dp Android targets, and reduced-motion support. Animations are short and purposeful, never delay booking or status display. Use edge-to-edge Android layout and handle system bars/insets on gesture and three-button navigation.

## Privacy in the interface

Only show contact/address fields to roles who need them for a current booking. Mask sensitive identifiers in support/admin lists. Push notifications carry generic text and an authenticated deep link. Ask location permission only when the user chooses current location; offer manual entry. No continuous background tracking.

## Public website and legal reading

The Public site speaks to passengers, independent drivers and fleet operators; it must not read like a developer or Firebase product page. Keep pre-launch status clear and describe unimplemented search, booking and partner tools as planned. Do not imply availability, safety, regulatory approval, earnings, routes, fares, user counts, reviews or partnerships that have not been verified. Do not use text emoji or unapproved sign-up/contact forms.

Use Plus Jakarta Sans and the existing blue/gold Treep identity. Maintain generous whitespace and a route-inspired illustration, with no fake app screenshots or app-store actions. Keep the header and footer consistent across pages. The responsive navigation uses keyboard focus, Escape to close and focus restoration. Legal pages retain visible full text, section anchors, a collapsible mobile table of contents, reading progress and print styles; never hide legal conditions in accordions. All reveal effects must leave content visible with reduced motion enabled.

Web checks cover 320–1920px widths, direct refresh on legal routes, keyboard operation, reduced motion, no horizontal overflow, no text emoji, and axe WCAG 2.2 AA scans. These tests supplement manual visual review and do not constitute a legal or accessibility certification.
