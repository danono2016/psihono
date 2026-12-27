package ro.psihono.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler

@Composable
internal fun ClientFormsPanel(state: SessionState, session: SessionViewModel, choosePdf: (String) -> Unit) {
    val form = state.clientForm ?: return
    val uriHandler = LocalUriHandler.current
    PageTitle("Formulare client", form.clientName)
    state.notice?.let { Text(it) }
    if (state.busy) Text("Se lucrează…")
    Action("Înapoi la Cabinet", session::closeClientForms, outlined = true, enabled = !state.busy)
    if (state.clientFormExportReady) {
        ContentCard {
            Heading("Destinație aleasă")
            Text("Verifică unde salvezi documentul. PDF-ul este accesibil în locul ales.")
            Action("Salvează formularul PDF", session::exportClientForm, enabled = !state.busy)
            Action("Renunță la export", session::discardClientFormExport, outlined = true, enabled = !state.busy)
        }
    }
    val editable = !state.busy && !state.clientFormExportReady
    ContentCard {
        Heading("Alege formularul")
        ClientFormKind.entries.forEach { kind ->
            Action(kind.title, { session.editClientForm(form.copy(kind = kind)) },
                outlined = kind != form.kind, enabled = editable)
        }
        if (form.kind == ClientFormKind.CONTRACT) {
            Action("Deschide modelul Colegiului · Anexa nr. 2", { uriHandler.openUri(OFFICIAL_CONTRACT_MODEL) },
                outlined = true, enabled = editable)
        }
    }
    ContentCard {
        Heading("Date comune")
        FormText(form.provider, { session.editClientForm(form.copy(provider = it)) },
            "Cabinet și psiholog", editable, hint = "Pentru contract, include denumirea, sediul, CIF-ul, codul personal, codul cabinetului din Registrul unic CPR (partea a II-a) și contul bancar.")
        if (form.provider.trim() != state.register.formProvider) {
            Action("Salvează datele cabinetului pentru alte formulare", session::storeFormProvider,
                outlined = true, enabled = editable)
        }
        OutlinedTextField(form.date, { session.editClientForm(form.copy(date = it.take(10))) },
            modifier = Modifier.fillMaxWidth(), label = { Text("Data (AAAA-LL-ZZ)") },
            singleLine = true, keyboardOptions = nameKeyboard, enabled = editable)
    }
    ContentCard {
        Heading(form.kind.title)
        Text("Model de lucru pentru verificare înainte de semnare. Completează câmpurile marcate cu *.")
        form.kind.fields.forEachIndexed { index, field ->
            FormText(form.values[index], { session.editClientForm(form.withValue(index, it)) },
                field.label + if (field.required) " *" else "", editable, field.hint)
        }
        form.kind.fixedClauses.forEach { (label, clause) ->
            Heading(label)
            Text(clause)
        }
        Action("Alege destinația PDF", { session.requestClientFormPdf(choosePdf) },
            enabled = editable && form.readyToExport())
    }
}

@Composable
private fun FormText(value: String, edit: (String) -> Unit, label: String, enabled: Boolean, hint: String? = null) {
    OutlinedTextField(value, { edit(it.take(ClientFormDraft.MAX_TEXT)) }, modifier = Modifier.fillMaxWidth(),
        label = { Text(label) }, supportingText = hint?.let { { Text(it) } },
        minLines = 2, maxLines = 5, keyboardOptions = nameKeyboard, enabled = enabled)
}
