package ro.psihono.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class SleepAndRegulationTest {
    @Test
    fun sleepWindowCrossesMidnightWithoutInventingAnEstimatedDuration() {
        val night = SleepLog(LocalDate.of(2026, 12, 12), bedtime = LocalTime.of(23, 30), finalWake = LocalTime.of(6, 45))
        assertEquals(435, night.overnightWindowMinutes)
        assertNull(night.estimatedMinutes)
        assertNull(night.copy(finalWake = night.bedtime).overnightWindowMinutes)
        assertNull(night.copy(bedtime = null).overnightWindowMinutes)
    }

    @Test
    fun sleepHistoryUsesTheLatestEntryForEachMorningOfTheSameClient() {
        val morning = LocalDate.of(2026, 12, 14)
        val old = SleepLog(morning, estimatedMinutes = 400)
        val latest = old.copy(estimatedMinutes = 420, quality = 0)
        val missingDuration = SleepLog(morning.minusDays(1), quality = 3)
        val zero = SleepLog(morning.minusDays(2), estimatedMinutes = 0)
        val register = Register(sessions = listOf(
            SessionEntry("first", "client", 100, sleepLogs = listOf(old, missingDuration, zero)),
            SessionEntry("second", "client", 200, sleepLogs = listOf(latest)),
            SessionEntry("other", "other-client", 300, sleepLogs = listOf(old.copy(estimatedMinutes = 600)))
        ))

        assertEquals(listOf(latest, missingDuration, zero), register.sleepHistory("client"))
        assertEquals(210, averageSleepMinutes(register.sleepHistory("client")))
        assertNull(averageSleepMinutes(listOf(missingDuration)))
        assertTrue(zero.valid())
        assertFalse(zero.copy(estimatedMinutes = null).valid())
    }

    @Test
    fun sleepDraftsKeepSeparateMorningsAndOmitEmptyEntries() {
        val model = SessionViewModel()
        model.openCatalog()
        model.openSleepLog()
        val morning = LocalDate.of(2026, 12, 14)
        val first = SleepLog(morning, estimatedMinutes = 410)
        val second = SleepLog(morning.minusDays(1), quality = 0)
        model.chooseSleepMorning(first.morning)
        model.editSleepLog(first)
        model.chooseSleepMorning(second.morning)
        model.editSleepLog(second)
        assertEquals(mapOf(first.morning to first, second.morning to second), model.state.sleepLogs)
        model.editSleepLog(second.copy(quality = null))
        assertEquals(mapOf(first.morning to first), model.state.sleepLogs)
    }

    @Test
    fun regulationTimerPausesAndResumesFromTheSameRemainingTime() {
        val active = RegulationTimer(durationSeconds = 120).start(10_000)
        val paused = active.pause(20_000)
        assertEquals(110_000L, paused.remainingAt(60_000))
        val resumed = paused.start(60_000)
        assertEquals(100_000L, resumed.remainingAt(70_000))
        val complete = resumed.pause(180_000)
        assertEquals(0L, complete.remainingAt(180_000))
        assertEquals(120_000L, complete.start(200_000).remainingAt(200_000))
    }
}
