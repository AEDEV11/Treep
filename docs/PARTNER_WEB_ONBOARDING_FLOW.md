# Partner Web onboarding flow

## Entry sequence

1. Welcome and sign-in.
2. Google or supported phone verification.
3. Existing profile synchronization; do not create a second account.
4. Profile completion and versioned Terms/Privacy consent.
5. Operating role selection: Independent Driver or Fleet Operator. Assigned Driver access comes only through invitation.
6. Verification checklist and resumable draft.
7. Secure document upload through existing Storage and callable contracts.
8. Submission and verification status.
9. Rejection/additional-information revision or approved workspace.
10. Post-approval business setup: vehicle, operator details if needed, active driver membership, route, assignment, then guided first trip.

## Returning users

The flow derives state from Auth, canonical profile, consent, verification request, and memberships. It never restarts at account type if the server reports a completed state.
