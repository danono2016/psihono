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
    fun checkInSummaryUsesTheChosenDateAndDistinguishesZeroFromNoRating() {
        val model = SessionViewModel()
        model.startDemo()
        val date = LocalDate.of(2026, 12, 12)
        model.setCheckInDate(date)
        assertFalse(model.state.checkIn.hasAnswers)
        model.toggleEmotion(Emotion.JOY)
        model.toggleEmotion(Emotion.WORRY)
        model.setIntensity(0)
        val answer = model.state.checkIn
        assertEquals(date, answer.observedOn)
        val text = answer.summaryText(date)
        assertTrue(text.contains("12 decembrie 2026"))
        assertTrue(text.contains("bucurie și îngrijorare"))
        assertTrue(text.contains("0 din 10"))
        assertTrue(answer.copy(intensity = null).summaryText(date).contains("a rămas necompletată"))
    }

    @Test
    fun individualRatingsKeepZeroAndAreClearedWhenTheEmotionIsRemoved() {
        val model = SessionViewModel()
        model.startDemo()
        model.toggleEmotion(Emotion.JOY)
        model.toggleEmotion(Emotion.WORRY)
        model.setEmotionRating(Emotion.JOY, 0)
        model.setEmotionRating(Emotion.WORRY, 7)
        model.setCheckInText("Nostalgie", "")
        model.setEmotionRating(null, 3)
        val summary = model.state.checkIn.summaryText(LocalDate.of(2026, 12, 12))
        assertTrue(summary.contains("bucurie (0 din 10)"))
        assertTrue(summary.contains("îngrijorare (7 din 10)"))
        assertTrue(summary.contains("Nostalgie (3 din 10)"))
        model.toggleEmotion(Emotion.JOY)
        model.toggleEmotion(Emotion.JOY)
        assertNull(model.state.checkIn.emotionRatings[Emotion.JOY])
        model.setCheckInText("Ușurare", "")
        assertNull(model.state.checkIn.customRating)
    }
}
