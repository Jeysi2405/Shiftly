# Shiftly Release Signing & Publishing Rules

1. **Always Build Signed Release APKs**
   - When preparing a release for `https://github.com/Jeysi2405/Shiftly`, always build the APK with `:app:assembleRelease` using the persistent `release` signing configuration loaded from `keystore.properties` in the project root.
   - Never publish a debug APK or an unsigned release APK to GitHub Releases.

2. **Preserve the Existing Release Keystore**
   - Keep the existing release keystore (`keystore/shiftly-release.jks`, alias `shiftly`) intact across versions so installed users can upgrade directly via the in-app updater without Android signature mismatch errors.
   - Never commit `keystore.properties`, `*.jks`, or `*.keystore` files to version control; keep them ignored in `.gitignore`.

3. **Versioning Before Release**
   - Increment `versionCode` by `1` and update `versionName` and `archivesName` in `app/build.gradle.kts` before running `:app:assembleRelease`.

4. **Plain-English GitHub Release Notes**
   - Write GitHub release notes strictly as short, simple plain-English bullet points (one change per line starting with `- `).
   - Do not use markdown headings (`#`), emojis, decorative dividers, or em/en dashes.
