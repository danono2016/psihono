package ro.psihono.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionViewModelTest {
    @Test
    fun explicitZeroIsDistinctFromMissingIntensity() {
        val model = clientSession()
        assertNull(model.state.checkIn.intensity)
        model.setIntensity(0)
        assertEquals(0, model.state.checkIn.intensity)
        model.setIntensity(null)
        assertNull(model.state.checkIn.intensity)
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
        model.setIntensity(7)
        model.protectForBackground()
        assertEquals(Screen.LOCKED, model.state.screen)
        model.setIntensity(4)
        model.startAuthentication()
        model.authenticationFinished(true)
        assertEquals(Screen.CLIENT, model.state.screen)
        assertEquals(7, model.state.checkIn.intensity)
    }

    @Test
    fun endingSessionClearsResponsesAndInvalidatesPendingUnlock() {
        val model = clientSession()
        model.toggleEmotion(Emotion.JOY)
        model.setIntensity(8)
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
    fun demoStartsWithEmptyTemporaryAnswers() {
        val model = SessionViewModel()
        model.startDemo()
        assertTrue(model.state.demo)
        assertEquals(Screen.CLIENT, model.state.screen)
        assertEquals(CheckIn(), model.state.checkIn)
        model.endSession()
        assertFalse(model.state.demo)
    }

    private fun clientSession() = SessionViewModel().apply {
        startSession()
        showClient()
    }
}
