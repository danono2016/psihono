package ro.psihono.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private val boardTitles = listOf("Situația", "Gânduri", "Emoții și senzații", "Reacții", "Resurse", "Pasul convenit")

@Composable
internal fun TherapeuticBoardEditor(answer: WorksheetAnswer, change: (Int, String) -> Unit) {
    var review by remember { mutableStateOf(false) }
    Text("Alegeți o situație și puneți pe tablă ideile pe care vreți să le vedeți împreună.")
    Action(if (review) "Editează tabla" else "Vezi tabla", { review = !review },
        outlined = true, enabled = review || answer.hasContent)
    TherapeuticBoard(answer, if (review) null else change)
}

@Composable
internal fun TherapeuticBoard(answer: WorksheetAnswer, change: ((Int, String) -> Unit)? = null) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = maxWidth >= 660.dp
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (change != null || answer.values[0].isNotBlank()) BoardCard(answer, 0, change)
            BoardRow(answer, 1..3, wide, change)
            BoardRow(answer, 4..5, wide, change)
        }
    }
}

@Composable
private fun BoardRow(answer: WorksheetAnswer, indices: IntRange, wide: Boolean, change: ((Int, String) -> Unit)?) {
    val visible = indices.filter { change != null || answer.values[it].isNotBlank() }
    if (visible.isEmpty()) return
    if (wide) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            visible.forEach { index -> BoardCard(answer, index, change, Modifier.weight(1f)) }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            visible.forEach { index -> BoardCard(answer, index, change) }
        }
    }
}

@Composable
private fun BoardCard(answer: WorksheetAnswer, index: Int, change: ((Int, String) -> Unit)?, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val isNextStep = index == answer.kind.stepIndex
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
        color = if (isNextStep) colors.secondaryContainer else colors.surface,
        border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.55f))) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (change == null) {
                Heading(boardTitles[index])
                Text(answer.values[index])
            } else {
                OutlinedTextField(
                    value = answer.values[index],
                    onValueChange = { change(index, it.take(WorksheetAnswer.MAX_TEXT)) },
                    label = { Text(boardTitles[index]) },
                    placeholder = { Text(answer.kind.prompts[index]) },
                    modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 5, keyboardOptions = nameKeyboard
                )
            }
        }
    }
}
