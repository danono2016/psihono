package ro.psihono.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import java.util.UUID

@Composable
internal fun ProfessionalRegisters(state: SessionState, session: SessionViewModel, choosePdf: (String) -> Unit) {
    val book = state.professionalBook
    val rows = state.register.professionalEntries.filter { it.key == book }.sortedByDescending { it.number }
    val visit = state.register.sessions.firstOrNull { it.id == state.visitId }
    val client = state.register.clients.firstOrNull { it.id == visit?.clientId }
    val visibleRows = if (visit == null) rows else rows.filter { it.sessionId == visit.id }
    var year by remember(book) { mutableStateOf(book.year.toString()) }
    var volume by remember(book) { mutableStateOf(book.volume.toString()) }
    var editorId by remember(book) { mutableStateOf<String?>(null) }
    var expandedId by remember(book) { mutableStateOf<String?>(null) }
    var correctionId by remember(book) { mutableStateOf<String?>(null) }
    LaunchedEffect(rows, editorId, correctionId) {
        if (rows.any { it.id == editorId }) editorId = null
        if (rows.any { row -> row.corrections.any { it.id == correctionId } }) correctionId = null
    }

    PageTitle("Registre profesionale", "Versiune de test. Folosește date fictive.")
    Action(if (visit == null) "Înapoi la Cabinet" else "Înapoi la ședință",
        session::returnToCabinet, outlined = true, enabled = !state.busy)
    if (visit != null && client != null) {
        ContentCard {
            Heading("Acte pentru această ședință")
            Text("${client.name} · ${cabinetDate(visit.startedAt)}")
        }
    }
    state.notice?.let { Text(it) }
    if (state.busy) Text("Se lucrează…")
    if (state.professionalExportReady) {
        ContentCard {
            Heading("Destinație aleasă")
            val forPrint = state.professionalExportFormat == ProfessionalPdfFormat.PRINT_PROOF
            if (forPrint) Text("Proba include coperta, paginile numerotate și modelul de certificare.")
            Text("PDF-ul include pozițiile din cartea selectată. Fișierul PDF rezultat poate fi citit fără deblocarea Cabinetului.")
            Action(if (forPrint) "Salvează proba pentru tipar" else "Salvează PDF-ul de probă",
                session::exportProfessionalPdf, enabled = !state.busy)
            Action("Renunță la export", session::discardProfessionalPdf, outlined = true, enabled = !state.busy)
        }
    }
    val canSwitch = !state.busy && !state.professionalExportReady && editorId == null && correctionId == null
    ContentCard {
        Heading(if (visit == null) "Alege registrul" else "Alege cartea de acte profesionale")
        if (visit == null) {
            ProfessionalRegisterKind.entries.forEach { kind ->
                Action(kind.title, { session.selectProfessionalBook(book.copy(kind = kind)) },
                    outlined = kind != book.kind, enabled = canSwitch)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RegistryField(year, { year = it }, "An", 4, canSwitch, modifier = Modifier.weight(1f), numeric = true)
            RegistryField(volume, { volume = it }, "Cartea nr.", 4, canSwitch, modifier = Modifier.weight(1f), numeric = true)
        }
        val candidate = book.copy(year = year.toIntOrNull() ?: 0, volume = volume.toIntOrNull() ?: 0)
        Action("Deschide cartea", { session.selectProfessionalBook(candidate) }, outlined = true,
            enabled = canSwitch && candidate.valid() && candidate != book)
    }
    ContentCard {
        Heading("${book.kind.title} · Cartea ${book.volume}/${book.year}")
        rows.firstOrNull()?.let { Text("${it.holder} · deschisă la ${it.openedOn}") }
        if (visit == null) {
            Text(if (rows.isEmpty()) "Cartea este goală." else "Poziții înregistrate: ${rows.size}")
        } else {
            Text(if (visibleRows.isEmpty()) "Ședința nu are poziții în această carte." else "Poziții pentru ședință: ${visibleRows.size}")
        }
        Action(if (visit == null) "Adaugă poziție" else "Adaugă act pentru ședință",
            { editorId = UUID.randomUUID().toString() }, enabled = canSwitch)
        if (visit == null) {
            Action("Alege destinația PDF", { session.requestProfessionalPdf(ProfessionalPdfFormat.EXTRACT, choosePdf) }, outlined = true,
                enabled = canSwitch && rows.isNotEmpty())
            Action("Probă pentru tipar", { session.requestProfessionalPdf(ProfessionalPdfFormat.PRINT_PROOF, choosePdf) }, outlined = true,
                enabled = canSwitch && rows.isNotEmpty())
        }
    }

    editorId?.let { id ->
        ProfessionalEntryEditor(id, book, rows, state.busy, visit = visit, beneficiary = client?.name,
            save = session::addProfessionalEntry) { editorId = null }
    }
    visibleRows.forEach { entry ->
        ContentCard {
            val current = entry.current
            val label = "Nr. ${entry.number} · ${current.date} ${current.time ?: ""}".trim()
            Heading(label)
            Text(current.values.first())
            if (entry.corrections.isNotEmpty()) Text("Poziție rectificată")
            val expanded = expandedId == entry.id
            Action(if (expanded) "Ascunde poziția" else "Vezi poziția", { expandedId = if (expanded) null else entry.id },
                outlined = true, enabled = !state.busy && correctionId == null)
            if (expanded && correctionId == null) {
                if (entry.corrections.isNotEmpty()) Heading("Date curente")
                EntryDetails(book.kind, current)
                if (entry.corrections.isNotEmpty()) {
                    Heading("Istoricul rectificărilor")
                    entry.corrections.asReversed().forEachIndexed { index, correction ->
                        Heading("Rectificarea ${entry.corrections.size - index} · ${cabinetDate(correction.recordedAt)}")
                        Text("Motiv: ${correction.reason}")
                        if (index != 0) EntryDetails(book.kind, correction.details)
                    }
                    Heading("Poziția inițială")
                    EntryDetails(book.kind, entry.original)
                }
                Action("Rectifică poziția", { correctionId = UUID.randomUUID().toString() }, outlined = true, enabled = canSwitch)
                if (visit == null && entry.sessionId != null) {
                    Action("Deschide ședința asociată", { session.openActVisit(entry) }, outlined = true, enabled = canSwitch)
                }
            }
        }
        val revisionId = correctionId
        if (expandedId == entry.id && revisionId != null) {
            ProfessionalEntryEditor(revisionId, book, rows, state.busy, rectifying = entry,
                saveCorrection = { session.correctProfessionalEntry(entry, it) }) { correctionId = null }
        }
    }
}

@Composable
private fun EntryDetails(kind: ProfessionalRegisterKind, details: ProfessionalDetails) {
    Text("Data și ora înregistrării: ${details.date} ${details.time ?: ""}".trimEnd())
    kind.columns.zip(details.values).forEach { (field, value) ->
        if (value.isNotEmpty()) Text("${field.label} · $value")
    }
}

@Composable
private fun ProfessionalEntryEditor(id: String, book: ProfessionalBookKey, rows: List<ProfessionalEntry>, busy: Boolean,
                                    visit: SessionEntry? = null,
                                    beneficiary: String? = null,
                                    rectifying: ProfessionalEntry? = null,
                                    save: ((ProfessionalEntry) -> Unit)? = null,
                                    saveCorrection: ((ProfessionalCorrection) -> Unit)? = null,
                                    close: () -> Unit) {
    val previous = rows.firstOrNull()
    val today = LocalDate.now()
    val defaultDate = when {
        today.year == book.year -> today.toString()
        visit != null -> ""
        else -> LocalDate.of(book.year, 1, 1).toString()
    }
    var holder by remember(id) { mutableStateOf(previous?.holder.orEmpty()) }
    var opened by remember(id) { mutableStateOf(previous?.openedOn?.toString() ?: defaultDate) }
    var number by remember(id) { mutableStateOf(((previous?.number ?: 0) + 1).toString()) }
    val current = rectifying?.current
    var date by remember(id) { mutableStateOf(current?.date?.toString() ?: defaultDate) }
    val hasTime = book.kind == ProfessionalRegisterKind.ACTS
    var time by remember(id) { mutableStateOf((current?.time ?: LocalTime.now().truncatedTo(ChronoUnit.MINUTES)).toString()) }
    var values by remember(id) { mutableStateOf(current?.values ?: List(book.kind.columns.size) { index ->
        if (index == 0) beneficiary.orEmpty() else ""
    }) }
    var reason by remember(id) { mutableStateOf("") }
    val openedOn = runCatching { LocalDate.parse(opened) }.getOrNull()
    val entryDate = runCatching { LocalDate.parse(date) }.getOrNull()
    val entryTime = if (hasTime) runCatching { LocalTime.parse(time) }.getOrNull() else null
    val entry = if (openedOn != null && entryDate != null) {
        ProfessionalEntry(id, book, holder.trim(), openedOn, number.toIntOrNull() ?: 0, entryDate, entryTime,
            values.map(String::trim), sessionId = visit?.id ?: rectifying?.sessionId)
    } else null
    val details = entry?.original
    ContentCard {
        Heading(if (rectifying == null) "Poziție nouă" else "Rectifică poziția nr. ${rectifying.number}")
        if (visit != null) Text("Verifică numele preluat și completează data de înregistrare a actului.")
        if (previous == null) {
            RegistryField(holder, { holder = it }, book.kind.holderLabel, 160, !busy)
            RegistryField(opened, { opened = it }, "Data deschiderii (AAAA-LL-ZZ)", 10, !busy)
        }
        if (rectifying == null) RegistryField(number, { number = it }, "Număr de înregistrare", 6, !busy, numeric = true)
        RegistryField(date, { date = it }, "Data înregistrării (AAAA-LL-ZZ)", 10, !busy)
        if (hasTime) RegistryField(time, { time = it }, "Ora înregistrării (HH:MM)", 5, !busy)
        book.kind.columns.forEachIndexed { index, field ->
            if (hasTime && index == ProfessionalEntry.SIGNATURE_INDEX) {
                Text("Semnătura beneficiarului se poate consemna pe hârtie.")
            } else {
                RegistryField(values[index], { value ->
                    values = values.toMutableList().apply { set(index, value) }
                }, field.label + if (field.required) " *" else "", ProfessionalEntry.MAX_FIELD, !busy, multiline = true)
            }
        }
        if (rectifying == null) {
            Text("Câmpurile marcate cu * sunt obligatorii. Poziția salvată rămâne în registru.")
            val unique = rows.none { it.number == entry?.number }
            if (!unique) Text("Numărul de înregistrare este deja folosit în această carte.")
            Action("Salvează poziția", { entry?.let { save?.invoke(it) } }, enabled = !busy && unique && entry?.valid() == true)
            Action("Renunță la poziție", close, outlined = true, enabled = !busy)
        } else {
            RegistryField(reason, { reason = it }, "Motivul rectificării *", ProfessionalCorrection.MAX_REASON, !busy, multiline = true)
            val valid = details != null && rectifying.validDetails(details) && details != current && reason.isNotBlank()
            Action("Salvează rectificarea", {
                details?.let { saveCorrection?.invoke(ProfessionalCorrection(id, System.currentTimeMillis(), reason.trim(), it)) }
            }, enabled = !busy && valid)
            Action("Renunță la rectificare", close, outlined = true, enabled = !busy)
        }
    }
}

@Composable
private fun RegistryField(value: String, update: (String) -> Unit, label: String, limit: Int, enabled: Boolean,
                          modifier: Modifier = Modifier, numeric: Boolean = false, multiline: Boolean = false) {
    OutlinedTextField(value, { text -> update(text.take(limit)) }, modifier = modifier.fillMaxWidth(), label = { Text(label) },
        singleLine = !multiline, maxLines = if (multiline) 4 else 1, enabled = enabled,
        keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.Number) else nameKeyboard)
}
