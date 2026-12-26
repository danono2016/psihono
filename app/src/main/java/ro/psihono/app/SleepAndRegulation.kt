package ro.psihono.app

import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

data class SleepLog(
    val morning: LocalDate,
    val bedtime: LocalTime? = null,
    val finalWake: LocalTime? = null,
    val estimatedMinutes: Int? = null,
    val quality: Int? = null
) {
    val hasContent get() = bedtime != null || finalWake != null || estimatedMinutes != null || quality != null

    val overnightWindowMinutes: Int?
        get() {
            val start = bedtime ?: return null
            val end = finalWake ?: return null
            val span = Math.floorMod(ChronoUnit.MINUTES.between(start, end).toInt(), 1440)
            return span.takeIf { it > 0 }
        }

    fun valid() = hasContent && (estimatedMinutes == null || estimatedMinutes in 0..MAX_SLEEP_MINUTES) &&
        (quality == null || quality in 0..10)

    companion object {
        const val MAX_SLEEP_MINUTES = 24 * 60 - 1
    }
}

internal fun Register.sleepHistory(clientId: String): List<SleepLog> = history(clientId)
    .flatMap { it.sleepLogs }
    .distinctBy(SleepLog::morning)
    .sortedByDescending(SleepLog::morning)

internal fun averageSleepMinutes(nights: List<SleepLog>): Int? = nights.mapNotNull(SleepLog::estimatedMinutes)
    .takeIf { it.isNotEmpty() }?.average()?.roundToInt()

enum class RegulationExercise(val label: String) {
    BREATHING("Respirație confortabilă"), ORIENTATION("Orientare în jur")
}

data class RegulationTimer(
    val exercise: RegulationExercise = RegulationExercise.BREATHING,
    val durationSeconds: Int = 60,
    val leftMillis: Long = durationSeconds * 1000L,
    val runningSince: Long? = null
) {
    fun remainingAt(now: Long): Long {
        val since = runningSince ?: return leftMillis
        return (leftMillis - (now - since).coerceAtLeast(0)).coerceAtLeast(0)
    }

    fun start(now: Long): RegulationTimer {
        if (runningSince != null) return this
        return copy(leftMillis = if (leftMillis == 0L) durationSeconds * 1000L else leftMillis, runningSince = now)
    }

    fun pause(now: Long) = copy(leftMillis = remainingAt(now), runningSince = null)
}
