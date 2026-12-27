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
    WorksheetKind.TRAUMA_RESOURCES.label, "Reglare emoțională", "Somn",
    WorksheetKind.BOARD_ANALYSIS.label, WorksheetKind.GENOGRAM.label, WorksheetKind.NEEDS_PULSE.label,
    "Carduri metaforice",
    "Relații și cuplu", "Doliu", "Fișe terapeutice",
    "Evaluare", "Plan de siguranță", "Evoluție",
    "Filmotecă", "Exerciții audio",
    WorksheetKind.OCD_CYCLE.label, WorksheetKind.ADDICTION_SUPPORT.label, WorksheetKind.BODY_CARE.label,
    WorksheetKind.FAMILY_RULES.label, WorksheetKind.PERFECTIONISM.label, WorksheetKind.PARTICIPATION.label
)

@Composable
internal fun TestsGrid(threeColumns: Boolean, state: SessionState, session: SessionViewModel) {
    val actions = buildMap<String, () -> Unit> {
        put("Emoții", session::openCheckIn)
        WorksheetKind.entries.filter { it != WorksheetKind.BOARD }.forEach { kind ->
            put(kind.label) { session.openWorksheet(kind) }
        }
        put("Fișe terapeutice", session::openWorksheetList)
        put("Somn", session::openSleepLog)
        put("Reglare emoțională", session::openRegulation)
        put("Filmotecă") { session.openResources(ResourceView.FILMS) }
        if (state.followUp != null) put("Evoluție", session::openFollowUp)
    }
    val problem = state.problem
    val labels = when {
        state.allTools -> testModules
        problem != null -> problem.toolLabels
        else -> ProblemClass.entries.map { it.label }
    }
    PageTitle(problem?.label ?: stringResource(R.string.tests_module),
        when {
            state.allTools -> "Toate instrumentele"
            problem != null -> "Instrumente și resurse pentru această clasă"
            else -> "Alege clasa de probleme"
        })
    if (state.registeredVisit || state.hasActivityDrafts) {
        Action("Activitățile ședinței", session::openActivities, outlined = true)
    }
    val columns = if (threeColumns) 3 else 2
    labels.chunked(columns).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { name ->
                val action = if (!state.allTools && problem == null) {
                    ProblemClass.fromLabel(name)?.let { group -> { session.openProblem(group) } }
                } else actions[name]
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
    if (problem != null) {
        Action("Teme pentru acasă", { session.openResources(ResourceView.HOMEWORK) })
        Action("Filme pentru această clasă", { session.openResources(ResourceView.FILMS) }, outlined = true)
    }
    if (state.allTools || problem != null) Action("Înapoi la clase", session::returnToClasses, outlined = true)
    else Action("Toate instrumentele", session::showAllTools, outlined = true)
    if (state.registeredVisit) Action("Gata", session::requestReview)
    else Action("Înapoi", session::endSession, outlined = true)
}
