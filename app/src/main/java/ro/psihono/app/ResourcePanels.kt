package ro.psihono.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun ResourcesPanel(state: SessionState, session: SessionViewModel, chooseFilmCatalog: () -> Unit) {
    LaunchedEffect(state.resourcesLoaded, state.busy) {
        if (!state.resourcesLoaded && !state.busy) session.loadResources()
    }
    state.notice?.let { Text(it) }
    if (state.busy) Text("Se procesează…")
    when (state.resourceView) {
        ResourceView.FILMS -> FilmPanel(state, session, chooseFilmCatalog)
        ResourceView.HOMEWORK -> HomeworkPanel(state, session)
    }
    Action("Înapoi", session::returnFromResources, outlined = true, enabled = !state.busy)
}

@Composable
private fun FilmPanel(state: SessionState, session: SessionViewModel, chooseFilmCatalog: () -> Unit) {
    var group by remember(state.problem) { mutableStateOf(state.problem) }
    var tool by remember(state.resourceTool) { mutableStateOf(state.resourceTool) }
    var query by remember { mutableStateOf("") }
    var selected by remember(group, tool, query, state.films) { mutableStateOf<FilmResource?>(null) }
    var limit by remember(group, tool, query) { mutableStateOf(12) }
    PageTitle("Filmotecă", "Selecție pentru psiholog. Previzualizează filmul înainte de folosire.")
    Action("Alege catalogul JSON", chooseFilmCatalog, outlined = true, enabled = !state.busy)
    if (state.filmImportReady) Action("Importă catalogul ales", { session.loadResources(importCatalog = true) }, enabled = !state.busy)
    ResourceChoice("Clasă", group, "Toate clasele", ProblemClass.entries, ProblemClass::label) { group = it }
    ResourceChoice("Instrument", tool, "Toate instrumentele", FilmTool.entries, FilmTool::label) { tool = it }
    OutlinedTextField(query, { query = it.take(100) }, label = { Text("Caută film sau temă") }, singleLine = true,
        modifier = Modifier.fillMaxWidth(), keyboardOptions = nameKeyboard)
    val open = selected
    if (open != null) {
        ContentCard {
            Heading(open.title)
            Text(open.problem.label)
            if (open.duration.isNotBlank()) Text("Durată aproximativă · ${open.duration} min")
            if (open.intensity.isNotBlank()) Text("Intensitate din catalog · ${open.intensity}")
            Text("Previzionare · ${open.preview.ifBlank { "Nevalidat" }}")
            if (open.secondary.isNotBlank()) Text(open.secondary)
            if (open.usage.isNotBlank()) Text(open.usage)
            if (open.prompt.isNotBlank()) Text(open.prompt)
            if (open.cautions.isNotBlank() && open.cautions !in setOf("—", "-")) Text("Atenționări · ${open.cautions}")
            if (open.language.isNotBlank()) Text("Limbă și accesibilitate · ${open.language}")
            if (open.source.isNotBlank()) SelectionContainer { Text(open.source) }
        }
        Action("Înapoi la filme", { selected = null }, outlined = true)
        return
    }
    val matches = remember(state.films, group, tool, query) {
        state.films.filter { film ->
            (group == null || film.problem == group) && (tool == null || tool in film.tools) &&
                listOf(film.title, film.problem.label, film.secondary).any { it.contains(query.trim(), ignoreCase = true) }
        }.sortedWith(compareByDescending<FilmResource> { it.tools[tool] == true }.thenBy(FilmResource::id))
    }
    if (state.resourcesLoaded && state.films.isEmpty()) Text("Alege fișierul Filmotecă pentru a încărca lista.")
    else if (matches.isEmpty() && !state.busy) Text("Niciun film pentru filtrele alese.")
    else if (matches.isNotEmpty()) Text("Filme găsite · ${matches.size}")
    matches.take(limit).forEach { film ->
        val strength = tool?.let { if (film.tools[it] == true) "Potrivire directă" else "Asociere secundară" }
        ContentCard {
            Heading(film.title)
            Text(if (strength == null) film.problem.label else "${film.problem.label} · $strength")
            Action("Vezi filmul în catalog", { selected = film }, outlined = true)
        }
    }
    if (limit < matches.size) Action("Arată mai multe filme", { limit += 12 }, outlined = true)
}

@Composable
private fun HomeworkPanel(state: SessionState, session: SessionViewModel) {
    var group by remember(state.problem) { mutableStateOf<ProblemClass?>(state.problem ?: ProblemClass.entries.first()) }
    var assigned by remember { mutableStateOf(false) }
    var template by remember(group, assigned) { mutableStateOf<HomeworkTemplate?>(null) }
    var assignment by remember(group, assigned) { mutableStateOf<HomeworkAssignment?>(null) }
    val client = state.selectedClient
    PageTitle("Teme pentru acasă", client?.name ?: "Bibliotecă pentru psiholog")
    if (client != null) Action(if (assigned) "Vezi modelele de teme" else "Temele clientului", {
        assigned = !assigned
    }, outlined = true, enabled = !state.busy)
    if (assigned) {
        val active = assignment
        if (active == null) {
            val clientAssignments = state.register.homework.filter { it.clientId == client?.id }.sortedByDescending { it.assignedAt }
            if (clientAssignments.isEmpty()) Text("Clientul nu are teme salvate.")
            clientAssignments.forEach { task ->
                ContentCard {
                    Heading(task.title)
                    Text(if (task.reviewedAt == null) "Convenită" else "Discutată")
                    Text(cabinetDate(task.assignedAt))
                    Action("Revizuiește tema", { assignment = task }, outlined = true)
                }
            }
        } else {
            var reflection by remember(active.id) { mutableStateOf(active.reflection) }
            ContentCard {
                Heading(active.title)
                Text(active.instruction)
                OutlinedTextField(reflection, { reflection = it.take(HomeworkAssignment.MAX_TEXT) },
                    label = { Text("Ce ați discutat? Opțional") }, modifier = Modifier.fillMaxWidth(),
                    minLines = 2, keyboardOptions = nameKeyboard)
                Action("Marchează ca discutată", {
                    session.reviewHomework(active.id, reflection)
                    assignment = null
                }, enabled = !state.busy)
                Action("Înapoi la temele clientului", { assignment = null }, outlined = true)
            }
        }
        return
    }
    ResourceChoice("Clasă", group, "Toate clasele", ProblemClass.entries, ProblemClass::label) { group = it }
    val chosen = template
    if (chosen != null) {
        var instruction by remember(chosen.id) { mutableStateOf(chosen.instruction) }
        ContentCard {
            Heading(chosen.title)
            Text(chosen.problem.label)
            OutlinedTextField(instruction, { instruction = it.take(HomeworkAssignment.MAX_TEXT) },
                label = { Text("Textul convenit") }, modifier = Modifier.fillMaxWidth(), minLines = 3,
                keyboardOptions = nameKeyboard)
            if (client == null) Text("Alege un client în Cabinet pentru a păstra tema în istoricul lui.")
            else Action("Salvează tema convenită", {
                session.assignHomework(chosen, instruction)
                template = null
            }, enabled = !state.busy && instruction.isNotBlank())
            Action("Înapoi la modele", { template = null }, outlined = true)
        }
        return
    }
    Text("Alege și adaptează o temă împreună cu clientul. Modelele sunt pentru adulți.")
    val templates = state.homeworkTemplates.filter { group == null || it.problem == group }
    Text("Modele disponibile · ${templates.size}")
    var limit by remember(group) { mutableStateOf(10) }
    templates.take(limit).forEach { item ->
        ContentCard {
            Heading(item.title)
            Text(item.instruction)
            Action("Alege această temă", { template = item }, outlined = true)
        }
    }
    if (limit < templates.size) Action("Arată mai multe teme", { limit += 10 }, outlined = true)
}

@Composable
private fun <T> ResourceChoice(label: String, current: T?, all: String, values: List<T>, name: (T) -> String, choose: (T?) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Action("$label · ${current?.let(name) ?: all}", { expanded = true }, outlined = true)
        DropdownMenu(expanded, { expanded = false }, modifier = Modifier.heightIn(max = 480.dp)) {
            DropdownMenuItem(text = { Text(all) }, onClick = { choose(null); expanded = false })
            values.forEach { value ->
                DropdownMenuItem(text = { Text(name(value)) }, onClick = { choose(value); expanded = false })
            }
        }
    }
}
