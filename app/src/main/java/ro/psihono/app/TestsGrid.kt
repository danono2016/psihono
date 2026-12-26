package ro.psihono.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val testModules = listOf(
    "Emoții", "Cogniții", "Valori personale",
    "Traumă", "Reglare emoțională", "Somn",
    "Carduri metaforice", "Tablă terapeutică", "Genograme",
    "Relații și cuplu", "Doliu", "Fișe terapeutice",
    "Evaluare", "Plan de siguranță", "Evoluție",
    "Filmotecă", "Exerciții audio", "Ședințe"
)

@Composable
internal fun TestsGrid(threeColumns: Boolean, state: SessionState, session: SessionViewModel) {
    val actions = buildMap<String, () -> Unit> {
        put("Emoții", session::openCheckIn)
        put("Cogniții") { session.openWorksheet(WorksheetKind.COGNITIONS) }
        put("Valori personale") { session.openWorksheet(WorksheetKind.VALUES) }
        put("Fișe terapeutice", session::openWorksheetList)
        put("Somn", session::openSleepLog)
        put("Reglare emoțională", session::openRegulation)
        if (state.followUp != null) put("Evoluție", session::openFollowUp)
    }
    PageTitle(stringResource(R.string.tests_module), "Instrumentar psihoterapeutic")
    testModules.chunked(if (threeColumns) 3 else 2).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { name ->
                val action = actions[name]
                val available = action != null
                Surface(
                    onClick = { action?.invoke() },
                    enabled = available,
                    modifier = Modifier.weight(1f).heightIn(min = 80.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = if (available) Color(0xFF223E48) else Color(0xFF162B34),
                    contentColor = if (available) Color(0xFFF3F8F8) else Color(0xFFB4C4C9),
                    border = BorderStroke(1.dp, if (available) Color(0xFF91C4BA) else Color(0xFF526B75))
                ) {
                    Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
                        Text(name, textAlign = TextAlign.Center, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
    if (state.registeredVisit) Action("Gata", session::requestReview)
    else Action("Înapoi", session::endSession, outlined = true)
}
