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
    if (kind == WorksheetKind.BOARD_ANALYSIS) {
        TherapeuticBoardEditor(answer) { index, text -> session.editWorksheet(kind, index, text) }
        return
    }
    if (kind == WorksheetKind.GENOGRAM) {
        GenogramEditor(answer.genogram ?: Genogram(), session::editGenogram)
        return
    }
    if (kind == WorksheetKind.VALUES) {
        ValueSuggestions(answer.values.first()) { session.editWorksheet(kind, 0, it) }
    }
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
internal fun GuidedWorksheetIntro(state: SessionState, session: SessionViewModel) {
    val kind = state.activeWorksheet ?: return
    val guidance = kind.guidance ?: return
    PageTitle(kind.label, "Pregătește fișa împreună cu clientul.")
    ContentCard {
        Text(guidance)
        Action("Arată fișa clientului", session::startGuidedWorksheet)
    }
    Action("Înapoi la Teste", session::cancelGuidedWorksheet, outlined = true)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ValueSuggestions(value: String, choose: (String) -> Unit) {
    ContentCard {
        Heading("Idei de pornire")
        Text("Poți alege un exemplu sau poți scrie ce contează pentru tine.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("Grijă", "Curaj", "Autonomie", "Loialitate", "Curiozitate", "Respect").forEach { example ->
                FilterChip(selected = value == example, onClick = { choose(example) }, label = { Text(example) })
            }
        }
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
internal fun RatingChoices(selected: Int?, minimum: Int = 0, pick: (Int?) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        (minimum..10).forEach { value ->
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
    Action("Jurnal de somn", session::openSleepHistory, outlined = true)
    if (steps.isEmpty()) Text("Pașii conveniți și salvați în fișe apar aici.")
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
    answer.problem?.let { Text(it.label) }
    if (answer.kind == WorksheetKind.BOARD || answer.kind == WorksheetKind.BOARD_ANALYSIS) {
        TherapeuticBoard(answer)
        return
    }
    if (answer.kind == WorksheetKind.GENOGRAM) {
        answer.genogram?.let { map ->
            GenogramDiagram(map)
            GenogramRelationships(map)
        }
        return
    }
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
