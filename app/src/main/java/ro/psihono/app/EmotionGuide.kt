package ro.psihono.app

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp

enum class Emotion(val label: String, val explanation: String, val example: String, val body: String) {
    CALM("Calm", "Te simți așezat. Poți fi atent la ce se întâmplă fără să te simți presat să reacționezi.",
        "Te așezi după o zi aglomerată și ai câteva minute numai pentru tine.", "Respiri mai ușor sau simți umerii mai relaxați."),
    JOY("Bucurie", "Te bucuri de ceva ce se întâmplă, de o întâlnire sau de un lucru care contează pentru tine.",
        "Cineva drag îți spune că vine în vizită și abia aștepți să îl vezi.", "Poți zâmbi, avea mai multă energie sau simți că te luminezi la față."),
    SADNESS("Tristețe", "Te doare sau te apasă ceva care contează pentru tine.",
        "Un prieten apropiat se mută și îți lipsește faptul că vă vedeați des.", "Poți simți un nod în gât, ochi umezi sau mai puțină energie."),
    FEAR("Teamă", "Simți că ceva ar putea fi periculos și ai nevoie să te protejezi.",
        "Auzi un zgomot puternic foarte aproape și tresari înainte să știi de unde vine.", "Inima poate bate mai repede, mușchii se pot încorda sau poți tresări."),
    ANGER("Furie", "Simți o reacție puternică la ceva ce îți pare nedrept, ofensator sau împotriva unei limite importante.",
        "Cineva continuă să facă glume despre tine după ce i-ai spus că te deranjează.", "Poți simți căldură în față, maxilar încordat sau nevoia de a vorbi mai tare."),
    SHAME("Rușine", "Te simți expus și ți-e greu să accepți cum te vezi sau cum crezi că te văd ceilalți.",
        "Greșești un cuvânt într-o discuție și îți vine să taci de teamă că ceilalți te judecă.", "Poți roși, privi în jos sau vrea să te retragi."),
    CONFUSION("Confuzie", "Îți este greu să înțelegi ce se întâmplă, ce simți sau ce alegere să faci.",
        "Primești două explicații diferite pentru aceeași situație și nu știi ce să crezi.", "Poți simți că îți este greu să te concentrezi sau că ai nevoie de o pauză."),
    RELIEF("Ușurare", "Tensiunea scade când trece o grijă sau afli că lucrurile sunt în regulă.",
        "Aștepți un răspuns important și afli că problema s-a rezolvat.", "Poți ofta, lăsa umerii în jos sau simți că respiri mai liber."),
    WORRY("Îngrijorare", "Mintea revine la ce s-ar putea întâmpla și încearcă să se pregătească pentru mai multe variante.",
        "Ai o conversație importantă mâine și îți imaginezi repetat cum ar putea decurge.", "Poți simți agitație, tensiune în stomac sau dificultăți în a sta liniștit."),
    GUILT("Vinovăție", "Te nemulțumește un lucru pe care l-ai făcut sau l-ai omis și ai vrea să-l repari.",
        "Uiți de o promisiune făcută unui prieten și te gândești să îți ceri scuze.", "Poți simți apăsare în piept sau nevoia de a reveni asupra situației."),
    LONELINESS("Singurătate", "Simți că îți lipsește apropierea sau legătura cu cineva, chiar dacă ai oameni în jur.",
        "Ai avut o zi dificilă și ai vrea să vorbești cu cineva care să te asculte.", "Poți simți un gol, oboseală sau dorința de a căuta contact cu cineva."),
    DISAPPOINTMENT("Dezamăgire", "Ceva la care ai sperat s-a întâmplat altfel decât îți doreai.",
        "Aștepți cu bucurie o întâlnire, iar ea se anulează în ultimul moment.", "Poți simți că îți scade energia sau că îți vine să oftezi.")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EmotionGuide(selected: Set<Emotion>, toggle: (Emotion) -> Unit) {
    var emotion by remember { mutableStateOf(Emotion.CALM) }
    PrimaryScrollableTabRow(selectedTabIndex = emotion.ordinal, edgePadding = 0.dp) {
        Emotion.entries.forEach { entry ->
            Tab(selected = emotion == entry, onClick = { emotion = entry }, text = { Text(entry.label) })
        }
    }
    ContentCard {
        Heading(emotion.label)
        Text(emotion.explanation)
        Heading("Un exemplu")
        Text(emotion.example)
        Heading("Ce ai putea observa")
        Text(emotion.body)
        Text("Poți simți emoția și în alte feluri.")
        val chosen = emotion in selected
        Action(if (chosen) "Scoate din selecție" else "Simt și eu asta", { toggle(emotion) }, outlined = chosen)
    }
}
