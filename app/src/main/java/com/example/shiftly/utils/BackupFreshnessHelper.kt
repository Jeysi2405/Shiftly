package com.example.shiftly.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class BackupFreshnessStatus(
    val subtitle: String,
    val needsNudge: Boolean,
    val daysSinceBackup: Long?
)

object BackupFreshnessHelper {
    const val STALE_BACKUP_DAYS = 14L
    const val MIN_RECORDS_FOR_FIRST_NUDGE = 5

    fun evaluate(
        lastBackupMillis: Long,
        totalRecordsCount: Int = 0,
        nowMillis: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): BackupFreshnessStatus {
        if (lastBackupMillis <= 0L) {
            return BackupFreshnessStatus(
                subtitle = if (totalRecordsCount >= MIN_RECORDS_FOR_FIRST_NUDGE) {
                    "Not backed up yet · Recommended"
                } else {
                    "Not backed up yet"
                },
                needsNudge = totalRecordsCount >= MIN_RECORDS_FOR_FIRST_NUDGE,
                daysSinceBackup = null
            )
        }

        val lastDate = Instant.ofEpochMilli(lastBackupMillis).atZone(zoneId).toLocalDate()
        val today = Instant.ofEpochMilli(nowMillis).atZone(zoneId).toLocalDate()
        val days = ChronoUnit.DAYS.between(lastDate, today).coerceAtLeast(0L)

        val subtitle = when {
            days == 0L -> "Backed up today"
            days == 1L -> "Backed up yesterday"
            days < STALE_BACKUP_DAYS -> "Backed up ${days} days ago"
            else -> "Last backup ${days} days ago · Recommended"
        }
        return BackupFreshnessStatus(
            subtitle = subtitle,
            needsNudge = days >= STALE_BACKUP_DAYS,
            daysSinceBackup = days
        )
    }
}
