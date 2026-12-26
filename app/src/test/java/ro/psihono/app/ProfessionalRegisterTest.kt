package ro.psihono.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class ProfessionalRegisterTest {
    private val date = LocalDate.of(2026, 12, 16)
    private val row = ProfessionalEntry("one", ProfessionalBookKey(ProfessionalRegisterKind.ACTS, 2026, 1),
        "Psiholog fictiv", date.minusDays(1), 1, date, LocalTime.of(10, 30),
        listOf("Client fictiv", "Psihoterapie", "Act de probă", "", ""))

    @Test
    fun requiresActTimeAndKeepsThePaperSignatureColumnEmpty() {
        assertTrue(row.valid())
        assertFalse(row.copy(time = null).valid())
        assertFalse(row.copy(values = row.values.dropLast(1) + "Semnătură tastată").valid())
        assertFalse(row.copy(date = date.minusDays(2)).valid())
    }

    @Test
    fun backupMergeIsRepeatableAndRejectsDuplicateNumbersWithinOneBook() {
        val local = Register(professionalEntries = listOf(row))
        assertEquals(local, local.withRestoredData(local))
        assertThrows(BackupConflict::class.java) {
            local.withRestoredData(Register(professionalEntries = listOf(row.copy(id = "two"))))
        }
        assertThrows(BackupConflict::class.java) {
            local.withRestoredData(Register(professionalEntries = listOf(row.copy(id = "two", number = 2, holder = "Alt cabinet"))))
        }
        val nextBook = row.copy(id = "two", key = row.key.copy(volume = 2))
        assertEquals(listOf(row, nextBook),
            local.withRestoredData(Register(professionalEntries = listOf(nextBook))).professionalEntries)
    }

    @Test
    fun rejectsCorrectionsWithoutReasonOrChange() {
        val revision = ProfessionalCorrection("first", 1, "Corecție", row.original.copy(time = LocalTime.NOON))
        assertTrue(row.copy(corrections = listOf(revision)).valid())
        assertFalse(row.copy(corrections = listOf(revision.copy(reason = " "))).valid())
        assertFalse(row.copy(corrections = listOf(revision.copy(details = row.original))).valid())
        assertFalse(row.copy(corrections = listOf(revision, revision.copy(id = "again"))).valid())
    }

    @Test
    fun restoreKeepsTheLongerCompatibleHistoryAndRejectsDivergentCorrections() {
        val revision = ProfessionalCorrection("first", 1, "Corecție", row.original.copy(time = LocalTime.NOON))
        val corrected = row.copy(corrections = listOf(revision))
        val local = Register(professionalEntries = listOf(row))
        val newer = Register(professionalEntries = listOf(corrected))
        assertEquals(newer, local.withRestoredData(newer))
        assertEquals(newer, newer.withRestoredData(local))
        assertEquals(newer, newer.withRestoredData(newer))
        val divergent = corrected.copy(corrections = listOf(revision.copy(id = "else", reason = "Alt motiv")))
        assertThrows(BackupConflict::class.java) {
            newer.withRestoredData(Register(professionalEntries = listOf(divergent)))
        }
    }
}
