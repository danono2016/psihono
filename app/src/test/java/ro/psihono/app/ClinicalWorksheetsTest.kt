package ro.psihono.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ClinicalWorksheetsTest {
    @Test
    fun onlyARecordedActionBecomesAPlannedStep() {
        val cognition = WorksheetAnswer(WorksheetKind.COGNITIONS).withValue(0, "Context de probă")
        val withoutStep = WorksheetAnswer(WorksheetKind.ACTIVATION).withValue(0, "Activitate de probă")
        val withStep = withoutStep.withValue(1, "Un pas convenit")
        val values = WorksheetAnswer(WorksheetKind.VALUES).withValue(0, "Grijă").withValue(2, "Un gest de grijă")
        assertNull(cognition.plannedStep)
        assertNull(withoutStep.plannedStep)
        assertEquals("Un pas convenit", withStep.plannedStep)
        assertEquals("Un gest de grijă", values.plannedStep)
        assertTrue(withStep.valid())
    }

    @Test
    fun progressIsScopedToTheClientAndExactlyOneOriginatingStep() {
        val activation = WorksheetAnswer(WorksheetKind.ACTIVATION).withValue(1, "Același text")
        val first = SessionEntry("first", "client", 100, worksheets = listOf(activation))
        val other = SessionEntry("other", "other-client", 100, worksheets = listOf(activation))
        val reference = StepReference(first.id, activation.kind)
        val review = StepFollowUp(reference, rating = 0)
        val second = SessionEntry("second", "client", 200, followUp = review)
        val register = Register(sessions = listOf(first, other, second))

        assertEquals(listOf(PlannedStep(reference, "Același text", 100)), register.plannedSteps("client"))
        assertEquals(listOf(second to review), register.followUps("client", reference))
        assertTrue(register.mayFollowUp("client", reference, second.id))
        assertFalse(register.mayFollowUp("other-client", reference, "another"))
        assertFalse(register.mayFollowUp("client", reference, first.id))
    }

    @Test
    fun aBlankRatingIsNotZeroAndCanStillHaveAReflection() {
        val reference = StepReference("first", WorksheetKind.ACTIVATION)
        assertFalse(StepFollowUp(reference).hasContent)
        assertTrue(StepFollowUp(reference, rating = 0).valid())
        assertTrue(StepFollowUp(reference, reflection = "Am discutat pasul").valid())
        assertFalse(StepFollowUp(reference, rating = 11).valid())
    }

    @Test
    fun worksheetDraftSurvivesNavigationAndStillRequiresUnlockToReview() {
        val model = SessionViewModel()
        model.openCatalog()
        model.openWorksheet(WorksheetKind.COGNITIONS)
        model.editWorksheet(WorksheetKind.COGNITIONS, 0, "Context fictiv")
        model.returnToTests()
        model.openWorksheetList()
        model.openWorksheet(WorksheetKind.ACTIVATION)
        model.editWorksheet(WorksheetKind.ACTIVATION, 1, "Pas fictiv")
        model.requestReview()
        assertEquals(Screen.LOCKED, model.state.screen)
        assertTrue(model.startAuthentication())
        model.authenticationFinished(true)
        assertEquals(Screen.REVIEW, model.state.screen)
        assertEquals("Context fictiv", model.state.worksheets.getValue(WorksheetKind.COGNITIONS).values.first())
        assertEquals("Pas fictiv", model.state.worksheets.getValue(WorksheetKind.ACTIVATION).plannedStep)
        model.endSession()
        assertTrue(model.state.worksheets.isEmpty())
    }

    @Test
    fun checkInSummaryShowsLegacyRatingsWithoutAssigningThemToSelectedEmotions() {
        val date = LocalDate.of(2026, 12, 12)
        val answer = CheckIn(setOf(Emotion.JOY, Emotion.WORRY, Emotion.FEAR), intensity = 3,
            observedOn = date, emotionRatings = mapOf(Emotion.FEAR to 0))
        val text = answer.summaryText(date)
        assertTrue(text.contains("12 decembrie 2026"))
        assertTrue(text.contains("Bucurie (intensitate necompletată)"))
        assertTrue(text.contains("Îngrijorare (intensitate necompletată)"))
        assertTrue(text.contains("Teamă (0 din 10)"))
        assertTrue(text.contains("Scor general din versiunea anterioară (3 din 10)"))
    }

    @Test
    fun individualRatingsStaySeparateAndAreClearedWhenTheEmotionIsRemoved() {
        val model = SessionViewModel()
        model.openCatalog()
        model.openCheckIn()
        model.showClient()
        model.toggleEmotion(Emotion.JOY)
        model.toggleEmotion(Emotion.WORRY)
        model.setEmotionRating(Emotion.JOY, 1)
        model.setEmotionRating(Emotion.WORRY, 7)
        model.setCheckInText("Nostalgie", "")
        model.setEmotionRating(null, 3)
        val summary = model.state.checkIn.summaryText(LocalDate.of(2026, 12, 12))
        assertTrue(summary.contains("Bucurie (1 din 10)"))
        assertTrue(summary.contains("Îngrijorare (7 din 10)"))
        assertTrue(summary.contains("Nostalgie (3 din 10)"))
        model.toggleEmotion(Emotion.JOY)
        model.toggleEmotion(Emotion.JOY)
        assertNull(model.state.checkIn.emotionRatings[Emotion.JOY])
        model.setCheckInText("Ușurare", "")
        assertNull(model.state.checkIn.customRating)
    }

    @Test
    fun previousBoardKeepsItsAgreedStepInProgress() {
        val model = SessionViewModel()
        model.openCatalog()
        model.openProblem(ProblemClass.COGNITIVE)
        val kind = WorksheetKind.BOARD
        model.openWorksheet(kind)
        model.editWorksheet(kind, 0, "Situație fictivă")
        model.editWorksheet(kind, 4, "O resursă")
        val withoutStep = model.state.worksheets.getValue(kind)
        assertNull(withoutStep.plannedStep)
        model.editWorksheet(kind, 5, "  Pas convenit  ")
        val answer = model.state.worksheets.getValue(kind)
        assertEquals(ProblemClass.COGNITIVE, answer.problem)
        val visit = SessionEntry("visit", "client", 100, worksheets = listOf(answer))
        val register = Register(sessions = listOf(visit))
        val planned = PlannedStep(StepReference(visit.id, kind), "Pas convenit", visit.startedAt)
        assertEquals(listOf(planned), register.plannedSteps("client"))
    }

    @Test
    fun analysisBoardKeepsFourDistinctResponsesAndDoesNotProduceAPlannedStep() {
        val kind = WorksheetKind.BOARD_ANALYSIS
        val answer = WorksheetAnswer(kind, problem = ProblemClass.COGNITIVE)
            .withValue(2, "Teamă").withValue(3, "Rușine pentru teamă")
            .withValue(4, "Tensiune în umeri").withValue(5, "Am tăcut")
            .withValue(6, "Sprijinul unui coleg")
        val visit = SessionEntry("analysis", "client", 100, worksheets = listOf(answer))
        assertTrue(answer.valid())
        assertEquals(listOf("Teamă", "Rușine pentru teamă", "Tensiune în umeri", "Am tăcut"), answer.values.subList(2, 6))
        assertTrue(Register(sessions = listOf(visit)).plannedSteps("client").isEmpty())
    }
}
