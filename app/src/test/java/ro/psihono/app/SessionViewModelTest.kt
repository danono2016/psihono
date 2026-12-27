package ro.psihono.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionViewModelTest {
    @Test
    fun individualRatingAddsTheEmotionAndClearingKeepsItSelected() {
        val model = clientSession()
        assertNull(model.state.checkIn.emotionRatings[Emotion.JOY])
        model.setEmotionRating(Emotion.JOY, 1)
        assertEquals(1, model.state.checkIn.emotionRatings[Emotion.JOY])
        assertTrue(Emotion.JOY in model.state.checkIn.emotions)
        model.setEmotionRating(Emotion.JOY, null)
        assertNull(model.state.checkIn.emotionRatings[Emotion.JOY])
        assertTrue(Emotion.JOY in model.state.checkIn.emotions)
    }

    @Test
    fun clientCanSelectSeveralEmotionsAndDeselectOne() {
        val model = clientSession()
        model.toggleEmotion(Emotion.JOY)
        model.toggleEmotion(Emotion.FEAR)
        assertEquals(setOf(Emotion.JOY, Emotion.FEAR), model.state.checkIn.emotions)
        model.toggleEmotion(Emotion.JOY)
        assertEquals(setOf(Emotion.FEAR), model.state.checkIn.emotions)
    }

    @Test
    fun reviewRequiresSuccessfulCredentialResult() {
        val model = clientSession()
        model.toggleEmotion(Emotion.CALM)
        model.requestReview()
        model.authenticationFinished(true)
        assertEquals(Screen.LOCKED, model.state.screen)
        assertTrue(model.startAuthentication())
        assertFalse(model.startAuthentication())
        model.authenticationFinished(false)
        assertEquals(Screen.LOCKED, model.state.screen)
        assertTrue(model.startAuthentication())
        model.authenticationFinished(true)
        assertEquals(Screen.REVIEW, model.state.screen)
        assertEquals(setOf(Emotion.CALM), model.state.checkIn.emotions)
    }

    @Test
    fun returningFromBackgroundRequiresUnlockBeforeResumingClient() {
        val model = clientSession()
        model.setEmotionRating(Emotion.JOY, 7)
        model.protectForBackground()
        assertEquals(Screen.LOCKED, model.state.screen)
        model.setEmotionRating(Emotion.JOY, 4)
        model.startAuthentication()
        model.authenticationFinished(true)
        assertEquals(Screen.CLIENT, model.state.screen)
        assertEquals(7, model.state.checkIn.emotionRatings[Emotion.JOY])
    }

    @Test
    fun endingSessionClearsResponsesAndInvalidatesPendingUnlock() {
        val model = clientSession()
        model.toggleEmotion(Emotion.JOY)
        model.setEmotionRating(Emotion.JOY, 8)
        model.requestReview()
        model.startAuthentication()
        model.endSession()
        model.authenticationFinished(true)
        assertEquals(SessionState(), model.state)
        model.startSession()
        model.showClient()
        assertEquals(CheckIn(), model.state.checkIn)
    }

    @Test
    fun checkInOpenedFromTestsStartsWithEmptyTemporaryAnswers() {
        val model = SessionViewModel()
        model.openCatalog()
        model.openCheckIn()
        model.showClient()
        assertTrue(model.state.demo)
        assertEquals(Screen.CLIENT, model.state.screen)
        assertEquals(CheckIn(), model.state.checkIn)
        model.endSession()
        assertFalse(model.state.demo)
    }

    @Test
    fun activityOverviewCanResumeADraftWithoutLosingItsClassOrOtherAnswers() {
        val model = clientSession()
        model.setEmotionRating(Emotion.JOY, 4)
        model.returnToTests()
        model.openProblem(ProblemClass.COGNITIVE)
        model.openWorksheet(WorksheetKind.COGNITIONS)
        model.editWorksheet(WorksheetKind.COGNITIONS, 0, "Situație fictivă")
        model.returnToTests()
        model.openActivities()
        assertTrue(model.state.hasActivityDrafts)
        model.openWorksheet(WorksheetKind.COGNITIONS)
        assertTrue(model.state.resumedFromActivities)
        assertEquals(ProblemClass.COGNITIVE, model.state.problem)
        model.editWorksheet(WorksheetKind.COGNITIONS, 1, "Gând adăugat")
        model.returnToTests()
        assertEquals(Screen.ACTIVITIES, model.state.screen)
        model.openCheckIn()
        assertEquals(4, model.state.checkIn.emotionRatings[Emotion.JOY])
        model.stopActivity()
        assertEquals(Screen.ACTIVITIES, model.state.screen)
        assertFalse(model.state.checkIn.hasAnswers)
        assertEquals("Gând adăugat", model.state.worksheets.getValue(WorksheetKind.COGNITIONS).values[1])
        model.protectForBackground()
        assertEquals(Screen.LOCKED, model.state.screen)
    }

    @Test
    fun browsingTheCatalogAloneDoesNotOpenASessionOverview() {
        val model = SessionViewModel()
        model.openCatalog()
        model.showAllTools()
        model.openActivities()
        assertEquals(Screen.CATALOG, model.state.screen)
        assertTrue(model.state.allTools)
    }

    private fun clientSession() = SessionViewModel().apply {
        startSession()
        showClient()
    }
}
