# Dependency security audit — Admin final validation

> **Latest CI remediation review — 7 December 2026:** the root lockfile now reports 19 findings (6 high, 13 moderate) after one compatible non-force fix. The current machine-readable report is [ROOT_NPM_AUDIT_2026-12-07.json](ROOT_NPM_AUDIT_2026-12-07.json); see the dated CI readiness section at the end. Earlier sections are historical and do not authorize deployment of another artifact.

## Fresh artifact-specific preflight — 6 December 2026

Three fresh audits on the unchanged lockfile match the 3 December baseline: root `npm audit` reports 20 package findings (6 high, 14 moderate, no critical); production-only `npm audit --omit=dev` reports four high rows from the same `@grpc/grpc-js` advisory chain; Functions production audit reports zero. No compatible fix or reduction was applied; the gRPC and `tar@7.5.24` findings remain unresolved. Firebase SDK/tooling ranges, lockfiles, and package versions are unchanged. The scheduled 9 December re-audit remains in effect.

The exact Admin candidate is static Firebase Hosting (16 files, 892,435 bytes, manifest `32b00805ec812311548da80601670743cb5503ea79cfe56c1ed049a9a5729342`). It packages no `node_modules` and Hosting does not run an npm install. Static scanning found no Node gRPC runtime marker and no tar extraction path in the bundle. Admin clients use Firestore's WebChannel implementation; therefore the gRPC exposure remains a package-manifest finding and the browser non-reachability conclusion is an inference based on the client transport and bundle scan. The tar advisory remains in development/install tooling, not the served artifact. These distinctions reduce this static artifact's runtime exposure but do not fix the findings or change the package audit.

This risk assessment is specific to this exact candidate. The previous owner acceptance applied to another manifest and is not transferable. The candidate is **not deployed**. Obtain the owner's explicit artifact-specific acceptance of the unchanged gRPC and tar findings before deploying it. If accepted, deploy only Admin Hosting and verify the current live release again first; Firebase Console now shows a newer current release `06892f0128921c61` / `1796528461597000`, and the approved candidate must not overwrite it without resolving that intervening change. No dependency override, force-upgrade, suppression, or finding status change is recommended.

**Reviewed:** 3 December 2026

**Baseline:** `27260bd` (parent of redesign commit `fba892d`)

**Toolchain:** Node.js 22.23.1, npm 10.9.8

## Results

| Audit | Findings |
|---|---:|
| `npm audit` (all workspaces) | 20 package findings: 6 high, 14 moderate |
| `npm audit --omit=dev` | 4 high package findings, all the same `@grpc/grpc-js` advisory chain |
| `npm --prefix firebase/functions audit` | 0 |
| Parent commit `27260bd` | 20 package findings: 6 high, 14 moderate |

The baseline was installed from its committed lockfile with `npm ci --ignore-scripts` and audited. The redesigned commit has the same findings and package versions; the redesign introduced none. The added Playwright and axe packages are Admin development dependencies. `npm audit fix` (without `--force`), `npm update --dry-run`, and `npm dedupe --dry-run` produced no reduction in findings. The standard audit fix only made unrelated OpenTelemetry peer/hoisting churn and left all 20 findings; that churn was removed. Npm's suggested `firebase-tools@13.11.2` remediation is a major downgrade from the pinned/current `15.37.0`; it is not an acceptable compatible fix. No overrides, forced upgrades, or breaking dependency changes were applied.

For the Admin deployment candidate on 3 December 2026, the lockfile still resolves Firebase `12.19.0`, Firestore `4.17.2` and gRPC `1.9.16`. Registry metadata now reports Firebase `13.4.0` as the latest published SDK (a major upgrade) and Firestore `4.20.0` as latest; Firestore `4.20.0` still declares `@grpc/grpc-js: ~1.9.0`. Firebase's upstream widening change is committed, but the maintainer says the SDK release is scheduled for 9 December; no published Firebase release containing it was found. So no compatible patched SDK release is available to test or include yet. The latest CLI remains `15.37.0`. The current registry `tar` is `8.1.0`, while the lockfile still has `7.5.24`; moving to the fixed 8.x line is outside the parent dependency ranges.

## High findings

| Package and locked version | Dependency path and runtime | Advisory, reachability, and impact | Fix and action |
|---|---|---|---|
| `firebase@12.19.0`; `@firebase/firestore@4.17.2`; `@firebase/firestore-compat@0.4.14`; `@grpc/grpc-js@1.9.16` | `@treep/firebase-web → firebase → @firebase/firestore → @grpc/grpc-js`. The dev-only `@firebase/rules-unit-testing@5.0.2 → firebase` path also reports this same issue. The four high package rows are duplicate propagation of one vulnerable transitive package, not four independent exploit paths. | High [GHSA-m9gg-hp2v-232j / CVE-2026-101916](https://github.com/advisories/GHSA-m9gg-hp2v-232j) covers gRPC authentication-context handling; npm also reports low [GHSA-f596-whhp-79r4](https://github.com/advisories/GHSA-f596-whhp-79r4) for error-message disclosure. Firestore currently pins gRPC to `~1.9.0`; the fixed line is outside that range. **Inference from the Firebase SDK issue and the shipped browser build:** Treep's Admin/Public clients use Firestore's WebChannel transport, so this Node gRPC implementation is not loaded or reachable in browser runtime. It remains a production dependency-manifest finding for any Node consumer. The rules-testing copy is development-only. | Fixed gRPC releases begin at 1.13.6 (with patched 1.14.x releases); the locked Firestore range cannot select them. Firebase's upstream issue says the widened pin is committed and scheduled for release on 9 December 2026: [issue #10400](https://github.com/firebase/firebase-js-sdk/issues/10400), [upstream commit](https://github.com/firebase/firebase-js-sdk/commit/6e8b0eb). Latest Firestore 4.20.0 was also checked and still pins `~1.9.0`. Re-audit and update Firebase within its supported range after a release carries the fix. Do not force an npm override outside Firestore's range; it can retain the old nested copy or create unsupported duplicate versions. |
| `tar@7.5.24` | Development-only `firebase-tools@15.37.0 → tar`; also `firebase-tools → superstatic → re2@1.27.2 → node-gyp@13.1.0 → tar`. It is not a shipped Admin dependency. | High, with multiple extraction/parser denial-of-service and path-containment advisories. The current `npm audit` still flags the installed 7.5.24 version; the highest applicable fix is `tar@8.0.2` (latest registry version is 8.1.0). Firebase CLI source uses `tar.create` in its App Hosting archive utility; this repository has no App Hosting target, and the Admin Hosting deploy path does not invoke it. **Install-time reachability:** Re2's install hook tries a prebuilt binary first, then falls back to `node-gyp`; node-gyp's install code calls `tar.extract` to unpack Node headers when needed. If the prebuilt is unavailable, this development/install-time path can parse the downloaded headers archive. Node-gyp filters extracted files to headers/GYP data. It is not part of Admin runtime. | Patched release is `tar@8.0.2`; it is a major-version change outside both Firebase CLI's `^7.5.21` and node-gyp's `^7.5.7` ranges. The current CLI is 15.37.0. Keep the dependency graph intact; use trusted packages and archive sources, and re-audit when Firebase CLI/Re2/node-gyp adopt the patched major. Do not override their declared ranges. |

`@firebase/rules-unit-testing@5.0.2` is listed by npm as high because its development-only Firebase dependency reaches the same gRPC package. It has no separate high advisory in this audit. The proposed npm fix downgrades it to major version 2.0.7, so that is not a compatible update.

The Tar entry aggregates the following high advisories in the current npm audit report: `GHSA-25mm-r35j-6hgm`, `GHSA-mhqm-9wj8-w7r4`, `GHSA-jmj2-9c5q-vw73`, `GHSA-hqgx-p3r3-2cfg`, `GHSA-gvrf-jx37-rjv5`, `GHSA-6wwr-g865-f46r`, `GHSA-4pf9-5fpx-xmr6`, `GHSA-3wwj-8j6r-q339`, `GHSA-98v3-7xjr-fg83`, `GHSA-wpwg-r92p-fjjh`, `GHSA-rgjp-p5j7-w36x`, `GHSA-qv2w-fc3h-pm27`, `GHSA-mpg7-vg3p-wc3m`, `GHSA-ffhw-4r4q-5cwv`, `GHSA-72fp-85cc-g945`, `GHSA-xm6h-2993-3ch9`, `GHSA-9hmx-4f52-v64x`, and `GHSA-7c32-79xj-j3jp`. The moderate `GHSA-p96f-8xj2-g85p` also applies to the locked 7.x line. Npm maps these to one high package row for `tar` (plus one moderate package advisory).

## Moderate findings (all development-only Firebase CLI dependency paths)

All 14 moderate package rows are under the root development dependency `firebase-tools@15.37.0`; none appear in `npm audit --omit=dev` or the Functions workspace. The affected locked packages and dependency paths are:

| Package and version | Dependency path / advisory detail |
|---|---|
| `@google-cloud/pubsub@5.3.1` | `firebase-tools → @google-cloud/pubsub → @opentelemetry/core` / `google-gax` |
| `@opentelemetry/core@1.30.1` | Pub/Sub path; W3C Baggage unbounded-allocation [GHSA-8988-4f7v-96qf](https://github.com/advisories/GHSA-8988-4f7v-96qf); patched in 2.8.0 |
| `archiver@7.0.1` | `firebase-tools → archiver → archiver-utils` / `zip-stream` |
| `archiver-utils@5.0.2` | `archiver → archiver-utils → glob@10.5.0` |
| `exegesis@4.3.0` | `firebase-tools → exegesis → glob@10.5.0` |
| `firebase-tools@15.37.0` | Aggregate row for the vulnerable development-tool dependencies below; no distinct CLI core advisory |
| `gaxios@6.7.1` | `firebase-tools → google-auth-library@9.15.1 → gaxios → uuid@9.0.1` |
| `gcp-metadata@8.1.4` | Pub/Sub / Google Auth path → `gcp-metadata → gaxios@7.1.3` |
| `glob@10.5.0` | Firebase CLI, Archiver, Exegesis and Google GAX paths; cancellation traversal [GHSA-3g3m-2fjr-6pw4](https://github.com/advisories/GHSA-3g3m-2fjr-6pw4); vulnerable minimatch is nested beneath it |
| `google-gax@5.0.8` | `firebase-tools → @google-cloud/pubsub → google-gax → rimraf@5.0.10 → glob@10.5.0` |
| `minimatch@9.0.9` | `glob@10.5.0 → minimatch`; denial-of-service and escape semantics [GHSA-g3hv-75wg-m249](https://github.com/advisories/GHSA-g3hv-75wg-m249), [GHSA-c859-jr93-m5j4](https://github.com/advisories/GHSA-c859-jr93-m5j4) |
| `rimraf@5.0.10` | Pub/Sub / Google GAX path → `rimraf → glob@10.5.0` |
| `uuid@9.0.1` | `firebase-tools → google-auth-library@9.15.1 → gaxios@6.7.1 → uuid`; missing output-buffer bounds [GHSA-w5hq-g745-h8pq](https://github.com/advisories/GHSA-w5hq-g745-h8pq) |
| `zip-stream@6.0.1` | `firebase-tools → archiver → zip-stream → archiver-utils` |

Available patched releases for the underlying moderate advisories include `@google-cloud/pubsub@6.0.1+`, `@opentelemetry/core@2.8.0+`, `glob@13.0.8+` (the cancellation issue alone is fixed at 13.0.7), `minimatch@11.0.8+`, `rimraf@6.1.2+`, and `uuid@11.1.1+`. Current registry versions at review were Pub/Sub 6.4.1, OpenTelemetry Core 3.1.2, Glob 15.0.0, minimatch 11.0.10, rimraf 6.1.4, and uuid 14.0.3. Each exceeds the major/range pinned by the Firebase CLI chain; current parent ranges are `@google-cloud/pubsub@^5.2.0`, `@opentelemetry/core@^1.30.1`, `glob@^10.x`, `minimatch@^9.0.4`, `rimraf@^5.0.1`, and `uuid@^9.0.1`. `archiver@8.0.0` and `zip-stream@7.0.5` move to new major lines, while current `archiver-utils@5.0.2` and `exegesis@4.3.0` remain latest but still depend on vulnerable Glob 10. `gaxios@6.7.1` is the latest v6 release; the other affected `gaxios@7.1.3` is pinned exactly by `gcp-metadata@8.1.4`. Although gaxios 7.1.4+ exists, that nested fix does not remove the v6.7.1 finding. `gcp-metadata@8.1.4` and `google-gax@5.0.8` are latest in their selected parent lines; newer clean major lines exist, but Firebase CLI still pins this chain. Firebase CLI 15.37.0 itself is current and still resolves these packages. No verified compatible remediation for the complete locked graph was available, so no transitive overrides were introduced. Re-run the root and Functions audits after Firebase CLI/Firebase JS SDK releases and before the next release candidate.

## Security-sensitive behavior preserved

This validation changes Admin presentation and review UI behavior only. `firebase/functions/src/phase2.ts`, `packages/firebase-web/src/index.ts`, Firestore/Storage Rules, Firebase configuration, Authentication providers, IAM, and App Check configuration were not modified. Emulator tests use `demo-treep` and preserve real Auth and role checks; the existing emulator-only Functions setting does not enforce App Check, so local UI results do not validate live App Check. Live App Check remains enabled and unchanged.

## Admin Hosting deployment exposure

The 3 December candidate is a static Admin build. It does not package `node_modules`, run npm installation during Hosting deployment, or change the locked dependency graph. The unresolved gRPC finding remains a package-manifest finding; the browser build uses Firestore WebChannel and does not load the Node gRPC transport (reachability assessment above). The `tar` extraction path remains limited to development/install tooling and is not shipped or executed by Hosting. Thus an Admin-only Hosting deployment does not change either advisory's exposure. The root audit still reports 20 findings (6 high, 14 moderate); the production-only audit reports four high rows, all duplicate propagation of the same gRPC advisory; the Functions workspace audit reports zero. None of these findings is marked fixed.

The owner accepted these risks for the specific 3 December Admin-only deployment of commit `aeb84df`. That artifact was rolled back after a blank-page runtime failure; the risk acceptance is not blanket approval for another or changed artifact. No dependency was changed, overridden, suppressed, or marked fixed. Re-audit the Firebase SDK and root dependencies on or after 9 December 2026, or as soon as a compatible upstream Firebase release is published, before preparing another release candidate.

## Corrected compiled artifact review — 3 December 2026

The runtime crash fix removes only Admin Vite manual vendor grouping; no package or lockfile changed. Repeated `npm audit` still reports 20 root findings (6 high, 14 moderate); `npm audit --omit=dev` reports four high package rows from the same gRPC chain; the Functions audit reports zero. Firebase `12.19.0` remains locked. The upstream dependency widening has not appeared in a compatible published SDK release at this review, so the gRPC finding remains unresolved. `tar@7.5.24` remains in development/install tooling; Re2 can reach node-gyp's header archive extraction fallback during installation, but the Admin static artifact and Hosting runtime do not include that path. The corrected 12-file static build changes neither advisory's exposure. No finding is marked fixed, and the prior owner's risk acceptance does not cover the corrected manifest `90c8f32b690bd9f6b5982781a05bc73a500a091927ab730aa9c49175603d6d36`; obtain fresh explicit acceptance with deployment approval.

## Corrected Admin-only deployment acceptance — 3 December 2026

The owner explicitly accepted the above unresolved findings for **only** the corrected artifact from commit `9749d904fe45931befe048cfea63ad6cf5e99d80` with manifest `90c8f32b690bd9f6b5982781a05bc73a500a091927ab730aa9c49175603d6d36`, deployed to Admin Hosting site `treep-c0e36-admin` as version `7e3035d4f2999005`. At deployment, `npm audit` still reported 20 findings (6 high, 14 moderate), `npm audit --omit=dev` four high gRPC-chain rows, and the Functions audit zero. `tar@7.5.24` remains vulnerable in development/install tooling. No dependency, lockfile, Functions runtime, or App Check configuration was changed; the static Hosting deployment does not alter the gRPC browser reachability inference or the tar installation path. Neither finding is fixed or suppressed. Preserve the re-audit on or after 9 December 2026 and require separate acceptance for later artifacts or newly disclosed risks.

During deployment preflight, `firebase login:list --json` emitted cached local CLI OAuth token material into diagnostic tool output. The active CLI grant was revoked by logout after Hosting readback; the other cached account's refresh token was already invalid and it was logged out too. No credential entered source, `dist`, screenshots or this documentation. Firebase CLI access will require owner reauthentication. Do not use JSON login-list output for future identity checks.
## Phase 2.1 continuation re-audit — 3 December 2026

The unchanged lockfiles were re-audited: root `npm audit` reports 20 findings (6 high, 14 moderate), `npm audit --omit=dev` reports four high rows from the same `@grpc/grpc-js` chain, and the Functions workspace reports zero. No dependency was upgraded, overridden, suppressed or marked fixed. The compatible Firebase JS SDK release containing the upstream gRPC fix is still pending the previously documented 9 December release window; recheck published metadata before a future dependency change. The `tar@7.5.24` finding remains in development/install tooling, including the reachable Re2/node-gyp header extraction fallback during installation. This continuation built Android and ran local tests but did not deploy new Hosting, Functions or Rules artifacts; it did not change the exposure of the browser-unreachable Node gRPC transport or the installation-time `tar` path. See [PHASE_2_1_LIVE_CONTINUATION.md](PHASE_2_1_LIVE_CONTINUATION.md) for current validation and approval gates.

## Fresh audit refresh — 3 December 2026

Registry access is available again. The unchanged dependency graph was freshly audited with `env OPENSSL_CONF=/dev/null npm audit --json`, `env OPENSSL_CONF=/dev/null npm audit --omit=dev --json`, and `env OPENSSL_CONF=/dev/null npm audit --prefix firebase/functions --json`. Results match the existing baseline: **20** root package findings (6 high, 14 moderate), **4** production-only high rows from the same `@grpc/grpc-js` advisory chain, and **0** Functions findings. The root report still includes the development-tooling `tar@7.5.24` advisories. Npm's suggested remediation requires major Firebase/tooling range changes; no compatible complete fix was verified. No dependency, lockfile, override, suppression, or risk acceptance changed. Re-audit after the Firebase SDK release window on or after 9 December 2026.

An earlier same-day attempt recorded below failed on registry DNS (`EAI_AGAIN`) and did not produce results; this successful refresh supersedes that attempt.

## Earlier audit refresh attempt — 3 December 2026

A fresh root audit was attempted with the process-local OpenSSL workaround, but npm could not resolve `registry.npmjs.org` (`EAI_AGAIN`) and returned no new audit report. Therefore the counts above were then only the last reported findings. No dependency, lockfile, override or risk status changed.

## Phase 2.1 App Check and dependency status readback — 3 December 2026

Fresh read-only Firebase CLI checks show the Super Admin web app's app-specific `recaptcha-enterprise` provider is configured with a one-hour token TTL and minimum score 0.5. The aggregate `appcheck:apps:list` output simultaneously reported providers as “not configured,” so the two CLI views disagree and need owner-console/API reconciliation. `appcheck:services:list` reports Auth, Firestore and Storage as **Unenforced**, AI Logic and Realtime Database **Off**, and replay protection **Off**. No setting was changed.

A direct modular Firebase App Check SDK token request from headless Chromium on the live Admin origin failed with `appCheck/initial-throttle`; the SDK reported a 403 and a one-day retry interval. No token was exposed, no protected database/function call was made, and no second retry was attempted. The App Check 403's provider-level cause remains unknown. Do not lower the reCAPTCHA score, widen site-key domains, or change enforcement to make automated checks pass.

The dependency graph was not changed in this validation. The audit results above remain current: 20 root findings (6 high, 14 moderate), four production-only high rows from the same gRPC chain, zero Functions findings, and unresolved `tar@7.5.24` tooling advisories. Keep the re-audit on or after 9 December 2026.

## Continuation status — 4 December 2026

No dependency or lockfile changed, and npm audit was not rerun on 4 December. Therefore the counts above are still the latest evidence from 3 December, not a fresh audit result. Re-run root, production-only, and Functions audits on or after 9 December 2026 (or sooner if a compatible upstream Firebase release is published); inspect supported release metadata before changing versions. No override, suppression, or risk acceptance was added by this continuation.

## Firebase diagnostic credential-output review — 4 December 2026

- Audited `scripts/live-development/firebase-cli-identity.mjs`, its two unit tests, and all Firebase/process-execution references under `scripts/`. The helper invokes plain `firebase login:list`, captures raw output in memory, emits only validated account metadata, rejects JSON/debug flags, and removes `FIREBASE_TOKEN` from its child environment. It is the only repository script that invokes `login:list`. The focused tests passed 2/2.
- A redacted pattern-only scan found command mentions and credential-shaped material in six Codex session JSONL files: one under `~/.codex/sessions/2026/12/02/`, three under `~/.codex/sessions/2026/12/03/`, and two under `~/.codex/sessions/2026/12/04/`. The scan printed paths/counts only; it did not reveal or persist matched values. The 4 December Codex desktop log directory and `.bash_history` had no matching token patterns. These session logs were left intact; no log deletion or Git-history rewrite was performed.
- The prior `firebase logout` completed successfully. The installed Firebase CLI implementation calls Google's OAuth revoke endpoint for the cached refresh token. The owner has since authenticated a CLI account again; a sanitized `projects:list` check sees `treep-c0e36`. The prior token was not reused or printed, and no further token-level check was attempted after reauthentication.
- Persistent repository guidance is in `AGENTS.md`. Never run `firebase login:list --json`; do not print raw auth/config responses; inspect affected logs only through redacted scans.

## CI readiness dependency re-audit — 7 December 2026

This section supersedes earlier audit counts for the current root lockfile. A fresh `npm audit --json` reports **19 affected package nodes: 6 high and 13 moderate** (no critical findings). `npm audit --omit=dev --json` reports **4 high nodes**, all the same Firebase Web SDK → Firestore → gRPC chain. `npm --prefix firebase/functions audit --json` reports **0**.

The complete machine-readable audit output, with every affected package node, advisory record, lockfile path, installed version, and production/development classification, is [ROOT_NPM_AUDIT_2026-12-07.json](ROOT_NPM_AUDIT_2026-12-07.json).

`npm audit fix` without `--force` changed only compatible lockfile resolutions (`added 2`, `removed 4`, `changed 2`) and removed the moderate `gcp-metadata@8.1.4` finding by resolving `8.1.2` within its declared `^8.0.0` range. The root audit remains nonzero. No unsupported override, forced change, or application manifest update was made.

### Current affected package nodes

| Scope | Locked package nodes | Dependency chain / finding |
|---|---|---|
| Production | `firebase@12.19.0`, `@firebase/firestore@4.17.2`, `@firebase/firestore-compat@0.4.14`, `@grpc/grpc-js@1.9.16` | `@treep/admin-web → @treep/firebase-web → firebase → @firebase/firestore → @grpc/grpc-js`. The four high audit rows are propagation of the same gRPC chain. `@grpc/grpc-js@1.9.16` is affected by [GHSA-m9gg-hp2v-232j](https://github.com/advisories/GHSA-m9gg-hp2v-232j) and low [GHSA-f596-whhp-79r4](https://github.com/advisories/GHSA-f596-whhp-79r4); fixed releases start at `1.13.6` and `1.14.5`. The latest Firebase `13.4.0`/Firestore `4.20.0` still declares `@grpc/grpc-js: ~1.9.0`, so changing Firebase major does not fix this. The Admin production bundle scan found no gRPC runtime markers; this supports the existing browser non-reachability assessment but does not clear the production dependency finding. |
| Development | `@firebase/rules-unit-testing@5.0.2` | Dev-only peer path to the same `firebase`/Firestore chain; no distinct advisory. The audit's suggested `2.0.7` is a major downgrade and was not applied. |
| Development | `tar@7.5.24` | `firebase-tools@15.37.0 → tar`. Npm reports 19 high and one moderate tar advisories, including `GHSA-25mm-r35j-6hgm`, `GHSA-mhqm-9wj8-w7r4`, `GHSA-jmj2-9c5q-vw73`, `GHSA-hqgx-p3r3-2cfg`, `GHSA-gvrf-jx37-rjv5`, `GHSA-6wwr-g865-f46r`, `GHSA-4pf9-5fpx-xmr6`, `GHSA-3wwj-8j6r-q339`, `GHSA-98v3-7xjr-fg83`, `GHSA-wpwg-r92p-fjjh`, `GHSA-rgjp-p5j7-w36x`, `GHSA-qv2w-fc3h-pm27`, `GHSA-p96f-8xj2-g85p`, `GHSA-mpg7-vg3p-wc3m`, `GHSA-ffhw-4r4q-5cwv`, `GHSA-7c32-79xj-j3jp`, `GHSA-72fp-85cc-g945`, `GHSA-xm6h-2993-3ch9`, `GHSA-9hmx-4f52-v64x`, and `GHSA-9239-v992-p74f`. A common patched version is `8.0.2`; Firebase CLI still declares `tar: ^7.5.21`. Latest CLI `15.38.1` retains that range. |
| Development | `@google-cloud/pubsub@5.3.1`, `@opentelemetry/core@1.30.1` | `firebase-tools → @google-cloud/pubsub → @opentelemetry/core`; `GHSA-8988-4f7v-96qf`, affected `<2.8.0`, fixed in `2.8.0`. Pub/Sub's `^1.30.1` range prevents that fix. |
| Development | `glob@10.5.0`, `minimatch@9.0.9`, `archiver@7.0.1`, `archiver-utils@5.0.2`, `exegesis@4.3.0`, `zip-stream@6.0.1`, `rimraf@5.0.10` | Firebase CLI/Archiver/Exegesis/Google GAX chains. Glob advisories: `GHSA-3g3m-2fjr-6pw4` (fixed `13.0.7`) and `GHSA-c6wh-w8c3-cv3g` (fixed `14.0.6`). Minimatch advisories: `GHSA-g3hv-75wg-m249` (fixed `11.0.1`) and `GHSA-c859-jr93-m5j4` (fixed `11.0.8`). CLI retains `glob: ^10.5.0`; Glob 10 depends on `minimatch: ^9.0.4`. |
| Development | `firebase-tools@15.37.0`, `gaxios@6.7.1`, `google-gax@5.0.8`, `uuid@9.0.1` | Root dev tool and its Google client chains; `uuid@9.0.1` is affected by `GHSA-w5hq-g745-h8pq`, fixed in `11.1.1`. Npm's suggested complete CLI remedy is a major downgrade to `firebase-tools@13.11.2`; the latest same-major `15.38.1` still declares the affected `gaxios@^6.7.0` and related ranges. |

The package rows above include aggregate ancestors; they do not represent 19 distinct advisory root causes. The direct underlying advisory families and exact IDs are listed in each row. Firebase's latest same-major release is still affected; the Firebase SDK's upstream gRPC range change has not shipped in the checked registry version. For Firebase CLI, the currently published `15.38.1` still constrains tar, glob, Pub/Sub, and Gaxios to affected ranges. Do not use `npm audit fix --force`, downgrade major Firebase/tooling versions, or add overrides to clear these reports. Keep the high threshold in CI; the root security job and `ci-gate` remain red until upstream compatible ranges or owner-approved dependency changes resolve the findings.

GitHub confirms the repository is public, so Dependency Review is available for this repository without a paid Code Security add-on. The connected API did not expose the repository's Dependency Graph/Dependabot-alert setting (public SBOM endpoint returned 404; alerts endpoint required authentication), so the actual graph toggle remains unverified. Owner should confirm it in **Settings → Security & analysis** before publishing the PR. No GitHub settings were changed.
