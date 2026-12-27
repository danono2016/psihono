package ro.psihono.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalDate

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
    chooseBoya: (BoyaKind) -> Unit,
    chooseProfessionalPdf: (String) -> Unit,
    chooseClientFormPdf: (String) -> Unit
) {
    val state = session.state
    BackHandler(enabled = state.screen != Screen.HOME) {
        when (state.screen) {
            Screen.CLIENT -> if (state.resumedFromActivities) session.returnToTests() else session.requestReview()
            Screen.WORKSHEET -> {
                if (state.activeWorksheet?.guidance != null && !state.resumedFromActivities) session.discardGuidedWorksheet()
                else session.returnToTests()
            }
            Screen.ACTIVITIES, Screen.WORKSHEET_LIST, Screen.FOLLOW_UP, Screen.SLEEP, Screen.REGULATION -> session.returnToTests()
            Screen.GUIDED_INTRO -> session.cancelGuidedWorksheet()
            Screen.RESOURCES -> session.returnFromResources()
            Screen.CATALOG -> when {
                state.problem != null || state.allTools -> session.returnToClasses()
                state.registeredVisit -> session.requestReview()
                else -> session.endSession()
            }
            Screen.BACKUP -> session.returnFromBackup()
            Screen.CLIENT_FORMS -> session.closeClientForms()
            Screen.NOTE -> session.saveNote(close = true)
            Screen.NOTES, Screen.VISIT, Screen.PROGRESS, Screen.SLEEP_HISTORY, Screen.PROFESSIONAL_REGISTERS -> session.returnToCabinet()
            Screen.LOCKED -> if (state.guidedLocked) session.cancelGuidedWorksheet()
            else -> session.endSession()
        }
    }
    val screenPalette = if (state.screen.usesStudioPalette) StudioPalette else Palette
    MaterialTheme(colorScheme = screenPalette) {
        Surface(modifier = Modifier.fillMaxSize(), color = screenPalette.background) {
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
                                    Screen.HOME -> Home(session, threeColumns)
                                    Screen.CABINET -> Cabinet(state, session)
                                    Screen.PROFESSIONAL_REGISTERS -> ProfessionalRegisters(state, session, chooseProfessionalPdf)
                                    Screen.CLIENT_FORMS -> ClientFormsPanel(state, session, chooseClientFormPdf)
                                    Screen.BACKUP -> BackupPanel(state, session, chooseBackup)
                                    Screen.NOTES -> NotesPanel(state, session, chooseBoya)
                                    Screen.NOTE -> NoteEditor(state, session, chooseBoya)
                                    Screen.VISIT -> VisitPanel(state, session, chooseBoya)
                                    Screen.PROGRESS -> ProgressPanel(state, session)
                                    Screen.RESOURCES -> ResourcesPanel(state, session)
                                    Screen.SLEEP_HISTORY -> SleepHistoryPanel(state, session)
                                    Screen.CATALOG -> TestsGrid(threeColumns, state, session)
                                    Screen.PREVIEW -> {
                                        val detail = if (state.registeredVisit) "Deschide modulul Teste înainte să predai tableta."
                                            else "Demonstrație cu răspunsuri temporare."
                                        PageTitle("Pregătește ședința", detail)
                                        state.sharedStep?.let {
                                            ContentCard {
                                                Heading("Pasul ales pentru revizuire")
                                                Text(it)
                                            }
                                        }
                                        if (state.registeredVisit) Action("Deschide Teste pentru client", session::showClient)
                                        else CheckInCard(session::showClient, "Arată clientului")
                                        Action("Anulează", session::endSession, outlined = true)
                                    }
                                    Screen.CLIENT -> CheckInScreen(state, session)
                                    Screen.ACTIVITIES -> SessionActivities(state, session)
                                    Screen.WORKSHEET_LIST -> WorksheetList(session)
                                    Screen.WORKSHEET -> WorksheetPanel(state, session)
                                    Screen.GUIDED_INTRO -> GuidedWorksheetIntro(state, session)
                                    Screen.FOLLOW_UP -> FollowUpPanel(state, session)
                                    Screen.SLEEP -> SleepLogPanel(state, session)
                                    Screen.REGULATION -> RegulationPanel(state.regulation, session)
                                    Screen.REVIEW -> Review(state, session)
                                    Screen.LOCKED -> Locked(state, canAuthenticate, authenticate, session)
                                }
                            }
                            if (state.screen in setOf(Screen.CLIENT, Screen.WORKSHEET, Screen.FOLLOW_UP, Screen.SLEEP, Screen.REGULATION)) {
                                ClientActions(state, session, margin)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Home(session: SessionViewModel, wide: Boolean) {
    StudioHeader(stringResource(R.string.app_name), "Instrumentar psihoterapeutic")
    val modules: @Composable (Modifier) -> Unit = { tile ->
        StudioTile("Cabinet", StudioGlyph.Folder, session::openCabinet, tile,
            detail = "Clienți, ședințe și documente")
        StudioTile(stringResource(R.string.tests_module), StudioGlyph.Grid, session::openCatalog, tile,
            detail = "Instrumente și exerciții pentru ședință")
    }
    if (wide) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            modules(Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { modules(Modifier.fillMaxWidth()) }
    }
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

@Composable
private fun CheckInScreen(state: SessionState, session: SessionViewModel) {
    var rateCustom by remember { mutableStateOf(false) }
    PageTitle(
        if (state.demo) "Check-in demonstrativ" else "Cum te simți acum?",
        if (state.demo) "Folosește răspunsuri fictive pentru probă." else "Poți alege mai multe emoții sau poți lăsa un răspuns necompletat."
    )
    EmotionGuide(state.checkIn, session::toggleEmotion, session::setEmotionRating)
    ContentCard {
        Heading("În cuvintele tale")
        OutlinedTextField(state.checkIn.customEmotion, {
            session.setCheckInText(it.take(CheckIn.MAX_EMOTION), state.checkIn.context)
        }, label = { Text("Altă emoție, opțional") }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, keyboardOptions = nameKeyboard)
        if (state.checkIn.customEmotion.isNotBlank()) {
            Action("Intensitate · ${state.checkIn.customEmotion.trim().withRating(state.checkIn.customRating)}",
                { rateCustom = !rateCustom }, outlined = true)
            if (rateCustom) RatingChoices(state.checkIn.customRating, minimum = 1) { session.setEmotionRating(null, it) }
        }
        OutlinedTextField(state.checkIn.context, {
            session.setCheckInText(state.checkIn.customEmotion, it.take(CheckIn.MAX_CONTEXT))
        }, label = { Text("Ce se întâmplă acum? Opțional") }, modifier = Modifier.fillMaxWidth(),
            maxLines = 4, keyboardOptions = nameKeyboard)
    }
    ObservationDateField(state.checkIn.observedOn ?: LocalDate.now(), session::setCheckInDate)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClientActions(state: SessionState, session: SessionViewModel, margin: Dp) {
    Surface(Modifier.fillMaxWidth(), color = Palette.surface, tonalElevation = 1.dp) {
        FlowRow(
            modifier = Modifier.padding(horizontal = margin, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Action("Gata", session::requestReview)
            if (state.screen == Screen.WORKSHEET && state.activeWorksheet?.guidance != null) {
                Action("Oprește și renunță la fișă", session::discardGuidedWorksheet, outlined = true)
            }
            if (state.resumedFromActivities) {
                Action("Înapoi la activități", session::returnToTests, outlined = true)
            } else if ((state.screen != Screen.WORKSHEET || state.activeWorksheet?.guidance == null) &&
                (state.registeredVisit || state.screen != Screen.CLIENT)) {
                Action("Înapoi la Teste", session::returnToTests, outlined = true)
            }
            if (state.screen == Screen.CLIENT) Action("Oprește activitatea", session::stopActivity, outlined = true)
            val film = when (state.screen) {
                Screen.CLIENT -> FilmTool.EMOTIONS
                Screen.WORKSHEET -> FilmTool.entries.firstOrNull { it.label == state.activeWorksheet?.label }
                Screen.SLEEP -> FilmTool.SLEEP
                Screen.REGULATION -> FilmTool.REGULATION
                Screen.FOLLOW_UP -> FilmTool.EVOLUTION
                else -> null
            }
            if (state.registeredVisit && film != null) {
                Action("Filme pentru acest instrument", { session.openResources(ResourceView.FILMS, film) }, outlined = true)
            }
        }
    }
}

@Composable
private fun Review(state: SessionState, session: SessionViewModel) {
    PageTitle("Reflecție", "Răspunsurile sunt vizibile în această ședință.")
    var includeAnswers by remember { mutableStateOf(false) }
    var includeWorksheets by remember { mutableStateOf(emptySet<WorksheetKind>()) }
    var includeFollowUp by remember { mutableStateOf(false) }
    var includeSleep by remember { mutableStateOf(emptySet<LocalDate>()) }
    if (state.checkIn.hasAnswers) {
        ContentCard {
            val date = state.checkIn.observedOn ?: LocalDate.now()
            CheckInSummary(state.checkIn, date)
            ObservationDateField(date, session::setCheckInDate, enabled = !state.busy)
            if (state.registeredVisit) SaveResponse("Păstrează răspunsurile în istoricul ședinței", includeAnswers, !state.busy) {
                includeAnswers = it
            }
        }
    }
    state.worksheets.values.filter { it.hasContent }.forEach { answer ->
        ContentCard {
            WorksheetSummary(answer)
            if (state.registeredVisit) SaveResponse("Păstrează fișa ${answer.kind.label}", answer.kind in includeWorksheets, !state.busy) {
                includeWorksheets = if (it) includeWorksheets + answer.kind else includeWorksheets - answer.kind
            }
        }
    }
    state.followUp?.takeIf { it.hasContent }?.let { result ->
        ContentCard {
            Heading("Evoluție · Pasul revizuit")
            state.sharedStep?.let { Text(it) }
            FollowUpSummary(result)
            SaveResponse("Păstrează revizuirea pasului", includeFollowUp, !state.busy) { includeFollowUp = it }
        }
    }
    state.sleepLogs.values.sortedByDescending(SleepLog::morning).forEach { log ->
        ContentCard {
            SleepSummary(log)
            if (state.registeredVisit) {
                val label = "Păstrează somnul din ${romanianDate.format(log.morning)}"
                SaveResponse(label, log.morning in includeSleep, !state.busy) {
                    includeSleep = if (it) includeSleep + log.morning else includeSleep - log.morning
                }
            }
        }
    }
    if (state.registeredVisit) {
        state.notice?.let { Text(it) }
        if (state.busy) Text("Se salvează ședința…")
        Action("Încheie și salvează ședința", {
            session.finishRegisteredVisit(includeAnswers, includeWorksheets, includeFollowUp, includeSleep)
        }, enabled = !state.busy)
        Action("Renunță la această ședință", session::endSession, outlined = true, enabled = !state.busy)
    } else {
        Action("Încheie ședința și șterge răspunsurile", session::endSession)
    }
}

@Composable
private fun SaveResponse(label: String, checked: Boolean, enabled: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Checkbox(checked = checked, onCheckedChange = null, enabled = enabled)
        Text(label)
    }
}

@Composable
private fun Locked(state: SessionState, canAuthenticate: Boolean, authenticate: () -> Unit, session: SessionViewModel) {
    val title = when {
        state.guidedLocked -> "Fișă ghidată"
        state.cabinetLocked -> "Cabinet protejat"
        else -> "Ședință ascunsă"
    }
    PageTitle(title, "Deblochează pentru a continua.")
    state.notice?.let { Text(it) }
    if (canAuthenticate) {
        Action("Deblochează", authenticate, enabled = !state.busy)
    } else {
        Text("Tableta nu are o metodă de blocare configurată. Poți încheia ședința pentru a reveni la meniu.")
    }
    val exitLabel = if (state.registeredVisit || !state.checkIn.hasAnswers) "Revino la ecranul principal"
        else "Încheie ședința și șterge răspunsurile"
    if (state.guidedLocked) Action("Înapoi la Teste", session::cancelGuidedWorksheet, outlined = true)
    else Action(exitLabel, session::endSession, outlined = canAuthenticate, enabled = !state.busy)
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
    Card(modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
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
