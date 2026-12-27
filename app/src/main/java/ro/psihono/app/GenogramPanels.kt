package ro.psihono.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.UUID

@Composable
internal fun GenogramEditor(map: Genogram, save: (Genogram) -> Unit) {
    var person by remember { mutableStateOf<FamilyPerson?>(null) }
    var addingLink by remember { mutableStateOf(false) }
    val form = remember { BringIntoViewRequester() }
    LaunchedEffect(person?.id, addingLink) {
        if (person != null || addingLink) form.bringIntoView()
    }
    Text("Poți folosi prenume, inițiale sau roluri pentru a distinge persoanele.")
    Action("Adaugă persoană", {
        person = FamilyPerson(UUID.randomUUID().toString(), "", 2)
        addingLink = false
    }, enabled = map.people.size < Genogram.MAX_PEOPLE)
    if (map.people.size >= 2) {
        Action("Adaugă legătură", { addingLink = true; person = null }, outlined = true,
            enabled = map.links.size < Genogram.MAX_LINKS)
    }
    if (person != null || addingLink) {
        Box(Modifier.bringIntoViewRequester(form)) {
            person?.let { selected -> PersonForm(selected, map, save) { person = null } }
            if (addingLink) LinkForm(map, save) { addingLink = false }
        }
    }
    GenogramDiagram(map) { selected ->
        person = selected
        addingLink = false
    }
    GenogramRelationships(map) { link -> save(map.copy(links = map.links - link)) }
}

@Composable
private fun PersonForm(person: FamilyPerson, map: Genogram, save: (Genogram) -> Unit, close: () -> Unit) {
    var label by remember(person.id) { mutableStateOf(person.label) }
    var generation by remember(person.id) { mutableStateOf(person.generation) }
    var confirmRemove by remember(person.id) { mutableStateOf(false) }
    val existing = map.people.any { it.id == person.id }
    val candidate = person.copy(label = label.trim(), generation = generation)
    val updated = map.copy(people = if (existing) map.people.map { if (it.id == person.id) candidate else it } else map.people + candidate)
    ContentCard {
        Heading(if (existing) "Editează persoana" else "Persoană nouă")
        OutlinedTextField(label, { label = it.take(60) }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Nume, inițiale sau rol") }, singleLine = true, keyboardOptions = nameKeyboard)
        Text("Generație")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..3).forEach { level ->
                FilterChip(selected = generation == level, onClick = { generation = level }, label = { Text("G$level") })
            }
        }
        if (candidate.valid() && !updated.valid()) Text("Generația aleasă intră în conflict cu o legătură existentă.")
        Action("Salvează persoana", { save(updated); close() }, enabled = updated.valid())
        Action("Renunță", close, outlined = true)
        if (existing) Action("Elimină persoana", { confirmRemove = true }, outlined = true)
    }
    if (confirmRemove) {
        AlertDialog(onDismissRequest = { confirmRemove = false },
            title = { Text("Elimini persoana din hartă?") },
            text = { Text("Legăturile acestei persoane vor fi eliminate din harta curentă.") },
            confirmButton = { TextButton(onClick = { save(map.withoutPerson(person.id)); close() }) { Text("Elimină") } },
            dismissButton = { TextButton(onClick = { confirmRemove = false }) { Text("Păstrează") } })
    }
}

@Composable
private fun LinkForm(map: Genogram, save: (Genogram) -> Unit, close: () -> Unit) {
    var from by remember { mutableStateOf<FamilyPerson?>(null) }
    var to by remember { mutableStateOf<FamilyPerson?>(null) }
    var kind by remember { mutableStateOf(FamilyLinkKind.PARENT_CHILD) }
    val link = from?.let { first -> to?.let { second -> FamilyLink(first.id, second.id, kind) } }
    val updated = link?.let { map.copy(links = map.links + it) }
    ContentCard {
        Heading("Legătură nouă")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FamilyLinkKind.entries.forEach { choice ->
                FilterChip(selected = choice == kind, onClick = { kind = choice }, label = { Text(choice.label) })
            }
        }
        PersonPicker(if (kind == FamilyLinkKind.PARENT_CHILD) "Alege părintele" else "Alege primul partener",
            from, map.people) { from = it }
        PersonPicker(if (kind == FamilyLinkKind.PARENT_CHILD) "Alege copilul" else "Alege al doilea partener",
            to, map.people) { to = it }
        if (updated != null && !updated.valid()) {
            Text("Verifică persoanele, generațiile și legăturile deja adăugate.")
        }
        Action("Salvează legătura", { updated?.let(save); close() }, enabled = updated?.valid() == true)
        Action("Renunță", close, outlined = true)
    }
}

@Composable
private fun PersonPicker(label: String, person: FamilyPerson?, people: List<FamilyPerson>, choose: (FamilyPerson) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Action(person?.let { "$label · ${it.label} (G${it.generation})" } ?: label, { open = true }, outlined = true)
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            people.forEach { entry ->
                DropdownMenuItem(text = { Text("${entry.label} · G${entry.generation}") },
                    onClick = { choose(entry); open = false })
            }
        }
    }
}

@Composable
internal fun GenogramDiagram(map: Genogram, edit: ((FamilyPerson) -> Unit)? = null) {
    if (map.people.isEmpty()) {
        Text("Harta se formează pe măsură ce adaugi persoane și legături.")
        return
    }
    val rows = (1..3).map { generation -> map.people.filter { it.generation == generation } }
    val cardWidth = 136.dp
    val cardHeight = 60.dp
    val interval = 158.dp
    val side = 48.dp
    val parentColor = MaterialTheme.colorScheme.primary
    val partnerColor = MaterialTheme.colorScheme.onSurfaceVariant
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val width = maxOf(maxWidth, interval * rows.maxOf { it.size } + side * 2)
        val positions = buildMap {
            rows.forEachIndexed { index, people ->
                val first = side + (width - side - interval * people.size) / 2
                people.forEachIndexed { column, person ->
                    put(person.id, Pair(first + interval * column, 28.dp + 112.dp * index))
                }
            }
        }
        Box(Modifier.horizontalScroll(rememberScrollState())) {
            Box(Modifier.width(width).height(328.dp)) {
                Canvas(Modifier.matchParentSize()) {
                    map.links.forEach { link ->
                        val first = positions.getValue(link.from)
                        val second = positions.getValue(link.to)
                        val startX = (first.first + cardWidth / 2).toPx()
                        val endX = (second.first + cardWidth / 2).toPx()
                        val startY = first.second.toPx()
                        val endY = second.second.toPx()
                        if (link.kind == FamilyLinkKind.PARTNERS) {
                            val above = startY - 12.dp.toPx()
                            val dash = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))
                            drawLine(partnerColor, Offset(startX, startY), Offset(startX, above), 2.dp.toPx(), pathEffect = dash)
                            drawLine(partnerColor, Offset(startX, above), Offset(endX, above), 2.dp.toPx(), pathEffect = dash)
                            drawLine(partnerColor, Offset(endX, above), Offset(endX, endY), 2.dp.toPx(), pathEffect = dash)
                        } else {
                            val top = startY + cardHeight.toPx()
                            val middle = (top + endY) / 2
                            drawLine(parentColor, Offset(startX, top), Offset(startX, middle), 2.dp.toPx())
                            drawLine(parentColor, Offset(startX, middle), Offset(endX, middle), 2.dp.toPx())
                            drawLine(parentColor, Offset(endX, middle), Offset(endX, endY), 2.dp.toPx())
                        }
                    }
                }
                (1..3).forEach { generation ->
                    Text("G$generation", Modifier.offset(6.dp, 47.dp + 112.dp * (generation - 1)))
                }
                map.people.forEach { person ->
                    val (x, y) = positions.getValue(person.id)
                    val modifier = Modifier.offset(x, y).width(cardWidth).height(cardHeight)
                    val shape = RoundedCornerShape(12.dp)
                    if (edit == null) {
                        Surface(modifier, shape = shape, color = MaterialTheme.colorScheme.secondaryContainer) {
                            PersonLabel(person)
                        }
                    } else {
                        Surface(onClick = { edit(person) }, modifier = modifier, shape = shape,
                            color = MaterialTheme.colorScheme.secondaryContainer) { PersonLabel(person) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonLabel(person: FamilyPerson) {
    Box(Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
        Text(person.label, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun GenogramRelationships(map: Genogram, remove: ((FamilyLink) -> Unit)? = null) {
    if (map.links.isEmpty()) return
    val people = map.people.associateBy { it.id }
    Heading("Legături")
    Text("Linie continuă pentru părinte și copil. Linie întreruptă pentru parteneri.")
    map.links.forEach { link ->
        val first = people.getValue(link.from)
        val second = people.getValue(link.to)
        val description = "${first.label} (G${first.generation}) · ${link.kind.label} · ${second.label} (G${second.generation})"
        Text(description)
        if (remove != null) Action("Elimină legătura dintre ${first.label} și ${second.label}",
            { remove(link) }, outlined = true)
    }
}
