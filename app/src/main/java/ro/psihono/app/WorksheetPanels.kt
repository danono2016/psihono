package ro.psihono.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun WorksheetList(session: SessionViewModel) {
    PageTitle("Fișe terapeutice", "Alege o fișă pentru discuția din ședință.")
    ContentCard {
        Heading(WorksheetKind.ACTIVATION.label)
        Text("Alege o activitate pe care ai vrea să o reiei și formulează un pas mic.")
        Action("Deschide fișa de activare", { session.openWorksheet(WorksheetKind.ACTIVATION) })
    }
    ContentCard {
        Heading(WorksheetKind.PROBLEM_SOLVING.label)
        Text("Explorează opțiunile și alege ce vrei să încerci întâi.")
        Action("Deschide fișa de rezolvare", { session.openWorksheet(WorksheetKind.PROBLEM_SOLVING) })
    }
    Action("Înapoi la Teste", session::returnToTests, outlined = true)
}

@Composable
internal fun WorksheetPanel(state: SessionState, session: SessionViewModel) {
    val kind = state.activeWorksheet ?: return
    val answer = state.worksheets[kind] ?: WorksheetAnswer(kind)
    val detail = if (state.demo) "Demonstrație. Folosește răspunsuri fictive."
        else "Completează ce îți este util. Poți lăsa câmpuri necompletate."
    PageTitle(kind.label, detail)
    kind.prompts.forEachIndexed { index, prompt ->
        OutlinedTextField(
            value = answer.values[index],
            onValueChange = { session.editWorksheet(kind, index, it.take(WorksheetAnswer.MAX_TEXT)) },
            label = { Text(prompt) },
            modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 4, keyboardOptions = nameKeyboard
        )
    }
}

@Composable
internal fun FollowUpPanel(state: SessionState, session: SessionViewModel) {
    val followUp = state.followUp ?: return
    val step = state.sharedStep ?: return
    PageTitle("Evoluție", "Discutați despre pasul ales la ședința anterioară.")
    ContentCard {
        Heading("Pasul ales")
        Text(step)
    }
    ContentCard {
        Heading("Cât din pasul convenit ai realizat?")
        Text("0 înseamnă deloc, 10 înseamnă cât ți-ai propus.")
        RatingChoices(followUp.rating) { session.editFollowUp(it, followUp.reflection) }
    }
    OutlinedTextField(followUp.reflection, { session.editFollowUp(followUp.rating, it.take(WorksheetAnswer.MAX_TEXT)) },
        label = { Text("Ce a ajutat sau ce vrei să schimbi? Opțional") }, modifier = Modifier.fillMaxWidth(),
        minLines = 2, maxLines = 5, keyboardOptions = nameKeyboard)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RatingChoices(selected: Int?, pick: (Int?) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        (0..10).forEach { value ->
            FilterChip(selected = selected == value, onClick = { pick(value) }, label = { Text(value.toString()) },
                modifier = Modifier.widthIn(min = 48.dp).heightIn(min = 48.dp))
        }
    }
    Action("Lasă necompletat", { pick(null) }, outlined = true)
}

@Composable
internal fun ProgressPanel(state: SessionState, session: SessionViewModel) {
    val client = state.selectedClient ?: return
    val steps = remember(state.register, client.id) { state.register.plannedSteps(client.id) }
    PageTitle("Evoluție", client.name)
    if (steps.isEmpty()) Text("Pașii salvați în fișele de activare sau de rezolvare de probleme apar aici.")
    steps.forEach { step ->
        ContentCard {
            Heading(step.text)
            Text("${step.reference.kind.label} · ${cabinetDate(step.startedAt)}")
            val observations = state.register.followUps(client.id, step.reference)
            if (observations.isEmpty()) Text("Acest pas nu a fost încă revizuit.")
            observations.forEach { (entry, observation) ->
                Text(cabinetDate(entry.startedAt))
                FollowUpSummary(observation)
                observation.rating?.let { rating ->
                    LinearProgressIndicator(progress = { rating / 10f }, modifier = Modifier.fillMaxWidth())
                }
            }
            Action("Începe o ședință cu acest pas", { session.prepareFollowUp(step.reference) })
        }
    }
    EmotionalHistory(state.register, client.id)
    Action("Înapoi la Cabinet", session::returnToCabinet, outlined = true)
}

@Composable
internal fun WorksheetSummary(answer: WorksheetAnswer) {
    Heading(answer.kind.label)
    answer.values.forEachIndexed { index, value ->
        if (value.isNotBlank()) {
            Text(answer.kind.prompts[index])
            Text(value)
        }
    }
}

@Composable
internal fun FollowUpSummary(followUp: StepFollowUp) {
    val description = followUp.rating?.let { "Progres autoevaluat: $it din 10" } ?: "Progres autoevaluat: necompletat"
    Text(description)
    if (followUp.reflection.isNotBlank()) Text(followUp.reflection)
}
