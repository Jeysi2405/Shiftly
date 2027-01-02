package com.example.shiftly.ui.screens.profile

import android.content.Intent
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.net.toUri
import androidx.core.view.WindowCompat
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyScreenEntrance
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.theme.GoogleSansFontFamily
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import java.util.Locale
import kotlinx.coroutines.delay

enum class LegalTopic(
    val sheetTitle: String,
    val summarySubtitle: String,
    val badgeLabel: String
) {
    TERMS(
        sheetTitle = "Terms and conditions",
        summarySubtitle = "How Shifty is provided and what you are responsible for verifying.",
        badgeLabel = "Updated Jan 2027"
    ),
    PRIVACY(
        sheetTitle = "Privacy policy",
        summarySubtitle = "Offline-first storage, on-device encryption, and zero tracking.",
        badgeLabel = "100% On-device"
    ),
    DISCLAIMER(
        sheetTitle = "Disclaimer",
        summarySubtitle = "Important notes on pay estimates, holidays, and government deductions.",
        badgeLabel = "Personal Reference"
    ),
    MIT_LICENSE(
        sheetTitle = "MIT license",
        summarySubtitle = "Open-source software license terms for Shifty by Jeysi.",
        badgeLabel = "Open Source · MIT"
    )
}

private data class LegalClause(
    val heading: String,
    val body: String
)

private const val LEGAL_LAST_UPDATED = "Effective January 2027"

private const val MIT_LICENSE_FULL_TEXT = """MIT License

Copyright (c) 2026-2027 Jeysi

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and associated documentation files (the "Software"), to deal in the Software without restriction, including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE."""

private fun termsClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Personal use (\"As is\")",
        body = "Shifty is a personal work shift and finance organizer provided \"as is\" without warranties of any kind. You may use it to log work shifts, cutoff pay, 13th month and deduction estimates, payday auto-splits, expenses, custom categories, recurring bills, wallets, saved bank cards, split bills, IOU records, installment loans, and home screen widgets for personal tracking."
    ),
    LegalClause(
        heading = "Accuracy and verification",
        body = "You are responsible for verifying your logged shift times, unpaid meal breaks, hourly rates, day types, Philippine holiday selections, SSS, PhilHealth, Pag-IBIG, and tax settings, expense entries, wallet balances, recurring bills, split bills, IOU records, and loan schedules before using them for payroll checks, reimbursements, or payments."
    ),
    LegalClause(
        heading = "Local storage, PIN, and backups",
        body = "Shifty stores all records strictly on your device with no accounts or cloud sync. You are responsible for exporting ZIP backups or CSV files before uninstalling the app, clearing app data, or switching devices. For your safety, full card numbers and CVVs are excluded from backup files and must be re-entered after restoring on another phone. Because there is no server or account recovery, keep track of your App Lock and Card Vault PIN."
    ),
    LegalClause(
        heading = "App updates and open-source license",
        body = "Optional updates downloaded in Settings come from official signed Shifty releases on GitHub. Features, calculations, and layouts may be added, adjusted, or retired over time. Shifty is licensed under the MIT License, available in Settings under Legal."
    ),
    LegalClause(
        heading = "Limitation of liability",
        body = "The author and contributors are not liable for financial losses, missed due dates, payroll discrepancies, or data loss resulting from reliance on app estimates, delayed device reminders, or unbacked-up device resets."
    )
)

private fun privacyClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Offline and local-first by design",
        body = "Shifty works completely offline with no accounts, sign-in, cloud sync, analytics, ads, or third-party tracking SDKs. All shifts, payroll settings, expenses, custom categories, recurring bills, wallets, bank cards, split bills, IOUs, and installment loans stay privately on your device."
    ),
    LegalClause(
        heading = "Encryption, App Lock, and biometrics",
        body = "Sensitive bank card numbers and CVVs are encrypted locally on your device using Android Keystore and are never included in backup exports. Your App Lock and Card Vault PIN is stored locally as a salted cryptographic hash. Biometric unlock is handled strictly by Android's built-in BiometricPrompt, and Shifty never accesses or stores your fingerprint or face data."
    ),
    LegalClause(
        heading = "Camera, photos, and receipts",
        body = "Camera and photo access is optional and only used when you attach a receipt image. Receipt photos are copied into Shifty's private app storage on your device and remain there unless you choose to export a backup or share them."
    ),
    LegalClause(
        heading = "Local reminders and home widgets",
        body = "When Notifications are enabled in Settings, shift reminders and bill, loan, and IOU due alerts are scheduled and displayed strictly on your device with no remote push servers. Home screen widgets read your local on-device data only and respect your Hide Balances privacy setting."
    ),
    LegalClause(
        heading = "Backups, exports, and minimal network access",
        body = "ZIP backups and CSV exports are generated locally on your phone and shared only with apps you explicitly select. Shifty only uses the internet when you check for, view the changelog of, or download official signed updates from GitHub Releases."
    ),
    LegalClause(
        heading = "Full control of your data",
        body = "You can view, edit, export, or permanently delete any record inside Shifty at any time. Clearing app storage or uninstalling Shifty permanently removes all local data from your device."
    )
)

private fun disclaimerClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Personal reference only",
        body = "All shift pay totals, regular hours, unpaid meal break deductions, night differential, overtime, Philippine holiday multipliers, cutoff summaries, 13th month pay projections, government deduction estimates, cash flow totals, and loan schedules in Shifty are estimates for personal tracking and budgeting only."
    ),
    LegalClause(
        heading = "Philippine holidays and labor rules",
        body = "Auto-detected Philippine Regular and Special Non-Working holidays follow standard statutory dates and movable holiday calculations. Official proclamations, local holidays, or company-specific pay rules may differ, so always confirm the day type on each shift."
    ),
    LegalClause(
        heading = "Not official payroll, tax, or financial advice",
        body = "Shifty does not issue official employer payslips, DOLE, BIR, SSS, PhilHealth, or Pag-IBIG computations, bank or lender statements, or legal and tax advice. Always rely on your employer's official payroll records, lender contracts, and official government contribution tables."
    ),
    LegalClause(
        heading = "User-entered figures and device alerts",
        body = "All displayed amounts depend on the rates, schedules, breaks, categories, interest terms, and payment dates you enter. Android battery optimization or Do Not Disturb settings may delay background reminders, so always double-check important payment due dates independently."
    )
)

private fun mitLicenseClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Permissions",
        body = "You are free to use, copy, modify, merge, publish, distribute, sublicense, and sell copies of this software for both personal and commercial projects."
    ),
    LegalClause(
        heading = "Conditions",
        body = "The copyright notice and the MIT License permission notice below must be included in all copies or substantial portions of the software."
    ),
    LegalClause(
        heading = "Limitations",
        body = "The software is provided \"as is\" without warranty of any kind. The author and copyright holders are not liable for any claim, damages, or other liability arising from the software."
    )
)

private fun legalClausesFor(topic: LegalTopic): List<LegalClause> = when (topic) {
    LegalTopic.TERMS -> termsClauses()
    LegalTopic.PRIVACY -> privacyClauses()
    LegalTopic.DISCLAIMER -> disclaimerClauses()
    LegalTopic.MIT_LICENSE -> mitLicenseClauses()
}

private fun legalTopicIcon(topic: LegalTopic): ImageVector = when (topic) {
    LegalTopic.TERMS -> PhosphorIcons.Description
    LegalTopic.PRIVACY -> PhosphorIcons.Lock
    LegalTopic.DISCLAIMER -> PhosphorIcons.Info
    LegalTopic.MIT_LICENSE -> PhosphorIcons.CheckCircle
}

@Composable
fun LegalInfoBottomSheet(
    topic: LegalTopic,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val clauses = remember(topic) { legalClausesFor(topic) }
    val cardShape = RoundedCornerShape(22.dp)
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    var copiedLicense by remember(topic) { mutableStateOf(false) }

    LaunchedEffect(copiedLicense) {
        if (copiedLicense) {
            delay(1800)
            copiedLicense = false
        }
    }

    val topicTint = when (topic) {
        LegalTopic.PRIVACY -> colors.mintTextOnSurface
        LegalTopic.DISCLAIMER -> colors.iosOrange
        LegalTopic.MIT_LICENSE -> colors.mintTextOnSurface
        LegalTopic.TERMS -> colors.azureAccent
    }
    val topicBadgeFill = when (topic) {
        LegalTopic.PRIVACY, LegalTopic.MIT_LICENSE -> colors.mintContainer.copy(alpha = 0.72f)
        LegalTopic.DISCLAIMER -> colors.iosOrange.copy(alpha = 0.14f)
        LegalTopic.TERMS -> colors.azureAccent.copy(alpha = 0.12f)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val view = LocalView.current
        val isDark = colors.isDark
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.setDimAmount(0f)
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }

        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val backdropState = rememberShiftlyFrostedBackdropState()
        val legalScrollState = rememberScrollState()
        val isScrolled by remember(legalScrollState) {
            derivedStateOf { legalScrollState.value > 0 }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .shiftlyScreenEntrance()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shiftlyFrostedBackdropSource(backdropState)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(legalScrollState)
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 12.dp,
                            bottom = navBarBottom + 32.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Document hero header card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .shiftlyLightCardElevation(cardShape)
                            .clip(cardShape)
                            .background(colors.card, cardShape)
                            .border(0.5.dp, colors.divider, cardShape)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(topicBadgeFill, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = legalTopicIcon(topic),
                                    contentDescription = null,
                                    tint = topicTint,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(topicBadgeFill, CircleShape)
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = topic.badgeLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = topicTint
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = topic.sheetTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                ),
                                color = colors.textPrimary
                            )
                            Text(
                                text = topic.summarySubtitle,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.sp
                                ),
                                color = colors.textSecondary
                            )
                        }

                        Text(
                            text = LEGAL_LAST_UPDATED,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = colors.textMuted
                        )
                    }

                    // Clauses cards
                    clauses.forEachIndexed { idx, clause ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .shiftlyLightCardElevation(cardShape)
                                .clip(cardShape)
                                .background(colors.card, cardShape)
                                .border(0.5.dp, colors.divider, cardShape)
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(colors.inputSurface, CircleShape)
                                        .border(0.5.dp, colors.divider, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%02d", idx + 1),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ).tabular(),
                                        color = colors.textSecondary
                                    )
                                }
                                Text(
                                    text = clause.heading,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.5.sp,
                                        lineHeight = 21.sp
                                    ),
                                    color = colors.textPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Text(
                                text = clause.body,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp
                                ),
                                color = colors.textSecondaryStrong
                            )
                        }
                    }

                    // Verbatim MIT License text card with copy pill
                    if (topic == LegalTopic.MIT_LICENSE) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .shiftlyLightCardElevation(cardShape)
                                .clip(cardShape)
                                .background(colors.card, cardShape)
                                .border(0.5.dp, colors.divider, cardShape)
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Full license text",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = colors.textPrimary
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (copiedLicense) colors.mintContainer.copy(alpha = 0.72f) else colors.inputSurface,
                                            CircleShape
                                        )
                                        .border(0.5.dp, colors.divider, CircleShape)
                                        .shiftlyPressClickable(role = Role.Button) {
                                            haptics.lightTick()
                                            clipboardManager.setText(AnnotatedString(MIT_LICENSE_FULL_TEXT))
                                            copiedLicense = true
                                        }
                                        .padding(horizontal = 11.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (copiedLicense) PhosphorIcons.Check else PhosphorIcons.Copy,
                                        contentDescription = null,
                                        tint = if (copiedLicense) colors.mintTextOnSurface else colors.textSecondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (copiedLicense) "Copied" else "Copy",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.5.sp
                                        ),
                                        color = if (copiedLicense) colors.mintTextOnSurface else colors.textSecondary
                                    )
                                }
                            }

                            SelectionContainer {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(colors.inputSurface, RoundedCornerShape(16.dp))
                                        .border(0.5.dp, colors.divider, RoundedCornerShape(16.dp))
                                        .padding(14.dp)
                                ) {
                                    Text(
                                        text = MIT_LICENSE_FULL_TEXT,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.5.sp,
                                            lineHeight = 18.sp
                                        ),
                                        color = colors.textSecondaryStrong
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ShiftlyFrostedSubScreenTopBar(
                title = topic.sheetTitle,
                backdropState = backdropState,
                isScrolled = isScrolled,
                onBack = onDismiss,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

private const val SHIFTY_GITHUB_REPO_URL = "https://github.com/Jeysi2405/Shiftly"

private data class AppInfoFeatureItem(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val accentKind: AppInfoAccent
)

private enum class AppInfoAccent {
    AZURE,
    MINT,
    ORANGE
}

private val APP_INFO_FEATURES = listOf(
    AppInfoFeatureItem(
        icon = PhosphorIcons.HomeActive,
        title = "Home & Activity Overview",
        description = "View cash flow, semi-monthly cutoff pay, active loan progress, and an in-app notification inbox, plus a unified Activity timeline with search, filters, and monthly net flow totals.",
        accentKind = AppInfoAccent.AZURE
    ),
    AppInfoFeatureItem(
        icon = PhosphorIcons.Add,
        title = "Quick Add",
        description = "Log expenses, work shifts, wallet transfers, and loan payments from one fast bottom sheet with saved presets, custom date and time pickers, and receipt photos.",
        accentKind = AppInfoAccent.AZURE
    ),
    AppInfoFeatureItem(
        icon = PhosphorIcons.Schedule,
        title = "Work Shifts & Payroll",
        description = "Log shifts with reusable templates and automatic Philippine DOLE wage math (Regular, Rest Day, Holidays, Overtime, Night Differential, and breaks), cutoff schedules, payday auto-splits, and 13th month & deductions tracking.",
        accentKind = AppInfoAccent.MINT
    ),
    AppInfoFeatureItem(
        icon = PhosphorIcons.AccountBalanceWallet,
        title = "Wallets & Card Vault",
        description = "Manage Cash on Hand, e-wallets, and bank accounts with transfers, plus an on-device Bank Card Vault encrypted via Android Keystore.",
        accentKind = AppInfoAccent.AZURE
    ),
    AppInfoFeatureItem(
        icon = PhosphorIcons.ReceiptLong,
        title = "Expenses & Recurring Bills",
        description = "Track daily spending with custom categories, receipt photo attachments, category breakdown charts, and recurring monthly bills with paid status and due alerts.",
        accentKind = AppInfoAccent.ORANGE
    ),
    AppInfoFeatureItem(
        icon = PhosphorIcons.Payments,
        title = "Loans, IOUs & Split Bill",
        description = "Monitor installment loans with payoff progress and due reminders, track IOUs (Owed to me / I owe) with net balances, and split group bills with per-person status.",
        accentKind = AppInfoAccent.MINT
    ),
    AppInfoFeatureItem(
        icon = PhosphorIcons.Lock,
        title = "Privacy, Backups & Updates",
        description = "100% offline local storage with zero accounts, ads, or trackers. Includes App Lock (PIN & biometrics), Hide Balances mode, home widgets, ZIP backups, CSV exports, and signed GitHub releases.",
        accentKind = AppInfoAccent.MINT
    )
)

@Composable
fun AppInfoBottomSheet(
    versionName: String,
    buildNumber: Long,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val cardShape = RoundedCornerShape(22.dp)
    val metricShape = RoundedCornerShape(16.dp)
    var copiedVersionInfo by remember { mutableStateOf(false) }

    LaunchedEffect(copiedVersionInfo) {
        if (copiedVersionInfo) {
            delay(1800)
            copiedVersionInfo = false
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val view = LocalView.current
        val isDark = colors.isDark
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window
            if (window != null) {
                window.setDimAmount(0f)
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }

        val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val backdropState = rememberShiftlyFrostedBackdropState()
        val scrollState = rememberScrollState()
        val isScrolled by remember(scrollState) {
            derivedStateOf { scrollState.value > 0 }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .shiftlyScreenEntrance()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .shiftlyFrostedBackdropSource(backdropState)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = statusBarTop + ShiftlyFrostedSubTopBarHeight + 12.dp,
                            bottom = navBarBottom + 32.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // App identity & build hero card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .shiftlyLightCardElevation(cardShape)
                            .clip(cardShape)
                            .background(colors.card, cardShape)
                            .border(0.5.dp, colors.divider, cardShape)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(colors.azureAccent.copy(alpha = 0.12f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = PhosphorIcons.Smartphone,
                                        contentDescription = null,
                                        tint = colors.azureAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Shifty",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 21.sp
                                        ),
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = "Personal finance & work shift tracker",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontSize = 12.5.sp
                                        ),
                                        color = colors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (copiedVersionInfo) colors.mintContainer.copy(alpha = 0.72f) else colors.inputSurface,
                                        CircleShape
                                    )
                                    .border(0.5.dp, colors.divider, CircleShape)
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        clipboardManager.setText(
                                            AnnotatedString(
                                                "Shifty v$versionName (Build $buildNumber) · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
                                            )
                                        )
                                        copiedVersionInfo = true
                                    }
                                    .padding(horizontal = 11.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (copiedVersionInfo) PhosphorIcons.Check else PhosphorIcons.Copy,
                                    contentDescription = null,
                                    tint = if (copiedVersionInfo) colors.mintTextOnSurface else colors.textSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (copiedVersionInfo) "Copied" else "Copy",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (copiedVersionInfo) colors.mintTextOnSurface else colors.textSecondary
                                )
                            }
                        }

                        // Version and Build Number metrics strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(metricShape)
                                    .background(colors.inputSurface, metricShape)
                                    .border(0.5.dp, colors.divider, metricShape)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Version",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    color = colors.textMuted
                                )
                                Text(
                                    text = "v$versionName",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    ).tabular(),
                                    color = colors.textPrimary
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(metricShape)
                                    .background(colors.inputSurface, metricShape)
                                    .border(0.5.dp, colors.divider, metricShape)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Build number",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    color = colors.textMuted
                                )
                                Text(
                                    text = buildNumber.toString(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp
                                    ).tabular(),
                                    color = colors.textPrimary
                                )
                            }
                        }

                        Text(
                            text = "Shifty is a calm, private, offline-first personal finance and work shift tracker for Android. Track work shifts, semi-monthly payroll, 13th month pay and deductions, wallets, saved bank cards, daily expenses, recurring bills, split bills, IOU records, and installment loans directly on your device.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontSize = 13.5.sp,
                                lineHeight = 20.5.sp
                            ),
                            color = colors.textSecondaryStrong
                        )
                    }

                    // Editorial section header: What Shifty Does
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "What Shifty does",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyLightCardElevation(cardShape)
                                .clip(cardShape)
                                .background(colors.card, cardShape)
                                .border(0.5.dp, colors.divider, cardShape)
                        ) {
                            APP_INFO_FEATURES.forEachIndexed { index, feature ->
                                val iconTint = when (feature.accentKind) {
                                    AppInfoAccent.AZURE -> colors.azureAccent
                                    AppInfoAccent.MINT -> colors.mintTextOnSurface
                                    AppInfoAccent.ORANGE -> colors.iosOrange
                                }
                                val iconFill = when (feature.accentKind) {
                                    AppInfoAccent.AZURE -> colors.azureAccent.copy(alpha = 0.12f)
                                    AppInfoAccent.MINT -> colors.mintContainer.copy(alpha = 0.72f)
                                    AppInfoAccent.ORANGE -> colors.iosOrange.copy(alpha = 0.14f)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(iconFill, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = feature.icon,
                                            contentDescription = null,
                                            tint = iconTint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = feature.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.5.sp
                                            ),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = feature.description,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = GoogleSansFontFamily,
                                                fontSize = 13.sp,
                                                lineHeight = 19.sp
                                            ),
                                            color = colors.textSecondary
                                        )
                                    }
                                }

                                if (index < APP_INFO_FEATURES.lastIndex) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(start = 66.dp, end = 16.dp),
                                        thickness = 0.5.dp,
                                        color = colors.divider
                                    )
                                }
                            }
                        }
                    }

                    // Editorial section header: Details & Source
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Details",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = GoogleSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shiftlyLightCardElevation(cardShape)
                                .clip(cardShape)
                                .background(colors.card, cardShape)
                                .border(0.5.dp, colors.divider, cardShape)
                        ) {
                            AppInfoDetailRow(label = "Developer", value = "Jeysi")
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color = colors.divider
                            )
                            AppInfoDetailRow(label = "Storage", value = "100% Offline · On-device")
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color = colors.divider
                            )
                            AppInfoDetailRow(
                                label = "Platform",
                                value = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color = colors.divider
                            )
                            AppInfoDetailRow(label = "License", value = "MIT License")
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color = colors.divider
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shiftlyPressClickable(role = Role.Button) {
                                        haptics.lightTick()
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, SHIFTY_GITHUB_REPO_URL.toUri())
                                            )
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Repository",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp
                                    ),
                                    color = colors.textSecondary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Jeysi2405/Shiftly",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = GoogleSansFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        ),
                                        color = colors.azureAccent
                                    )
                                    Icon(
                                        imageVector = PhosphorIcons.ChevronRight,
                                        contentDescription = null,
                                        tint = colors.azureAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ShiftlyFrostedSubScreenTopBar(
                title = "App info",
                backdropState = backdropState,
                isScrolled = isScrolled,
                onBack = onDismiss,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun AppInfoDetailRow(
    label: String,
    value: String
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            ),
            color = colors.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            ).tabular(),
            color = colors.textPrimary
        )
    }
}
