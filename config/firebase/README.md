# Firebase client configuration

- Local Android dev builds default to `demo-treep`. Vite local development loads `.env.development.local` from the checked-in emulator example.
- Live Android dev builds require `-PtreepFirebaseDevMode=live` and the exact matching registration in each module's ignored `src/dev/google-services.json`.
- In Android Studio, use **Install Passenger Live Dev** or **Install Partner Live Dev**, then open the app on the phone. Those configurations build and install with live Firebase and keep the debug App Check provider disabled. The regular Android app Run configuration can replace that build with an emulator-mode APK under the same package name.
- Live Admin and Public builds use Vite mode `live-development` and the ignored `.env.live-development.local` file. Fill in each registered app's Firebase options and reCAPTCHA Enterprise site key using the checked-in template.
- Staging and production require separate project configuration. Both environments are unprovisioned.

Use explicit Firebase CLI project selection, with `--project demo-treep` for emulators. Keep service account keys, OAuth secrets, and App Check debug tokens out of source control. Firebase app options and public site keys are client identifiers.

For CLI identity checks, use `npm run firebase:whoami`. It captures Firebase CLI output and prints only cached account email addresses. Do not use `firebase login:list --json`: its response contains OAuth credentials. If login is required, the owner runs `firebase login` locally; never paste tokens into diagnostic output, chat, logs or source files.

See [Firebase setup](../../docs/FIREBASE_SETUP.md) for the verified live inventory, signing fingerprints, and device setup. See [Deployment guide](../../docs/DEPLOYMENT_GUIDE.md) for the approval plan.
