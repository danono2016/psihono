package ro.psihono.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val Palette = lightColorScheme(
    primary = Color(0xFF245B50), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCECE4), onPrimaryContainer = Color(0xFF203D35),
    secondaryContainer = Color(0xFFDCECE4), onSecondaryContainer = Color(0xFF203D35),
    background = Color(0xFFF7F6F1), onBackground = Color(0xFF222A26),
    surface = Color(0xFFFFFEFA), onSurface = Color(0xFF222A26),
    surfaceVariant = Color(0xFFE9EEE8), onSurfaceVariant = Color(0xFF3D4B44),
    outline = Color(0xFF68796F)
)

@Composable
fun PsihonoApp(
    session: SessionViewModel,
    canAuthenticate: Boolean,
    authenticate: () -> Unit,
    chooseBackup: (BackupMode) -> Unit,
    chooseBoya: (BoyaKind) -> Unit
) {
    val state = session.state
    BackHandler(enabled = state.screen != Screen.HOME) {
        when (state.screen) {
            Screen.CLIENT -> session.requestReview()
            Screen.CATALOG -> if (state.registeredVisit) session.requestReview() else session.endSession()
            Screen.BACKUP -> session.returnFromBackup()
            Screen.NOTE -> session.saveNote(close = true)
            Screen.NOTES, Screen.VISIT -> session.returnToCabinet()
            Screen.LOCKED -> Unit
            else -> session.endSession()
        }
    }
    MaterialTheme(colorScheme = Palette) {
        Surface(modifier = Modifier.fillMaxSize(), color = Palette.background) {
            BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
                val wide = maxWidth >= 840.dp
                val threeColumns = maxWidth >= 540.dp
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        Modifier.widthIn(max = 1120.dp).fillMaxSize()
                    ) {
                        val margin = if (wide) 40.dp else 24.dp
                        key(state.screen) {
                            Column(
                                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(margin),
                                verticalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                when (state.screen) {
                                    Screen.HOME -> Home(session)
                                    Screen.CABINET -> Cabinet(state, session)
                                    Screen.BACKUP -> BackupPanel(state, session, chooseBackup)
                                    Screen.NOTES -> NotesPanel(state, session)
                                    Screen.NOTE -> NoteEditor(state, session)
                                    Screen.VISIT -> VisitPanel(state, session, chooseBoya)
                                    Screen.CATALOG -> TestsGrid(threeColumns, state.registeredVisit, session)
                                    Screen.PREVIEW -> {
                                        val detail = if (state.registeredVisit) "Deschide modulul Teste înainte să predai tableta."
                                            else "Demonstrație cu răspunsuri temporare."
                                        PageTitle("Pregătește ședința", detail)
                                        if (state.registeredVisit) Action("Deschide Teste pentru client", session::showClient)
                                        else CheckInCard(session::showClient, "Arată clientului")
                                        Action("Anulează", session::endSession, outlined = true)
                                    }
                                    Screen.CLIENT -> CheckInScreen(state, session)
                                    Screen.REVIEW -> Review(state, session)
                                    Screen.LOCKED -> Locked(state, canAuthenticate, authenticate, session::endSession)
                                }
                            }
                            if (state.screen == Screen.CLIENT) ClientActions(session, margin)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Home(session: SessionViewModel) {
    PageTitle(stringResource(R.string.app_name), "Pregătește o activitate pentru ședință.")
    Action("Cabinet", session::openCabinet)
    Action(stringResource(R.string.tests_module), session::openCatalog)
    Action("Mod demonstrativ", session::startDemo, outlined = true)
}

@Composable
private fun CheckInCard(open: () -> Unit, label: String, modifier: Modifier = Modifier) {
    ContentCard(modifier) {
        Heading("Check-in emoțional")
        Text("Alege emoțiile prezente și, dacă dorești, indică intensitatea lor.")
        Action(label, open)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CheckInScreen(state: SessionState, session: SessionViewModel) {
    PageTitle(
        if (state.demo) "Check-in demonstrativ" else "Cum te simți acum?",
        if (state.demo) "Folosește răspunsuri fictive pentru probă." else "Poți alege mai multe emoții sau poți lăsa un răspuns necompletat."
    )
    ContentCard {
        Heading("Emoții")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Emotion.entries.forEach { emotion ->
                FilterChip(
                    selected = emotion in state.checkIn.emotions,
                    onClick = { session.toggleEmotion(emotion) },
                    label = { Text(emotion.label) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
    ContentCard {
        Heading("Intensitate")
        Text("De la 0, deloc, la 10, foarte intens.")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (0..10).forEach { value ->
                FilterChip(
                    selected = state.checkIn.intensity == value,
                    onClick = { session.setIntensity(value) },
                    label = { Text(value.toString()) },
                    modifier = Modifier.widthIn(min = 48.dp).heightIn(min = 48.dp)
                )
            }
        }
        Action("Lasă necompletat", { session.setIntensity(null) }, outlined = true)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClientActions(session: SessionViewModel, margin: Dp) {
    Surface(Modifier.fillMaxWidth(), color = Palette.surface, tonalElevation = 1.dp) {
        FlowRow(
            modifier = Modifier.padding(horizontal = margin, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Action("Gata", session::requestReview)
            Action("Oprește activitatea", session::stopActivity, outlined = true)
        }
    }
}

@Composable
private fun Review(state: SessionState, session: SessionViewModel) {
    PageTitle("Reflecție", "Răspunsurile sunt vizibile în această ședință.")
    ContentCard {
        Heading("Emoții alese")
        Text(state.checkIn.emotions.joinToString(", ") { it.label }.ifEmpty { "Necompletat" })
        Heading("Intensitate")
        Text(state.checkIn.intensity?.let { "$it din 10" } ?: "Necompletată")
    }
    if (state.registeredVisit) {
        var includeAnswers by remember { mutableStateOf(false) }
        if (state.checkIn != CheckIn()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = includeAnswers, onCheckedChange = { includeAnswers = it }, enabled = !state.busy)
                Text("Păstrează răspunsurile în istoricul ședinței")
            }
        }
        state.notice?.let { Text(it) }
        if (state.busy) Text("Se salvează ședința…")
        Action("Încheie și salvează ședința", { session.finishRegisteredVisit(includeAnswers) }, enabled = !state.busy)
        Action("Renunță la această ședință", session::endSession, outlined = true, enabled = !state.busy)
    } else {
        Action("Încheie ședința și șterge răspunsurile", session::endSession)
    }
}

@Composable
private fun Locked(state: SessionState, canAuthenticate: Boolean, authenticate: () -> Unit, end: () -> Unit) {
    PageTitle(if (state.cabinetLocked) "Cabinet protejat" else "Ședință ascunsă", "Deblochează pentru a continua.")
    state.notice?.let { Text(it) }
    if (canAuthenticate) {
        Action("Deblochează", authenticate, enabled = !state.busy)
    } else {
        Text("Tableta nu are o metodă de blocare configurată. Poți încheia ședința pentru a reveni la meniu.")
    }
    val exitLabel = if (state.registeredVisit || state.checkIn == CheckIn()) "Revino la ecranul principal"
        else "Încheie ședința și șterge răspunsurile"
    Action(exitLabel, end, outlined = canAuthenticate, enabled = !state.busy)
}

@Composable
internal fun PageTitle(title: String, detail: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
        Text(detail, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
internal fun Heading(label: String) {
    Text(label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
}

@Composable
internal fun ContentCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Palette.surface)) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { content() }
    }
}

@Composable
internal fun Action(label: String, onClick: () -> Unit, outlined: Boolean = false, enabled: Boolean = true) {
    val target = Modifier.heightIn(min = 48.dp)
    if (outlined) {
        OutlinedButton(onClick = onClick, modifier = target, enabled = enabled) { Text(label) }
    } else {
        Button(onClick = onClick, modifier = target, enabled = enabled) { Text(label) }
    }
}
