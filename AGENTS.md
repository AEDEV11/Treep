# Agent instructions

## Firebase credentials and diagnostics

- Never run `firebase login:list --json`; its output can include cached OAuth credentials. Do not use `--debug` for authentication or project-access checks.
- Audit any Firebase diagnostic before invoking it. Use `npm run firebase:whoami` only while its implementation continues to capture raw output in memory and emit only allowlisted account metadata. Never print or persist raw CLI stdout/stderr, access tokens, refresh tokens, ID tokens, credential files, or full Auth project configuration.
- Do not set or forward `FIREBASE_TOKEN`. Keep credential values out of shell history, logs, screenshots, source, and documentation.
- For read-only Identity Platform `projects.getConfig` checks, parse the response in memory and report only the required booleans (such as whether a designated test number is present). Never emit, store, or commit `signIn.phoneNumber.testPhoneNumbers` values or OTP codes.
- Use an explicit Firebase project ID and a project-authorized principal. After a permission-denied read, do not retry the same read under the same principal.
- Do not start live phone authentication until the exact fictional test entry is verified and the owner has separately approved that persona's test. The owner enters each OTP privately on the device. Do not create unapproved verification records or bypass App Check.
- Review potentially affected logs with redacted, in-memory scans. Report file locations and match counts without showing credential values. Do not delete logs or rewrite Git history automatically.
