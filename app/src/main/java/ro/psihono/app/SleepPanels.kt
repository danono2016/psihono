package ro.psihono.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val hourFormat = DateTimeFormatter.ofPattern("HH:mm", Locale.forLanguageTag("ro-RO"))

@Composable
internal fun SleepLogPanel(state: SessionState, session: SessionViewModel) {
    val morning = state.sleepMorning ?: return
    val log = state.sleepLogs[morning] ?: SleepLog(morning)
    val detail = if (state.demo) "Demonstrație cu date fictive." else "Alege dimineața care urmează nopții descrise."
    PageTitle("Jurnal de somn", detail)
    ObservationDateField(morning, session::chooseSleepMorning, label = "Data dimineții", pickerTitle = "Alege data dimineții")
    ContentCard {
        TimeAmountField("Ora culcării", log.bedtime?.toMinutes(), duration = false) { value ->
            session.editSleepLog(log.copy(bedtime = value?.toClockTime()))
        }
        TimeAmountField("Ora ultimei treziri", log.finalWake?.toMinutes(), duration = false) { value ->
            session.editSleepLog(log.copy(finalWake = value?.toClockTime()))
        }
        TimeAmountField("Durata estimată a somnului", log.estimatedMinutes, duration = true) { value ->
            session.editSleepLog(log.copy(estimatedMinutes = value))
        }
    }
    ContentCard {
        Heading("Calitatea percepută a somnului")
        Text("0 înseamnă foarte slabă, 10 înseamnă foarte bună. Poți lăsa câmpul gol.")
        RatingChoices(log.quality) { session.editSleepLog(log.copy(quality = it)) }
    }
    if (state.sleepLogs.isNotEmpty()) {
        Heading("Dimineți completate în această ședință")
        state.sleepLogs.keys.sortedDescending().forEach { date ->
            Action(romanianDate.format(date), { session.chooseSleepMorning(date) }, outlined = date != morning)
        }
    }
}

@Composable
internal fun SleepHistoryPanel(state: SessionState, session: SessionViewModel) {
    val client = state.selectedClient ?: return
    var period by remember(client.id) { mutableStateOf(ObservationPeriod.WEEK) }
    var shown by remember(client.id, period) { mutableStateOf(14) }
    val today = LocalDate.now()
    val logs = remember(state.register.sessions, client.id, period, today) {
        state.register.sleepHistory(client.id).filter { period.includes(it.morning, today) }
    }
    PageTitle("Jurnal de somn", client.name)
    PeriodChoices(ObservationPeriod.entries, period) { period = it }
    if (logs.isEmpty()) Text("Nicio dimineață salvată în perioada aleasă.")
    else {
        val recorded = logs.count { it.estimatedMinutes != null }
        Text("Dimineți înregistrate: ${logs.size}")
        averageSleepMinutes(logs)?.let { Text("Durata medie estimată: ${sleepDuration(it)}. Durata a fost completată în $recorded dintre ele.") }
        if (recorded == 0) Text("Durata estimată nu a fost completată în perioada aleasă.")
        logs.take(shown).forEach { log -> ContentCard { SleepSummary(log) } }
        if (shown < logs.size) Action("Arată mai multe nopți", { shown += 14 }, outlined = true)
    }
    Action("Înapoi", session::returnToCabinet, outlined = true)
}

@Composable
internal fun SleepSummary(log: SleepLog) {
    Heading("Somn · ${romanianDate.format(log.morning)}")
    log.bedtime?.let { Text("Ora culcării · ${it.format(hourFormat)}") }
    log.finalWake?.let { Text("Ultima trezire · ${it.format(hourFormat)}") }
    log.overnightWindowMinutes?.let { Text("Interval culcare–trezire · ${sleepDuration(it)}") }
    Text(log.estimatedMinutes?.let { "Durata estimată a somnului · ${sleepDuration(it)}" } ?: "Durata estimată a somnului · necompletată")
    log.quality?.let { Text("Calitate percepută · $it din 10") }
}

@Composable
private fun TimeAmountField(label: String, value: Int?, duration: Boolean, change: (Int?) -> Unit) {
    var editorOpen by remember { mutableStateOf(false) }
    val shown = value?.let { if (duration) sleepDuration(it) else it.toClockTime().format(hourFormat) }
    Text(shown?.let { "$label · $it" } ?: label)
    val fieldName = label.replaceFirstChar { it.lowercaseChar() }
    Action(if (value == null) "Completează $fieldName" else "Modifică $fieldName", { editorOpen = true }, outlined = true)
    if (editorOpen) {
        var hours by remember { mutableStateOf(value?.let { (it / 60).toString() }.orEmpty()) }
        var minutes by remember { mutableStateOf(value?.let { (it % 60).toString() }.orEmpty()) }
        val hour = hours.toIntOrNull() ?: 0
        val minute = minutes.toIntOrNull() ?: 0
        val valid = hour in 0..23 && minute in 0..59 && (hours.isNotEmpty() || (duration && minutes.isNotEmpty()))
        AlertDialog(onDismissRequest = { editorOpen = false }, title = { Text(label) }, text = {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(hours, { hours = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f),
                    label = { Text("Ore") }, singleLine = true, isError = hour > 23, keyboardOptions = numericKeyboard)
                OutlinedTextField(minutes, { minutes = it.filter(Char::isDigit).take(2) }, modifier = Modifier.weight(1f),
                    label = { Text("Minute") }, singleLine = true, isError = minute > 59, keyboardOptions = numericKeyboard)
            }
        }, confirmButton = {
            TextButton(onClick = {
                change(hour * 60 + minute)
                editorOpen = false
            }, enabled = valid) { Text("Aplică") }
        }, dismissButton = {
            if (value != null) TextButton(onClick = {
                change(null)
                editorOpen = false
            }) { Text("Șterge valoarea") }
            TextButton(onClick = { editorOpen = false }) { Text("Anulează") }
        })
    }
}

private val numericKeyboard = KeyboardOptions(keyboardType = KeyboardType.Number)
private fun Int.toClockTime(): LocalTime = LocalTime.of(this / 60, this % 60)
private fun LocalTime.toMinutes(): Int = hour * 60 + minute
private fun sleepDuration(minutes: Int): String = "${minutes / 60} h ${minutes % 60} min"
