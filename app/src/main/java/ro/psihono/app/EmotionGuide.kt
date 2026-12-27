package ro.psihono.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
        "Aștepți cu bucurie o întâlnire, iar ea se anulează în ultimul moment.", "Poți simți că îți scade energia sau că îți vine să oftezi."),
    DISGUST("Dezgust", "Ceva îți provoacă o respingere puternică și îți vine să te ferești de acel lucru.",
        "Deschizi o cutie cu mâncare alterată și o îndepărtezi imediat.", "Poți strâmba nasul, întoarce capul sau simți greață."),
    SURPRISE("Surpriză", "Ceva neașteptat îți întrerupe pentru o clipă firul gândurilor și îți atrage atenția.",
        "Intri într-o cameră și găsești acolo un prieten pe care îl credeai în alt oraș.", "Poți face ochii mari, ridica sprâncenele sau te poți opri pentru o clipă."),
    TRUST("Încredere", "Simți că te poți baza pe cineva ori că poți împărtăși ceva cu acea persoană.",
        "Îi spui unui prieten despre o greșeală fiindcă, de obicei, te ascultă cu respect.", "Poți simți mai puțină încordare și îți poate veni mai ușor să vorbești."),
    ANTICIPATION("Anticipare", "Atenția ți se îndreaptă spre ceva ce urmează și începi să te pregătești.",
        "Urmează să începi o activitate nouă și te gândești ce vei avea nevoie în prima zi.", "Poți simți energie, nerăbdare sau o ușoară tensiune.");

    val expressions: String get() = when (this) {
        CALM -> "„Mă simt liniștit.” · „Pot să iau lucrurile pe rând.”"
        JOY -> "„Ce bine îmi pare!” · „Îmi vine să împărtășesc vestea.”"
        SADNESS -> "„Îmi lipsește.” · „Simt că mă apasă.”"
        FEAR -> "„M-am speriat.” · „Simt nevoia să mă îndepărtez.”"
        ANGER -> "„M-a înfuriat ce s-a întâmplat.” · „Asta mi-a încălcat o limită.”"
        SHAME -> "„Îmi vine să mă ascund.” · „Mi-a fost rușine să mai vorbesc.”"
        CONFUSION -> "„Nu mai știu ce să cred.” · „Am nevoie de un moment să înțeleg.”"
        RELIEF -> "„Mi s-a luat o piatră de pe inimă.” · „Parcă respir din nou.”"
        WORRY -> "„Mă tot gândesc ce-ar putea merge prost.” · „Îmi fac griji pentru mâine.”"
        GUILT -> "„Îmi pare rău că am făcut asta.” · „Aș vrea să repar ce s-a întâmplat.”"
        LONELINESS -> "„Mi-ar prinde bine să vorbesc cu cineva.” · „Mă simt singur chiar și aici.”"
        DISAPPOINTMENT -> "„Mă așteptam la altceva.” · „Îmi pare rău că nu a ieșit cum speram.”"
        DISGUST -> "„Mi se întoarce stomacul.” · „Îmi vine să mă feresc.”"
        SURPRISE -> "„Nu mă așteptam la asta!” · „M-a luat prin surprindere.”"
        TRUST -> "„Simt că mă pot baza pe tine.” · „Îmi vine să îți spun ce s-a întâmplat.”"
        ANTICIPATION -> "„Mă pregătesc pentru ce urmează.” · „Sunt cu gândul la ce o să se întâmple.”"
    }

    companion object {
        val basic = listOf(JOY, SADNESS, FEAR, ANGER, DISGUST, SURPRISE, TRUST, ANTICIPATION)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EmotionGuide(checkIn: CheckIn, toggle: (Emotion) -> Unit, rate: (Emotion, Int?) -> Unit) {
    var emotion by remember { mutableStateOf(Emotion.JOY) }
    val basic = emotion in Emotion.basic
    val other = Emotion.entries.filterNot { it in Emotion.basic }
    val tabs = if (basic) Emotion.basic else other
    val selected = checkIn.emotionLabels()
    if (selected.isNotEmpty()) Text("În rezumat · ${selected.joinToString(", ")}")
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = basic, onClick = { if (!basic) emotion = Emotion.JOY }, label = { Text("De bază · Plutchik") })
        FilterChip(selected = !basic, onClick = { if (basic) emotion = Emotion.CALM }, label = { Text("Alte trăiri") })
    }
    PrimaryScrollableTabRow(selectedTabIndex = tabs.indexOf(emotion), edgePadding = 0.dp) {
        tabs.forEach { entry ->
            Tab(selected = emotion == entry, onClick = { emotion = entry },
                text = { Text(entry.label.withRating(checkIn.emotionRatings[entry])) })
        }
    }
    ContentCard {
        Heading(emotion.label)
        Heading("Ce înseamnă")
        Text(emotion.explanation)
        Heading("Exemplu din viața de zi cu zi")
        Text(emotion.example)
        Heading("Cum ai putea spune")
        Text(emotion.expressions)
        Heading("Cum se poate simți în corp")
        Text(emotion.body)
        Heading("Intensitate · ${emotion.label}")
        Text("1 înseamnă foarte slabă. 10 înseamnă foarte intensă.")
        RatingChoices(checkIn.emotionRatings[emotion], minimum = 1) { rate(emotion, it) }
        val chosen = emotion in checkIn.emotions
        Action(if (chosen) "Scoate din rezumat" else "Adaugă la rezumat", { toggle(emotion) }, outlined = chosen)
    }
}
