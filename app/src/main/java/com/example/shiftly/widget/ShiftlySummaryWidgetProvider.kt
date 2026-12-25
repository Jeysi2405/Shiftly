package com.example.shiftly.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.shiftly.MainActivity
import com.example.shiftly.R
import com.example.shiftly.data.repository.ShiftlyRepository
import com.example.shiftly.notifications.ShiftlyNotificationHelper
import com.example.shiftly.utils.CutoffCalculator
import com.example.shiftly.utils.WalletBalanceCalculator
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ShiftlySummaryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val snapshot = loadWidgetSnapshot(appContext)
                appWidgetIds.forEach { widgetId ->
                    val views = buildRemoteViews(appContext, snapshot)
                    appWidgetManager.updateAppWidget(widgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun loadWidgetSnapshot(context: Context): ShiftlyWidgetSnapshot {
        val repository = ShiftlyRepository.getInstance(context)
        val currency = repository.currencySymbol.first()
        val settings = repository.settingsSnapshot.first()
        val balancesHidden = repository.balancesHidden.first()
        val wallets = repository.allWallets.first()
        val bankCards = repository.allBankCards.first()
        val expenses = repository.allExpenses.first()
        val transfers = repository.allWalletTransfers.first()
        val loans = repository.allInstallmentLoans.first()
        val shifts = repository.allShifts.first()

        val allLoanPayments = loans.flatMap { it.payments }
        val walletSummary = WalletBalanceCalculator.compute(
            wallets = wallets,
            bankCards = bankCards,
            expenses = expenses,
            loanPayments = allLoanPayments,
            transfers = transfers
        )
        val cutoffSummary = CutoffCalculator.summarizeCutoffShifts(
            shifts = shifts,
            referenceDate = LocalDate.now(),
            locale = Locale.getDefault(),
            schedule = settings.cutoffSchedule,
            customFirstDay = settings.customCutoffFirstDay,
            customSecondDay = settings.customCutoffSecondDay
        )

        return ShiftlyWidgetFormatter.buildSnapshot(
            currencySymbol = currency,
            totalBalance = walletSummary.totalBalance,
            accountCount = walletSummary.accounts.size,
            cutoffLabel = cutoffSummary.window.label,
            cutoffEarnings = cutoffSummary.totalEarnings,
            shiftDaysCount = cutoffSummary.shiftDaysCount,
            totalHours = cutoffSummary.totalHours,
            balancesHidden = balancesHidden,
            locale = Locale.getDefault()
        )
    }

    private fun buildRemoteViews(
        context: Context,
        snapshot: ShiftlyWidgetSnapshot
    ): RemoteViews {
        return RemoteViews(context.packageName, R.layout.widget_shifty_summary).apply {
            setTextViewText(R.id.widget_cutoff_badge, snapshot.cutoffLabel)
            setTextViewText(R.id.widget_balance_amount, snapshot.balanceText)
            setTextViewText(R.id.widget_balance_subtitle, snapshot.balanceSubtitle)
            setTextViewText(R.id.widget_cutoff_amount, snapshot.cutoffPayText)
            setTextViewText(R.id.widget_cutoff_subtitle, snapshot.cutoffSubtitle)

            setOnClickPendingIntent(
                R.id.widget_header,
                routePendingIntent(context, REQUEST_HOME, ShiftlyNotificationHelper.ROUTE_HOME)
            )
            setOnClickPendingIntent(
                R.id.widget_balance_card,
                routePendingIntent(context, REQUEST_WALLETS, ShiftlyNotificationHelper.ROUTE_WALLETS)
            )
            setOnClickPendingIntent(
                R.id.widget_cutoff_card,
                routePendingIntent(context, REQUEST_DUTIES, ShiftlyNotificationHelper.ROUTE_DUTIES)
            )
            setOnClickPendingIntent(
                R.id.widget_btn_log_shift,
                routePendingIntent(context, REQUEST_LOG_SHIFT, ShiftlyNotificationHelper.ROUTE_QUICK_ADD_SHIFT)
            )
            setOnClickPendingIntent(
                R.id.widget_btn_add_expense,
                routePendingIntent(context, REQUEST_ADD_EXPENSE, ShiftlyNotificationHelper.ROUTE_QUICK_ADD_EXPENSE)
            )
        }
    }

    private fun routePendingIntent(
        context: Context,
        requestCode: Int,
        targetRoute: String
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = "com.example.shiftly.WIDGET_$targetRoute"
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(ShiftlyNotificationHelper.EXTRA_TARGET_ROUTE, targetRoute)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        private const val REQUEST_HOME = 4101
        private const val REQUEST_WALLETS = 4102
        private const val REQUEST_DUTIES = 4103
        private const val REQUEST_LOG_SHIFT = 4104
        private const val REQUEST_ADD_EXPENSE = 4105
    }
}

object ShiftlyWidgetUpdater {
    fun requestUpdate(context: Context) {
        runCatching {
            val appContext = context.applicationContext ?: context
            val manager = AppWidgetManager.getInstance(appContext)
            val component = ComponentName(appContext, ShiftlySummaryWidgetProvider::class.java)
            val widgetIds = manager.getAppWidgetIds(component)
            if (widgetIds.isEmpty()) return
            val updateIntent = Intent(appContext, ShiftlySummaryWidgetProvider::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
            }
            appContext.sendBroadcast(updateIntent)
        }
    }
}
