# Firestore indexes — Phase 2

`firebase/firestore.indexes.json` is the implemented index manifest for current Phase 2 callable queries. It has been deployed to the live-development `(default)` database in `treep-c0e36`; readback on 2 December 2026 showed all **13 composite indexes `READY`**. Local emulator tests continue to use `demo-treep`. The manifest is authoritative for fields/directions. All list APIs are capped and cursor-paginated.

## Implemented query families

| Collection | Query | Manifest support |
|---|---|---|
| `verificationRequests` | Applicant's recent/current requests ordered by update time | `applicantUid ASC, updatedAt DESC` |
| `verificationRequests` | Admin queue by status and submitted date; by partner type/date; combined status/type/date | Separate composites for each pair and status+type+submittedAt |
| `verificationRequests` | Prefix search on normalized `applicantNameSearch`, optionally combined with status/type | Firestore's built-in single-field index plus status/type composites with normalized search field |
| `verificationRequests` | Expiry maintenance by status and update time | `status ASC, updatedAt ASC` |
| `verificationDocuments` | Submission completeness and document replacement within a request/revision/category/status | Request/revision/status and request/revision/category/status composites |
| `verificationDocuments` | Documents by request ordered by creation time | `requestId ASC, createdAt ASC` |
| `verificationEvents` | Request history newest first | `requestId ASC, createdAt DESC` |
| `operatorMembers` | Current memberships for a UID | `uid ASC, status ASC` |

The Admin queue supports status, partner type, submitted date range and normalized name-prefix search, 20 rows per page, stable cursor continuation. Firestore may request an additional composite after a concrete query combination; add only the index required by that query and test it locally. No index is required by the dashboard counts because it uses bounded aggregate queries by status.

## Future queries

The original trip search, vehicles, drivers, routes, trips, bookings, payments, support, reviews, notifications and audit reporting index proposals are not indexes for Phase 2. Add them with the corresponding approved phase and bounded query implementation. Do not treat this file as evidence that those collections or workflows exist.

## Operations

Index storage and write amplification must be included in production cost review. The live development deployment removed a redundant single-field composite index for `applicantNameSearch`; Firestore provides that single-field index automatically. No staging or production index was created. Review Firestore's required index error for any newly added query and commit the manifest change with emulator tests.
