package ro.psihono.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

enum class Emotion(val label: String) {
    CALM("Calm"), JOY("Bucurie"), SADNESS("Tristețe"), FEAR("Teamă"),
    ANGER("Furie"), SHAME("Rușine"), CONFUSION("Confuzie"), RELIEF("Ușurare")
}

enum class Screen { HOME, CATALOG, PREVIEW, CLIENT, REVIEW, LOCKED }

data class CheckIn(val emotions: Set<Emotion> = emptySet(), val intensity: Int? = null)

data class SessionState(
    val screen: Screen = Screen.HOME,
    val demo: Boolean = false,
    val checkIn: CheckIn = CheckIn()
)

class SessionViewModel : ViewModel() {
    var state by mutableStateOf(SessionState())
        private set

    private var protectedScreen: Screen? = null
    private var authenticationPending = false

    fun openCatalog() {
        if (state.screen == Screen.HOME) state = state.copy(screen = Screen.CATALOG)
    }

    fun startSession() {
        if (state.screen in setOf(Screen.HOME, Screen.CATALOG)) {
            state = SessionState(screen = Screen.PREVIEW)
        }
    }

    fun startDemo() {
        if (state.screen == Screen.HOME) state = SessionState(screen = Screen.CLIENT, demo = true)
    }

    fun showClient() {
        if (state.screen == Screen.PREVIEW) state = state.copy(screen = Screen.CLIENT)
    }

    fun toggleEmotion(emotion: Emotion) {
        if (state.screen != Screen.CLIENT) return
        val selected = state.checkIn.emotions
        val next = if (emotion in selected) selected - emotion else selected + emotion
        state = state.copy(checkIn = state.checkIn.copy(emotions = next))
    }

    fun setIntensity(value: Int?) {
        require(value == null || value in 0..10)
        if (state.screen == Screen.CLIENT) {
            state = state.copy(checkIn = state.checkIn.copy(intensity = value))
        }
    }

    fun requestReview() {
        if (state.screen == Screen.CLIENT) protect(Screen.REVIEW)
    }

    fun protectForBackground() {
        if (state.screen == Screen.CLIENT || state.screen == Screen.REVIEW) protect(state.screen)
    }

    fun startAuthentication(): Boolean {
        if (state.screen != Screen.LOCKED || authenticationPending) return false
        authenticationPending = true
        return true
    }

    fun authenticationFinished(approved: Boolean) {
        if (!authenticationPending) return
        authenticationPending = false
        val destination = protectedScreen
        if (approved && state.screen == Screen.LOCKED && destination != null) {
            protectedScreen = null
            state = state.copy(screen = destination)
        }
    }

    fun endSession() {
        protectedScreen = null
        authenticationPending = false
        state = SessionState()
    }

    private fun protect(destination: Screen) {
        protectedScreen = destination
        state = state.copy(screen = Screen.LOCKED)
    }
}
