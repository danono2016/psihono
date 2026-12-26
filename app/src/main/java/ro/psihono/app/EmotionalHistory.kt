package ro.psihono.app

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val romanian = Locale.forLanguageTag("ro-RO")
internal val romanianDate = DateTimeFormatter.ofPattern("d MMMM uuuu", romanian)

internal fun SessionEntry.observationDate(): LocalDate = checkIn?.observedOn
    ?: Instant.ofEpochMilli(startedAt).atZone(ZoneId.systemDefault()).toLocalDate()

internal fun CheckIn.summaryText(date: LocalDate): String {
    val labels = emotionLabels(showMissing = true)
    return buildString {
        append(romanianDate.format(date))
        if (labels.isEmpty()) append("\nNu au fost notate emoții.")
        else labels.forEach { append('\n').append(it) }
        intensity?.let { append("\nScor general din versiunea anterioară ($it din 10).") }
    }
}

internal fun CheckIn.emotionLabels(showMissing: Boolean = false): List<String> = buildList {
    emotions.forEach { add(it.label.withRating(emotionRatings[it], showMissing)) }
    if (customEmotion.isNotBlank()) add(customEmotion.trim().withRating(customRating, showMissing))
}

internal fun String.withRating(rating: Int?, showMissing: Boolean = false) = when {
    rating != null -> "$this ($rating din 10)"
    showMissing -> "$this (intensitate necompletată)"
    else -> this
}

internal enum class ObservationPeriod(val label: String, val days: Long?) {
    WEEK("Ultimele 7 zile", 7), MONTH("Ultimele 30 de zile", 30), QUARTER("Ultimele 90 de zile", 90), ALL("Toate datele", null);

    fun includes(date: LocalDate, today: LocalDate): Boolean {
        val duration = days ?: return true
        return date in today.minusDays(duration - 1)..today
    }
}

@Composable
internal fun EmotionalHistory(register: Register, clientId: String) {
    var period by remember(clientId) { mutableStateOf(ObservationPeriod.MONTH) }
    val today = LocalDate.now()
    val observations = remember(register.sessions, clientId, period, today) {
        register.history(clientId).filter { it.checkIn?.hasAnswers == true && period.includes(it.observationDate(), today) }
            .sortedByDescending { it.observationDate() }
    }
    Heading("Istoricul emoțiilor")
    PeriodChoices(listOf(ObservationPeriod.MONTH, ObservationPeriod.QUARTER, ObservationPeriod.ALL), period) { period = it }
    if (observations.isEmpty()) Text("Niciun rezumat emoțional în perioada aleasă.")
    observations.forEach { entry ->
        val response = entry.checkIn ?: return@forEach
        ContentCard { CheckInSummary(response, entry.observationDate()) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PeriodChoices(choices: List<ObservationPeriod>, period: ObservationPeriod, choose: (ObservationPeriod) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        choices.forEach { option ->
            FilterChip(selected = period == option, onClick = { choose(option) }, label = { Text(option.label) })
        }
    }
}

@Composable
internal fun CheckInSummary(checkIn: CheckIn, date: LocalDate) {
    Heading("Rezumat emoțional")
    Text(checkIn.summaryText(date))
    if (checkIn.context.isNotBlank()) {
        Heading("Context")
        Text(checkIn.context)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ObservationDateField(
    date: LocalDate, setDate: (LocalDate) -> Unit, enabled: Boolean = true,
    label: String = "Data observației", pickerTitle: String = "Alege data observației"
) {
    var open by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("$label · ${romanianDate.format(date)}", modifier = Modifier.weight(1f))
        Action("Schimbă data", { open = true }, outlined = true, enabled = enabled)
    }
    if (open) {
        val configuration = LocalConfiguration.current
        val romanianConfig = remember(configuration) { Configuration(configuration).apply { setLocale(romanian) } }
        CompositionLocalProvider(LocalConfiguration provides romanianConfig) {
            val picker = rememberDatePickerState(initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
            DatePickerDialog(onDismissRequest = { open = false }, dismissButton = {
                TextButton(onClick = { open = false }) { Text("Anulează") }
            }, confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let { setDate(Instant.ofEpochMilli(it).atOffset(ZoneOffset.UTC).toLocalDate()) }
                    open = false
                }, enabled = picker.selectedDateMillis != null) { Text("Aplică data") }
            }) {
                DatePicker(
                    state = picker,
                    title = { Text(pickerTitle, Modifier.padding(start = 24.dp, top = 16.dp)) },
                    headline = {
                        val selected = picker.selectedDateMillis?.let { Instant.ofEpochMilli(it).atOffset(ZoneOffset.UTC).toLocalDate() }
                        Text(selected?.let(romanianDate::format) ?: "Alege o zi",
                            Modifier.padding(start = 24.dp, top = 16.dp, bottom = 12.dp),
                            style = MaterialTheme.typography.headlineSmall)
                    },
                    showModeToggle = false
                )
            }
        }
    }
}
