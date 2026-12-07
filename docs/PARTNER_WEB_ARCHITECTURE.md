# Partner Web architecture

## Technology

`apps/partner-web/` is a React 19, strict TypeScript, and Vite application in the existing npm workspace. It uses `@treep/branding`, `@treep/firebase-web`, Firebase Authentication, callable Functions, Firestore through server callables, App Check, and browser-native PWA APIs.

## Dependency boundaries

- `src/core/domain/` contains framework-neutral partner types and pure access rules.
- `src/core/application/` contains repository contracts and use cases.
- `src/core/infrastructure/firebase/` adapts Firebase callables and browser APIs.
- `src/features/*/` owns workflow composition and feature-specific UI hooks.
- `src/app/` owns bootstrap, providers, routing, and layout shell.
- React components must not contain authorization or server business rules.
- Domain/application code must not import React or concrete Firebase SDKs.

## Security model

Firebase Auth supplies identity. Firestore membership, App Check, custom claims, callable ownership checks, and function state validation remain authoritative. The web application does not accept caller-supplied UID identity, mutate protected records directly, or cache protected callable responses.

Sensitive mutations are explicit user actions and are not replayed by the service worker.

## PWA

The service worker caches only the static application shell/assets. Authentication state, verification documents, manifests, passenger records, operator records, and callable responses are never manually cached. Updates use a safe in-app refresh pattern and do not silently replace protected UI state.

## M14 repository boundaries

- `App.tsx` composes authentication, setup, shell, and feature workspaces; presentation components continue to delegate data access to `PartnerRepository`.
- `OperationsWorkspace` owns operation navigation/load/mutation composition but server authorization and business rules remain in existing callables.
- `OnboardingWorkspace` owns guided onboarding UI and delegates verification/document actions through the repository.
- `FixturePartnerRepository` is isolated under infrastructure and can be instantiated only by explicit Vite development build variables. It contains synthetic records only and has no live mutation path.
