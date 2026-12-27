package ro.psihono.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.Collator
import java.text.Normalizer
import java.util.Locale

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
    var showClasses by remember { mutableStateOf(false) }
    var selected by remember(group, tool, query, state.films) { mutableStateOf<FilmResource?>(null) }
    var limit by remember(group, tool, query) { mutableStateOf(12) }
    val uriHandler = LocalUriHandler.current
    PageTitle("Filmotecă", "Selecție pentru psiholog. Previzualizează filmul înainte de folosire.")
    val open = selected
    if (open != null) {
        var linkError by remember(open) { mutableStateOf(false) }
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
            if (open.source.isNotBlank()) {
                Action("Deschide pagina filmului", {
                    linkError = runCatching { uriHandler.openUri(open.source) }.isFailure
                })
                if (linkError) Text("Pagina filmului nu s-a putut deschide.")
            }
        }
        Action("Înapoi la filme", { selected = null }, outlined = true)
        return
    }
    if (state.filmImportReady) {
        Action("Importă lista aleasă", { session.loadResources(importCatalog = true) }, enabled = !state.busy)
    }
    if (state.resourcesLoaded && state.films.isEmpty()) {
        Text("Filmoteca este goală.")
        Action("Importă o listă Psiho Studio", chooseFilmCatalog, outlined = true, enabled = !state.busy)
        return
    }
    OutlinedTextField(query, { query = it.take(100) }, label = { Text("Caută după titlu sau temă") }, singleLine = true,
        modifier = Modifier.fillMaxWidth(), keyboardOptions = nameKeyboard)
    Action(if (showClasses) "Ascunde clasele" else group?.label ?: "Alege o clasă de probleme",
        { showClasses = !showClasses }, outlined = true)
    if (showClasses) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val columns = if (maxWidth >= 540.dp) 3 else 2
            Column {
                ProblemClass.entries.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { option ->
                            OutlinedButton(onClick = {
                                group = option
                                tool = null
                                showClasses = false
                            }, modifier = Modifier.weight(1f).heightIn(min = 60.dp)) {
                                Text(option.label, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
        Action("Toate clasele", { group = null; tool = null; showClasses = false }, outlined = true)
    }
    val tools = remember(state.films, group) {
        val collator = Collator.getInstance(Locale.forLanguageTag("ro"))
        FilmTool.entries.filter { option ->
            group == null || state.films.any { it.problem == group && it.match(option) != null }
        }.sortedWith { a, b -> collator.compare(a.label, b.label) }
    }
    ResourceChoice("Instrument", tool, "Toate instrumentele", tools, FilmTool::label) { tool = it }
    if (group != null || tool != null || query.isNotBlank()) {
        Action("Șterge filtrele", { group = null; tool = null; query = ""; showClasses = false }, outlined = true)
    }
    val matches = remember(state.films, group, tool, query) {
        val needle = filmSearchText(query.trim())
        state.films.filter { film ->
            (group == null || film.problem == group) && (tool?.let(film::match) != null || tool == null) &&
                listOf(film.title, film.problem.label, film.secondary).any { filmSearchText(it).contains(needle) }
        }.sortedWith(compareBy<FilmResource> { tool?.let(it::match)?.ordinal ?: 0 }.thenBy(FilmResource::id))
    }
    if (matches.isEmpty() && !state.busy && state.resourcesLoaded) Text("Niciun film pentru filtrele alese.")
    else if (matches.isNotEmpty()) Text("Filme găsite · ${matches.size}")
    matches.take(limit).forEach { film ->
        val strength = tool?.let(film::match)?.label
        ContentCard {
            Heading(film.title)
            Text(if (strength == null) film.problem.label else "${film.problem.label} · $strength")
            Action("Vezi filmul în catalog", { selected = film }, outlined = true)
        }
    }
    if (limit < matches.size) Action("Arată mai multe filme", { limit += 12 }, outlined = true)
    if (state.films.isNotEmpty()) Action("Importă altă listă Psiho Studio", chooseFilmCatalog, outlined = true, enabled = !state.busy)
}

private val filmDiacritics = Regex("\\p{M}+")

private fun filmSearchText(text: String) =
    Normalizer.normalize(text, Normalizer.Form.NFD).replace(filmDiacritics, "").lowercase(Locale.ROOT)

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
