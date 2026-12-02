# Treep planning packet

**Status:** Phase 1 was conditionally approved and Phase 2 — identity and verification — has been implemented under explicit owner authorization. Phase 2 is awaiting final review. Phase 3 has not started and requires explicit owner approval. No production Firebase resource or product deployment has been created.

This documentation follows the Treep master specification and records both the approved baseline and actual Phase 1/Phase 2 implementation. Requirements not confirmed by the owner, a payment provider, or qualified Philippine counsel remain proposals or launch gates. The repository root [README.md](../README.md) covers build and local emulator commands; [PROGRESS.md](PROGRESS.md) records verification evidence and limits.

## Reading order

1. Product context: PROJECT_OVERVIEW, PRODUCT_REQUIREMENTS, SOFTWARE_REQUIREMENTS.
2. System and build decisions: SYSTEM_ARCHITECTURE, TECH_STACK, FIREBASE_SETUP, DEPLOYMENT_GUIDE.
3. Data and authority boundaries: FIRESTORE_SCHEMA, FIRESTORE_INDEXES, ROLE_PERMISSION_MATRIX, SECURITY_ARCHITECTURE.
4. Commercial and trip lifecycles: BOOKING_ENGINE, STATE_MACHINES, PAYMENT_INTEGRATION, CLOUD_FUNCTIONS_API.
5. User experience and quality: UI_UX_GUIDELINES, SCREEN_SPECIFICATIONS, DESIGN_SYSTEM, TESTING_STRATEGY.
6. Readiness and execution: COST_ESTIMATION, LEGAL_REQUIREMENTS, IMPLEMENTATION_PLAN, DECISIONS, PROGRESS, CHANGELOG.

Phase 2 schema/security/API documents describe only implemented identity and verification collections/functions. Trip, booking, payment and operator-management documents remain future design where explicitly marked.

## Evidence labels

- **Confirmed:** explicitly stated in the owner’s master specification or subsequently confirmed by the owner.
- **Proposed:** a concrete design default to make the MVP implementable; it is not a claim of legal or commercial approval.
- **Gate:** an external approval or fact that must be confirmed before the affected production activity.

Owner-provided language and region choices: bilingual English and Filipino; no strict Philippines-only storage rule. The proposed regional database location is Singapore. Production resource creation still requires owner approval.

## Source freshness

Vendor documentation and published pricing links are dated 2 December 2026. Recheck release, pricing, account eligibility, and regulatory sources before implementation or launch. See TECH_STACK, PAYMENT_INTEGRATION, FIREBASE_SETUP, COST_ESTIMATION, and LEGAL_REQUIREMENTS.
