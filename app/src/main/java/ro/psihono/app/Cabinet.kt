package ro.psihono.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun Cabinet(state: SessionState, session: SessionViewModel) {
    var query by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    val selected = state.selectedClient
    val clients = state.register.clients.filter { it.name.contains(query.trim(), ignoreCase = true) }
        .sortedBy { it.name.lowercase(Locale.ROOT) }
    LaunchedEffect(state.register.clients.size) { newName = "" }

    StudioHeader("Cabinet", "Versiune de test. Folosește date fictive.")
    state.notice?.let { Text(it) }
    if (state.busy) Text("Se salvează…")
    val sections = listOf<Triple<String, StudioGlyph, () -> Unit>>(
        Triple("Idei și notițe", StudioGlyph.Pencil, session::openNotes),
        Triple("Filmotecă", StudioGlyph.Film) { session.openResources(ResourceView.FILMS) },
        Triple("Teme pentru acasă", StudioGlyph.Clipboard) { session.openResources(ResourceView.HOMEWORK) },
        Triple("Registre profesionale", StudioGlyph.Folder, session::openProfessionalRegisters),
        Triple("Backup și restaurare", StudioGlyph.Shield, session::openBackup)
    )
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 540.dp) 3 else 2
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            sections.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { (label, glyph, action) ->
                        StudioTile(label, glyph, action, Modifier.weight(1f), enabled = !state.busy, compact = true)
                    }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    ContentCard {
        Heading("Clienți")
        OutlinedTextField(
            value = query,
            onValueChange = { query = it.take(120) },
            label = { Text("Caută după nume") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = nameKeyboard
        )
        if (clients.isEmpty()) Text(if (query.isBlank()) "Adaugă primul client de test." else "Niciun rezultat.")
        clients.forEach { client ->
            Action(
                client.name,
                { session.selectClient(client.id) },
                outlined = client.id != selected?.id,
                enabled = !state.busy
            )
        }
    }
    if (selected != null) {
        ContentCard {
            Heading(selected.name)
            Action("Fișa clientului", session::openClientProfile, outlined = true, enabled = !state.busy)
            Action("Formulare client", session::openClientForms, outlined = true, enabled = !state.busy)
            Action("Pregătește ședința", session::prepareRegisteredVisit, enabled = !state.busy)
            Action("Evoluție", session::openProgress, outlined = true, enabled = !state.busy)
            Heading("Istoricul ședințelor")
            val entries = state.register.history(selected.id)
            if (entries.isEmpty()) Text("Nicio ședință încheiată.")
            entries.forEach { entry ->
                Text(cabinetDate(entry.startedAt))
                entry.checkIn?.let { checkIn ->
                    val emotions = checkIn.emotionLabels()
                    if (emotions.isNotEmpty()) Text(emotions.joinToString(", "))
                    checkIn.intensity?.let { Text("Scor general anterior ($it din 10)") }
                }
                Action("Deschide ședința", { session.openVisit(entry.id) }, outlined = true, enabled = !state.busy)
            }
        }
    }
    ContentCard {
        Heading("Client nou")
        OutlinedTextField(
            value = newName,
            onValueChange = { newName = it.take(120) },
            label = { Text("Nume și prenume") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = nameKeyboard,
            enabled = !state.busy
        )
        val nameInput = newName.trim()
        Action("Adaugă client", { session.addClient(nameInput) }, enabled = nameInput.isNotEmpty() && !state.busy)
    }
    Action("Închide Cabinet", session::endSession, outlined = true, enabled = !state.busy)
}

private val sessionDate = DateTimeFormatter.ofPattern("dd MMMM yyyy · HH:mm", Locale.forLanguageTag("ro-RO"))
internal fun cabinetDate(millis: Long): String = sessionDate.format(Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()))
internal val nameKeyboard = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
