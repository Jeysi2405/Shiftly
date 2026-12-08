package com.example.shiftly.ui.screens

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.semantics.Role
import com.example.shiftly.ui.components.shiftlyPressClickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.shiftly.R
import com.example.shiftly.data.local.CutoffScheduleConfig
import com.example.shiftly.data.local.ExpenseEntity
import com.example.shiftly.data.local.ShiftEntity
import com.example.shiftly.data.local.ShiftlySettingsSnapshot
import com.example.shiftly.data.local.SplitBillWithParticipants
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.ui.components.ShiftlyScreenTutorialSheet
import com.example.shiftly.ui.components.ShiftlyToolSheetContainer
import com.example.shiftly.ui.navigation.FloatingPillBottomBar
import com.example.shiftly.ui.navigation.Screen
import com.example.shiftly.ui.screens.loans.InstallmentLoansBottomSheet
import com.example.shiftly.ui.theme.ShiftlyTheme
import com.example.shiftly.ui.theme.UrbanistFontFamily
import com.example.shiftly.utils.ShiftlyFormatters
import java.time.LocalDate

private enum class ActiveToolTutorial {
    UTANG,
    INSTALLMENT_LOANS
}

@Composable
fun ToolsScreen(
    repository: ShiftlyRepository,
    onOpenDuties: () -> Unit,
    onOpenExpense: () -> Unit,
    onOpenSplitBill: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val viewModel: ToolsViewModel = viewModel(factory = ToolsViewModel.Factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    var showUtangSheet by remember { mutableStateOf(false) }
    var showUtangHistorySheet by remember { mutableStateOf(false) }
    var showInstallmentLoansSheet by remember { mutableStateOf(false) }
    var activeTutorial by remember { mutableStateOf<ActiveToolTutorial?>(null) }

    val onOpenUtangTracker = remember { { showUtangSheet = true } }
    val onOpenInstallmentLoans = remember { { showInstallmentLoansSheet = true } }

    ToolsScreenContent(
        state = state,
        onOpenDuties = onOpenDuties,
        onOpenExpense = onOpenExpense,
        onOpenSplitBill = onOpenSplitBill,
        onOpenUtangTracker = onOpenUtangTracker,
        onOpenInstallmentLoans = onOpenInstallmentLoans
    )

    if (showUtangSheet) {
        ShiftlyToolSheetContainer(
            title = "Utang",
            onDismiss = { showUtangSheet = false },
            trailingContent = {
                Row(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                        .oledFlatSurface(
                            shape = CircleShape,
                            backgroundColor = OledFlatSurfaceElevated,
                            borderColor = OledHairlineBorder
                        )
                        .shiftlyPressClickable(role = Role.Button) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showUtangHistorySheet = true
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = TrensitToolsPureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "History",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = UrbanistFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = TrensitToolsPureWhite,
                        maxLines = 1
                    )
                }
            }
        ) {
            UtangSheetContent(
                currencySymbol = state.currencySymbol,
                entries = state.iouEntries,
                onSaveEntries = { updated ->
                    viewModel.updateIouEntries(updated)
                    onShowMessage("Utang saved")
                },
                onDismiss = { showUtangSheet = false }
            )
        }
    }

    if (showUtangHistorySheet) {
        UtangHistoryBottomSheet(
            currencySymbol = state.currencySymbol,
            entries = state.iouEntries,
            onSaveEntries = { updated ->
                viewModel.updateIouEntries(updated)
            },
            onDismiss = { showUtangHistorySheet = false }
        )
    }

    if (showInstallmentLoansSheet) {
        InstallmentLoansBottomSheet(
            currencySymbol = state.currencySymbol,
            loans = state.installmentLoans,
            onAddOrUpdateLoan = { loan ->
                viewModel.addOrUpdateInstallmentLoan(loan)
                onShowMessage("Loan contract saved")
            },
            onMarkMonthPaid = { loan, amountPaid, datePaidMillis ->
                viewModel.markLoanMonthAsPaid(
                    loanId = loan.id,
                    amountPaid = amountPaid,
                    datePaidMillis = datePaidMillis
                )
                onShowMessage("Loan payment saved")
            },
            onUpdateLoanPayment = { payment, newAmount, newTime ->
                viewModel.updateLoanPayment(payment, newAmount, newTime)
                onShowMessage("Payment updated")
            },
            onDeleteLoanPayment = { loan, payment ->
                viewModel.deleteLoanPayment(loan, payment)
                onShowMessage("Payment record deleted")
            },
            onDeleteLoan = { loan ->
                viewModel.deleteInstallmentLoan(loan)
                onShowMessage("Loan contract deleted")
            },
            onHelpClick = { activeTutorial = ActiveToolTutorial.INSTALLMENT_LOANS },
            onDismiss = { showInstallmentLoansSheet = false }
        )
    }

    when (activeTutorial) {
        ActiveToolTutorial.UTANG -> {
            ShiftlyScreenTutorialSheet(
                title = "Utang Guide",
                subtitle = null,
                steps = listOf(
                    "Choose Pautang or Humiram" to "Toggle Pautang when you lent money or Humiram when you borrowed.",
                    "View History" to "Tap the History icon in the upper right to check, settle, or delete past records.",
                    "Stored offline" to "All Utang records stay privately on your device."
                ),
                onDismiss = { activeTutorial = null }
            )
        }

        ActiveToolTutorial.INSTALLMENT_LOANS -> {
            ShiftlyScreenTutorialSheet(
                title = "Installment Loans Guide",
                subtitle = null,
                steps = listOf(
                    "Add contract & rate" to "Enter product name, cash price, downpayment, Monthly % or Total % interest, terms, and due date.",
                    "Check Active Loans" to "Tap Active Loans in the upper right to select a loan and view its breakdown.",
                    "Pay Loan" to "Tap Pay Loan on a specific loan to log your payment amount, date, and time."
                ),
                onDismiss = { activeTutorial = null }
            )
        }

        null -> Unit
    }
}

@Composable
fun ToolsScreenContent(
    state: ToolsUiState,
    onOpenDuties: () -> Unit,
    onOpenExpense: () -> Unit,
    onOpenSplitBill: () -> Unit,
    onOpenUtangTracker: () -> Unit = {},
    onOpenInstallmentLoans: () -> Unit = {},
    listState: LazyListState = rememberLazyListState()
) {
    val currencySymbol = state.currencySymbol
    var activeSpotlight by remember { mutableStateOf<ToolSpotlightRequest?>(null) }
    val spotlightProgress = remember { Animatable(0f) }
    var containerOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    fun launchWithSpotlight(
        @Suppress("UNUSED_PARAMETER") rowKey: String,
        @Suppress("UNUSED_PARAMETER") @DrawableRes iconRes: Int,
        @Suppress("UNUSED_PARAMETER") bounds: Rect,
        @Suppress("UNUSED_PARAMETER") isBottomSheet: Boolean,
        action: () -> Unit
    ) {
        action()
    }

    val p = spotlightProgress.value.coerceIn(0f, 1f)
    val navBarBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TrensitToolsPitchBlack)
            .onGloballyPositioned { coords ->
                containerOriginInRoot = coords.positionInRoot()
                containerSize = coords.size
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(TrensitToolsPitchBlack)
                .graphicsLayer {
                    if (p > 0f) {
                        val s = lerp(1f, 0.97f, p)
                        scaleX = s
                        scaleY = s
                    }
                }
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && p > 0.01f) {
                        Modifier.blur(
                            radius = (14f * p).dp,
                            edgeTreatment = BlurredEdgeTreatment.Rectangle
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TrensitToolsPitchBlack)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Tools",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = UrbanistFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 36.sp
                    ),
                    color = TrensitToolsPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics { heading() }
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 6.dp,
                    end = 16.dp,
                    bottom = navBarBottomPadding + 124.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "tools_trackers_group", contentType = "tool_group") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillParentMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ToolActionCard(
                                title = "Expenses",
                                iconRes = R.drawable.ic_lucide_receipt_text,
                                isSpotlightHidden = activeSpotlight?.rowKey == "expenses",
                                onClickWithBounds = { bounds ->
                                    launchWithSpotlight("expenses", R.drawable.ic_lucide_receipt_text, bounds, isBottomSheet = false, onOpenExpense)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ToolActionCard(
                                title = "Split Bill",
                                iconRes = R.drawable.ic_lucide_split,
                                isSpotlightHidden = activeSpotlight?.rowKey == "split_bill",
                                onClickWithBounds = { bounds ->
                                    launchWithSpotlight("split_bill", R.drawable.ic_lucide_split, bounds, isBottomSheet = false, onOpenSplitBill)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ToolActionCard(
                                title = "Utang",
                                iconRes = R.drawable.ic_lucide_banknote,
                                isSpotlightHidden = activeSpotlight?.rowKey == "utang",
                                onClickWithBounds = { bounds ->
                                    launchWithSpotlight("utang", R.drawable.ic_lucide_banknote, bounds, isBottomSheet = true, onOpenUtangTracker)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ToolActionCard(
                                title = "Loans",
                                iconRes = R.drawable.ic_lucide_file_text,
                                isSpotlightHidden = activeSpotlight?.rowKey == "loans",
                                onClickWithBounds = { bounds ->
                                    launchWithSpotlight("loans", R.drawable.ic_lucide_file_text, bounds, isBottomSheet = true, onOpenInstallmentLoans)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(horizontal = 24.dp, vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Just like the ✨, much brighter future to come.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = UrbanistFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                ),
                                color = Color(0xFF8E8E93),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        ToolsSpotlightOverlay(
            request = activeSpotlight,
            flightProgress = spotlightProgress,
            containerOriginInRoot = containerOriginInRoot,
            containerSize = containerSize,
            onFinished = { activeSpotlight = null }
        )
    }
}

@Composable
fun ToolsScreenContent(
    currencySymbol: String,
    shifts: List<ShiftEntity>,
    expenses: List<ExpenseEntity>,
    splitBills: List<SplitBillWithParticipants>,
    cutoffScheduleLabel: String = CutoffScheduleConfig().displayLabel(),
    onOpenDuties: () -> Unit,
    onOpenExpense: () -> Unit,
    onOpenSplitBill: () -> Unit,
    onOpenUtangTracker: () -> Unit = {},
    onOpenInstallmentLoans: () -> Unit = {}
) {
    val state = remember(
        currencySymbol,
        shifts,
        expenses,
        splitBills,
        cutoffScheduleLabel
    ) {
        ToolsViewModel.computeToolsUiState(
            currencySymbol = currencySymbol,
            monthlyBudget = 0.0,
            settings = ShiftlySettingsSnapshot(),
            shifts = shifts,
            expenses = expenses,
            splitBills = splitBills,
            savingsGoals = emptyList(),
            recurringBills = emptyList(),
            allowanceEntries = emptyList()
        ).copy(cutoffScheduleLabel = cutoffScheduleLabel)
    }

    ToolsScreenContent(
        state = state,
        onOpenDuties = onOpenDuties,
        onOpenExpense = onOpenExpense,
        onOpenSplitBill = onOpenSplitBill,
        onOpenUtangTracker = onOpenUtangTracker,
        onOpenInstallmentLoans = onOpenInstallmentLoans
    )
}

@Preview(showBackground = false, widthDp = 393, heightDp = 852, name = "Tools Trensit Monochrome OLED")
@Composable
private fun ToolsScreenPreview() {
    val today = LocalDate.now()
    ShiftlyTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF000000))
        ) {
            ToolsScreenContent(
                currencySymbol = "₱",
                shifts = listOf(
                    ShiftEntity(
                        id = 1L,
                        dateEpochDay = today.toEpochDay(),
                        timeInMillis = 0L,
                        timeOutMillis = 0L,
                        durationMinutes = 360,
                        lockedHourlyRate = 100.0,
                        totalEarned = 3072.0
                    )
                ),
                expenses = emptyList(),
                splitBills = emptyList(),
                onOpenDuties = {},
                onOpenExpense = {},
                onOpenSplitBill = {}
            )
            FloatingPillBottomBar(
                items = Screen.bottomNavItems,
                isSelected = { it == Screen.Tools },
                onSelect = {},
                onFabClick = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
