# Shifty

Shifty is a calm, private, offline-first personal finance and work shift tracker for Android. Track work shifts, semi-monthly payroll, 13th month pay and deductions, wallets, saved bank cards, daily expenses, recurring bills, split bills, IOU records, and installment loans directly on your device.

## What Shifty Does

- **Home & Activity Overview:** View total cash flow, semi-monthly cutoff pay, active loan progress, and an in-app notification inbox. Browse a unified Activity timeline with search, category filters, and collapsible monthly net flow summaries.
- **Quick Add:** Log expenses, work shifts, wallet transfers, and loan payments from one fast bottom sheet with saved presets, custom date and time pickers, and optional receipt photos.
- **Work Shifts & Payroll:** Log shifts with reusable shift templates and automatic Philippine DOLE pay calculations (Regular Day, Rest Day, Regular & Special Non-Working Holidays, Overtime, Night Differential, and unpaid meal breaks). Includes customizable cutoff schedules, payday auto-split rules, shift reminders, and a 13th Month Pay & Government Deductions tracker (SSS, PhilHealth, Pag-IBIG, and Withholding Tax).
- **Wallets & Card Vault:** Manage Cash on Hand, e-wallets, and bank accounts with inter-wallet transfers and an on-device Bank Card Vault encrypted via Android Keystore.
- **Expenses & Recurring Bills:** Track daily spending with built-in and custom categories, receipt photo attachments, spending breakdown charts, and recurring monthly bills with paid status and due alerts.
- **Loans, IOU Tracker & Split Bill:** Monitor installment loans with payoff progress and due reminders, track IOUs (Owed to me / I owe) with net balance summaries, and split group bills with per-person payment status and shareable summaries.
- **Widgets, Shortcuts & Themes:** Glance at balances and active cutoff pay from the home screen summary widget, jump straight into logging via launcher shortcuts, customize currency and Light / Dark / System themes, and hide amounts anytime with Hide Balances mode.
- **Privacy, Backups & Updates:** Works 100% offline with zero accounts, ads, or trackers. Protect access with App Lock (PIN and biometrics), export or restore full ZIP backups, export Shifts and Expenses to CSV, and install signed updates directly from GitHub Releases with an in-app changelog.

## Privacy & Security

- **Offline-first:** All financial and shift records stay locally on your device using Room and DataStore.
- **On-device encryption:** Saved bank card numbers and CVVs are encrypted locally with Android Keystore and excluded from backup exports.
- **App Lock & Biometrics:** PINs are stored as salted cryptographic hashes and biometric unlock is handled directly by Android's BiometricPrompt.
- **Minimal network access:** Internet access is only used when checking for, viewing changelogs of, or downloading official signed updates from GitHub Releases.

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3
- **Persistence:** Room, Jetpack DataStore Preferences
- **Background & Media:** WorkManager, Coil
- **Platform:** Android 8.0+ (minSdk 26)

## Downloads

Signed release APKs are published on the [GitHub Releases](https://github.com/Jeysi2405/Shiftly/releases/latest) page.

## License

Shifty is open-source software licensed under the [MIT License](https://opensource.org/licenses/MIT).

Copyright (c) 2026-2027 Jeysi
