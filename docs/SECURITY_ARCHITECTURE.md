# Security architecture

## Security boundaries

Firebase Authentication identifies a user. Server-managed custom claims identify platform-level privileges only where needed; operatorMembers records represent tenant membership and granular scope. Requests cannot assign themselves roles, memberships, approval, payment state, or inventory. Admin SDK bypasses Firestore Rules, so each privileged function independently authenticates and authorizes.

## Firestore

Begin with deny-all rules. Permit only explicitly public, sanitized published trip projections. Passenger access is limited to their own bookings and related allowed status; operator members see only records for their organization and scope; drivers see only currently assigned trip operations data. Payment and refund detail, commission settings, financial ledger, audit log, verification decisions, authoritative inventory, and role assignments are server-only. Constrain query shapes so rules can prove allowed access; do not use collection-wide reads.

## Storage

Verification documents use private paths scoped by request/subject, strict MIME/size validation, authenticated uploads to an untrusted/quarantine state, malware/content review as appropriate, and short-lived authorized reads. Only assigned verification staff and super admins can review. Public vehicle images are separate reviewed assets. Never make document buckets or paths public; avoid long-lived download URLs for identity files.

## API and payment

Apply App Check to mobile and web, rate limit sensitive callable operations, validate typed inputs and amounts, use idempotency keys, structured errors and correlation IDs, and audit sensitive operations. Payment secrets/webhook secrets are in Secret Manager. Webhooks verify provider signatures on raw request bytes, verify merchant/environment/reference/amount/currency/status, deduplicate event IDs, persist event history, and reconcile by provider API. Client redirects do not prove payment. External calls stay outside Firestore transaction retry callbacks.

## Identity and operations

Use Play Integrity for production Android App Check; use appropriate reCAPTCHA/App Check provider for web. Restrict Google Maps keys by app ID/signing cert, allowed APIs, HTTP referrer and environment. Use least-privilege IAM, separate Firebase projects, protected CI secrets, key rotation, dependency updates, log redaction, and monitoring alerts. Do not log OTPs, payment secrets, government IDs, full addresses, or provider payloads containing unnecessary PII.

## Privacy and incident handling

Collect minimum operational passenger data, use generic push payloads, define consent and deletion flows, retention and access reviews, incident owner, escalation contacts, and breach notification process with counsel. Do not implement continuous location tracking in the MVP. The legal/privacy duties and timelines must be confirmed from current Philippine law and NPC guidance before launch.

## Required security verification

Firebase Emulator Suite tests must prove anonymous users cannot read private data; passengers cannot access another booking; operators cannot access another operator; drivers cannot access unassigned manifests or finance; clients cannot write payment, commission, refund completion, approval, role, inventory, or audit fields; and Storage rejects unauthorized/private-document access. Add abuse tests for replay, duplicate requests, enumeration, stale claims/memberships, oversized uploads, and webhook signature failures.
