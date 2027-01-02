package com.example.shiftly.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.ui.components.ShiftlyFrostedSubScreenTopBar
import com.example.shiftly.ui.components.ShiftlyFrostedSubTopBarHeight
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyModalBottomSheet
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.ShiftlySlidingSegmentedControl
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.rememberShiftlyFrostedBackdropState
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyFrostedBackdropSource
import com.example.shiftly.ui.screens.shiftlyLightCardElevation
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyScreenEntrance
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyMotion
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.rememberShiftlyHaptics
import com.example.shiftly.ui.theme.tabular
import java.io.File
import java.util.Locale
import kotlinx.coroutines.delay
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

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
    ),
    LegalClause(
        heading = "Feedback",
        body = "Messages you send through Feedback open your own email app voluntarily. Suggestions and bug reports you choose to share may be used to improve Shifty without obligation."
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
        body = "ZIP backups and CSV exports are generated locally on your phone and shared only with apps you explicitly select. Shifty only uses the internet when you check for, view the changelog of, or download official signed updates from GitHub Releases, or when you open your email app to send feedback."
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

private val FEEDBACK_TYPE_OPTIONS = listOf("Suggestion", "Bug", "Other")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackBottomSheet(
    defaultName: String,
    onDismiss: () -> Unit,
    onSendFeedback: (
        feedbackType: String,
        subject: String,
        senderName: String,
        details: String,
        includeDeviceInfo: Boolean
    ) -> Unit
) {
    val colors = ShiftlyColors.current
    val haptics = rememberShiftlyHaptics()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedType by remember { mutableStateOf(FEEDBACK_TYPE_OPTIONS.first()) }
    var subjectInput by remember { mutableStateOf("") }
    var nameInput by remember(defaultName) { mutableStateOf(defaultName.trim()) }
    var detailsInput by remember { mutableStateOf("") }
    var includeDeviceInfo by remember { mutableStateOf(true) }

    val canSend = detailsInput.isNotBlank()

    ShiftlyModalBottomSheet(
        onDismiss = onDismiss,
        sheetState = sheetState,
        verticalSpacing = 14.dp
    ) {
        ShiftlySheetHeader(title = "Send feedback")

        ShiftlySlidingSegmentedControl(
            options = FEEDBACK_TYPE_OPTIONS,
            selectedOption = selectedType,
            labelProvider = { it },
            onSelect = { selectedType = it },
            height = 44.dp,
            withOutline = false,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth()
        )

        FeedbackInsetTextField(
            label = "Subject",
            value = subjectInput,
            onValueChange = { subjectInput = it },
            placeholder = "Short summary (e.g., Feature idea or bug)",
            singleLine = true,
            capitalization = KeyboardCapitalization.Sentences
        )

        FeedbackInsetTextField(
            label = "Name (optional)",
            value = nameInput,
            onValueChange = { nameInput = it },
            placeholder = "e.g., Juan",
            singleLine = true,
            capitalization = KeyboardCapitalization.Words
        )

        FeedbackInsetTextField(
            label = "Details",
            value = detailsInput,
            onValueChange = { detailsInput = it },
            placeholder = "Describe your suggestion or the steps to reproduce the bug...",
            singleLine = false,
            minHeight = 110.dp,
            capitalization = KeyboardCapitalization.Sentences
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.inputSurface, RoundedCornerShape(16.dp))
                .border(0.5.dp, colors.divider, RoundedCornerShape(16.dp))
                .shiftlyPressClickable(role = Role.Switch) {
                    haptics.lightTick()
                    includeDeviceInfo = !includeDeviceInfo
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Include app & device info",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp
                    ),
                    color = colors.textPrimary
                )
            }
            ShiftlyIosSwitch(
                checked = includeDeviceInfo,
                onCheckedChange = {
                    haptics.lightTick()
                    includeDeviceInfo = it
                }
            )
        }

        ShiftlyBlueSaveButton(
            text = "Send feedback",
            enabled = canSend,
            onClick = {
                if (canSend) {
                    haptics.lightTick()
                    onSendFeedback(
                        selectedType,
                        subjectInput.trim(),
                        nameInput.trim(),
                        detailsInput.trim(),
                        includeDeviceInfo
                    )
                }
            },
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun FeedbackInsetTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean,
    minHeight: Dp = 52.dp,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.Sentences
) {
    val colors = ShiftlyColors.current
    var isFocused by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp
            ),
            color = if (isFocused) colors.azureAccent else colors.textSecondary,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clip(fieldShape)
                .background(colors.inputSurface, fieldShape)
                .border(
                    width = if (isFocused) 1.dp else 0.5.dp,
                    color = if (isFocused) colors.azureAccent.copy(alpha = 0.65f) else colors.divider,
                    shape = fieldShape
                )
                .padding(horizontal = 14.dp, vertical = 13.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = GoogleSansFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    ),
                    color = colors.textMuted
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                keyboardOptions = KeyboardOptions(capitalization = capitalization),
                cursorBrush = SolidColor(colors.azureAccent),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = GoogleSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = colors.textPrimary,
                    lineHeight = 20.sp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused }
                    .let { mod ->
                        if (!singleLine) mod.heightIn(min = (minHeight - 28.dp).coerceAtLeast(68.dp)) else mod
                    }
            )
        }
    }
}
