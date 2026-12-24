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
import com.example.shiftly.ui.components.ShiftlySubScreenTopBar
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.shiftlyCardDepthOutline
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyScreenEntrance
import com.example.shiftly.ui.components.shiftlySheetEntrance
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.ShiftlyBlueSaveButton
import com.example.shiftly.ui.screens.SmokedSheetTopShape
import com.example.shiftly.ui.screens.smokedGlassSheet
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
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

private fun termsClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Personal use (\"As is\")",
        body = "Shifty is provided as a personal finance and work shift tracker on an \"as is\" basis without warranties of any kind. You may use it to log shifts, expenses, wallets, saved card details, split bills, utang records, and installment loans for personal organization."
    ),
    LegalClause(
        heading = "Accuracy and verification",
        body = "You are responsible for reviewing and verifying your logged work hours, hourly rates, expense amounts, wallet balances, shared balances, and loan schedules before using them for payroll checks, reimbursements, or financial decisions."
    ),
    LegalClause(
        heading = "Local data and backups",
        body = "Shifty stores all records strictly on your device with no cloud sync, so you are responsible for exporting backups or CSV files before uninstalling the app, clearing app storage, or switching devices. For your safety, full card numbers and CVVs are excluded from plain JSON backups and should be re-entered manually if you restore on another device."
    ),
    LegalClause(
        heading = "App updates",
        body = "Optional updates downloaded inside Settings come from official signed Shifty releases on GitHub and may improve, adjust, or retire features over time."
    )
)

private fun privacyClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Offline and local-first storage",
        body = "Shifty works completely offline with no accounts, sign-in, or cloud tracking. All shifts, expenses, wallets, split bills, utang entries, and installment loans are stored privately on your device and are never sent to external servers. Sensitive bank card details are encrypted on your device using Android Keystore, and full card numbers and CVVs are excluded from plain JSON backups."
    ),
    LegalClause(
        heading = "Receipts and media",
        body = "Receipt photos captured with your camera or chosen from your gallery are copied into Shifty's private app storage on your device. They stay on your phone unless you choose to export or share them."
    ),
    LegalClause(
        heading = "Notifications",
        body = "When you turn on Notifications in Settings, shift and bill reminders are scheduled and displayed locally on your device without using remote push notification servers."
    ),
    LegalClause(
        heading = "Network access",
        body = "Shifty only uses the internet when checking for or downloading official app updates from GitHub Releases, or when you tap Send feedback to open your own email app. No analytics or advertising trackers are included."
    )
)

private fun disclaimerClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Personal reference only",
        body = "All shift pay totals, regular hours, night differential, overtime, holiday multipliers, cash flow summaries, and installment loan computations in Shifty are estimates provided strictly for personal tracking and budgeting."
    ),
    LegalClause(
        heading = "Not official payroll or financial advice",
        body = "Shifty does not issue official employer payslips, bank or lender loan statements, accounting reports, or tax advice. Always rely on your employer's official payroll documents, lender contracts, and government contribution tables for formal records."
    ),
    LegalClause(
        heading = "User-entered figures",
        body = "Displayed totals depend directly on the hourly rates, shift schedules, day types, expenses, interest rates, and payment dates you enter. Double-check entries whenever exact figures are required."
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
            val topFadeAlpha by animateFloatAsState(
                targetValue = if (showTopFade) 1f else 0f,
                animationSpec = tween(durationMillis = 160),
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
                    clauses.forEach { clause ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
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
                        .graphicsLayer { alpha = topFadeAlpha }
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
                    // Segmented toggle matching shared corner radius
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.inputSurface, RoundedCornerShape(14.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FEEDBACK_TYPE_OPTIONS.forEach { option ->
                            val isSelected = selectedType == option
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        color = if (isSelected) colors.azurePrimary else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .shiftlyPressClickable(role = Role.RadioButton) {
                                        if (!isSelected) {
                                            haptics.lightTick()
                                            selectedType = option
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                                    .semantics { selected = isSelected },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleSansFontFamily,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = if (isSelected) colors.onAccent else colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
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
