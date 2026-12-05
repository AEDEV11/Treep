# Firebase client configuration

- Android `devDebug` builds use the app-specific live-development registration in each module's ignored `src/dev/google-services.json`; they are not routed to the emulator by a Gradle property. The separate local Firebase emulator suite uses the explicit `demo-treep` project and loopback hosts.
- Build the apps with `:android:app-passenger:assembleDevDebug` and `:android:app-partner:assembleDevDebug`. Google Services initializes each app's default Firebase app from its own configuration.
- In Android Studio, **Install Passenger Live Dev** and **Install Partner Live Dev** select the corresponding `devDebug` variant. Current Android builds install Play Integrity App Check; the unused Firebase debug provider source and dependency have been removed. These run configurations install apps, so use them only for an authorized device workflow.
- Live Admin and Public builds use Vite mode `live-development` and the ignored `.env.live-development.local` file. Fill in each registered app's Firebase options and reCAPTCHA Enterprise site key using the checked-in template.
- Staging and production require separate project configuration. Both environments are unprovisioned.

Use explicit Firebase CLI project selection, with `--project demo-treep` for emulators. Keep service account keys, OAuth secrets, and App Check debug tokens out of source control. Firebase app options and public site keys are client identifiers.

For CLI identity checks, use `npm run firebase:whoami`. It captures Firebase CLI output and prints only cached account email addresses. Do not use `firebase login:list --json`: its response contains OAuth credentials. If login is required, the owner runs `firebase login` locally; never paste tokens into diagnostic output, chat, logs or source files.

See [Firebase setup](../../docs/FIREBASE_SETUP.md) for the verified live inventory, signing fingerprints, and device setup. See [Deployment guide](../../docs/DEPLOYMENT_GUIDE.md) for the approval plan.
