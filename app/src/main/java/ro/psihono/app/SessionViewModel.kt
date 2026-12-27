package ro.psihono.app

import android.net.Uri
import android.os.SystemClock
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
import java.time.LocalDate
import java.util.UUID

enum class Screen {
    HOME, CABINET, BACKUP, NOTES, NOTE, VISIT, PROGRESS, SLEEP_HISTORY, CATALOG, PREVIEW, CLIENT,
    ACTIVITIES, WORKSHEET_LIST, WORKSHEET, GUIDED_INTRO, FOLLOW_UP, SLEEP, REGULATION, RESOURCES, PROFESSIONAL_REGISTERS,
    CLIENT_PROFILE, CLIENT_FORMS, REVIEW, LOCKED
}

enum class BackupMode { EXPORT, IMPORT }
enum class ResourceView { FILMS, HOMEWORK }

data class CheckIn(
    val emotions: Set<Emotion> = emptySet(), val intensity: Int? = null,
    val customEmotion: String = "", val context: String = "",
    val observedOn: LocalDate? = null,
    val emotionRatings: Map<Emotion, Int> = emptyMap(),
    val customRating: Int? = null
) {
    val hasAnswers get() = emotions.isNotEmpty() || intensity != null || customEmotion.isNotBlank() || context.isNotBlank()

    fun withObservationDate(fallback: LocalDate): CheckIn = if (observedOn == null) copy(observedOn = fallback) else this

    fun withEmotionRating(emotion: Emotion?, value: Int?): CheckIn {
        require(value == null || value in 1..10)
        if (emotion == null) return if (customEmotion.isNotBlank()) copy(customRating = value) else this
        return if (value == null) copy(emotionRatings = emotionRatings - emotion)
        else copy(emotions = emotions + emotion, emotionRatings = emotionRatings + (emotion to value))
    }

    companion object {
        const val MAX_EMOTION = 100
        const val MAX_CONTEXT = 800
    }
}

data class SessionState(
    val screen: Screen = Screen.HOME,
    val demo: Boolean = false,
    val checkIn: CheckIn = CheckIn(),
    val worksheets: Map<WorksheetKind, WorksheetAnswer> = emptyMap(),
    val activeWorksheet: WorksheetKind? = null,
    val sharedStep: String? = null,
    val followUp: StepFollowUp? = null,
    val sleepMorning: LocalDate? = null,
    val sleepLogs: Map<LocalDate, SleepLog> = emptyMap(),
    val regulation: RegulationTimer = RegulationTimer(),
    val problem: ProblemClass? = null,
    val allTools: Boolean = false,
    val resumedFromActivities: Boolean = false,
    val guidedLocked: Boolean = false,
    val resourceView: ResourceView = ResourceView.FILMS,
    val resourceTool: FilmTool? = null,
    val films: List<FilmResource> = emptyList(),
    val homeworkTemplates: List<HomeworkTemplate> = emptyList(),
    val resourcesLoaded: Boolean = false,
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
    val professionalBook: ProfessionalBookKey = ProfessionalBookKey(ProfessionalRegisterKind.ACTS, LocalDate.now().year, 1),
    val professionalExportFormat: ProfessionalPdfFormat? = null,
    val clientProfile: Client? = null,
    val confirmProfileClose: Boolean = false,
    val clientForm: ClientFormDraft? = null,
    val clientFormExportReady: Boolean = false,
    val busy: Boolean = false,
    val notice: String? = null
) {
    val selectedClient get() = register.clients.firstOrNull { it.id == selectedClientId }
    val professionalExportReady get() = professionalExportFormat != null
    val attachmentOpen get() = pendingImportKind != null || pendingAttachment != null || selectedAttachment != null
    val hasActivityDrafts get() = checkIn.hasAnswers || worksheets.values.any { it.hasContent } ||
        sleepLogs.isNotEmpty() || followUp?.hasContent == true || regulation.leftMillis < regulation.durationSeconds * 1000L
}

class SessionViewModel(
    private val storage: RegisterStorage? = null,
    private val backup: CabinetBackup? = null,
    private val resources: ResourceLibrary? = null,
    private val writeProfessionalPdf: ((Uri, List<ProfessionalEntry>, ProfessionalPdfFormat) -> Unit)? = null,
    private val writeClientForm: ((Uri, ClientFormDraft) -> Unit)? = null,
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
    private var sleepHistoryReturn = Screen.CABINET
    private var resourcesReturn = Screen.CABINET
    private var importUri: Uri? = null
    private var professionalPdfUri: Uri? = null
    private var professionalPdfRequest: Pair<ProfessionalBookKey, ProfessionalPdfFormat>? = null
    private var profileDraft: Client? = null
    private var formDraft: ClientFormDraft? = null
    private var formDocument: Uri? = null
    private var formPickerPending = false

    fun openClientProfile() {
        val client = state.selectedClient ?: return
        if (state.screen != Screen.CABINET || state.busy) return
        profileDraft = client
        state = state.copy(screen = Screen.CLIENT_PROFILE, clientProfile = client, notice = null)
    }

    fun editClientProfile(client: Client) {
        if (state.screen != Screen.CLIENT_PROFILE || state.busy || client.id != state.selectedClientId) return
        profileDraft = client
        state = state.copy(clientProfile = client, notice = null)
    }

    fun saveClientProfile() {
        val previous = state.selectedClient ?: return
        val edited = state.clientProfile ?: return
        if (state.screen != Screen.CLIENT_PROFILE || state.busy || edited.id != previous.id) return
        val updated = edited.copy(name = edited.name.trim())
        if (!updated.valid() || updated == previous) return
        accessRegister(Screen.CLIENT_PROFILE, change = { register ->
            val stored = register.clients.firstOrNull { it.id == previous.id }
            if (stored != previous && stored != updated) throw ClientProfileConflict()
            register.copy(clients = register.clients.map { if (it.id == updated.id) updated else it })
        }) { register ->
            profileDraft = updated
            state.copy(register = register, clientProfile = updated, busy = false, notice = "Fișa clientului a fost salvată.")
        }
    }

    fun closeClientProfile(discardChanges: Boolean = false) {
        if (state.screen != Screen.CLIENT_PROFILE || state.busy) return
        if (!discardChanges && state.clientProfile != state.selectedClient) {
            state = state.copy(confirmProfileClose = true)
            return
        }
        profileDraft = null
        state = state.copy(screen = Screen.CABINET, clientProfile = null, confirmProfileClose = false, notice = null)
    }

    fun continueClientProfile() {
        if (state.screen == Screen.CLIENT_PROFILE) state = state.copy(confirmProfileClose = false)
    }

    fun openClientForms() {
        val client = state.selectedClient ?: return
        if (state.screen != Screen.CABINET || state.busy) return
        val form = ClientFormDraft.forClient(client, state.register.formProvider)
        formDraft = form
        state = state.copy(screen = Screen.CLIENT_FORMS, clientForm = form, notice = null)
    }

    fun editClientForm(form: ClientFormDraft) {
        if (state.screen != Screen.CLIENT_FORMS || state.busy || formPickerPending || form.clientId != state.selectedClientId) return
        formDraft = form
        state = state.copy(clientForm = form, notice = null)
    }

    fun storeFormProvider() {
        val form = state.clientForm ?: return
        if (state.screen != Screen.CLIENT_FORMS || state.busy || formPickerPending || form.provider.length > ClientFormDraft.MAX_TEXT) return
        accessRegister(Screen.CLIENT_FORMS, change = { it.copy(formProvider = form.provider.trim()) }) { register ->
            state.copy(register = register, busy = false, notice = "Datele cabinetului au fost salvate.")
        }
    }

    fun requestClientFormPdf(openPicker: (String) -> Unit) {
        val form = state.clientForm ?: return
        if (state.screen != Screen.CLIENT_FORMS || state.busy || formPickerPending || !form.readyToExport()) return
        formPickerPending = true
        openPicker("${form.kind.filename}-${form.date}.pdf")
    }

    fun clientFormDocumentSelected(uri: Uri?) {
        if (!formPickerPending) return
        if (uri == null) {
            discardClientFormExport()
            return
        }
        formDocument = uri
        state = state.copy(clientFormExportReady = true)
    }

    fun discardClientFormExport() {
        formPickerPending = false
        formDocument = null
        state = state.copy(clientFormExportReady = false)
    }

    fun exportClientForm() {
        val form = state.clientForm ?: return
        val file = formDocument ?: return
        val writer = writeClientForm ?: return
        if (state.screen != Screen.CLIENT_FORMS || state.busy || !form.readyToExport()) return
        val register = state.register
        discardClientFormExport()
        withStorage(Screen.CLIENT_FORMS, operation = {
            try {
                writer(file, form)
            } catch (failure: Exception) {
                throw ProfessionalPdfFailure(failure)
            }
            register
        }) {
            state.copy(busy = false, notice = "PDF-ul a fost salvat.")
        }
    }

    fun closeClientForms() {
        if (state.screen != Screen.CLIENT_FORMS || state.busy) return
        discardClientFormExport()
        formDraft = null
        state = state.copy(screen = Screen.CABINET, clientForm = null, notice = null)
    }

    fun openProfessionalRegisters() {
        if (state.screen == Screen.CABINET && !state.busy) {
            state = state.copy(screen = Screen.PROFESSIONAL_REGISTERS, notice = null)
        }
    }

    fun openActsForVisit(key: ProfessionalBookKey? = null) {
        if (state.screen != Screen.VISIT || state.busy || state.visitId == null) return
        val today = LocalDate.now()
        val previous = state.professionalBook
        val book = key ?: ProfessionalBookKey(ProfessionalRegisterKind.ACTS, today.year,
            previous.volume.takeIf { previous.kind == ProfessionalRegisterKind.ACTS && previous.year == today.year } ?: 1)
        if (book.kind != ProfessionalRegisterKind.ACTS || !book.valid()) return
        state = state.copy(screen = Screen.PROFESSIONAL_REGISTERS, professionalBook = book, notice = null)
    }

    fun openActVisit(entry: ProfessionalEntry) {
        if (state.screen != Screen.PROFESSIONAL_REGISTERS || state.busy || state.visitId != null ||
            entry !in state.register.professionalEntries) return
        val visit = state.register.sessions.firstOrNull { it.id == entry.sessionId } ?: return
        discardProfessionalPdf()
        state = state.copy(screen = Screen.VISIT, visitId = visit.id, selectedClientId = visit.clientId, notice = null)
    }

    fun selectProfessionalBook(key: ProfessionalBookKey) {
        if (state.screen != Screen.PROFESSIONAL_REGISTERS || state.busy || !key.valid()) return
        if (state.visitId != null && key.kind != ProfessionalRegisterKind.ACTS) return
        discardProfessionalPdf()
        state = state.copy(professionalBook = key, notice = null)
    }

    fun addProfessionalEntry(entry: ProfessionalEntry) {
        if (state.screen != Screen.PROFESSIONAL_REGISTERS || state.busy || entry.key != state.professionalBook || !entry.valid()) return
        if (entry.corrections.isNotEmpty() || entry.sessionId != state.visitId) return
        accessRegister(Screen.PROFESSIONAL_REGISTERS, change = { current ->
            val entries = current.professionalEntries
            val sameEntry = entries.firstOrNull { it.id == entry.id }
            if (sameEntry == entry) current else {
                val updated = entries + entry
                if (!updated.validProfessionalEntries()) throw ProfessionalRegisterConflict()
                current.copy(professionalEntries = updated).also {
                    if (!it.hasValidProfessionalLinks()) throw ProfessionalRegisterConflict()
                }
            }
        }) { register ->
            state.copy(register = register, busy = false, notice = "Poziția nr. ${entry.number} a fost salvată.")
        }
    }

    fun correctProfessionalEntry(entry: ProfessionalEntry, correction: ProfessionalCorrection) {
        if (state.screen != Screen.PROFESSIONAL_REGISTERS || state.busy || entry.key != state.professionalBook) return
        val updated = entry.copy(corrections = entry.corrections + correction)
        if (!updated.valid()) return
        accessRegister(Screen.PROFESSIONAL_REGISTERS, change = { current ->
            val saved = current.professionalEntries.firstOrNull { it.id == entry.id }
            when (saved) {
                updated -> current
                entry -> current.copy(professionalEntries = current.professionalEntries.map {
                    if (it.id == entry.id) updated else it
                })
                else -> throw ProfessionalCorrectionConflict()
            }
        }) { register ->
            state.copy(register = register, busy = false, notice = "Rectificarea poziției nr. ${entry.number} a fost salvată.")
        }
    }

    fun requestProfessionalPdf(format: ProfessionalPdfFormat, openPicker: (String) -> Unit) {
        if (state.screen != Screen.PROFESSIONAL_REGISTERS || state.busy || professionalPdfRequest != null) return
        if (state.visitId != null) return
        val key = state.professionalBook
        if (state.register.professionalEntries.none { it.key == key }) return
        professionalPdfRequest = key to format
        openPicker("${format.filePrefix}-${key.kind.name.lowercase()}-${key.year}-${key.volume}.pdf")
    }

    fun professionalPdfDocumentSelected(uri: Uri?) {
        val (_, format) = professionalPdfRequest ?: return
        if (uri == null) discardProfessionalPdf() else {
            professionalPdfUri = uri
            state = state.copy(professionalExportFormat = format)
        }
    }

    fun discardProfessionalPdf() {
        professionalPdfUri = null
        professionalPdfRequest = null
        state = state.copy(professionalExportFormat = null)
    }

    fun exportProfessionalPdf() {
        if (state.screen != Screen.PROFESSIONAL_REGISTERS || state.busy) return
        val uri = professionalPdfUri ?: return
        val (key, format) = professionalPdfRequest ?: return
        val writer = writeProfessionalPdf ?: return
        discardProfessionalPdf()
        withStorage(Screen.PROFESSIONAL_REGISTERS, operation = {
            val register = checkNotNull(storage).read()
            val rows = register.professionalEntries.filter { it.key == key }
            try {
                writer(uri, rows, format)
            } catch (failure: Exception) {
                throw ProfessionalPdfFailure(failure)
            }
            register
        }) { register ->
            val notice = when (format) {
                ProfessionalPdfFormat.EXTRACT -> "PDF-ul de probă a fost salvat."
                ProfessionalPdfFormat.PRINT_PROOF -> "Proba pentru tipar a fost salvată."
            }
            state.copy(register = register, busy = false, notice = notice)
        }
    }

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
        if (state.screen == Screen.PROFESSIONAL_REGISTERS && state.visitId != null) {
            state = state.copy(screen = Screen.VISIT, notice = null)
            return
        }
        if (state.screen == Screen.VISIT && (state.pendingAttachment != null || importUri != null || state.selectedAttachment != null)) {
            clearBoya()
        } else if (state.screen in setOf(Screen.NOTES, Screen.VISIT, Screen.PROGRESS, Screen.SLEEP_HISTORY, Screen.PROFESSIONAL_REGISTERS)) {
            discardProfessionalPdf()
            val destination = if (state.screen == Screen.SLEEP_HISTORY) sleepHistoryReturn else Screen.CABINET
            state = state.copy(screen = destination, visitId = null, notice = null)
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
        if (close && state.attachmentOpen) {
            clearBoya()
            return
        }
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
        if (state.screen !in attachmentScreens && protectedScreen !in attachmentScreens) return
        importUri = uri
        state = state.copy(pendingImportKind = kind, pendingAttachment = null, notice = null)
    }

    fun previewBoya() {
        val uri = importUri ?: return
        val kind = state.pendingImportKind ?: return
        val screen = state.screen
        val visitId = state.visitId.takeIf { screen == Screen.VISIT }
        val noteId = state.note?.id.takeIf { screen == Screen.NOTE }
        val reader = readBoya ?: return
        if ((visitId == null && noteId == null) || state.busy) return
        val request = accessGeneration
        state = state.copy(busy = true, notice = null)
        viewModelScope.launch {
            try {
                val source = withContext(Dispatchers.IO) { reader(uri) }
                if (request != accessGeneration) return@launch
                val preview = BoyaAttachment(UUID.randomUUID().toString(), visitId, kind, source, System.currentTimeMillis(), noteId)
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
        val screen = state.screen
        if (state.busy || !belongsToAttachmentScreen(attachment)) return
        val updatedNote = state.note.takeIf { screen == Screen.NOTE }?.let {
            it.copy(title = it.title.ifBlank { attachment.kind.label }, modifiedAt = System.currentTimeMillis())
        }
        val duplicate = state.register.attachments.any(attachment::sameContent)
        accessRegister(screen, change = { register ->
            val target = if (updatedNote == null) register else {
                require(updatedNote.sessionId == null || register.sessions.any { it.id == updatedNote.sessionId })
                register.copy(notes = register.notes.filterNot { it.id == updatedNote.id } + updatedNote)
            }
            BoyaTranscript.attach(target, attachment)
        }) { register ->
            importUri = null
            if (updatedNote != null) draft = updatedNote
            val message = if (screen == Screen.NOTE) {
                if (duplicate) "Fișierul este deja atașat acestei notițe." else "Fișierul a fost atașat notiței."
            } else {
                if (duplicate) "Fișierul este deja atașat acestei ședințe." else "Fișierul a fost atașat ședinței."
            }
            state.copy(register = register, pendingAttachment = null, pendingImportKind = null,
                note = updatedNote ?: state.note, noteDirty = false, busy = false, notice = message)
        }
    }

    fun showBoya(id: String) {
        if (state.busy) return
        val attachment = state.register.attachments.firstOrNull { it.id == id && belongsToAttachmentScreen(it) } ?: return
        state = state.copy(selectedAttachment = attachment, notice = null)
    }

    fun clearBoya() {
        if (state.screen !in attachmentScreens || state.busy) return
        importUri = null
        state = state.copy(pendingAttachment = null, pendingImportKind = null, selectedAttachment = null, notice = null)
    }

    private fun belongsToAttachmentScreen(attachment: BoyaAttachment) = when (state.screen) {
        Screen.NOTE -> attachment.noteId != null && attachment.noteId == state.note?.id
        Screen.VISIT -> attachment.sessionId != null && attachment.sessionId == state.visitId
        else -> false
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
        if (state.screen == Screen.HOME) {
            protect(Screen.CABINET)
        }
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
        beginRegisteredVisit(client)
    }

    fun openProgress() {
        if (state.screen == Screen.CABINET && !state.busy && state.selectedClient != null) {
            state = state.copy(screen = Screen.PROGRESS, notice = null)
        }
    }

    fun openSleepHistory() {
        if (state.screen in setOf(Screen.CABINET, Screen.PROGRESS) && !state.busy && state.selectedClient != null) {
            sleepHistoryReturn = state.screen
            state = state.copy(screen = Screen.SLEEP_HISTORY, notice = null)
        }
    }

    fun prepareFollowUp(reference: StepReference) {
        if (state.screen != Screen.PROGRESS || state.busy) return
        val client = state.selectedClient ?: return
        val step = state.register.plannedSteps(client.id).firstOrNull { it.reference == reference } ?: return
        beginRegisteredVisit(client, step)
    }

    private fun beginRegisteredVisit(client: Client, step: PlannedStep? = null) {
        activeVisit = SessionEntry(UUID.randomUUID().toString(), client.id, System.currentTimeMillis())
        state = SessionState(screen = Screen.PREVIEW, registeredVisit = true,
            sharedStep = step?.text, followUp = step?.let { StepFollowUp(it.reference) })
    }

    fun finishRegisteredVisit(
        saveCheckIn: Boolean, saveWorksheets: Set<WorksheetKind> = emptySet(), saveFollowUp: Boolean = false,
        saveSleepMornings: Set<LocalDate> = emptySet()
    ) {
        if (state.screen != Screen.REVIEW || state.busy) return
        val visit = activeVisit ?: return
        val entry = visit.copy(
            checkIn = state.checkIn.takeIf { saveCheckIn && it.hasAnswers }?.withObservationDate(LocalDate.now()),
            worksheets = state.worksheets.values.filter { it.kind in saveWorksheets && it.valid() },
            followUp = state.followUp?.takeIf { saveFollowUp && it.valid() },
            sleepLogs = state.sleepLogs.values.filter { it.morning in saveSleepMornings && it.valid() }
        )
        accessRegister(Screen.REVIEW, change = { current ->
            require(current.clients.any { it.id == entry.clientId })
            entry.followUp?.let { require(current.mayFollowUp(entry.clientId, it.step, entry.id)) }
            if (current.sessions.any { it.id == entry.id }) current else current.copy(sessions = current.sessions + entry)
        }) { register ->
            activeVisit = null
            SessionState(screen = Screen.CABINET, register = register, selectedClientId = entry.clientId)
        }
    }

    fun openCatalog() {
        if (state.screen == Screen.HOME) state = state.copy(screen = Screen.CATALOG)
    }

    fun startSession() {
        if (state.screen in setOf(Screen.HOME, Screen.CATALOG) && !state.registeredVisit) {
            state = state.copy(screen = Screen.PREVIEW, demo = true)
        }
    }

    fun showClient() {
        if (state.screen == Screen.PREVIEW) {
            state = state.copy(screen = if (state.registeredVisit) Screen.CATALOG else Screen.CLIENT)
        }
    }

    fun openCheckIn() {
        if (state.screen == Screen.ACTIVITIES && state.checkIn.hasAnswers) {
            state = state.copy(screen = Screen.CLIENT, resumedFromActivities = true)
            return
        }
        if (state.screen != Screen.CATALOG) return
        if (state.registeredVisit) state = state.copy(screen = Screen.CLIENT) else startSession()
    }

    fun openActivities() {
        if (state.screen == Screen.CATALOG && (state.registeredVisit || state.hasActivityDrafts)) {
            state = state.copy(screen = Screen.ACTIVITIES)
        }
    }

    fun resumeSleepLog(morning: LocalDate) {
        if (state.screen != Screen.ACTIVITIES || morning !in state.sleepLogs) return
        state = state.copy(screen = Screen.SLEEP, sleepMorning = morning, resumedFromActivities = true,
            demo = !state.registeredVisit)
    }

    fun openWorksheetList() {
        if (state.screen == Screen.CATALOG) state = state.copy(screen = Screen.WORKSHEET_LIST)
    }

    fun openWorksheet(kind: WorksheetKind) {
        if (state.screen == Screen.ACTIVITIES) {
            val saved = state.worksheets[kind] ?: return
            if (!saved.hasContent) return
            state = state.copy(problem = saved.problem, allTools = saved.problem == null, resumedFromActivities = true)
        }
        if (state.screen in setOf(Screen.CATALOG, Screen.WORKSHEET_LIST, Screen.ACTIVITIES)) {
            state = state.copy(activeWorksheet = kind, demo = !state.registeredVisit)
            if (kind.guidance != null && state.registeredVisit) protect(Screen.GUIDED_INTRO)
            else state = state.copy(screen = Screen.WORKSHEET)
        }
    }

    fun openProblem(problem: ProblemClass) {
        if (state.screen == Screen.CATALOG) state = state.copy(problem = problem, allTools = false)
    }

    fun showAllTools() {
        if (state.screen == Screen.CATALOG) state = state.copy(problem = null, allTools = true)
    }

    fun returnToClasses() {
        if (state.screen == Screen.CATALOG) state = state.copy(problem = null, allTools = false)
    }

    fun startGuidedWorksheet() {
        if (state.screen == Screen.GUIDED_INTRO && state.activeWorksheet?.guidance != null) {
            state = state.copy(screen = Screen.WORKSHEET)
        }
    }

    fun cancelGuidedWorksheet() {
        if (state.screen != Screen.GUIDED_INTRO && !(state.screen == Screen.LOCKED && state.guidedLocked)) return
        protectedScreen = null
        authenticationPending = false
        state = state.copy(screen = activityBackDestination(), activeWorksheet = null, guidedLocked = false,
            resumedFromActivities = false)
    }

    fun discardGuidedWorksheet() {
        val kind = state.activeWorksheet ?: return
        if (state.screen == Screen.WORKSHEET && kind.guidance != null) {
            state = state.copy(screen = activityBackDestination(), worksheets = state.worksheets - kind,
                activeWorksheet = null, resumedFromActivities = false)
        }
    }

    fun editWorksheet(kind: WorksheetKind, index: Int, value: String) {
        if (state.screen != Screen.WORKSHEET || state.activeWorksheet != kind) return
        val answer = state.worksheets[kind] ?: WorksheetAnswer(kind, problem = state.problem)
        state = state.copy(worksheets = state.worksheets + (kind to answer.withValue(index, value)))
    }

    fun editGenogram(genogram: Genogram) {
        val kind = WorksheetKind.GENOGRAM
        if (state.screen != Screen.WORKSHEET || state.activeWorksheet != kind || !genogram.valid()) return
        val answer = state.worksheets[kind] ?: WorksheetAnswer(kind, problem = state.problem)
        state = state.copy(worksheets = state.worksheets + (kind to answer.copy(genogram = genogram)))
    }

    fun openFollowUp() {
        if (state.screen in setOf(Screen.CATALOG, Screen.ACTIVITIES) && state.followUp != null) {
            state = state.copy(screen = Screen.FOLLOW_UP, resumedFromActivities = state.screen == Screen.ACTIVITIES)
        }
    }

    fun openSleepLog() {
        if (state.screen == Screen.CATALOG) {
            state = state.copy(screen = Screen.SLEEP, sleepMorning = state.sleepMorning ?: LocalDate.now(), demo = !state.registeredVisit)
        }
    }

    fun chooseSleepMorning(date: LocalDate) {
        if (state.screen == Screen.SLEEP) state = state.copy(sleepMorning = date)
    }

    fun editSleepLog(log: SleepLog) {
        if (state.screen != Screen.SLEEP || state.sleepMorning != log.morning) return
        val updated = when {
            !log.hasContent -> state.sleepLogs - log.morning
            log.valid() -> state.sleepLogs + (log.morning to log)
            else -> return
        }
        state = state.copy(sleepLogs = updated)
    }

    fun openRegulation() {
        if (state.screen in setOf(Screen.CATALOG, Screen.ACTIVITIES)) {
            state = state.copy(screen = Screen.REGULATION, resumedFromActivities = state.screen == Screen.ACTIVITIES)
        }
    }

    fun configureRegulation(exercise: RegulationExercise, seconds: Int) {
        if (state.screen != Screen.REGULATION || state.regulation.runningSince != null || seconds !in setOf(60, 120, 180)) return
        state = state.copy(regulation = RegulationTimer(exercise, seconds))
    }

    fun startRegulation() {
        if (state.screen == Screen.REGULATION) state = state.copy(regulation = state.regulation.start(SystemClock.elapsedRealtime()))
    }

    fun pauseRegulation() {
        if (state.screen == Screen.REGULATION && state.regulation.runningSince != null) {
            state = state.copy(regulation = state.regulation.pause(SystemClock.elapsedRealtime()))
        }
    }

    fun editFollowUp(rating: Int?, reflection: String) {
        val followUp = state.followUp ?: return
        if (state.screen != Screen.FOLLOW_UP || (rating != null && rating !in 0..10) || reflection.length > WorksheetAnswer.MAX_TEXT) return
        state = state.copy(followUp = followUp.copy(rating = rating, reflection = reflection))
    }

    fun returnToTests() {
        if (state.screen in setOf(Screen.ACTIVITIES, Screen.CLIENT, Screen.WORKSHEET_LIST, Screen.WORKSHEET,
                Screen.FOLLOW_UP, Screen.SLEEP, Screen.REGULATION)) {
            pauseRegulation()
            state = state.copy(screen = activityBackDestination(), resumedFromActivities = false)
        }
    }

    private fun activityBackDestination() = if (state.resumedFromActivities) Screen.ACTIVITIES else Screen.CATALOG

    fun openResources(view: ResourceView, tool: FilmTool? = null) {
        if (state.busy) return
        val source = state.screen
        if (source != Screen.CABINET && source != Screen.CATALOG && !(source in resourceSources && state.registeredVisit)) return
        pauseRegulation()
        resourcesReturn = source
        state = state.copy(resourceView = view, resourceTool = tool, resourcesLoaded = false,
            selectedClientId = if (source == Screen.CABINET) state.selectedClientId else activeVisit?.clientId, notice = null)
        if (source == Screen.CABINET) state = state.copy(screen = Screen.RESOURCES)
        else protect(Screen.RESOURCES)
    }

    fun returnFromResources() {
        if (state.screen != Screen.RESOURCES || state.busy) return
        val staysInCabinet = resourcesReturn == Screen.CABINET
        state = state.copy(screen = resourcesReturn, resourcesLoaded = false,
            films = emptyList(), homeworkTemplates = emptyList(), notice = null,
            register = if (staysInCabinet) state.register else Register(),
            selectedClientId = state.selectedClientId.takeIf { staysInCabinet })
    }

    fun loadResources() {
        val library = resources ?: return
        if (state.screen != Screen.RESOURCES || state.busy) return
        val request = accessGeneration
        state = state.copy(busy = true, notice = null)
        viewModelScope.launch {
            try {
                val (templates, catalog) = withContext(Dispatchers.IO) {
                    library.homework() to library.films()
                }
                if (request != accessGeneration) return@launch
                state = state.copy(homeworkTemplates = templates, films = catalog, resourcesLoaded = true, busy = false)
            } catch (failure: CancellationException) {
                throw failure
            } catch (_: Exception) {
                if (request != accessGeneration) return@launch
                val templates = withContext(Dispatchers.IO) { runCatching { library.homework() }.getOrDefault(emptyList()) }
                if (request != accessGeneration) return@launch
                state = state.copy(homeworkTemplates = templates, resourcesLoaded = true, busy = false,
                    notice = "Lista de filme nu a putut fi citită.")
            }
        }
    }

    fun assignHomework(template: HomeworkTemplate, instruction: String) {
        val client = state.selectedClient ?: return
        if (state.screen != Screen.RESOURCES || state.busy || template !in state.homeworkTemplates) return
        val assignment = HomeworkAssignment.fromTemplate(template, client.id, instruction.trim(), System.currentTimeMillis())
        if (!assignment.valid()) return
        accessRegister(Screen.RESOURCES, change = { current ->
            require(current.clients.any { it.id == client.id })
            current.copy(homework = current.homework + assignment)
        }) { register -> state.copy(register = register, busy = false, notice = "Tema a fost salvată pentru client.") }
    }

    fun reviewHomework(id: String, reflection: String) {
        val client = state.selectedClient ?: return
        if (state.screen != Screen.RESOURCES || state.busy || reflection.length > HomeworkAssignment.MAX_TEXT) return
        val now = System.currentTimeMillis()
        accessRegister(Screen.RESOURCES, change = { current ->
            current.copy(homework = current.homework.map { assignment ->
                if (assignment.id == id && assignment.clientId == client.id) {
                    assignment.copy(reflection = reflection.trim(), reviewedAt = maxOf(now, assignment.assignedAt))
                } else assignment
            })
        }) { register -> state.copy(register = register, busy = false, notice = "Revizuirea temei a fost salvată.") }
    }

    fun stopActivity() {
        if (state.screen == Screen.CLIENT && (state.registeredVisit || state.resumedFromActivities)) {
            state = state.copy(screen = activityBackDestination(), checkIn = CheckIn(), resumedFromActivities = false)
        } else {
            endSession()
        }
    }

    fun toggleEmotion(emotion: Emotion) {
        if (state.screen != Screen.CLIENT) return
        val selected = state.checkIn.emotions
        val next = if (emotion in selected) selected - emotion else selected + emotion
        state = state.copy(checkIn = state.checkIn.copy(emotions = next,
            emotionRatings = state.checkIn.emotionRatings.filterKeys { it in next }).withObservationDate(LocalDate.now()))
    }

    fun setCheckInText(customEmotion: String, context: String) {
        if (state.screen == Screen.CLIENT && customEmotion.length <= CheckIn.MAX_EMOTION && context.length <= CheckIn.MAX_CONTEXT) {
            state = state.copy(checkIn = state.checkIn.copy(customEmotion = customEmotion, context = context,
                customRating = state.checkIn.customRating.takeIf { customEmotion.trim() == state.checkIn.customEmotion.trim() })
                .withObservationDate(LocalDate.now()))
        }
    }

    fun setEmotionRating(emotion: Emotion?, value: Int?) {
        if (state.screen == Screen.CLIENT) {
            state = state.copy(checkIn = state.checkIn.withEmotionRating(emotion, value).withObservationDate(LocalDate.now()))
        }
    }

    fun setCheckInDate(date: LocalDate) {
        if (state.screen == Screen.CLIENT || (state.screen == Screen.REVIEW && !state.busy)) {
            state = state.copy(checkIn = state.checkIn.copy(observedOn = date))
        }
    }

    fun requestReview() {
        if (state.screen in setOf(Screen.CLIENT, Screen.WORKSHEET, Screen.FOLLOW_UP, Screen.SLEEP, Screen.REGULATION) ||
            (state.screen in setOf(Screen.CATALOG, Screen.WORKSHEET_LIST) && state.registeredVisit) ||
            (state.screen == Screen.ACTIVITIES && (state.registeredVisit || state.hasActivityDrafts))) {
            pauseRegulation()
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
            Screen.REGULATION -> {
                pauseRegulation()
                if (state.registeredVisit || state.checkIn.hasAnswers || state.worksheets.isNotEmpty() || state.sleepLogs.isNotEmpty()) {
                    protect(Screen.REGULATION)
                }
            }
            Screen.CABINET, Screen.BACKUP, Screen.NOTES, Screen.VISIT, Screen.PROGRESS, Screen.SLEEP_HISTORY,
            Screen.PREVIEW, Screen.CLIENT, Screen.WORKSHEET, Screen.GUIDED_INTRO, Screen.FOLLOW_UP, Screen.SLEEP,
            Screen.RESOURCES, Screen.PROFESSIONAL_REGISTERS, Screen.CLIENT_PROFILE, Screen.CLIENT_FORMS, Screen.REVIEW -> protect(state.screen)
            Screen.CATALOG, Screen.WORKSHEET_LIST, Screen.ACTIVITIES -> {
                if (state.registeredVisit || state.hasActivityDrafts || state.worksheets.isNotEmpty()) protect(state.screen)
            }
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
            if (destination in cabinetWithRegister) {
                accessRegister(destination) { register ->
                    protectedScreen = null
                    val reopened = draft.takeIf { destination == Screen.NOTE }
                    val saved = register.notes.firstOrNull { it.id == reopened?.id }
                    state.copy(screen = destination, register = register, note = reopened, noteDirty = reopened != null && reopened != saved,
                        clientProfile = if (destination == Screen.CLIENT_PROFILE) {
                            profileDraft ?: register.clients.firstOrNull { it.id == state.selectedClientId }
                        } else null,
                        clientForm = formDraft.takeIf { destination == Screen.CLIENT_FORMS },
                        cabinetLocked = false, busy = false, notice = null)
                }
            } else {
                protectedScreen = null
                state = state.copy(screen = destination, guidedLocked = false, notice = null)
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
        discardProfessionalPdf()
        discardClientFormExport()
        profileDraft = null
        formDraft = null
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
            cabinetLocked = destination in cabinetWithRegister || destination == Screen.BACKUP,
            guidedLocked = destination == Screen.GUIDED_INTRO,
            backupMode = state.backupMode.takeUnless { interruptedBackup },
            note = null,
            clientProfile = null,
            confirmProfileClose = false,
            clientForm = null,
            pendingAttachment = null,
            selectedAttachment = null,
            resourcesLoaded = false,
            films = emptyList(),
            homeworkTemplates = emptyList(),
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
                        failure is ClientProfileConflict -> "Fișa a fost modificată între timp. Redeschide fișa pentru a vedea ultima versiune."
                        failure is ProfessionalRegisterConflict -> "Numărul este deja folosit sau datele cărții diferă. Verifică poziția și încearcă din nou."
                        failure is ProfessionalCorrectionConflict -> "Poziția a fost modificată între timp. Redeschide registrul pentru a vedea ultima versiune."
                        failure is ProfessionalPdfFailure -> "PDF-ul nu a putut fi scris. Alege din nou destinația."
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
        val attachmentScreens = setOf(Screen.VISIT, Screen.NOTE)
        val cabinetWithRegister = setOf(Screen.CABINET, Screen.NOTES, Screen.NOTE, Screen.VISIT, Screen.PROGRESS, Screen.SLEEP_HISTORY,
            Screen.RESOURCES, Screen.PROFESSIONAL_REGISTERS, Screen.CLIENT_PROFILE, Screen.CLIENT_FORMS)
        val resourceSources = setOf(Screen.CATALOG, Screen.CLIENT, Screen.WORKSHEET_LIST, Screen.WORKSHEET,
            Screen.GUIDED_INTRO, Screen.SLEEP, Screen.REGULATION, Screen.FOLLOW_UP)
    }
}
