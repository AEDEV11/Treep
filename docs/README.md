# Treep planning packet

**Status:** Architecture and planning documents remain the product baseline. Phase 1 foundation code and verification are complete and awaiting owner review. Phase 2 has not started; production Firebase resources and product workflows have not been created.

This packet translates the Treep master specification into a traceable product, architecture, data, security, finance, UX, delivery, and launch baseline. Requirements not yet confirmed by the owner, a payment provider, or qualified Philippine counsel are marked as assumptions or launch gates. The repository root [README.md](../README.md) covers build and local development commands.

## Reading order

1. Product context: PROJECT_OVERVIEW, PRODUCT_REQUIREMENTS, SOFTWARE_REQUIREMENTS.
2. System and build decisions: SYSTEM_ARCHITECTURE, TECH_STACK, FIREBASE_SETUP, DEPLOYMENT_GUIDE.
3. Data and authority boundaries: FIRESTORE_SCHEMA, FIRESTORE_INDEXES, ROLE_PERMISSION_MATRIX, SECURITY_ARCHITECTURE.
4. Commercial and trip lifecycles: BOOKING_ENGINE, STATE_MACHINES, PAYMENT_INTEGRATION, CLOUD_FUNCTIONS_API.
5. User experience and quality: UI_UX_GUIDELINES, SCREEN_SPECIFICATIONS, DESIGN_SYSTEM, TESTING_STRATEGY.
6. Readiness and execution: COST_ESTIMATION, LEGAL_REQUIREMENTS, IMPLEMENTATION_PLAN, DECISIONS, PROGRESS, CHANGELOG.

## Evidence labels

- **Confirmed:** explicitly stated in the owner’s master specification or subsequently confirmed by the owner.
- **Proposed:** a concrete design default to make the MVP implementable; it is not a claim of legal or commercial approval.
- **Gate:** an external approval or fact that must be confirmed before the affected production activity.

Owner-provided language and region choices: bilingual English and Filipino; no strict Philippines-only storage rule. The proposed regional database location is Singapore. Production resource creation still requires owner approval.

## Source freshness

Vendor documentation and published pricing links are dated 2 December 2026. Recheck release, pricing, account eligibility, and regulatory sources before implementation or launch. See TECH_STACK, PAYMENT_INTEGRATION, FIREBASE_SETUP, COST_ESTIMATION, and LEGAL_REQUIREMENTS.
