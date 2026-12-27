package ro.psihono.app

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
internal fun SessionActivities(state: SessionState, session: SessionViewModel) {
    PageTitle("Ședința curentă",
        if (state.registeredVisit) "Revino la activitățile începute înainte să închei ședința."
        else "Activitățile din această probă sunt temporare.")
    if (!state.hasActivityDrafts) Text("Nu ai completat încă o activitate. Alege un instrument din Teste.")

    if (state.checkIn.hasAnswers) {
        ContentCard {
            Heading("Emoții")
            state.checkIn.observedOn?.let { Text(romanianDate.format(it)) }
            Action("Continuă Emoții", session::openCheckIn)
        }
    }

    state.worksheets.values.filter(WorksheetAnswer::hasContent).forEach { answer ->
        ContentCard {
            Heading(answer.kind.label)
            answer.problem?.let { Text(it.label) }
            Action("Continuă ${answer.kind.label}", { session.openWorksheet(answer.kind) })
        }
    }

    state.sleepLogs.keys.sortedDescending().forEach { morning ->
        ContentCard {
            Heading("Jurnal de somn")
            Text(romanianDate.format(morning))
            Action("Continuă somnul din ${romanianDate.format(morning)}", { session.resumeSleepLog(morning) })
        }
    }

    if (state.followUp?.hasContent == true) {
        ContentCard {
            Heading("Revizuirea pasului")
            Action("Continuă revizuirea", session::openFollowUp)
        }
    }

    if (state.regulation.leftMillis < state.regulation.durationSeconds * 1000L) {
        ContentCard {
            Heading("Reglare emoțională")
            Action("Deschide exercițiul de reglare", session::openRegulation)
        }
    }

    if (state.registeredVisit || state.hasActivityDrafts) Action("Gata", session::requestReview)
    Action("Înapoi la Teste", session::returnToTests, outlined = true)
}
