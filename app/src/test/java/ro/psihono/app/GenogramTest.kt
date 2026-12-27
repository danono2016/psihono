package ro.psihono.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GenogramTest {
    private val parent = FamilyPerson("parent", "Părinte", 1)
    private val partner = FamilyPerson("partner", "Partener", 1)
    private val child = FamilyPerson("child", "Copil", 2)
    private val descent = FamilyLink(parent.id, child.id, FamilyLinkKind.PARENT_CHILD)
    private val couple = FamilyLink(parent.id, partner.id, FamilyLinkKind.PARTNERS)
    private val map = Genogram(listOf(parent, partner, child), listOf(descent, couple))

    @Test
    fun refusesDanglingLinksWrongGenerationAndReversedDuplicates() {
        assertTrue(map.valid())
        assertFalse(map.copy(people = listOf(parent, partner)).valid())
        assertFalse(map.copy(links = listOf(descent.copy(from = child.id, to = parent.id))).valid())
        assertFalse(map.copy(links = map.links + couple.copy(from = partner.id, to = parent.id)).valid())
        assertFalse(map.copy(links = listOf(couple.copy(to = child.id))).valid())
        assertFalse(map.copy(links = listOf(couple.copy(to = parent.id))).valid())
    }

    @Test
    fun removingAPersonRemovesIncidentLinksAndKeepsTheRest() {
        assertEquals(Genogram(listOf(parent, partner), listOf(couple)), map.withoutPerson(child.id))
        assertEquals(Genogram(listOf(partner, child)), map.withoutPerson(parent.id))
    }

    @Test
    fun sessionUsesTheGenogramOnlyInTheRightWorksheet() {
        val answer = WorksheetAnswer(WorksheetKind.GENOGRAM, problem = ProblemClass.FAMILY, genogram = map)
        assertTrue(answer.valid())
        assertFalse(answer.copy(genogram = Genogram()).valid())
        assertFalse(WorksheetAnswer(WorksheetKind.GENOGRAM).valid())
        assertFalse(WorksheetAnswer(WorksheetKind.COGNITIONS, genogram = map).withValue(0, "Situație").valid())
    }
}
