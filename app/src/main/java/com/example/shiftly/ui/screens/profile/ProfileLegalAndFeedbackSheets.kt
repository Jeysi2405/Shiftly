package com.example.shiftly.ui.screens.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.shiftly.data.local.AppThemeMode
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlyOutlineVariant
import com.example.shiftly.ui.components.ShiftlySlidingSegmentedControl
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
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
import com.example.shiftly.ui.components.icons.PhosphorIcons
import com.example.shiftly.ui.theme.GoogleSansFontFamily

enum class LegalTopic(val sheetTitle: String) {
    TERMS("Terms and conditions"),
    PRIVACY("Privacy policy"),
    DISCLAIMER("Disclaimer")
}

private data class LegalClause(
    val heading: String,
    val body: String
)

private const val LEGAL_LAST_UPDATED = "Last updated: December 2026"

private fun termsClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Personal use (\"As is\")",
        body = "Shifty is a personal work shift and finance organizer provided \"as is\" without warranties of any kind. You may use it to log work shifts, cutoff pay, 13th month estimates, expenses, custom categories, recurring bills, wallets, saved bank cards, split bills, IOUs, installment loans, and home screen widgets for personal tracking."
    ),
    LegalClause(
        heading = "Accuracy and verification",
        body = "You are responsible for checking your logged shift times, unpaid meal breaks, hourly rates, day types, Philippine holiday selections, deductions, expense entries, wallet balances, split bills, IOU records, and loan schedules before using them for payroll checks, reimbursements, or payments."
    ),
    LegalClause(
        heading = "Local storage, PIN, and backups",
        body = "Shifty stores all records strictly on your device with no accounts or cloud sync. You are responsible for exporting ZIP backups or CSV files before uninstalling the app, clearing app data, or switching devices. For your safety, full card numbers and CVVs are excluded from all backup files and must be re-entered if you restore on another phone. Because there is no server or account recovery, remember your App Lock and Card Vault PIN."
    ),
    LegalClause(
        heading = "App updates and changes",
        body = "Optional updates downloaded in Settings come from official signed Shifty releases on GitHub. Features, calculations, and layouts may be added, adjusted, or retired over time."
    ),
    LegalClause(
        heading = "Limitation of liability",
        body = "The developer is not liable for financial losses, missed due dates, payroll discrepancies, or data loss resulting from reliance on app estimates, delayed device reminders, or unbacked-up device resets."
    ),
    LegalClause(
        heading = "Feedback",
        body = "Messages you send through the Feedback option open your own email app voluntarily. Suggestions and bug reports you choose to share may be used to improve Shifty."
    )
)

private fun privacyClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Offline and local-first by design",
        body = "Shifty works completely offline with no accounts, sign-in, cloud sync, analytics, ads, or third-party tracking SDKs. All shifts, expenses, custom categories, recurring bills, wallets, bank cards, split bills, IOUs, and installment loans stay privately on your device."
    ),
    LegalClause(
        heading = "Encryption, App Lock, and biometrics",
        body = "Sensitive bank card numbers and CVVs are encrypted locally on your device using Android Keystore and are never included in backup exports. Your App Lock and Card Vault PIN is stored locally as a salted cryptographic hash. Biometric unlock is handled strictly by Android's built-in BiometricPrompt, and Shifty never accesses or stores your fingerprint or face data."
    ),
    LegalClause(
        heading = "Camera, photos, and receipts",
        body = "Camera and photo access is optional and only used when you attach a receipt. Receipt images are copied into Shifty's private app storage on your phone and remain there unless you choose to export a backup or share them."
    ),
    LegalClause(
        heading = "Local reminders and widgets",
        body = "When Notifications are enabled in Settings, shift reminders and bill, loan, and IOU due alerts are scheduled and shown strictly on your device with no remote push servers. Home screen widgets read your local on-device data only and respect your Hide Balances setting."
    ),
    LegalClause(
        heading = "Backups, exports, and network access",
        body = "ZIP backups and CSV files are created locally on your phone and shared only with apps you choose. Shifty only accesses the internet when you check for or download official signed updates from GitHub Releases, or when you open your email app to send feedback."
    ),
    LegalClause(
        heading = "Your data control",
        body = "You can edit, export, or permanently delete any record inside Shifty at any time. Clearing app storage or uninstalling Shifty permanently removes all local data from your device."
    )
)

private fun disclaimerClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Personal reference only",
        body = "All shift pay totals, regular hours, unpaid meal break deductions, night differential, overtime, Philippine holiday multipliers, cutoff summaries, 13th month pay projections, cash flow totals, and loan schedules in Shifty are estimates for personal tracking and budgeting only."
    ),
    LegalClause(
        heading = "Philippine holidays and labor rules",
        body = "Auto-detected Philippine Regular and Special Non-Working holidays follow standard statutory dates and movable holiday calculations. Official proclamations, local holidays, or company-specific pay rules may differ, so always confirm the day type on each shift."
    ),
    LegalClause(
        heading = "Not official payroll, tax, or financial advice",
        body = "Shifty does not issue official employer payslips, DOLE, BIR, SSS, PhilHealth, or Pag-IBIG computations, bank or lender statements, or legal and tax advice. Always rely on your employer's official payroll records, lender contracts, and government contribution tables."
    ),
    LegalClause(
        heading = "User-entered figures and alerts",
        body = "All displayed amounts depend on the rates, schedules, breaks, categories, interest terms, and payment dates you enter. Android battery optimization may delay background notifications, so always double-check important payment due dates independently."
    )
)

private fun legalClausesFor(topic: LegalTopic): List<LegalClause> = when (topic) {
    LegalTopic.TERMS -> termsClauses()
    LegalTopic.PRIVACY -> privacyClauses()
    LegalTopic.DISCLAIMER -> disclaimerClauses()
}

@Composable
fun LegalInfoBottomSheet(
    topic: LegalTopic,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val clauses = remember(topic) { legalClausesFor(topic) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .statusBarsPadding()
                .shiftlyScreenEntrance()
        ) {
            ShiftlySubScreenTopBar(
                title = topic.sheetTitle,
                onBack = onDismiss
            )

            val legalScrollState = rememberScrollState()
            val showTopFade by remember(legalScrollState) {
                derivedStateOf { legalScrollState.value > 0 }
            }
            val topFadeAlphaState = animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 220, easing = ShiftlyMotion.FluidEasing),
                label = "legalTopFadeAlpha"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .verticalScroll(legalScrollState)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = LEGAL_LAST_UPDATED,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .padding(horizontal = 4.dp)
                    )
                    clauses.forEach { clause ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .shiftlyLightCardElevation(ShiftlyShapes.Card)
                                .clip(ShiftlyShapes.Card)
                                .background(colors.card, ShiftlyShapes.Card)
                                .shiftlyCardDepthOutline(shape = ShiftlyShapes.Card)
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = clause.heading,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp
                                ),
                                color = colors.textPrimary
                            )
                            Text(
                                text = clause.body,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = GoogleSansFontFamily,
                                    fontSize = 14.sp,
                                    lineHeight = 23.sp
                                ),
                                color = colors.textSecondaryStrong
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                }

                // Smooth solid-to-clear black fade directly below sticky header (only visible when scrolled)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(22.dp)
                        .graphicsLayer { alpha = topFadeAlphaState.value }
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(colors.background, Color.Transparent)
                            )
                        )
                )
            }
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = SmokedSheetTopShape
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shiftlySheetEntrance()
                .smokedGlassSheet(shape = SmokedSheetTopShape)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 36.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(colors.dragHandle)
                    )
                }

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Send feedback",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() }
                    )
                    IconButton(
                        onClick = {
                            haptics.lightTick()
                            onDismiss()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = PhosphorIcons.Close,
                            contentDescription = "Close",
                            tint = colors.iconNeutral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = "Opens your email app with your message pre-filled.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = GoogleSansFontFamily,
                        lineHeight = 19.sp
                    ),
                    color = colors.textSecondary
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Feedback type",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.textSecondary
                    )
                    // Silky sliding segmented toggle matching app-wide controls
                    ShiftlySlidingSegmentedControl(
                        options = FEEDBACK_TYPE_OPTIONS,
                        selectedOption = selectedType,
                        labelProvider = { it },
                        onSelect = { selectedType = it },
                        height = 46.dp,
                        withOutline = false,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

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

                // Flat borderless toggle card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(colors.inputSurface, RoundedCornerShape(14.dp))
                        .shiftlyPressClickable(role = Role.Switch) {
                            haptics.lightTick()
                            includeDeviceInfo = !includeDeviceInfo
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Adds Shifty version, Android OS, and device model to help troubleshoot issues.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = GoogleSansFontFamily,
                                lineHeight = 18.sp
                            ),
                            color = colors.textMuted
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

                if (!canSend) {
                    Text(
                        text = "Add details above to send your feedback.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = GoogleSansFontFamily,
                            fontSize = 12.sp
                        ),
                        color = colors.textMuted,
                        modifier = Modifier.padding(horizontal = 4.dp)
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
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFontFamily,
                fontWeight = FontWeight.Medium
            ),
            color = colors.textSecondary
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.inputSurface, RoundedCornerShape(14.dp))
                .shiftlyCardDepthOutline(RoundedCornerShape(14.dp), ShiftlyOutlineVariant.INPUT)
                .padding(horizontal = 16.dp, vertical = 14.dp)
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
                    .let { mod ->
                        if (!singleLine) mod.heightIn(min = (minHeight - 28.dp).coerceAtLeast(68.dp)) else mod
                    }
            )
        }
    }
}
