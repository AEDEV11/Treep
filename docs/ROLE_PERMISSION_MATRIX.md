# Role and permission matrix — Phase 2

Authentication establishes a Firebase UID, not authorization. A user may use Passenger capability and apply for Partner verification on the same UID. Partner sign-in alone grants no partner status. Platform roles are server-controlled custom claims with a version stored on the profile; operator roles/scopes are server-controlled Firestore memberships.

| Capability | Passenger / unverified user | Applicant | Approved independent driver / fleet owner | Invited assigned driver | Verification staff | Support staff | Super admin |
|---|---|---|---|---|---|---|---|
| Public completed profile | Read | Read | Read | Read | Read | Read | Read |
| Own `users/{uid}` profile | Read; update via callable | Same | Same | Same | Same | Same | Same |
| Terms/privacy and notification preferences | Own callable workflows | Same | Same | Same | Same | Same | Same |
| Publicly browse Passenger shell | Yes without sign-in | Yes | Yes | Yes | Yes | Yes | Yes |
| Create/update partner application | No | Own draft/revision | Eligible resubmission only | No self-assignment | No | No | No by default |
| Upload/read verification docs | No | Own; upload only editable request | Own submitted records | No | Assigned review only | No | Authorized all cases |
| See review queue counts and paginated cases | No | No | No | No | Yes, minimal queue data | No | Yes |
| Read full verification details and documents | Own status only | Own submission summary | Own status only | No | Assigned case only | No | Yes |
| Start/review/approve/reject/request info | No | No self-approval | No | No | Assigned case; reason required for decision | No | All cases; reason required |
| Suspend partner/operator | No | No | No | No | No | No | Yes, reason required |
| Create/revoke platform roles | No | No | No | No | No | No | Another existing active user only; audited; cannot self-change |
| Invite/revoke operator membership | No | No | Active owner only | No | No | No | No ordinary operation |
| Accept assigned-driver invitation | No | No | No | Invitation to verified email/phone, unexpired and single-use | No | No | No |
| Request account deletion | Recent-auth owner | Same | Same | Same | Same | Same | Same |

## Enforcement

- Firestore rules: users may only get their own profile; only completed `publicProfiles` are public; operator and verification reads are owner/membership/assigned-review scoped; all writes are denied; default deny covers unimplemented collections.
- Storage rules: profile-photo read is owner-only; verification upload is owner-only during DRAFT or ADDITIONAL_INFORMATION_REQUIRED; read is applicant, assigned reviewer, or current-version super admin; update/delete are denied.
- Callable Functions independently check auth, active account, required current custom role, current `roleVersion`, ownership, operator membership and allowed state transitions. Admin SDK bypasses rules, so these checks are required.
- Platform roles: `SUPER_ADMIN`, `VERIFICATION_STAFF`, `SUPPORT_STAFF`. Only super admin can change platform roles or suspend an operator. Support staff does not have verification access.
- Operator membership roles: `OPERATOR_OWNER`, `INDEPENDENT_DRIVER`, `ASSIGNED_DRIVER`. Invitations, not self-selection, are required for assigned drivers. Membership lists do not go in token claims.
- Phase 2 grants no vehicle, route, trip, booking, payment, finance, support-ticket or manifest permissions. Phase 3/other collection access stays denied.
