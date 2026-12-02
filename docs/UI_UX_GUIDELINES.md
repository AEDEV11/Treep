# UI/UX guidelines

## Experience principles

Make route, date, availability, total fare, online booking fee, and remaining amount immediately understandable. Keep one clear primary action per screen. Use original Treep layouts with the supplied logo; inspiration may inform clarity, never copy another transport product’s identity. Do not show fabricated availability, star ratings, reviews, popular-route counts, or promotional claims.

Passenger flows minimize steps and explain pickup/drop-off coverage before payment. Partner flows prioritize today’s trip, manifest and next operational task. Admin screens make current record state, actor, reason, money movement, and audit trail visible before sensitive actions.

## Visual and content rules

Use the logo’s blue and gold road mark as the official brand reference. Default colors and tokens live in DESIGN_SYSTEM.md. Use gold as an accent, not small text on white. Keep labels concise and human; define booking fee and amount payable directly to driver plainly. Display dates in Asia/Manila locale, PHP with centavo precision where relevant, and clear status text plus icon/color.

All user-facing strings are resource-driven and available in English and Filipino. Never concatenate translated sentences from fragments. Provide equivalent validation/errors and legal-consent copy in both languages. Unreviewed translations are marked draft and cannot be treated as approved legal text.

## Interaction and state

Every data view has loading, empty, retryable error, and stale/offline states. Distinguish no results from a failed query. Preserve safe search form input across retry. Explain why a location is outside coverage and offer correction. Checkout presents a confirm summary and current hold deadline. A redirect return says payment is being verified until backend state is authoritative.

Use confirmation dialogs for cancellation, trip cancellation, irreversible verification decisions, refunds, commission changes, membership revocation, and sensitive admin actions. Show the consequences and require a reason where policy requires one. Use snackbars for short non-critical feedback, not to represent payment/booking truth.

## Accessibility and motion

Meet WCAG 2.2 AA for web and Android accessibility practices: contrast, scalable text, semantic labels, keyboard navigation/focus, screen-reader order, non-color status, minimum 48 dp Android targets, and reduced-motion support. Animations are short and purposeful, never delay booking or status display. Use edge-to-edge Android layout and handle system bars/insets on gesture and three-button navigation.

## Privacy in the interface

Only show contact/address fields to roles who need them for a current booking. Mask sensitive identifiers in support/admin lists. Push notifications carry generic text and an authenticated deep link. Ask location permission only when the user chooses current location; offer manual entry. No continuous background tracking.
