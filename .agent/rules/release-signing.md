---
trigger: always_on
description: Always bump version by change weight, build signed release APK, publish to GitHub Releases, and reply with short changelog only.
---

# ShiftPay Release Signing & Publishing Rules

1. **Always Build & Publish a Signed Release APK After Any App Change**
   - After making any code, UI, resource, or app change (adding, editing, or updating features), always bump the version, update `LOCAL_FALLBACK_RELEASE_LOG` in `app/src/main/java/com/example/shiftly/utils/AppUpdateManager.kt`, run `:app:testDebugUnitTest :app:assembleRelease`, verify the APK signature, copy the APK to `release/ShiftPay-v<versionName>.apk` (replacing older APKs in `release/`), commit and push with tag `v<versionName>`, and publish a GitHub Release (`--latest`) to `https://github.com/Jeysi2405/Shiftly`.
   - Attach `app/build/outputs/apk/release/Shifty <versionName>-release.apk` to the GitHub Release so GitHub serves it as `Shifty.<versionName>-release.apk` (matching `AppUpdateManager.defaultApkDownloadUrl`).
   - Never publish a debug APK or an unsigned release APK to GitHub Releases.

2. **Preserve the Existing Release Keystore**
   - Keep the existing release keystore (`keystore/shiftly-release.jks`, alias `shiftly`, v2 signer SHA-256 `9530f286171b1e6346486d5012e72adffe9e114022e2fedfeb01163bb79b40f6`) intact across versions so installed users can upgrade directly via the in-app updater without signature mismatch errors.
   - Never commit `keystore.properties`, `*.jks`, or `*.keystore` files to version control; keep them ignored in `.gitignore`.

3. **Weight-Based Random Version Bumps**
   - Always increment `versionCode` by `1` in `app/build.gradle.kts`.
   - Jump `versionName` randomly based on the weight of the changes:
     - **Light** (small fix or minor tweak): random small patch bump (e.g., `+0.0.1` to `+0.0.3`).
     - **Medium** (multi-screen UI polish or new feature): random larger patch or minor bump (e.g., `+0.0.4` to `+0.1.3`).
     - **Heavy** (major redesign, architecture, or big feature set): random larger minor bump (e.g., `+0.1.4` to `+0.3.x`).
   - Always update `versionCode`, `versionName`, and `archivesName` (`"Shifty <versionName>"`) in `app/build.gradle.kts` before building.

4. **Plain-English GitHub Release Notes**
   - Write GitHub release notes strictly as short, simple plain-English bullet points (one change per line starting with `- `).
   - Do not use markdown headings (`#`), emojis, decorative dividers, or em/en dashes.

5. **Short, Direct Response Style**
   - Use simple, short, direct words in chat replies.
   - After publishing a release, show only the version, GitHub release link, APK link, and short bullet changelog; do not show thoughts or long explanations unless asked.
