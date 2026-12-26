package ro.psihono.app

import android.security.keystore.UserNotAuthenticatedException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class Emotion(val label: String) {
    CALM("Calm"), JOY("Bucurie"), SADNESS("Tristețe"), FEAR("Teamă"),
    ANGER("Furie"), SHAME("Rușine"), CONFUSION("Confuzie"), RELIEF("Ușurare")
}

enum class Screen { HOME, CABINET, CATALOG, PREVIEW, CLIENT, REVIEW, LOCKED }

data class CheckIn(val emotions: Set<Emotion> = emptySet(), val intensity: Int? = null)

data class SessionState(
    val screen: Screen = Screen.HOME,
    val demo: Boolean = false,
    val checkIn: CheckIn = CheckIn(),
    val register: Register = Register(),
    val selectedClientId: String? = null,
    val registeredVisit: Boolean = false,
    val cabinetLocked: Boolean = false,
    val busy: Boolean = false,
    val notice: String? = null
) {
    val selectedClient get() = register.clients.firstOrNull { it.id == selectedClientId }
}

class SessionViewModel(private val storage: RegisterStorage? = null) : ViewModel() {
    var state by mutableStateOf(SessionState())
        private set

    private var protectedScreen: Screen? = null
    private var authenticationPending = false
    private var activeVisit: SessionEntry? = null
    private var accessGeneration = 0L
    private var foreground = true

    fun openCabinet() {
        if (state.screen == Screen.HOME) protect(Screen.CABINET)
    }

    fun selectClient(id: String) {
        if (state.screen == Screen.CABINET && !state.busy && state.register.clients.any { it.id == id }) {
            state = state.copy(selectedClientId = id, notice = null)
        }
    }

    fun addClient(name: String) {
        val trimmed = name.trim()
        if (state.screen != Screen.CABINET || state.busy || trimmed.isEmpty() || trimmed.length > 120) return
        val client = Client(UUID.randomUUID().toString(), trimmed)
        accessRegister(Screen.CABINET, change = { it.copy(clients = it.clients + client) }) { register ->
            state.copy(register = register, selectedClientId = client.id, busy = false)
        }
    }

    fun prepareRegisteredVisit() {
        if (state.screen != Screen.CABINET || state.busy) return
        val client = state.selectedClient ?: return
        activeVisit = SessionEntry(UUID.randomUUID().toString(), client.id, System.currentTimeMillis())
        state = SessionState(screen = Screen.PREVIEW, registeredVisit = true)
    }

    fun finishRegisteredVisit(saveCheckIn: Boolean) {
        if (state.screen != Screen.REVIEW || state.busy) return
        val visit = activeVisit ?: return
        val entry = visit.copy(checkIn = state.checkIn.takeIf { saveCheckIn && it != CheckIn() })
        accessRegister(Screen.REVIEW, change = { current ->
            require(current.clients.any { it.id == entry.clientId })
            current.copy(sessions = current.sessions.filterNot { it.id == entry.id } + entry)
        }) { register ->
            activeVisit = null
            SessionState(screen = Screen.CABINET, register = register, selectedClientId = entry.clientId)
        }
    }

    fun openCatalog() {
        if (state.screen == Screen.HOME) state = state.copy(screen = Screen.CATALOG)
    }

    fun startSession() {
        if (state.screen in setOf(Screen.HOME, Screen.CATALOG)) {
            state = SessionState(screen = Screen.PREVIEW, demo = true)
        }
    }

    fun startDemo() {
        if (state.screen == Screen.HOME) state = SessionState(screen = Screen.CLIENT, demo = true)
    }

    fun showClient() {
        if (state.screen == Screen.PREVIEW) {
            state = state.copy(screen = if (state.registeredVisit) Screen.CATALOG else Screen.CLIENT)
        }
    }

    fun openCheckIn() {
        if (state.screen != Screen.CATALOG) return
        if (state.registeredVisit) state = state.copy(screen = Screen.CLIENT) else startSession()
    }

    fun stopActivity() {
        if (state.registeredVisit && state.screen == Screen.CLIENT) {
            state = state.copy(screen = Screen.CATALOG, checkIn = CheckIn())
        } else {
            endSession()
        }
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
        if (state.screen == Screen.CLIENT || (state.screen == Screen.CATALOG && state.registeredVisit)) {
            protect(Screen.REVIEW)
        }
    }

    fun protectForBackground() {
        foreground = false
        when (state.screen) {
            Screen.CABINET, Screen.PREVIEW, Screen.CLIENT, Screen.REVIEW -> protect(state.screen)
            Screen.CATALOG -> if (state.registeredVisit) protect(Screen.CATALOG)
            Screen.LOCKED -> if (state.busy) protect(checkNotNull(protectedScreen))
            Screen.HOME -> Unit
        }
    }

    fun resumeInForeground() {
        foreground = true
    }

    fun startAuthentication(): Boolean {
        if (state.screen != Screen.LOCKED || authenticationPending || state.busy) return false
        authenticationPending = true
        return true
    }

    fun authenticationFinished(approved: Boolean) {
        if (!authenticationPending) return
        authenticationPending = false
        val destination = protectedScreen
        if (approved && state.screen == Screen.LOCKED && destination != null) {
            if (destination == Screen.CABINET) {
                accessRegister(Screen.CABINET) { register ->
                    protectedScreen = null
                    SessionState(screen = Screen.CABINET, register = register, selectedClientId = state.selectedClientId)
                }
            } else {
                protectedScreen = null
                state = state.copy(screen = destination, notice = null)
            }
        }
    }

    fun endSession() {
        if (state.busy) return
        accessGeneration++
        protectedScreen = null
        authenticationPending = false
        activeVisit = null
        state = SessionState()
    }

    private fun protect(destination: Screen) {
        accessGeneration++
        protectedScreen = destination
        state = state.copy(
            screen = Screen.LOCKED,
            register = Register(),
            cabinetLocked = destination == Screen.CABINET,
            busy = false,
            notice = null
        )
    }

    private fun accessRegister(
        retryScreen: Screen,
        change: ((Register) -> Register)? = null,
        onSuccess: (Register) -> SessionState
    ) {
        val registerStorage = storage ?: return
        val request = accessGeneration
        state = state.copy(busy = true, notice = null)
        viewModelScope.launch {
            try {
                val register = withContext(Dispatchers.IO) {
                    synchronized(registerStorage) {
                        val current = registerStorage.read()
                        change?.invoke(current)?.also(registerStorage::write) ?: current
                    }
                }
                if (request != accessGeneration) return@launch
                if (foreground) state = onSuccess(register) else protect(retryScreen)
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                if (request != accessGeneration) return@launch
                if (failure is UserNotAuthenticatedException) {
                    protect(retryScreen)
                    state = state.copy(notice = "Deblochează din nou pentru a continua.")
                } else {
                    state = state.copy(busy = false, notice = "Datele locale nu au putut fi accesate. Încearcă din nou.")
                }
            }
        }
    }
}
