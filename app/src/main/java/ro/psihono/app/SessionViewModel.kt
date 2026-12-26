package ro.psihono.app

import android.net.Uri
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

enum class Screen { HOME, CABINET, BACKUP, NOTES, NOTE, VISIT, CATALOG, PREVIEW, CLIENT, REVIEW, LOCKED }

enum class BackupMode { EXPORT, IMPORT }

data class CheckIn(val emotions: Set<Emotion> = emptySet(), val intensity: Int? = null)

data class SessionState(
    val screen: Screen = Screen.HOME,
    val demo: Boolean = false,
    val checkIn: CheckIn = CheckIn(),
    val register: Register = Register(),
    val selectedClientId: String? = null,
    val registeredVisit: Boolean = false,
    val cabinetLocked: Boolean = false,
    val backupMode: BackupMode? = null,
    val visitId: String? = null,
    val note: CabinetNote? = null,
    val noteDirty: Boolean = false,
    val selectedAttachment: BoyaAttachment? = null,
    val pendingImportKind: BoyaKind? = null,
    val pendingAttachment: BoyaAttachment? = null,
    val busy: Boolean = false,
    val notice: String? = null
) {
    val selectedClient get() = register.clients.firstOrNull { it.id == selectedClientId }
}

class SessionViewModel(
    private val storage: RegisterStorage? = null,
    private val backup: CabinetBackup? = null,
    private val readBoya: ((Uri) -> String)? = null
) : ViewModel() {
    var state by mutableStateOf(SessionState())
        private set

    private var protectedScreen: Screen? = null
    private var authenticationPending = false
    private var activeVisit: SessionEntry? = null
    private var accessGeneration = 0L
    private var foreground = true
    private var backupUri: Uri? = null
    private var recoveryKey: String? = null
    private var draft: CabinetNote? = null
    private var noteReturn = Screen.NOTES
    private var importUri: Uri? = null

    fun openNotes() {
        if (state.screen == Screen.CABINET && !state.busy) state = state.copy(screen = Screen.NOTES, notice = null)
    }

    fun openVisit(id: String) {
        if (state.screen != Screen.CABINET || state.busy) return
        if (state.register.sessions.none { it.id == id && it.clientId == state.selectedClientId }) return
        state = state.copy(screen = Screen.VISIT, visitId = id, notice = null)
    }

    fun returnToCabinet() {
        if (state.busy) return
        if (state.screen == Screen.VISIT && (state.pendingAttachment != null || importUri != null || state.selectedAttachment != null)) {
            clearBoya()
        } else if (state.screen == Screen.NOTES || state.screen == Screen.VISIT) {
            state = state.copy(screen = Screen.CABINET, visitId = null, notice = null)
        }
    }

    fun openNote(id: String? = null) {
        if (state.screen !in setOf(Screen.NOTES, Screen.VISIT) || state.busy) return
        val saved = state.register.notes.firstOrNull { it.id == id }
        if (id != null && saved == null) return
        noteReturn = state.screen
        draft = saved ?: CabinetNote(UUID.randomUUID().toString(), state.visitId, modifiedAt = System.currentTimeMillis())
        state = state.copy(screen = Screen.NOTE, note = draft, noteDirty = false, notice = null)
    }

    fun editNote(title: String, body: String, tags: String) {
        val current = state.note ?: return
        if (state.screen != Screen.NOTE || state.busy) return
        if (title == current.title && body == current.body && tags == current.tags) return
        val updated = current.copy(title = title, body = body, tags = tags, modifiedAt = System.currentTimeMillis())
        if (!updated.valid()) return
        draft = updated
        state = state.copy(note = updated, noteDirty = true, notice = null)
    }

    fun saveNote(close: Boolean = false) {
        val note = state.note ?: return
        if (state.screen != Screen.NOTE || state.busy) return
        if (!state.noteDirty || (!note.hasContent && state.register.notes.none { it.id == note.id })) {
            if (close) closeNote()
            else state = state.copy(noteDirty = false)
            return
        }
        accessRegister(Screen.NOTE, change = { register ->
            require(note.sessionId == null || register.sessions.any { it.id == note.sessionId })
            register.copy(notes = register.notes.filterNot { it.id == note.id } + note)
        }) { register ->
            val saved = state.copy(register = register, noteDirty = false, busy = false, notice = null)
            if (close) exitNote(saved) else saved
        }
    }

    private fun closeNote() {
        state = exitNote(state)
    }

    private fun exitNote(current: SessionState): SessionState {
        draft = null
        return current.copy(screen = noteReturn, note = null, noteDirty = false, notice = null)
    }

    fun boyaDocumentSelected(kind: BoyaKind, uri: Uri?) {
        if (uri == null || state.busy) return
        if (state.screen != Screen.VISIT && protectedScreen != Screen.VISIT) return
        importUri = uri
        state = state.copy(pendingImportKind = kind, pendingAttachment = null, notice = null)
    }

    fun previewBoya() {
        val uri = importUri ?: return
        val kind = state.pendingImportKind ?: return
        val visitId = state.visitId ?: return
        val reader = readBoya ?: return
        if (state.screen != Screen.VISIT || state.busy) return
        val request = accessGeneration
        state = state.copy(busy = true, notice = null)
        viewModelScope.launch {
            try {
                val source = withContext(Dispatchers.IO) { reader(uri) }
                if (request != accessGeneration) return@launch
                val preview = BoyaAttachment(UUID.randomUUID().toString(), visitId, kind, source, System.currentTimeMillis())
                state = state.copy(pendingAttachment = preview, busy = false)
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: Exception) {
                if (request != accessGeneration) return@launch
                state = state.copy(busy = false, notice = "Fișierul nu poate fi citit. Alege un export text UTF-8 de maximum 512 KiB.")
            }
        }
    }

    fun confirmBoya() {
        val attachment = state.pendingAttachment ?: return
        if (state.screen != Screen.VISIT || state.busy || state.visitId != attachment.sessionId) return
        val duplicate = state.register.attachments.any {
            it.sessionId == attachment.sessionId && it.kind == attachment.kind && it.source == attachment.source
        }
        accessRegister(Screen.VISIT, change = { BoyaTranscript.attach(it, attachment) }) { register ->
            importUri = null
            val message = if (duplicate) "Fișierul este deja atașat acestei ședințe." else "Fișierul a fost atașat ședinței."
            state.copy(register = register, pendingAttachment = null, pendingImportKind = null, busy = false, notice = message)
        }
    }

    fun showBoya(id: String) {
        if (state.screen != Screen.VISIT || state.busy) return
        val attachment = state.register.attachments.firstOrNull { it.id == id && it.sessionId == state.visitId } ?: return
        state = state.copy(selectedAttachment = attachment, notice = null)
    }

    fun clearBoya() {
        if (state.screen != Screen.VISIT || state.busy) return
        importUri = null
        state = state.copy(pendingAttachment = null, pendingImportKind = null, selectedAttachment = null, notice = null)
    }

    val exportRecoveryKey: String?
        get() = recoveryKey.takeIf { state.screen == Screen.BACKUP && state.backupMode == BackupMode.EXPORT }

    fun openBackup() {
        if (state.screen == Screen.CABINET && !state.busy) state = SessionState(screen = Screen.BACKUP)
    }

    fun backupDocumentSelected(mode: BackupMode, uri: Uri?) {
        if (uri == null || state.busy) return
        if (state.screen != Screen.BACKUP && protectedScreen != Screen.BACKUP) return
        backupUri = uri
        recoveryKey = if (mode == BackupMode.EXPORT) BackupEnvelope.newRecoveryKey() else null
        state = state.copy(backupMode = mode, notice = null)
    }

    fun clearBackupDocument() {
        if (state.screen != Screen.BACKUP || state.busy) return
        backupUri = null
        recoveryKey = null
        state = state.copy(backupMode = null, notice = null)
    }

    fun returnFromBackup() {
        if (state.screen != Screen.BACKUP || state.busy) return
        clearBackupDocument()
        accessRegister(Screen.CABINET) { register -> SessionState(screen = Screen.CABINET, register = register) }
    }

    fun runBackup(importKey: String? = null) {
        val service = backup ?: return
        val registerStorage = storage ?: return
        val mode = state.backupMode ?: return
        val uri = backupUri ?: return
        val key = (if (mode == BackupMode.EXPORT) recoveryKey else importKey) ?: return
        if (state.screen != Screen.BACKUP || state.busy || key.length != BackupEnvelope.KEY_LENGTH) return
        withStorage(Screen.BACKUP, operation = {
            when (mode) {
                BackupMode.EXPORT -> {
                    val register = synchronized(registerLock) { registerStorage.read() }
                    service.write(uri, register, key)
                    register
                }
                BackupMode.IMPORT -> {
                    val imported = service.read(uri, key)
                    synchronized(registerLock) {
                        val local = registerStorage.read()
                        local.withRestoredData(imported).also { merged ->
                            if (merged != local) registerStorage.write(merged)
                        }
                    }
                }
            }
        }) { register ->
            backupUri = null
            recoveryKey = null
            val notice = when (mode) {
                BackupMode.EXPORT -> "Copia criptată a fost salvată și verificată."
                BackupMode.IMPORT -> "Restaurare terminată. Datele existente au fost păstrate."
            }
            SessionState(screen = Screen.CABINET, register = register, notice = notice)
        }
    }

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
            Screen.NOTE -> {
                saveNote()
                protect(Screen.NOTE)
            }
            Screen.CABINET, Screen.BACKUP, Screen.NOTES, Screen.VISIT, Screen.PREVIEW, Screen.CLIENT, Screen.REVIEW -> protect(state.screen)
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
            if (destination in setOf(Screen.CABINET, Screen.NOTES, Screen.NOTE, Screen.VISIT)) {
                accessRegister(destination) { register ->
                    protectedScreen = null
                    val reopened = draft.takeIf { destination == Screen.NOTE }
                    val saved = register.notes.firstOrNull { it.id == reopened?.id }
                    state.copy(screen = destination, register = register, note = reopened, noteDirty = reopened != null && reopened != saved,
                        cabinetLocked = false, busy = false, notice = null)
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
        backupUri = null
        recoveryKey = null
        draft = null
        importUri = null
        state = SessionState()
    }

    private fun protect(destination: Screen) {
        accessGeneration++
        protectedScreen = destination
        val interruptedBackup = state.screen == Screen.BACKUP && state.busy
        if (interruptedBackup) {
            backupUri = null
            recoveryKey = null
        }
        state = state.copy(
            screen = Screen.LOCKED,
            register = Register(),
            cabinetLocked = destination in setOf(Screen.CABINET, Screen.BACKUP, Screen.NOTES, Screen.NOTE, Screen.VISIT),
            backupMode = state.backupMode.takeUnless { interruptedBackup },
            note = null,
            pendingAttachment = null,
            selectedAttachment = null,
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
        withStorage(retryScreen, operation = {
            synchronized(registerLock) {
                val current = registerStorage.read()
                val updated = change?.invoke(current) ?: current
                if (updated != current) registerStorage.write(updated)
                updated
            }
        }, onSuccess = onSuccess)
    }

    private fun withStorage(retryScreen: Screen, operation: () -> Register, onSuccess: (Register) -> SessionState) {
        val request = accessGeneration
        val backupMode = state.backupMode
        state = state.copy(busy = true, notice = null)
        viewModelScope.launch {
            try {
                val register = withContext(Dispatchers.IO) { operation() }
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
                    val message = when {
                        failure is BackupConflict -> "Copia și Cabinetul conțin versiuni diferite ale acelorași date. Restaurarea a fost oprită."
                        backupMode == BackupMode.IMPORT -> "Restaurarea nu a reușit. Verifică fișierul și cheia de recuperare."
                        backupMode == BackupMode.EXPORT -> "Copia nu a putut fi scrisă sau verificată. Încearcă din nou."
                        else -> "Datele locale nu au putut fi accesate. Încearcă din nou."
                    }
                    state = state.copy(busy = false, notice = message)
                }
            }
        }
    }

    private companion object {
        val registerLock = Any()
    }
}
