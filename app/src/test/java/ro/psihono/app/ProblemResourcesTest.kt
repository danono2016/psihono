package ro.psihono.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ProblemResourcesTest {
    @Test
    fun allFifteenClassesHaveTenDifferentOriginalTemplates() {
        val source = File("src/main/assets/teme-ro.txt").readText()
        val results = HomeworkLibrary.parse(source)
        assertEquals(150, results.size)
        assertEquals(150, results.map { it.title }.distinct().size)
        assertEquals(ProblemClass.entries.associateWith { 10 }, results.groupingBy { it.problem }.eachCount())
        assertThrows(IllegalArgumentException::class.java) {
            HomeworkLibrary.parse(source.substringBefore("\n10|"))
        }
    }

    @Test
    fun assignmentsRestoreWithClientAndRequireANonemptyInstruction() {
        val draft = HomeworkTemplate("GRIEF-1", ProblemClass.GRIEF, "O idee", "O formulare")
        val local = Register(clients = listOf(Client("first", "Client local")))
        val task = HomeworkAssignment.fromTemplate(draft, "second", "Text adaptat", 100)
            .copy(reviewedAt = 101, reflection = "Discutată")
        val backup = Register(clients = listOf(Client("second", "Alt client")), homework = listOf(task))
        assertTrue(task.valid())
        assertFalse(task.copy(instruction = " ").valid())
        assertEquals(listOf(task), local.withRestoredData(backup).homework)
        assertEquals(local.withRestoredData(backup), local.withRestoredData(backup).withRestoredData(backup))
    }

    @Test
    fun classSelectionsGiveTheirContextToNewWorksheetsAndStoppingClearsTheGuidedDraft() {
        val model = SessionViewModel()
        model.openCatalog()
        model.openProblem(ProblemClass.GRIEF)
        model.openWorksheet(WorksheetKind.GRIEF)
        model.editWorksheet(WorksheetKind.GRIEF, 0, "O amintire de probă")
        assertEquals(ProblemClass.GRIEF, model.state.worksheets.getValue(WorksheetKind.GRIEF).problem)
        model.discardGuidedWorksheet()
        assertEquals(Screen.CATALOG, model.state.screen)
        assertEquals(ProblemClass.GRIEF, model.state.problem)
        assertTrue(model.state.worksheets.isEmpty())
    }
}
