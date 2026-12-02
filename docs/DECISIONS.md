# Decision log

| ID | Decision | Status | Rationale / constraint |
|---|---|---|---|
| D-001 | Native Kotlin/Compose passenger and partner apps; React/TypeScript/Vite Admin and Public sites | Confirmed by master spec | No cross-platform mobile framework or independent backend. |
| D-002 | Firebase/Google Cloud backend; Firestore is authoritative | Confirmed by master spec | No external database/VPS/AWS backend. |
| D-003 | Whole-trip seat inventory for MVP | Confirmed by master spec | No seat reuse across intermediate route segments. |
| D-004 | Separate public search projections and private operations/financial data | Proposed architecture | Public query data must not expose passenger PII or grant reservation authority. |
| D-005 | Inventory counters maintain total = available + held + online confirmed + manual confirmed | Proposed architecture | Shared transaction point prevents concurrent overselling. |
| D-006 | Commission begins at 500 bps, effective rule is snapshotted, centavo integer math with half-up rounding on booking total | Confirmed rate; rounding proposed | Rate remains configurable; no retroactive booking changes. |
| D-007 | Booking fee only is collected online; remainder goes directly to operator/driver; Treep bears gateway cost | Confirmed business model | No fee surcharge, wallet, split/payout requirement, or manual-booking commission. |
| D-008 | PayMongo v2 Hosted Checkout is provisional primary; Xendit is documented contingency | Proposed, provider approval pending | PayMongo supports hosted checkout/GCash/Maya/refunds; Xendit’s platform splitting is not required in MVP. Confirm merchant model and current fees before live use. |
| D-009 | 10-minute hold is soft; seats release only after safe provider terminal/expiry reconciliation | Proposed operational rule | Hosted payment may outlive application state; never release while provider payment is unresolved. |
| D-010 | Singapore regional Firestore proposed; no strict Philippines-only storage requirement | Owner selected no strict PH-only rule; region is proposed | Owner approved no residency constraint, not actual resource creation. Singapore must be approved before database provisioning. |
| D-011 | English and Filipino at launch | Owner selected | User-facing and legal strings require reviewed translation. |
| D-012 | Cancellation schedule from master spec remains provisional | Confirmed provisional status | Counsel/owner must approve before production; policy is configurable and versioned. |
| D-013 | Three Firebase projects with proposed IDs treep-dev, treep-staging, treep-prod | Proposed | IDs globally unique; no projects created pending owner authorization. |
| D-014 | Use supplied logo asset unchanged as visual reference | Confirmed by master spec and workspace | No replacement or redesign without approval. |
| D-015 | Numeric infrastructure total is not yet a forecast | Proposed evidence rule | No pilot traffic, Maps request profile, or document retention volumes supplied; cost model states assumptions and formula. |
| D-016 | Development clients use `demo-treep` and local Firebase emulators | Implemented in Phase 1 | Client bootstrap rejects emulator mode with any non-`demo-*` project; dev Android variants use the Android Emulator host. No production Firebase config is committed. |
| D-017 | Initial Firestore and Storage rules deny all reads and writes | Implemented in Phase 1 | No role/rules policy was approved for a product flow yet. Add only with matching emulator tests in a later phase. |
| D-018 | Pin the Phase 1 toolchain in Gradle and npm lockfiles | Implemented in Phase 1 | Stable versions are documented in TECH_STACK.md; wrapper and lockfiles keep builds reproducible. |
| D-019 | No Firebase project/resource creation or deploy is part of Phase 1 | Confirmed by existing provisioning gates | Proposed aliases and local emulators are sufficient for foundation work; owner approval remains required before resource provisioning. |

## Open decisions and gates

1. Confirm merchant legal structure and obtain PayMongo underwriting approval; use Xendit only if PayMongo cannot support the approved arrangement.
2. Owner approves Firestore region, unique project IDs, billing and resource creation before provisioning.
3. Counsel approves marketplace/carrier responsibilities, document checklist, privacy/retention, consumer terms/refunds, and tax/payment accounting.
4. Product owner supplies first pilot province/routes/operators, support contact/domain, and numerical service/cost targets.
5. Owner confirms logo usage rights and final design token sampling before asset export.
6. Choose measurable cost scenario traffic and operator/consumer volume from pilot plan.
