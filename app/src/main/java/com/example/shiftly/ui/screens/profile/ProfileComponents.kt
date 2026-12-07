package com.example.shiftly.ui.screens.profile

import android.content.Context
import android.content.ContextWrapper
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.shiftly.R
import com.example.shiftly.data.local.CategoryBudgetSetting
import com.example.shiftly.data.local.ManagedCategorySetting
import com.example.shiftly.ui.components.ShiftlyDeleteConfirmDialog
import com.example.shiftly.ui.components.ShiftlyFormTextField
import com.example.shiftly.ui.components.ShiftlyGlassCard
import com.example.shiftly.ui.components.ShiftlyGroupLabel
import com.example.shiftly.ui.components.ShiftlyHairlineDivider
import com.example.shiftly.ui.components.ShiftlyIosIconTile
import com.example.shiftly.ui.components.ShiftlyIosSegmentedControl
import com.example.shiftly.ui.components.ShiftlyIosSwitch
import com.example.shiftly.ui.components.ShiftlySecondaryTextButton
import com.example.shiftly.ui.components.ShiftlySheetBottomButtons
import com.example.shiftly.ui.components.ShiftlySheetCloseButton
import com.example.shiftly.ui.components.ShiftlySheetDragHandle
import com.example.shiftly.ui.components.ShiftlySheetHeader
import com.example.shiftly.ui.components.icons.ShiftlyAnimatedIcon
import com.example.shiftly.ui.components.ShiftlyVerticalHairlineDivider
import com.example.shiftly.ui.components.shiftlyPressClickable
import com.example.shiftly.ui.components.shiftlyPressEffect
import com.example.shiftly.ui.components.shiftlySheetScrimColor
import com.example.shiftly.ui.screens.ElectricBlue
import com.example.shiftly.ui.screens.EmeraldSuccess
import com.example.shiftly.ui.screens.RoseAlert
import com.example.shiftly.ui.screens.SoftBlue
import com.example.shiftly.ui.screens.adaptiveDarkGlass
import com.example.shiftly.ui.screens.expense.ExpenseViewModel
import com.example.shiftly.ui.screens.expense.categoryIcon
import com.example.shiftly.ui.theme.ObsidianBackground
import com.example.shiftly.ui.theme.PureWhite
import com.example.shiftly.ui.theme.ShiftlyColors
import com.example.shiftly.ui.theme.ShiftlyShapes
import com.example.shiftly.ui.theme.SlateSurfaceVariant
import com.example.shiftly.ui.theme.TextPrimary
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.ui.theme.tabular
import com.example.shiftly.utils.PinSecurity
import com.example.shiftly.utils.ShiftlyFormatters
import java.io.File
import java.util.Locale

private val CURRENCY_OPTIONS = listOf(
    "₱" to "Philippine Peso (PHP)",
    "$" to "US Dollar (USD)",
    "€" to "Euro (EUR)",
    "£" to "British Pound (GBP)",
    "¥" to "Japanese Yen (JPY)"
)

private val APP_LOCK_METHOD_OPTIONS = listOf(
    "PIN & Fingerprint",
    "4-Digit PIN",
    "Fingerprint Only"
)

private val APP_LOCK_TIMEOUT_OPTIONS = listOf(
    0 to "Immediately",
    30 to "After 30 seconds",
    60 to "After 1 minute",
    300 to "After 5 minutes"
)

fun formatAppLockTimeoutLabel(seconds: Int): String = when (seconds) {
    0 -> "Immediately"
    30 -> "After 30s"
    60 -> "After 1m"
    300 -> "After 5m"
    else -> "After ${seconds}s"
}

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

class ShiftlySheetActionState {
    var onSave: (() -> Unit)? = null
    var enabled by mutableStateOf(true)
}

private fun filterSingleDecimalInput(raw: String, current: String): String {
    val filtered = raw.filter { it.isDigit() || it == '.' }
    return if (filtered.count { it == '.' } <= 1) filtered else current
}

private fun formatEditableNumber(value: Double): String {
    if (!value.isFinite()) return "0"
    return if (value % 1.0 == 0.0) value.toInt().toString() else "%.2f".format(value)
}

@Composable
private fun shiftlySheetFieldColors(): androidx.compose.material3.TextFieldColors {
    val colors = ShiftlyColors.current
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.azureAccent,
        unfocusedBorderColor = Color.Transparent,
        focusedLabelColor = colors.azureAccent,
        unfocusedLabelColor = colors.textSecondary,
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        cursorColor = colors.azureAccent,
        focusedContainerColor = colors.cardElevated,
        unfocusedContainerColor = colors.cardElevated
    )
}

private val TrensitProfilePitchBlack = Color(0xFF000000)
private val TrensitProfileCardSurface = Color(0xFF121215)
private val TrensitProfileCardBorder = Color(0xFF2C2C30)
private val TrensitProfileInnerBorder = Color(0xFF222226)
private val TrensitProfileBadgeSurface = Color(0xFF1C1C21)
private val TrensitProfileMutedGray = Color(0xFF8E8E93)
private val TrensitProfilePureWhite = Color(0xFFFFFFFF)
private val TrensitProfileGainGreen = Color(0xFF34D399)
private val TrensitProfileLossCoral = Color(0xFFFB7185)

private val ProfileGlassCardShape = RoundedCornerShape(24.dp)
private val ProfileInnerTileShape = RoundedCornerShape(16.dp)
private val PROFILE_CURRENCY_SYMBOLS = listOf("₱", "$", "€", "£", "¥")

private fun Modifier.trensitProfileGlassCard(
    shape: Shape = ProfileGlassCardShape
): Modifier = this
    .clip(shape)
    .background(TrensitProfileCardSurface, shape)
    .border(
        width = 1.dp,
        color = TrensitProfileCardBorder,
        shape = shape
    )

private fun Modifier.trensitProfileInnerBox(
    shape: Shape = ProfileInnerTileShape
): Modifier = this
    .clip(shape)
    .background(TrensitProfilePitchBlack, shape)
    .border(
        width = 1.dp,
        color = TrensitProfileInnerBorder,
        shape = shape
    )

@Composable
private fun ProfileSectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text.uppercase(Locale.ENGLISH),
        style = MaterialTheme.typography.labelMedium.copy(
            fontFamily = UrbanistFontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        ),
        color = TrensitProfileMutedGray,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() }
    )
}

@Composable
private fun TrensitMonochromeSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = TrensitProfilePitchBlack,
            checkedTrackColor = TrensitProfilePureWhite,
            checkedBorderColor = TrensitProfilePureWhite,
            uncheckedThumbColor = TrensitProfileMutedGray,
            uncheckedTrackColor = TrensitProfileBadgeSurface,
            uncheckedBorderColor = TrensitProfileCardBorder
        )
    )
}

/**
 * Tappable Trensit Monochrome OLED profile identity card surfacing name, role/workplace,
 * schedule type, weekly target hours, and default hourly rate.
 */
@Composable
fun ProfileIdentityCard(
    userName: String,
    jobTitle: String,
    workplace: String,
    workType: String,
    targetWeeklyHours: Double,
    currencySymbol: String,
    defaultHourlyRate: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trimmedName = userName.trim()
    val initials = remember(trimmedName) {
        trimmedName.split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")
    }
    val roleSummary = remember(jobTitle, workplace) {
        listOf(jobTitle.trim(), workplace.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" · ")
    }
    val workMetadata = remember(workType, targetWeeklyHours, currencySymbol, defaultHourlyRate) {
        buildList {
            workType.trim().takeIf { it.isNotEmpty() }?.let(::add)
            if (targetWeeklyHours > 0.0) {
                add("${ShiftlyFormatters.formatHours(targetWeeklyHours, compact = true)}/wk")
            }
            if (defaultHourlyRate > 0.0) {
                add("${ShiftlyFormatters.formatCurrency(currencySymbol, defaultHourlyRate)}/hr")
            }
        }.joinToString(" · ")
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minWidth = 48.dp, minHeight = 76.dp)
            .trensitProfileGlassCard(shape = ProfileGlassCardShape)
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(TrensitProfilePitchBlack, CircleShape)
                    .border(
                        width = 1.dp,
                        color = TrensitProfileCardBorder,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (initials.isNotEmpty()) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = TrensitProfilePureWhite
                    )
                } else {
                    ShiftlyAnimatedIcon(
                        iconRes = R.drawable.ic_lucide_user,
                        contentDescription = null,
                        tint = TrensitProfilePureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = trimmedName.ifEmpty { "Set Up Your Profile" },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    ),
                    color = TrensitProfilePureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (roleSummary.isNotEmpty()) {
                    Text(
                        text = roleSummary,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = UrbanistFontFamily),
                        color = TrensitProfileMutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (workMetadata.isNotEmpty()) {
                    Text(
                        text = workMetadata,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TrensitProfileMutedGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            ShiftlyAnimatedIcon(
                iconRes = R.drawable.ic_lucide_chevron_right,
                contentDescription = "Edit profile",
                tint = TrensitProfileMutedGray,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Standalone Trensit Monochrome OLED Glass card for Shift Rate & Currency controls with 48.dp touch targets.
 */
@Composable
fun ProfileWorkRateAndCurrencyCard(
    currencySymbol: String,
    defaultHourlyRate: Double,
    onSaveWorkRateAndCurrency: (currencySymbol: String, hourlyRate: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    var selectedCurrency by remember(currencySymbol) { mutableStateOf(currencySymbol) }
    var rateInput by remember(defaultHourlyRate) {
        mutableStateOf(if (defaultHourlyRate > 0.0) formatEditableNumber(defaultHourlyRate) else "")
    }
    val parsedRate = remember(rateInput) { rateInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0 }
    val isSaveEnabled = rateInput.isBlank() || (rateInput.toDoubleOrNull()?.isFinite() == true)

    val inputTextStyle = MaterialTheme.typography.bodyLarge.copy(
        fontFamily = UrbanistFontFamily,
        fontWeight = FontWeight.SemiBold,
        color = TrensitProfilePureWhite,
        fontFeatureSettings = "tnum"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .trensitProfileGlassCard(shape = ProfileGlassCardShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileSectionTitle(text = "Shift Rate & Currency")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PROFILE_CURRENCY_SYMBOLS.forEach { symbol ->
                    val isSelected = selectedCurrency == symbol
                    val chipInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                color = if (isSelected) TrensitProfilePureWhite else TrensitProfilePitchBlack,
                                shape = CircleShape
                            )
                            .then(
                                if (isSelected) {
                                    Modifier
                                } else {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = TrensitProfileInnerBorder,
                                        shape = CircleShape
                                    )
                                }
                            )
                            .shiftlyPressEffect(chipInteraction)
                            .shiftlyPressClickable(role = Role.Tab) {
                                if (!isSelected) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCurrency = symbol
                                }
                            }
                            .semantics {
                                selected = isSelected
                                contentDescription = "Currency $symbol"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = symbol,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = if (isSelected) TrensitProfilePitchBlack else TrensitProfilePureWhite,
                            maxLines = 1
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Default Hourly Rate",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = TrensitProfileMutedGray
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .trensitProfileInnerBox(ProfileInnerTileShape)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = selectedCurrency,
                        style = inputTextStyle.copy(color = TrensitProfilePureWhite)
                    )
                    BasicTextField(
                        value = rateInput,
                        onValueChange = { rateInput = filterSingleDecimalInput(it, rateInput) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        cursorBrush = SolidColor(TrensitProfilePureWhite),
                        textStyle = inputTextStyle,
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (rateInput.isEmpty()) {
                                    Text(
                                        text = "0.00",
                                        style = inputTextStyle.copy(color = TrensitProfileMutedGray)
                                    )
                                }
                                innerTextField()
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "/hr",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.Medium
                        ),
                        color = TrensitProfileMutedGray
                    )
                }
            }

            val saveInteraction = remember { MutableInteractionSource() }
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSaveWorkRateAndCurrency(selectedCurrency, parsedRate)
                },
                enabled = isSaveEnabled,
                interactionSource = saveInteraction,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = TrensitProfilePureWhite,
                    contentColor = TrensitProfilePitchBlack,
                    disabledContainerColor = TrensitProfilePureWhite.copy(alpha = 0.35f),
                    disabledContentColor = TrensitProfilePitchBlack.copy(alpha = 0.6f)
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    disabledElevation = 0.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .height(48.dp)
                    .shiftlyPressEffect(saveInteraction, enabled = isSaveEnabled)
            ) {
                Text(
                    text = "Save",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

/**
 * Separated All-Time Snapshot and Shift Rate & Currency cards with 14.dp vertical spacing.
 */
@Composable
fun ProfileOverviewAndWorkRateCard(
    currencySymbol: String,
    defaultHourlyRate: Double,
    totalShifts: Int,
    totalHoursWorked: Double,
    totalEarnings: Double,
    totalExpenses: Double,
    onSaveWorkRateAndCurrency: (currencySymbol: String, hourlyRate: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ProfileSnapshotGlassCard(
            currencySymbol = currencySymbol,
            totalShifts = totalShifts,
            totalHoursWorked = totalHoursWorked,
            totalEarnings = totalEarnings,
            totalExpenses = totalExpenses
        )
        ProfileWorkRateAndCurrencyCard(
            currencySymbol = currencySymbol,
            defaultHourlyRate = defaultHourlyRate,
            onSaveWorkRateAndCurrency = onSaveWorkRateAndCurrency
        )
    }
}

@Composable
private fun ProfilePitchBlackStatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .trensitProfileInnerBox(ProfileInnerTileShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium
            ),
            color = TrensitProfileMutedGray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Unified Trensit Monochrome OLED Glass card combining App Lock (PIN & Biometrics) controls
 * and Offline Backup / Export actions with pitch-black action rows and monochrome pill buttons.
 */
@Composable
fun ProfileSecurityAndDataCard(
    appLockEnabled: Boolean,
    appLockMethod: String,
    onToggleAppLock: (Boolean) -> Unit,
    onConfigureAppLock: () -> Unit,
    onExportBackup: () -> Unit,
    onExportCsv: () -> Unit,
    onRestoreBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .trensitProfileGlassCard(shape = ProfileGlassCardShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileSectionTitle(text = "Security & Data")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .trensitProfileInnerBox(ProfileInnerTileShape)
                    .shiftlyPressClickable(role = Role.Button, onClick = onConfigureAppLock)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = R.drawable.ic_lucide_fingerprint,
                    contentDescription = null,
                    tint = TrensitProfilePureWhite,
                    animateOnMount = false,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "App Lock",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = TrensitProfilePureWhite,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                TrensitMonochromeSwitch(
                    checked = appLockEnabled,
                    onCheckedChange = onToggleAppLock
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .trensitProfileInnerBox(ProfileInnerTileShape)
                    .shiftlyPressClickable(role = Role.Button, onClick = onConfigureAppLock)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShiftlyAnimatedIcon(
                    iconRes = R.drawable.ic_lucide_lock,
                    contentDescription = null,
                    tint = TrensitProfilePureWhite,
                    animateOnMount = false,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "PIN & Biometrics",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = TrensitProfilePureWhite,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = appLockMethod.replace(" Only", ""),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = TrensitProfileMutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                ShiftlyAnimatedIcon(
                    iconRes = R.drawable.ic_lucide_chevron_right,
                    contentDescription = null,
                    tint = TrensitProfileMutedGray,
                    animateOnMount = false,
                    modifier = Modifier.size(16.dp)
                )
            }

            ProfileDataActionTile(
                iconRes = R.drawable.ic_lucide_cloud_upload,
                title = "Export Backup",
                buttonLabel = "Export",
                isPrimaryPill = true,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onExportBackup()
                }
            )

            ProfileDataActionTile(
                iconRes = R.drawable.ic_lucide_file_text,
                title = "Export CSV",
                buttonLabel = "Export",
                isPrimaryPill = true,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onExportCsv()
                }
            )

            ProfileDataActionTile(
                iconRes = R.drawable.ic_lucide_rotate_ccw,
                title = "Restore Backup",
                buttonLabel = "Restore",
                isPrimaryPill = false,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onRestoreBackup()
                }
            )
        }
    }
}

@Composable
private fun ProfileDataActionTile(
    @DrawableRes iconRes: Int,
    title: String,
    buttonLabel: String,
    isPrimaryPill: Boolean,
    onClick: () -> Unit
) {
    val buttonInteraction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .trensitProfileInnerBox(ProfileInnerTileShape)
            .padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShiftlyAnimatedIcon(
            iconRes = iconRes,
            contentDescription = null,
            tint = TrensitProfilePureWhite,
            animateOnMount = false,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            ),
            color = TrensitProfilePureWhite,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Button(
            onClick = onClick,
            interactionSource = buttonInteraction,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPrimaryPill) TrensitProfilePureWhite else TrensitProfileBadgeSurface,
                contentColor = if (isPrimaryPill) TrensitProfilePitchBlack else TrensitProfilePureWhite
            ),
            border = if (isPrimaryPill) null else BorderStroke(1.dp, TrensitProfileCardBorder),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier
                .defaultMinSize(minWidth = 72.dp, minHeight = 48.dp)
                .shiftlyPressEffect(buttonInteraction)
        ) {
            Text(
                text = buttonLabel,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * Compact Trensit Monochrome OLED Glass container for secondary Profile preferences & app links,
 * using pitch-black inner rows with zero dividers.
 */
@Composable
fun ProfileGlassSettingsCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .trensitProfileGlassCard(shape = ProfileGlassCardShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileSectionTitle(text = title)
            content()
        }
    }
}

@Composable
fun SettingsOutlinedGroupBox(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val boxShape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(boxShape)
            .background(Color(0xFF0A0A0D), boxShape)
            .border(1.dp, Color(0xFF2C2C35), boxShape),
        content = content
    )
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun ProfilePitchBlackRow(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    title: String,
    trailingText: String? = null,
    outlined: Boolean = false,
    inGroup: Boolean = false,
    onClick: () -> Unit
) {
    val boxShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .then(
                if (outlined) {
                    Modifier
                        .clip(boxShape)
                        .background(Color(0xFF0A0A0D), boxShape)
                        .border(1.dp, Color(0xFF2C2C35), boxShape)
                } else {
                    Modifier
                }
            )
            .shiftlyPressClickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = if (outlined || inGroup) 14.dp else 4.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShiftlyAnimatedIcon(
            iconRes = iconRes,
            contentDescription = null,
            tint = TrensitProfilePureWhite,
            animateOnMount = false,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            ),
            color = TrensitProfilePureWhite,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                color = TrensitProfileMutedGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        ShiftlyAnimatedIcon(
            iconRes = R.drawable.ic_lucide_chevron_right,
            contentDescription = null,
            tint = TrensitProfileMutedGray,
            animateOnMount = false,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun ProfilePitchBlackSwitchRow(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    outlined: Boolean = false,
    onRowClick: () -> Unit = { onCheckedChange(!checked) }
) {
    val boxShape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .then(
                if (outlined) {
                    Modifier
                        .clip(boxShape)
                        .background(Color(0xFF0A0A0D), boxShape)
                        .border(1.dp, Color(0xFF2C2C35), boxShape)
                } else {
                    Modifier
                }
            )
            .shiftlyPressClickable(role = Role.Button, onClick = onRowClick)
            .padding(horizontal = if (outlined) 14.dp else 4.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ShiftlyAnimatedIcon(
            iconRes = iconRes,
            contentDescription = null,
            tint = TrensitProfilePureWhite,
            animateOnMount = false,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            ),
            color = TrensitProfilePureWhite,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        TrensitMonochromeSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingsInlineUpdateSection(
    installedVersion: String,
    state: UpdateState,
    onCheckUpdates: () -> Unit,
    onOpenUpdateSheet: () -> Unit = {},
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: (File) -> Unit,
    outlined: Boolean = true,
    inGroup: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    val boxShape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (outlined) {
                    Modifier
                        .clip(boxShape)
                        .background(Color(0xFF0A0A0D), boxShape)
                        .border(1.dp, Color(0xFF2C2C35), boxShape)
                } else {
                    Modifier
                }
            )
            .shiftlyPressClickable(role = Role.Button) {
                when (state) {
                    is UpdateState.Available,
                    is UpdateState.Downloading,
                    is UpdateState.ReadyToInstall -> onOpenUpdateSheet()
                    else -> onCheckUpdates()
                }
            }
            .padding(horizontal = if (outlined || inGroup) 14.dp else 4.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShiftlyAnimatedIcon(
                iconRes = R.drawable.ic_lucide_rotate_ccw,
                contentDescription = null,
                tint = TrensitProfilePureWhite,
                animateOnMount = false,
                modifier = Modifier.size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Check for Updates",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = TrensitProfilePureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val statusText = when (state) {
                    UpdateState.Idle -> "Version $installedVersion"
                    UpdateState.Checking -> "Checking for updates..."
                    is UpdateState.UpToDate -> "Up to date · Version ${state.currentVersion}"
                    is UpdateState.Available -> buildString {
                        append("Version ${state.latestVersion} available")
                        if (state.sizeBytes > 0L) append(" · ${formatMegabytes(state.sizeBytes)}")
                    }
                    is UpdateState.Downloading -> "Downloading v${state.latestVersion} · ${state.percent}%"
                    is UpdateState.ReadyToInstall -> "Version ${state.latestVersion} ready to install"
                    is UpdateState.Error -> state.message
                }
                val statusColor = when (state) {
                    is UpdateState.UpToDate, is UpdateState.ReadyToInstall -> TrensitProfileGainGreen
                    is UpdateState.Available -> colors.azureAccent
                    is UpdateState.Error -> TrensitProfileLossCoral
                    else -> TrensitProfileMutedGray
                }
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = statusColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            when (state) {
                UpdateState.Checking -> {
                    CircularProgressIndicator(
                        color = colors.azurePrimary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }
                UpdateState.Idle, is UpdateState.UpToDate, is UpdateState.Error -> {
                    TextButton(
                        onClick = onCheckUpdates,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Text(
                            text = if (state is UpdateState.Error) "Retry" else "Check",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.azureAccent
                        )
                    }
                }
                is UpdateState.Available -> {
                    Button(
                        onClick = onDownload,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = PureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                    ) {
                        Text(
                            text = "Download",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
                is UpdateState.Downloading -> {
                    TextButton(
                        onClick = onCancelDownload,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TrensitProfileLossCoral
                        )
                    }
                }
                is UpdateState.ReadyToInstall -> {
                    Button(
                        onClick = { onInstall(state.apkFile) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = PureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
                    ) {
                        Text(
                            text = "Install",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }

        if (state is UpdateState.Available && state.changelogBullets.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.changelogBullets.forEach { bullet ->
                    ReleaseBulletLine(text = bullet)
                }
            }
        }

        if (state is UpdateState.Downloading) {
            val fraction = (state.percent / 100f).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 32.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(colors.cardElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = fraction)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(colors.azurePrimary)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (state.totalBytes > 0L) {
                            "${formatMegabytes(state.downloadedBytes)} / ${formatMegabytes(state.totalBytes)}"
                        } else {
                            formatMegabytes(state.downloadedBytes)
                        },
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TrensitProfileMutedGray
                    )
                    Text(
                        text = formatSpeedMbPerSec(state.speedBytesPerSec),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontFeatureSettings = "tnum"
                        ),
                        color = TrensitProfileMutedGray
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileSnapshotGlassCard(
    currencySymbol: String,
    totalShifts: Int,
    totalHoursWorked: Double,
    totalEarnings: Double,
    totalExpenses: Double
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .trensitProfileGlassCard(shape = ProfileGlassCardShape)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfileSectionTitle(text = "All-Time Snapshot")

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfilePitchBlackStatTile(
                        label = "Shifts Logged",
                        value = totalShifts.toString(),
                        valueColor = TrensitProfilePureWhite,
                        modifier = Modifier.weight(1f)
                    )
                    ProfilePitchBlackStatTile(
                        label = "Total Hours",
                        value = ShiftlyFormatters.formatHours(totalHoursWorked, compact = true),
                        valueColor = TrensitProfilePureWhite,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfilePitchBlackStatTile(
                        label = "Shift Earnings",
                        value = ShiftlyFormatters.formatCurrency(currencySymbol, totalEarnings),
                        valueColor = TrensitProfileGainGreen,
                        modifier = Modifier.weight(1f)
                    )
                    ProfilePitchBlackStatTile(
                        label = "Tracked Expenses",
                        value = ShiftlyFormatters.formatCurrency(currencySymbol, totalExpenses),
                        valueColor = if (totalExpenses > 0.0) TrensitProfileLossCoral else TrensitProfileMutedGray,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsGroupCard(
    groupTitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        ShiftlyGroupLabel(text = groupTitle)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
private fun SettingsRowIconTile(
    @DrawableRes iconRes: Int,
    iconTint: Color,
    triggerKey: Any? = null
) {
    val colors = ShiftlyColors.current
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.iconNeutralContainer),
        contentAlignment = Alignment.Center
    ) {
        ShiftlyAnimatedIcon(
            iconRes = iconRes,
            contentDescription = null,
            tint = colors.iconNeutral,
            triggerKey = triggerKey,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun SettingsChevronRow(
    @DrawableRes iconRes: Int,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    iconBg: Color = ShiftlyColors.current.azurePrimary,
    iconTint: Color = iconBg,
    trailingBadge: String? = null,
    trailingText: String? = null
) {
    val colors = ShiftlyColors.current
    var tapCount by remember { mutableIntStateOf(0) }
    Surface(
        shape = ShiftlyShapes.Card,
        color = colors.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(ShiftlyShapes.Card)
            .shiftlyPressClickable(onClick = {
                tapCount++
                onClick()
            })
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsRowIconTile(iconRes = iconRes, iconTint = iconTint, triggerKey = tapCount)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    color = colors.textPrimary
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (!trailingBadge.isNullOrBlank()) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.azureAccent
                )
            }
            if (!trailingText.isNullOrBlank()) {
                Text(
                    text = trailingText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Suppress("UNUSED_PARAMETER")
@Composable
fun SettingsSwitchRow(
    @DrawableRes iconRes: Int,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    onRowClick: (() -> Unit)? = null,
    iconBg: Color = ShiftlyColors.current.mintBright,
    iconTint: Color = iconBg
) {
    val colors = ShiftlyColors.current
    Surface(
        shape = ShiftlyShapes.Card,
        color = colors.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(ShiftlyShapes.Card)
            .let { mod ->
                if (onRowClick != null) mod.shiftlyPressClickable(onClick = onRowClick) else mod
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsRowIconTile(iconRes = iconRes, iconTint = iconTint)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    ),
                    color = colors.textPrimary
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            ShiftlyIosSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}

@Composable
fun SettingsStaticRow(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            ),
            color = colors.textPrimary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp
            ).tabular(),
            color = colors.textSecondary
        )
    }
}

// =============================================================================
// Settings Modal Bottom Sheets
// =============================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheetContainer(
    title: String,
    onDismiss: () -> Unit,
    actionLabel: String? = "Done",
    actionEnabled: Boolean = true,
    onAction: (() -> Unit)? = onDismiss,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ShiftlySheetHeader(
                title = title,
                onCancel = onDismiss,
                actionLabel = actionLabel,
                actionEnabled = actionEnabled,
                onAction = onAction
            )
            content()
        }
    }
}

private val WORK_TYPE_OPTIONS = listOf("Full-Time", "Part-Time", "Freelance")

@Composable
fun AccountEditSheetContent(
    currentName: String,
    jobTitle: String = "",
    workplace: String = "",
    workType: String = "Full-Time",
    targetWeeklyHours: Double = 40.0,
    currencySymbol: String = "₱",
    currentHourlyRate: Double = 0.0,
    onSave: (
        name: String,
        jobTitle: String,
        workplace: String,
        workType: String,
        targetWeeklyHours: Double,
        defaultHourlyRate: Double
    ) -> Unit,
    onDismiss: () -> Unit = {},
    actionState: ShiftlySheetActionState? = null
) {
    val colors = ShiftlyColors.current

    var nameInput by remember { mutableStateOf(currentName) }
    var jobTitleInput by remember { mutableStateOf(jobTitle) }
    var workplaceInput by remember { mutableStateOf(workplace) }
    var selectedWorkType by remember { mutableStateOf(workType.ifBlank { "Full-Time" }) }
    var hoursInput by remember {
        mutableStateOf(if (targetWeeklyHours > 0.0) formatEditableNumber(targetWeeklyHours) else "40")
    }
    var hourlyRateInput by remember {
        mutableStateOf(if (currentHourlyRate > 0.0) formatEditableNumber(currentHourlyRate) else "")
    }

    val isValid = nameInput.isNotBlank()
    val parsedHours = remember(hoursInput) { hoursInput.toDoubleOrNull() ?: 40.0 }
    val parsedHourlyRate = remember(hourlyRateInput) {
        (hourlyRateInput.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
    }

    LaunchedEffect(
        isValid,
        nameInput,
        jobTitleInput,
        workplaceInput,
        selectedWorkType,
        parsedHours,
        parsedHourlyRate
    ) {
        actionState?.enabled = isValid
        actionState?.onSave = {
            if (nameInput.isNotBlank()) {
                onSave(
                    nameInput.trim(),
                    jobTitleInput.trim(),
                    workplaceInput.trim(),
                    selectedWorkType,
                    parsedHours,
                    parsedHourlyRate
                )
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ShiftlyFormTextField(
            label = "Display Name",
            value = nameInput,
            onValueChange = { nameInput = it },
            placeholder = "Your name"
        )

        ShiftlyFormTextField(
            label = "Job Title",
            value = jobTitleInput,
            onValueChange = { jobTitleInput = it },
            placeholder = "Role or Job Title"
        )

        ShiftlyFormTextField(
            label = "Workplace",
            value = workplaceInput,
            onValueChange = { workplaceInput = it },
            placeholder = "Company or Workplace"
        )

        ShiftlyFormTextField(
            label = "Default Hourly Rate",
            value = hourlyRateInput,
            onValueChange = { hourlyRateInput = filterSingleDecimalInput(it, hourlyRateInput) },
            placeholder = "0.00",
            leadingPrefix = currencySymbol,
            trailingSuffix = "/hr",
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )

        ShiftlyIosSegmentedControl(
            label = "Work Type",
            pickerTitle = "Select Work Type",
            options = WORK_TYPE_OPTIONS,
            selectedOption = selectedWorkType,
            onOptionSelected = { selectedWorkType = it }
        )

        ShiftlyFormTextField(
            label = "Target Weekly Hours",
            value = hoursInput,
            onValueChange = { hoursInput = filterSingleDecimalInput(it, hoursInput) },
            placeholder = "40",
            trailingSuffix = "hrs/wk",
            keyboardType = KeyboardType.Decimal,
            isTabular = true
        )
    }

    ShiftlySheetBottomButtons(
        onCancel = onDismiss,
        onAction = {
            if (isValid) {
                onSave(
                    nameInput.trim(),
                    jobTitleInput.trim(),
                    workplaceInput.trim(),
                    selectedWorkType,
                    parsedHours,
                    parsedHourlyRate
                )
            }
        },
        cancelLabel = "Cancel",
        actionLabel = "Save",
        actionEnabled = isValid,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun ProfileNumericInsetRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    suffix: String,
    prefix: String? = null
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            ),
            color = colors.textPrimary
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!prefix.isNullOrEmpty()) {
                Text(
                    text = prefix,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(colors.azureAccent),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.End
                ).tabular(),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterEnd) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    color = colors.textSecondary
                                ),
                                textAlign = TextAlign.End
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier.width(68.dp)
            )
            Text(
                text = suffix,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.Medium
                ),
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun ProfileInsetRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            ),
            color = colors.textPrimary
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            cursorBrush = SolidColor(colors.azureAccent),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                textAlign = TextAlign.End
            ),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                color = colors.textSecondary
                            ),
                            textAlign = TextAlign.End
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier
                .weight(1f)
                .padding(start = 16.dp)
        )
    }
}

@Composable
fun CurrencyPickerSheetContent(
    currentCurrency: String,
    onApplyCurrency: (newSymbol: String, conversionRate: Double?) -> Unit,
    onDismiss: () -> Unit = {}
) {
    val colors = ShiftlyColors.current
    var pendingTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var rateInput by remember { mutableStateOf("") }

    val target = pendingTarget
    if (target == null) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.cardElevated,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.selectableGroup()
                ) {
                    CURRENCY_OPTIONS.forEachIndexed { index, (symbol, label) ->
                        val isSelected = symbol == currentCurrency
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .shiftlyPressClickable(role = Role.Tab) {
                                    if (!isSelected) {
                                        pendingTarget = symbol to label
                                        rateInput = ""
                                    }
                                }
                                .semantics(mergeDescendants = true) {
                                    selected = isSelected
                                    contentDescription = "$label${if (isSelected) ", active" else ""}"
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$symbol  $label",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (isSelected) colors.azureAccent else colors.textPrimary
                            )
                            if (isSelected) {
                                Text(
                                    text = "Active",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = colors.azureAccent
                                )
                            }
                        }
                        if (index < CURRENCY_OPTIONS.lastIndex) {
                            ShiftlyHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                        }
                    }
                }
            }

            ShiftlySheetCloseButton(
                label = "Close",
                onClick = onDismiss
            )
        }
    } else {
        val (targetSymbol, targetLabel) = target
        val parsedRate = remember(rateInput) { rateInput.toDoubleOrNull() }
        val rateValid = parsedRate != null && parsedRate.isFinite() && parsedRate > 0.0

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.azureContainer,
                shadowElevation = 0.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Switch $currentCurrency -> $targetSymbol ($targetLabel)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontSize = 15.sp
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Change symbol only or convert saved amounts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            ShiftlySecondaryTextButton(
                text = "Switch Symbol Only (Keep Numbers)",
                onClick = { onApplyCurrency(targetSymbol, null) },
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Or Convert All Saved Amounts",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontSize = 15.sp
                ),
                color = colors.textPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
            ShiftlyFormTextField(
                label = "Exchange Rate (1 $currentCurrency = ? $targetSymbol)",
                value = rateInput,
                onValueChange = { input -> rateInput = filterSingleDecimalInput(input, rateInput) },
                placeholder = "e.g. 0.018 or 56.0",
                keyboardType = KeyboardType.Decimal,
                isTabular = true
            )
            if (parsedRate != null && parsedRate.isFinite() && parsedRate > 0.0) {
                val sample = 100.0 * parsedRate
                Text(
                    text = "Preview: ${ShiftlyFormatters.formatCurrency(currentCurrency, 100.0)} -> ${ShiftlyFormatters.formatCurrency(targetSymbol, sample)}",
                    style = MaterialTheme.typography.bodySmall.tabular(),
                    color = colors.mintTextOnSurface
                )
            }

            ShiftlySheetBottomButtons(
                onCancel = { pendingTarget = null },
                onAction = {
                    if (parsedRate != null && parsedRate.isFinite() && parsedRate > 0.0) {
                        onApplyCurrency(targetSymbol, parsedRate)
                    }
                },
                cancelLabel = "Back",
                actionLabel = "Convert",
                actionEnabled = rateValid
            )
        }
    }
}

@Composable
fun NotificationsSheetContent(
    notificationsEnabled: Boolean,
    billReminderEnabled: Boolean,
    shiftReminderEnabled: Boolean,
    savingsReminderEnabled: Boolean,
    onSave: (
        notificationsEnabled: Boolean,
        billReminderEnabled: Boolean,
        shiftReminderEnabled: Boolean,
        savingsReminderEnabled: Boolean
    ) -> Unit,
    onDismiss: () -> Unit = {},
    actionState: ShiftlySheetActionState? = null
) {
    val colors = ShiftlyColors.current
    var masterEnabled by remember { mutableStateOf(notificationsEnabled) }
    var billsEnabled by remember { mutableStateOf(billReminderEnabled) }
    var shiftsEnabled by remember { mutableStateOf(shiftReminderEnabled) }
    var savingsEnabled by remember { mutableStateOf(savingsReminderEnabled) }

    LaunchedEffect(masterEnabled, billsEnabled, shiftsEnabled, savingsEnabled) {
        actionState?.enabled = true
        actionState?.onSave = {
            onSave(masterEnabled, billsEnabled, shiftsEnabled, savingsEnabled)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.cardElevated,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Enable Notifications",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                ShiftlyIosSwitch(
                    checked = masterEnabled,
                    onCheckedChange = { masterEnabled = it }
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.cardElevated,
            shadowElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                NotificationToggleRow(
                    title = "Shift Reminders",
                    checked = shiftsEnabled,
                    enabled = masterEnabled,
                    onCheckedChange = { shiftsEnabled = it }
                )
            }
        }
    }

    ShiftlySheetBottomButtons(
        onCancel = onDismiss,
        onAction = { onSave(masterEnabled, billsEnabled, shiftsEnabled, savingsEnabled) },
        cancelLabel = "Cancel",
        actionLabel = "Save",
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun NotificationToggleRow(
    title: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            ),
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        ShiftlyIosSwitch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun BudgetsEditorSheetContent(
    currencySymbol: String,
    currentMonthlyBudget: Double,
    currentCategoryBudgets: List<CategoryBudgetSetting>,
    managedCategories: List<ManagedCategorySetting> = emptyList(),
    onDismiss: () -> Unit = {},
    onSave: (monthlyBudget: Double, categoryBudgets: List<CategoryBudgetSetting>, managedCategories: List<ManagedCategorySetting>) -> Unit,
    actionState: ShiftlySheetActionState? = null
) {
    val colors = ShiftlyColors.current
    var monthlyInput by remember {
        mutableStateOf(if (currentMonthlyBudget > 0.0) formatEditableNumber(currentMonthlyBudget) else "")
    }
    var isMonthlyExpanded by remember { mutableStateOf(false) }
    var isCategoryLimitsExpanded by remember { mutableStateOf(false) }
    var isManageCategoriesExpanded by remember { mutableStateOf(false) }

    val monthlyChevronRotation = if (isMonthlyExpanded) 90f else 0f
    val categoryChevronRotation = if (isCategoryLimitsExpanded) 90f else 0f
    val manageChevronRotation = if (isManageCategoriesExpanded) 90f else 0f

    val editedBudgets = remember(currentCategoryBudgets) {
        mutableStateListOf<Pair<String, String>>().apply {
            val seen = mutableSetOf<String>()
            currentCategoryBudgets.forEach { item ->
                val key = item.category.trim().lowercase()
                if (key.isNotEmpty() && seen.add(key)) {
                    add(item.category.trim() to formatEditableNumber(item.monthlyLimit))
                }
            }
            managedCategories
                .filter {
                    it.isVisible &&
                        it.name.isNotBlank() &&
                        !it.name.equals("Split Bill", ignoreCase = true) &&
                        !it.name.equals("All", ignoreCase = true)
                }
                .forEach { cat ->
                    val key = cat.name.trim().lowercase()
                    if (seen.add(key)) {
                        add(cat.name.trim() to "")
                    }
                }
        }
    }

    val managedCategoriesList = remember(managedCategories) {
        mutableStateListOf<ManagedCategorySetting>().apply {
            val initialList = managedCategories.ifEmpty {
                ExpenseViewModel.EXPENSE_CATEGORIES.map { ManagedCategorySetting(it, true) }
            }
            addAll(initialList)
        }
    }
    var newCategoryName by remember { mutableStateOf("") }
    var pendingDeleteCategory by remember { mutableStateOf<ManagedCategorySetting?>(null) }

    LaunchedEffect(managedCategories) {
        val visibleNames = managedCategories
            .filter {
                it.isVisible &&
                    it.name.isNotBlank() &&
                    !it.name.equals("Split Bill", ignoreCase = true) &&
                    !it.name.equals("All", ignoreCase = true)
            }
            .map { it.name.trim() }
        val visibleKeys = visibleNames.map { it.lowercase() }.toSet()
        val existingByKey = editedBudgets.associate { it.first.lowercase() to it.second }
        val budgetKeys = currentCategoryBudgets.map { it.category.trim().lowercase() }.toSet()
        val rebuilt = mutableListOf<Pair<String, String>>()
        val seen = mutableSetOf<String>()
        editedBudgets.forEach { (name, value) ->
            val key = name.lowercase()
            if ((key in visibleKeys || (key in budgetKeys && value.isNotBlank())) && seen.add(key)) {
                rebuilt.add(name to value)
            }
        }
        visibleNames.forEach { name ->
            val key = name.lowercase()
            if (seen.add(key)) {
                rebuilt.add(name to (existingByKey[key] ?: ""))
            }
        }
        if (rebuilt != editedBudgets.toList()) {
            editedBudgets.clear()
            editedBudgets.addAll(rebuilt)
        }
    }

    val performSave = {
        val parsedMonthly = monthlyInput.toDoubleOrNull()
        val monthly = when {
            monthlyInput.isBlank() -> 0.0
            parsedMonthly != null && parsedMonthly.isFinite() && parsedMonthly >= 0.0 -> parsedMonthly
            else -> currentMonthlyBudget
        }
        val list = editedBudgets.mapNotNull { (cat, raw) ->
            val limit = raw.toDoubleOrNull()
            if (limit != null && limit.isFinite() && limit > 0.0) CategoryBudgetSetting(cat, limit) else null
        }
        val cleanManaged = managedCategoriesList.filter { it.name.isNotBlank() }
        onSave(monthly, list, cleanManaged)
    }

    LaunchedEffect(monthlyInput, editedBudgets.toList(), managedCategoriesList.toList()) {
        actionState?.enabled = true
        actionState?.onSave = performSave
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Collapsible Card 1: Monthly Budget
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.cardElevated,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .shiftlyPressClickable { isMonthlyExpanded = !isMonthlyExpanded }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Monthly Budget",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = colors.textPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val parsedMonthly = monthlyInput.toDoubleOrNull()
                        val displaySummary = if (parsedMonthly != null && parsedMonthly > 0.0) {
                            ShiftlyFormatters.formatCurrency(currencySymbol, parsedMonthly)
                        } else {
                            "Optional"
                        }
                        Text(
                            text = displaySummary,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium
                            ).tabular(),
                            color = if (parsedMonthly != null && parsedMonthly > 0.0) colors.azureAccent else colors.textSecondary
                        )
                        ShiftlyAnimatedIcon(
                            iconRes = R.drawable.ic_lucide_chevron_right,
                            contentDescription = if (isMonthlyExpanded) "Collapse monthly budget" else "Expand monthly budget",
                            tint = colors.textSecondary,
                            triggerKey = isMonthlyExpanded,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer { rotationZ = monthlyChevronRotation }
                        )
                    }
                }

                if (isMonthlyExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 4.dp, bottom = 14.dp)
                    ) {
                        CompactBudgetAmountField(
                            currencySymbol = currencySymbol,
                            value = monthlyInput,
                            onValueChange = { monthlyInput = filterSingleDecimalInput(it, monthlyInput) },
                            placeholder = "Set overall monthly limit",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Collapsible Card 2: Per-Category Limits
        if (editedBudgets.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.cardElevated,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .shiftlyPressClickable { isCategoryLimitsExpanded = !isCategoryLimitsExpanded }
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Per-Category Limits",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val activeCapsCount = editedBudgets.count { it.second.isNotBlank() }
                            Text(
                                text = if (activeCapsCount > 0) "$activeCapsCount set" else "Optional",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Medium
                                ).tabular(),
                                color = if (activeCapsCount > 0) colors.azureAccent else colors.textSecondary
                            )
                            ShiftlyAnimatedIcon(
                                iconRes = R.drawable.ic_lucide_chevron_right,
                                contentDescription = if (isCategoryLimitsExpanded) "Collapse category limits" else "Expand category limits",
                                tint = colors.textSecondary,
                                triggerKey = isCategoryLimitsExpanded,
                                modifier = Modifier
                                    .size(20.dp)
                                    .graphicsLayer { rotationZ = categoryChevronRotation }
                            )
                        }
                    }

                    if (isCategoryLimitsExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            editedBudgets.forEachIndexed { idx, (cat, limitStr) ->
                                if (idx > 0) {
                                    ShiftlyHairlineDivider(startInset = 50.dp, endInset = 12.dp)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ShiftlyIosIconTile(
                                        iconRes = categoryIcon(cat),
                                        backgroundColor = colors.coralBright,
                                        size = 28.dp,
                                        cornerRadius = 8.dp,
                                        iconSize = 20.dp
                                    )
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = UrbanistFontFamily,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = colors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    CompactBudgetAmountField(
                                        currencySymbol = currencySymbol,
                                        value = limitStr,
                                        onValueChange = { updated ->
                                            editedBudgets[idx] = cat to filterSingleDecimalInput(updated, limitStr)
                                        },
                                        placeholder = "No cap",
                                        modifier = Modifier.width(114.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Collapsible Card 3: Manage Categories
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.cardElevated,
            shadowElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .shiftlyPressClickable { isManageCategoriesExpanded = !isManageCategoriesExpanded }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Manage Categories",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = colors.textPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val activeCatCount = managedCategoriesList.count { it.isVisible }
                        Text(
                            text = "$activeCatCount active",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium
                            ).tabular(),
                            color = colors.azureAccent
                        )
                        ShiftlyAnimatedIcon(
                            iconRes = R.drawable.ic_lucide_chevron_right,
                            contentDescription = if (isManageCategoriesExpanded) "Collapse manage categories" else "Expand manage categories",
                            tint = colors.textSecondary,
                            triggerKey = isManageCategoriesExpanded,
                            modifier = Modifier
                                .size(20.dp)
                                .graphicsLayer { rotationZ = manageChevronRotation }
                        )
                    }
                }

                if (isManageCategoriesExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        // Compact Add Category Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.surface)
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (newCategoryName.isEmpty()) {
                                    Text(
                                        text = "Add Category",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = UrbanistFontFamily),
                                        color = colors.textSecondary
                                    )
                                }
                                BasicTextField(
                                    value = newCategoryName,
                                    onValueChange = { newCategoryName = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    ),
                                    cursorBrush = SolidColor(colors.azureAccent),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = colors.azurePrimary,
                                shadowElevation = 0.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .shiftlyPressClickable {
                                        val clean = newCategoryName.trim()
                                        if (clean.isNotEmpty() && managedCategoriesList.none { it.name.equals(clean, true) }) {
                                            managedCategoriesList.add(ManagedCategorySetting(clean, true))
                                            if (
                                                !clean.equals("Split Bill", ignoreCase = true) &&
                                                !clean.equals("All", ignoreCase = true) &&
                                                editedBudgets.none { it.first.equals(clean, ignoreCase = true) }
                                            ) {
                                                editedBudgets.add(clean to "")
                                            }
                                            newCategoryName = ""
                                        }
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    ShiftlyAnimatedIcon(
                                        iconRes = R.drawable.ic_lucide_plus,
                                        contentDescription = "Add category",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (managedCategoriesList.isNotEmpty()) {
                            ShiftlyHairlineDivider(startInset = 12.dp, endInset = 12.dp)
                        }

                        managedCategoriesList.forEachIndexed { idx, item ->
                            if (idx > 0) {
                                ShiftlyHairlineDivider(startInset = 50.dp, endInset = 12.dp)
                            }
                            val isCustomCategory = ExpenseViewModel.EXPENSE_CATEGORIES.none {
                                it.equals(item.name.trim(), ignoreCase = true)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ShiftlyIosIconTile(
                                    iconRes = categoryIcon(item.name),
                                    backgroundColor = colors.coralBright,
                                    size = 28.dp,
                                    cornerRadius = 8.dp,
                                    iconSize = 20.dp
                                )
                                BasicTextField(
                                    value = item.name,
                                    onValueChange = { updated -> managedCategoriesList[idx] = item.copy(name = updated) },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.textPrimary
                                    ),
                                    cursorBrush = SolidColor(colors.azureAccent),
                                    modifier = Modifier.weight(1f)
                                )
                                if (isCustomCategory) {
                                    IconButton(
                                        onClick = { pendingDeleteCategory = item },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        ShiftlyAnimatedIcon(
                                            iconRes = R.drawable.ic_lucide_trash_2,
                                            contentDescription = "Delete ${item.name}",
                                            tint = colors.coralInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                ShiftlyIosSwitch(
                                    checked = item.isVisible,
                                    onCheckedChange = { vis -> managedCategoriesList[idx] = item.copy(isVisible = vis) }
                                )
                            }
                        }
                    }
                }
            }
        }

        ShiftlySheetBottomButtons(
            onCancel = onDismiss,
            onAction = performSave,
            cancelLabel = "Cancel",
            actionLabel = "Save",
            modifier = Modifier.padding(top = 4.dp)
        )
    }

    pendingDeleteCategory?.let { categoryToDelete ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Category?",
            message = "Delete \"${categoryToDelete.name}\" and its budget?",
            onDismiss = { pendingDeleteCategory = null },
            onConfirm = {
                managedCategoriesList.removeAll { it.name.equals(categoryToDelete.name, ignoreCase = true) }
                editedBudgets.removeAll { it.first.equals(categoryToDelete.name.trim(), ignoreCase = true) }
                pendingDeleteCategory = null
            }
        )
    }
}

@Composable
private fun CompactBudgetAmountField(
    currencySymbol: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = ShiftlyColors.current
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surface)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = currencySymbol,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = colors.textSecondary
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = colors.textSecondary,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(colors.azureAccent),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    textAlign = TextAlign.End
                ).tabular(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ManageCategoriesSheetContent(
    currentCategories: List<ManagedCategorySetting>,
    onSave: (List<ManagedCategorySetting>) -> Unit,
    onDismiss: () -> Unit = {},
    actionState: ShiftlySheetActionState? = null
) {
    val colors = ShiftlyColors.current
    val list = remember { mutableStateListOf<ManagedCategorySetting>().apply { addAll(currentCategories) } }
    var newCategoryName by remember { mutableStateOf("") }
    var pendingDeleteCategory by remember { mutableStateOf<ManagedCategorySetting?>(null) }

    LaunchedEffect(list.toList()) {
        actionState?.enabled = true
        actionState?.onSave = { onSave(list.filter { it.name.isNotBlank() }) }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        ShiftlyFormTextField(
            label = "Add Category",
            value = newCategoryName,
            onValueChange = { newCategoryName = it },
            placeholder = "Category name",
            modifier = Modifier.weight(1f)
        )
        Button(
            onClick = {
                val clean = newCategoryName.trim()
                if (clean.isNotEmpty() && list.none { it.name.equals(clean, true) }) {
                    list.add(ManagedCategorySetting(clean, true))
                    newCategoryName = ""
                }
            },
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = colors.azurePrimary, contentColor = PureWhite),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
            modifier = Modifier.height(56.dp)
        ) {
            ShiftlyAnimatedIcon(
                iconRes = R.drawable.ic_lucide_plus,
                contentDescription = "Add",
                modifier = Modifier.size(20.dp)
            )
        }
    }

    list.forEachIndexed { idx, item ->
        val isCustomCategory = ExpenseViewModel.EXPENSE_CATEGORIES.none {
            it.equals(item.name.trim(), ignoreCase = true)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(colors.cardElevated)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surface)
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = item.name,
                    onValueChange = { updated -> list[idx] = item.copy(name = updated) },
                    singleLine = true,
                    cursorBrush = SolidColor(colors.azureAccent),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (isCustomCategory) {
                IconButton(
                    onClick = { pendingDeleteCategory = item },
                    modifier = Modifier.size(48.dp)
                ) {
                    ShiftlyAnimatedIcon(
                        iconRes = R.drawable.ic_lucide_trash_2,
                        contentDescription = "Delete ${item.name}",
                        tint = colors.coralInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            ShiftlyIosSwitch(
                checked = item.isVisible,
                onCheckedChange = { vis -> list[idx] = item.copy(isVisible = vis) }
            )
        }
    }

    ShiftlySheetBottomButtons(
        onCancel = onDismiss,
        onAction = { onSave(list.filter { it.name.isNotBlank() }) },
        cancelLabel = "Cancel",
        actionLabel = "Save"
    )

    pendingDeleteCategory?.let { categoryToDelete ->
        ShiftlyDeleteConfirmDialog(
            title = "Delete Category?",
            message = "Delete \"${categoryToDelete.name}\"?",
            onDismiss = { pendingDeleteCategory = null },
            onConfirm = {
                list.removeAll { it.name.equals(categoryToDelete.name, ignoreCase = true) }
                pendingDeleteCategory = null
            }
        )
    }
}

@Composable
fun BackupAndExportSheetContent(
    onExportJson: () -> Unit,
    onRestoreBackup: () -> Unit,
    onExportShiftsCsv: () -> Unit,
    onExportExpensesCsv: () -> Unit,
    onDismiss: () -> Unit = {}
) {
    val colors = ShiftlyColors.current

    ShiftlyGroupLabel(text = "Backup")

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ExportOptionInsetRow(
            iconRes = R.drawable.ic_lucide_cloud_upload,
            label = "Export JSON",
            iconTint = colors.azureAccent,
            onClick = onExportJson
        )
        ExportOptionInsetRow(
            iconRes = R.drawable.ic_lucide_rotate_ccw,
            label = "Restore Backup",
            iconTint = colors.azureAccent,
            onClick = onRestoreBackup
        )
    }

    ShiftlyGroupLabel(text = "Spreadsheets")

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ExportOptionInsetRow(
            iconRes = R.drawable.ic_lucide_file_spreadsheet,
            label = "Shifts CSV",
            iconTint = colors.mintInk,
            onClick = onExportShiftsCsv
        )
        ExportOptionInsetRow(
            iconRes = R.drawable.ic_lucide_file_spreadsheet,
            label = "Expenses CSV",
            iconTint = colors.coralInk,
            onClick = onExportExpensesCsv
        )
    }

    ShiftlySheetCloseButton(
        label = "Close",
        onClick = onDismiss,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun ExportOptionInsetRow(
    @DrawableRes iconRes: Int,
    label: String,
    iconTint: Color = ShiftlyColors.current.azureAccent,
    onClick: () -> Unit
) {
    val colors = ShiftlyColors.current
    var tapCount by remember { mutableIntStateOf(0) }
    Surface(
        shape = ShiftlyShapes.Card,
        color = colors.cardElevated,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(ShiftlyShapes.Card)
            .shiftlyPressClickable(onClick = {
                tapCount++
                onClick()
            })
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShiftlyAnimatedIcon(
                iconRes = iconRes,
                contentDescription = null,
                tint = iconTint,
                triggerKey = tapCount,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = UrbanistFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

enum class LegalTopic(val sheetTitle: String) {
    TERMS("Terms and Conditions"),
    PRIVACY("Privacy Policy"),
    DISCLAIMER("Disclaimer"),
    TERMS_AND_PRIVACY("Terms & Privacy Policy")
}

private data class LegalClause(
    val heading: String,
    val body: String
)

private data class LegalSection(
    val sectionLabel: String? = null,
    val clauses: List<LegalClause>
)

private fun termsClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Personal Use (\"As Is\")",
        body = "Shiftly is provided as a personal finance and work shift tracker on an \"as is\" basis without warranties of any kind. You may use it to log shifts, expenses, split bills, utang records, and installment loans for personal organization."
    ),
    LegalClause(
        heading = "Accuracy and Verification",
        body = "You are responsible for reviewing and verifying your logged work hours, hourly rates, expense amounts, shared balances, and loan schedules before using them for payroll checks, reimbursements, or financial decisions."
    ),
    LegalClause(
        heading = "Local Data and Backups",
        body = "Because Shiftly stores all records strictly on your device with no cloud sync, you are responsible for exporting JSON backups or CSV files before uninstalling the app, clearing app storage, or switching devices."
    ),
    LegalClause(
        heading = "App Updates",
        body = "Optional updates downloaded inside Settings come from official signed Shiftly releases on GitHub and may improve, adjust, or retire features over time."
    )
)

private fun privacyClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Offline and Local-First Storage",
        body = "Shiftly works completely offline with no accounts, sign-in, or cloud tracking. All shifts, expenses, split bills, utang entries, and installment loans are stored privately on your device and are never sent to external servers."
    ),
    LegalClause(
        heading = "Receipts and Media",
        body = "Receipt photos captured with your camera or chosen from your gallery are copied into Shiftly's private app storage on your device. They stay on your phone unless you choose to export or share them."
    ),
    LegalClause(
        heading = "Notifications",
        body = "When you turn on Notifications in Settings, shift and bill reminders are scheduled and displayed locally on your device without using remote push notification servers."
    ),
    LegalClause(
        heading = "Network Access",
        body = "Shiftly only uses the internet when checking for or downloading official app updates from GitHub Releases, or when you tap Send in Feedback to open your own email app. No analytics or advertising trackers are included."
    )
)

private fun disclaimerClauses(): List<LegalClause> = listOf(
    LegalClause(
        heading = "Personal Reference Only",
        body = "All shift pay totals, regular hours, night differential, overtime, holiday multipliers, cash flow summaries, and installment loan computations in Shiftly are estimates provided strictly for personal tracking and budgeting."
    ),
    LegalClause(
        heading = "Not Official Payroll or Financial Advice",
        body = "Shiftly does not issue official employer payslips, bank or lender loan statements, accounting reports, or tax advice. Always rely on your employer's official payroll documents, lender contracts, and government contribution tables for formal records."
    ),
    LegalClause(
        heading = "User-Entered Figures",
        body = "Displayed totals depend directly on the hourly rates, shift schedules, day types, expenses, interest rates, and payment dates you enter. Double-check entries whenever exact figures are required."
    )
)

private fun legalSectionsFor(topic: LegalTopic): List<LegalSection> = when (topic) {
    LegalTopic.TERMS -> listOf(LegalSection(clauses = termsClauses()))
    LegalTopic.PRIVACY -> listOf(LegalSection(clauses = privacyClauses()))
    LegalTopic.DISCLAIMER -> listOf(LegalSection(clauses = disclaimerClauses()))
    LegalTopic.TERMS_AND_PRIVACY -> listOf(
        LegalSection(sectionLabel = "TERMS & CONDITIONS", clauses = termsClauses()),
        LegalSection(sectionLabel = "PRIVACY POLICY", clauses = privacyClauses())
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalInfoBottomSheet(
    topic: LegalTopic,
    onDismiss: () -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sections = remember(topic) { legalSectionsFor(topic) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ShiftlySheetHeader(title = topic.sheetTitle)

            sections.forEach { section ->
                if (!section.sectionLabel.isNullOrBlank()) {
                    Text(
                        text = section.sectionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = colors.textSecondary,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.cardElevated,
                    shadowElevation = 0.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        section.clauses.forEachIndexed { index, clause ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = clause.heading,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    ),
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = clause.body,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = UrbanistFontFamily,
                                        lineHeight = 19.sp
                                    ),
                                    color = colors.textSecondary
                                )
                            }
                            if (index < section.clauses.lastIndex) {
                                ShiftlyHairlineDivider(startInset = 16.dp, endInset = 16.dp)
                            }
                        }
                    }
                }
            }

            ShiftlySheetCloseButton(
                label = "Close",
                onClick = onDismiss,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private val FEEDBACK_TYPE_OPTIONS = listOf("Suggestion", "Bug Report")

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
        containerColor = colors.surface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ShiftlySheetHeader(title = "Send Feedback")

            Text(
                text = "Share a feature idea or report a bug directly to the developer. Submitting opens your email app with your message pre-filled so you can review it before sending.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = UrbanistFontFamily,
                    lineHeight = 19.sp
                ),
                color = colors.textSecondary
            )

            ShiftlyIosSegmentedControl(
                label = "Feedback Type",
                pickerTitle = "Select Feedback Type",
                options = FEEDBACK_TYPE_OPTIONS,
                selectedOption = selectedType,
                onOptionSelected = { selectedType = it }
            )

            FeedbackInsetTextField(
                label = "Subject",
                value = subjectInput,
                onValueChange = { subjectInput = it },
                placeholder = "Short summary (e.g., Feature idea or UI bug)",
                singleLine = true,
                capitalization = KeyboardCapitalization.Sentences
            )

            FeedbackInsetTextField(
                label = "Name (Optional)",
                value = nameInput,
                onValueChange = { nameInput = it },
                placeholder = "Your name (optional)",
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

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.cardElevated,
                shadowElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .shiftlyPressClickable { includeDeviceInfo = !includeDeviceInfo }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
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
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Adds Shiftly version, Android OS, and device model to help troubleshoot issues.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = UrbanistFontFamily,
                                lineHeight = 17.sp
                            ),
                            color = colors.textSecondary
                        )
                    }
                    ShiftlyIosSwitch(
                        checked = includeDeviceInfo,
                        onCheckedChange = { includeDeviceInfo = it }
                    )
                }
            }

            ShiftlySheetBottomButtons(
                onCancel = onDismiss,
                onAction = {
                    if (canSend) {
                        onSendFeedback(
                            selectedType,
                            subjectInput.trim(),
                            nameInput.trim(),
                            detailsInput.trim(),
                            includeDeviceInfo
                        )
                    }
                },
                cancelLabel = "Cancel",
                actionLabel = "Send",
                actionEnabled = canSend,
                modifier = Modifier.padding(top = 4.dp)
            )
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
    minHeight: Dp = 56.dp,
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
                fontFamily = UrbanistFontFamily
            ),
            color = colors.textSecondary
        )
        Surface(
            shape = if (singleLine) CircleShape else RoundedCornerShape(24.dp),
            color = colors.cardElevated,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = UrbanistFontFamily,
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
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                        lineHeight = 20.sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { mod ->
                            if (!singleLine) mod.heightIn(min = (minHeight - 32.dp).coerceAtLeast(64.dp)) else mod
                        }
                )
            }
        }
    }
}

// =============================================================================
// In-App Update & Release Log Sheets
// =============================================================================

private fun formatMegabytes(bytes: Long): String {
    val mb = bytes.coerceAtLeast(0L) / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB", mb)
}

private fun formatSpeedMbPerSec(bytesPerSec: Long): String {
    val mbPerSec = bytesPerSec.coerceAtLeast(0L) / (1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f MB/s", mbPerSec)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUpdateBottomSheet(
    state: UpdateState,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: (File) -> Unit,
    onRetry: () -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (state) {
                        is UpdateState.Available -> "Update Available"
                        is UpdateState.Downloading -> "Downloading Update"
                        is UpdateState.ReadyToInstall -> "Update Ready"
                        else -> "Check for Updates"
                    },
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .shiftlyPressClickable(role = Role.Button, onClick = onDismiss)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Close",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.azureAccent
                    )
                }
            }

            when (state) {
                UpdateState.Idle, UpdateState.Checking -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colors.azurePrimary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "Checking for updates...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = colors.textSecondary
                        )
                    }
                }

                is UpdateState.UpToDate -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            iconRes = R.drawable.ic_lucide_circle_check,
                            contentDescription = null,
                            tint = colors.mintBright,
                            animateOnMount = false,
                            repeatIntervalMillis = 0L,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "You are up to date",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colors.textPrimary
                        )
                        Text(
                            text = "Version ${state.currentVersion}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textSecondary
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.cardElevated,
                            contentColor = colors.textPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Done",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                is UpdateState.Available -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Version ${state.latestVersion}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary
                        )
                        if (state.sizeBytes > 0L) {
                            Text(
                                text = formatMegabytes(state.sizeBytes),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.cardElevated,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "What changed",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colors.textPrimary
                            )
                            state.changelogBullets.forEach { bullet ->
                                ReleaseBulletLine(text = bullet)
                            }
                        }
                    }

                    Button(
                        onClick = onDownload,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = PureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Download",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                is UpdateState.Downloading -> {
                    val fraction = (state.percent / 100f).coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Downloading Version ${state.latestVersion}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "${state.percent}%",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.azureAccent
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(colors.cardElevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = fraction)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.azurePrimary)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (state.totalBytes > 0L) {
                                    "${formatMegabytes(state.downloadedBytes)} / ${formatMegabytes(state.totalBytes)}"
                                } else {
                                    formatMegabytes(state.downloadedBytes)
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textSecondary
                            )
                            Text(
                                text = formatSpeedMbPerSec(state.speedBytesPerSec),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onCancelDownload,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.cardElevated,
                            contentColor = colors.textPrimary
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Cancel Download",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                is UpdateState.ReadyToInstall -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ShiftlyAnimatedIcon(
                            iconRes = R.drawable.ic_lucide_circle_check,
                            contentDescription = null,
                            tint = colors.mintBright,
                            animateOnMount = false,
                            repeatIntervalMillis = 0L,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Version ${state.latestVersion} is ready",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.textPrimary
                        )
                    }

                    Button(
                        onClick = { onInstall(state.apkFile) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = PureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Install Update",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                is UpdateState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.cardElevated,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Update failed",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = colors.textPrimary
                            )
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = UrbanistFontFamily
                                ),
                                color = colors.textSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = PureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Try Again",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewLogBottomSheet(
    state: ViewLogState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit
) {
    val colors = ShiftlyColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        scrimColor = shiftlySheetScrimColor(),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Changelog",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .widthIn(min = 48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .shiftlyPressClickable(role = Role.Button, onClick = onDismiss)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Close",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = colors.azureAccent
                    )
                }
            }

            when (state) {
                ViewLogState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colors.azurePrimary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "Loading release log...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.Medium
                            ),
                            color = colors.textSecondary
                        )
                    }
                }

                is ViewLogState.Loaded -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        state.entries.forEach { entry ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.cardElevated,
                                shadowElevation = 0.dp,
                                tonalElevation = 0.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Version ${entry.versionName}",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = UrbanistFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = colors.textPrimary
                                        )
                                        if (entry.publishedDate.isNotBlank()) {
                                            Text(
                                                text = entry.publishedDate,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontFamily = UrbanistFontFamily,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = colors.textSecondary
                                            )
                                        }
                                    }

                                    entry.changes.forEach { change ->
                                        ReleaseBulletLine(text = change)
                                    }
                                }
                            }
                        }
                    }
                }

                is ViewLogState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.cardElevated,
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = UrbanistFontFamily
                            ),
                            color = colors.textSecondary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.azurePrimary,
                            contentColor = PureWhite
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                    ) {
                        Text(
                            text = "Try Again",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = UrbanistFontFamily,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ReleaseBulletLine(text: String) {
    val colors = ShiftlyColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = UrbanistFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = colors.azureAccent
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = UrbanistFontFamily,
                lineHeight = 20.sp
            ),
            color = colors.textPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}
