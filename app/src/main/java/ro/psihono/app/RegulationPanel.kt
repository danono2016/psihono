package ro.psihono.app

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RegulationPanel(timer: RegulationTimer, session: SessionViewModel) {
    val running = timer.runningSince != null
    val view = LocalView.current
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(timer) {
        if (!running) return@LaunchedEffect
        do {
            now = SystemClock.elapsedRealtime()
            if (timer.remainingAt(now) == 0L) {
                session.pauseRegulation()
                break
            }
            delay(200)
        } while (true)
    }
    DisposableEffect(view, running) {
        val previous = view.keepScreenOn
        if (running) view.keepScreenOn = true
        onDispose { view.keepScreenOn = previous }
    }

    PageTitle("Reglare emoțională", "Alege o pauză scurtă și oprește oricând dacă nu îți este confortabil.")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        RegulationExercise.entries.forEach { option ->
            FilterChip(selected = timer.exercise == option, enabled = !running,
                onClick = { session.configureRegulation(option, timer.durationSeconds) }, label = { Text(option.label) })
        }
    }
    ContentCard {
        Heading(timer.exercise.label)
        when (timer.exercise) {
            RegulationExercise.BREATHING -> Text("Respiră ușor, în ritmul tău. Lasă aerul să intre și să iasă fără să forțezi.")
            RegulationExercise.ORIENTATION -> Text("Privește un obiect din apropiere. Observă-i culoarea și forma. Poți observa și un sunet din jur.")
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(60, 120, 180).forEach { seconds ->
                val label = if (seconds == 60) "1 minut" else "${seconds / 60} minute"
                FilterChip(selected = timer.durationSeconds == seconds, enabled = !running,
                    onClick = { session.configureRegulation(timer.exercise, seconds) }, label = { Text(label) })
            }
        }
        val remaining = timer.remainingAt(now)
        val total = timer.durationSeconds * 1000L
        val seconds = (remaining + 999) / 1000
        Text("Timp rămas ${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}")
        LinearProgressIndicator(progress = { remaining.toFloat() / total }, modifier = Modifier.fillMaxWidth())
        when {
            running -> Action("Pauză", session::pauseRegulation)
            remaining == 0L -> Action("Pornește din nou", session::startRegulation)
            remaining < total -> Action("Reia", session::startRegulation)
            else -> Action("Pornește", session::startRegulation)
        }
        Action("Oprește exercițiul", {
            session.pauseRegulation()
            session.configureRegulation(timer.exercise, timer.durationSeconds)
        }, outlined = true)
    }
}
