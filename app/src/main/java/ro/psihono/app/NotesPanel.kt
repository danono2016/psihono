package ro.psihono.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import kotlinx.coroutines.delay

@Composable
internal fun NotesPanel(state: SessionState, session: SessionViewModel, chooseBoya: (BoyaKind) -> Unit) {
    var query by remember { mutableStateOf("") }
    val notes = remember(state.register.notes, query) {
        state.register.notes.filter { it.matches(query) }.sortedByDescending { it.modifiedAt }
    }
    PageTitle("Idei și notițe", "Idei independente și notițe legate de ședințe.")
    Action("Notiță nouă", { session.openNote() })
    NoteImportActions { kind ->
        session.openNote()
        chooseBoya(kind)
    }
    OutlinedTextField(
        query, { query = it.take(CabinetNote.MAX_TITLE) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Caută în titlu, text sau etichete") },
        singleLine = true, keyboardOptions = nameKeyboard
    )
    if (notes.isEmpty()) Text(if (query.isBlank()) "Nu există notițe salvate." else "Nicio notiță găsită.")
    notes.forEach { note -> NoteCard(note, state, session) }
    Action("Înapoi la Cabinet", session::returnToCabinet, outlined = true)
}

@Composable
internal fun NoteEditor(state: SessionState, session: SessionViewModel, chooseBoya: (BoyaKind) -> Unit) {
    val note = state.note ?: return
    LaunchedEffect(note, state.noteDirty, state.busy, state.notice) {
        if (state.noteDirty && !state.busy && state.notice == null) {
            delay(700)
            session.saveNote()
        }
    }
    PageTitle(if (note.sessionId == null) "Notiță" else "Notiță de ședință", cabinetDate(note.modifiedAt))
    if (state.notice != null) Text(state.notice)
    if (state.attachmentOpen) {
        AttachmentPreview(state, session, "Atașează la notiță", "Înapoi la notiță")
        return
    }
    OutlinedTextField(note.title, { session.editNote(it.take(CabinetNote.MAX_TITLE), note.body, note.tags) },
        label = { Text("Titlu opțional") }, modifier = Modifier.fillMaxWidth(),
        singleLine = true, keyboardOptions = nameKeyboard, readOnly = state.busy)
    OutlinedTextField(note.body, { session.editNote(note.title, it.take(CabinetNote.MAX_BODY), note.tags) },
        label = { Text("Textul notiței") }, modifier = Modifier.fillMaxWidth(),
        minLines = 5, maxLines = 12, keyboardOptions = nameKeyboard, readOnly = state.busy)
    OutlinedTextField(note.tags, { session.editNote(note.title, note.body, it.take(CabinetNote.MAX_TAGS)) },
        label = { Text("Etichete separate prin virgulă") }, modifier = Modifier.fillMaxWidth(),
        singleLine = true, keyboardOptions = nameKeyboard, readOnly = state.busy)
    when {
        state.busy -> Text("Se salvează…")
        state.noteDirty -> Text("Salvare automată în curs…")
        state.register.notes.any { it.id == note.id } -> Text("Salvată în Cabinet.")
    }
    Heading("Fișiere și surse")
    NoteImportActions(!state.busy, chooseBoya)
    state.register.attachments.filter { it.noteId == note.id }.sortedByDescending { it.importedAt }.forEach { file ->
        Action("Deschide ${file.kind.label.replaceFirstChar { it.lowercase() }}", { session.showBoya(file.id) },
            outlined = true, enabled = !state.busy)
    }
    Action("Salvează și închide", { session.saveNote(close = true) }, enabled = !state.busy)
}

@Composable
private fun NoteImportActions(enabled: Boolean = true, choose: (BoyaKind) -> Unit) {
    Action("Importă text (.txt)", { choose(BoyaKind.TEXT) }, outlined = true, enabled = enabled)
    Action("Importă transcrierea BOYA (.txt)", { choose(BoyaKind.TRANSCRIPT) }, outlined = true, enabled = enabled)
    Action("Importă harta mentală BOYA (.md)", { choose(BoyaKind.MIND_MAP) }, outlined = true, enabled = enabled)
}

@Composable
private fun NoteCard(note: CabinetNote, state: SessionState, session: SessionViewModel) {
    ContentCard {
        Heading(note.heading)
        val visit = state.register.sessions.firstOrNull { it.id == note.sessionId }
        if (visit != null) {
            val client = state.register.clients.firstOrNull { it.id == visit.clientId }
            Text("${client?.name.orEmpty()} · ${cabinetDate(visit.startedAt)}")
        }
        if (note.body.isNotBlank()) Text(note.body.take(200))
        if (note.tags.isNotBlank()) Text(note.tags)
        Action("Deschide notița", { session.openNote(note.id) }, outlined = true)
    }
}

@Composable
internal fun VisitPanel(state: SessionState, session: SessionViewModel, chooseBoya: (BoyaKind) -> Unit) {
    val visit = state.register.sessions.firstOrNull { it.id == state.visitId } ?: return
    val client = state.register.clients.firstOrNull { it.id == visit.clientId } ?: return
    PageTitle("Ședință", "${client.name} · ${cabinetDate(visit.startedAt)}")
    state.notice?.let { Text(it) }
    if (state.busy) Text("Se procesează…")

    if (state.attachmentOpen) {
        AttachmentPreview(state, session, "Atașează la această ședință", "Înapoi la ședință")
        return
    }

    ContentCard {
        Heading("Acte profesionale")
        Action("Pregătește act pentru ședință", { session.openActsForVisit() }, enabled = !state.busy)
        val actCounts = state.register.professionalEntries.filter { it.sessionId == visit.id }.groupingBy { it.key }.eachCount()
        actCounts.keys.sortedWith(compareByDescending(ProfessionalBookKey::year).thenByDescending(ProfessionalBookKey::volume))
            .forEach { book ->
                val count = when (val size = actCounts.getValue(book)) {
                    1 -> "1 poziție"
                    else -> "$size poziții"
                }
                Action("Cartea ${book.volume}/${book.year} · $count", { session.openActsForVisit(book) },
                    outlined = true, enabled = !state.busy)
            }
    }

    visit.checkIn?.let { ContentCard { CheckInSummary(it, visit.observationDate()) } }
    visit.worksheets.forEach { answer -> ContentCard { WorksheetSummary(answer) } }
    visit.sleepLogs.sortedByDescending(SleepLog::morning).forEach { log -> ContentCard { SleepSummary(log) } }
    visit.followUp?.let { followUp ->
        ContentCard {
            Heading("Evoluție · Pasul revizuit")
            state.register.plannedSteps(client.id).firstOrNull { it.reference == followUp.step }?.let { Text(it.text) }
            FollowUpSummary(followUp)
        }
    }

    Heading("BOYA")
    Action("Importă transcrierea BOYA (.txt)", { chooseBoya(BoyaKind.TRANSCRIPT) }, enabled = !state.busy)
    Action("Importă harta mentală BOYA (.md)", { chooseBoya(BoyaKind.MIND_MAP) }, outlined = true, enabled = !state.busy)
    state.register.attachments.filter { it.sessionId == visit.id }.sortedByDescending { it.importedAt }.forEach { file ->
        ContentCard {
            Heading(file.kind.label)
            Text(cabinetDate(file.importedAt))
            Action("Deschide ${file.kind.label.lowercase()}", { session.showBoya(file.id) }, outlined = true)
        }
    }
    Heading("Notițele ședinței")
    Action("Adaugă notiță de ședință", { session.openNote() }, enabled = !state.busy)
    state.register.notes.filter { it.sessionId == visit.id }.sortedByDescending { it.modifiedAt }.forEach {
        NoteCard(it, state, session)
    }
    Action("Înapoi la Cabinet", session::returnToCabinet, outlined = true, enabled = !state.busy)
}

@Composable
private fun AttachmentPreview(state: SessionState, session: SessionViewModel, confirm: String, back: String) {
    val attachment = state.pendingAttachment ?: state.selectedAttachment
    if (attachment != null) {
        BoyaContent(attachment)
        if (state.pendingAttachment != null) Action(confirm, session::confirmBoya, enabled = !state.busy)
        Action(back, session::clearBoya, outlined = true, enabled = !state.busy)
        return
    }
    val kind = state.pendingImportKind ?: return
    Text("Fișier ${kind.format} ales pentru ${kind.label.lowercase()}. Verifică textul înainte de atașare.")
    Action("Previzualizează fișierul", session::previewBoya, enabled = !state.busy)
    Action("Anulează importul", session::clearBoya, outlined = true, enabled = !state.busy)
}

@Composable
private fun BoyaContent(attachment: BoyaAttachment) {
    var original by remember(attachment.id) { mutableStateOf(false) }
    val turns = remember(attachment.id) {
        if (attachment.kind == BoyaKind.TRANSCRIPT) BoyaTranscript.turns(attachment.source) else emptyList()
    }
    val pages = remember(attachment.id, original) {
        val content = if (original || turns.isEmpty()) attachment.source.removePrefix("\uFEFF")
            else turns.joinToString("\n\n") { "${it.speaker} · ${it.time}\n${it.text}" }
        displayPages(content)
    }
    var page by remember(attachment.id, original) { mutableStateOf(0) }
    Heading(attachment.kind.label)
    if (attachment.kind == BoyaKind.MIND_MAP) Text("Schiță Markdown generată de BOYA.")
    if (turns.isNotEmpty()) {
        Action(if (original) "Vezi intervențiile" else "Vezi textul original", { original = !original }, outlined = true)
    }
    ContentCard { Text(pages[page], fontFamily = if (attachment.kind == BoyaKind.MIND_MAP) FontFamily.Monospace else null) }
    if (pages.size > 1) {
        Text("Pagina ${page + 1} din ${pages.size}")
        Action("Pagina următoare", { page++ }, outlined = true, enabled = page + 1 < pages.size)
        Action("Pagina anterioară", { page-- }, outlined = true, enabled = page > 0)
    }
}

private fun displayPages(text: String): List<String> = buildList {
    var from = 0
    while (text.length - from > 6000) {
        var to = from + 6000
        val lineEnd = text.lastIndexOf('\n', to - 1)
        if (lineEnd >= from + 3000) to = lineEnd + 1
        if (text[to - 1].isHighSurrogate()) to--
        add(text.substring(from, to))
        from = to
    }
    add(text.substring(from))
}
