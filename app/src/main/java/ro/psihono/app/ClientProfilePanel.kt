package ro.psihono.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ClientProfilePanel(state: SessionState, session: SessionViewModel) {
    val client = state.clientProfile ?: return
    val saved = state.selectedClient
    var showInterview by rememberSaveable(client.id) { mutableStateOf(false) }
    val editable = !state.busy
    StudioHeader("Fișa clientului", saved?.name.orEmpty())
    state.notice?.let { Text(it) }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = !showInterview, onClick = { showInterview = false },
            label = { Text("Date de identificare") })
        FilterChip(selected = showInterview, onClick = { showInterview = true },
            label = { Text("Interviu inițial") })
    }

    ContentCard {
        if (showInterview) {
            val interview = client.initialInterview ?: InitialInterview(LocalDate.now())
            ObservationDateField(interview.date, {
                session.editClientProfile(client.copy(initialInterview = interview.copy(date = it)))
            }, enabled = editable, label = "Data interviului", pickerTitle = "Alege data interviului")
            Text("Întrebări orientative. Notează ce este relevant pentru prima întâlnire.")
            InterviewTopic.entries.forEach { topic ->
                ProfileText(topic.question, interview.answers[topic].orEmpty(), InitialInterview.ANSWER_LIMIT, editable,
                    lines = 2, onEdit = { text ->
                        session.editClientProfile(client.copy(initialInterview = interview.withAnswer(topic, text)))
                    })
            }
        } else {
            val identification = client.identification ?: ClientIdentification()
            fun editIdentification(value: ClientIdentification) =
                session.editClientProfile(client.copy(identification = value))

            ProfileText("Nume și prenume", client.name, 120, editable) {
                session.editClientProfile(client.copy(name = it))
            }
            ProfileText("Domiciliu", identification.address, ClientIdentification.ADDRESS_LIMIT, editable, lines = 2) {
                editIdentification(identification.copy(address = it))
            }
            OutlinedTextField(
                value = identification.personalNumber,
                onValueChange = { editIdentification(identification.copy(personalNumber = it.filter { ch -> ch in '0'..'9' }.take(13))) },
                label = { Text("CNP (opțional)") },
                supportingText = { Text("Dacă îl introduci, completează toate cele 13 cifre.") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, autoCorrectEnabled = false),
                enabled = editable, singleLine = true,
                isError = identification.personalNumber.isNotEmpty() && identification.personalNumber.length != 13
            )
            ProfileText("Seria și numărul actului, dacă este cazul", identification.identityDocument,
                ClientIdentification.DOCUMENT_LIMIT, editable) {
                editIdentification(identification.copy(identityDocument = it))
            }
            ProfileText("Telefon sau e-mail (opțional)", identification.contact, ClientIdentification.CONTACT_LIMIT, editable) {
                editIdentification(identification.copy(contact = it))
            }
        }
    }
    Action("Salvează fișa", session::saveClientProfile, enabled = editable && client.valid() && client != saved)
    Action("Înapoi la Cabinet", { session.closeClientProfile() }, outlined = true, enabled = editable)

    if (state.confirmProfileClose) {
        AlertDialog(
            onDismissRequest = session::continueClientProfile,
            title = { Text("Modificări nesalvate") },
            text = { Text("Poți reveni la fișă ca să salvezi ce ai completat.") },
            confirmButton = {
                TextButton(onClick = session::continueClientProfile) { Text("Continuă editarea") }
            },
            dismissButton = {
                TextButton(onClick = { session.closeClientProfile(discardChanges = true) }) { Text("Renunță la modificări") }
            }
        )
    }
}

@Composable
private fun ProfileText(
    label: String,
    value: String,
    limit: Int,
    enabled: Boolean,
    lines: Int = 1,
    onEdit: (String) -> Unit
) {
    OutlinedTextField(value, { onEdit(it.take(limit)) }, modifier = Modifier.fillMaxWidth(),
        label = { Text(label) }, enabled = enabled, keyboardOptions = nameKeyboard,
        singleLine = lines == 1, minLines = lines, maxLines = if (lines == 1) 1 else 6)
}
