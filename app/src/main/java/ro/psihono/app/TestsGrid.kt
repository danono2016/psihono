package ro.psihono.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
    StudioHeader(problem?.label ?: stringResource(R.string.tests_module),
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
                val category = if (!state.allTools && problem == null) ProblemClass.fromLabel(name) else null
                val action = category?.let { { session.openProblem(it) } } ?: actions[name]
                StudioTile(name, category?.glyph ?: toolGlyph(name), { action?.invoke() },
                    Modifier.weight(1f), enabled = action != null)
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

private fun toolGlyph(label: String) = when (label) {
    "Emoții", "Doliu" -> StudioGlyph.Heart
    "Cogniții", WorksheetKind.NEEDS_PULSE.label -> StudioGlyph.Thought
    "Valori personale", "Rezolvarea de probleme" -> StudioGlyph.Compass
    WorksheetKind.TRAUMA_RESOURCES.label, "Plan de siguranță" -> StudioGlyph.Shield
    "Reglare emoțională" -> StudioGlyph.Waves
    "Somn" -> StudioGlyph.Moon
    "Carduri metaforice" -> StudioGlyph.Image
    WorksheetKind.BOARD_ANALYSIS.label, WorksheetKind.PERFECTIONISM.label -> StudioGlyph.Pencil
    WorksheetKind.GENOGRAM.label, WorksheetKind.FAMILY_RULES.label -> StudioGlyph.Network
    "Relații și cuplu", WorksheetKind.PARTICIPATION.label -> StudioGlyph.People
    "Activare comportamentală", "Evoluție" -> StudioGlyph.Trend
    "Filmotecă" -> StudioGlyph.Film
    "Exerciții audio" -> StudioGlyph.Audio
    WorksheetKind.OCD_CYCLE.label -> StudioGlyph.Loop
    WorksheetKind.ADDICTION_SUPPORT.label -> StudioGlyph.Anchor
    WorksheetKind.BODY_CARE.label -> StudioGlyph.Leaf
    else -> StudioGlyph.Clipboard
}
